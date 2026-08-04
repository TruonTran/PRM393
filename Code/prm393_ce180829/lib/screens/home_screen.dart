import 'package:flutter/material.dart';
import '../database/database_helper.dart';
import '../models/app.dart';
import 'add_app_screen.dart';
import 'app_detail_screen.dart';

class HomeScreen extends StatefulWidget {
  const HomeScreen({super.key});
  @override
  State<HomeScreen> createState() => _HomeScreenState();
}

class _HomeScreenState extends State<HomeScreen> {
  bool _isLoading = true;
  List<App> _app = [];
  // thanh search
  final TextEditingController _searchController = TextEditingController();
  // thanh search
  @override
  void dispose() {
    _searchController.dispose();
    super.dispose();
  }

  @override
  void initState() {
    super.initState();
    _loadApp();
  }

  Future<void> _loadApp() async {
    final app = await DatabaseHelper.instance.getAllApp();
    if (!mounted) return;
    setState(() {
      _app = app;
      _isLoading = false;
    });
  }

  Future<void> _goToAddApp() async {
    final created = await Navigator.push<bool>(
      context,
      MaterialPageRoute(builder: (_) => const AddAppScreen()),
    );

    if (created == true) {
      await _loadApp();
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('App saved successfully')),
      );
    }
  }

  Future<void> _openDetail(App app) async {
    await Navigator.push(
      context,
      MaterialPageRoute(builder: (_) => AppDetailScreen(app: app)),
    );
  }

  Future<void> _deleteArtwork(App app) async {
    final appId = app.id;
    if (appId == null) return;

    final confirmed = await showDialog<bool>(
      context: context,
      builder: (context) {
        return AlertDialog(
          title: const Text('Delete App'),
          content: const Text('Are you sure you want to delete this app?'),
          actions: [
            TextButton(
              onPressed: () => Navigator.pop(context, false),
              child: const Text('Cancel'),
            ),
            FilledButton(
              onPressed: () => Navigator.pop(context, true),
              child: const Text('Delete'),
            ),
          ],
        );
      },
    );

    if (confirmed != true) return;

    await DatabaseHelper.instance.deleteArtwork(appId);
    await _loadApp();
    if (!mounted) return;

    ScaffoldMessenger.of(context).showSnackBar(
      const SnackBar(content: Text('App deleted successfully')),
    );
  }

  // thanh search
  Future<void> _searchApp(String keyword) async {
    if (keyword.trim().isEmpty) {
      await _loadApp();
      return;
    }

    final app = await DatabaseHelper.instance.searchApp(keyword);

    if (!mounted) return;

    setState(() {
      _app = app;
    });
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Home - App List')),
      floatingActionButton: FloatingActionButton.extended(
        onPressed: _goToAddApp,
        icon: const Icon(Icons.add),
        label: const Text('Add App'),
      ),
      body: SafeArea(
        child: _isLoading
            ? const Center(child: CircularProgressIndicator())
            : Column(
          children: [
            LayoutBuilder(
              builder: (context, constraints) {
                final bannerHeight = (constraints.maxWidth * 0.28).clamp(
                  100.0,
                  160.0,
                );
                return Padding(
                  padding: const EdgeInsets.fromLTRB(12, 12, 12, 0),
                  child: ClipRRect(
                    borderRadius: BorderRadius.circular(16),
                    child: SizedBox(
                      width: double.infinity,
                      height: bannerHeight,
                      child: Stack(
                        fit: StackFit.expand,
                        children: [
                          Image.asset(
                            'assets/images/banner.png',
                            fit: BoxFit.cover,
                            errorBuilder: (context, error, stackTrace) {
                              return Container(
                                decoration: const BoxDecoration(
                                  gradient: LinearGradient(
                                    colors: [
                                      Color(0xFF0F766E),
                                      Color(0xFF1C8C82),
                                    ],
                                    begin: Alignment.topLeft,
                                    end: Alignment.bottomRight,
                                  ),
                                ),
                              );
                            },
                          ),
                        ],
                      ),
                    ),
                  ),
                );
              },
            ),
            // đoạn thêm thanh search
            Padding(
              padding: const EdgeInsets.fromLTRB(12, 12, 12, 8),
              child: TextField(
                controller: _searchController,
                onChanged: _searchApp,
                decoration: InputDecoration(
                  hintText: 'Search...',
                  prefixIcon: const Icon(Icons.search),
                  suffixIcon: _searchController.text.isNotEmpty
                      ? IconButton(
                    icon: const Icon(Icons.clear),
                    onPressed: () async {
                      _searchController.clear();
                      await _loadApp();
                      setState(() {});
                    },
                  )
                      : null,
                  border: OutlineInputBorder(
                    borderRadius: BorderRadius.circular(12),
                  ),
                ),
              ),
            ),
            Expanded(
              child: _app.isEmpty
                  ? const Center(child: Text('No artworks found'))
                  : ListView.builder(
                itemCount: _app.length,
                itemBuilder: (context, index) {
                  final app = _app[index];
                  return Card(
                    margin: const EdgeInsets.symmetric(
                      horizontal: 12,
                      vertical: 6,
                    ),
                    child: ListTile(
                      onTap: () => _openDetail(app),
                      leading: const Icon(Icons.palette_outlined),
                      title: Text(app.appName),
                      subtitle: Text(
                        '${app.developer} - ${app.price}',
                      ),
                      trailing: IconButton(
                        tooltip: 'Delete artwork',
                        icon: const Icon(Icons.delete_outline),
                        onPressed: () => _deleteArtwork(app),
                      ),
                    ),
                  );
                },
              ),
            ),
          ],
        ),
      ),
    );
  }
}
