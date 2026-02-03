package com.app.myvanity.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.app.myvanity.data.model.Product
import com.app.myvanity.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProductItem(
    product: Product,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    val dotColor = when (product.status) {
        "Aman" -> StatusSafeBg
        "Hampir Expired" -> StatusWarningBg
        else -> StatusExpiredBg
    }

    // --- KARTU LUWES (SOFT CARD) ---
    Card(
        modifier = modifier
            .fillMaxWidth()
            // Shadow berwarna agar terlihat glowing dan menyatu dengan gradasi
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(22.dp),
                spotColor = DeepRoseAccent.copy(alpha = 0.25f)
            ),
        shape = RoundedCornerShape(22.dp), // Sudut sangat bulat (Anti-Kaku)
        colors = CardDefaults.cardColors(containerColor = GlassWhite),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column {
            // 1. FOTO (Frame Lembut)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f) // Kotak
                    .padding(6.dp) // Frame putih di sekeliling foto
                    .clip(RoundedCornerShape(18.dp)) // Foto juga bulat
                    .background(Color(0xFFFFF0F5)),
                contentAlignment = Alignment.Center
            ) {
                if (!product.photoUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(product.photoUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(Icons.Default.BrokenImage, null, tint = MagicPink)
                }
            }

            // 2. INFO (Compact tapi Cantik)
            Column(
                modifier = Modifier
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .fillMaxWidth()
            ) {
                // Kategori & Status (Satu Baris)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Pill Kategori
                    Surface(
                        color = MagicPink.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = product.category.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = DeepRoseAccent,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }

                    // Dot Status
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Nama Produk (Font Serif Cantik)
                Text(
                    text = product.name,
                    fontFamily = FontFamily.Serif, // Font Cantik
                    fontWeight = FontWeight.ExtraBold,
                    color = TextMain,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontSize = 15.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Footer
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val dateString = try {
                        SimpleDateFormat("d MMM", Locale.getDefault()).format(Date(product.expiryDate))
                    } catch (e: Exception) { "-" }

                    Text(
                        text = "Exp: $dateString",
                        fontSize = 11.sp,
                        color = TextGrey,
                        fontWeight = FontWeight.Medium
                    )

                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = null,
                        tint = MagicPink, // Icon warna Pink
                        modifier = Modifier
                            .size(18.dp)
                            .clickable { showDeleteDialog = true }
                    )
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = GlassWhite,
            title = { Text("Hapus?", fontFamily = FontFamily.Serif, color = DeepRoseAccent) },
            text = { Text("Item akan dihapus permanen.", color = TextGrey) },
            confirmButton = {
                Button(
                    onClick = { onDeleteClick(); showDeleteDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepRoseAccent)
                ) { Text("Hapus", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Batal", color = TextGrey) }
            },
            shape = RoundedCornerShape(18.dp)
        )
    }
}