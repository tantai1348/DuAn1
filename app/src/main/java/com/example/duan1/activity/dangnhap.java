package com.example.duan1.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.duan1.R;

public class dangnhap extends AppCompatActivity {

    EditText edtEmail, edtPassword;
    Button btnLogin;
    Button btnRegister;
    TextView tvsignUp;

    String registeredEmail = "";
    String registeredPassword = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dangnhap);

        edtEmail = findViewById(R.id.edtUser);
        edtPassword = findViewById(R.id.edtPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);
        tvsignUp = findViewById(R.id.tvsignup);

        // Nhận email và password được đăng ký từ Main2Activity (nếu có)
        Intent intent = getIntent();
        if (intent != null) {
            registeredEmail = intent.getStringExtra("email");
            registeredPassword = intent.getStringExtra("password");
        }

        btnLogin.setOnClickListener(v -> {
            String email = edtEmail.getText().toString();
            String password = edtPassword.getText().toString();

            if (email.equals("1") && password.equals("1")) {
                Toast.makeText(dangnhap.this, "Đăng nhập thành công", Toast.LENGTH_SHORT).show();
                Intent intenttrangchu = new Intent(dangnhap.this, MainActivity.class);
                startActivity(intenttrangchu);
                finish(); // đóng màn đăng nhập
            } else {
                Toast.makeText(dangnhap.this, "Sai tài khoản hoặc mật khẩu", Toast.LENGTH_SHORT).show();
            }
        });


        btnRegister.setOnClickListener(view -> {
            startActivity(new Intent(dangnhap.this, dangky.class));
        });

        tvsignUp.setOnClickListener(view -> {
            startActivity(new Intent(dangnhap.this, dangky.class));
        });
    }
}