package com.example.finalproject.Activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.finalproject.Helper.DatabaseHelper;
import com.example.finalproject.R;
import com.example.finalproject.Models.User;

public class LoginActivity extends AppCompatActivity {
    private EditText etEmail, etPassword;
    private DatabaseHelper dbHelper;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        dbHelper = new DatabaseHelper(this);
        dbHelper.logAllUsers(); // Thêm dòng này để kiểm tra
        sharedPreferences = getSharedPreferences("user_prefs", MODE_PRIVATE);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);

        // Kiểm tra xem người dùng đã đăng nhập trước đó chưa
        if (sharedPreferences.getBoolean("isLoggedIn", false)) {
            String role = sharedPreferences.getString("role", "User");
            navigateBasedOnRole(role);
        }
    }

    public void onLoginClicked(View view) {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try {
            if (dbHelper.checkUser(email, password, db)) { // Truyền db vào đây
                User user = dbHelper.getUserInfo(email, db);
                if (user != null) {
                    String fullName = user.getName();
                    String role = user.getRole();
                    Log.d("LoginActivity", "User role: " + role);

                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putBoolean("isLoggedIn", true);
                    editor.putString("userEmail", email);
                    editor.putString("fullName", fullName);
                    editor.putString("role", role);
                    editor.apply();

                    Toast.makeText(this, "Đăng nhập thành công!", Toast.LENGTH_SHORT).show();
                    navigateBasedOnRole(role);
                } else {
                    Toast.makeText(this, "Không tìm thấy thông tin người dùng", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Email hoặc mật khẩu không đúng", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Lỗi đăng nhập: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            Log.e("LoginActivity", "Login error: " + e.getMessage());
        } finally {
            db.close(); // Chỉ đóng db sau khi tất cả thao tác hoàn tất
        }
    }

    public void onForgotPasswordClicked(View view) {
        Intent intent = new Intent(this, ForgotPasswordActivity.class);
        startActivity(intent);
    }

    public void onGoToRegisterClicked(View view) {
        startActivity(new Intent(this, RegisterActivity.class));
    }

    private void navigateBasedOnRole(String role) {
        if ("Admin".equals(role)) {
            startActivity(new Intent(this, AdminActivity.class));
        } else {
            startActivity(new Intent(this, MainActivity.class));
        }
        finish();
    }
}