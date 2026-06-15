package com.usbflasher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.usbflasher.ui.MainViewModel
import com.usbflasher.ui.screens.FlashScreen
import com.usbflasher.ui.screens.HomeScreen
import com.usbflasher.ui.theme.USBFlasherTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            USBFlasherTheme {
                USBFlasherApp()
            }
        }
    }
}

@Composable
fun USBFlasherApp() {
    val navController = rememberNavController()
    val viewModel: MainViewModel = viewModel()

    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(viewModel, navController)
        }
        composable("flash") {
            FlashScreen(viewModel, navController)
        }
    }
}
