package com.example.finalproject.Helper;

import android.content.Context;
import android.content.SharedPreferences;
import android.widget.Toast;
import com.example.finalproject.Interface.ChangNumberItemsListener;
import com.example.finalproject.Models.Food;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;

public class ManagementCart {
    private Context context;
    private SharedPreferences sharedPreferences;
    private SharedPreferences.Editor editor;
    private static final String PREF_NAME = "CartPrefs";
    private static final String KEY_CART_LIST = "cart_list";
    private Gson gson;
    private DatabaseHelper dbHelper;

    public ManagementCart(Context context) {
        this.context = context;
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
        gson = new Gson();
        dbHelper = new DatabaseHelper(context);
    }

    public void saveCart(ArrayList<Food> cartList) {
        String json = gson.toJson(cartList);
        editor.putString(KEY_CART_LIST, json);
        editor.apply();
    }

    public ArrayList<Food> getlistCart() {
        String json = sharedPreferences.getString(KEY_CART_LIST, null);
        if (json != null) {
            Type type = new TypeToken<ArrayList<Food>>() {}.getType();
            return gson.fromJson(json, type);
        }
        return new ArrayList<>();
    }

    public void insertFood(Food item) {
        ArrayList<Food> listCart = getlistCart();
        int currentStock = dbHelper.getFoodStock(item.getTitle());
        if (currentStock == -1) {
            Toast.makeText(context, "Error: Food not found", Toast.LENGTH_SHORT).show();
            return;
        }
        if (currentStock == 0) {
            Toast.makeText(context, "The dish is out of stock. Please choose another dish to order", Toast.LENGTH_SHORT).show();
            return;
        }
        int requestedQuantity = item.getNumberIncart();
        if (requestedQuantity > currentStock) {
            Toast.makeText(context, "Not enough food", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean existAlready = false;
        int position = -1;

        for (int i = 0; i < listCart.size(); i++) {
            if (listCart.get(i).getTitle().equals(item.getTitle())) {
                existAlready = true;
                position = i;
                break;
            }
        }

        if (existAlready) {
            int newNumber = listCart.get(position).getNumberIncart() + requestedQuantity;
            if (newNumber > currentStock) {
                Toast.makeText(context, "Not enough food", Toast.LENGTH_SHORT).show();
                return;
            }
            listCart.get(position).setNumberIncart(newNumber);
        } else {
            item.setUnitStock(currentStock); // Đồng bộ unitStock từ DB
            listCart.add(item);
        }
        saveCart(listCart);
        Toast.makeText(context, item.getTitle() + " đã được thêm vào giỏ hàng", Toast.LENGTH_SHORT).show();
    }

    public void plusNumberFood(ArrayList<Food> listFood, int position, ChangNumberItemsListener changeNumberItemsListener) {
        Food food = listFood.get(position);
        int newNumber = food.getNumberIncart() + 1;

        // Kiểm tra unitStock khi tăng số lượng
        if (newNumber > food.getUnitStock()) {
            Toast.makeText(context, "Not enough food", Toast.LENGTH_SHORT).show();
            return;
        }

        food.setNumberIncart(newNumber);
        saveCart(listFood);
        changeNumberItemsListener.changed();
    }

    public void minusNumberFood(ArrayList<Food> listFood, int position, ChangNumberItemsListener changeNumberItemsListener) {
        if (listFood.get(position).getNumberIncart() > 1) { // Không xóa, chỉ giảm nếu > 1
            listFood.get(position).setNumberIncart(listFood.get(position).getNumberIncart() - 1);
            saveCart(listFood);
            changeNumberItemsListener.changed();
        }
    }

    public Double getTotalFee() {
        ArrayList<Food> listFood = getlistCart();
        double fee = 0;
        for (Food food : listFood) {
            fee += (food.getFee() * food.getNumberIncart());
        }
        return fee;
    }
}