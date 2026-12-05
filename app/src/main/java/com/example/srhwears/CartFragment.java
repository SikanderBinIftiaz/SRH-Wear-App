package com.example.srhwears;

import android.os.Bundle;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Cart tab: ListView with a default ArrayAdapter, data from SQLite.
 * Long press an item to get a context menu (Remove from cart).
 */
public class CartFragment extends Fragment {

    private static final int MENU_REMOVE = 1001;

    private ShopViewModel vm;
    private ArrayAdapter<String> adapter;
    private final List<Product> cartItems = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_cart, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        vm = new ViewModelProvider(requireActivity()).get(ShopViewModel.class);

        ListView lvCart = view.findViewById(R.id.lvCart);
        TextView tvEmpty = view.findViewById(R.id.tvEmpty);
        TextView tvTotal = view.findViewById(R.id.tvTotal);

        adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_list_item_1, new ArrayList<>());
        lvCart.setAdapter(adapter);
        registerForContextMenu(lvCart);

        lvCart.setOnItemClickListener((parent, v, position, id) ->
                ProductActions.showDetails(requireContext(), cartItems.get(position)));

        view.findViewById(R.id.btnCheckout).setOnClickListener(v -> {
            if (cartItems.isEmpty()) {
                Toast.makeText(requireContext(), R.string.empty_cart, Toast.LENGTH_SHORT).show();
            } else {
                vm.checkout();
                Toast.makeText(requireContext(), R.string.msg_checkout, Toast.LENGTH_LONG).show();
            }
        });

        vm.getCart().observe(getViewLifecycleOwner(), list -> {
            cartItems.clear();
            if (list != null) cartItems.addAll(list);

            List<String> labels = new ArrayList<>();
            int total = 0;
            for (Product p : cartItems) {
                labels.add(p.getName() + "  -  " + p.getFormattedPrice());
                total += p.getPrice();
            }
            adapter.clear();
            adapter.addAll(labels);
            adapter.notifyDataSetChanged();

            tvEmpty.setVisibility(cartItems.isEmpty() ? View.VISIBLE : View.GONE);
            tvTotal.setText(getString(R.string.cart_total,
                    "Rs. " + String.format(Locale.US, "%,d", total)));
        });
    }

    @Override
    public void onCreateContextMenu(@NonNull ContextMenu menu, @NonNull View v,
                                    @Nullable ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        if (menuInfo instanceof AdapterView.AdapterContextMenuInfo) {
            int position = ((AdapterView.AdapterContextMenuInfo) menuInfo).position;
            if (position >= 0 && position < cartItems.size()) {
                menu.setHeaderTitle(cartItems.get(position).getName());
                menu.add(Menu.NONE, MENU_REMOVE, Menu.NONE, R.string.menu_remove_from_cart);
            }
        }
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == MENU_REMOVE
                && item.getMenuInfo() instanceof AdapterView.AdapterContextMenuInfo) {
            int position = ((AdapterView.AdapterContextMenuInfo) item.getMenuInfo()).position;
            if (position >= 0 && position < cartItems.size()) {
                Product p = cartItems.get(position);
                vm.removeFromCart(p);
                Toast.makeText(requireContext(),
                        getString(R.string.msg_removed_cart, p.getName()), Toast.LENGTH_SHORT).show();
                return true;
            }
        }
        return super.onContextItemSelected(item);
    }
}