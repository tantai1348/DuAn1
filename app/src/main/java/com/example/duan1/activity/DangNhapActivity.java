package com.example.duan1.activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.duan1.R;
import com.example.duan1.activity.admin.AdminActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentSnapshot;

public class DangNhapActivity extends AppCompatActivity {

    private static final String TAG = "DangNhapActivity";

    private EditText edtEmail, edtPassword;
    private Button btnLogin, btnRegister;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dangnhap);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        edtEmail = findViewById(R.id.edtUser);
        edtPassword = findViewById(R.id.edtPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);

        btnLogin.setOnClickListener(v -> loginUser());

        // CHỈNH SỬA: Dùng tên class DangKyActivity
        btnRegister.setOnClickListener(v -> {
            startActivity(new Intent(DangNhapActivity.this, DangKyActivity.class));
        });
    }

    private void loginUser() {
        String email = edtEmail.getText().toString().trim();
        String password = edtPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }

        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    String uid = authResult.getUser().getUid();
                    checkUserRoleAndRedirect(uid);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Đăng nhập Auth thất bại: ", e);
                    Toast.makeText(this, "Đăng nhập thất bại: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void checkUserRoleAndRedirect(String uid) {
        db.collection("user").document(uid).get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        handleRole(doc);
                    } else {
                        Log.w(TAG, "Không tìm thấy thông tin user trong Firestore.");
                        Toast.makeText(this, "Không tìm thấy thông tin user", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Lỗi đọc Firestore: ", e);
                    Toast.makeText(this, "Lỗi hệ thống khi kiểm tra quyền truy cập", Toast.LENGTH_SHORT).show();
                });
    }

    private void handleRole(DocumentSnapshot doc) {
        // Lấy giá trị trường 'role'
        String role = doc.getString("role");
        Intent intent;

        if ("admin".equals(role)) {
            intent = new Intent(DangNhapActivity.this, AdminActivity.class);
        } else {
            intent = new Intent(DangNhapActivity.this, MainActivity.class);
        }

        startActivity(intent);
        finish();
    }
}