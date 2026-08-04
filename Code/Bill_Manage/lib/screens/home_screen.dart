import 'package:bill_manage/screens/add_screen.dart';
import 'package:flutter/material.dart';
import '../database/database_helper.dart';
import '../models/bill.dart';
import 'update_screen.dart';

class HomeScreen extends StatefulWidget {
  const HomeScreen({super.key});

  @override
  State<HomeScreen> createState() => _HomeScreenState();
}

class _HomeScreenState extends State<HomeScreen> {
  List<Bill> billList = [];

  @override
  void initState() {
    super.initState();

    loadBills();
  }

  Future<void> loadBills() async {
    billList = await DatabaseHelper.instance.getAllBills();
    setState(() {});
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text("Recurring Bills"), centerTitle: true),
      body: Column(
        children: [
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

          Expanded(
            child: billList.isEmpty
                ? const Center(
                    child: Column(
                      mainAxisAlignment: MainAxisAlignment.center,
                      children: [
                        Icon(Icons.receipt_long, size: 70, color: Colors.grey),
                        SizedBox(height: 10),
                        Text(
                          "No bills yet",
                          style: TextStyle(
                            fontSize: 18,
                            fontWeight: FontWeight.bold,
                          ),
                        ),
                        Text(
                          "Press '+' button to add your recurring bills",
                          style: TextStyle(color: Colors.grey),
                        ),
                      ],
                    ),
                  )
                : ListView.builder(
                    itemCount: billList.length,

                    itemBuilder: (context, index) {
                      // return Card(
                      //   margin: const EdgeInsets.all(10),
                      //
                      //   child: ListTile(
                      //     title: Text(
                      //       billList[index].billName,
                      //       style: const TextStyle(fontWeight: FontWeight.bold),
                      //     ),
                      //
                      //     subtitle: Text(
                      //       "Category : ${billList[index].category}\n"
                      //       "Amount : ${billList[index].amount} VND\n"
                      //       "Due : ${billList[index].dueDate}\n"
                      //       "Status : ${billList[index].status}",
                      //     ),
                      //
                      //     trailing: const Icon(Icons.edit),
                      //
                      //     onTap: () async {
                      //       final result = await Navigator.push(
                      //         context,
                      //         MaterialPageRoute(
                      //           builder: (_) => UpdateScreen(bill: billList[index]),
                      //         ),
                      //       );
                      //
                      //       if (result == true) {
                      //         loadBills();
                      //       }
                      //     },
                      //   ),
                      // );
                      return InkWell(
                        borderRadius: BorderRadius.circular(12),
                        onTap: () async {
                          final result = await Navigator.push(
                            context,
                            MaterialPageRoute(
                              builder: (_) =>
                                  UpdateScreen(bill: billList[index]),
                            ),
                          );

                          if (result == true) {
                            loadBills();
                          }
                        },

                        child: Card(
                          elevation: 3,
                          margin: const EdgeInsets.symmetric(
                            horizontal: 10,
                            vertical: 6,
                          ),

                          shape: RoundedRectangleBorder(
                            borderRadius: BorderRadius.circular(12),
                          ),

                          child: Padding(
                            padding: const EdgeInsets.all(12),

                            child: Row(
                              children: [
                                /// Icon
                                CircleAvatar(
                                  radius: 18,
                                  backgroundColor: Colors.deepPurple.shade50,

                                  child: const Icon(
                                    Icons.bolt,
                                    color: Colors.deepPurple,
                                    size: 18,
                                  ),
                                ),

                                const SizedBox(width: 12),

                                /// Bill Info
                                Expanded(
                                  child: Column(
                                    crossAxisAlignment:
                                        CrossAxisAlignment.start,

                                    children: [
                                      Text(
                                        billList[index].billName,
                                        style: const TextStyle(
                                          fontWeight: FontWeight.bold,
                                          fontSize: 14,
                                        ),
                                      ),

                                      const SizedBox(height: 3),

                                      Text(
                                        billList[index].category,
                                        style: const TextStyle(
                                          color: Colors.grey,
                                          fontSize: 12,
                                        ),
                                      ),

                                      const SizedBox(height: 8),

                                      Row(
                                        children: [
                                          const Icon(
                                            Icons.calendar_today,
                                            size: 12,
                                            color: Colors.grey,
                                          ),

                                          const SizedBox(width: 4),

                                          Text(
                                            "Due: ${billList[index].dueDate}",
                                            style: const TextStyle(
                                              color: Colors.grey,
                                              fontSize: 11,
                                            ),
                                          ),
                                        ],
                                      ),
                                    ],
                                  ),
                                ),

                                /// Right
                                Column(
                                  crossAxisAlignment: CrossAxisAlignment.end,

                                  children: [
                                    Text(
                                      "${billList[index].amount.toStringAsFixed(0)} đ",
                                      style: const TextStyle(
                                        color: Colors.deepPurple,
                                        fontWeight: FontWeight.bold,
                                      ),
                                    ),

                                    const SizedBox(height: 12),

                                    Container(
                                      padding: const EdgeInsets.symmetric(
                                        horizontal: 10,
                                        vertical: 4,
                                      ),

                                      decoration: BoxDecoration(
                                        color: billList[index].status == "Paid"
                                            ? Colors.green
                                            : Colors.orange,
                                        borderRadius: BorderRadius.circular(20),
                                      ),

                                      child: Text(
                                        billList[index].status,
                                        style: const TextStyle(
                                          color: Colors.white,
                                          fontSize: 11,
                                          fontWeight: FontWeight.bold,
                                        ),
                                      ),
                                    ),
                                  ],
                                ),
                              ],
                            ),
                          ),
                        ),
                      );
                    },
                  ),
          ),
        ],
      ),
      floatingActionButton: FloatingActionButton(
        child: const Icon(Icons.add),
        onPressed: () async {
          final result = await Navigator.push(
            context,
            MaterialPageRoute(builder: (_) => const AddScreen()),
          );
          if (result == true) {
            loadBills();
          }
        },
      ),
    );
  }
}
