package com.example.duan1.fragment.admin;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.duan1.Adapter.CategoryAdapter;
import com.example.duan1.R;
import com.example.duan1.activity.admin.AddOrEditCategoryActivity;
import com.example.duan1.dao.CategoryDAO;
import com.example.duan1.dao.FirestoreCallback;
import com.example.duan1.model.Category;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class AdminCategoryFragment extends Fragment {

    private RecyclerView rcvCategories;
    private EditText edtSearchCategory;
    private FloatingActionButton btnAddCategory;
    private ImageView btnBack;

    private CategoryDAO dao;
    private CategoryAdapter adapter;

    // list gốc chứa toàn bộ dữ liệu
    private List<Category> originalList = new ArrayList<>();
    // list hiển thị (đã qua lọc)
    private List<Category> displayList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_category, container, false);

        dao = new CategoryDAO();
        initUi(view);
        setupRecycler();
        initListener();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadData(); // Load lại dữ liệu mỗi khi màn hình hiện lên
    }

    private void initUi(View view) {
        rcvCategories = view.findViewById(R.id.rcvCategories);
        edtSearchCategory = view.findViewById(R.id.edtSearchCategory);
        btnAddCategory = view.findViewById(R.id.btnAddCategory);
        btnBack = view.findViewById(R.id.btnBack);
    }

    private void setupRecycler() {
        adapter = new CategoryAdapter(getContext(), displayList, new CategoryAdapter.OnActionCallback() {
            @Override
            public void onEdit(Category category) {
                Intent intent = new Intent(getActivity(), AddOrEditCategoryActivity.class);
                intent.putExtra("CATEGORY_DATA", category);
                startActivity(intent);
            }

            @Override
            public void onDelete(Category category) {
                confirmDelete(category);
            }
        });
        rcvCategories.setLayoutManager(new LinearLayoutManager(getContext()));
        rcvCategories.setAdapter(adapter);
    }

    private void initListener() {
        btnBack.setOnClickListener(v -> {
            if (getActivity() != null) getActivity().onBackPressed();
        });

        btnAddCategory.setOnClickListener(v -> {
            startActivity(new Intent(getActivity(), AddOrEditCategoryActivity.class));
        });

        // Xử lý tìm kiếm
        edtSearchCategory.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                filter(s.toString());
            }
        });
    }

    private void loadData() {
        dao.getAllCategories(new FirestoreCallback<List<Category>>() {
            @Override
            public void onSuccess(List<Category> result) {
                originalList.clear();
                originalList.addAll(result);

                // Sau khi load xong thì filter lại theo text đang nhập (nếu có)
                filter(edtSearchCategory.getText().toString());
            }
            @Override
            public void onFailure(Exception e) {
                Toast.makeText(getContext(), "Lỗi tải dữ liệu", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void filter(String keyword) {
        displayList.clear();
        if (keyword == null || keyword.isEmpty()) {
            displayList.addAll(originalList);
        } else {
            String query = keyword.toLowerCase().trim();
            for (Category cat : originalList) {
                if (cat.getName() != null && cat.getName().toLowerCase().contains(query)) {
                    displayList.add(cat);
                }
            }
        }
        adapter.setData(displayList);
    }

    private void confirmDelete(Category category) {
        new AlertDialog.Builder(getContext())
                .setTitle("Xóa danh mục")
                .setMessage("Bạn có chắc chắn xóa '" + category.getName() + "'? Điều này không xóa sản phẩm bên trong.")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    dao.deleteCategory(category.getId(), new FirestoreCallback<Void>() {
                        @Override
                        public void onSuccess(Void result) {
                            Toast.makeText(getContext(), "Đã xóa!", Toast.LENGTH_SHORT).show();
                            loadData();
                        }
                        @Override
                        public void onFailure(Exception e) {
                            Toast.makeText(getContext(), "Xóa thất bại", Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}