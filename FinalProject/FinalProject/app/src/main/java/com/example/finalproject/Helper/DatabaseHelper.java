package com.example.finalproject.Helper;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.os.Build;
import android.util.Log;

import androidx.core.app.NotificationCompat;

import com.example.finalproject.Activity.NotificationsActivity;
import com.example.finalproject.Models.Category;
import com.example.finalproject.Models.Food;
import com.example.finalproject.Models.Notification;
import com.example.finalproject.Models.Order;
import com.example.finalproject.Models.User;
import com.example.finalproject.R;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "UserDatabase.db";
    private static final int DATABASE_VERSION = 15;
    private final Context context;

    // Bảng Users
    public static final String TABLE_USERS = "users";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_NAME = "name";
    public static final String COLUMN_EMAIL = "email";
    public static final String COLUMN_PHONE = "phone";
    public static final String COLUMN_PASSWORD = "password";
    public static final String COLUMN_ROLE = "role";

    // Bảng Categories
    public static final String TABLE_CATEGORIES = "categories";
    public static final String COLUMN_CATEGORY_ID = "category_id";
    public static final String COLUMN_CATEGORY_TITLE = "title";
    public static final String COLUMN_CATEGORY_PIC = "pic";

    // Bảng Foods
    public static final String TABLE_FOODS = "foods";
    public static final String COLUMN_FOOD_ID = "food_id";
    public static final String COLUMN_FOOD_TITLE = "title";
    public static final String COLUMN_FOOD_PIC = "pic";
    public static final String COLUMN_FOOD_DESCRIPTION = "description";
    public static final String COLUMN_FOOD_FEE = "fee";
    public static final String COLUMN_FOOD_CATEGORY_ID = "category_id";
    public static final String COLUMN_FOOD_UNIT_STOCK = "unit_stock";

    // Bảng Orders
    public static final String TABLE_ORDERS = "orders";
    public static final String COLUMN_ORDER_ID = "order_id";
    public static final String COLUMN_USER_EMAIL = "user_email";
    public static final String COLUMN_ORDER_NAME = "order_name";
    public static final String COLUMN_STATUS = "status";
    public static final String COLUMN_TOTAL_FEE = "total_fee";
    public static final String COLUMN_ORDER_DATE = "order_date";
    public static final String COLUMN_ADDRESS = "address"; // Thêm cột address

    // Bảng Order Details
    public static final String TABLE_ORDER_DETAILS = "order_details";
    public static final String COLUMN_ORDER_DETAIL_ID = "order_detail_id";
    public static final String COLUMN_ORDER_ID_FK = "order_id";
    public static final String COLUMN_QUANTITY = "quantity";

    // Bảng Notifications
    public static final String TABLE_NOTIFICATIONS = "notifications";
    public static final String COLUMN_NOTIFICATION_ID = "notification_id";
    public static final String COLUMN_NOTIFICATION_DATE = "notification_date";
    public static final String COLUMN_ORDER_STATUS = "order_status";
    public static final String COLUMN_IS_READ = "is_read";

    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        this.context = context;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        try {
            String createUsersTable = "CREATE TABLE " + TABLE_USERS + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_NAME + " TEXT, " +
                    COLUMN_EMAIL + " TEXT UNIQUE, " +
                    COLUMN_PHONE + " TEXT UNIQUE, " +
                    COLUMN_PASSWORD + " TEXT, " +
                    COLUMN_ROLE + " TEXT DEFAULT 'User')";
            db.execSQL(createUsersTable);

            String createCategoriesTable = "CREATE TABLE " + TABLE_CATEGORIES + " (" +
                    COLUMN_CATEGORY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_CATEGORY_TITLE + " TEXT, " +
                    COLUMN_CATEGORY_PIC + " TEXT)";
            db.execSQL(createCategoriesTable);

            String createFoodsTable = "CREATE TABLE " + TABLE_FOODS + " (" +
                    COLUMN_FOOD_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_FOOD_TITLE + " TEXT, " +
                    COLUMN_FOOD_PIC + " TEXT, " +
                    COLUMN_FOOD_DESCRIPTION + " TEXT, " +
                    COLUMN_FOOD_FEE + " REAL, " +
                    COLUMN_FOOD_CATEGORY_ID + " INTEGER, " +
                    COLUMN_FOOD_UNIT_STOCK + " INTEGER DEFAULT 5, " +
                    "FOREIGN KEY (" + COLUMN_FOOD_CATEGORY_ID + ") REFERENCES " + TABLE_CATEGORIES + "(" + COLUMN_CATEGORY_ID + "))";
            db.execSQL(createFoodsTable);

            String createOrdersTable = "CREATE TABLE " + TABLE_ORDERS + " (" +
                    COLUMN_ORDER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_USER_EMAIL + " TEXT, " +
                    COLUMN_ORDER_NAME + " TEXT, " +
                    COLUMN_STATUS + " TEXT, " +
                    COLUMN_TOTAL_FEE + " REAL, " +
                    COLUMN_ORDER_DATE + " TEXT, " +
                    COLUMN_ADDRESS + " TEXT, " +
                    "rating REAL DEFAULT -1, " + // Thêm cột rating
                    "FOREIGN KEY (" + COLUMN_USER_EMAIL + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_EMAIL + "))";
            db.execSQL(createOrdersTable);

            String createOrderDetailsTable = "CREATE TABLE " + TABLE_ORDER_DETAILS + " (" +
                    COLUMN_ORDER_DETAIL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_ORDER_ID_FK + " INTEGER, " +
                    COLUMN_FOOD_TITLE + " TEXT, " +
                    COLUMN_QUANTITY + " INTEGER, " +
                    "FOREIGN KEY (" + COLUMN_ORDER_ID_FK + ") REFERENCES " + TABLE_ORDERS + "(" + COLUMN_ORDER_ID + "))";
            db.execSQL(createOrderDetailsTable);

            String createNotificationsTable = "CREATE TABLE " + TABLE_NOTIFICATIONS + " (" +
                    COLUMN_NOTIFICATION_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_ORDER_ID + " INTEGER, " +
                    COLUMN_NOTIFICATION_DATE + " TEXT, " +
                    COLUMN_STATUS + " TEXT, " +
                    COLUMN_IS_READ + " INTEGER DEFAULT 0, " +
                    "FOREIGN KEY (" + COLUMN_ORDER_ID + ") REFERENCES " + TABLE_ORDERS + "(" + COLUMN_ORDER_ID + "))";
            db.execSQL(createNotificationsTable);

            String insertAdmin = "INSERT INTO " + TABLE_USERS + " (" +
                    COLUMN_NAME + ", " + COLUMN_EMAIL + ", " + COLUMN_PHONE + ", " + COLUMN_PASSWORD + ", " + COLUMN_ROLE +
                    ") VALUES ('Admin', 'admin@example.com', NULL, 'admin123', 'Admin')";
            db.execSQL(insertAdmin);
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error creating database: " + e.getMessage());
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 15) {
            db.execSQL("ALTER TABLE " + TABLE_ORDERS + " ADD COLUMN rating REAL DEFAULT -1");
        }
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NOTIFICATIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ORDER_DETAILS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ORDERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_FOODS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CATEGORIES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    // Thêm danh mục mới
    public boolean insertCategory(String title, String pic) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_CATEGORY_TITLE, title);
        values.put(COLUMN_CATEGORY_PIC, pic);

        try {
            long result = db.insert(TABLE_CATEGORIES, null, values);
            return result != -1;
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error inserting category: " + e.getMessage());
            return false;
        } finally {
            db.close();
        }
    }

    // Thêm món ăn mới
    public boolean insertFood(String title, String pic, String description, double fee, int categoryId, int unitStock) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_FOOD_TITLE, title);
        values.put(COLUMN_FOOD_PIC, pic);
        values.put(COLUMN_FOOD_DESCRIPTION, description);
        values.put(COLUMN_FOOD_FEE, fee);
        values.put(COLUMN_FOOD_CATEGORY_ID, categoryId);
        values.put(COLUMN_FOOD_UNIT_STOCK, unitStock);

        try {
            long result = db.insert(TABLE_FOODS, null, values);
            return result != -1;
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error inserting food: " + e.getMessage());
            return false;
        } finally {
            db.close();
        }
    }

    // Lấy tất cả danh mục
    public ArrayList<Category> getAllCategories() {
        ArrayList<Category> categoryList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        try (Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_CATEGORIES, null)) {
            if (cursor.moveToFirst()) {
                do {
                    int idIndex = cursor.getColumnIndex(COLUMN_CATEGORY_ID);
                    int titleIndex = cursor.getColumnIndex(COLUMN_CATEGORY_TITLE);
                    int picIndex = cursor.getColumnIndex(COLUMN_CATEGORY_PIC);

                    int id = idIndex != -1 ? cursor.getInt(idIndex) : 0;
                    String title = titleIndex != -1 ? cursor.getString(titleIndex) : "";
                    String pic = picIndex != -1 ? cursor.getString(picIndex) : "";

                    categoryList.add(new Category(id, title, pic));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error getting categories: " + e.getMessage());
        } finally {
            db.close();
        }
        return categoryList;
    }

    // Cập nhật món ăn
    public boolean updateFood(String title, String pic, String description, double fee, int categoryId, int unitStock) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_FOOD_PIC, pic);
        values.put(COLUMN_FOOD_DESCRIPTION, description);
        values.put(COLUMN_FOOD_FEE, fee);
        values.put(COLUMN_FOOD_CATEGORY_ID, categoryId);
        values.put(COLUMN_FOOD_UNIT_STOCK, unitStock);

        try {
            int rowsAffected = db.update(TABLE_FOODS, values, COLUMN_FOOD_TITLE + "=?", new String[]{title});
            return rowsAffected > 0;
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error updating food: " + e.getMessage());
            return false;
        } finally {
            db.close();
        }
    }

    // Xóa món ăn
    public boolean deleteFood(String title) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            int rowsAffected = db.delete(TABLE_FOODS, COLUMN_FOOD_TITLE + "=?", new String[]{title});
            return rowsAffected > 0;
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error deleting food: " + e.getMessage());
            return false;
        } finally {
            db.close();
        }
    }

    // Lấy category_id của món ăn
    public int getCategoryIdForFood(String foodTitle) {
        SQLiteDatabase db = this.getReadableDatabase();
        int categoryId = -1;
        try (Cursor cursor = db.rawQuery("SELECT " + COLUMN_FOOD_CATEGORY_ID + " FROM " + TABLE_FOODS + " WHERE " + COLUMN_FOOD_TITLE + " = ?",
                new String[]{foodTitle})) {
            if (cursor.moveToFirst()) {
                int index = cursor.getColumnIndex(COLUMN_FOOD_CATEGORY_ID);
                if (index != -1) {
                    categoryId = cursor.getInt(index);
                }
            }
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error getting category ID: " + e.getMessage());
        } finally {
            db.close();
        }
        return categoryId;
    }

    // Lấy tất cả món ăn
    public ArrayList<Food> getAllFoods() {
        ArrayList<Food> foodList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        try (Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_FOODS, null)) {
            if (cursor.moveToFirst()) {
                do {
                    int titleIndex = cursor.getColumnIndex(COLUMN_FOOD_TITLE);
                    int picIndex = cursor.getColumnIndex(COLUMN_FOOD_PIC);
                    int descIndex = cursor.getColumnIndex(COLUMN_FOOD_DESCRIPTION);
                    int feeIndex = cursor.getColumnIndex(COLUMN_FOOD_FEE);
                    int categoryIdIndex = cursor.getColumnIndex(COLUMN_FOOD_CATEGORY_ID);
                    int stockIndex = cursor.getColumnIndex(COLUMN_FOOD_UNIT_STOCK);

                    String title = (titleIndex != -1) ? cursor.getString(titleIndex) : "";
                    String pic = (picIndex != -1) ? cursor.getString(picIndex) : "";
                    String description = (descIndex != -1) ? cursor.getString(descIndex) : "";
                    double fee = (feeIndex != -1) ? cursor.getDouble(feeIndex) : 0.0;
                    int categoryId = (categoryIdIndex != -1) ? cursor.getInt(categoryIdIndex) : 0;
                    int unitStock = (stockIndex != -1) ? cursor.getInt(stockIndex) : 5;

                    Food food = new Food(title, pic, description, fee, 0, categoryId, unitStock);
                    foodList.add(food);
                    Log.d("DatabaseHelper", "Loaded food: " + food.getTitle());
                } while (cursor.moveToNext());
            } else {
                Log.d("DatabaseHelper", "No foods found in database");
            }
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error getting foods: " + e.getMessage());
        } finally {
            db.close();
        }
        Log.d("DatabaseHelper", "Total foods loaded: " + foodList.size());
        return foodList;
    }

    // Kiểm tra email tồn tại
    public boolean checkEmailExists(String email, SQLiteDatabase db) {
        try (Cursor cursor = db.query(TABLE_USERS, null, COLUMN_EMAIL + "=?", new String[]{email}, null, null, null)) {
            return cursor.getCount() > 0;
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error checking email existence: " + e.getMessage());
            return false;
        }
    }
    // Lấy thông tin người dùng
    public User getUserInfo(String email, SQLiteDatabase db) {
        try (Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_NAME, COLUMN_EMAIL, COLUMN_PHONE, COLUMN_PASSWORD, COLUMN_ROLE},
                COLUMN_EMAIL + "=?", new String[]{email}, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int nameIndex = cursor.getColumnIndex(COLUMN_NAME);
                int emailIndex = cursor.getColumnIndex(COLUMN_EMAIL);
                int phoneIndex = cursor.getColumnIndex(COLUMN_PHONE);
                int passwordIndex = cursor.getColumnIndex(COLUMN_PASSWORD);
                int roleIndex = cursor.getColumnIndex(COLUMN_ROLE);

                String name = (nameIndex != -1) ? cursor.getString(nameIndex) : "";
                String userEmail = (emailIndex != -1) ? cursor.getString(emailIndex) : "";
                String phone = (phoneIndex != -1 && !cursor.isNull(phoneIndex)) ? cursor.getString(phoneIndex) : null;
                String password = (passwordIndex != -1) ? cursor.getString(passwordIndex) : "";
                String role = (roleIndex != -1) ? cursor.getString(roleIndex) : "User";

                return new User(name, userEmail, phone, password, role);
            }
            return null;
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error getting user info: " + e.getMessage());
            return null;
        }
        // Không đóng db ở đây vì db được quản lý bởi caller
    }

    // Kiểm tra số điện thoại tồn tại
    public boolean checkPhoneExists(String phone, SQLiteDatabase db) {
        if (phone == null || phone.isEmpty()) {
            return false;
        }
        try (Cursor cursor = db.query(TABLE_USERS, null, COLUMN_PHONE + "=?", new String[]{phone}, null, null, null)) {
            return cursor.getCount() > 0;
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error checking phone existence: " + e.getMessage());
            return false;
        }
    }

    // Ghi log tất cả người dùng
    public void logAllUsers() {
        SQLiteDatabase db = this.getReadableDatabase();
        try (Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USERS, null)) {
            if (cursor.moveToFirst()) {
                do {
                    int nameIndex = cursor.getColumnIndex(COLUMN_NAME);
                    int emailIndex = cursor.getColumnIndex(COLUMN_EMAIL);
                    int roleIndex = cursor.getColumnIndex(COLUMN_ROLE);

                    String name = nameIndex != -1 ? cursor.getString(nameIndex) : "";
                    String email = emailIndex != -1 ? cursor.getString(emailIndex) : "";
                    String role = roleIndex != -1 ? cursor.getString(roleIndex) : "";

                    Log.d("DatabaseHelper", "User: " + name + ", Email: " + email + ", Role: " + role);
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error logging all users: " + e.getMessage());
        } finally {
            db.close();
        }
    }

    // Cập nhật mật khẩu
    public boolean updatePassword(String email, String newPassword, SQLiteDatabase db) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_PASSWORD, newPassword);
        try {
            int rowsUpdated = db.update(TABLE_USERS, values, COLUMN_EMAIL + "=?", new String[]{email});
            return rowsUpdated > 0;
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error updating password: " + e.getMessage());
            return false;
        }
        // Không đóng db ở đây vì db được quản lý bởi caller
    }

    // Thêm người dùng mới
    public boolean insertUser(String name, String email, String phone, String password, String role) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, name);
        values.put(COLUMN_EMAIL, email);
        if (phone != null && !phone.isEmpty()) {
            values.put(COLUMN_PHONE, phone);
        } else {
            values.putNull(COLUMN_PHONE);
        }
        values.put(COLUMN_PASSWORD, password);
        values.put(COLUMN_ROLE, role);

        try {
            long result = db.insert(TABLE_USERS, null, values);
            Log.d("DatabaseHelper", "Insert user result: " + result);
            return result != -1;
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error inserting user: " + e.getMessage());
            return false;
        } finally {
            db.close();
        }
    }

    // Kiểm tra người dùng
    public boolean checkUser(String email, String password, SQLiteDatabase db) {
        try (Cursor cursor = db.query(TABLE_USERS, null, COLUMN_EMAIL + "=? AND " + COLUMN_PASSWORD + "=?",
                new String[]{email, password}, null, null, null)) {
            return cursor.getCount() > 0;
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error checking user: " + e.getMessage());
            return false;
        }
        // Không đóng db ở đây vì db được quản lý bởi caller
    }

    // Kiểm tra đăng nhập
    public boolean checkLogin(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        try (Cursor cursor = db.query(TABLE_USERS, null, COLUMN_EMAIL + "=? AND " + COLUMN_PASSWORD + "=?",
                new String[]{email, password}, null, null, null)) {
            return cursor.getCount() > 0;
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error checking login: " + e.getMessage());
            return false;
        } finally {
            db.close();
        }
    }

    // Lấy tất cả người dùng
    public ArrayList<User> getAllUsers() {
        ArrayList<User> userList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        try (Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USERS, null)) {
            if (cursor.moveToFirst()) {
                do {
                    int nameIndex = cursor.getColumnIndex(COLUMN_NAME);
                    int emailIndex = cursor.getColumnIndex(COLUMN_EMAIL);
                    int phoneIndex = cursor.getColumnIndex(COLUMN_PHONE);
                    int passwordIndex = cursor.getColumnIndex(COLUMN_PASSWORD);
                    int roleIndex = cursor.getColumnIndex(COLUMN_ROLE);

                    String name = (nameIndex != -1) ? cursor.getString(nameIndex) : "";
                    String email = (emailIndex != -1) ? cursor.getString(emailIndex) : "";
                    String phone = (phoneIndex != -1 && !cursor.isNull(phoneIndex)) ? cursor.getString(phoneIndex) : null;
                    String password = (passwordIndex != -1) ? cursor.getString(passwordIndex) : "";
                    String role = (roleIndex != -1) ? cursor.getString(roleIndex) : "User";

                    userList.add(new User(name, email, phone, password, role));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error getting all users: " + e.getMessage());
        } finally {
            db.close();
        }
        return userList;
    }

    // Xóa người dùng
    public boolean deleteUser(String email) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            int rowsDeleted = db.delete(TABLE_USERS, COLUMN_EMAIL + "=?", new String[]{email});
            return rowsDeleted > 0;
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error deleting user: " + e.getMessage());
            return false;
        } finally {
            db.close();
        }
    }

    // Cập nhật thông tin người dùng
    public boolean updateUser(String oldEmail, String newName, String newPhone, String newPassword, String newRole, String newEmail, SQLiteDatabase db) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, newName);
        if (newPhone != null && !newPhone.isEmpty()) {
            if (checkPhoneExists(newPhone, db)) {
                User currentUser = getUserInfo(oldEmail, db); // Truyền db vào đây
                if (currentUser != null && !newPhone.equals(currentUser.getPhone())) {
                    Log.e("DatabaseHelper", "Phone number " + newPhone + " already exists");
                    return false;
                }
            }
            values.put(COLUMN_PHONE, newPhone);
        } else {
            values.putNull(COLUMN_PHONE);
        }
        values.put(COLUMN_PASSWORD, newPassword);
        values.put(COLUMN_ROLE, newRole);

        try {
            if (!oldEmail.equals(newEmail)) {
                if (checkEmailExists(newEmail, db)) {
                    Log.e("DatabaseHelper", "Email " + newEmail + " already exists");
                    return false;
                }
                values.put(COLUMN_EMAIL, newEmail);
            }

            int rowsUpdated = db.update(TABLE_USERS, values, COLUMN_EMAIL + "=?", new String[]{oldEmail});
            if (rowsUpdated > 0) {
                Log.d("DatabaseHelper", "User updated successfully: " + oldEmail + " -> " + newEmail);
                return true;
            } else {
                Log.e("DatabaseHelper", "No rows updated for email: " + oldEmail);
                return false;
            }
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error updating user: " + e.getMessage());
            return false;
        }
        // Không đóng db ở đây vì db được quản lý bởi caller
    }
    // Lấy món ăn theo danh mục
    public ArrayList<Food> getFoodsByCategory(String categoryTitle) {
        ArrayList<Food> foodList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        int categoryId = -1;
        try (Cursor categoryCursor = db.rawQuery("SELECT " + COLUMN_CATEGORY_ID + " FROM " + TABLE_CATEGORIES + " WHERE " + COLUMN_CATEGORY_TITLE + " = ?",
                new String[]{categoryTitle})) {
            if (categoryCursor.moveToFirst()) {
                int columnIndex = categoryCursor.getColumnIndex(COLUMN_CATEGORY_ID);
                if (columnIndex != -1) {
                    categoryId = categoryCursor.getInt(columnIndex);
                }
            }
        }

        if (categoryId != -1) {
            try (Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_FOODS + " WHERE " + COLUMN_FOOD_CATEGORY_ID + " = ?",
                    new String[]{String.valueOf(categoryId)})) {
                if (cursor.moveToFirst()) {
                    do {
                        int titleIndex = cursor.getColumnIndex(COLUMN_FOOD_TITLE);
                        int picIndex = cursor.getColumnIndex(COLUMN_FOOD_PIC);
                        int descIndex = cursor.getColumnIndex(COLUMN_FOOD_DESCRIPTION);
                        int feeIndex = cursor.getColumnIndex(COLUMN_FOOD_FEE);
                        int categoryIdIndex = cursor.getColumnIndex(COLUMN_FOOD_CATEGORY_ID);
                        int stockIndex = cursor.getColumnIndex(COLUMN_FOOD_UNIT_STOCK);

                        String title = (titleIndex != -1) ? cursor.getString(titleIndex) : "";
                        String pic = (picIndex != -1) ? cursor.getString(picIndex) : "";
                        String description = (descIndex != -1) ? cursor.getString(descIndex) : "";
                        double fee = (feeIndex != -1) ? cursor.getDouble(feeIndex) : 0.0;
                        int foodCategoryId = (categoryIdIndex != -1) ? cursor.getInt(categoryIdIndex) : 0;
                        int unitStock = (stockIndex != -1) ? cursor.getInt(stockIndex) : 5;

                        foodList.add(new Food(title, pic, description, fee, 0, foodCategoryId, unitStock));
                    } while (cursor.moveToNext());
                }
            }
        }
        db.close();
        return foodList;
    }

    // Lấy số lượng tồn kho của món ăn (không đóng db để dùng trong giao dịch)
    public int getFoodStock(String title) {
        SQLiteDatabase db = this.getReadableDatabase();
        int stock = -1;
        try (Cursor cursor = db.rawQuery("SELECT " + COLUMN_FOOD_UNIT_STOCK + " FROM " + TABLE_FOODS + " WHERE " + COLUMN_FOOD_TITLE + " = ?",
                new String[]{title})) {
            if (cursor.moveToFirst()) {
                int stockIndex = cursor.getColumnIndex(COLUMN_FOOD_UNIT_STOCK);
                if (stockIndex != -1) {
                    stock = cursor.getInt(stockIndex);
                }
            }
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error getting food stock: " + e.getMessage());
        }
        // Không đóng db ở đây
        return stock;
    }

    // Cập nhật số lượng tồn kho (không đóng db để dùng trong giao dịch)
    public boolean updateUnitStock(String title, int newStock) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_FOOD_UNIT_STOCK, newStock);
        try {
            int rowsAffected = db.update(TABLE_FOODS, values, COLUMN_FOOD_TITLE + "=?", new String[]{title});
            return rowsAffected > 0;
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error updating unit stock: " + e.getMessage());
            return false;
        }
        // Không đóng db ở đây
    }

    // Thêm đơn hàng mới
    // Cập nhật phương thức insertOrder để thêm address
    public boolean insertOrder(String userEmail, String orderName, String status, double totalFee, String address) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_EMAIL, userEmail);
        values.put(COLUMN_ORDER_NAME, orderName);
        values.put(COLUMN_STATUS, status);
        values.put(COLUMN_TOTAL_FEE, totalFee);
        values.put(COLUMN_ORDER_DATE, new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        values.put(COLUMN_ADDRESS, address);

        try {
            long result = db.insert(TABLE_ORDERS, null, values);
            Log.d("DatabaseHelper", "Inserted order: userEmail=" + userEmail + ", totalFee=" + totalFee + ", address=" + address);
            return result != -1;
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error inserting order: " + e.getMessage());
            return false;
        } finally {
            db.close();
        }
    }

    // Cập nhật phương thức getAllOrders để lấy thêm address
    public ArrayList<Order> getAllOrders(SQLiteDatabase db) {
        ArrayList<Order> orderList = new ArrayList<>();
        try (Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_ORDERS, null)) {
            if (cursor.moveToFirst()) {
                do {
                    int idIdx = cursor.getColumnIndex(COLUMN_ORDER_ID);
                    int emailIdx = cursor.getColumnIndex(COLUMN_USER_EMAIL);
                    int nameIdx = cursor.getColumnIndex(COLUMN_ORDER_NAME);
                    int statusIdx = cursor.getColumnIndex(COLUMN_STATUS);
                    int feeIdx = cursor.getColumnIndex(COLUMN_TOTAL_FEE);
                    int dateIdx = cursor.getColumnIndex(COLUMN_ORDER_DATE);
                    int addressIdx = cursor.getColumnIndex(COLUMN_ADDRESS);
                    int ratingIdx = cursor.getColumnIndex("rating"); // Thêm chỉ số cột rating

                    int id = idIdx != -1 ? cursor.getInt(idIdx) : 0;
                    String email = emailIdx != -1 ? cursor.getString(emailIdx) : "";
                    String name = nameIdx != -1 ? cursor.getString(nameIdx) : "";
                    String status = statusIdx != -1 ? cursor.getString(statusIdx) : "";
                    double fee = feeIdx != -1 ? cursor.getDouble(feeIdx) : 0.0;
                    String orderDate = dateIdx != -1 ? cursor.getString(dateIdx) : "";
                    String address = addressIdx != -1 ? cursor.getString(addressIdx) : "";
                    float rating = ratingIdx != -1 ? cursor.getFloat(ratingIdx) : -1; // Lấy rating

                    Order order = new Order(id, email, name, status, fee);
                    order.setOrderDate(orderDate);
                    order.setAddress(address);
                    order.setRating(rating); // Gán rating vào đối tượng Order
                    orderList.add(order);
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error getting all orders: " + e.getMessage());
        }
        return orderList;
    }

    // Cập nhật phương thức getOrdersByUserEmail để lấy thêm address
    public ArrayList<Order> getOrdersByUserEmail(String userEmail) {
        ArrayList<Order> orderList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        try (Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_ORDERS + " WHERE " + COLUMN_USER_EMAIL + "=?", new String[]{userEmail})) {
            if (cursor.moveToFirst()) {
                do {
                    int idIdx = cursor.getColumnIndex(COLUMN_ORDER_ID);
                    int nameIdx = cursor.getColumnIndex(COLUMN_ORDER_NAME);
                    int statusIdx = cursor.getColumnIndex(COLUMN_STATUS);
                    int feeIdx = cursor.getColumnIndex(COLUMN_TOTAL_FEE);
                    int dateIdx = cursor.getColumnIndex(COLUMN_ORDER_DATE);
                    int addressIdx = cursor.getColumnIndex(COLUMN_ADDRESS);

                    int id = idIdx != -1 ? cursor.getInt(idIdx) : 0;
                    String name = nameIdx != -1 ? cursor.getString(nameIdx) : "";
                    String status = statusIdx != -1 ? cursor.getString(statusIdx) : "";
                    double fee = feeIdx != -1 ? cursor.getDouble(feeIdx) : 0.0;
                    String orderDate = dateIdx != -1 ? cursor.getString(dateIdx) : "";
                    String address = addressIdx != -1 ? cursor.getString(addressIdx) : "";

                    Order order = new Order(id, userEmail, name, status, fee);
                    order.setOrderDate(orderDate);
                    order.setAddress(address); // Thêm address
                    orderList.add(order);
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error getting orders by user email: " + e.getMessage());
        } finally {
            db.close();
        }
        return orderList;
    }

    public boolean updateOrderStatus(int orderId, String newStatus, SQLiteDatabase db) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_STATUS, newStatus);
        try {
            int rowsUpdated = db.update(TABLE_ORDERS, values, COLUMN_ORDER_ID + "=?", new String[]{String.valueOf(orderId)});
            if (rowsUpdated > 0) {
                insertNotification(orderId, newStatus); // Thêm thông báo vào cơ sở dữ liệu
                sendNotification(orderId, newStatus);   // Gửi thông báo đến người dùng
            }
            return rowsUpdated > 0;
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error updating order status: " + e.getMessage());
            return false;
        }
    }

    // Thêm chi tiết đơn hàng (không đóng db để dùng trong giao dịch)
    public boolean insertOrderDetails(int orderId, ArrayList<Food> foodItems) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            for (Food food : foodItems) {
                ContentValues values = new ContentValues();
                values.put(COLUMN_ORDER_ID_FK, orderId);
                values.put(COLUMN_FOOD_TITLE, food.getTitle());
                values.put(COLUMN_QUANTITY, food.getNumberIncart());
                long result = db.insert(TABLE_ORDER_DETAILS, null, values);
                if (result == -1) return false;
            }
            return true;
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error inserting order details: " + e.getMessage());
            return false;
        }
        // Không đóng db ở đây
    }

    // Lấy chi tiết đơn hàng
    public ArrayList<Food> getOrderDetails(int orderId) {
        ArrayList<Food> foodItems = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        try (Cursor cursor = db.rawQuery(
                "SELECT od." + COLUMN_FOOD_TITLE + ", od." + COLUMN_QUANTITY + ", f." + COLUMN_FOOD_PIC + ", f." + COLUMN_FOOD_DESCRIPTION + ", f." + COLUMN_FOOD_FEE + ", f." + COLUMN_FOOD_CATEGORY_ID +
                        " FROM " + TABLE_ORDER_DETAILS + " od" +
                        " JOIN " + TABLE_FOODS + " f ON od." + COLUMN_FOOD_TITLE + " = f." + COLUMN_FOOD_TITLE +
                        " WHERE od." + COLUMN_ORDER_ID_FK + " = ?",
                new String[]{String.valueOf(orderId)})) {
            if (cursor.moveToFirst()) {
                do {
                    String title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FOOD_TITLE));
                    int quantity = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_QUANTITY));
                    String pic = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FOOD_PIC));
                    String description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FOOD_DESCRIPTION));
                    double fee = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_FOOD_FEE));
                    int categoryId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_FOOD_CATEGORY_ID));

                    Food food = new Food(title, pic, description, fee, categoryId);
                    food.setNumberIncart(quantity);
                    foodItems.add(food);
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error getting order details: " + e.getMessage());
        } finally {
            db.close();
        }
        return foodItems;
    }

    // Thêm thông báo mới (không đóng db để dùng trong giao dịch)
    public boolean insertNotification(int orderId, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_ORDER_ID, orderId);
        values.put(COLUMN_NOTIFICATION_DATE, new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        values.put(COLUMN_STATUS, status);
        values.put(COLUMN_IS_READ, 0);

        try {
            long result = db.insert(TABLE_NOTIFICATIONS, null, values);
            return result != -1;
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error inserting notification: " + e.getMessage());
            return false;
        }
        // Không đóng db ở đây
    }

    // Lấy danh sách thông báo
    public ArrayList<Notification> getNotifications(String userEmail) {
        ArrayList<Notification> notifications = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT n.*, o." + COLUMN_ORDER_DATE + " FROM " + TABLE_NOTIFICATIONS + " n " +
                "JOIN " + TABLE_ORDERS + " o ON n." + COLUMN_ORDER_ID + " = o." + COLUMN_ORDER_ID + " " +
                "WHERE o." + COLUMN_USER_EMAIL + " = ? " +
                "ORDER BY n." + COLUMN_NOTIFICATION_DATE + " DESC"; // Thêm ORDER BY để sắp xếp giảm dần theo notification_date
        try (Cursor cursor = db.rawQuery(query, new String[]{userEmail})) {
            if (cursor.moveToFirst()) {
                do {
                    int idIdx = cursor.getColumnIndex(COLUMN_NOTIFICATION_ID);
                    int orderIdIdx = cursor.getColumnIndex(COLUMN_ORDER_ID);
                    int dateIdx = cursor.getColumnIndex(COLUMN_NOTIFICATION_DATE);
                    int statusIdx = cursor.getColumnIndex(COLUMN_STATUS);
                    int isReadIdx = cursor.getColumnIndex(COLUMN_IS_READ);
                    int orderDateIdx = cursor.getColumnIndex(COLUMN_ORDER_DATE);

                    int id = idIdx != -1 ? cursor.getInt(idIdx) : 0;
                    int orderId = orderIdIdx != -1 ? cursor.getInt(orderIdIdx) : 0;
                    String notificationDate = dateIdx != -1 ? cursor.getString(dateIdx) : "";
                    String status = statusIdx != -1 ? cursor.getString(statusIdx) : "";
                    boolean isRead = isReadIdx != -1 && cursor.getInt(isReadIdx) == 1;
                    String orderDate = orderDateIdx != -1 ? cursor.getString(orderDateIdx) : "";

                    notifications.add(new Notification(id, orderId, notificationDate, status, isRead, orderDate));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error getting notifications: " + e.getMessage());
        } finally {
            db.close();
        }
        cleanOldNotifications();
        return notifications;
    }

    // Xóa thông báo
    public boolean deleteNotification(int notificationId) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            int rowsDeleted = db.delete(TABLE_NOTIFICATIONS, COLUMN_NOTIFICATION_ID + "=?", new String[]{String.valueOf(notificationId)});
            return rowsDeleted > 0;
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error deleting notification: " + e.getMessage());
            return false;
        } finally {
            db.close();
        }
    }

    // Đánh dấu thông báo là đã đọc
    public boolean markNotificationAsRead(int notificationId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_IS_READ, 1);
        try {
            int rowsUpdated = db.update(TABLE_NOTIFICATIONS, values, COLUMN_NOTIFICATION_ID + "=?", new String[]{String.valueOf(notificationId)});
            return rowsUpdated > 0;
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error marking notification as read: " + e.getMessage());
            return false;
        } finally {
            db.close();
        }
    }

    // Xóa thông báo cũ hơn 30 ngày
    private void cleanOldNotifications() {
        SQLiteDatabase db = this.getWritableDatabase();
        String thirtyDaysAgo = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(System.currentTimeMillis() - 30L * 24 * 60 * 60 * 1000));
        try {
            db.delete(TABLE_NOTIFICATIONS, COLUMN_NOTIFICATION_DATE + "<?", new String[]{thirtyDaysAgo});
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error cleaning old notifications: " + e.getMessage());
        } finally {
            db.close();
        }
    }

    public static final String CHANNEL_ID = "MY_NOTIFICATION_CHANNEL";

    public static void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Kênh thông báo";
            String description = "Kênh thông báo của ứng dụng";
            int importance = NotificationManager.IMPORTANCE_HIGH;

            NotificationChannel channel = new NotificationChannel(CHANNEL_ID,
                    name, importance);
            channel.setDescription(description);

            NotificationManager notificationManager = context.getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }


    // Thêm phương thức gửi thông báo
    private void sendNotification(int orderId, String status) {
        if (context == null) {
            Log.e("DatabaseHelper", "Context is null, cannot send notification");
            return;
        }

        NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        createNotificationChannel(context);

        // Tạo intent để mở NotificationsActivity khi nhấn thông báo
        Intent intent = new Intent(context, NotificationsActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        // Tạo nội dung thông báo
        String title = "Order Status Updated";
        String message = "Your order #" + orderId + " is now " + status;

        // Tạo thông báo
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.noti_bell) // Thay bằng icon của bạn
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        // Gửi thông báo
        notificationManager.notify(orderId, builder.build());
    }

    // Lấy context từ SQLiteOpenHelper
    private Context getContext() {
        return this.context; // context được truyền vào constructor của DatabaseHelper
    }

    // Lưu đánh giá cho đơn hàng
    public boolean saveOrderRating(int orderId, float rating) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("rating", rating);
        try {
            int rowsUpdated = db.update(TABLE_ORDERS, values, COLUMN_ORDER_ID + "=?", new String[]{String.valueOf(orderId)});
            return rowsUpdated > 0;
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error saving order rating: " + e.getMessage());
            return false;
        } finally {
            db.close();
        }
    }

    // Lấy đánh giá của đơn hàng
    public float getOrderRating(int orderId) {
        SQLiteDatabase db = this.getReadableDatabase();
        float rating = -1;
        try (Cursor cursor = db.rawQuery("SELECT rating FROM " + TABLE_ORDERS + " WHERE " + COLUMN_ORDER_ID + "=?", new String[]{String.valueOf(orderId)})) {
            if (cursor.moveToFirst()) {
                int ratingIdx = cursor.getColumnIndex("rating");
                if (ratingIdx != -1) {
                    rating = cursor.getFloat(ratingIdx);
                }
            }
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error getting order rating: " + e.getMessage());
        } finally {
            db.close();
        }
        return rating;
    }

}