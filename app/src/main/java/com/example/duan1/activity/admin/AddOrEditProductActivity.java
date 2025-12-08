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

import java.util.ArrayList;
import java.util.List;

public class AddOrEditProductActivity extends AppCompatActivity {

    // 1. Khai báo thêm edtSizes
    private EditText edtName, edtBrand, edtPrice, edtQuantity, edtImageUrl, edtDescription, edtSizes;
    private Button btnSave;
    private TextView tvHeader;
    private ImageView btnBack;

    private ProductDAO productDAO;
    private Product productToEdit = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_or_edit_product);

        productDAO = new ProductDAO();
        initUi();

        if (getIntent().hasExtra("PRODUCT_DATA")) {
            productToEdit = (Product) getIntent().getSerializableExtra("PRODUCT_DATA");
            fillData();
        } else {
            tvHeader.setText("Thêm sản phẩm mới");
            btnSave.setText("Lưu sản phẩm");
        }

        btnBack.setOnClickListener(v -> finish());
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

        // 2. Ánh xạ ô nhập Size
        edtSizes = findViewById(R.id.edtSizes);

        btnSave = findViewById(R.id.btnSave);
    }

    // Hàm điền dữ liệu cũ vào form (Chế độ Sửa)
    private void fillData() {
        if (productToEdit == null) return;

        tvHeader.setText("Cập nhật sản phẩm");
        btnSave.setText("Cập nhật");

        edtName.setText(productToEdit.getProductName());
        edtBrand.setText(productToEdit.getBrand());
        edtPrice.setText(String.valueOf(productToEdit.getPrice()));
        edtQuantity.setText(String.valueOf(productToEdit.getQuantity()));
        edtImageUrl.setText(productToEdit.getImageUrl());
        edtDescription.setText(productToEdit.getDescription());

        // 3. Xử lý hiển thị Size: List -> String
        // Ví dụ: ["50ml", "100ml"] -> "50ml, 100ml"
        List<String> sizes = productToEdit.getAvailableSizes();
        if (sizes != null && !sizes.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            for (String s : sizes) {
                sb.append(s).append(", ");
            }
            // Xóa dấu phẩy thừa ở cuối
            if (sb.length() > 2) {
                String result = sb.substring(0, sb.length() - 2);
                edtSizes.setText(result);
            } else {
                edtSizes.setText(sb.toString());
            }
        }
    }

    // Hàm xử lý Lưu
    private void saveProduct() {
        String name = edtName.getText().toString().trim();
        String brand = edtBrand.getText().toString().trim();
        String priceStr = edtPrice.getText().toString().trim();
        String quantityStr = edtQuantity.getText().toString().trim();
        String imageUrl = edtImageUrl.getText().toString().trim();
        String desc = edtDescription.getText().toString().trim();

        // Lấy chuỗi Size
        String sizesInput = edtSizes.getText().toString().trim();

        if (name.isEmpty() || priceStr.isEmpty()) {
            Toast.makeText(this, "Tên và Giá không được để trống", Toast.LENGTH_SHORT).show();
            return;
        }

        Product newProduct = new Product();
        newProduct.setProductName(name);
        newProduct.setBrand(brand);
        newProduct.setImageUrl(imageUrl);
        newProduct.setDescription(desc);

        try {
            newProduct.setPrice(Double.parseDouble(priceStr));
            newProduct.setQuantity(Integer.parseInt(quantityStr));
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Giá và Số lượng phải là số", Toast.LENGTH_SHORT).show();
            return;
        }

        // 4. Xử lý lưu Size: String -> List
        // Ví dụ: "50ml, 100ml" -> ["50ml", "100ml"]
        List<String> sizeList = new ArrayList<>();
        if (!sizesInput.isEmpty()) {
            // Cắt chuỗi bằng dấu phẩy
            String[] parts = sizesInput.split(",");
            for (String part : parts) {
                // trim() để xóa khoảng trắng thừa (ví dụ: " 100ml" -> "100ml")
                sizeList.add(part.trim());
            }
        } else {
            // Nếu không nhập thì để list rỗng hoặc thêm size mặc định tùy bạn
            sizeList.add("Standard");
        }
        newProduct.setAvailableSizes(sizeList);


        // Logic giữ ID cũ (Sửa) hoặc ID null (Thêm mới)
        if (productToEdit != null) {
            newProduct.setId(productToEdit.getId());
        } else {
            newProduct.setId(null);
        }

        productDAO.insertOrUpdateProduct(newProduct, new FirestoreCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                String msg = (productToEdit == null) ? "Thêm mới thành công!" : "Cập nhật thành công!";
                Toast.makeText(AddOrEditProductActivity.this, msg, Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(AddOrEditProductActivity.this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}