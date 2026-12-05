package com.example.srhwears;

import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/**
 * Custom RecyclerView adapter that displays products from the SQLite database.
 * - tap a card            -> onItemClick
 * - tap the heart         -> onToggleFavorite
 * - tap the 3-dot button  -> popup menu
 * - long press a card     -> context menu (edit / add to cart / delete)
 */
public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {

    public interface Listener {
        void onItemClick(Product product);
        void onEdit(Product product);
        void onDelete(Product product);
        void onToggleFavorite(Product product);
        void onAddToCart(Product product);
    }

    private final List<Product> items = new ArrayList<>();
    private final Listener listener;

    public ProductAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submit(List<Product> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder implements View.OnCreateContextMenuListener {

        private final ImageView ivIcon, ivFavorite, ivMore;
        private final TextView tvName, tvCategory, tvPrice;
        private Product current;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivIcon = itemView.findViewById(R.id.ivIcon);
            ivFavorite = itemView.findViewById(R.id.ivFavorite);
            ivMore = itemView.findViewById(R.id.ivMore);
            tvName = itemView.findViewById(R.id.tvName);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvPrice = itemView.findViewById(R.id.tvPrice);

            itemView.setOnClickListener(v -> {
                if (current != null) listener.onItemClick(current);
            });
            itemView.setOnCreateContextMenuListener(this);

            ivFavorite.setOnClickListener(v -> {
                if (current != null) listener.onToggleFavorite(current);
            });
            ivMore.setOnClickListener(this::showPopupMenu);
        }

        void bind(Product product) {
            current = product;
            tvName.setText(product.getName());
            tvCategory.setText(product.getCategory());
            tvPrice.setText(product.getFormattedPrice());
            ivIcon.setImageResource(product.getIconRes());
            ivFavorite.setImageResource(product.isFavorite()
                    ? R.drawable.ic_favorite : R.drawable.ic_favorite_border);
        }

        // ----- Popup menu -----
        private void showPopupMenu(View anchor) {
            if (current == null) return;
            final Product product = current;

            PopupMenu popup = new PopupMenu(anchor.getContext(), anchor);
            popup.getMenuInflater().inflate(R.menu.popup_product, popup.getMenu());
            popup.getMenu().findItem(R.id.popup_favorite).setTitle(product.isFavorite()
                    ? R.string.menu_remove_favorite : R.string.menu_add_favorite);

            popup.setOnMenuItemClickListener(item -> {
                int id = item.getItemId();
                if (id == R.id.popup_details) {
                    listener.onItemClick(product);
                } else if (id == R.id.popup_add_cart) {
                    listener.onAddToCart(product);
                } else if (id == R.id.popup_favorite) {
                    listener.onToggleFavorite(product);
                } else {
                    return false;
                }
                return true;
            });
            popup.show();
        }

        // ----- Context menu (long press) -----
        @Override
        public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo info) {
            if (current == null) return;
            final Product product = current;

            menu.setHeaderTitle(product.getName());
            new MenuInflater(v.getContext()).inflate(R.menu.context_product, menu);

            for (int i = 0; i < menu.size(); i++) {
                menu.getItem(i).setOnMenuItemClickListener(item -> {
                    int id = item.getItemId();
                    if (id == R.id.ctx_edit) {
                        listener.onEdit(product);
                    } else if (id == R.id.ctx_add_cart) {
                        listener.onAddToCart(product);
                    } else if (id == R.id.ctx_delete) {
                        listener.onDelete(product);
                    } else {
                        return false;
                    }
                    return true;
                });
            }
        }
    }
}