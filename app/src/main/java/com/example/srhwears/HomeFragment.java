package com.example.srhwears;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

/** Home tab: the Assignment 2 dashboard (header, banner, GridLayout of modules). */
public class HomeFragment extends Fragment {

    private static final int[] CARD_IDS = {
            R.id.cardTshirts, R.id.cardHoodies, R.id.cardMugs, R.id.cardCaps,
            R.id.cardStickers, R.id.cardDesign, R.id.cardCart, R.id.cardProfile
    };

    // Category opened by each of the first six cards
    private static final String[] CATEGORIES = {
            Product.CAT_TSHIRTS, Product.CAT_HOODIES, Product.CAT_MUGS,
            Product.CAT_CAPS, Product.CAT_STICKERS, Product.CAT_DESIGN
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        final DashboardActivity host = (DashboardActivity) requireActivity();
        SessionManager session = new SessionManager(requireContext());

        TextView tvUserName = view.findViewById(R.id.tvUserName);
        TextView tvAvatar = view.findViewById(R.id.tvAvatar);
        tvUserName.setText(session.getName());
        tvAvatar.setText(session.getInitials());
        tvAvatar.setOnClickListener(v -> openProfile());

        view.findViewById(R.id.btnShopNow).setOnClickListener(v -> host.openCategory(null));
        view.findViewById(R.id.tvSearch).setOnClickListener(v -> host.openCategory(null));

        for (int i = 0; i < CARD_IDS.length; i++) {
            final int index = i;
            view.findViewById(CARD_IDS[i]).setOnClickListener(v -> {
                if (index < CATEGORIES.length) {
                    host.openCategory(CATEGORIES[index]);
                } else if (index == CATEGORIES.length) {
                    host.openTab(DashboardActivity.TAB_CART);
                } else {
                    openProfile();
                }
            });
        }
    }

    private void openProfile() {
        // Explicit intent: Dashboard -> Profile
        startActivity(new Intent(requireContext(), ProfileActivity.class));
    }
}