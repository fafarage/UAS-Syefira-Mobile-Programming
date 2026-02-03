package com.app.myvanity.presentation.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.app.myvanity.data.model.Product
import com.app.myvanity.data.model.UserData
import com.app.myvanity.presentation.home.HomeViewModel
import com.app.myvanity.ui.theme.*
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    userData: UserData?,
    viewModel: HomeViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(userData) {
        if (userData != null) viewModel.getProducts(userData.userId)
    }

    val total = state.products.size
    val aman = state.products.count { it.status == "Aman" }

    val urgentList = state.products
        .filter { it.status == "Hampir Expired" || it.status == "Expired" }
        .sortedBy { it.expiryDate }

    // --- BACKGROUND GRADASI PENUH ---
    Box(modifier = Modifier.fillMaxSize().background(AuroraBackgroundBrush)) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                // TopBar Transparan
                TopAppBar(
                    title = {
                        Text(
                            "Skin Health",
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 28.sp,
                            color = TextMain
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // 1. SUMMARY CARD (GLOWING PINK)
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(16.dp, RoundedCornerShape(24.dp), spotColor = DeepRoseAccent),
                        shape = RoundedCornerShape(24.dp),
                        // Gradient Card
                        colors = CardDefaults.cardColors(containerColor = DeepRoseAccent)
                    ) {
                        Column(modifier = Modifier.padding(24.dp)) {
                            Text("Total Collection", color = Color.White.copy(0.8f), fontFamily = FontFamily.Serif)
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text("$total", fontSize = 48.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                Text(" items", fontSize = 16.sp, color = Color.White.copy(0.8f), modifier = Modifier.padding(bottom = 8.dp))
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Progress Bar
                            Text("Safe Condition: ${(if(total>0) aman.toFloat()/total*100 else 0).toInt()}%", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = if (total > 0) aman.toFloat() / total else 0f,
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(10.dp)),
                                color = DotSafe,
                                trackColor = Color.Black.copy(alpha = 0.2f)
                            )
                        }
                    }
                }

                // 2. JUDUL
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Warning, null, tint = TextMain)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Attention Needed",
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            color = TextMain
                        )
                    }
                }

                // 3. LIST ITEM (KARTU PUTIH "MENGAPUNG")
                if (urgentList.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                            Text("Everything is fresh! ✨", fontFamily = FontFamily.Serif, color = TextMain)
                        }
                    }
                } else {
                    items(urgentList) { product ->
                        UrgentItem(product)
                    }
                }

                item { Spacer(modifier = Modifier.height(20.dp)) }
            }
        }
    }
}

@Composable
fun UrgentItem(product: Product) {
    val diff = product.expiryDate - System.currentTimeMillis()
    val days = (diff / (1000 * 60 * 60 * 24)).toInt()
    val isExpired = days < 0

    val statusColor = if(isExpired) StatusExpiredBg else StatusWarningBg
    val statusText = if(isExpired) StatusExpiredText else TextMain

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(20.dp), spotColor = statusColor),
        colors = CardDefaults.cardColors(containerColor = GlassWhite), // Putih Kaca
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon Bulat
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(statusColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if(isExpired) Icons.Default.DeleteForever else Icons.Default.AccessTime,
                    null,
                    tint = statusText
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(product.name, fontWeight = FontWeight.Bold, color = TextMain, fontFamily = FontFamily.Serif)
                Text(
                    if(isExpired) "Expired ${abs(days)} days ago" else "Expires in $days days",
                    color = if(isExpired) StatusExpiredBg else TextMain,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }
    }
}