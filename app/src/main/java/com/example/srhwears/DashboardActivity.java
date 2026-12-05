package com.example.srhwears;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

/**
 * Main screen after login.
 * - Toolbar with options menu (search, sort, reset, logout)
 * - Tab navigation (TabLayout + ViewPager2): Home | Products | Favorites | Cart
 * - Navigation drawer (NavigationView)
 */
public class DashboardActivity extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener {

    public static final int TAB_HOME = 0;
    public static final int TAB_PRODUCTS = 1;
    public static final int TAB_FAVORITES = 2;
    public static final int TAB_CART = 3;

    private static final int[] TAB_TITLES = {
            R.string.tab_home, R.string.tab_products, R.string.tab_favorites, R.string.tab_cart
    };
    private static final int[] TAB_NAV_IDS = {
            R.id.nav_home, R.id.nav_products, R.id.nav_favorites, R.id.nav_cart
    };

    private DrawerLayout drawerLayout;
    private NavigationView navView;
    private ViewPager2 viewPager;
    private ShopViewModel vm;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        session = new SessionManager(this);
        vm = new ViewModelProvider(this).get(ShopViewModel.class);

        // ----- Toolbar + drawer toggle -----
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawerLayout);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar,
                R.string.nav_open, R.string.nav_close);
        toggle.getDrawerArrowDrawable().setColor(
                ContextCompat.getColor(this, R.color.text_primary));
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // ----- Navigation drawer -----
        navView = findViewById(R.id.navView);
        navView.setNavigationItemSelectedListener(this);
        TextView tvNavAvatar = navView.getHeaderView(0).findViewById(R.id.tvNavAvatar);
        TextView tvNavName = navView.getHeaderView(0).findViewById(R.id.tvNavName);
        TextView tvNavEmail = navView.getHeaderView(0).findViewById(R.id.tvNavEmail);
        tvNavAvatar.setText(session.getInitials());
        tvNavName.setText(session.getName());
        tvNavEmail.setText(session.getEmail());

        // ----- Tabs -----
        viewPager = findViewById(R.id.viewPager);
        TabLayout tabLayout = findViewById(R.id.tabLayout);
        viewPager.setAdapter(new PagerAdapter(this));
        viewPager.setOffscreenPageLimit(TAB_TITLES.length);
        new TabLayoutMediator(tabLayout, viewPager,
                (tab, position) -> tab.setText(TAB_TITLES[position])).attach();

        // Keep the drawer highlight in sync with the selected tab
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                navView.setCheckedItem(TAB_NAV_IDS[position]);
            }
        });

        // Back button closes the drawer first
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    // ---------- helpers used by the fragments ----------

    public void openTab(int tab) {
        viewPager.setCurrentItem(tab, true);
    }

    /** Opens the Products tab, optionally filtered by category (null = all). */
    public void openCategory(String category) {
        vm.setCategory(category);
        openTab(TAB_PRODUCTS);
    }

    // ---------- Options menu ----------

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_options, menu);

        MenuItem searchItem = menu.findItem(R.id.action_search);
        SearchView searchView = (SearchView) searchItem.getActionView();
        if (searchView != null) {
            searchView.setQueryHint(getString(R.string.search_hint));
            searchView.setOnSearchClickListener(v -> openTab(TAB_PRODUCTS));
            searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                @Override
                public boolean onQueryTextSubmit(String query) {
                    vm.setQuery(query);
                    return true;
                }

                @Override
                public boolean onQueryTextChange(String newText) {
                    vm.setQuery(newText);
                    return true;
                }
            });
        }
        searchItem.setOnActionExpandListener(new MenuItem.OnActionExpandListener() {
            @Override
            public boolean onMenuItemActionExpand(@NonNull MenuItem item) {
                return true;
            }

            @Override
            public boolean onMenuItemActionCollapse(@NonNull MenuItem item) {
                vm.setQuery("");
                return true;
            }
        });
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.sort_default) {
            item.setChecked(true);
            vm.setSort(ShopViewModel.SORT_DEFAULT);
            openTab(TAB_PRODUCTS);
        } else if (id == R.id.sort_price_low) {
            item.setChecked(true);
            vm.setSort(ShopViewModel.SORT_PRICE_LOW);
            openTab(TAB_PRODUCTS);
        } else if (id == R.id.sort_price_high) {
            item.setChecked(true);
            vm.setSort(ShopViewModel.SORT_PRICE_HIGH);
            openTab(TAB_PRODUCTS);
        } else if (id == R.id.sort_name) {
            item.setChecked(true);
            vm.setSort(ShopViewModel.SORT_NAME);
            openTab(TAB_PRODUCTS);
        } else if (id == R.id.action_clear_filter) {
            vm.setCategory(null);
        } else if (id == R.id.action_reset) {
            vm.resetData();
            Toast.makeText(this, R.string.msg_data_reset, Toast.LENGTH_SHORT).show();
        } else if (id == R.id.action_logout) {
            confirmLogout();
        } else {
            return super.onOptionsItemSelected(item);
        }
        return true;
    }

    // ---------- Navigation drawer ----------

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_home) {
            openTab(TAB_HOME);
        } else if (id == R.id.nav_products) {
            vm.setCategory(null);
            openTab(TAB_PRODUCTS);
        } else if (id == R.id.nav_favorites) {
            openTab(TAB_FAVORITES);
        } else if (id == R.id.nav_cart) {
            openTab(TAB_CART);
        } else if (id == R.id.nav_profile) {
            // Explicit intent: Dashboard -> Profile
            startActivity(new Intent(this, ProfileActivity.class));
        } else if (id == R.id.nav_about) {
            new MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.about_title)
                    .setMessage(R.string.about_message)
                    .setPositiveButton(R.string.ok, null)
                    .show();
        } else if (id == R.id.nav_logout) {
            confirmLogout();
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    private void confirmLogout() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.logout_title)
                .setMessage(R.string.logout_message)
                .setPositiveButton(R.string.btn_logout, (d, which) -> {
                    session.logout();
                    Toast.makeText(this, R.string.msg_logged_out, Toast.LENGTH_SHORT).show();
                    // Explicit intent: Dashboard -> Login (clear back stack)
                    Intent intent = new Intent(this, LoginActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    // ---------- ViewPager2 adapter ----------

    private static class PagerAdapter extends FragmentStateAdapter {

        PagerAdapter(@NonNull FragmentActivity activity) {
            super(activity);
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            if (position == TAB_PRODUCTS) return new ProductsFragment();
            if (position == TAB_FAVORITES) return new FavoritesFragment();
            if (position == TAB_CART) return new CartFragment();
            return new HomeFragment();
        }

        @Override
        public int getItemCount() {
            return TAB_TITLES.length;
        }
    }
}