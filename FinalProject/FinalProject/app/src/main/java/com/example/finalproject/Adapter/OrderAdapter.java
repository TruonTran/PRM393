package com.example.finalproject.Adapter;

import android.content.Context;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.finalproject.Activity.OrderDetailActivity;
import com.example.finalproject.Helper.DatabaseHelper;
import com.example.finalproject.Models.Order;
import com.example.finalproject.R;
import java.util.ArrayList;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.ViewHolder> {
    private ArrayList<Order> orders;
    private Context context;
    private DatabaseHelper dbHelper;
    private SQLiteDatabase db;

    public OrderAdapter(ArrayList<Order> orders, Context context, SQLiteDatabase db) {
        this.orders = orders;
        this.context = context;
        this.dbHelper = DatabaseHelper.getInstance(context); // Sử dụng singleton để đảm bảo context
        this.db = db;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.viewholder_order, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Order order = orders.get(position);
        holder.orderIdTxt.setText(String.valueOf(order.getId()));
        holder.orderNameTxt.setText(order.getOrderName());
        holder.fullNameTxt.setText(dbHelper.getUserInfo(order.getUserEmail(), db).getName());

        // Hiển thị trạng thái hiện tại trên nút Confirm và vô hiệu hóa nút Decline khi cần
        if (order.getStatus().equals("Pending")) {
            holder.confirmBtn.setText("Pending");
            holder.confirmBtn.setEnabled(true);
            holder.declineBtn.setEnabled(true);
        } else if (order.getStatus().equals("Awaiting Payment")) {
            holder.confirmBtn.setText("Awaiting Payment");
            holder.confirmBtn.setEnabled(true);
            holder.declineBtn.setEnabled(true);
        } else if (order.getStatus().equals("Paid")) {
            holder.confirmBtn.setText("Paid");
            holder.confirmBtn.setEnabled(false);
            holder.declineBtn.setEnabled(false);
        } else if (order.getStatus().equals("Decline")) {
            holder.confirmBtn.setText("Declined");
            holder.confirmBtn.setEnabled(false);
            holder.declineBtn.setEnabled(false);
        }

        holder.confirmBtn.setOnClickListener(v -> {
            if (order.getStatus().equals("Pending")) {
                dbHelper.updateOrderStatus(order.getId(), "Awaiting Payment", db);
            } else if (order.getStatus().equals("Awaiting Payment")) {
                dbHelper.updateOrderStatus(order.getId(), "Paid", db);
            }
            orders = dbHelper.getAllOrders(db);
            notifyDataSetChanged();
        });

        holder.orderDetailsLayout.setOnClickListener(v -> {
            Intent intent = new Intent(context, OrderDetailActivity.class);
            intent.putExtra("orderId", order.getId());
            context.startActivity(intent);
        });

        holder.declineBtn.setOnClickListener(v -> {
            dbHelper.updateOrderStatus(order.getId(), "Decline", db);
            orders = dbHelper.getAllOrders(db);
            notifyDataSetChanged();
        });
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView orderIdTxt, orderNameTxt, fullNameTxt, orderDateTxt, phoneTxt;
        Button confirmBtn, declineBtn;
        LinearLayout orderDetailsLayout;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            orderIdTxt = itemView.findViewById(R.id.orderIdTxt);
            orderNameTxt = itemView.findViewById(R.id.orderNameTxt);
            fullNameTxt = itemView.findViewById(R.id.fullNameTxt);
            orderDateTxt = itemView.findViewById(R.id.orderDateTxt);
            phoneTxt = itemView.findViewById(R.id.phoneTxt);
            confirmBtn = itemView.findViewById(R.id.confirmBtn);
            declineBtn = itemView.findViewById(R.id.declineBtn);
            orderDetailsLayout = itemView.findViewById(R.id.orderdetailsTxt);
        }
    }
}