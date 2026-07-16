import 'package:computerstoresys/database/database_helper.dart';
import 'package:computerstoresys/models/brand.dart';
import 'package:sqflite/sqflite.dart';

class BrandService {
  Future<Database> get _db async => await DatabaseHelper.instance.database;
  Future<int> insertBrand(Brand brand) async {
    final db = await _db;
    return await db.insert('brands', brand.toMap());
  }

  Future<List<Brand>> getAllBrands() async {
    final db = await _db;
    final result = await db.query('brands', orderBy: 'brand_name ASC');
    return result.map((e) => Brand.fromMap(e)).toList();
  }

  Future<int> updateBrand(Brand brand) async {
    final db = await _db;
    return await db.update(
      'brands',
      brand.toMap(),
      where: 'id=?',
      whereArgs: [brand.id],
    );
  }

  Future<int> deleteBrand(int id) async {
    final db = await _db;
    return await db.delete('brands', where: 'id=?', whereArgs: [id]);
  }

  Future<List<Brand>> searchBrand(String keyword) async {
    final db = await _db;
    final result = await db.query(
      'brands',
      where: '''
      LOWER(brand_name) LIKE ?
      OR LOWER(country) LIKE ?
      ''',
      whereArgs: ['%${keyword.toLowerCase()}%', '%${keyword.toLowerCase()}%'],
    );

    return result.map((e) => Brand.fromMap(e)).toList();
  }
}
