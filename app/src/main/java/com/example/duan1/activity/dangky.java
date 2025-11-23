package com.example.duan1.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.duan1.R;

public class dangky extends AppCompatActivity {

    EditText edtUser1, edtPassword1, edtPassword2;
    Button btnRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dangky);

        edtUser1 = findViewById(R.id.edtUser1);
        edtPassword1 = findViewById(R.id.edtPassword1);
        edtPassword2 = findViewById(R.id.edtPassword2);
        btnRegister = findViewById(R.id.btnRegister); // ánh xạ đúng

        btnRegister.setOnClickListener(v -> {
            String name = edtUser1.getText().toString().trim();
            String pass = edtPassword1.getText().toString().trim();
            String confirm = edtPassword2.getText().toString().trim();

            if (name.isEmpty() || pass.isEmpty() || confirm.isEmpty()) {
                Toast.makeText(this, "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            } else if (!pass.equals(confirm)) {
                Toast.makeText(this, "Mật khẩu không khớp", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Đăng ký thành công", Toast.LENGTH_SHORT).show();

                // Truyền email và password sang Main1Activity
                Intent intent = new Intent(dangky.this, dangnhap.class);
                intent.putExtra("email", name);
                intent.putExtra("password", pass);
                startActivity(intent);
                finish();
            }
        });
    }
}