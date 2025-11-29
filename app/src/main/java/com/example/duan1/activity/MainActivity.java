package com.example.duan1.activity;

import android.content.Intent; // Cần import Intent
import android.os.Bundle;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.example.duan1.R;
import com.example.duan1.fragment.HomeFragment;
import com.example.duan1.fragment.ProductFragment;
import com.example.duan1.fragment.CartFragment; // ✅ Bỏ comment (hoặc import) Fragment Giỏ hàng
// import com.example.duan1.fragment.UserFragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // ... (Code xử lý EdgeToEdge/WindowInsets giữ nguyên) ...
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });

        // Ánh xạ Bottom Navigation
        bottomNav = findViewById(R.id.bottomNav);

        //  Xử lý Intent đến từ các Activity khác (Ưu tiên)
        if (!handleIncomingIntent()) {
            // Nếu không có tín hiệu đặc biệt, thì tiếp tục xử lý bình thường

            // Xử lý sự kiện chọn tab
            bottomNav.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();

                if (itemId == R.id.nav_home) {
                    replaceFragment(new HomeFragment());
                    return true;
                } else if (itemId == R.id.nav_products) {
                    replaceFragment(new ProductFragment());
                    return true;
                } else if (itemId == R.id.nav_cart) {
                    replaceFragment(new CartFragment()); // ✅ Bỏ comment
                    return true;
                } else if (itemId == R.id.nav_user) {
                    replaceFragment(new com.example.duan1.fragment.ProfileFragment());
                    return true;
                }
                return false;
            });

            // Mặc định hiển thị HomeFragment khi mở app lần đầu
            if (savedInstanceState == null) {
                replaceFragment(new HomeFragment());
                bottomNav.setSelectedItemId(R.id.nav_home);
            }
        }
    }

    /**
     * Phương thức xử lý tín hiệu từ Intent để mở CartFragment.
     * @return true nếu Intent được xử lý (và không cần load mặc định).
     */
    private boolean handleIncomingIntent() {
        Intent intent = getIntent();
        String navigateTo = intent.getStringExtra("NAVIGATE_TO"); // Lấy tín hiệu

        if ("CART".equals(navigateTo)) {
            // Tín hiệu khớp với tín hiệu từ ProductDetailActivity!
            replaceFragment(new CartFragment()); // Mở Giỏ hàng

            // Đặt lại item được chọn trên BottomNav (nếu bạn có ID menu R.id.nav_cart)
            bottomNav.setSelectedItemId(R.id.nav_cart);

            // Xóa tín hiệu để tránh việc mở lại Giỏ hàng khi xoay màn hình
            intent.removeExtra("NAVIGATE_TO");
            return true;
        }
        return false;
    }

    // Hàm hỗ trợ chuyển đổi Fragment
    private void replaceFragment(Fragment fragment) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        // R.id.frame_layout là ID trong activity_main.xml
        fragmentTransaction.replace(R.id.frame_layout, fragment);
        fragmentTransaction.addToBackStack(null); // ✅ Thêm dòng này để người dùng có thể bấm back
        fragmentTransaction.commit();
    }
}