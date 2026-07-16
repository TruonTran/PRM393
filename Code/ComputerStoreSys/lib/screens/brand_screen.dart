import 'package:flutter/material.dart';
import '../models/brand.dart';
import '../services/brand_service.dart';

class BrandScreen extends StatefulWidget {
  const BrandScreen({super.key});
  @override
  State<BrandScreen> createState() => _BrandScreenState();
}

class _BrandScreenState extends State<BrandScreen> {
  final BrandService service = BrandService();
  List<Brand> brands = [];

  @override
  void initState() {
    super.initState();
    loadBrands();
  }

  Future<void> loadBrands() async {
    brands = await service.getAllBrands();
    setState(() {});
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text("Brands")),
      body: ListView.builder(
        itemCount: brands.length,
        itemBuilder: (context, index) {
          final brand = brands[index];
          return Card(
            child: ListTile(
              title: Text(brand.brandName),
              subtitle: Text("${brand.country} - ${brand.foundedYear}"),
            ),
          );
        },
      ),
    );
  }
}
