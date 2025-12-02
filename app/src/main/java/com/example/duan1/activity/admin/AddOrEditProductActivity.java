package com.example.duan1.activity.admin;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.duan1.R;
import com.example.duan1.dao.FirestoreCallback;
import com.example.duan1.dao.ProductDAO;
import com.example.duan1.model.Product;

public class AddOrEditProductActivity extends AppCompatActivity {

    // Khai báo View
    private EditText edtName, edtBrand, edtPrice, edtQuantity, edtImageUrl, edtDescription;
    private Button btnSave;
    private TextView tvHeader;
    private ImageView btnBack;

    // Khai báo Logic
    private ProductDAO productDAO;
    private Product productToEdit = null; // Biến này null nghĩa là đang Thêm Mới

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_or_edit_product);

        // 1. Khởi tạo DAO
        productDAO = new ProductDAO();

        // 2. Ánh xạ View
        initUi();

        // 3. Kiểm tra Intent: Có dữ liệu truyền sang không?
        if (getIntent().hasExtra("PRODUCT_DATA")) {
            // Có dữ liệu -> Đây là chế độ SỬA (EDIT)
            productToEdit = (Product) getIntent().getSerializableExtra("PRODUCT_DATA");
            fillData(); // Điền dữ liệu cũ vào ô nhập
        } else {
            // Không có dữ liệu -> Đây là chế độ THÊM MỚI (ADD)
            tvHeader.setText("Thêm sản phẩm mới");
            btnSave.setText("Lưu sản phẩm");
        }

        // 4. Sự kiện nút Back
        btnBack.setOnClickListener(v -> finish());

        // 5. Sự kiện nút Lưu
        btnSave.setOnClickListener(v -> saveProduct());
    }

    private void initUi() {
        btnBack = findViewById(R.id.btnBack);
        tvHeader = findViewById(R.id.tvHeader);
        edtName = findViewById(R.id.edtName);
        edtBrand = findViewById(R.id.edtBrand);
        edtPrice = findViewById(R.id.edtPrice);
        edtQuantity = findViewById(R.id.edtQuantity);
        edtImageUrl = findViewById(R.id.edtImageUrl);
        edtDescription = findViewById(R.id.edtDescription);
        btnSave = findViewById(R.id.btnSave);
    }

    // Hàm điền dữ liệu cũ vào form (Dùng cho Edit)
    private void fillData() {
        if (productToEdit == null) return;

        tvHeader.setText("Cập nhật sản phẩm");
        btnSave.setText("Cập nhật");

        edtName.setText(productToEdit.getProductName());
        edtBrand.setText(productToEdit.getBrand());
        // Chuyển số thành chuỗi để hiển thị
        edtPrice.setText(String.valueOf(productToEdit.getPrice()));
        edtQuantity.setText(String.valueOf(productToEdit.getQuantity()));
        edtImageUrl.setText(productToEdit.getImageUrl());
        edtDescription.setText(productToEdit.getDescription());
    }

    // Hàm xử lý Lưu
    private void saveProduct() {
        // 1. Lấy dữ liệu từ ô nhập
        String name = edtName.getText().toString().trim();
        String brand = edtBrand.getText().toString().trim();
        String priceStr = edtPrice.getText().toString().trim();
        String quantityStr = edtQuantity.getText().toString().trim();
        String imageUrl = edtImageUrl.getText().toString().trim();
        String desc = edtDescription.getText().toString().trim();

        // 2. Validate cơ bản
        if (name.isEmpty() || priceStr.isEmpty()) {
            Toast.makeText(this, "Tên và Giá không được để trống", Toast.LENGTH_SHORT).show();
            return;
        }

        // 3. Tạo object Product mới
        Product newProduct = new Product();
        newProduct.setProductName(name);
        newProduct.setBrand(brand);
        newProduct.setImageUrl(imageUrl);
        newProduct.setDescription(desc);

        // Xử lý chuyển đổi số (try-catch để tránh lỗi nếu người dùng nhập chữ)
        try {
            newProduct.setPrice(Double.parseDouble(priceStr));
            newProduct.setQuantity(Integer.parseInt(quantityStr));
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Giá và Số lượng phải là số hợp lệ", Toast.LENGTH_SHORT).show();
            return;
        }

        // 4. Xử lý ID (Quan trọng nhất)
        if (productToEdit != null) {
            // Nếu đang sửa -> Phải giữ nguyên ID cũ để nó ghi đè
            newProduct.setId(productToEdit.getId());
        } else {
            // Nếu thêm mới -> Để null, DAO sẽ tự sinh ID
            newProduct.setId(null);
        }

        // 5. Gọi DAO để lưu
        productDAO.insertOrUpdateProduct(newProduct, new FirestoreCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                String msg = (productToEdit == null) ? "Thêm mới thành công!" : "Cập nhật thành công!";
                Toast.makeText(AddOrEditProductActivity.this, msg, Toast.LENGTH_SHORT).show();
                finish(); // Đóng màn hình này để quay về danh sách
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(AddOrEditProductActivity.this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}