package com.example.srhwear;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Web service client (plain HttpURLConnection, no extra libraries).
 *
 *  GET  PRODUCTS_URL -> product catalog as JSON (your own file in the GitHub repo)
 *  POST ORDERS_URL   -> sends an order (jsonplaceholder is a free fake API that echoes the data and returns an id)
 *
 * Both endpoints can be tested in Postman before using them in the app.
 * Always call these methods from a background thread.
 */
public final class RemoteApi {

    public static final String PRODUCTS_URL =
            "https://raw.githubusercontent.com/SikanderBinIftiaz/SRH-Wear-App/main/products.json";
    public static final String ORDERS_URL = "https://jsonplaceholder.typicode.com/posts";

    private static final int TIMEOUT_MS = 8000;

    private RemoteApi() { }

    public static class RemoteProduct {
        public final String name;
        public final String category;
        public final int price;

        RemoteProduct(String name, String category, int price) {
            this.name = name;
            this.category = category;
            this.price = price;
        }
    }

    // ---------- GET: product catalog ----------
    public static List<RemoteProduct> fetchProducts() throws IOException, JSONException {
        HttpURLConnection conn = (HttpURLConnection) new URL(PRODUCTS_URL).openConnection();
        try {
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(TIMEOUT_MS);
            conn.setReadTimeout(TIMEOUT_MS);
            conn.setRequestProperty("Accept", "application/json");

            int code = conn.getResponseCode();
            if (code != HttpURLConnection.HTTP_OK) {
                throw new IOException("HTTP " + code);
            }

            JSONObject root = new JSONObject(read(conn.getInputStream()));
            JSONArray array = root.getJSONArray("products");

            List<RemoteProduct> list = new ArrayList<>();
            for (int i = 0; i < array.length(); i++) {
                JSONObject o = array.getJSONObject(i);
                list.add(new RemoteProduct(
                        o.getString("name"),
                        o.getString("category"),
                        o.getInt("price")));
            }
            return list;
        } finally {
            conn.disconnect();
        }
    }

    // ---------- POST: send an order ----------
    public static String buildOrderJson(List<Product> items, int total) throws JSONException {
        StringBuilder names = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) names.append(", ");
            names.append(items.get(i).getName());
        }
        JSONObject order = new JSONObject();
        order.put("title", "SRHWear order");
        order.put("body", names.toString());
        order.put("total", total);
        order.put("items", items.size());
        order.put("userId", 1);
        return order.toString();
    }

    /** Returns the id assigned by the server. */
    public static int postOrder(String orderJson) throws IOException, JSONException {
        HttpURLConnection conn = (HttpURLConnection) new URL(ORDERS_URL).openConnection();
        try {
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(TIMEOUT_MS);
            conn.setReadTimeout(TIMEOUT_MS);
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            conn.setRequestProperty("Accept", "application/json");

            try (OutputStream out = conn.getOutputStream()) {
                out.write(orderJson.getBytes(StandardCharsets.UTF_8));
            }

            int code = conn.getResponseCode();
            if (code != HttpURLConnection.HTTP_OK && code != HttpURLConnection.HTTP_CREATED) {
                throw new IOException("HTTP " + code);
            }
            JSONObject response = new JSONObject(read(conn.getInputStream()));
            return response.optInt("id", 0);
        } finally {
            conn.disconnect();
        }
    }

    private static String read(InputStream in) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append('\n');
            }
        }
        return sb.toString();
    }
}