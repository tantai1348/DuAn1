package com.example.duan1.activity.admin;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.example.duan1.R;
import com.example.duan1.fragment.ProfileFragment;
import com.example.duan1.fragment.admin.AdminCustomerFragment;
import com.example.duan1.fragment.admin.AdminHomeFragment;
import com.example.duan1.fragment.admin.AdminProductFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class AdminActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavAdmin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_admin);

        bottomNavAdmin = findViewById(R.id.bottomNavAdmin);

        // Xử lý sự kiện chọn tab Bottom Navigation
        bottomNavAdmin.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_admin_home) {
                replaceFragment(new AdminHomeFragment());
                return true;
            } else if (itemId == R.id.nav_admin_product) {
                replaceFragment(new AdminProductFragment());
                return true;
            } else if (itemId == R.id.nav_admin_customer) {
                replaceFragment(new AdminCustomerFragment());
                return true;
            } else if (itemId == R.id.nav_admin_profile) {
                replaceFragment(new ProfileFragment()); // Admin dùng chung profile với user
                return true;
            }
            return false;
        });

        // Mặc định hiển thị Home khi mở app
        if (savedInstanceState == null) {
            replaceFragment(new AdminHomeFragment());
            bottomNavAdmin.setSelectedItemId(R.id.nav_admin_home);
        }
    }
    private void replaceFragment(Fragment fragment) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.replace(R.id.frame_layout_admin, fragment);
        fragmentTransaction.commit();
    }

    public void replaceFragmentWithBackStack(Fragment fragment) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.replace(R.id.frame_layout_admin, fragment);
        fragmentTransaction.addToBackStack(null); // Lưu trạng thái
        fragmentTransaction.commit();
    }
}