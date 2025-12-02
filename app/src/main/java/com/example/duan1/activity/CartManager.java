package com.example.duan1.activity;


import com.example.duan1.model.OrderItem;
import java.util.ArrayList;
import java.util.List;

public class CartManager {

    // Khai báo danh sách giỏ hàng static.
    // Đây là nơi chung để lưu trữ dữ liệu giỏ hàng mà mọi màn hình đều có thể truy cập.
    public static List<OrderItem> cartList = new ArrayList<>();

    /**
     * Phương thức xóa toàn bộ sản phẩm khỏi giỏ hàng
     */
    public static void clearCart() {
        cartList.clear();
    }

    /**
     * Phương thức tính tổng tiền của giỏ hàng
     */
    public static double getTotalPrice() {
        double total = 0;
        for (OrderItem item : cartList) {
            total += item.getTotal();
        }
        return total;
    }
}