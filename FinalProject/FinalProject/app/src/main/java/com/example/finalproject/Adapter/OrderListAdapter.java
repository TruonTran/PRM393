package com.example.finalproject.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.finalproject.Models.Order;
import com.example.finalproject.R;
import java.util.ArrayList;

public class OrderListAdapter extends RecyclerView.Adapter<OrderListAdapter.ViewHolder> {
    private ArrayList<Order> orders;
    private OnOrderClickListener onOrderClickListener; // Listener để xử lý sự kiện nhấn

    // Interface để xử lý sự kiện nhấn
    public interface OnOrderClickListener {
        void onOrderClick(int orderId);
    }

    public OrderListAdapter(ArrayList<Order> orders) {
        this.orders = orders;
    }

    // Phương thức để thiết lập listener từ bên ngoài
    public void setOnOrderClickListener(OnOrderClickListener listener) {
        this.onOrderClickListener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.viewholder_order_list, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Order order = orders.get(position);
        holder.orderNameTxt.setText(order.getOrderName());
        holder.statusTxt.setText(order.getStatus()); // Hiển thị trạng thái, bao gồm "Decline"

        // Thêm sự kiện nhấn vào item
        holder.itemView.setOnClickListener(v -> {
            if (onOrderClickListener != null) {
                onOrderClickListener.onOrderClick(order.getId());
            }
        });
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView orderNameTxt, statusTxt;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            orderNameTxt = itemView.findViewById(R.id.orderNameTxt);
            statusTxt = itemView.findViewById(R.id.statusTxt);
        }
    }
}