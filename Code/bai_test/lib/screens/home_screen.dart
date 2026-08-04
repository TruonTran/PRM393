import 'package:flutter/material.dart';
import 'package:gymrentalsys/screens/add_equipment_screen.dart';
import '../screens/equipment_detail_screen.dart';
import '../database/database_helper.dart';
import '../models/equipment.dart';

class HomeScreen extends StatefulWidget {
  const HomeScreen({super.key});

  @override
  State<HomeScreen> createState() => _HomeScreenState();
}

class _HomeScreenState extends State<HomeScreen> {
  final DatabaseHelper db = DatabaseHelper.instance;

  List<Equipment> equipmentList = [];

  @override
  void initState() {
    super.initState();
    loadData();
  }

  Future<void> loadData() async {
    equipmentList = await db.getAllEquipment();
    setState(() {});
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text("Gym Equipment"), centerTitle: true),
      body: RefreshIndicator(
        onRefresh: loadData,
        child: ListView(
          children: [
            // Banner
            Container(
              height: 170,
              width: double.infinity,
              decoration: const BoxDecoration(
                image: DecorationImage(
                  image: AssetImage("assets/images/banner.jpg"),
                  fit: BoxFit.cover,
                ),
              ),
            ),

            const SizedBox(height: 10),

            // Danh sách Equipment
            ListView.builder(
              shrinkWrap: true,
              physics: const NeverScrollableScrollPhysics(),
              itemCount: equipmentList.length,
              itemBuilder: (context, index) {
                final equipment = equipmentList[index];

                return Card(
                  margin: const EdgeInsets.symmetric(
                    horizontal: 10,
                    vertical: 6,
                  ),
                  child: ListTile(
                    leading: CircleAvatar(child: Text(equipment.id.toString())),
                    title: Text(
                      equipment.equipmentName,
                      style: const TextStyle(fontWeight: FontWeight.bold),
                    ),
                    subtitle: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text("Category: ${equipment.categoryName}"),
                        Text("Brand: ${equipment.brand}"),
                        Text("Daily Rate: ${equipment.dailyRate} VND"),
                        Text("Stock: ${equipment.stockQuantity}"),
                        Text("Condition: ${equipment.conditionStatus}"),
                      ],
                    ),
                    trailing: equipment.isFeatured
                        ? const Icon(Icons.star, color: Colors.amber)
                        : null,
                    onTap: () async {
                      await Navigator.push(
                        context,
                        MaterialPageRoute(
                          builder: (_) => EquipmentDetailScreen(
                            equipment: equipment,
                          ),
                        ),
                      );

                      //------------------------------------------------
                      // Reload sau khi quay về
                      //------------------------------------------------

                      loadData();
                    },
                  ),
                );
              },
            ),
          ],
        ),
      ),
      floatingActionButton: FloatingActionButton(
        child: const Icon(Icons.add),
        onPressed: () async {
          await Navigator.push(
            context,
            MaterialPageRoute(builder: (_) => const AddEquipmentScreen()),
          );
          loadData();
        },
      ),
    );
  }
}
