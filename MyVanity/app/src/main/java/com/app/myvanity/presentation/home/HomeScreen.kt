package com.app.myvanity.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.app.myvanity.data.model.UserData
import com.app.myvanity.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    userData: UserData?,
    onFabClick: () -> Unit,
    onProductClick: (String) -> Unit,
    onProfileClick: () -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(userData) {
        if (userData != null) viewModel.getProducts(userData.userId)
    }

    // --- BACKGROUND GRADASI "AURORA" (Ini yang Anda cari!) ---
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AuroraBackgroundBrush) // GRADASI PENUH
    ) {
        // Dekorasi Artistik (Bola-bola blur agar tidak kaku)
        Box(modifier = Modifier
            .size(300.dp)
            .offset((-50).dp, (-50).dp)
            .background(Brush.radialGradient(listOf(Color.White.copy(0.4f), Color.Transparent)))
        )
        Box(modifier = Modifier
            .size(400.dp)
            .align(Alignment.BottomEnd)
            .offset(100.dp, 100.dp)
            .background(Brush.radialGradient(listOf(MagicPurple.copy(0.5f), Color.Transparent)))
        )

        Scaffold(
            containerColor = Color.Transparent,
            floatingActionButton = {
                // FAB yang "Juicy" (Bulat penuh & Glowing)
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .shadow(16.dp, CircleShape, spotColor = DeepRoseAccent)
                        .clip(CircleShape)
                        .background(DeepRoseAccent)
                        .clickable { onFabClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add", tint = Color.White, modifier = Modifier.size(32.dp))
                }
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
            ) {
                // --- HEADER (Tipografi Cantik) ---
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 40.dp, start = 24.dp, end = 24.dp, bottom = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Hello Beauty,",
                                fontSize = 20.sp,
                                fontFamily = FontFamily.Serif,
                                fontStyle = FontStyle.Italic,
                                color = TextMain.copy(alpha=0.7f)
                            )
                            Text(
                                text = "My Vanity.",
                                fontSize = 40.sp, // Ukuran Besar
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                color = TextMain
                            )
                        }

                        if (userData?.profilePictureUrl != null) {
                            AsyncImage(
                                model = userData.profilePictureUrl,
                                contentDescription = "Profile",
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .border(3.dp, Color.White.copy(0.5f), CircleShape) // Border Transparan
                                    .clickable { onProfileClick() },
                                contentScale = ContentScale.Crop
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // SEARCH BAR (Glassmorphism - Tembus Pandang)
                    TextField(
                        value = viewModel.searchQuery.value,
                        onValueChange = { viewModel.onSearchChange(it) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .shadow(8.dp, RoundedCornerShape(50), spotColor = MagicPurple.copy(0.3f)),
                        placeholder = { Text("Find beauty...", fontSize = 15.sp, color = TextGrey, fontFamily = FontFamily.Serif) },
                        leadingIcon = { Icon(Icons.Default.Search, null, tint = DeepRoseAccent) },
                        trailingIcon = {
                            if (viewModel.searchQuery.value.isNotEmpty()) {
                                IconButton(onClick = { viewModel.onSearchChange("") }) {
                                    Icon(Icons.Default.Close, null, tint = TextGrey)
                                }
                            }
                        },
                        shape = RoundedCornerShape(50),
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = GlassWhite,
                            unfocusedContainerColor = GlassWhite,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            cursorColor = DeepRoseAccent
                        )
                    )
                }

                // --- FILTER CHIPS (Mengapung) ---
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val categories = listOf("Semua", "Skincare", "Makeup", "Bodycare")
                    items(categories.size) { index ->
                        val category = categories[index]
                        val isSelected = viewModel.selectedCategory.value == category

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.Transparent,
                            modifier = Modifier
                                .clickable { viewModel.onCategoryChange(category) }
                                .background(
                                    // Jika dipilih: Warna Deep Rose. Jika tidak: Putih Transparan
                                    if (isSelected) DeepRoseAccent else GlassWhite,
                                    RoundedCornerShape(50)
                                ),
                            shadowElevation = if(isSelected) 6.dp else 0.dp
                        ) {
                            Text(
                                text = category,
                                color = if (isSelected) Color.White else TextMain,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Serif,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                                fontSize = 14.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // --- CONTENT GRID (Jarak 10dp - Tidak Lebar, Tidak Sesak) ---
                if (state.products.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Search, null, tint = Color.White.copy(0.8f), modifier = Modifier.size(60.dp))
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Vanity is empty.", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, color = TextMain, fontSize = 20.sp)
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        // SPACING 10.dp = Sweet Spot (Tidak terlalu lebar, tidak terlalu rapat)
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(items = state.products, key = { it.id }) { product ->
                            ProductItem(
                                product = product,
                                onDeleteClick = { if (userData != null) viewModel.deleteProduct(userData.userId, product.id) },
                                modifier = Modifier.clickable { onProductClick(product.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}