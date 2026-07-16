package com.example.finalproject.Activity;

import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.finalproject.Helper.DatabaseHelper;
import com.example.finalproject.R;
import com.example.finalproject.Models.User;
import com.example.finalproject.Adapter.UserAdapter;

import java.util.ArrayList;

public class AdminActivity extends AppCompatActivity {
    private DatabaseHelper dbHelper;
    private RecyclerView recyclerViewUsers;
    private UserAdapter userAdapter;
    private EditText etName, etEmail, etPhone, etPassword;
    private Spinner spinnerRole;
    private Button btnAdd, btnUpdate, btnDelete, btnManageOrders, btnManageFoods, btnBackToMain;
    private String selectedRole;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        dbHelper = new DatabaseHelper(this);

        recyclerViewUsers = findViewById(R.id.recyclerViewUsers);
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);
        spinnerRole = findViewById(R.id.spinnerRole);
        btnAdd = findViewById(R.id.btnAdd);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);
        btnManageOrders = findViewById(R.id.btnManageOrders);
        btnManageFoods = findViewById(R.id.btnManageFoods);
        btnBackToMain = findViewById(R.id.btnBackToMain);

        // Không vô hiệu hóa etPhone ngay từ đầu để cho phép thêm số điện thoại khi tạo mới

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.role_options, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRole.setAdapter(adapter);
        spinnerRole.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedRole = parent.getItemAtPosition(position).toString();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedRole = "User";
            }
        });

        recyclerViewUsers.setLayoutManager(new LinearLayoutManager(this));
        loadUsers();

        btnAdd.setOnClickListener(v -> addUser());
        btnUpdate.setOnClickListener(v -> updateUser()); // Gọi updateUser() của AdminActivity
        btnDelete.setOnClickListener(v -> deleteUser());
        btnManageOrders.setOnClickListener(view -> {
            Intent intent = new Intent(AdminActivity.this, ManageOrdersActivity.class);
            startActivity(intent);
        });

        btnManageFoods.setOnClickListener(v -> {
            Intent intent = new Intent(AdminActivity.this, FoodCrudActivity.class);
            startActivity(intent);
        });

        btnBackToMain.setOnClickListener(v -> {
            Intent intent = new Intent(AdminActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void loadUsers() {
        ArrayList<User> userList = dbHelper.getAllUsers();
        userAdapter = new UserAdapter(userList, user -> {
            etName.setText(user.getName());
            etEmail.setText(user.getEmail());
            etPhone.setText(user.getPhone() != null ? user.getPhone() : "");
            etPassword.setText(user.getPassword());
            spinnerRole.setSelection(user.getRole().equals("Admin") ? 1 : 0);
            // Vô hiệu hóa etPhone khi chọn một người dùng để cập nhật
            etPhone.setEnabled(false);
        });
        recyclerViewUsers.setAdapter(userAdapter);
    }

    private void addUser() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String role = selectedRole;

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin bắt buộc (Tên, Email, Mật khẩu)", Toast.LENGTH_SHORT).show();
            return;
        }

        if (dbHelper.insertUser(name, email, phone.isEmpty() ? null : phone, password, role)) {
            Toast.makeText(this, "Thêm người dùng thành công", Toast.LENGTH_SHORT).show();
            loadUsers();
            clearFields();
            etPhone.setEnabled(true); // Đảm bảo có thể nhập số điện thoại cho lần thêm tiếp theo
        } else {
            Toast.makeText(this, "Thêm người dùng thất bại", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateUser() {
        String oldEmail = etEmail.getText().toString().trim(); // Email hiện tại của người dùng
        String newName = etName.getText().toString().trim();
        String newPassword = etPassword.getText().toString().trim();
        String newRole = selectedRole;

        if (oldEmail.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập email", Toast.LENGTH_SHORT).show();
            return;
        }

        // Mở cơ sở dữ liệu để sử dụng trong updateUser
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        try {
            // Admin không thay đổi số điện thoại (newPhone = null) và email (newEmail = oldEmail)
            if (dbHelper.updateUser(oldEmail, newName, null, newPassword, newRole, oldEmail, db)) {
                Toast.makeText(this, "Cập nhật người dùng thành công", Toast.LENGTH_SHORT).show();
                loadUsers();
                clearFields();
                etPhone.setEnabled(true); // Đảm bảo có thể nhập số điện thoại khi thêm người dùng mới
            } else {
                Toast.makeText(this, "Cập nhật người dùng thất bại", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Lỗi khi cập nhật người dùng: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        } finally {
            db.close(); // Đóng cơ sở dữ liệu sau khi hoàn tất
        }
    }

    private void deleteUser() {
        String email = etEmail.getText().toString().trim();

        if (email.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập email", Toast.LENGTH_SHORT).show();
            return;
        }

        if (dbHelper.deleteUser(email)) {
            Toast.makeText(this, "Xóa người dùng thành công", Toast.LENGTH_SHORT).show();
            loadUsers();
            clearFields();
            etPhone.setEnabled(true); // Đảm bảo có thể nhập số điện thoại khi thêm người dùng mới
        } else {
            Toast.makeText(this, "Xóa người dùng thất bại", Toast.LENGTH_SHORT).show();
        }
    }

    private void clearFields() {
        etName.setText("");
        etEmail.setText("");
        etPhone.setText("");
        etPassword.setText("");
        spinnerRole.setSelection(0);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadUsers();
    }
}