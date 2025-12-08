package com.example.duan1.activity.admin;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.duan1.R;
import com.example.duan1.dao.CategoryDAO;
import com.example.duan1.dao.FirestoreCallback;
import com.example.duan1.model.Category;

public class AddOrEditCategoryActivity extends AppCompatActivity {

    private EditText edtName, edtImage;
    private Button btnSave, btnCancel;
    private TextView tvHeader;
    private ImageView btnBack;

    private CategoryDAO dao;
    private Category categoryToEdit = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_category);

        dao = new CategoryDAO();
        initUi();

        // Kiểm tra xem có dữ liệu truyền qua để Sửa không
        if (getIntent().hasExtra("CATEGORY_DATA")) {
            categoryToEdit = (Category) getIntent().getSerializableExtra("CATEGORY_DATA");
            fillData();
        } else {
            tvHeader.setText("Thêm Danh Mục Mới");
            btnSave.setText("Lưu Danh Mục");
        }

        setupListeners();
    }

    private void initUi() {
        edtName = findViewById(R.id.edtName);
        edtImage = findViewById(R.id.edtImage);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);
        tvHeader = findViewById(R.id.tvHeader);

        // Bạn chưa có ID này trong XML cũ, hãy thêm vào hoặc dùng logic btnBack nếu có
        // Nếu trong XML chưa có ID btnBack, hãy thêm vào hoặc xóa dòng này
        // (Trong XML cũ bạn gửi không có btnBack ở top header, mình giả sử bạn dùng btnCancel)
    }

    private void fillData() {
        if (categoryToEdit != null) {
            tvHeader.setText("Cập Nhật Danh Mục");
            btnSave.setText("Cập nhật");
            edtName.setText(categoryToEdit.getName());
            edtImage.setText(categoryToEdit.getImageUrl());
        }
    }

    private void setupListeners() {
        btnCancel.setOnClickListener(v -> finish());

        btnSave.setOnClickListener(v -> handleSave());
    }

    private void handleSave() {
        String name = edtName.getText().toString().trim();
        String img = edtImage.getText().toString().trim();

        if (name.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập tên danh mục!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Tạo object mới
        Category newCategory = new Category();
        newCategory.setName(name);
        newCategory.setImageUrl(img);

        // LOGIC QUAN TRỌNG: Xác định ID
        if (categoryToEdit != null) {
            // Chế độ Sửa: Giữ nguyên ID cũ
            newCategory.setId(categoryToEdit.getId());
        } else {
            // Chế độ Thêm: ID là null để DAO tự sinh mới
            newCategory.setId(null);
        }

        dao.insertOrUpdate(newCategory, new FirestoreCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                String msg = (categoryToEdit != null) ? "Cập nhật thành công!" : "Thêm mới thành công!";
                Toast.makeText(AddOrEditCategoryActivity.this, msg, Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(AddOrEditCategoryActivity.this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}