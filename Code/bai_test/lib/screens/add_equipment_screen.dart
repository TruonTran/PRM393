import 'package:flutter/material.dart';

import '../database/database_helper.dart';
import '../models/categories.dart';
import '../models/equipment.dart';

class AddEquipmentScreen extends StatefulWidget {
  const AddEquipmentScreen({super.key});

  @override
  State<AddEquipmentScreen> createState() => _AddEquipmentScreenState();
}

class _AddEquipmentScreenState extends State<AddEquipmentScreen> {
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
    loadCategories();
  }

  Future<void> loadCategories() async {
    categories = await DatabaseHelper.instance.getAllCategories();

    if (categories.isNotEmpty) {
      selectedCategory = categories.first;
    }

    setState(() {});
  }

  Future<void> saveEquipment() async {
    if (!_formKey.currentState!.validate()) return;

    Equipment equipment = Equipment(
      equipmentName: nameController.text.trim(),
      categoryId: selectedCategory!.id!,
      brand: brandController.text.trim(),
      dailyRate: double.parse(rateController.text),
      stockQuantity: int.parse(stockController.text),
      rentedQuantity: int.parse(rentedController.text),
      conditionStatus: selectedCondition,
      isFeatured: featured,
    );

    await DatabaseHelper.instance.insertEquipment(equipment);

    if (!mounted) return;

    ScaffoldMessenger.of(
      context,
    ).showSnackBar(const SnackBar(content: Text("Add equipment successfully")));

    Navigator.pop(context, true);
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text("Add Equipment")),
      body: categories.isEmpty
          ? const Center(child: CircularProgressIndicator())
          : Padding(
              padding: const EdgeInsets.all(15),
              child: Form(
                key: _formKey,
                child: ListView(
                  children: [
                    TextFormField(
                      controller: nameController,
                      decoration: const InputDecoration(
                        labelText: "Equipment Name",
                      ),
                      validator: (value) {
                        if (value == null || value.isEmpty) {
                          return "Enter equipment name";
                        }
                        return null;
                      },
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
                      decoration: const InputDecoration(
                        labelText: "Daily Rate",
                      ),
                      validator: (value) {
                        if (value == null || value.isEmpty) {
                          return "Enter daily rate";
                        }

                        if (double.parse(value) <= 0) {
                          return "Must > 0";
                        }

                        return null;
                      },
                    ),

                    const SizedBox(height: 15),

                    TextFormField(
                      controller: stockController,
                      keyboardType: TextInputType.number,
                      decoration: const InputDecoration(
                        labelText: "Stock Quantity",
                      ),
                      validator: (value) {
                        if (value == null || value.isEmpty) {
                          return "Enter stock";
                        }

                        return null;
                      },
                    ),

                    const SizedBox(height: 15),

                    TextFormField(
                      controller: rentedController,
                      keyboardType: TextInputType.number,
                      decoration: const InputDecoration(
                        labelText: "Rented Quantity",
                      ),
                      validator: (value) {
                        if (value == null || value.isEmpty) {
                          return "Enter rented quantity";
                        }

                        int rented = int.parse(value);
                        int stock = int.parse(stockController.text);

                        if (rented > stock) {
                          return "Rented must <= Stock";
                        }

                        return null;
                      },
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
                      onPressed: saveEquipment,
                      child: const Text("SAVE"),
                    ),
                  ],
                ),
              ),
            ),
    );
  }
}
