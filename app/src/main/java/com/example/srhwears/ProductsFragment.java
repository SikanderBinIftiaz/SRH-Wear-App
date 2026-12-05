package com.example.srhwears;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

/** Products tab: RecyclerView + custom adapter showing data from SQLite. */
public class ProductsFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_products, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ShopViewModel vm = new ViewModelProvider(requireActivity()).get(ShopViewModel.class);

        RecyclerView rv = view.findViewById(R.id.rvProducts);
        TextView tvEmpty = view.findViewById(R.id.tvEmpty);
        TextView tvFilter = view.findViewById(R.id.tvFilter);

        ProductAdapter adapter = new ProductAdapter(
                ProductActions.createListener(requireContext(), vm));
        rv.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        rv.setAdapter(adapter);

        vm.getProducts().observe(getViewLifecycleOwner(), list -> {
            adapter.submit(list);
            tvEmpty.setVisibility(list == null || list.isEmpty() ? View.VISIBLE : View.GONE);
        });

        vm.getCategory().observe(getViewLifecycleOwner(), category -> {
            if (category == null) {
                tvFilter.setVisibility(View.GONE);
            } else {
                tvFilter.setText(getString(R.string.filter_label, category));
                tvFilter.setVisibility(View.VISIBLE);
            }
        });

        tvFilter.setOnClickListener(v -> vm.setCategory(null));
    }
}