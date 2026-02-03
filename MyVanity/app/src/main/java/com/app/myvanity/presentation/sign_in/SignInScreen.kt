package com.app.myvanity.presentation.sign_in

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.app.myvanity.ui.theme.*

@Composable
fun SignInScreen(
    state: SignInState,
    onSignInClick: () -> Unit
) {
    val context = LocalContext.current

    LaunchedEffect(key1 = state.signInError) {
        state.signInError?.let { error ->
            // Anda bisa menambahkan Toast disini jika mau
            // Toast.makeText(context, error, Toast.LENGTH_LONG).show()
        }
    }

    // --- BACKGROUND GRADASI PENUH (LIQUID AURORA) ---
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AuroraBackgroundBrush) // Gradasi Peach-Pink-Ungu
    ) {
        // Dekorasi Bola Blur (Agar background hidup)
        Box(modifier = Modifier
            .size(300.dp)
            .offset(x = (-80).dp, y = (-80).dp)
            .background(Brush.radialGradient(listOf(Color.White.copy(0.4f), Color.Transparent)))
        )
        Box(modifier = Modifier
            .size(400.dp)
            .align(Alignment.BottomEnd)
            .offset(x = 100.dp, y = 100.dp)
            .background(Brush.radialGradient(listOf(MagicPurple.copy(0.5f), Color.Transparent)))
        )

        // --- KONTEN UTAMA ---
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            // 1. LOGO / ICON (Floating Glass)
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .shadow(20.dp, CircleShape, spotColor = DeepRoseAccent)
                    .clip(CircleShape)
                    .background(GlassWhite)
                    .border(1.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Spa,
                    contentDescription = null,
                    tint = DeepRoseAccent,
                    modifier = Modifier.size(48.dp)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // 2. TYPOGRAPHY HEADER
            Text(
                text = "My Vanity",
                fontSize = 42.sp,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Black,
                color = TextMain
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Your digital sanctuary for\nbeauty and care.",
                fontSize = 16.sp,
                fontFamily = FontFamily.Serif,
                color = TextGrey,
                textAlign = TextAlign.Center,
                lineHeight = 24.sp
            )

            Spacer(modifier = Modifier.height(64.dp))

            // 3. TOMBOL LOGIN (CUSTOM GLASS BUTTON)
            Surface(
                onClick = onSignInClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .shadow(12.dp, RoundedCornerShape(50), spotColor = DeepRoseAccent.copy(0.4f)),
                shape = RoundedCornerShape(50),
                color = GlassWhite // Putih Transparan
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    // Simbol G Sederhana
                    Text(
                        text = "G",
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = DeepRoseAccent,
                        fontFamily = FontFamily.Serif
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Text(
                        text = "Sign in with Google",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMain,
                        fontFamily = FontFamily.Serif
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = null,
                        tint = TextGrey
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Footer Text
            Text(
                text = "Start your beauty journey today.",
                fontSize = 12.sp,
                color = TextGrey.copy(alpha = 0.7f),
                fontFamily = FontFamily.Serif,
                fontStyle = FontStyle.Italic
            )
        }
    }
}