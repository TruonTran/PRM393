import 'package:flutter/material.dart';

void main() async {
  exercise1();
  exercise2();
  exercise3();
  exercise4();

  await exercise5();
}

// ================= EXERCISE 1 =================

void exercise1() {
  print("===== Exercise 1 =====");

  int age = 20;
  double height = 1.72;
  String name = "Trân";
  bool isStudent = true;

  print("Name: $name");
  print("Age: $age");
  print("Height: $height");
  print("Student: $isStudent");

  print("Next year age: ${age + 1}");

  print("");
}

// ================= EXERCISE 2 =================

void exercise2() {
  print("===== Exercise 2 =====");

  List<int> numbers = [1, 2, 3, 4];

  print("Original list: $numbers");

  numbers.add(5);
  numbers.remove(2);

  print("Updated list: $numbers");

  print("First element: ${numbers[0]}");

  int a = 10;
  int b = 5;

  print("Addition: ${a + b}");
  print("Subtraction: ${a - b}");
  print("Equal: ${a == b}");
  print("AND condition: ${a > b && b > 0}");

  String result = a > b ? "a is bigger" : "b is bigger";
  print(result);

  Set<String> fruits = {"Apple", "Banana", "Apple"};

  print("Set values: $fruits");

  Map<String, int> scores = {
    "Math": 9,
    "English": 8
  };

  print("Math score: ${scores["Math"]}");

  scores["Physics"] = 10;

  print("Updated map: $scores");

  print("");
}

// ================= EXERCISE 3 =================

int addNumbers(int a, int b) {
  return a + b;
}

int multiply(int a, int b) => a * b;

void exercise3() {
  print("===== Exercise 3 =====");

  int score = 85;

  if (score >= 90) {
    print("Grade A");
  } else if (score >= 75) {
    print("Grade B");
  } else {
    print("Grade C");
  }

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

  print("For loop:");

  for (int i = 1; i <= 3; i++) {
    print(i);
  }

  List<String> names = ["An", "Binh", "Cuong"];

  print("For-in loop:");

  for (String name in names) {
    print(name);
  }

  print("forEach loop:");

  names.forEach((name) {
    print(name);
  });

  print("Addition: ${addNumbers(2, 3)}");
  print("Multiplication: ${multiply(4, 5)}");

  print("");
}

// ================= EXERCISE 4 =================

class Car {
  String brand;

  Car(this.brand);

  Car.named() : brand = "Unknown";

  void showInfo() {
    print("Car brand: $brand");
  }
}

class ElectricCar extends Car {

  ElectricCar(String brand) : super(brand);

  @override
  void showInfo() {
    print("Electric car brand: $brand");
  }
}

void exercise4() {
  print("===== Exercise 4 =====");

  Car car1 = Car("Toyota");
  Car car2 = Car.named();

  ElectricCar tesla = ElectricCar("Tesla");

  car1.showInfo();
  car2.showInfo();
  tesla.showInfo();

  print("");
}

// ================= EXERCISE 5 =================

Future<void> loadData() async {
  print("Loading data...");

  await Future.delayed(Duration(seconds: 2));

  print("Data loaded!");
}

Stream<int> numberStream() async* {
  for (int i = 1; i <= 5; i++) {
    await Future.delayed(Duration(seconds: 1));
    yield i;
  }
}

Future<void> exercise5() async {
  print("===== Exercise 5 =====");

  await loadData();

  String? nickname;

  print("Nickname: ${nickname ?? "No nickname"}");

  String? city = "Can Tho";

  print("City length: ${city!.length}");

  print("Stream values:");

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
