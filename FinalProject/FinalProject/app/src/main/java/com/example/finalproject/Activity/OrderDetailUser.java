package com.example.finalproject.Activity;

import android.content.DialogInterface;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.finalproject.Adapter.CartListAdapter;
import com.example.finalproject.Helper.DatabaseHelper;
import com.example.finalproject.Interface.ChangNumberItemsListener;
import com.example.finalproject.Models.Food;
import com.example.finalproject.Models.Order;
import com.example.finalproject.Models.User;
import com.example.finalproject.R;
import java.util.ArrayList;

public class OrderDetailUser extends AppCompatActivity {
    private TextView orderIdTxt, orderNameTxt, fullNameTxt, phoneTxt, orderDateTxt, statusTxt, totalFeeTxt, addressTxt;
    private RatingBar ratingBar;
    private RecyclerView foodItemsRecyclerView;
    private DatabaseHelper dbHelper;
    private CartListAdapter foodAdapter;
    private SQLiteDatabase db;
    private Button btnBackToProfile;
    private int orderId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.viewholder_orderdetail_user); // Đảm bảo tên layout đúng

        dbHelper = new DatabaseHelper(this);
        db = dbHelper.getReadableDatabase();

        // Khởi tạo các TextView
        orderIdTxt = findViewById(R.id.orderIdTxt);
        orderNameTxt = findViewById(R.id.orderNameTxt);
        fullNameTxt = findViewById(R.id.fullNameTxt);
        phoneTxt = findViewById(R.id.phoneTxt);
        orderDateTxt = findViewById(R.id.orderDateTxt);
        statusTxt = findViewById(R.id.statusTxt);
        totalFeeTxt = findViewById(R.id.totalFeeTxt);
        addressTxt = findViewById(R.id.addressTxt);
        ratingBar = findViewById(R.id.ratingBar); // Khởi tạo RatingBar
        foodItemsRecyclerView = findViewById(R.id.foodItemsRecyclerView);
        btnBackToProfile = findViewById(R.id.btnBackToProfile);

        // Xử lý nút Back để quay về ProfileActivity
        btnBackToProfile.setOnClickListener(v -> {
            Intent intent = new Intent(OrderDetailUser.this, ProfileActivity.class);
            startActivity(intent);
            finish();
        });

        // Lấy orderId từ Intent
        orderId = getIntent().getIntExtra("orderId", -1);
        if (orderId != -1) {
            loadOrderDetails(orderId);
            setupRatingBar(orderId);
        }
    }

    private void loadOrderDetails(int orderId) {
        Order order = dbHelper.getAllOrders(db).stream()
                .filter(o -> o.getId() == orderId)
                .findFirst()
                .orElse(null);
        if (order != null) {
            orderIdTxt.setText("Order ID: " + order.getId());
            orderNameTxt.setText("Order Name: " + order.getOrderName());
            statusTxt.setText("Status: " + order.getStatus());
            totalFeeTxt.setText("Total Fee: " + order.getTotalFee());
            orderDateTxt.setText("Order Date: " + (order.getOrderDate() != null ? order.getOrderDate() : "N/A"));
            addressTxt.setText("Address: " + (order.getAddress() != null ? order.getAddress() : "N/A"));

            User user = dbHelper.getUserInfo(order.getUserEmail(), db);
            if (user != null) {
                fullNameTxt.setText("Full Name: " + user.getName());
                phoneTxt.setText("Phone: " + (user.getPhone() != null ? user.getPhone() : "N/A"));
            } else {
                fullNameTxt.setText("Full Name: N/A");
                phoneTxt.setText("Phone: N/A");
            }

            ArrayList<Food> foodItems = dbHelper.getOrderDetails(orderId);
            foodItemsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
            foodAdapter = new CartListAdapter(foodItems, this, new ChangNumberItemsListener() {
                @Override
                public void changed() {
                    // Không cần xử lý thay đổi số lượng
                }
            }, false);
            foodItemsRecyclerView.setAdapter(foodAdapter);

            // Hiển thị RatingBar nếu trạng thái là "Paid"
            if ("Paid".equals(order.getStatus())) {
                ratingBar.setVisibility(View.VISIBLE);
                float rating = dbHelper.getOrderRating(orderId); // Lấy rating từ database
                if (rating >= 0) {
                    ratingBar.setRating(rating);
                    ratingBar.setIsIndicator(true); // Không cho chỉnh sửa nếu đã đánh giá
                }
            } else {
                ratingBar.setVisibility(View.GONE);
            }
        }
    }

    private void setupRatingBar(int orderId) {
        ratingBar.setOnRatingBarChangeListener((ratingBar, rating, fromUser) -> {
            if (fromUser && rating > 0) {
                AlertDialog.Builder builder = new AlertDialog.Builder(this);
                builder.setTitle("Xác nhận đánh giá");
                builder.setMessage("Bạn có chắc chắn muốn đánh giá " + rating + " sao cho đơn hàng này?");
                builder.setPositiveButton("Có", (dialog, which) -> {
                    dbHelper.saveOrderRating(orderId, rating);
                    ratingBar.setRating(rating);
                    ratingBar.setIsIndicator(true); // Không cho chỉnh sửa sau khi xác nhận
                    Toast.makeText(this, "Đã gửi đánh giá " + rating + " sao!", Toast.LENGTH_SHORT).show();
                });
                builder.setNegativeButton("Không", (dialog, which) -> {
                    ratingBar.setRating(0); // Reset nếu không xác nhận
                });
                builder.show();
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (db != null && db.isOpen()) {
            db.close();
        }
    }
}