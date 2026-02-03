package com.app.myvanity.presentation.add_edit

import android.app.DatePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Link
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.app.myvanity.ui.theme.*
import java.util.Calendar
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditScreen(
    userId: String,
    onNavigateUp: () -> Unit,
    viewModel: AddEditViewModel = viewModel()
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    LaunchedEffect(Unit) {
        viewModel.loadProductIfEdit(userId)
    }

    val calendar = Calendar.getInstance()
    calendar.timeInMillis = viewModel.expiryDate
    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, month, day ->
            val newCal = Calendar.getInstance()
            newCal.set(year, month, day)
            viewModel.expiryDate = newCal.timeInMillis
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    if (viewModel.isSaveSuccess) {
        LaunchedEffect(Unit) { onNavigateUp() }
    }

    // --- BACKGROUND GRADASI PENUH ---
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AuroraBackgroundBrush) // Gradasi Peach-Pink-Ungu
    ) {
        // Tombol Back (Floating Glass)
        IconButton(
            onClick = onNavigateUp,
            modifier = Modifier
                .padding(top = 48.dp, start = 20.dp)
                .size(44.dp)
                .clip(CircleShape)
                .background(GlassWhite)
                .shadow(8.dp, CircleShape, spotColor = DeepRoseAccent.copy(0.2f))
        ) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = DeepRoseAccent)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 80.dp) // Beri ruang untuk tombol back
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // JUDUL ARTISTIK
            Text(
                text = if (viewModel.productId == null) "New Treasure" else "Edit Treasure",
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp,
                color = TextMain
            )

            Spacer(modifier = Modifier.height(24.dp))

            // 1. IMAGE PREVIEW (GLOWING FRAME)
            Box(
                modifier = Modifier
                    .size(200.dp)
                    .shadow(20.dp, RoundedCornerShape(32.dp), spotColor = MagicPink)
                    .clip(RoundedCornerShape(32.dp))
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                if (viewModel.productPhotoUrl.isNotBlank()) {
                    AsyncImage(
                        model = viewModel.productPhotoUrl,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Image,
                            null,
                            tint = MagicPink.copy(0.5f),
                            modifier = Modifier.size(64.dp)
                        )
                        Text("No Photo", color = TextGrey, fontFamily = FontFamily.Serif)
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // 2. FORMULIR DALAM KACA (GLASS CARD)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                colors = CardDefaults.cardColors(containerColor = GlassWhite), // Transparan
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(0.dp) // Matikan elevasi bawaan
            ) {
                Column(modifier = Modifier.padding(24.dp)) {

                    // Input URL
                    BeautyInput(
                        value = viewModel.productPhotoUrl,
                        onValueChange = { viewModel.productPhotoUrl = it },
                        label = "Photo Link",
                        icon = Icons.Default.Link
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Input Nama
                    BeautyInput(
                        value = viewModel.productName,
                        onValueChange = { viewModel.productName = it },
                        label = "Product Name",
                        icon = null,
                        placeholder = "Ex: Magical Serum"
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Kategori (Chips)
                    Text("Category", fontWeight = FontWeight.Bold, color = TextMain, fontFamily = FontFamily.Serif)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Skincare", "Makeup", "Bodycare").forEach { cat ->
                            val isSelected = viewModel.productCategory == cat
                            FilterChip(
                                selected = isSelected,
                                onClick = { viewModel.productCategory = cat },
                                label = { Text(cat) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DeepRoseAccent,
                                    selectedLabelColor = Color.White,
                                    containerColor = Color.White,
                                    labelColor = TextGrey
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    borderColor = Color.Transparent,
                                    selectedBorderColor = Color.Transparent,
                                    enabled = true, selected = isSelected
                                ),
                                shape = RoundedCornerShape(50)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Tanggal Expired
                    Text("Expiration Date", fontWeight = FontWeight.Bold, color = TextMain, fontFamily = FontFamily.Serif)
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        onClick = { datePickerDialog.show() },
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().height(56.dp).border(1.dp, MagicPink.copy(0.3f), RoundedCornerShape(16.dp))
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = Date(viewModel.expiryDate).toString().substring(0, 10),
                                color = TextMain,
                                fontWeight = FontWeight.Medium
                            )
                            Icon(Icons.Default.CalendarToday, null, tint = DeepRoseAccent)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // TOMBOL SIMPAN (Gradient & Glowing)
            Button(
                onClick = { viewModel.saveProduct(userId) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .height(56.dp)
                    .shadow(16.dp, RoundedCornerShape(50), spotColor = DeepRoseAccent),
                colors = ButtonDefaults.buttonColors(containerColor = DeepRoseAccent),
                shape = RoundedCornerShape(50),
                enabled = !viewModel.isSaving
            ) {
                if (viewModel.isSaving) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Icon(Icons.Default.Check, null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Save to Vanity", fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
                }
            }

            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}

// Helper Input Cantik
@Composable
fun BeautyInput(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector?,
    placeholder: String = ""
) {
    Column {
        Text(label, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextMain, fontFamily = FontFamily.Serif)
        Spacer(modifier = Modifier.height(8.dp))
        TextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MagicPink.copy(0.3f), RoundedCornerShape(16.dp)),
            placeholder = { Text(placeholder, color = TextGrey.copy(0.5f)) },
            leadingIcon = if (icon != null) { { Icon(icon, null, tint = DeepRoseAccent) } } else null,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                cursorColor = DeepRoseAccent
            ),
            shape = RoundedCornerShape(16.dp),
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
        )
    }
}