package com.example.finalproject.Adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.finalproject.Models.Food;
import com.example.finalproject.R;
import com.example.finalproject.Activity.ShowDetailActivity;

import java.util.ArrayList;

public class PopularAdapter extends RecyclerView.Adapter<PopularAdapter.ViewHolder> {
    ArrayList<Food> popularFood;

    public PopularAdapter(ArrayList<Food> popularFood) {
        this.popularFood = popularFood;
    }

    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View inflate = LayoutInflater.from(parent.getContext()).inflate(R.layout.viewholder_popular, parent, false);
        return new ViewHolder(inflate);
    }

    @Override
    public void onBindViewHolder(@NonNull PopularAdapter.ViewHolder holder, int position) {
        Food food = popularFood.get(position);
        holder.title.setText(food.getTitle());
        holder.fee.setText(String.valueOf(food.getFee()));
        holder.unitStock.setText("Stock: " + food.getUnitStock());

        Context context = holder.itemView.getContext();
        int drawableResourceId = context.getResources().getIdentifier(
                food.getPic(), "drawable", context.getPackageName());
        if (drawableResourceId != 0) {
            Glide.with(context).load(drawableResourceId).into(holder.pic);
        }

        holder.addBtn.setOnClickListener(view -> {
            Intent intent = new Intent(context, ShowDetailActivity.class);
            intent.putExtra("object", food);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return popularFood.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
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