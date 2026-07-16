package com.example.finalproject.Activity;

import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.sqlite.SQLiteException;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.finalproject.Adapter.CategoryAdapter;
import com.example.finalproject.Adapter.FoodAdapter;
import com.example.finalproject.Adapter.SuggestionAdapter;
import com.example.finalproject.Models.Category;
import com.example.finalproject.Models.Food;
import com.example.finalproject.Models.Notification;
import com.example.finalproject.Helper.DatabaseHelper;
import com.example.finalproject.R;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    private static final int NOTIFICATION_PERMISSION_REQUEST_CODE = 100;
    private RecyclerView.Adapter adapter;
    private FoodAdapter adapter2;
    private SuggestionAdapter suggestionAdapter;
    private RecyclerView recyclerViewCategoryList;
    private RecyclerView recyclerViewPopularList;
    private RecyclerView suggestionRecyclerView;
    private TextView hiAccountTextView;
    private TextInputEditText searchEditText;
    private DatabaseHelper dbHelper;
    private ArrayList<Food> allFoods;

    private FloatingActionButton cartBtn;
    private LinearLayout homeBtn, profileBtn, logoutBtn, notificationBtn;
    private View notificationDot;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = DatabaseHelper.getInstance(this); // Sử dụng singleton

        hiAccountTextView = findViewById(R.id.HiAccount);
        searchEditText = findViewById(R.id.searchBar);
        ImageView avatar = findViewById(R.id.avartar);
        ImageView ggmap = findViewById(R.id.googlemap);
        profileBtn = findViewById(R.id.profileBtn);
        logoutBtn = findViewById(R.id.logoutBtn);
        notificationBtn = findViewById(R.id.notificationBtn);
        notificationDot = findViewById(R.id.notificationDot);
        suggestionRecyclerView = findViewById(R.id.suggestionRecyclerView);

        profileBtn.setVisibility(View.VISIBLE);

        checkLoginStatus();
        displayUserName();
        updateNotificationDot();

        recyclerViewCategory();
        recyclerViewPopular();
        bottomNavigation();

        // Kiểm tra và yêu cầu quyền thông báo
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, NOTIFICATION_PERMISSION_REQUEST_CODE);
            }
        }

        // Khởi tạo SuggestionAdapter và thiết lập suggestionRecyclerView
        suggestionAdapter = new SuggestionAdapter(new ArrayList<>());
        suggestionRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        suggestionRecyclerView.setAdapter(suggestionAdapter);

        profileBtn.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, ProfileActivity.class);
            startActivity(intent);
        });

        logoutBtn.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, LogoutActivity.class);
            startActivity(intent);
            finish();
        });

        notificationBtn.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, NotificationsActivity.class);
            startActivity(intent);
            updateNotificationDot();
        });

        avatar.setOnClickListener(view -> {
            Toast.makeText(this, "Welcome to YumGourmet", Toast.LENGTH_SHORT).show();
        });

        ggmap.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, MapsActivity.class);
            startActivity(intent);
        });

        // Thêm TextWatcher để xử lý tìm kiếm
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                Log.d("MainActivity", "beforeTextChanged: " + s.toString());
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                Log.d("MainActivity", "onTextChanged: " + s.toString());
                filterFoods(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
                Log.d("MainActivity", "afterTextChanged: " + s.toString());
            }
        });
    }

    private void checkLoginStatus() {
        SharedPreferences preferences = getSharedPreferences("user_prefs", MODE_PRIVATE);
        boolean isLoggedIn = preferences.getBoolean("isLoggedIn", false);
        if (!isLoggedIn) {
            Toast.makeText(this, "Vui lòng đăng nhập trước", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
        }
    }

    private void displayUserName() {
        SharedPreferences preferences = getSharedPreferences("user_prefs", MODE_PRIVATE);
        String fullName = preferences.getString("fullName", "User");
        hiAccountTextView.setText("Hi " + fullName);
    }

    private void updateNotificationDot() {
        SharedPreferences preferences = getSharedPreferences("user_prefs", MODE_PRIVATE);
        String userEmail = preferences.getString("userEmail", "");
        ArrayList<Notification> notifications = dbHelper.getNotifications(userEmail);
        boolean hasUnread = notifications.stream().anyMatch(n -> !n.isRead());
        notificationDot.setVisibility(hasUnread ? View.VISIBLE : View.GONE);

        // Gửi thông báo nếu có thông báo mới chưa đọc
        for (Notification notification : notifications) {
            if (!notification.isRead()) {
                sendLocalNotification(notification.getOrderId(), notification.getStatus());
            }
        }
    }

    private void bottomNavigation() {
        FloatingActionButton floatingActionButton = findViewById(R.id.cartBtn);
        LinearLayout homeBtn = findViewById(R.id.homeBtn);

        floatingActionButton.setOnClickListener(view -> {
            startActivity(new Intent(MainActivity.this, CartListActivity.class));
        });

        homeBtn.setOnClickListener(view -> {
            startActivity(new Intent(MainActivity.this, MainActivity.class));
            finish();
        });

        notificationBtn.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, NotificationsActivity.class);
            startActivity(intent);
            updateNotificationDot();
        });
    }

    private void recyclerViewCategory() {
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
        recyclerViewCategoryList = findViewById(R.id.recyclerView);
        recyclerViewCategoryList.setLayoutManager(linearLayoutManager);

        ArrayList<Category> categoryList;
        try {
            categoryList = dbHelper.getAllCategories();
        } catch (SQLiteException e) {
            Log.e("MainActivity", "Error getting categories: " + e.getMessage());
            dbHelper.getWritableDatabase();
            dbHelper.insertCategory("Pizza", "cat_1");
            dbHelper.insertCategory("Burger", "cat_2");
            dbHelper.insertCategory("Hotdog", "cat_3");
            dbHelper.insertCategory("Drink", "cat_4");
            dbHelper.insertCategory("Donut", "cat_5");
            categoryList = dbHelper.getAllCategories();
        }

        if (categoryList.isEmpty()) {
            dbHelper.insertCategory("Pizza", "cat_1");
            dbHelper.insertCategory("Burger", "cat_2");
            dbHelper.insertCategory("Hotdog", "cat_3");
            dbHelper.insertCategory("Drink", "cat_4");
            dbHelper.insertCategory("Donut", "cat_5");
            categoryList = dbHelper.getAllCategories();
        }

        adapter = new CategoryAdapter(categoryList);
        recyclerViewCategoryList.setAdapter(adapter);
    }

    private void recyclerViewPopular() {
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
        recyclerViewPopularList = findViewById(R.id.recyclerView2);
        recyclerViewPopularList.setLayoutManager(linearLayoutManager);

        allFoods = dbHelper.getAllFoods();

        if (allFoods.isEmpty()) {
            dbHelper.insertFood("Burger Rau Củ", "pop_1", "Burger với rau củ tươi, sốt đặc biệt", 8.5, 2, 10);
            dbHelper.insertFood("Burger Bò", "pop_2", "Burger với thịt bò, phô mai, rau xà lách", 9.0, 2, 8);
            dbHelper.insertFood("Pepperoni Pizza", "pop_3", "Lát pepperoni, phô mai mozzarella, oregano tươi, tiêu đen xay, sốt pizza", 9.76, 1, 5);
            dbHelper.insertFood("Classic Hotdog", "pop_4", "Xúc xích, mù tạt, ketchup, bánh mì", 5.5, 3, 5);
            dbHelper.insertFood("Cola Drink", "pop_5", "Đồ uống cola sảng khoái", 2.0, 4, 5);
            dbHelper.insertFood("Glazed Donut", "pop_6", "Bánh donut phủ đường ngọt", 3.0, 5, 5);
            allFoods = dbHelper.getAllFoods();
        }

        Log.d("MainActivity", "Total foods loaded: " + allFoods.size());
        for (Food food : allFoods) {
            Log.d("MainActivity", "Food: " + food.getTitle());
        }

        adapter2 = new FoodAdapter(allFoods);
        recyclerViewPopularList.setAdapter(adapter2);
    }

    private void filterFoods(String query) {
        Log.d("MainActivity", "Filtering foods with query: " + query);
        ArrayList<Food> filteredList = new ArrayList<>();
        query = query.toLowerCase().trim();

        for (Food food : allFoods) {
            if (food.getTitle().toLowerCase().contains(query)) {
                filteredList.add(food);
                Log.d("MainActivity", "Matched food: " + food.getTitle());
            }
        }

        Log.d("MainActivity", "Filtered list size: " + filteredList.size());

        suggestionAdapter.updateList(filteredList);
        if (filteredList.isEmpty()) {
            suggestionRecyclerView.setVisibility(View.GONE);
            Toast.makeText(this, "No food found", Toast.LENGTH_SHORT).show();
        } else {
            suggestionRecyclerView.setVisibility(View.VISIBLE);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateNotificationDot();
        suggestionRecyclerView.setVisibility(View.GONE);
    }

    private void sendLocalNotification(int orderId, String status) {
        NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        DatabaseHelper.createNotificationChannel(this);

        Intent intent = new Intent(this, NotificationsActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        String title = "Order Status Updated";
        String message = "Your order #" + orderId + " is now " + status;

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, DatabaseHelper.CHANNEL_ID)
                .setSmallIcon(R.drawable.noti_bell)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        notificationManager.notify(orderId, builder.build());
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == NOTIFICATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Notification permission granted", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Notification permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }
}