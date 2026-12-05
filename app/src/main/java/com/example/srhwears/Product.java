package com.example.srhwears;

import java.util.Locale;

public class Product {

    public static final String CAT_TSHIRTS = "T-Shirts";
    public static final String CAT_HOODIES = "Hoodies";
    public static final String CAT_MUGS = "Mugs";
    public static final String CAT_CAPS = "Caps";
    public static final String CAT_STICKERS = "Stickers";
    public static final String CAT_DESIGN = "Custom Design";

    private final int id;
    private final String name;
    private final String category;
    private final int price;
    private final boolean favorite;
    private final boolean inCart;

    public Product(int id, String name, String category, int price,
                   boolean favorite, boolean inCart) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.favorite = favorite;
        this.inCart = inCart;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public int getPrice() { return price; }
    public boolean isFavorite() { return favorite; }
    public boolean isInCart() { return inCart; }

    public String getFormattedPrice() {
        return "Rs. " + String.format(Locale.US, "%,d", price);
    }

    /** Icon shown on the product card, chosen by category. */
    public int getIconRes() {
        if (CAT_TSHIRTS.equals(category)) return R.drawable.ic_tshirt;
        if (CAT_HOODIES.equals(category)) return R.drawable.ic_hoodie;
        if (CAT_MUGS.equals(category)) return R.drawable.ic_mug;
        if (CAT_CAPS.equals(category)) return R.drawable.ic_cap;
        if (CAT_STICKERS.equals(category)) return R.drawable.ic_sticker;
        return R.drawable.ic_design;
    }
}