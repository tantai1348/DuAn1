package com.example.duan1.activity.admin;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.duan1.R;
import com.example.duan1.dao.FirestoreCallback;
import com.example.duan1.dao.UserDAO;
import com.example.duan1.model.User;

public class AddOrEditCustomerActivity extends AppCompatActivity {

    private EditText edtName, edtEmail, edtPassword, edtPhone, edtAddress;
    private Button btnSave;
    private TextView tvHeader;
    private ImageView btnBack;

    private UserDAO userDAO;
    private User userToEdit = null; // Nếu khác null -> Đang sửa

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_or_edit_customer);

        userDAO = new UserDAO();
        initUi();

        // Kiểm tra Intent xem có phải chế độ SỬA không
        if (getIntent().hasExtra("USER_DATA")) {
            userToEdit = (User) getIntent().getSerializableExtra("USER_DATA");
            fillDataForEdit();
        } else {
            tvHeader.setText("Thêm Khách Hàng");
            edtPassword.setVisibility(View.VISIBLE); // Hiện pass để tạo mới
        }

        btnBack.setOnClickListener(v -> finish());
        btnSave.setOnClickListener(v -> handleSave());
    }

    private void initUi() {
        btnBack = findViewById(R.id.btnBack);
        tvHeader = findViewById(R.id.tvHeader);
        edtName = findViewById(R.id.edtName);
        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);
        edtPhone = findViewById(R.id.edtPhone);
        edtAddress = findViewById(R.id.edtAddress);
        btnSave = findViewById(R.id.btnSave);
    }

    private void fillDataForEdit() {
        tvHeader.setText("Cập nhật thông tin");
        btnSave.setText("Cập nhật");

        edtName.setText(userToEdit.getName());
        edtEmail.setText(userToEdit.getEmail());
        edtPhone.setText(userToEdit.getPhone());
        edtAddress.setText(userToEdit.getAddress());

        // Không cho sửa Email và Pass khi đang Edit để tránh lỗi dữ liệu
        edtEmail.setEnabled(false);
        edtEmail.setAlpha(0.5f);
        edtPassword.setVisibility(View.GONE);
    }

    private void handleSave() {
        String name = edtName.getText().toString().trim();
        String email = edtEmail.getText().toString().trim();
        String pass = edtPassword.getText().toString().trim();
        String phone = edtPhone.getText().toString().trim();
        String address = edtAddress.getText().toString().trim();

        if (name.isEmpty() || email.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập Tên và Email", Toast.LENGTH_SHORT).show();
            return;
        }

        // Tạo object User
        User newUser = new User();
        newUser.setName(name);
        newUser.setEmail(email);
        newUser.setPhone(phone);
        newUser.setAddress(address);
        newUser.setRole("customer");

        if (userToEdit != null) {
            // --- LOGIC SỬA ---
            newUser.setId(userToEdit.getId()); // Giữ nguyên ID
            userDAO.updateUser(newUser, new FirestoreCallback<Void>() {
                @Override
                public void onSuccess(Void result) {
                    Toast.makeText(AddOrEditCustomerActivity.this, "Cập nhật thành công!", Toast.LENGTH_SHORT).show();
                    finish();
                }
                @Override
                public void onFailure(Exception e) {
                    Toast.makeText(AddOrEditCustomerActivity.this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            // --- LOGIC THÊM MỚI ---
            if (pass.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập mật khẩu", Toast.LENGTH_SHORT).show();
                return;
            }
            newUser.setPassword(pass); // Lưu pass (Lưu ý: Chỉ lưu DB, chưa tạo Auth)

            userDAO.addNewCustomer(newUser, new FirestoreCallback<Void>() {
                @Override
                public void onSuccess(Void result) {
                    Toast.makeText(AddOrEditCustomerActivity.this, "Thêm khách hàng thành công!", Toast.LENGTH_SHORT).show();
                    finish();
                }
                @Override
                public void onFailure(Exception e) {
                    Toast.makeText(AddOrEditCustomerActivity.this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
}