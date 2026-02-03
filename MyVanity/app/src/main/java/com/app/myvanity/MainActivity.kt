package com.app.myvanity

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.app.myvanity.data.model.GoogleAuthUiClient
import com.app.myvanity.presentation.MainScreen
import com.app.myvanity.presentation.add_edit.AddEditScreen
import com.app.myvanity.presentation.sign_in.SignInScreen
import com.app.myvanity.presentation.sign_in.SignInViewModel
import com.app.myvanity.ui.theme.MyVanityTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val googleAuthUiClient by lazy { GoogleAuthUiClient(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyVanityTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    val navController = rememberNavController()
                    // Mengambil User saat ini (bisa null jika belum login)
                    val currentUser = googleAuthUiClient.getSignedInUser()
                    // Tentukan start destination: Kalau user ada -> MainScreen, Kalau tidak -> SignIn
                    val startDest = if (currentUser != null) "main_screen" else "sign_in"

                    NavHost(navController = navController, startDestination = startDest) {

                        // 1. HALAMAN LOGIN
                        composable("sign_in") {
                            val viewModel = viewModel<SignInViewModel>()
                            val state by viewModel.state.collectAsStateWithLifecycle()

                            // Cek State Login Sukses
                            LaunchedEffect(state.isSignInSuccessful) {
                                if (state.isSignInSuccessful) {
                                    Toast.makeText(applicationContext, "Login Berhasil", Toast.LENGTH_SHORT).show()
                                    navController.navigate("main_screen") {
                                        popUpTo("sign_in") { inclusive = true }
                                    }
                                    viewModel.resetState() // WAJIB: Agar tidak looping
                                }
                            }

                            SignInScreen(
                                state = state,
                                onSignInClick = {
                                    lifecycleScope.launch {
                                        val result = googleAuthUiClient.signIn()
                                        viewModel.onSignInResult(result)
                                    }
                                }
                            )
                        }

                        // 2. MAIN SCREEN (Berisi Tab Bar: Home, Dashboard, Profile)
                        composable("main_screen") {
                            // Ambil user lagi untuk memastikan data fresh
                            val user = googleAuthUiClient.getSignedInUser()

                            if (user != null) {
                                MainScreen(
                                    userData = user,
                                    onSignOut = {
                                        lifecycleScope.launch {
                                            googleAuthUiClient.signOut()
                                            Toast.makeText(applicationContext, "Logout Berhasil", Toast.LENGTH_SHORT).show()
                                            navController.navigate("sign_in") {
                                                popUpTo(0) // Hapus semua history backstack
                                            }
                                        }
                                    },
                                    onNavigateToAdd = { navController.navigate("add_edit/new") },
                                    onNavigateToEdit = { id -> navController.navigate("add_edit/$id") }
                                )
                            } else {
                                // Jaga-jaga jika user null (crash prevention), lempar balik ke login
                                LaunchedEffect(Unit) {
                                    navController.navigate("sign_in") { popUpTo(0) }
                                }
                            }
                        }

                        // 3. HALAMAN TAMBAH/EDIT
                        composable(
                            route = "add_edit/{productId}",
                            arguments = listOf(navArgument("productId") { type = NavType.StringType })
                        ) {
                            val user = googleAuthUiClient.getSignedInUser()
                            if (user != null) {
                                AddEditScreen(
                                    userId = user.userId,
                                    onNavigateUp = { navController.navigateUp() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}