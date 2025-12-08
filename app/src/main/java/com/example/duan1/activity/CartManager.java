package com.example.duan1.activity;

import com.example.duan1.model.OrderItem;
import com.example.duan1.model.Product;

import java.util.ArrayList;
import java.util.List;

public class CartManager {

    // Danh sách giỏ hàng lưu trữ Static (Sống xuyên suốt ứng dụng)
    private static final List<OrderItem> cartList = new ArrayList<>();

    // Lấy danh sách hiện tại
    public static List<OrderItem> getCartList() {
        return cartList;
    }

    /**
     * Logic thêm vào giỏ hàng:
     * - Nếu trùng ID và trùng Size -> Cộng dồn số lượng.
     * - Nếu khác -> Thêm mới.
     */
    public static void addToCart(Product product, int quantity, String size) {
        for (OrderItem item : cartList) {
            boolean sameId = item.getProductId().equals(product.getId());
            // Kiểm tra null cho size để tránh lỗi
            String itemSize = item.getVolume() != null ? item.getVolume() : "";
            String newSize = size != null ? size : "";
            boolean sameSize = itemSize.equals(newSize);

            if (sameId && sameSize) {
                // Đã tồn tại -> Cộng dồn số lượng
                item.setQuantity(item.getQuantity() + quantity);
                return;
            }
        }

        // Nếu chưa có -> Thêm mới
        OrderItem newItem = new OrderItem(product, quantity, size);
        cartList.add(newItem);
    }

    // Xóa sản phẩm
    public static void removeFromCart(int position) {
        if (position >= 0 && position < cartList.size()) {
            cartList.remove(position);
        }
    }

    // Tính tổng tiền
    public static double getTotalPrice() {
        double total = 0;
        for (OrderItem item : cartList) {
            total += item.getTotal();
        }
        return total;
    }

    // Xóa sạch giỏ hàng
    public static void clearCart() {
        cartList.clear();
    }
}