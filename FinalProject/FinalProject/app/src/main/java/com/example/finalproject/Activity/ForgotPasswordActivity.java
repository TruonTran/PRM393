package com.example.finalproject.Activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.finalproject.Helper.DatabaseHelper;
import com.example.finalproject.Models.User;
import com.example.finalproject.R;

public class ForgotPasswordActivity extends AppCompatActivity {
    private EditText etEmail, etPhone, etNewPassword, etConfirmPassword;
    private SharedPreferences preferences;
    private DatabaseHelper dbHelper;
    private Button btnBackToForgot; // Khai báo nút Back to Main
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etNewPassword = findViewById(R.id.etNewPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);

        btnBackToForgot = findViewById(R.id.btnBackToForgot);
        btnBackToForgot.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent intent = new Intent(ForgotPasswordActivity.this, LoginActivity.class);
                startActivity(intent);
                finish();
            }
        });

        preferences = getSharedPreferences("user_prefs", MODE_PRIVATE);
        dbHelper = new DatabaseHelper(this);
    }

    public void onSubmitPasswordClicked(View view) {
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String newPassword = etNewPassword.getText().toString();
        String confirmPassword = etConfirmPassword.getText().toString();

        if (email.isEmpty() || phone.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        try {
            User user = dbHelper.getUserInfo(email, db);
            if (user != null && (user.getPhone() == null ? phone.isEmpty() : user.getPhone().equals(phone))) {
                if (newPassword.equals(confirmPassword)) {
                    boolean isUpdated = dbHelper.updatePassword(email, newPassword, db); // Truyền db vào đây
                    if (isUpdated) {
                        Toast.makeText(this, "Mật khẩu đã được thay đổi", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(ForgotPasswordActivity.this, LoginActivity.class));
                        finish();
                    } else {
                        Toast.makeText(this, "Lỗi cập nhật mật khẩu", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(this, "Mật khẩu và xác nhận mật khẩu không khớp", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Email hoặc số điện thoại không đúng", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        } finally {
            db.close(); // Chỉ đóng db sau khi tất cả thao tác hoàn tất
        }
    }
}