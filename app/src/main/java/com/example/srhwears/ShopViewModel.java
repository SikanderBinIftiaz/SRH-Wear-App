package com.example.srhwear;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Shared between DashboardActivity (menus, search, drawer) and the tab fragments.
 * Holds the current search / category / sort state and exposes the SQLite data as LiveData.
 * Also runs the web-service work (cloud sync and order upload) on a background thread.
 */
public class ShopViewModel extends AndroidViewModel {

    public static final int SORT_DEFAULT = 0;
    public static final int SORT_PRICE_LOW = 1;
    public static final int SORT_PRICE_HIGH = 2;
    public static final int SORT_NAME = 3;

    private final Application app;
    private final DatabaseHelper db;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private final MutableLiveData<List<Product>> products = new MutableLiveData<>();
    private final MutableLiveData<List<Product>> favorites = new MutableLiveData<>();
    private final MutableLiveData<List<Product>> cart = new MutableLiveData<>();
    private final MutableLiveData<String> category = new MutableLiveData<>();
    private final MutableLiveData<String> message = new MutableLiveData<>();

    private String query = "";
    private int sort = SORT_DEFAULT;
    private boolean syncing = false;

    public ShopViewModel(@NonNull Application application) {
        super(application);
        app = application;
        db = DatabaseHelper.getInstance(application);
        category.setValue(null);
        reload();
    }

    public LiveData<List<Product>> getProducts() { return products; }
    public LiveData<List<Product>> getFavorites() { return favorites; }
    public LiveData<List<Product>> getCart() { return cart; }
    public LiveData<String> getCategory() { return category; }
    public LiveData<String> getMessage() { return message; }

    public void consumeMessage() {
        message.setValue(null);
    }

    /** Re-reads everything from SQLite (call after the database changed elsewhere). */
    public void refresh() {
        reload();
    }

    private void reload() {
        products.setValue(db.getProducts(query, category.getValue(), sort));
        favorites.setValue(db.getFavorites());
        cart.setValue(db.getCartItems());
    }

    // ---------- filters ----------

    public void setQuery(String newQuery) {
        query = newQuery == null ? "" : newQuery;
        reload();
    }

    public void setCategory(String newCategory) {
        category.setValue(newCategory);
        reload();
    }

    public void setSort(int newSort) {
        sort = newSort;
        reload();
    }

    // ---------- local actions ----------

    public void toggleFavorite(Product p) {
        db.setFavorite(p.getId(), !p.isFavorite());
        reload();
    }

    public void addToCart(Product p) {
        db.setInCart(p.getId(), true);
        reload();
    }

    public void removeFromCart(Product p) {
        db.setInCart(p.getId(), false);
        reload();
    }

    public void updateProduct(int id, String name, int price) {
        db.updateProduct(id, name, price);
        reload();
    }

    public void deleteProduct(Product p) {
        db.deleteProduct(p.getId());
        reload();
    }

    public void resetData() {
        db.resetData();
        query = "";
        category.setValue(null);
        sort = SORT_DEFAULT;
        reload();
    }

    // ---------- web service actions ----------

    /**
     * Checkout: empties the cart, then POSTs the order to the web service.
     * If the device is offline the order is saved in SharedPreferences and uploaded on the next sync.
     */
    public void checkout() {
        List<Product> current = cart.getValue();
        if (current == null || current.isEmpty()) return;

        final List<Product> snapshot = new ArrayList<>(current);
        int sum = 0;
        for (Product p : snapshot) sum += p.getPrice();
        final int total = sum;

        db.clearCart();
        reload();

        executor.execute(() -> {
            String json = null;
            boolean sent = false;
            int orderId = 0;
            try {
                json = RemoteApi.buildOrderJson(snapshot, total);
                orderId = RemoteApi.postOrder(json);
                sent = true;
            } catch (Exception e) {
                if (json != null) {
                    AppPrefs.get(app).addPendingOrder(json);
                }
            }

            final boolean ok = sent;
            final int id = orderId;
            mainHandler.post(() -> {
                if (ok) {
                    NotificationHelper.show(app,
                            app.getString(R.string.notif_order_title),
                            app.getString(R.string.notif_order_text, id,
                                    String.format(Locale.US, "%,d", total)));
                } else {
                    NotificationHelper.show(app,
                            app.getString(R.string.notif_order_offline_title),
                            app.getString(R.string.notif_order_offline_text));
                }
            });
        });
    }

    /**
     * Cloud sync: uploads saved (offline) orders, then downloads the product catalog
     * and merges it into SQLite. The result is reported through getMessage().
     */
    public void sync() {
        if (syncing) return;
        syncing = true;

        executor.execute(() -> {
            String result;
            try {
                int pushed = pushPendingOrders();
                List<RemoteApi.RemoteProduct> remote = RemoteApi.fetchProducts();
                int count = db.syncProducts(remote);
                AppPrefs.get(app).setLastSync(System.currentTimeMillis());

                result = app.getString(R.string.msg_sync_done, count);
                if (pushed > 0) {
                    result += "\n" + app.getString(R.string.msg_orders_pushed, pushed);
                }
            } catch (Exception e) {
                result = app.getString(R.string.msg_sync_failed);
            }

            final String finalResult = result;
            mainHandler.post(() -> {
                syncing = false;
                reload();
                message.setValue(finalResult);
            });
        });
    }

    private int pushPendingOrders() {
        AppPrefs prefs = AppPrefs.get(app);
        List<String> pending = prefs.getPendingOrders();
        List<String> remaining = new ArrayList<>();
        int pushed = 0;
        for (String json : pending) {
            try {
                RemoteApi.postOrder(json);
                pushed++;
            } catch (Exception e) {
                remaining.add(json);
            }
        }
        prefs.setPendingOrders(remaining);
        return pushed;
    }

    @Override
    protected void onCleared() {
        executor.shutdown();
        super.onCleared();
    }
}