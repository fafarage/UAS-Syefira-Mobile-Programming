package com.app.myvanity.presentation.profile

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.app.myvanity.data.model.UserData
import com.app.myvanity.ui.theme.*

@Composable
fun ProfileScreen(
    userData: UserData?,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current

    // --- BACKGROUND GRADASI PENUH ---
    Box(modifier = Modifier.fillMaxSize().background(AuroraBackgroundBrush)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            // 1. FOTO PROFIL BESAR
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .shadow(20.dp, CircleShape, spotColor = MagicPurple)
                    .clip(CircleShape)
                    .background(GlassWhite)
                    .border(4.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (userData?.profilePictureUrl != null) {
                    AsyncImage(
                        model = userData.profilePictureUrl,
                        contentDescription = "Profile",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Text(
                        userData?.username?.firstOrNull()?.toString() ?: "U",
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepRoseAccent
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Nama & ID
            Text(
                text = userData?.username ?: "Beautiful Soul",
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                color = TextMain
            )
            Text(
                text = "ID: ${userData?.userId?.take(6)?.uppercase() ?: "-"}",
                fontSize = 14.sp,
                color = TextGrey,
                fontFamily = FontFamily.Serif
            )

            Spacer(modifier = Modifier.height(40.dp))

            // 2. MENU OPTIONS (GLASS CARDS)
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                GlassMenuButton(Icons.Default.Person, "Edit Profile") {
                    Toast.makeText(context, "Fitur ini hanya mempercantik halaman :)", Toast.LENGTH_SHORT).show()
                }
                GlassMenuButton(Icons.Default.Notifications, "Notifications") {
                    Toast.makeText(context, "Fitur ini hanya mempercantik halaman :)", Toast.LENGTH_SHORT).show()
                }
                GlassMenuButton(Icons.Default.Call, "Contact Us (WhatsApp)") {
                    try {
                        val number = "6287714391814"
                        val url = "https://wa.me/$number"
                        val intent = Intent(Intent.ACTION_VIEW)
                        intent.data = Uri.parse(url)
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        Toast.makeText(context, "Gagal membuka WhatsApp", Toast.LENGTH_SHORT).show()
                    }
                }
                GlassMenuButton(Icons.Default.Info, "About App") {
                    Toast.makeText(context, "Fitur ini hanya mempercantik halaman :)", Toast.LENGTH_SHORT).show()
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // 3. LOGOUT BUTTON
            Button(
                onClick = onSignOut,
                colors = ButtonDefaults.buttonColors(containerColor = GlassWhite.copy(alpha=0.6f)),
                shape = RoundedCornerShape(50),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Icon(Icons.Default.Logout, null, tint = DeepRoseAccent)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Sign Out", color = DeepRoseAccent, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun GlassMenuButton(icon: ImageVector, title: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .shadow(4.dp, RoundedCornerShape(20.dp), spotColor = MagicPurple.copy(0.2f)),
        shape = RoundedCornerShape(20.dp),
        color = GlassWhite // Putih Transparan
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = DeepRoseAccent)
            Spacer(modifier = Modifier.width(16.dp))
            Text(title, modifier = Modifier.weight(1f), color = TextMain, fontWeight = FontWeight.Medium, fontFamily = FontFamily.Serif)
            Icon(Icons.Default.ArrowForwardIos, null, tint = TextGrey, modifier = Modifier.size(16.dp))
        }
    }
}