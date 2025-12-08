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
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.duan1.Adapter.AdminCustomerAdapter;
import com.example.duan1.R;
import com.example.duan1.activity.admin.AddOrEditCustomerActivity;
import com.example.duan1.dao.FirestoreCallback;
import com.example.duan1.dao.UserDAO;
import com.example.duan1.model.User;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class AdminCustomerFragment extends Fragment {

    private RecyclerView rcvCustomer;
    private EditText edtSearchUser;
    private FloatingActionButton btnAddUser;

    private AdminCustomerAdapter adapter;
    private List<User> userList = new ArrayList<>();
    private List<User> displayList = new ArrayList<>();
    private UserDAO userDAO;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_customer, container, false);

        userDAO = new UserDAO();
        initUi(view);
        setupRecyclerView();

        // onResume sẽ tự gọi loadData() sau
        return view;
    }

    private void initUi(View view) {
        rcvCustomer = view.findViewById(R.id.rcvCustomer);
        edtSearchUser = view.findViewById(R.id.edtSearchUser);
        btnAddUser = view.findViewById(R.id.btnAddUser);

        // Nút Thêm
        btnAddUser.setOnClickListener(v -> {
            startActivity(new Intent(getActivity(), AddOrEditCustomerActivity.class));
        });

        // Tìm kiếm
        edtSearchUser.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { filter(s.toString()); }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        loadData(); // Load lại danh sách khi quay lại màn hình này
    }

    private void setupRecyclerView() {
        adapter = new AdminCustomerAdapter(getContext(), displayList, new AdminCustomerAdapter.OnUserActionListener() {
            @Override
            public void onEdit(User user) {
                // Chuyển sang màn hình Sửa
                Intent intent = new Intent(getActivity(), AddOrEditCustomerActivity.class);
                intent.putExtra("USER_DATA", user);
                startActivity(intent);
            }

            @Override
            public void onDelete(User user) {
                confirmDelete(user);
            }
        });
        rcvCustomer.setLayoutManager(new LinearLayoutManager(getContext()));
        rcvCustomer.setAdapter(adapter);
    }

    private void loadData() {
        userDAO.getAllCustomers(new FirestoreCallback<List<User>>() {
            @Override
            public void onSuccess(List<User> result) {
                userList.clear();
                userList.addAll(result);
                filter(edtSearchUser.getText().toString()); // Refresh lại list
            }
            @Override
            public void onFailure(Exception e) {
                Toast.makeText(getContext(), "Lỗi tải dữ liệu", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void filter(String text) {
        displayList.clear();
        if (text == null || text.isEmpty()) {
            displayList.addAll(userList);
        } else {
            String query = text.toLowerCase();
            for (User u : userList) {
                if ((u.getName() != null && u.getName().toLowerCase().contains(query)) ||
                        (u.getEmail() != null && u.getEmail().toLowerCase().contains(query))) {
                    displayList.add(u);
                }
            }
        }
        adapter.notifyDataSetChanged();
    }

    private void confirmDelete(User user) {
        new AlertDialog.Builder(getContext())
                .setTitle("Xác nhận xóa")
                .setMessage("Bạn có muốn xóa khách hàng " + user.getName() + "?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    userDAO.deleteUser(user.getId(), new FirestoreCallback<Void>() {
                        @Override
                        public void onSuccess(Void result) {
                            Toast.makeText(getContext(), "Đã xóa thành công", Toast.LENGTH_SHORT).show();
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