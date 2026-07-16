package com.example.finalproject.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.finalproject.Models.Food;
import com.example.finalproject.Helper.ManagementCart;
import com.example.finalproject.Interface.ChangNumberItemsListener;
import com.example.finalproject.R;
import java.util.ArrayList;

public class CartListAdapter extends RecyclerView.Adapter<CartListAdapter.ViewHolder> {
    private ArrayList<Food> foods;
    private ManagementCart managementCart;
    private ChangNumberItemsListener changNumberItemsListener;
    private boolean isCartMode; // Thêm biến để xác định chế độ

    public CartListAdapter(ArrayList<Food> foods, Context context, ChangNumberItemsListener changNumberItemsListener, boolean isCartMode) {
        this.foods = foods;
        this.managementCart = new ManagementCart(context);
        this.changNumberItemsListener = changNumberItemsListener;
        this.isCartMode = isCartMode; // true cho giỏ hàng, false cho chi tiết đơn hàng
    }

    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View inflate = LayoutInflater.from(parent.getContext()).inflate(R.layout.viewholder_cart, parent, false);
        return new ViewHolder(inflate);
    }

    @Override
    public void onBindViewHolder(@NonNull CartListAdapter.ViewHolder holder, int position) {
        int absolutePosition = holder.getAdapterPosition();
        if (absolutePosition == RecyclerView.NO_POSITION) {
            return;
        }

        Food foodItem = foods.get(absolutePosition);

        holder.title.setText(foodItem.getTitle());
        holder.feeEachItem.setText(String.valueOf(foodItem.getFee()));
        holder.totalEachItem.setText(String.valueOf(Math.round(foodItem.getNumberIncart() * foodItem.getFee() * 100) / 100));
        holder.num.setText(String.valueOf(foodItem.getNumberIncart()));

        int drawableResourceId = holder.itemView.getContext().getResources()
                .getIdentifier(foodItem.getPic(), "drawable", holder.itemView.getContext().getPackageName());
        Glide.with(holder.itemView.getContext()).load(drawableResourceId).into(holder.pic);

        // Ẩn nút minus, plus và remove trong chế độ OrderDetailActivity
        if (isCartMode) {
            holder.removeItemBtn.setVisibility(View.VISIBLE);
            holder.plusItem.setVisibility(View.VISIBLE);
            holder.minusItem.setVisibility(View.VISIBLE);

            // Xử lý nút X để xóa món ăn
            holder.removeItemBtn.setOnClickListener(view -> {
                foods.remove(absolutePosition);
                managementCart.saveCart(foods);
                notifyItemRemoved(absolutePosition);
                changNumberItemsListener.changed();
            });

            // Xử lý nút "+" để tăng số lượng
            holder.plusItem.setOnClickListener(view -> {
                managementCart.plusNumberFood(foods, absolutePosition, () -> {
                    notifyItemChanged(absolutePosition);
                    changNumberItemsListener.changed();
                });
            });

            // Xử lý nút "-" để giảm số lượng, không dưới 1
            holder.minusItem.setOnClickListener(view -> {
                if (foodItem.getNumberIncart() > 1) {
                    managementCart.minusNumberFood(foods, absolutePosition, () -> {
                        notifyItemChanged(absolutePosition);
                        changNumberItemsListener.changed();
                    });
                }
            });
        } else {
            holder.removeItemBtn.setVisibility(View.GONE);
            holder.plusItem.setVisibility(View.GONE);
            holder.minusItem.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return foods.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView title, feeEachItem, totalEachItem, num;
        ImageView pic, plusItem, minusItem, removeItemBtn;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.titleTxt);
            feeEachItem = itemView.findViewById(R.id.feeEachItem);
            pic = itemView.findViewById(R.id.picCart);
            totalEachItem = itemView.findViewById(R.id.totalEachItem);
            num = itemView.findViewById(R.id.numberItemTxt);
            plusItem = itemView.findViewById(R.id.plusCartBtn);
            minusItem = itemView.findViewById(R.id.minusCartBtn);
            removeItemBtn = itemView.findViewById(R.id.removeItemBtn);
        }
    }
}