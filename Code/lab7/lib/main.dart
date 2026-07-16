import 'package:flutter/material.dart';

void main() {
  runApp(const Lab7App());
}

class Lab7App extends StatelessWidget {
  const Lab7App({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      debugShowCheckedModeBanner: false,
      title: 'Lab 7 - Forms & Validation',
      theme: ThemeData(
        useMaterial3: true,
        colorSchemeSeed: Colors.blue,
      ),
      home: const SignupScreen(),
    );
  }
}

class SignupScreen extends StatefulWidget {
  const SignupScreen({super.key});

  @override
  State<SignupScreen> createState() => _SignupScreenState();
}

class _SignupScreenState extends State<SignupScreen> {
  final _formKey = GlobalKey<FormState>();

  // Focus Nodes
  final _nameFocus = FocusNode();
  final _emailFocus = FocusNode();
  final _passwordFocus = FocusNode();
  final _confirmFocus = FocusNode();

  // Data
  String _name = '';
  String _email = '';
  String _password = '';
  String _confirmPassword = '';

  bool _isChecking = false;

  bool _showPassword = false;
  bool _showConfirmPassword = false;

  @override
  void dispose() {
    _nameFocus.dispose();
    _emailFocus.dispose();
    _passwordFocus.dispose();
    _confirmFocus.dispose();
    super.dispose();
  }

  // =====================
  // VALIDATORS
  // =====================

  String? _validateName(String? value) {
    if (value == null || value.trim().isEmpty) {
      return "Name is required";
    }
    return null;
  }

  String? _validateEmail(String? value) {
    final text = value?.trim() ?? '';

    if (text.isEmpty) {
      return "Email is required";
    }

    if (!text.contains('@') || !text.contains('.')) {
      return "Enter a valid email";
    }

    return null;
  }

  String? _validatePassword(String? value) {
    final text = value ?? '';

    if (text.isEmpty) {
      return "Password is required";
    }

    if (text.length < 8) {
      return "Password must be at least 8 characters";
    }

    if (!RegExp(r'[0-9]').hasMatch(text)) {
      return "Password must contain a number";
    }

    return null;
  }

  String? _validateConfirmPassword(String? value) {
    if (value == null || value.isEmpty) {
      return "Please confirm password";
    }

    if (value != _password) {
      return "Passwords do not match";
    }

    return null;
  }

  // =====================
  // SUBMIT
  // =====================

  Future<void> _submit() async {
    FocusScope.of(context).unfocus();

    if (!_formKey.currentState!.validate()) {
      return;
    }

    _formKey.currentState!.save();

    setState(() {
      _isChecking = true;
    });

    // Fake API delay
    await Future.delayed(const Duration(seconds: 2));

    bool emailTaken =
    _email.toLowerCase().startsWith("taken");

    setState(() {
      _isChecking = false;
    });

    if (emailTaken) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(
          content: Text(
            "This email is already taken",
          ),
        ),
      );
      return;
    }

    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(
        content: Text(
          "Account created successfully for $_name",
        ),
      ),
    );
  }

  // =====================
  // UI
  // =====================

  @override
  Widget build(BuildContext context) {
    return GestureDetector(
      onTap: () {
        FocusScope.of(context).unfocus();
      },
      child: Scaffold(
        appBar: AppBar(
          title: const Text("Signup Form"),
          centerTitle: true,
        ),
        body: Padding(
          padding: const EdgeInsets.all(16),
          child: Form(
            key: _formKey,
            autovalidateMode:
            AutovalidateMode.onUserInteraction,
            // LisView hoặc SingleChildScrollView để khi bàn phím hiện lên không bị tràn màn hình.
            child: ListView(
              children: [
                const SizedBox(height: 10),

                // NAME
                TextFormField(
                  focusNode: _nameFocus,
                  textInputAction: TextInputAction.next,
                  decoration: const InputDecoration(
                    labelText: "Full Name",
                    border: OutlineInputBorder(),
                    prefixIcon: Icon(Icons.person),
                  ),
                  validator: _validateName,
                  onSaved: (value) {
                    _name = value!.trim();
                  },
                  onFieldSubmitted: (_) {
                    FocusScope.of(context)
                        .requestFocus(_emailFocus);
                  },
                ),

                const SizedBox(height: 16),

                // EMAIL
                TextFormField(
                  focusNode: _emailFocus,
                  keyboardType:
                  TextInputType.emailAddress,
                  textInputAction: TextInputAction.next,
                  decoration: const InputDecoration(
                    labelText: "Email",
                    border: OutlineInputBorder(),
                    prefixIcon: Icon(Icons.email),
                  ),
                  validator: _validateEmail,
                  onChanged: (value) {
                    _email = value.trim();
                  },
                  onSaved: (value) {
                    _email = value!.trim();
                  },
                  onFieldSubmitted: (_) {
                    FocusScope.of(context)
                        .requestFocus(_passwordFocus);
                  },
                ),

                const SizedBox(height: 16),

                // PASSWORD
                TextFormField(
                  focusNode: _passwordFocus,
                  obscureText: !_showPassword,
                  textInputAction: TextInputAction.next,
                  decoration: InputDecoration(
                    labelText: "Password",
                    border: const OutlineInputBorder(),
                    prefixIcon:
                    const Icon(Icons.lock),
                    suffixIcon: IconButton(
                      icon: Icon(
                        _showPassword
                            ? Icons.visibility
                            : Icons.visibility_off,
                      ),
                      onPressed: () {
                        setState(() {
                          _showPassword =
                          !_showPassword;
                        });
                      },
                    ),
                  ),
                  validator: _validatePassword,
                  onChanged: (value) {
                    _password = value;
                  },
                  onSaved: (value) {
                    _password = value!;
                  },
                  onFieldSubmitted: (_) {
                    FocusScope.of(context)
                        .requestFocus(_confirmFocus);
                  },
                ),

                const SizedBox(height: 16),

                // CONFIRM PASSWORD
                TextFormField(
                  focusNode: _confirmFocus,
                  obscureText:
                  !_showConfirmPassword,
                  textInputAction:
                  TextInputAction.done,
                  decoration: InputDecoration(
                    labelText: "Confirm Password",
                    border: const OutlineInputBorder(),
                    prefixIcon:
                    const Icon(Icons.lock_outline),
                    suffixIcon: IconButton(
                      icon: Icon(
                        _showConfirmPassword
                            ? Icons.visibility
                            : Icons.visibility_off,
                      ),
                      onPressed: () {
                        setState(() {
                          _showConfirmPassword =
                          !_showConfirmPassword;
                        });
                      },
                    ),
                  ),
                  validator:
                  _validateConfirmPassword,
                  onChanged: (value) {
                    _confirmPassword = value;
                  },
                  onSaved: (value) {
                    _confirmPassword = value!;
                  },
                  onFieldSubmitted: (_) {
                    _submit();
                  },
                ),

                const SizedBox(height: 30),

                SizedBox(
                  height: 50,
                  child: ElevatedButton(
                    onPressed:
                    _isChecking ? null : _submit,
                    child: _isChecking
                        ? const SizedBox(
                      width: 24,
                      height: 24,
                      child:
                      CircularProgressIndicator(
                        strokeWidth: 3,
                      ),
                    )
                        : const Text(
                      "Create Account",
                      style: TextStyle(
                        fontSize: 16,
                      ),
                    ),
                  ),
                ),

                const SizedBox(height: 20),
              ],
            ),
          ),
        ),
      ),
    );
  }
}