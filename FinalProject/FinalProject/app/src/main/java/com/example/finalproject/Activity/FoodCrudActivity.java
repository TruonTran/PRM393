package com.example.finalproject.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.finalproject.Adapter.FoodAdapter;
import com.example.finalproject.Helper.DatabaseHelper;
import com.example.finalproject.Models.Category;
import com.example.finalproject.Models.Food;
import com.example.finalproject.R;
import java.util.ArrayList;

public class FoodCrudActivity extends AppCompatActivity {
    private DatabaseHelper dbHelper;
    private RecyclerView recyclerViewFoods;
    private FoodAdapter foodAdapter;
    private EditText etTitle, etPic, etDescription, etFee, etUnitStock;
    private Spinner spinnerCategory;
    private Button btnAdd, btnUpdate, btnDelete, btnBacklog;
    private ArrayList<Category> categoryList;
    private ArrayAdapter<String> categoryAdapter;
    private ArrayList<String> categoryNames;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_food_crud_admin);

        dbHelper = new DatabaseHelper(this);

        recyclerViewFoods = findViewById(R.id.recyclerViewFoods);
        etTitle = findViewById(R.id.etTitle);
        etPic = findViewById(R.id.etPic);
        etDescription = findViewById(R.id.etDescription);
        etFee = findViewById(R.id.etFee);
        etUnitStock = findViewById(R.id.etUnitStock);
        spinnerCategory = findViewById(R.id.spinnerCategory);

        btnAdd = findViewById(R.id.btnAdd);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);
        btnBacklog = findViewById(R.id.btnBackcrudfood);

        recyclerViewFoods.setLayoutManager(new LinearLayoutManager(this));
        loadCategories();
        loadFoods();

        btnAdd.setOnClickListener(v -> addFood());
        btnUpdate.setOnClickListener(v -> updateFood());
        btnDelete.setOnClickListener(v -> deleteFood());
        btnBacklog.setOnClickListener(v -> {
            Intent intent = new Intent(FoodCrudActivity.this, AdminActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void loadCategories() {
        categoryList = dbHelper.getAllCategories();
        categoryNames = new ArrayList<>();

        if (categoryList.isEmpty()) {
            dbHelper.insertCategory("Pizza", "cat_1");
            dbHelper.insertCategory("Burger", "cat_2");
            dbHelper.insertCategory("Hotdog", "cat_3");
            dbHelper.insertCategory("Drink", "cat_4");
            dbHelper.insertCategory("Donut", "cat_5");
            categoryList = dbHelper.getAllCategories();
        }

        for (Category category : categoryList) {
            categoryNames.add(category.getTitle());
        }
        categoryAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categoryNames);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(categoryAdapter);
    }

    private void loadFoods() {
        ArrayList<Food> foodList = dbHelper.getAllFoods();
        if (foodAdapter == null) {
            foodAdapter = new FoodAdapter(foodList);
            recyclerViewFoods.setAdapter(foodAdapter);
        } else {
            foodAdapter.updateList(foodList); // Cập nhật danh sách mà không tạo adapter mới
        }

        foodAdapter.setOnItemClickListener(food -> {
            // Điền thông tin món ăn vào các trường nhập liệu
            etTitle.setText(food.getTitle());
            etPic.setText(food.getPic());
            etDescription.setText(food.getDescription());
            etFee.setText(String.valueOf(food.getFee()));
            etUnitStock.setText(String.valueOf(food.getUnitStock()));
            int categoryId = dbHelper.getCategoryIdForFood(food.getTitle());
            for (int i = 0; i < categoryList.size(); i++) {
                if (categoryList.get(i).getId() == categoryId) {
                    spinnerCategory.setSelection(i);
                    break;
                }
            }
            Log.d("FoodCrudActivity", "Selected food: " + food.getTitle() + ", pic: " + food.getPic());
        });
    }

    private void addFood() {
        String title = etTitle.getText().toString().trim();
        String pic = etPic.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String feeStr = etFee.getText().toString().trim();
        String stockStr = etUnitStock.getText().toString().trim();
        int categoryPosition = spinnerCategory.getSelectedItemPosition();

        if (title.isEmpty() || pic.isEmpty() || description.isEmpty() || feeStr.isEmpty() || stockStr.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }

        double fee;
        int unitStock;
        try {
            fee = Double.parseDouble(feeStr);
            unitStock = Integer.parseInt(stockStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Giá và số lượng kho phải là số hợp lệ", Toast.LENGTH_SHORT).show();
            return;
        }

        int categoryId = categoryList.get(categoryPosition).getId();
        if (dbHelper.insertFood(title, pic, description, fee, categoryId, unitStock)) {
            Toast.makeText(this, "Thêm sản phẩm thành công", Toast.LENGTH_SHORT).show();
            loadFoods();
            clearFields();
        } else {
            Toast.makeText(this, "Thêm sản phẩm thất bại", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateFood() {
        String title = etTitle.getText().toString().trim();
        String pic = etPic.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String feeStr = etFee.getText().toString().trim();
        String stockStr = etUnitStock.getText().toString().trim();
        int categoryPosition = spinnerCategory.getSelectedItemPosition();

        if (title.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập tiêu đề sản phẩm", Toast.LENGTH_SHORT).show();
            return;
        }

        double fee;
        int unitStock;
        try {
            fee = feeStr.isEmpty() ? 0.0 : Double.parseDouble(feeStr);
            unitStock = stockStr.isEmpty() ? 0 : Integer.parseInt(stockStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Giá và số lượng kho phải là số hợp lệ", Toast.LENGTH_SHORT).show();
            return;
        }

        int categoryId = categoryList.get(categoryPosition).getId();
        if (dbHelper.updateFood(title, pic, description, fee, categoryId, unitStock)) {
            Toast.makeText(this, "Cập nhật sản phẩm thành công", Toast.LENGTH_SHORT).show();
            loadFoods();
            clearFields();
        } else {
            Toast.makeText(this, "Cập nhật sản phẩm thất bại", Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteFood() {
        String title = etTitle.getText().toString().trim();

        if (title.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập tiêu đề sản phẩm", Toast.LENGTH_SHORT).show();
            return;
        }

        if (dbHelper.deleteFood(title)) {
            Toast.makeText(this, "Xóa sản phẩm thành công", Toast.LENGTH_SHORT).show();
            loadFoods();
            clearFields();
        } else {
            Toast.makeText(this, "Xóa sản phẩm thất bại", Toast.LENGTH_SHORT).show();
        }
    }

    private void clearFields() {
        etTitle.setText("");
        etPic.setText("");
        etDescription.setText("");
        etFee.setText("");
        etUnitStock.setText("");
        spinnerCategory.setSelection(0);
    }
}