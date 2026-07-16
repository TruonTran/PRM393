package com.example.finalproject.Adapter;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.finalproject.Activity.ShowDetailActivity;
import com.example.finalproject.Models.Food;
import com.example.finalproject.R;

import java.util.ArrayList;

public class FoodAdapter extends RecyclerView.Adapter<FoodAdapter.ViewHolder> {
    private ArrayList<Food> foodList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Food food);
    }

    public FoodAdapter(ArrayList<Food> foodList) {
        this.foodList = foodList;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void updateList(ArrayList<Food> newList) {
        this.foodList = newList;
        notifyDataSetChanged();
        Log.d("FoodAdapter", "Updated list with " + newList.size() + " items");
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.viewholder_popular, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Food food = foodList.get(position);
        holder.title.setText(food.getTitle());
        holder.fee.setText("$" + food.getFee());
        holder.unitStock.setText("Stock: " + food.getUnitStock());

        Context context = holder.itemView.getContext();
        int drawableResourceId = context.getResources().getIdentifier(
                food.getPic(), "drawable", context.getPackageName());
        if (drawableResourceId != 0) {
            Glide.with(context).load(drawableResourceId).into(holder.pic);
        } else {
            holder.pic.setImageResource(R.drawable.pop_1);
        }

        // Xử lý sự kiện nhấn vào item
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(food);
            } else {
                // Nếu không có listener (trường hợp dùng trong danh sách phổ biến), chuyển sang ShowDetailActivity
                Intent intent = new Intent(context, ShowDetailActivity.class);
                intent.putExtra("object", food);
                context.startActivity(intent);
            }
        });

        holder.addBtn.setOnClickListener(v -> {
            Intent intent = new Intent(context, ShowDetailActivity.class);
            intent.putExtra("object", food);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return foodList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title, fee, addBtn, unitStock;
        ImageView pic;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.title);
            fee = itemView.findViewById(R.id.fee);
            pic = itemView.findViewById(R.id.pic);
            addBtn = itemView.findViewById(R.id.addBtn);
            unitStock = itemView.findViewById(R.id.unitStock);
        }
    }
}