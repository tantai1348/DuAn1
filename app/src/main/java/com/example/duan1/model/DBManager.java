package com.example.duan1.model;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Lớp giả lập quản lý kết nối và thao tác với cơ sở dữ liệu.
 * Sử dụng lưu trữ tạm thời (in-memory) cho Hóa đơn và Sản phẩm,
 * và SharedPreferences cho Review (để có tính bền vững).
 */
public class DBManager {

    private static DBManager instance;
    private static Context applicationContext;

    // --- CÁC HẰNG SỐ SHARED PREFERENCES ---
    private static final String PREF_NAME = "MyPerfumeAppPrefs";
    private static final String KEY_REVIEWS = "reviews_data";

    // --- CÁC DANH SÁCH LƯU TRỮ TẠM THỜI (IN-MEMORY) ---
    private final List<Invoice> mockInvoices = new ArrayList<>();
    private final List<InvoiceDetail> mockInvoiceDetails = new ArrayList<>();
    private final List<Review> mockReviews = new ArrayList<>();
    private final List<Product> mockProducts = new ArrayList<>();
    private final Set<String> reviewedItems = new HashSet<>();

    private static final String DEFAULT_CUSTOMER_ID = "CUST_KH_123";

    public static void initialize(Context context) {
        if (applicationContext == null) {
            applicationContext = context.getApplicationContext();
        }
        if (instance == null) {
            instance = new DBManager();
        }
    }

    private DBManager() {
        loadReviewsFromPrefs();

        // 1. Thêm dữ liệu sản phẩm giả lập
        mockProducts.add(new Product(
                "PROD_SAUVAGE", "Dior Sauvage", 990000.0, 9, "Nước hoa nam", "Dior",
                "https://i.imgur.com/example_dior.jpg", 4.8, 50, "C01", "S01", "Pháp",
                new ArrayList<>(Arrays.asList("50ml", "100ml"))));

        mockProducts.add(new Product(
                "PROD_NO5", "Chanel N°5", 750000.0, 4, "Nước hoa nữ", "Chanel",
                "https://i.imgur.com/example_chanel.jpg", 4.5, 30, "C02", "S01", "Pháp",
                new ArrayList<>(Arrays.asList("30ml", "75ml"))));

        // 2. Tải và thêm dữ liệu Review
        if (mockReviews.isEmpty()) {
            addDefaultMockReviews();
            saveReviewsToPrefs();
        }

        // 3. ĐÃ XÓA logic addDefaultMockInvoices() ở đây
    }

    // ĐÃ XÓA TOÀN BỘ HÀM addDefaultMockInvoices()

    private void addDefaultMockReviews() {
        Date now = new Date();
        mockReviews.add(new Review(UUID.randomUUID().toString(), "PROD_SAUVAGE", DEFAULT_CUSTOMER_ID, "Khách hàng A", 5.0, "Mùi hương nam tính, cuốn hút.", now));
        mockReviews.add(new Review(UUID.randomUUID().toString(), "PROD_NO5", DEFAULT_CUSTOMER_ID, "Khách hàng B", 4.5, "Sản phẩm chuẩn, thơm lâu.", new Date(now.getTime() - 86400000)));
    }


    public static synchronized DBManager getInstance() {
        if (instance == null) {
            throw new IllegalStateException("DBManager phải được khởi tạo bằng initialize(Context) trong Application/MainActivity.");
        }
        return instance;
    }

    // =========================================================
    // LOGIC XỬ LÝ SHARED PREFERENCES & REVIEW
    // =========================================================

    private void loadReviewsFromPrefs() {
        if (applicationContext == null) return;
        SharedPreferences prefs = applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String jsonReviews = prefs.getString(KEY_REVIEWS, null);

        if (jsonReviews != null) {
            try {
                Gson gson = new Gson();
                Type type = new TypeToken<List<Review>>() {}.getType();
                List<Review> loadedReviews = gson.fromJson(jsonReviews, type);
                if (loadedReviews != null) {
                    mockReviews.addAll(loadedReviews);
                }
            } catch (Exception e) {
                Log.e("DBManager", "Lỗi tải Reviews từ SharedPreferences: " + e.getMessage());
            }
        }
    }

    private void saveReviewsToPrefs() {
        if (applicationContext == null) return;
        SharedPreferences prefs = applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        Gson gson = new Gson();
        String jsonReviews = gson.toJson(mockReviews);
        editor.putString(KEY_REVIEWS, jsonReviews);
        editor.apply();
    }


    public synchronized boolean saveReview(Review review) {
        mockReviews.add(review);
        saveReviewsToPrefs();
        return true;
    }

    public synchronized boolean markProductAsReviewed(String invoiceId, String productId) {
        return true;
    }

    // =========================================================
    // ⚙️ LOGIC THAO TÁC HÓA ĐƠN & SẢN PHẨM
    // =========================================================

    public synchronized boolean saveProduct(Product product) {
        if (product == null || product.getId() == null) {
            return false;
        }

        boolean found = false;
        for (int i = 0; i < mockProducts.size(); i++) {
            if (mockProducts.get(i).getId().equals(product.getId())) {
                mockProducts.set(i, product);
                found = true;
                break;
            }
        }

        if (!found) {
            mockProducts.add(product);
        }

        return true;
    }

    public synchronized boolean addInvoice(Invoice invoice, List<InvoiceDetail> details) {
        if (invoice == null || details == null || details.isEmpty()) {
            return false;
        }

        mockInvoices.add(0, invoice);

        String targetId = invoice.getInvoiceId();
        for (InvoiceDetail detail : details) {
            detail.setInvoiceId(targetId);
            mockInvoiceDetails.add(detail);
        }

        return true;
    }

    public synchronized boolean updateInvoice(Invoice updatedInvoice, List<InvoiceDetail> newDetails) {
        if (updatedInvoice == null) return false;

        boolean invoiceFound = false;
        for (int i = 0; i < mockInvoices.size(); i++) {
            if (mockInvoices.get(i).getInvoiceId().equals(updatedInvoice.getInvoiceId())) {
                mockInvoices.set(i, updatedInvoice);
                invoiceFound = true;
                break;
            }
        }

        if (!invoiceFound) {
            Log.w("DBManager", "Không tìm thấy Hóa đơn để sửa: " + updatedInvoice.getInvoiceId());
            return false;
        }

        String targetId = updatedInvoice.getInvoiceId();
        mockInvoiceDetails.removeIf(detail -> detail.getInvoiceId().equals(targetId));

        if (newDetails != null) {
            for (InvoiceDetail detail : newDetails) {
                detail.setInvoiceId(targetId);
                mockInvoiceDetails.add(detail);
            }
        }

        return true;
    }

    public synchronized boolean deleteInvoice(String invoiceId) {
        if (invoiceId == null || invoiceId.isEmpty()) return false;

        boolean invoiceRemoved = mockInvoices.removeIf(invoice -> invoice.getInvoiceId().equals(invoiceId));

        if (invoiceRemoved) {
            mockInvoiceDetails.removeIf(detail -> detail.getInvoiceId().equals(invoiceId));
            return true;
        }

        return false;
    }


    // =========================================================
    // LOGIC ĐỌC DỮ LIỆU (GETTERS)
    // =========================================================

    public List<Invoice> getInvoices(String customerId) {
        return mockInvoices.stream()
                .filter(i -> i.getCustomerId().equals(customerId))
                .collect(Collectors.toList());
    }

    public List<InvoiceDetail> getInvoiceDetails(String invoiceId) {
        return mockInvoiceDetails.stream()
                .filter(d -> d.getInvoiceId().equals(invoiceId))
                .collect(Collectors.toList());
    }

    public Product getProductById(String productId) {
        return mockProducts.stream()
                .filter(p -> p.getId().equals(productId))
                .findFirst()
                .orElse(null);
    }

    /**
     * Lấy danh sách Product đã được mua bởi customerId nhưng CHƯA được đánh giá.
     */
    public List<Product> getProductsToReview(String customerId) {
        Set<String> purchasedProductIds = mockInvoices.stream()
                .filter(i -> i.getCustomerId().equals(customerId) && i.getStatus().equals("Hoàn thành"))
                .flatMap(i -> mockInvoiceDetails.stream()
                        .filter(d -> d.getInvoiceId().equals(i.getInvoiceId()))
                        .map(InvoiceDetail::getProductId))
                .collect(Collectors.toSet());

        Set<String> reviewedProductIds = mockReviews.stream()
                .filter(r -> r.getUserId().equals(customerId))
                .map(Review::getProductId)
                .collect(Collectors.toSet());

        purchasedProductIds.removeAll(reviewedProductIds);

        return mockProducts.stream()
                .filter(p -> purchasedProductIds.contains(p.getId()))
                .collect(Collectors.toList());
    }

    /**
     * Lấy danh sách tất cả các đánh giá (Review) cho một sản phẩm cụ thể.
     */
    public List<Review> getReviewsForProduct(String productId) {
        if (productId == null || productId.isEmpty()) {
            return new ArrayList<>();
        }

        return mockReviews.stream()
                .filter(r -> r.getProductId().equals(productId))
                .collect(Collectors.toList());
    }
}