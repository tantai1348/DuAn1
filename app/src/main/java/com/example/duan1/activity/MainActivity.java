package com.example.duan1.activity;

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
// import com.example.duan1.fragment.CartFragment; // Bỏ comment khi bạn đã tạo file này
// import com.example.duan1.fragment.UserFragment; // Bỏ comment khi bạn đã tạo file này

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Xử lý window insets (thanh trạng thái)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            // Chỉnh bottom = 0 để không bị khoảng trắng dưới BottomNav
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });

        // Ánh xạ Bottom Navigation
        bottomNav = findViewById(R.id.bottomNav);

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
                // replaceFragment(new CartFragment()); // Tạo Fragment này sau
                return true;
            } else if (itemId == R.id.nav_user) {
                // replaceFragment(new UserFragment()); // Tạo Fragment này sau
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

    // Hàm hỗ trợ chuyển đổi Fragment
    private void replaceFragment(Fragment fragment) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        // R.id.frame_layout là ID trong activity_main.xml
        fragmentTransaction.replace(R.id.frame_layout, fragment);
        fragmentTransaction.commit();
    }
}