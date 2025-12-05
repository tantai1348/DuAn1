package com.example.duan1;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.duan1.model.OrderItem;
import com.example.duan1.model.Product; // Cần import lớp Product nếu OrderItem cần nó
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class CartManager {

    private static final String PREF_NAME = "CartPrefs";
    private static final String KEY_CART_LIST = "current_cart_list";
    private static CartManager instance;

    private List<OrderItem> cartList;
    private final Gson gson = new Gson();

    private CartManager() {
        cartList = new ArrayList<>();
    }

    public static synchronized CartManager getInstance() {
        if (instance == null) {
            instance = new CartManager();
        }
        return instance;
    }

    // Các phương thức loadCart và saveCart (Giữ nguyên)

    public void loadCart(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String json = prefs.getString(KEY_CART_LIST, null);

        if (json != null) {
            Type type = new TypeToken<List<OrderItem>>() {}.getType();
            List<OrderItem> loadedList = gson.fromJson(json, type);

            if (loadedList != null) {
                cartList = loadedList;
            } else {
                cartList = new ArrayList<>();
            }
        } else {
            cartList = new ArrayList<>();
        }
    }

    public void saveCart(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        List<OrderItem> itemsToSave = new ArrayList<>();
        for (OrderItem item : cartList) {
            if (item != null && item.getQuantity() > 0) {
                itemsToSave.add(item);
            }
        }

        String json = gson.toJson(itemsToSave);
        editor.putString(KEY_CART_LIST, json);
        editor.apply();
    }

    // --- CÁC PHƯƠNG THỨC XỬ LÝ LOGIC GIỎ HÀNG BỔ SUNG ---

    /**
     * Thêm sản phẩm vào giỏ hàng hoặc tăng số lượng nếu đã tồn tại.
     */
    public void addItem(Product product, int quantity, Context context) {
        if (product == null || quantity <= 0) return;

        boolean found = false;
        for (OrderItem item : cartList) {
            // 1. Logic Tăng số lượng (Đúng)
            if (item.getProduct() != null && item.getProduct().getId().equals(product.getId())) {
                item.increaseQuantity(); // Giả sử OrderItem có hàm tăng số lượng để cập nhật tổng giá
                found = true;
                break;
            }
        }

        if (!found) {
            // 2. Logic Thêm mới (CẦN SỬA)

            // Tính tổng giá ban đầu
            double initialTotalPrice = product.getPrice() * quantity;

            // Sử dụng constructor phù hợp với OrderItem.java bạn đã cung cấp:
            // Constructor: public OrderItem(Product product, int quantity, String volume, double totalPrice)

            OrderItem newItem = new OrderItem(
                    product,                        // 1. Product (Đối tượng Product)
                    quantity,                       // 2. Quantity (Số lượng)
                    "N/A",            // 3. Volume (Lấy từ Product)
                    initialTotalPrice               // 4. TotalPrice (Tổng giá)
            );
            cartList.add(newItem);
        }

        // ✅ Lưu thay đổi vào SharedPreferences
        saveCart(context);
    }

// ⚠️ LƯU Ý: Tôi đã giả định rằng bạn có các phương thức sau trong Product.java:
// product.getPrice()
// product.getVolume()
// product.getId()
//
// Và các phương thức sau trong OrderItem.java:
// item.increaseQuantity() (đã được sửa để tự động cập nhật total price)

    /**
     * Xóa một OrderItem khỏi giỏ hàng dựa trên Product ID.
     */
    public void removeItem(String productId, Context context) {
        if (productId == null || productId.isEmpty()) return;

        OrderItem itemToRemove = null;
        for (OrderItem item : cartList) {
            if (item.getProduct() != null && item.getProduct().getId().equals(productId)) {
                itemToRemove = item;
                break;
            }
        }

        if (itemToRemove != null) {
            cartList.remove(itemToRemove);
            // ✅ Lưu thay đổi vào SharedPreferences
            saveCart(context);
        }
    }

    // --- Getters and Utility Methods (Giữ nguyên) ---

    public List<OrderItem> getCartList() {
        return cartList;
    }

    public void clearCart(Context context) {
        cartList.clear();
        saveCart(context);
    }

    public double getTotalPrice() {
        double total = 0;
        for (OrderItem item : cartList) {
            total += item.getTotalPrice();
        }
        return total;
    }
}