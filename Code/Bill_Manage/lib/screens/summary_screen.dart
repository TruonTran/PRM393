import 'package:flutter/material.dart';
import '../database/database_helper.dart';
import '../models/bill.dart';

class SummaryScreen extends StatefulWidget {
  const SummaryScreen({super.key});

  @override
  State<SummaryScreen> createState() => _SummaryScreenState();
}

class _SummaryScreenState extends State<SummaryScreen> {
  List<Bill> unpaidBills = [];
  double totalOutstanding = 0;

  @override
  void initState() {
    super.initState();
    loadSummary();
  }

  Future<void> loadSummary() async {
    unpaidBills = await DatabaseHelper.instance.getUnpaidBills();

    totalOutstanding = 0;
    for (var bill in unpaidBills) {
      totalOutstanding += bill.amount;
    }

    setState(() {});
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: const Color(0xfff5f5f5),

      body: SafeArea(
        child: Column(
          children: [
            const SizedBox(height: 20),

            /// Header
            CircleAvatar(
              radius: 28,
              backgroundColor: Colors.orange.shade100,
              child: const Icon(
                Icons.priority_high,
                color: Colors.orange,
                size: 32,
              ),
            ),

            const SizedBox(height: 12),

            const Text(
              "Unpaid Bills",
              style: TextStyle(fontSize: 24, fontWeight: FontWeight.bold),
            ),

            const SizedBox(height: 5),

            Text(
              "${unpaidBills.length} bills unpaid",
              style: const TextStyle(color: Colors.grey),
            ),

            const SizedBox(height: 20),

            /// Bill List
            Expanded(
              child: unpaidBills.isEmpty
                  ? const Center(
                      child: Text(
                        "No unpaid bills",
                        style: TextStyle(fontSize: 16, color: Colors.grey),
                      ),
                    )
                  : ListView.builder(
                      itemCount: unpaidBills.length,
                      itemBuilder: (context, index) {
                        Bill bill = unpaidBills[index];

                        return Card(
                          margin: const EdgeInsets.symmetric(
                            horizontal: 12,
                            vertical: 6,
                          ),
                          elevation: 2,
                          shape: RoundedRectangleBorder(
                            borderRadius: BorderRadius.circular(12),
                          ),

                          child: Padding(
                            padding: const EdgeInsets.all(12),

                            child: Row(
                              children: [
                                CircleAvatar(
                                  backgroundColor: Colors.orange.shade100,
                                  child: const Icon(
                                    Icons.priority_high,
                                    color: Colors.orange,
                                  ),
                                ),

                                const SizedBox(width: 12),

                                Expanded(
                                  child: Column(
                                    crossAxisAlignment:
                                        CrossAxisAlignment.start,
                                    children: [
                                      Text(
                                        bill.billName,
                                        style: const TextStyle(
                                          fontWeight: FontWeight.bold,
                                          fontSize: 15,
                                        ),
                                      ),

                                      const SizedBox(height: 3),

                                      Text(
                                        bill.category,
                                        style: const TextStyle(
                                          color: Colors.grey,
                                          fontSize: 12,
                                        ),
                                      ),
                                    ],
                                  ),
                                ),

                                Text(
                                  "${bill.amount.toStringAsFixed(0)} đ",
                                  style: const TextStyle(
                                    color: Colors.orange,
                                    fontWeight: FontWeight.bold,
                                    fontSize: 15,
                                  ),
                                ),
                              ],
                            ),
                          ),
                        );
                      },
                    ),
            ),

            /// Summary Card
            Card(
              margin: const EdgeInsets.all(12),
              elevation: 3,

              shape: RoundedRectangleBorder(
                borderRadius: BorderRadius.circular(12),
                side: const BorderSide(color: Colors.orange, width: 2),
              ),

              child: Padding(
                padding: const EdgeInsets.all(16),

                child: Column(
                  children: [
                    const Row(
                      children: [
                        Icon(Icons.receipt_long, color: Colors.deepPurple),

                        SizedBox(width: 8),

                        Text(
                          "Outstanding Summary",
                          style: TextStyle(
                            fontWeight: FontWeight.bold,
                            fontSize: 18,
                          ),
                        ),
                      ],
                    ),

                    const Divider(height: 25),

                    Row(
                      mainAxisAlignment: MainAxisAlignment.spaceBetween,
                      children: [
                        const Text("Number of unpaid bills:"),

                        Text(
                          "${unpaidBills.length}",
                          style: const TextStyle(fontWeight: FontWeight.bold),
                        ),
                      ],
                    ),

                    const SizedBox(height: 12),

                    Row(
                      mainAxisAlignment: MainAxisAlignment.spaceBetween,
                      children: [
                        const Text("Total outstanding:"),

                        Text(
                          "${totalOutstanding.toStringAsFixed(0)} đ",
                          style: const TextStyle(
                            color: Colors.orange,
                            fontWeight: FontWeight.bold,
                            fontSize: 18,
                          ),
                        ),
                      ],
                    ),
                  ],
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }
}
