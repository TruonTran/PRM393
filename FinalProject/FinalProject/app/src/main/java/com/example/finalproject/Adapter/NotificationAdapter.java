package com.example.finalproject.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.finalproject.Helper.DatabaseHelper;
import com.example.finalproject.Models.Notification;
import com.example.finalproject.R;

import java.util.ArrayList;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.ViewHolder> {
    private ArrayList<Notification> notifications;
    private Context context;
    private DatabaseHelper dbHelper;

    public NotificationAdapter(ArrayList<Notification> notifications, Context context) {
        this.notifications = notifications;
        this.context = context;
        this.dbHelper = new DatabaseHelper(context);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.viewholder_notification, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Notification notification = notifications.get(position);
        holder.orderIdTxt.setText("Order ID: " + notification.getOrderId());
        holder.orderDateTxt.setText("Order Date: " + notification.getOrderDate());
        holder.statusTxt.setText("Status: " + notification.getStatus());

        holder.itemView.setOnClickListener(v -> {
            dbHelper.markNotificationAsRead(notification.getId());
            notification.setRead(true); // Cập nhật trạng thái trong danh sách
            notifyDataSetChanged();
        });

        holder.deleteBtn.setOnClickListener(v -> {
            dbHelper.deleteNotification(notification.getId());
            notifications.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, notifications.size());
        });
    }

    @Override
    public int getItemCount() {
        return notifications.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView orderIdTxt, orderDateTxt, statusTxt;
        Button deleteBtn;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            orderIdTxt = itemView.findViewById(R.id.orderIdTxt);
            orderDateTxt = itemView.findViewById(R.id.orderDateTxt);
            statusTxt = itemView.findViewById(R.id.statusTxt);
            deleteBtn = itemView.findViewById(R.id.deleteBtn);
        }
    }
}