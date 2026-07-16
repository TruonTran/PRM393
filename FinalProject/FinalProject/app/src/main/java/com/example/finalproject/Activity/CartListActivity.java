package com.example.finalproject.Activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.finalproject.Adapter.CartListAdapter;
import com.example.finalproject.Helper.DatabaseHelper;
import com.example.finalproject.Helper.ManagementCart;
import com.example.finalproject.Interface.ChangNumberItemsListener;
import com.example.finalproject.Models.Food;
import com.example.finalproject.Models.Order;
import com.example.finalproject.R;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import android.content.ContentValues;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

public class CartListActivity extends AppCompatActivity {
    private RecyclerView.Adapter adapter;
    private RecyclerView recyclerViewList;
    private ManagementCart managementCart;
    private TextView totalFeeTxt, taxTxt, deliveryTxt, totalTxt, emptyTxt;
    private EditText addressEdt;
    private double tax;
    private ScrollView scrollView;
    private DatabaseHelper dbHelper;
    private SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_cart_list);

        managementCart = new ManagementCart(this);
        dbHelper = new DatabaseHelper(this);
        preferences = getSharedPreferences("user_prefs", MODE_PRIVATE);

        initView();
        initList();
        CalculatorCart();
        bottomNavigation();

        TextView checkoutBtn = findViewById(R.id.checkoutBtn);
        checkoutBtn.setOnClickListener(v -> checkout());

        // Lấy địa chỉ từ đơn hàng gần nhất trong bảng orders
        String userEmail = preferences.getString("userEmail", "");
        String defaultAddress = getLatestOrderAddress(userEmail);
        if (defaultAddress.isEmpty()) {
            defaultAddress = preferences.getString("user_address", ""); // Dự phòng từ SharedPreferences
        }
        addressEdt.setText(defaultAddress);
    }

    // Phương thức lấy địa chỉ từ đơn hàng gần nhất
    private String getLatestOrderAddress(String userEmail) {
        ArrayList<Order> orders = dbHelper.getOrdersByUserEmail(userEmail);
        if (!orders.isEmpty()) {
            // Sắp xếp theo ngày giảm dần và lấy đơn hàng đầu tiên
            orders.sort((o1, o2) -> o2.getOrderDate().compareTo(o1.getOrderDate()));
            String address = orders.get(0).getAddress();
            return address != null ? address : "";
        }
        return "";
    }

    private void checkout() {
        String userEmail = preferences.getString("userEmail", "");
        double total = managementCart.getTotalFee() + tax + 10;
        String orderName = "Order #" + System.currentTimeMillis();
        ArrayList<Food> cartItems = managementCart.getlistCart();
        String address = addressEdt.getText().toString().trim();

        // Kiểm tra nếu địa chỉ trống
        if (address.isEmpty()) {
            Toast.makeText(this, "Please enter your address!", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        try {
            db.beginTransaction();

            for (Food food : cartItems) {
                int currentStock = dbHelper.getFoodStock(food.getTitle());
                int orderedQuantity = food.getNumberIncart();
                if (currentStock == -1 || orderedQuantity > currentStock) {
                    Toast.makeText(this, "Stock error for " + food.getTitle(), Toast.LENGTH_SHORT).show();
                    return;
                }
                int newStock = currentStock - orderedQuantity;
                dbHelper.updateUnitStock(food.getTitle(), newStock);
                food.setUnitStock(newStock);
            }

            ContentValues values = new ContentValues();
            values.put(DatabaseHelper.COLUMN_USER_EMAIL, userEmail);
            values.put(DatabaseHelper.COLUMN_ORDER_NAME, orderName);
            values.put(DatabaseHelper.COLUMN_STATUS, "Pending");
            values.put(DatabaseHelper.COLUMN_TOTAL_FEE, total);
            values.put(DatabaseHelper.COLUMN_ORDER_DATE, new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
            values.put(DatabaseHelper.COLUMN_ADDRESS, address);

            long orderId = db.insert(DatabaseHelper.TABLE_ORDERS, null, values);
            if (orderId == -1 || !dbHelper.insertOrderDetails((int) orderId, cartItems)) {
                Toast.makeText(this, "Failed to place order!", Toast.LENGTH_SHORT).show();
                return;
            }

            dbHelper.insertNotification((int) orderId, "Pending");
            db.setTransactionSuccessful();
            Toast.makeText(this, "Order placed successfully!", Toast.LENGTH_SHORT).show();

            // Lưu địa chỉ vào SharedPreferences như bản sao lưu
            SharedPreferences.Editor editor = preferences.edit();
            editor.putString("user_address", address);
            editor.apply();

            managementCart.getlistCart().clear();
            managementCart.saveCart(new ArrayList<>());
            finish();
        } catch (Exception e) {
            Log.e("CartListActivity", "Error during checkout: " + e.getMessage());
            Toast.makeText(this, "Error during checkout: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        } finally {
            if (db.inTransaction()) {
                db.endTransaction();
            }
            db.close();
        }
    }

    private void bottomNavigation() {
        FloatingActionButton floatingActionButton = findViewById(R.id.cartBtn);
        LinearLayout homeBtn = findViewById(R.id.homeBtn);
        LinearLayout profileBtn = findViewById(R.id.profileBtn);

        floatingActionButton.setOnClickListener(view ->
                startActivity(new Intent(CartListActivity.this, CartListActivity.class)));

        homeBtn.setOnClickListener(view ->
                startActivity(new Intent(CartListActivity.this, MainActivity.class)));

        profileBtn.setOnClickListener(view ->
                startActivity(new Intent(CartListActivity.this, ProfileActivity.class)));
    }

    private void initView() {
        recyclerViewList = findViewById(R.id.cartView);
        totalFeeTxt = findViewById(R.id.totalFeeTxt);
        taxTxt = findViewById(R.id.taxTxt);
        deliveryTxt = findViewById(R.id.deliveryTxt);
        totalTxt = findViewById(R.id.totalTxt);
        emptyTxt = findViewById(R.id.emptyTxt);
        scrollView = findViewById(R.id.scrollView3);
        addressEdt = findViewById(R.id.addressEdt);
    }

    private void initList() {
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
        recyclerViewList.setLayoutManager(linearLayoutManager);
        adapter = new CartListAdapter(managementCart.getlistCart(), this, new ChangNumberItemsListener() {
            @Override
            public void changed() {
                CalculatorCart();
            }
        }, true);
        recyclerViewList.setAdapter(adapter);
        if (managementCart.getlistCart().isEmpty()) {
            emptyTxt.setVisibility(View.VISIBLE);
            scrollView.setVisibility(View.GONE);
        } else {
            emptyTxt.setVisibility(View.GONE);
            scrollView.setVisibility(View.VISIBLE);
        }
    }

    private void CalculatorCart() {
        double percentTax = 0.1;
        double delivery = 2;

        tax = Math.round((managementCart.getTotalFee() * percentTax) * 100) / 100;
        double total = Math.round((managementCart.getTotalFee() + tax + delivery) * 100) / 100;
        double itemTotal = Math.round(managementCart.getTotalFee() * 100) / 100;

        totalFeeTxt.setText("$" + itemTotal);
        taxTxt.setText("$" + tax);
        deliveryTxt.setText("$" + delivery);
        totalTxt.setText("$" + total);
    }
}