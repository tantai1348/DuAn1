package com.example.duan1.activity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Build;
import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.example.duan1.R;
import com.example.duan1.fragment.CartFragment;
import com.example.duan1.fragment.HomeFragment;
import com.example.duan1.fragment.ProductFragment;
import com.example.duan1.fragment.ProfileFragment;
import com.example.duan1.fragment.ReviewFragment;
import com.example.duan1.fragment.ProductListToReviewFragment;
import com.example.duan1.fragment.ProductReviewsListFragment;
import com.example.duan1.model.Product;
import com.example.duan1.model.DBManager; // 👈 IMPORT DBManager

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

import java.io.Serializable;
import java.util.List;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;
    private static final int FRAGMENT_CONTAINER_ID = R.id.frame_layout;
    private static final String DEFAULT_CUSTOMER_ID = "CUST_KH_123";
    private static final String DEFAULT_INVOICE_ID = "INV_DUMMY_MOCK";


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // ⭐ BƯỚC QUAN TRỌNG: KHỞI TẠO DBManager VỚI Context
        // Điều này cho phép DBManager sử dụng SharedPreferences để lưu trữ đánh giá bền vững
        DBManager.initialize(this);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });

        bottomNav = findViewById(R.id.bottomNav);

        if (savedInstanceState == null) {
            if (!handleIncomingIntent(getIntent())) {
                replaceFragment(new HomeFragment(), false);
                bottomNav.setSelectedItemId(R.id.nav_home);
            }
        }

        setupBottomNavListener();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleIncomingIntent(intent);
    }

    private void setupBottomNavListener() {
        bottomNav.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull android.view.MenuItem item) {
                int itemId = item.getItemId();

                if (itemId == R.id.nav_home) {
                    replaceFragment(new HomeFragment(), false);
                    return true;
                } else if (itemId == R.id.nav_products) {
                    replaceFragment(new ProductFragment(), false);
                    return true;
                } else if (itemId == R.id.nav_cart) {
                    replaceFragment(new CartFragment(), false);
                    return true;
                } else if (itemId == R.id.nav_user) {
                    replaceFragment(new ProfileFragment(), false);
                    return true;
                }
                return false;
            }
        });
    }

    private boolean handleIncomingIntent(Intent intent) {
        String navigateTo = intent.getStringExtra("NAVIGATE_TO");

        if (navigateTo == null) return false;

        boolean handled = false;

        // Lấy dữ liệu cần thiết cho các Fragment
        Product productToReview = getProductSerializable(intent, "PRODUCT_DATA");
        String invoiceId = intent.getStringExtra("INVOICE_ID");
        String customerId = intent.getStringExtra("CUSTOMER_ID");


        switch (navigateTo) {
            case "PRODUCT_LIST_TO_REVIEW":
                replaceFragment(ProductListToReviewFragment.newInstance(), true);
                bottomNav.setSelectedItemId(R.id.nav_user);
                handled = true;
                break;

            case "REVIEWS_LIST":
                if (productToReview != null) {
                    ProductReviewsListFragment reviewsListFragment = ProductReviewsListFragment.newInstance(productToReview);
                    replaceFragment(reviewsListFragment, true);
                    handled = true;
                }
                break;

            case "REVIEW":
                if (productToReview != null) {
                    String finalInvoiceId = (invoiceId != null) ? invoiceId : DEFAULT_INVOICE_ID;
                    String finalCustomerId = (customerId != null) ? customerId : DEFAULT_CUSTOMER_ID;

                    ReviewFragment reviewFragment = ReviewFragment.newInstance(productToReview, finalInvoiceId, finalCustomerId);
                    replaceFragment(reviewFragment, true);
                    handled = true;
                }
                break;

            case "CART":
                replaceFragment(new CartFragment(), false);
                bottomNav.setSelectedItemId(R.id.nav_cart);
                handled = true;
                break;
        }

        if (handled) {
            // Xóa các extra sau khi đã xử lý
            intent.removeExtra("NAVIGATE_TO");
            intent.removeExtra("PRODUCT_DATA");
            intent.removeExtra("PRODUCTS_TO_REVIEW");
            intent.removeExtra("INVOICE_ID");
            intent.removeExtra("CUSTOMER_ID");
        }

        return handled;
    }

    /**
     * Lấy Product List từ Intent, xử lý lỗi deprecated/unchecked.
     */
    private List<Product> getProductListSerializable(Intent intent, String key) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            @SuppressWarnings("unchecked")
            List<Product> list = (List<Product>) intent.getSerializableExtra(key);
            return (list != null) ? list : new ArrayList<>();
        } else {
            @SuppressWarnings("unchecked")
            Serializable serializable = intent.getSerializableExtra(key);
            if (serializable instanceof List) {
                return (List<Product>) serializable;
            }
            return new ArrayList<>();
        }
    }


    /**
     * Phương thức tiện ích để lấy Product từ Intent một cách an toàn.
     */
    private Product getProductSerializable(Intent intent, String key) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return intent.getSerializableExtra(key, Product.class);
        } else {
            @SuppressWarnings("deprecation")
            Serializable serializable = intent.getSerializableExtra(key);
            if (serializable instanceof Product) {
                return (Product) serializable;
            }
            return null;
        }
    }

    private void replaceFragment(Fragment fragment, boolean addToBackStack) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();

        fragmentTransaction.replace(FRAGMENT_CONTAINER_ID, fragment);

        if (addToBackStack) {
            fragmentTransaction.addToBackStack(fragment.getClass().getSimpleName());
        } else {
            // Xóa hết các Fragment trong back stack khi chuyển về các màn hình chính
            fragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
        }

        fragmentTransaction.commit();
    }
}