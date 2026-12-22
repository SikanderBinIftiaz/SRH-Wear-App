package com.example.srhwear;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Data source for Assignment 3: a local SQLite database (internal data).
 * The "products" table is created and filled with sample SRHWear products
 * the first time the app runs.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "srhwear.db";
    private static final int DB_VERSION = 1;

    private static final String TABLE = "products";
    private static final String COL_ID = "id";
    private static final String COL_NAME = "name";
    private static final String COL_CATEGORY = "category";
    private static final String COL_PRICE = "price";
    private static final String COL_FAVORITE = "favorite";
    private static final String COL_IN_CART = "in_cart";

    // name, category, price, favorite, in cart
    private static final Object[][] SEED = {
            {"Premium Custom T-Shirt", Product.CAT_TSHIRTS, 899, 1, 0},
            {"Graphic Print T-Shirt", Product.CAT_TSHIRTS, 749, 0, 0},
            {"Oversized Custom T-Shirt", Product.CAT_TSHIRTS, 999, 0, 0},
            {"Custom Graphic Hoodie", Product.CAT_HOODIES, 1999, 0, 0},
            {"Zip-Up Custom Hoodie", Product.CAT_HOODIES, 2299, 0, 0},
            {"Custom Print Mug 11oz", Product.CAT_MUGS, 499, 0, 1},
            {"Magic Color-Change Mug", Product.CAT_MUGS, 649, 1, 0},
            {"Premium Ceramic Mug", Product.CAT_MUGS, 549, 0, 0},
            {"Snapback Custom Cap", Product.CAT_CAPS, 699, 0, 0},
            {"Trucker Custom Cap", Product.CAT_CAPS, 599, 0, 0},
            {"Die-Cut Sticker Pack", Product.CAT_STICKERS, 299, 0, 0},
            {"Vinyl Logo Stickers", Product.CAT_STICKERS, 349, 0, 0},
            {"Logo Design Service", Product.CAT_DESIGN, 1499, 0, 0},
            {"Business Card Design", Product.CAT_DESIGN, 799, 0, 0}
    };

    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_NAME + " TEXT NOT NULL, "
                + COL_CATEGORY + " TEXT NOT NULL, "
                + COL_PRICE + " INTEGER NOT NULL, "
                + COL_FAVORITE + " INTEGER NOT NULL DEFAULT 0, "
                + COL_IN_CART + " INTEGER NOT NULL DEFAULT 0)");
        seed(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    private void seed(SQLiteDatabase db) {
        for (Object[] row : SEED) {
            ContentValues cv = new ContentValues();
            cv.put(COL_NAME, (String) row[0]);
            cv.put(COL_CATEGORY, (String) row[1]);
            cv.put(COL_PRICE, (Integer) row[2]);
            cv.put(COL_FAVORITE, (Integer) row[3]);
            cv.put(COL_IN_CART, (Integer) row[4]);
            db.insert(TABLE, null, cv);
        }
    }

    // ---------- queries ----------

    public List<Product> getProducts(String query, String category, int sort) {
        StringBuilder selection = new StringBuilder("1=1");
        List<String> args = new ArrayList<>();

        if (query != null && !query.trim().isEmpty()) {
            selection.append(" AND (").append(COL_NAME).append(" LIKE ? OR ")
                    .append(COL_CATEGORY).append(" LIKE ?)");
            String like = "%" + query.trim() + "%";
            args.add(like);
            args.add(like);
        }
        if (category != null) {
            selection.append(" AND ").append(COL_CATEGORY).append(" = ?");
            args.add(category);
        }

        String orderBy;
        if (sort == ShopViewModel.SORT_PRICE_LOW) {
            orderBy = COL_PRICE + " ASC";
        } else if (sort == ShopViewModel.SORT_PRICE_HIGH) {
            orderBy = COL_PRICE + " DESC";
        } else if (sort == ShopViewModel.SORT_NAME) {
            orderBy = COL_NAME + " COLLATE NOCASE ASC";
        } else {
            orderBy = COL_ID + " ASC";
        }
        return queryList(selection.toString(), args.toArray(new String[0]), orderBy);
    }

    public List<Product> getFavorites() {
        return queryList(COL_FAVORITE + " = 1", null, COL_NAME + " COLLATE NOCASE ASC");
    }

    public List<Product> getCartItems() {
        return queryList(COL_IN_CART + " = 1", null, COL_NAME + " COLLATE NOCASE ASC");
    }

    private List<Product> queryList(String selection, String[] args, String orderBy) {
        List<Product> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.query(TABLE, null, selection, args, null, null, orderBy)) {
            while (c.moveToNext()) {
                list.add(new Product(
                        c.getInt(c.getColumnIndexOrThrow(COL_ID)),
                        c.getString(c.getColumnIndexOrThrow(COL_NAME)),
                        c.getString(c.getColumnIndexOrThrow(COL_CATEGORY)),
                        c.getInt(c.getColumnIndexOrThrow(COL_PRICE)),
                        c.getInt(c.getColumnIndexOrThrow(COL_FAVORITE)) == 1,
                        c.getInt(c.getColumnIndexOrThrow(COL_IN_CART)) == 1));
            }
        }
        return list;
    }

    // ---------- updates ----------

    public void setFavorite(int id, boolean favorite) {
        setFlag(id, COL_FAVORITE, favorite);
    }

    public void setInCart(int id, boolean inCart) {
        setFlag(id, COL_IN_CART, inCart);
    }

    private void setFlag(int id, String column, boolean value) {
        ContentValues cv = new ContentValues();
        cv.put(column, value ? 1 : 0);
        getWritableDatabase().update(TABLE, cv, COL_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public void updateProduct(int id, String name, int price) {
        ContentValues cv = new ContentValues();
        cv.put(COL_NAME, name);
        cv.put(COL_PRICE, price);
        getWritableDatabase().update(TABLE, cv, COL_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public void deleteProduct(int id) {
        getWritableDatabase().delete(TABLE, COL_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public void clearCart() {
        ContentValues cv = new ContentValues();
        cv.put(COL_IN_CART, 0);
        getWritableDatabase().update(TABLE, cv, null, null);
    }

    /**
     * Cloud sync: merges products downloaded from the web service into SQLite.
     * Existing products (matched by name) get the new category/price and keep their
     * favorite / cart flags; unknown products are inserted. Returns how many were processed.
     */
    public int syncProducts(List<RemoteApi.RemoteProduct> remote) {
        SQLiteDatabase db = getWritableDatabase();
        int processed = 0;
        db.beginTransaction();
        try {
            for (RemoteApi.RemoteProduct rp : remote) {
                int existingId = -1;
                try (Cursor c = db.query(TABLE, new String[]{COL_ID},
                        COL_NAME + " = ? COLLATE NOCASE", new String[]{rp.name},
                        null, null, null)) {
                    if (c.moveToFirst()) {
                        existingId = c.getInt(0);
                    }
                }

                ContentValues cv = new ContentValues();
                cv.put(COL_CATEGORY, rp.category);
                cv.put(COL_PRICE, rp.price);

                if (existingId >= 0) {
                    db.update(TABLE, cv, COL_ID + " = ?", new String[]{String.valueOf(existingId)});
                } else {
                    cv.put(COL_NAME, rp.name);
                    cv.put(COL_FAVORITE, 0);
                    cv.put(COL_IN_CART, 0);
                    db.insert(TABLE, null, cv);
                }
                processed++;
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        return processed;
    }

    public void resetData() {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE, null, null);
        seed(db);
    }
}