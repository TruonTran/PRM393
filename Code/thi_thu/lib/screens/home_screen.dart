import 'package:flutter/material.dart';

import '../database/database_helper.dart';
import '../models/artwork.dart';
import 'add_artwork_screen.dart';
import 'artwork_detail_screen.dart';

class HomeScreen extends StatefulWidget {
  const HomeScreen({super.key});
  @override
  State<HomeScreen> createState() => _HomeScreenState();
}

class _HomeScreenState extends State<HomeScreen> {
  bool _isLoading = true;
  List<Artwork> _artworks = [];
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
    _loadArtworks();
  }

  Future<void> _loadArtworks() async {
    final artworks = await DatabaseHelper.instance.getAllArtworks();
    if (!mounted) return;
    setState(() {
      _artworks = artworks;
      _isLoading = false;
    });
  }

  Future<void> _goToAddArtwork() async {
    final created = await Navigator.push<bool>(
      context,
      MaterialPageRoute(builder: (_) => const AddArtworkScreen()),
    );

    if (created == true) {
      await _loadArtworks();
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Artwork saved successfully')),
      );
    }
  }

  Future<void> _openDetail(Artwork artwork) async {
    await Navigator.push(
      context,
      MaterialPageRoute(builder: (_) => ArtworkDetailScreen(artwork: artwork)),
    );
  }

  Future<void> _deleteArtwork(Artwork artwork) async {
    final artworkId = artwork.id;
    if (artworkId == null) return;

    final confirmed = await showDialog<bool>(
      context: context,
      builder: (context) {
        return AlertDialog(
          title: const Text('Delete Artwork'),
          content: const Text('Are you sure you want to delete this artwork?'),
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

    await DatabaseHelper.instance.deleteArtwork(artworkId);
    await _loadArtworks();
    if (!mounted) return;

    ScaffoldMessenger.of(context).showSnackBar(
      const SnackBar(content: Text('Artwork deleted successfully')),
    );
  }

  // thanh search
  Future<void> _searchArtworks(String keyword) async {
    if (keyword.trim().isEmpty) {
      await _loadArtworks();
      return;
    }

    final artworks = await DatabaseHelper.instance.searchArtworks(keyword);

    if (!mounted) return;

    setState(() {
      _artworks = artworks;
    });
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Home - Artwork List')),
      floatingActionButton: FloatingActionButton.extended(
        onPressed: _goToAddArtwork,
        icon: const Icon(Icons.add),
        label: const Text('Add Artwork'),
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
                                  'assets/images/banner.jpg',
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
                      onChanged: _searchArtworks,
                      decoration: InputDecoration(
                        hintText: 'Search by title or artist...',
                        prefixIcon: const Icon(Icons.search),
                        suffixIcon: _searchController.text.isNotEmpty
                            ? IconButton(
                                icon: const Icon(Icons.clear),
                                onPressed: () async {
                                  _searchController.clear();
                                  await _loadArtworks();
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
                    child: _artworks.isEmpty
                        ? const Center(child: Text('No artworks found'))
                        : ListView.builder(
                            itemCount: _artworks.length,
                            itemBuilder: (context, index) {
                              final artwork = _artworks[index];
                              return Card(
                                margin: const EdgeInsets.symmetric(
                                  horizontal: 12,
                                  vertical: 6,
                                ),
                                child: ListTile(
                                  onTap: () => _openDetail(artwork),
                                  leading: const Icon(Icons.palette_outlined),
                                  title: Text(artwork.title),
                                  subtitle: Text(
                                    '${artwork.artist} - ${artwork.year}',
                                  ),
                                  trailing: IconButton(
                                    tooltip: 'Delete artwork',
                                    icon: const Icon(Icons.delete_outline),
                                    onPressed: () => _deleteArtwork(artwork),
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
