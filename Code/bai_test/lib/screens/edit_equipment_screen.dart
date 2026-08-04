import 'package:flutter/material.dart';

import '../database/database_helper.dart';
import '../models/categories.dart';
import '../models/equipment.dart';

class EditEquipmentScreen extends StatefulWidget {
  final Equipment equipment;

  const EditEquipmentScreen({super.key, required this.equipment});

  @override
  State<EditEquipmentScreen> createState() => _EditEquipmentScreenState();
}

class _EditEquipmentScreenState extends State<EditEquipmentScreen> {
  final _formKey = GlobalKey<FormState>();

  final nameController = TextEditingController();
  final brandController = TextEditingController();
  final rateController = TextEditingController();
  final stockController = TextEditingController();
  final rentedController = TextEditingController();

  List<Category> categories = [];

  Category? selectedCategory;

  String selectedCondition = "New";

  bool featured = false;

  @override
  void initState() {
    super.initState();
    loadData();
  }

  Future<void> loadData() async {
    categories = await DatabaseHelper.instance.getAllCategories();

    nameController.text = widget.equipment.equipmentName;
    brandController.text = widget.equipment.brand;
    rateController.text = widget.equipment.dailyRate.toString();
    stockController.text = widget.equipment.stockQuantity.toString();
    rentedController.text = widget.equipment.rentedQuantity.toString();

    selectedCondition = widget.equipment.conditionStatus;
    featured = widget.equipment.isFeatured;

    selectedCategory = categories.firstWhere(
      (e) => e.id == widget.equipment.categoryId,
    );

    setState(() {});
  }

  Future<void> updateEquipment() async {
    if (!_formKey.currentState!.validate()) return;

    Equipment equipment = Equipment(
      id: widget.equipment.id,
      equipmentName: nameController.text.trim(),
      categoryId: selectedCategory!.id!,
      brand: brandController.text.trim(),
      dailyRate: double.parse(rateController.text),
      stockQuantity: int.parse(stockController.text),
      rentedQuantity: int.parse(rentedController.text),
      conditionStatus: selectedCondition,
      isFeatured: featured,
    );

    await DatabaseHelper.instance.updateEquipment(equipment);

    if (!mounted) return;

    ScaffoldMessenger.of(
      context,
    ).showSnackBar(const SnackBar(content: Text("Update Successfully")));

    Navigator.pop(context, true);
  }

  @override
  Widget build(BuildContext context) {
    if (categories.isEmpty) {
      return const Scaffold(body: Center(child: CircularProgressIndicator()));
    }

    return Scaffold(
      appBar: AppBar(title: const Text("Edit Equipment")),

      body: Padding(
        padding: const EdgeInsets.all(15),

        child: Form(
          key: _formKey,

          child: ListView(
            children: [
              TextFormField(
                controller: nameController,
                decoration: const InputDecoration(labelText: "Equipment Name"),
              ),

              const SizedBox(height: 15),

              DropdownButtonFormField<Category>(
                value: selectedCategory,
                decoration: const InputDecoration(labelText: "Category"),
                items: categories.map((e) {
                  return DropdownMenuItem(
                    value: e,
                    child: Text(e.categoryName),
                  );
                }).toList(),
                onChanged: (value) {
                  setState(() {
                    selectedCategory = value;
                  });
                },
              ),

              const SizedBox(height: 15),

              TextFormField(
                controller: brandController,
                decoration: const InputDecoration(labelText: "Brand"),
              ),

              const SizedBox(height: 15),

              TextFormField(
                controller: rateController,
                keyboardType: TextInputType.number,
                decoration: const InputDecoration(labelText: "Daily Rate"),
              ),

              const SizedBox(height: 15),

              TextFormField(
                controller: stockController,
                keyboardType: TextInputType.number,
                decoration: const InputDecoration(labelText: "Stock Quantity"),
              ),

              const SizedBox(height: 15),

              TextFormField(
                controller: rentedController,
                keyboardType: TextInputType.number,
                decoration: const InputDecoration(labelText: "Rented Quantity"),
              ),

              const SizedBox(height: 15),

              DropdownButtonFormField<String>(
                value: selectedCondition,
                decoration: const InputDecoration(labelText: "Condition"),
                items: const [
                  DropdownMenuItem(value: "New", child: Text("New")),
                  DropdownMenuItem(value: "Good", child: Text("Good")),
                  DropdownMenuItem(value: "Worn", child: Text("Worn")),
                ],
                onChanged: (value) {
                  setState(() {
                    selectedCondition = value!;
                  });
                },
              ),

              const SizedBox(height: 15),

              SwitchListTile(
                value: featured,
                title: const Text("Featured"),
                onChanged: (value) {
                  setState(() {
                    featured = value;
                  });
                },
              ),

              const SizedBox(height: 25),

              ElevatedButton(
                onPressed: updateEquipment,
                child: const Text("UPDATE"),
              ),
            ],
          ),
        ),
      ),
    );
  }
}
