import 'package:flutter/material.dart';

// Main function - chương trình bắt đầu chạy từ đây
void main() async {
  // Gọi Exercise 1
  exercise1();
  // Gọi Exercise 2
  exercise2();
  // Gọi Exercise 3
  exercise3();
  // Gọi Exercise 4
  exercise4();
  // await dùng để chờ async function hoàn thành
  await exercise5();
}

// ======================================================
// EXERCISE 1 - BASIC SYNTAX & DATA TYPES
// ======================================================

void exercise1() {
  // In tiêu đề
  print("===== Exercise 1 =====");
  // Khai báo biến kiểu int
  int age = 20;
  // Khai báo biến kiểu double
  double height = 1.72;
  // Khai báo biến kiểu String
  String name = "Trân";
  // Khai báo biến kiểu bool
  bool isStudent = true;
  // In ra giá trị biến
  print("Name: $name");
  // In tuổi
  print("Age: $age");
  // In chiều cao
  print("Height: $height");
  // In true/false
  print("Student: $isStudent");
  // String interpolation + phép tính
  print("Next year age: ${age + 1}");
  // Xuống dòng
  print("");
}

// ======================================================
// EXERCISE 2 - COLLECTIONS & OPERATORS
// ======================================================

void exercise2() {
  print("===== Exercise 2 =====");
  // Tạo List chứa số nguyên
  List<int> numbers = [1, 2, 3, 4];
  // In list ban đầu
  print("Original list: $numbers");
  // Thêm phần tử vào list
  numbers.add(5);
  // Xóa phần tử số 2
  numbers.remove(2);
  // In list sau khi cập nhật
  print("Updated list: $numbers");
  // Truy cập phần tử theo index
  print("First element: ${numbers[0]}");
  // Khai báo biến
  int a = 10;
  int b = 5;
  // Toán tử cộng
  print("Addition: ${a + b}");
  // Toán tử trừ
  print("Subtraction: ${a - b}");
  // So sánh bằng
  print("Equal: ${a == b}");
  // Toán tử AND
  // nó đúng theo kiểu 10>5 và 5>0 thì true
  // ko đúng thì false
  print("AND condition: ${a > b && b > 0}");
  // Toán tử 3 ngôi
  // điều_kiện ? giá_trị_đúng : giá_trị_sai
  // Nếu condition đúng thì lấy cái trước dấu :
  // Nếu sai thì lấy cái sau dấu :
  String result = a > b ? "a is bigger" : "b is bigger";
  print(result);
  // Set chỉ lưu giá trị duy nhất
  // Apple bị trùng nên chỉ hiện 1 lần
  Set<String> fruits = {"Apple", "Banana", "Apple"};
  print("Set values: $fruits");
  // Map lưu dạng key-value
  Map<String, int> scores = {
    "Math": 9,
    "English": 8
  };
  // Truy cập value bằng key
  print("Math score: ${scores["English"]}");
  // Thêm dữ liệu vào Map
  scores["Physics"] = 10;
  // In Map
  print("Updated map: $scores");
  print("");
}

// ======================================================
// EXERCISE 3 - CONTROL FLOW & FUNCTIONS
// ======================================================
// Function cộng 2 số
int addNumbers(int a, int b) {
  return a + b;
}

// Arrow function nhân 2 số
int multiply(int a, int b) => a * b;
void exercise3() {
  print("===== Exercise 3 =====");
  // Điểm số
  int score = 85;
  // if else kiểm tra điều kiện
  if (score >= 90) {
    print("Grade A");
  } else if (score >= 75) {
    print("Grade B");
  } else {
    print("Grade C");
  }
  // switch case
  String day = "Monday";
  switch (day) {
    case "Monday":
      print("Start of week");
      break;
    case "Friday":
      print("Weekend coming");
      break;
    default:
      print("Normal day");
  }

  // Vòng lặp for
  print("For loop:");
  for (int i = 1; i <= 3; i++) {
    print(i);
  }
  // Danh sách tên
  List<String> names = ["An", "Binh", "Cuong"];
  // for-in loop
  print("For-in loop:");
  for (String name in names) {
    print(name);
  }
  // forEach loop
  print("forEach loop:");
  names.forEach((name) {
    print(name);
  });
  // Gọi function cộng
  print("Addition: ${addNumbers(2, 3)}");
  // Gọi function nhân
  print("Multiplication: ${multiply(4, 5)}");
  print("");
}

// ======================================================
// EXERCISE 4 - OOP
// ======================================================

// Class cha
class Car {
  // Property
  String brand;
  // Constructor
  Car(this.brand);
  // Named constructor
  Car.named() : brand = "Unknown";
  // Method
  void showInfo() {
    print("Car brand: $brand");
  }
}

// Class con kế thừa Car
class ElectricCar extends Car {
  // Constructor class con
  ElectricCar(String brand) : super(brand);
  // Override method
  @override
  void showInfo() {
    print("Electric car brand: $brand");
  }
}

void exercise4() {
  print("===== Exercise 4 =====");
  // Tạo object
  Car car1 = Car("Toyota");
  // Gọi named constructor
  Car car2 = Car.named();
  // Object ElectricCar
  ElectricCar tesla = ElectricCar("Tesla");
  // Gọi method
  car1.showInfo();
  car2.showInfo();
  tesla.showInfo();
  print("");
}

// ====================================================
// EXERCISE 5 - ASYNC, FUTURE, NULL SAFETY, STREAM
// ===============================================

// Async function
Future<void> loadData() async {
  print("Loading data...");
  // Delay 2 giây
  await Future.delayed(Duration(seconds: 2));
  print("Data loaded!");
}
// Stream tạo dữ liệu liên tục
Stream<int> numberStream() async* {
  for (int i = 1; i <= 5; i++) {
    // Delay 1 giây
    await Future.delayed(Duration(seconds: 1));
    // Trả dữ liệu
    yield i;
  }
}

Future<void> exercise5() async {
  print("===== Exercise 5 =====");
  // Chờ loadData chạy xong
  await loadData();
  // Biến nullable
  String? nickname;
  // ?? kiểm tra null
  print("Nickname: ${nickname ?? "No nickname"}");
  // Nullable variable
  String? city = "Can Tho";
  // ! khẳng định không null
  print("City length: ${city!.length}");
  print("Stream values:");
  // Lắng nghe stream
  await for (int value in numberStream()) {
    print(value);
  }
  print("");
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
