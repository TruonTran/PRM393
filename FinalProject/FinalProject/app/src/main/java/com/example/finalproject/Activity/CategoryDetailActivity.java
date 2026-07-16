package com.example.finalproject.Activity;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.finalproject.Adapter.FoodAdapter;
import com.example.finalproject.Models.Category;
import com.example.finalproject.Models.Food;
import com.example.finalproject.Helper.DatabaseHelper;
import com.example.finalproject.R;

import java.util.ArrayList;

public class CategoryDetailActivity extends AppCompatActivity {
    private RecyclerView recyclerViewFoods;
    private TextView tvCategoryTitle;
    private DatabaseHelper dbHelper;
    private Category category;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category_detail_admin);

        dbHelper = new DatabaseHelper(this);

        recyclerViewFoods = findViewById(R.id.recyclerViewFoods);
        tvCategoryTitle = findViewById(R.id.tvCategoryTitle);

        category = (Category) getIntent().getSerializableExtra("category");
        if (category != null) {
            tvCategoryTitle.setText("Products in " + category.getTitle());
            loadFoodsByCategory();
        } else {
            Toast.makeText(this, "Category data not found!", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void loadFoodsByCategory() {
        ArrayList<Food> foodList = dbHelper.getFoodsByCategory(category.getTitle());
        if (foodList != null && !foodList.isEmpty()) {
            recyclerViewFoods.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
            FoodAdapter foodAdapter = new FoodAdapter(foodList);
            // Thêm listener để cập nhật UI nếu cần
            foodAdapter.setOnItemClickListener(food -> {
                // Có thể thêm hành động khi nhấn vào món ăn, nếu cần
            });
            recyclerViewFoods.setAdapter(foodAdapter);
        } else {
            Toast.makeText(this, "No products found in this category!", Toast.LENGTH_SHORT).show();
        }
    }
}