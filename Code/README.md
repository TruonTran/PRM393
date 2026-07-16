# các lệnh import thư viên của fultter

```
flutter pub add sqflite
flutter pub add path
hoặc 
flutter pub add path_provider (lưu ý)
flutter pub add shared_preferences (dành cho login)
flutter pub add crypto

Sau đó
flutter pub get

```

## lệnh run terminal

```
fluter run

- reload sau khi sua loi lon -
flutter clean
flutter pub get
flutter run
```

### Bước tạo dự án

```
Đầu tiên tạo folder
+ models
+ database
-> database_helper.dart
+ screens
+ main.dart (có sẵn)
Bước 2
+ tạo các class chứa object trong code model
Bước 3
+ tạo database cho dự án 
Bước 4
+ tạo screen cho dự án
để cho code chạy vào giao dện màn hình screen

nếu có đăng ký đăng nhập thì 
+ database (login ,reigister)
+ screen register
+ tạo service
-> sesstion_service.dart
+ screen login
```
```
đường dẫn thêm ảnh
tên dự án/
│
├── assets/
│   └── images/
│       └── banner.jpg
│
├── lib/
├── pubspec.yaml

thêm vào pubspac.yaml

flutter:
  uses-material-design: true

  assets:
    - assets/images/

chạy lại 
flutter clean
flutter pub get
flutter run
để nó load
```
|   đề       |    code     | 
|:-----------|:-----------:|
| TEXT       | String      | 
| INTEGER    | int         | 
| REAL       | double      | 

text unique là không được phép có giá trị trùng lặp.