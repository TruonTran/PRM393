import 'package:flutter/material.dart';

// Thư viện dùng cho Future, Stream, StreamController, scheduleMicrotask
import 'dart:async';

// Thư viện dùng để xử lý JSON
import 'dart:convert';

/// ======================================================
/// EXERCISE 1 - Product Model & Repository
/// ======================================================

/// Class Product dùng để tạo object sản phẩm
class Product {
  // id sản phẩm
  int id;

  // tên sản phẩm
  String name;

  // giá sản phẩm
  double price;

  // Constructor
  Product(this.id, this.name, this.price);

  // Ghi đè toString để print object đẹp hơn
  @override
  String toString() {
    return 'Product(id: $id, name: $name, price: $price)';
  }
}

/// Repository quản lý product
class ProductRepository {

  // Danh sách product giả lập database
  final List<Product> _products = [
    Product(1, 'Milk Tea', 25.0),
    Product(2, 'Coffee', 30.0),
  ];

  // Tạo StreamController broadcast
  // broadcast cho phép nhiều listener cùng nghe
  final StreamController<Product> _controller =
  StreamController<Product>.broadcast();

  /// Hàm lấy toàn bộ product
  /// Future nghĩa là trả kết quả bất đồng bộ
  Future<List<Product>> getAll() async {

    // Giả lập delay 1 giây giống gọi API
    await Future.delayed(Duration(seconds: 1));

    // Trả danh sách product
    return _products;
  }

  /// Hàm trả về stream realtime
  Stream<Product> liveAdded() {

    // Trả stream từ controller
    return _controller.stream;
  }

  /// Hàm thêm product mới
  void addProduct(Product product) {

    // Thêm product vào list
    _products.add(product);

    // Emit dữ liệu mới vào stream
    _controller.add(product);
  }
}

/// ======================================================
/// EXERCISE 2 - User Repository with JSON
/// ======================================================

/// Class User
class User {

  // Tên user
  String name;

  // Email user
  String email;

  // Constructor có required
  User({required this.name, required this.email});

  /// Factory constructor dùng parse JSON
  factory User.fromJson(Map<String, dynamic> json) {

    // Trả object User từ dữ liệu JSON
    return User(

      // Lấy name từ JSON
      name: json['name'],

      // Lấy email từ JSON
      email: json['email'],
    );
  }

  // Ghi đè toString để print đẹp hơn
  @override
  String toString() {
    return 'User(name: $name, email: $email)';
  }
}

/// Repository quản lý User
class UserRepository {

  /// Hàm giả lập fetch API
  Future<List<User>> fetchUsers() async {

    // Delay 1 giây giả lập mạng
    await Future.delayed(Duration(seconds: 1));

    // JSON giả lập API trả về
    String jsonData = '''
    [
      {"name": "I", "email": "truong@gmail.com"},
      {"name": "Love", "email": "ngoc@gmail.com"},
      {"name": "You", "email": "tran@gmail.com"}
    ]
    ''';

    // Decode JSON String -> List<dynamic>
    List<dynamic> data = jsonDecode(jsonData);

    // map từng phần tử thành object User
    return data.map((e) => User.fromJson(e)).toList();
  }
}

/// ======================================================
/// EXERCISE 3 - Async + Microtask Debugging
/// ======================================================

/// Hàm demo microtask và future
void asyncMicrotaskDemo() {

  print('\n=== Exercise 3 ===');

  // In Start trước
  print('Start');

  // Đưa task vào microtask queue
  scheduleMicrotask(() {

    // Microtask chạy trước Future
    print('Microtask executed');
  });

  // Đưa task vào event queue
  Future(() {

    // Future chạy sau microtask
    print('Future executed');
  });

  // In End
  print('End');
}

/// ======================================================
/// EXERCISE 4 - Stream Transformation
/// ======================================================

/// Hàm demo map và where
Future<void> streamTransformationDemo() async {

  print('\n=== Exercise 4 ===');

  // Tạo stream từ list
  Stream<int> numbers = Stream.fromIterable([1, 2, 3, 4, 5]);

  // map dùng để biến đổi dữ liệu
  // Bình phương từng số
  Stream<int> squared = numbers.map((n) => n * n);

  // where dùng để filter dữ liệu
  // Chỉ lấy số chẵn
  Stream<int> evenNumbers = squared.where((n) => n % 2 == 0);

  // await for dùng để lắng nghe stream
  await for (var value in evenNumbers) {

    // In từng giá trị
    print('Value: $value');
  }
}

/// ======================================================
/// EXERCISE 5 - Factory Constructor & Singleton
/// ======================================================

class Settings {

  // Tạo singleton instance duy nhất
  static final Settings _instance = Settings._internal();

  // Private constructor
  // Không cho tạo object từ bên ngoài
  Settings._internal();

  // Factory constructor
  factory Settings() {

    // Luôn trả về cùng 1 instance
    return _instance;
  }
}

/// ======================================================
/// MAIN FUNCTION
/// ======================================================

Future<void> main() async {

  /// ===============================
  /// Exercise 1
  /// ===============================

  print('=== Exercise 1 ===');

  // Tạo repository
  ProductRepository repo = ProductRepository();

  // Lắng nghe stream realtime
  repo.liveAdded().listen((product) {

    // Khi có product mới sẽ in ra
    print('New Product Added: $product');
  });

  // Gọi hàm lấy toàn bộ product
  List<Product> products = await repo.getAll();

  print('All Products:');

  // Duyệt list product
  for (var p in products) {

    // In từng product
    print(p);
  }

  // Thêm product mới
  repo.addProduct(Product(3, 'Green Tea', 28.0));

  // Delay để stream kịp chạy
  await Future.delayed(Duration(seconds: 1));

  /// ===============================
  /// Exercise 2
  /// ===============================

  print('\n=== Exercise 2 ===');

  // Tạo user repository
  UserRepository userRepo = UserRepository();

  // Fetch user
  List<User> users = await userRepo.fetchUsers();

  // Duyệt list user
  for (var user in users) {

    // In user
    print(user);
  }

  /// ===============================
  /// Exercise 3
  /// ===============================

  // Chạy demo microtask
  asyncMicrotaskDemo();

  // Delay để Future chạy xong
  await Future.delayed(Duration(seconds: 1));

  /// ===============================
  /// Exercise 4
  /// ===============================

  // Chạy demo stream transformation
  await streamTransformationDemo();

  /// ===============================
  /// Exercise 5
  /// ===============================

  print('\n=== Exercise 5 ===');

  // Tạo object a
  Settings a = Settings();

  // Tạo object b
  Settings b = Settings();

  // identical kiểm tra 2 object có cùng địa chỉ RAM không
  print(identical(a, b));
}

class MyApp extends StatelessWidget {
  const MyApp({super.key});

  // This widget is the root of your application.
  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Flutter Demo',
      theme: ThemeData(
        // This is the theme of your application.
        //
        // TRY THIS: Try running your application with "flutter run". You'll see
        // the application has a purple toolbar. Then, without quitting the app,
        // try changing the seedColor in the colorScheme below to Colors.green
        // and then invoke "hot reload" (save your changes or press the "hot
        // reload" button in a Flutter-supported IDE, or press "r" if you used
        // the command line to start the app).
        //
        // Notice that the counter didn't reset back to zero; the application
        // state is not lost during the reload. To reset the state, use hot
        // restart instead.
        //
        // This works for code too, not just values: Most code changes can be
        // tested with just a hot reload.
        colorScheme: .fromSeed(seedColor: Colors.deepPurple),
      ),
      home: const MyHomePage(title: 'Flutter Demo Home Page'),
    );
  }
}

class MyHomePage extends StatefulWidget {
  const MyHomePage({super.key, required this.title});

  // This widget is the home page of your application. It is stateful, meaning
  // that it has a State object (defined below) that contains fields that affect
  // how it looks.

  // This class is the configuration for the state. It holds the values (in this
  // case the title) provided by the parent (in this case the App widget) and
  // used by the build method of the State. Fields in a Widget subclass are
  // always marked "final".

  final String title;

  @override
  State<MyHomePage> createState() => _MyHomePageState();
}

class _MyHomePageState extends State<MyHomePage> {
  int _counter = 0;

  void _incrementCounter() {
    setState(() {
      // This call to setState tells the Flutter framework that something has
      // changed in this State, which causes it to rerun the build method below
      // so that the display can reflect the updated values. If we changed
      // _counter without calling setState(), then the build method would not be
      // called again, and so nothing would appear to happen.
      _counter++;
    });
  }

  @override
  Widget build(BuildContext context) {
    // This method is rerun every time setState is called, for instance as done
    // by the _incrementCounter method above.
    //
    // The Flutter framework has been optimized to make rerunning build methods
    // fast, so that you can just rebuild anything that needs updating rather
    // than having to individually change instances of widgets.
    return Scaffold(
      appBar: AppBar(
        // TRY THIS: Try changing the color here to a specific color (to
        // Colors.amber, perhaps?) and trigger a hot reload to see the AppBar
        // change color while the other colors stay the same.
        backgroundColor: Theme.of(context).colorScheme.inversePrimary,
        // Here we take the value from the MyHomePage object that was created by
        // the App.build method, and use it to set our appbar title.
        title: Text(widget.title),
      ),
      body: Center(
        // Center is a layout widget. It takes a single child and positions it
        // in the middle of the parent.
        child: Column(
          // Column is also a layout widget. It takes a list of children and
          // arranges them vertically. By default, it sizes itself to fit its
          // children horizontally, and tries to be as tall as its parent.
          //
          // Column has various properties to control how it sizes itself and
          // how it positions its children. Here we use mainAxisAlignment to
          // center the children vertically; the main axis here is the vertical
          // axis because Columns are vertical (the cross axis would be
          // horizontal).
          //
          // TRY THIS: Invoke "debug painting" (choose the "Toggle Debug Paint"
          // action in the IDE, or press "p" in the console), to see the
          // wireframe for each widget.
          mainAxisAlignment: .center,
          children: [
            const Text('You have pushed the button this many times:'),
            Text(
              '$_counter',
              style: Theme.of(context).textTheme.headlineMedium,
            ),
          ],
        ),
      ),
      floatingActionButton: FloatingActionButton(
        onPressed: _incrementCounter,
        tooltip: 'Increment',
        child: const Icon(Icons.add),
      ),
    );
  }
}
