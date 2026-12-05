package com.example.srhwears;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/** Shared click / menu actions used by the Products and Favorites tabs. */
public final class ProductActions {

    private ProductActions() { }

    public static ProductAdapter.Listener createListener(Context context, ShopViewModel vm) {
        return new ProductAdapter.Listener() {
            @Override
            public void onItemClick(Product product) {
                showDetails(context, product);
            }

            @Override
            public void onEdit(Product product) {
                showEditDialog(context, vm, product);
            }

            @Override
            public void onDelete(Product product) {
                confirmDelete(context, vm, product);
            }

            @Override
            public void onToggleFavorite(Product product) {
                vm.toggleFavorite(product);
                Toast.makeText(context, context.getString(product.isFavorite()
                                ? R.string.msg_favorite_removed : R.string.msg_favorite_added,
                        product.getName()), Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onAddToCart(Product product) {
                vm.addToCart(product);
                Toast.makeText(context, context.getString(R.string.msg_added_cart,
                        product.getName()), Toast.LENGTH_SHORT).show();
            }
        };
    }

    public static void showDetails(Context context, Product product) {
        new MaterialAlertDialogBuilder(context)
                .setTitle(product.getName())
                .setMessage(context.getString(R.string.details_message,
                        product.getCategory(), product.getFormattedPrice()))
                .setPositiveButton(R.string.ok, null)
                .show();
    }

    private static void confirmDelete(Context context, ShopViewModel vm, Product product) {
        new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.delete_title)
                .setMessage(context.getString(R.string.delete_message, product.getName()))
                .setPositiveButton(R.string.delete, (d, which) -> {
                    vm.deleteProduct(product);
                    Toast.makeText(context, context.getString(R.string.msg_deleted,
                            product.getName()), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private static void showEditDialog(Context context, ShopViewModel vm, Product product) {
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_edit_product, null);
        TextInputLayout tilName = view.findViewById(R.id.tilEditName);
        TextInputLayout tilPrice = view.findViewById(R.id.tilEditPrice);
        TextInputEditText etName = view.findViewById(R.id.etEditName);
        TextInputEditText etPrice = view.findViewById(R.id.etEditPrice);

        etName.setText(product.getName());
        etPrice.setText(String.valueOf(product.getPrice()));

        AlertDialog dialog = new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.edit_product)
                .setView(view)
                .setPositiveButton(R.string.save, null)
                .setNegativeButton(R.string.cancel, null)
                .create();

        // Override the positive button so the dialog stays open when validation fails
        dialog.setOnShowListener(d ->
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                    tilName.setError(null);
                    tilPrice.setError(null);

                    String name = etName.getText() == null ? "" : etName.getText().toString().trim();
                    String priceText = etPrice.getText() == null ? "" : etPrice.getText().toString().trim();

                    boolean valid = true;
                    if (name.isEmpty()) {
                        tilName.setError(context.getString(R.string.error_required));
                        valid = false;
                    }
                    int price = 0;
                    try {
                        price = Integer.parseInt(priceText);
                        if (price <= 0) throw new NumberFormatException();
                    } catch (NumberFormatException e) {
                        tilPrice.setError(context.getString(R.string.error_price));
                        valid = false;
                    }
                    if (!valid) return;

                    vm.updateProduct(product.getId(), name, price);
                    Toast.makeText(context, R.string.msg_updated, Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                }));
        dialog.show();
    }
}