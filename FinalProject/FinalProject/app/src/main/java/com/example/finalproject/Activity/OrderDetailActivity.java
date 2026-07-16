package com.example.finalproject.Activity;

import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RatingBar; // Thêm import
import android.widget.TextView;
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

public class OrderDetailActivity extends AppCompatActivity {
    private TextView orderIdTxt, orderNameTxt, fullNameTxt, phoneTxt, orderDateTxt, statusTxt, totalFeeTxt, addressTxt;
    private RatingBar ratingBarAdmin; // Thêm RatingBar cho admin
    private RecyclerView foodItemsRecyclerView;
    private DatabaseHelper dbHelper;
    private CartListAdapter foodAdapter;
    private SQLiteDatabase db;
    private Button btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_detail);

        dbHelper = new DatabaseHelper(this);
        db = dbHelper.getReadableDatabase();

        orderIdTxt = findViewById(R.id.orderIdTxt);
        orderNameTxt = findViewById(R.id.orderNameTxt);
        fullNameTxt = findViewById(R.id.fullNameTxt);
        phoneTxt = findViewById(R.id.phoneTxt);
        orderDateTxt = findViewById(R.id.orderDateTxt);
        statusTxt = findViewById(R.id.statusTxt);
        totalFeeTxt = findViewById(R.id.totalFeeTxt);
        addressTxt = findViewById(R.id.addressTxt);
        ratingBarAdmin = findViewById(R.id.ratingBarAdmin); // Khởi tạo RatingBar
        foodItemsRecyclerView = findViewById(R.id.foodItemsRecyclerView);

        btnBack = findViewById(R.id.btnBackorder);
        btnBack.setOnClickListener(v -> {
            Intent intent = new Intent(OrderDetailActivity.this, ManageOrdersActivity.class);
            startActivity(intent);
            finish();
        });

        int orderId = getIntent().getIntExtra("orderId", -1);
        if (orderId != -1) {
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
                    public void changed() {}
                }, false);
                foodItemsRecyclerView.setAdapter(foodAdapter);

                // Hiển thị đánh giá nếu có
                float rating = order.getRating();
                if (rating >= 0) {
                    ratingBarAdmin.setRating(rating);
                    ratingBarAdmin.setVisibility(View.VISIBLE);
                } else {
                    ratingBarAdmin.setVisibility(View.GONE);
                }
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (db != null && db.isOpen()) {
            db.close();
        }
    }
}