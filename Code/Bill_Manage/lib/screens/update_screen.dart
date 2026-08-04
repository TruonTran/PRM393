import 'package:flutter/material.dart';
import '../database/database_helper.dart';
import '../models/bill.dart';

class UpdateScreen extends StatefulWidget {
  final Bill bill;

  const UpdateScreen({super.key, required this.bill});

  @override
  State<UpdateScreen> createState() => _UpdateScreenState();
}

class _UpdateScreenState extends State<UpdateScreen> {
  final _formKey = GlobalKey<FormState>();

  late TextEditingController nameController;
  late TextEditingController amountController;
  late TextEditingController dueDateController;

  late String category;
  late String status;

  @override
  void initState() {
    super.initState();

    nameController = TextEditingController(text: widget.bill.billName);
    amountController = TextEditingController(
      text: widget.bill.amount.toString(),
    );
    dueDateController = TextEditingController(text: widget.bill.dueDate);

    category = widget.bill.category;
    status = widget.bill.status;
  }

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

  Future<void> updateBill() async {
    if (_formKey.currentState!.validate()) {
      Bill updatedBill = Bill(
        id: widget.bill.id,
        billName: nameController.text,
        category: category,
        amount: double.parse(amountController.text),
        status: status,
        dueDate: dueDateController.text,
      );

      await DatabaseHelper.instance.updateBill(updatedBill);

      if (!context.mounted) return;

      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text("Bill updated successfully")),
      );

      Navigator.pop(context, true);
    }
  }

  Future<void> deleteBill() async {
    bool? confirm = await showDialog<bool>(
      context: context,
      builder: (context) {
        return AlertDialog(
          title: const Text("Delete Bill"),
          content: const Text("Are you sure you want to delete this bill?"),
          actions: [
            TextButton(
              onPressed: () => Navigator.pop(context, false),
              child: const Text("Cancel"),
            ),
            TextButton(
              onPressed: () => Navigator.pop(context, true),
              child: const Text("Delete"),
            ),
          ],
        );
      },
    );

    if (confirm == true) {
      await DatabaseHelper.instance.deleteBill(widget.bill.id!);

      if (!context.mounted) return;

      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text("Bill deleted successfully")),
      );

      Navigator.pop(context, true);
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text("Update Bill"), centerTitle: true),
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
                      "e.g. Internet - Viettel",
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
                      "e.g. 250000",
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
                      "e.g. 2025-11-01",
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
                    decoration: inputDecoration("Status *", ""),
                    items: const [
                      DropdownMenuItem(value: "Paid", child: Text("Paid")),
                      DropdownMenuItem(value: "Unpaid", child: Text("Unpaid")),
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
                          icon: const Icon(Icons.save),
                          label: const Text("Update"),
                          style: ElevatedButton.styleFrom(
                            backgroundColor: Colors.green,
                            foregroundColor: Colors.white,
                            padding: const EdgeInsets.symmetric(vertical: 14),
                          ),
                          onPressed: updateBill,
                        ),
                      ),

                      const SizedBox(width: 8),

                      Expanded(
                        child: ElevatedButton.icon(
                          icon: const Icon(Icons.delete),
                          label: const Text("Delete"),
                          style: ElevatedButton.styleFrom(
                            backgroundColor: Colors.red,
                            foregroundColor: Colors.white,
                            padding: const EdgeInsets.symmetric(vertical: 14),
                          ),
                          onPressed: deleteBill,
                        ),
                      ),

                      const SizedBox(width: 8),

                      Expanded(
                        child: ElevatedButton.icon(
                          icon: const Icon(Icons.arrow_back),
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
