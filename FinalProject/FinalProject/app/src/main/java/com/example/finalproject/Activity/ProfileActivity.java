package com.example.finalproject.Activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.finalproject.Adapter.OrderListAdapter;
import com.example.finalproject.Helper.DatabaseHelper;
import com.example.finalproject.Models.Notification;
import com.example.finalproject.Models.Order;
import com.example.finalproject.Models.User;
import com.example.finalproject.R;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

public class ProfileActivity extends AppCompatActivity {
    private TextView tvName, tvEmail, tvPhone;
    private SharedPreferences preferences;
    private DatabaseHelper dbHelper;
    private RecyclerView recyclerViewOrders;
    private OrderListAdapter orderListAdapter;
    private Button btnDashboard;
    private View notificationDot;
    private ImageView editProfileBtn;
    private LinearLayout editProfileLayout;
    private EditText editName, editEmail, editPhone;
    private Button saveProfileBtn, btnBackToProfile;
    private LinearLayout logoutBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        btnDashboard = findViewById(R.id.btnDashboard);
        notificationDot = findViewById(R.id.notificationDot);
        editProfileBtn = findViewById(R.id.editProfileBtn);
        editProfileLayout = findViewById(R.id.editProfileLayout);
        editName = findViewById(R.id.editName);
        editEmail = findViewById(R.id.editEmail);
        editPhone = findViewById(R.id.editPhone);
        saveProfileBtn = findViewById(R.id.saveProfileBtn);
        preferences = getSharedPreferences("user_prefs", MODE_PRIVATE);
        dbHelper = new DatabaseHelper(this);
        logoutBtn = findViewById(R.id.logoutBtn);
        logoutBtn.setOnClickListener(view -> {
            Intent intent = new Intent(ProfileActivity.this, LogoutActivity.class);
            startActivity(intent);
            finish();
        });


        boolean isLoggedIn = preferences.getBoolean("isLoggedIn", false);
        if (!isLoggedIn) {
            startActivity(new Intent(ProfileActivity.this, LoginActivity.class));
            finish();
        } else {
            tvName = findViewById(R.id.pfName);
            tvEmail = findViewById(R.id.pfEmail);
            tvPhone = findViewById(R.id.pfPhone);
            recyclerViewOrders = findViewById(R.id.recyclerViewOrders);

            String email = preferences.getString("userEmail", "");
            SQLiteDatabase db = dbHelper.getReadableDatabase(); // Mở db
            try {
                User user = dbHelper.getUserInfo(email, db); // Truyền db vào đây
                if (user != null) {
                    tvName.setText(user.getName());
                    tvEmail.setText(user.getEmail());
                    tvPhone.setText(user.getPhone() != null ? user.getPhone() : "N/A");
                }
                loadOrders(email);
                setupDashboardButton();
                updateNotificationDot(email);
            } finally {
                db.close(); // Đóng db sau khi dùng xong
            }

            // Vô hiệu hóa trường editEmail để không cho chỉnh sửa
            editEmail.setEnabled(false);

            // Xử lý sự kiện nhấn icon Edit để bật/tắt bảng chỉnh sửa
            editProfileBtn.setOnClickListener(v -> {
                if (editProfileLayout.getVisibility() == View.VISIBLE) {
                    editProfileLayout.setVisibility(View.GONE);
                } else {
                    editProfileLayout.setVisibility(View.VISIBLE);
                    editName.setText(tvName.getText());
                    editEmail.setText(tvEmail.getText()); // Hiển thị email nhưng không cho sửa
                    editPhone.setText(tvPhone.getText().equals("N/A") ? "" : tvPhone.getText());
                }
            });

            // Xử lý sự kiện nhấn nút Save
            saveProfileBtn.setOnClickListener(v -> saveProfile(email));
        }
        bottomNavigation();
    }

    private void loadOrders(String userEmail) {
        recyclerViewOrders.setLayoutManager(new LinearLayoutManager(this));
        ArrayList<Order> orderList = dbHelper.getOrdersByUserEmail(userEmail);
        orderListAdapter = new OrderListAdapter(orderList);
        recyclerViewOrders.setAdapter(orderListAdapter);

        orderListAdapter.setOnOrderClickListener(orderId -> {
            Intent intent = new Intent(ProfileActivity.this, OrderDetailUser.class);
            intent.putExtra("orderId", orderId);
            startActivity(intent);
        });
    }

    private void updateNotificationDot(String userEmail) {
        ArrayList<Notification> notifications = dbHelper.getNotifications(userEmail);
        boolean hasUnread = notifications.stream().anyMatch(n -> !n.isRead());
        notificationDot.setVisibility(hasUnread ? View.VISIBLE : View.GONE);
    }

    private void setupDashboardButton() {
        String role = preferences.getString("role", "User");
        if ("Admin".equals(role)) {
            btnDashboard.setVisibility(View.VISIBLE);
            btnDashboard.setEnabled(true);
            btnDashboard.setOnClickListener(view -> startActivity(new Intent(ProfileActivity.this, AdminActivity.class)));
        } else {
            btnDashboard.setVisibility(View.GONE);
            btnDashboard.setEnabled(false);
        }
    }

    private void saveProfile(String email) {
        String newName = editName.getText().toString().trim();
        String newPhone = editPhone.getText().toString().trim();

        if (newName.isEmpty()) {
            Toast.makeText(this, "Full Name không được để trống", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        try {
            User currentUser = dbHelper.getUserInfo(email, db); // Truyền db vào đây
            if (currentUser == null) {
                Toast.makeText(this, "Không tìm thấy người dùng", Toast.LENGTH_SHORT).show();
                return;
            }

            // Kiểm tra số điện thoại trùng
            if (newPhone != null && !newPhone.isEmpty() && dbHelper.checkPhoneExists(newPhone, db) && !newPhone.equals(currentUser.getPhone())) {
                Toast.makeText(this, "Số điện thoại đã được sử dụng bởi người dùng khác", Toast.LENGTH_SHORT).show();
                return;
            }

            // Không thay đổi email, chỉ cập nhật newName và newPhone
            if (dbHelper.updateUser(email, newName, newPhone, currentUser.getPassword(), currentUser.getRole(), email, db)) {
                Toast.makeText(this, "Cập nhật thông tin thành công", Toast.LENGTH_SHORT).show();
                tvName.setText(newName);
                tvPhone.setText(newPhone.isEmpty() ? "N/A" : newPhone);
                SharedPreferences.Editor editor = preferences.edit();
                editor.putString("fullName", newName);
                editor.apply();
                editProfileLayout.setVisibility(View.GONE);
            } else {
                Toast.makeText(this, "Cập nhật thông tin thất bại", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Lỗi khi cập nhật thông tin: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        } finally {
            db.close(); // Chỉ đóng db sau khi tất cả thao tác hoàn tất
        }
    }

    private void bottomNavigation() {
        FloatingActionButton floatingActionButton = findViewById(R.id.cartBtn);
        LinearLayout homeBtn = findViewById(R.id.homeBtn);
        LinearLayout notificationBtn = findViewById(R.id.notificationBtn);

        floatingActionButton.setOnClickListener(view -> startActivity(new Intent(ProfileActivity.this, CartListActivity.class)));
        homeBtn.setOnClickListener(view -> startActivity(new Intent(ProfileActivity.this, MainActivity.class)));
        notificationBtn.setOnClickListener(view -> {
            startActivity(new Intent(ProfileActivity.this, NotificationsActivity.class));
            updateNotificationDot(preferences.getString("userEmail", ""));
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        String email = preferences.getString("userEmail", "");
        loadOrders(email);
        updateNotificationDot(email);
        SQLiteDatabase db = dbHelper.getReadableDatabase(); // Mở db
        try {
            User user = dbHelper.getUserInfo(email, db); // Truyền db vào đây
            if (user != null) {
                tvName.setText(user.getName());
                tvEmail.setText(user.getEmail());
                tvPhone.setText(user.getPhone() != null ? user.getPhone() : "N/A");
            }
        } finally {
            db.close(); // Đóng db sau khi dùng xong
        }
    }
}