import 'package:flutter/material.dart';
import 'package:gymrentalsys/screens/edit_equipment_screen.dart';

import '../database/database_helper.dart';
import '../models/equipment.dart';

class EquipmentDetailScreen extends StatefulWidget {
  final Equipment equipment;
  const EquipmentDetailScreen({super.key, required this.equipment});
  @override
  State<EquipmentDetailScreen> createState() => _EquipmentDetailScreenState();
}

class _EquipmentDetailScreenState extends State<EquipmentDetailScreen> {
  late Equipment equipment;

  @override
  void initState() {
    super.initState();
    equipment = widget.equipment;
  }

  Future<void> deleteEquipment() async {
    bool? confirm = await showDialog(
      context: context,
      builder: (_) => AlertDialog(
        title: const Text("Delete"),
        content: const Text("Are you sure you want to delete this equipment?"),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(context, false),
            child: const Text("Cancel"),
          ),
          ElevatedButton(
            onPressed: () => Navigator.pop(context, true),
            child: const Text("Delete"),
          ),
        ],
      ),
    );

    if (confirm != true) return;
    await DatabaseHelper.instance.deleteEquipment(equipment.id!);
    if (!mounted) return;

    ScaffoldMessenger.of(context).showSnackBar(
      const SnackBar(content: Text("Equipment deleted successfully")),
    );

    Navigator.pop(context, true);
  }

  @override
  Widget build(BuildContext context) {
    int available = equipment.stockQuantity - equipment.rentedQuantity;

    double utilization = equipment.stockQuantity == 0
        ? 0
        : equipment.rentedQuantity / equipment.stockQuantity * 100;

    return Scaffold(
      appBar: AppBar(title: const Text("Equipment Detail")),

      body: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text(
              equipment.equipmentName,
              style: const TextStyle(fontSize: 24, fontWeight: FontWeight.bold),
            ),
            const SizedBox(height: 20),
            Text("Category : ${equipment.categoryName}"),
            const SizedBox(height: 10),
            Text("Brand : ${equipment.brand}"),
            const SizedBox(height: 10),
            Text("Daily Rate : ${equipment.dailyRate} VND"),
            const SizedBox(height: 10),
            Text("Stock : ${equipment.stockQuantity}"),
            const SizedBox(height: 10),
            Text("Rented : ${equipment.rentedQuantity}"),
            const SizedBox(height: 10),
            Text("Available : $available"),
            const SizedBox(height: 10),
            Text("Utilization Rate : ${utilization.toStringAsFixed(2)} %"),
            const SizedBox(height: 10),
            Text("Condition : ${equipment.conditionStatus}"),
            const SizedBox(height: 10),
            Text(equipment.isFeatured ? "Featured : Yes" : "Featured : No"),
            const Spacer(),
            Row(
              children: [
                Expanded(
                  child: ElevatedButton(
                    onPressed: () async {

                      final result = await Navigator.push(
                        context,
                        MaterialPageRoute(
                          builder: (_) => EditEquipmentScreen(
                            equipment: equipment,
                          ),
                        ),
                      );

                      if (result == true) {
                        Navigator.pop(context, true);
                      }
                    },
                    child: const Text("Edit"),
                  ),
                ),

                const SizedBox(width: 15),

                Expanded(
                  child: ElevatedButton(
                    style: ElevatedButton.styleFrom(
                      backgroundColor: Colors.red,
                    ),
                    onPressed: deleteEquipment,
                    child: const Text("Delete"),
                  ),
                ),
              ],
            ),
          ],
        ),
      ),
    );
  }
}
