import 'package:path/path.dart';
import 'package:sqflite/sqflite.dart';
import '../models/bill.dart';

class DatabaseHelper {
  static final DatabaseHelper instance = DatabaseHelper._init();
  DatabaseHelper._init();
  static Database? _database;

  Future<Database> get database async {
    if (_database != null) {
      return _database!;
    }
    _database = await _initDB("bills.db");
    return _database!;
  }

  Future<Database> _initDB(String fileName) async {
    final dbPath = await getDatabasesPath();
    final path = join(dbPath, fileName);
    return await openDatabase(path, version: 1, onCreate: _createDB);
  }

  Future _createDB(Database db, int version) async {
    await db.execute('''
    CREATE TABLE bills(
      id INTEGER PRIMARY KEY AUTOINCREMENT,
      bill_name TEXT,
      category TEXT,
      amount REAL,
      status TEXT,
      due_date TEXT
    )
''');
  }

  Future<int> insertBill(Bill bill) async {
    final db = await instance.database;
    return await db.insert('bills', bill.toMap());
  }

  Future<List<Bill>> getAllBills() async {
    final db = await instance.database;
    final result = await db.query('bills', orderBy: 'id DESC');
    return result.map((e) => Bill.fromMap(e)).toList();
  }

  Future<int> updateBill(Bill bill) async {
    final db = await instance.database;
    return await db.update(
      'bills',
      bill.toMap(),
      where: 'id = ?',
      whereArgs: [bill.id],
    );
  }

  Future<int> deleteBill(int id) async {
    final db = await instance.database;
    return await db.delete('bills', where: 'id = ?', whereArgs: [id]);
  }

  Future<List<Bill>> getUnpaidBills() async {
    final db = await instance.database;

    final result = await db.query(
      'bills',
      where: 'status = ?',
      whereArgs: ['Unpaid'],
    );

    return result.map((e) => Bill.fromMap(e)).toList();
  }}
