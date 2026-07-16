package com.example.finalproject.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.finalproject.Models.Food;
import com.example.finalproject.Helper.ManagementCart;
import com.example.finalproject.R;

public class ShowDetailActivity extends AppCompatActivity {
    private TextView addToCartBtn, tittleTxt, feeTxt, descriptionTxt, numberOrderTxt, stockTxt;
    private ImageView plusBtn, minusBtn, picFood;
    private Food object;
    private int numberOrder = 1;
    private ManagementCart managementCart;
    private Button btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_show_detail);

        managementCart = new ManagementCart(this);
        initView();
        getBundle();

        Button btnBack = findViewById(R.id.btnBackdetail);

        btnBack.setOnClickListener(view -> {
            Intent intent = new Intent(ShowDetailActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });

    }

    private void initView() {
        addToCartBtn = findViewById(R.id.addToCartBtn);
        tittleTxt = findViewById(R.id.tittleTxt);
        feeTxt = findViewById(R.id.priceTxt);
        descriptionTxt = findViewById(R.id.descriptionTxt);
        numberOrderTxt = findViewById(R.id.numberOrderTxt);
        stockTxt = findViewById(R.id.stockTxt);
        plusBtn = findViewById(R.id.plusBtn);
        minusBtn = findViewById(R.id.minusBtn);
        picFood = findViewById(R.id.picfood);
    }

    private void getBundle() {
        // Lấy đối tượng Food từ Intent
        object = (Food) getIntent().getSerializableExtra("object");
        if (object == null) {
            Toast.makeText(this, "Error: No food item found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Hiển thị thông tin món ăn
        int drawableResourceId = getResources().getIdentifier(object.getPic(), "drawable", getPackageName());
        if (drawableResourceId != 0) {
            Glide.with(this).load(drawableResourceId).into(picFood);
        } else {
            picFood.setImageResource(R.drawable.cat_3);
        }

        tittleTxt.setText(object.getTitle());
        feeTxt.setText("$" + object.getFee());
        descriptionTxt.setText(object.getDescription());
        stockTxt.setText("Stock: " + object.getUnitStock()); // Hiển thị unitStock
        numberOrderTxt.setText(String.valueOf(numberOrder));

        // Xử lý nút tăng số lượng
        plusBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (numberOrder + 1 > object.getUnitStock()) {
                    Toast.makeText(ShowDetailActivity.this, "Not enough food", Toast.LENGTH_SHORT).show();
                } else {
                    numberOrder += 1;
                    numberOrderTxt.setText(String.valueOf(numberOrder));
                }
            }
        });

        // Xử lý nút giảm số lượng
        minusBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (numberOrder > 1) {
                    numberOrder -= 1;
                    numberOrderTxt.setText(String.valueOf(numberOrder));
                }
            }
        });

        // Xử lý nút thêm vào giỏ hàng
        addToCartBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (object.getUnitStock() == 0) {
                    Toast.makeText(ShowDetailActivity.this, "The dish is out of stock. Please choose another dish to order", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (numberOrder > object.getUnitStock()) {
                    Toast.makeText(ShowDetailActivity.this, "Not enough food", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Tạo một bản sao của object với số lượng yêu cầu
                Food foodToAdd = new Food(object.getTitle(), object.getPic(), object.getDescription(),
                        object.getFee(), numberOrder, object.getCategoryId(), object.getUnitStock());
                managementCart.insertFood(foodToAdd);
                Toast.makeText(ShowDetailActivity.this, object.getTitle() + " added to cart", Toast.LENGTH_SHORT).show();
                finish(); // Quay lại màn hình trước đó sau khi thêm
            }
        });
    }
}