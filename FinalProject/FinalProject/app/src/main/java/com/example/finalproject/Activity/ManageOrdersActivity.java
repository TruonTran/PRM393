package com.example.finalproject.Activity;

import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.finalproject.Adapter.OrderAdapter;
import com.example.finalproject.Helper.DatabaseHelper;
import com.example.finalproject.Models.Order;
import com.example.finalproject.R;
import java.util.ArrayList;

public class ManageOrdersActivity extends AppCompatActivity {
    private RecyclerView recyclerViewOrders;
    private OrderAdapter orderAdapter;
    private DatabaseHelper dbHelper;
    private SQLiteDatabase db; // Thêm biến để lưu db
    private Button btnBacklog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_orders_admin);

        dbHelper = new DatabaseHelper(this);
        recyclerViewOrders = findViewById(R.id.recyclerViewOrders);
        recyclerViewOrders.setLayoutManager(new LinearLayoutManager(this));

        db = dbHelper.getReadableDatabase(); // Mở db
        loadOrders();

        Button btnBacklog = findViewById(R.id.btnBackmanaorder);

        btnBacklog.setOnClickListener(v -> {
            Intent intent = new Intent(ManageOrdersActivity.this, AdminActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void loadOrders() {
        ArrayList<Order> orderList = dbHelper.getAllOrders(db); // Truyền db vào getAllOrders
        orderAdapter = new OrderAdapter(orderList, this, db); // Truyền db vào OrderAdapter
        recyclerViewOrders.setAdapter(orderAdapter);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (db != null && db.isOpen()) {
            db.close(); // Đóng db khi Activity bị hủy
        }
    }
}