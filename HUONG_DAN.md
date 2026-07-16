# Hướng dẫn: Flutter + SQLite CRUD + Search (dành cho người mới)

Đây là bản demo **đơn giản nhất có thể**, tập trung vào 4 thứ bạn cần trước:
1. Import & setup thư viện SQLite (`sqflite`)
2. Tạo database + bảng
3. CRUD (Create - Read - Update - Delete)
4. Search (tìm kiếm theo tên)

Sau khi chạy được cái này, bạn ghép dần các phần còn lại của Lab 1
(đăng ký/đăng nhập, session, favorite, filter, thống kê...) theo cùng
một tư duy: **Model -> DatabaseHelper -> Screen**.

---

## 1. Cấu trúc thư mục

```
simple_gallery_demo/
├── pubspec.yaml
└── lib/
    ├── main.dart                          <- điểm chạy app
    ├── models/
    │   └── artwork.dart                   <- định nghĩa dữ liệu 1 tác phẩm
    ├── database/
    │   └── database_helper.dart           <- toàn bộ code SQLite (tạo bảng, CRUD, search)
    └── screens/
        ├── home_screen.dart               <- danh sách + tìm kiếm
        └── add_edit_artwork_screen.dart    <- form thêm/sửa
```

**Thứ tự nên tạo file** (giống thứ tự mình đã code cho bạn):
1. `pubspec.yaml` — khai báo thư viện trước tiên
2. `models/artwork.dart` — có Model rồi mới viết được code khác
3. `database/database_helper.dart` — cần Model để biết lưu field gì
4. `screens/add_edit_artwork_screen.dart` — cần DatabaseHelper để insert/update
5. `screens/home_screen.dart` — cần DatabaseHelper (đọc/xoá/search) + AddEditScreen (điều hướng)
6. `main.dart` — cuối cùng, chỉ gọi tới HomeScreen

---

## 2. Cài đặt (làm 1 lần)

Trong Android Studio (hoặc VS Code), mở Terminal và chạy:

```bash
flutter pub get
```

Lệnh này đọc file `pubspec.yaml`, tải về 2 thư viện mình đã khai báo:

```yaml
dependencies:
  sqflite: ^2.3.0   # thao tác với SQLite
  path: ^1.8.3       # ghép đường dẫn file database
```

> Nếu Android Studio báo đỏ dòng `import 'package:sqflite/sqflite.dart';`
> thì 99% là do bạn chưa chạy `flutter pub get`, hoặc chưa mở đúng project
> có chứa `pubspec.yaml` này.

---

## 3. Giải thích từng file

### 3.1. `models/artwork.dart`
Model chỉ là 1 "cái hộp" chứa dữ liệu (title, artist, year...) và 2 hàm
để chuyển đổi qua lại giữa **Object Dart** và **Map** (kiểu dữ liệu SQLite
dùng để lưu/đọc):

- `toMap()`: Object -> Map (dùng khi **ghi** xuống database)
- `Artwork.fromMap()`: Map -> Object (dùng khi **đọc** từ database lên)

### 3.2. `database/database_helper.dart`
Đây là file quan trọng nhất. Nó làm 3 việc:

**a) Mở database (Singleton)**
```dart
static final DatabaseHelper instance = DatabaseHelper._internal();
```
Singleton nghĩa là cả app chỉ mở **1 kết nối** database duy nhất,
tránh mở đi mở lại nhiều lần gây lỗi hoặc tốn tài nguyên.

**b) Tạo bảng (`_onCreate`)** — chỉ chạy **đúng 1 lần** khi app cài lần đầu:
```sql
CREATE TABLE artworks (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  title TEXT NOT NULL,
  artist TEXT NOT NULL,
  year TEXT NOT NULL,
  category TEXT NOT NULL,
  description TEXT
)
```
`AUTOINCREMENT` giúp `id` tự tăng 1, 2, 3... bạn không cần tự sinh id.

**c) CRUD + Search** — 5 hàm chính:

| Hàm | Việc làm | Lệnh SQL tương ứng |
|---|---|---|
| `insertArtwork()` | Thêm mới | `INSERT INTO artworks ...` |
| `getAllArtworks()` | Lấy toàn bộ danh sách | `SELECT * FROM artworks` |
| `getArtworkById()` | Lấy 1 dòng theo id | `SELECT * WHERE id = ?` |
| `updateArtwork()` | Cập nhật | `UPDATE artworks SET ... WHERE id = ?` |
| `deleteArtwork()` | Xoá | `DELETE FROM artworks WHERE id = ?` |
| `searchArtworksByTitle()` | Tìm theo tên | `SELECT * WHERE title LIKE '%keyword%'` |

Dùng dấu `?` (placeholder) thay vì nối chuỗi trực tiếp để **tránh SQL
Injection** — đây là thói quen tốt cần giữ luôn.

### 3.3. `screens/add_edit_artwork_screen.dart`
Một màn hình dùng chung cho cả **Thêm** và **Sửa**:
- Nếu `widget.artwork == null` -> đang Thêm mới, các ô để trống
- Nếu `widget.artwork != null` -> đang Sửa, tự đổ dữ liệu cũ vào ô nhập

Khi bấm **Lưu**:
1. `_formKey.currentState!.validate()` kiểm tra các ô bắt buộc
2. Tạo Object `Artwork` mới từ dữ liệu đang nhập
3. Gọi `insertArtwork()` hoặc `updateArtwork()` tuỳ trường hợp
4. `Navigator.pop(context, true)` — quay lại màn trước, kèm tín hiệu `true`
   để Home Screen biết mà load lại danh sách

### 3.4. `screens/home_screen.dart`
- `initState()` gọi `_loadArtworks()` ngay khi mở app -> hiện danh sách
- Ô tìm kiếm dùng `onChanged` -> gõ tới đâu tìm tới đó (dynamic search)
- Bấm vào 1 item -> mở màn Sửa
- Bấm icon thùng rác -> hiện dialog xác nhận -> xoá -> `SnackBar` thông báo
- Nút `+` (FloatingActionButton) -> mở màn Thêm mới

### 3.5. `main.dart`
Chỉ có nhiệm vụ chạy app và set `HomeScreen` làm màn hình đầu tiên.

---

## 4. Cách chạy thử

1. Copy toàn bộ thư mục `simple_gallery_demo` vào Android Studio,
   hoặc copy 5 file `.dart` ở trên vào đúng vị trí trong project Flutter
   hiện có của bạn (`artgallaryApp`).
2. Chạy `flutter pub get`
3. Chọn 1 thiết bị ảo (emulator) hoặc điện thoại thật
4. Bấm nút **Run** (▶️) hoặc gõ:
   ```bash
   flutter run
   ```
5. Thử: Thêm 1 tác phẩm -> quay lại Home thấy ngay -> gõ vào ô Search
   thử lọc -> bấm vào item để Sửa -> bấm thùng rác để Xoá.

---

## 5. Bước tiếp theo (mở rộng theo đề Lab 1)

Khi bản CRUD + Search này đã chạy ổn, bạn làm tiếp theo thứ tự sau,
mỗi phần đều theo cùng công thức **Model -> DatabaseHelper -> Screen**:

1. **User + Auth**: tạo `models/user.dart`, thêm bảng `users`, 2 hàm
   `registerUser()` / `loginUser()` trong DatabaseHelper, rồi 2 màn
   `RegisterScreen` / `LoginScreen`.
2. **Session**: dùng gói `shared_preferences` để lưu "đã đăng nhập"
   (lưu `userId` sau khi login, xoá khi logout).
3. **Favorite**: thêm bảng `favorites` (userId, artworkId), 1 màn
   `FavoriteScreen` liệt kê những gì đã yêu thích.
4. **Filter theo năm/category**: thêm điều kiện `WHERE category = ?`
   hoặc `WHERE year = ?` vào hàm query, tương tự cách `searchArtworksByTitle`
   đã làm.
5. **Thống kê**: đếm `COUNT(*)` tổng số artwork, tổng favorite, số
   category khác nhau (`SELECT COUNT(DISTINCT category) ...`).

Nếu bạn muốn, mình có thể viết tiếp phần Auth + Session ngay theo đúng
văn phong (comment tiếng Việt, chia nhỏ từng file) như bản này.
