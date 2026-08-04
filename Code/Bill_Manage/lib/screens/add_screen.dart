import 'package:flutter/material.dart';
import '../database/database_helper.dart';
import '../models/bill.dart';

class AddScreen extends StatefulWidget {
  const AddScreen({super.key});
  @override
  State<AddScreen> createState() => _AddScreenState();
}

class _AddScreenState extends State<AddScreen> {
  final _formKey = GlobalKey<FormState>();
  final TextEditingController nameController = TextEditingController();
  final TextEditingController amountController = TextEditingController();
  final TextEditingController dueDateController = TextEditingController();

  String category = "Utilities";
  String status = "Unpaid";

  @override
  void dispose() {
    nameController.dispose();
    amountController.dispose();
    dueDateController.dispose();
    super.dispose();
  }

  InputDecoration inputDecoration(String label, String hint) {
    return InputDecoration(
      labelText: label,
      hintText: hint,
      border: OutlineInputBorder(borderRadius: BorderRadius.circular(8)),
      contentPadding: const EdgeInsets.symmetric(horizontal: 12, vertical: 14),
    );
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text("Add Bill"), centerTitle: true),
      body: SingleChildScrollView(
        padding: const EdgeInsets.all(16),
        child: Card(
          elevation: 3,
          child: Padding(
            padding: const EdgeInsets.all(16),
            child: Form(
              key: _formKey,
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  /// Bill Name
                  TextFormField(
                    controller: nameController,

                    decoration: inputDecoration(
                      "Bill Name *",
                      "e.g. Electricity - September",
                    ),

                    validator: (value) {
                      if (value == null || value.isEmpty) {
                        return "Please enter bill name";
                      }
                      return null;
                    },
                  ),

                  const SizedBox(height: 18),

                  /// Category
                  DropdownButtonFormField<String>(
                    value: category,

                    decoration: inputDecoration("Category *", ""),

                    items: const [
                      DropdownMenuItem(
                        value: "Utilities",
                        child: Text("Utilities"),
                      ),
                      DropdownMenuItem(
                        value: "Subscription",
                        child: Text("Subscription"),
                      ),
                      DropdownMenuItem(value: "Rent", child: Text("Rent")),
                      DropdownMenuItem(
                        value: "Finance",
                        child: Text("Finance"),
                      ),
                      DropdownMenuItem(value: "Health", child: Text("Health")),
                    ],

                    onChanged: (value) {
                      setState(() {
                        category = value!;
                      });
                    },
                  ),

                  const SizedBox(height: 18),

                  /// Amount
                  TextFormField(
                    controller: amountController,
                    keyboardType: TextInputType.number,
                    decoration: inputDecoration(
                      "Amount (VND) *",
                      "e.g. 850000",
                    ),

                    validator: (value) {
                      if (value == null || value.isEmpty) {
                        return "Please enter amount";
                      }
                      if (double.tryParse(value) == null) {
                        return "Amount must be a number";
                      }
                      return null;
                    },
                  ),

                  const SizedBox(height: 18),

                  /// Due Date
                  TextFormField(
                    controller: dueDateController,
                    decoration: inputDecoration(
                      "Due Date (YYYY-MM-DD) *",
                      "e.g. 2025-10-30",
                    ),
                    validator: (value) {
                      if (value == null || value.isEmpty) {
                        return "Please enter due date";
                      }
                      return null;
                    },
                  ),
                  const SizedBox(height: 18),

                  /// Status
                  DropdownButtonFormField<String>(
                    value: status,
                    decoration: inputDecoration("Status", ""),
                    items: const [
                      DropdownMenuItem(value: "Unpaid", child: Text("Unpaid")),
                      DropdownMenuItem(value: "Paid", child: Text("Paid")),
                    ],

                    onChanged: (value) {
                      setState(() {
                        status = value!;
                      });
                    },
                  ),

                  const SizedBox(height: 28),

                  /// Buttons
                  Row(
                    children: [
                      Expanded(
                        child: ElevatedButton.icon(
                          icon: const Icon(Icons.check_circle),
                          label: const Text("Save"),

                          style: ElevatedButton.styleFrom(
                            backgroundColor: Colors.green,
                            foregroundColor: Colors.white,
                            padding: const EdgeInsets.symmetric(vertical: 14),
                          ),

                          onPressed: () async {
                            if (_formKey.currentState!.validate()) {
                              Bill bill = Bill(
                                billName: nameController.text,
                                category: category,
                                amount: double.parse(amountController.text),
                                status: status,
                                dueDate: dueDateController.text,
                              );

                              await DatabaseHelper.instance.insertBill(bill);

                              if (!context.mounted) return;

                              ScaffoldMessenger.of(context).showSnackBar(
                                const SnackBar(
                                  content: Text("Bill added successfully"),
                                ),
                              );

                              Navigator.pop(context, true);
                            }
                          },
                        ),
                      ),

                      const SizedBox(width: 12),

                      Expanded(
                        child: ElevatedButton.icon(
                          icon: const Icon(Icons.cancel),
                          label: const Text("Back"),

                          style: ElevatedButton.styleFrom(
                            backgroundColor: Colors.grey,
                            foregroundColor: Colors.white,
                            padding: const EdgeInsets.symmetric(vertical: 14),
                          ),

                          onPressed: () {
                            Navigator.pop(context);
                          },
                        ),
                      ),
                    ],
                  ),
                ],
              ),
            ),
          ),
        ),
      ),
    );
  }
}
