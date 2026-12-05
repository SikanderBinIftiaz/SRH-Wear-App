package com.example.srhwears;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.List;

/**
 * Shared between DashboardActivity (menus, search, drawer) and the tab fragments.
 * Holds the current search / category / sort state and exposes the SQLite data as LiveData,
 * so every tab refreshes automatically when the data changes.
 */
public class ShopViewModel extends AndroidViewModel {

    public static final int SORT_DEFAULT = 0;
    public static final int SORT_PRICE_LOW = 1;
    public static final int SORT_PRICE_HIGH = 2;
    public static final int SORT_NAME = 3;

    private final DatabaseHelper db;

    private final MutableLiveData<List<Product>> products = new MutableLiveData<>();
    private final MutableLiveData<List<Product>> favorites = new MutableLiveData<>();
    private final MutableLiveData<List<Product>> cart = new MutableLiveData<>();
    private final MutableLiveData<String> category = new MutableLiveData<>();

    private String query = "";
    private int sort = SORT_DEFAULT;

    public ShopViewModel(@NonNull Application application) {
        super(application);
        db = DatabaseHelper.getInstance(application);
        category.setValue(null);
        reload();
    }

    public LiveData<List<Product>> getProducts() { return products; }
    public LiveData<List<Product>> getFavorites() { return favorites; }
    public LiveData<List<Product>> getCart() { return cart; }
    public LiveData<String> getCategory() { return category; }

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

    // ---------- actions ----------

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

    public void checkout() {
        db.clearCart();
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
}