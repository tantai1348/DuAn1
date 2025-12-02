package com.example.duan1.activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.duan1.R;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class DangKyActivity extends AppCompatActivity {

    private static final String TAG = "DangKyActivity";

    private EditText edtName, edtEmail, edtPassword1, edtPassword2;
    private Button btnRegister;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dangky);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        edtName = findViewById(R.id.edtName);
        edtEmail = findViewById(R.id.edtEmail);
        edtPassword1 = findViewById(R.id.edtPassword1);
        edtPassword2 = findViewById(R.id.edtPassword2);
        btnRegister = findViewById(R.id.btnRegister);

        btnRegister.setOnClickListener(v -> attemptRegistration());
    }

    private void attemptRegistration() {
        String name = edtName.getText().toString().trim();
        String email = edtEmail.getText().toString().trim();
        String password = edtPassword1.getText().toString().trim();
        String confirmPassword = edtPassword2.getText().toString().trim();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, "Vui lòng điền đầy đủ thông tin.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 6) {
            Toast.makeText(this, "Mật khẩu phải có ít nhất 6 ký tự.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, "Mật khẩu xác nhận không khớp.", Toast.LENGTH_SHORT).show();
            return;
        }

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser user = authResult.getUser();
                    if (user != null) {
                        saveUserDataToFirestore(user, name, password);
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Đăng ký Auth thất bại: ", e);
                    Toast.makeText(this,
                            "Đăng ký thất bại: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    private void saveUserDataToFirestore(FirebaseUser user, String name, String password) {
        // Ánh xạ dữ liệu đăng ký vào cấu trúc Firestore của bạn
        Map<String, Object> userData = new HashMap<>();
        userData.put("name", name);
        userData.put("email", user.getEmail());
        userData.put("password", password); // Lưu mật khẩu thô (như trong ảnh)
        userData.put("role", "customer"); // Vai trò mặc định cho người đăng ký mới

        // Gán giá trị mặc định cho các trường khác có trong cấu trúc Firestore
        userData.put("address", "");
        userData.put("birthDate", null); // Hoặc Timestamp.now()
        userData.put("phone", "");
        userData.put("username", ""); // Thường dùng email làm username

        db.collection("user").document(user.getUid())
                .set(userData)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Đăng ký thành công!", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(DangKyActivity.this, DangNhapActivity.class);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Lỗi khi lưu Firestore: ", e);
                    Toast.makeText(this,
                            "Lỗi hệ thống: Đăng ký thành công nhưng lưu thông tin thất bại.",
                            Toast.LENGTH_LONG).show();
                });
    }
}