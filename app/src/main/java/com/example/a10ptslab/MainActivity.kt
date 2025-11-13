package com.example.a10ptslab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavBackStackEntry
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.a10ptslab.ui.navigation.Screen
import com.example.a10ptslab.ui.screens.detail.AssetDetailScreen
import com.example.a10ptslab.ui.screens.list.AssetListScreen
import com.example.a10ptslab.ui.theme._10PTSLABTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            _10PTSLABTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    CryptoApp()
                }
            }
        }
    }
}

@Composable
fun CryptoApp() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.AssetList.route
    ) {
        composable(Screen.AssetList.route) {
            AssetListScreen(
                onAssetClick = { assetId ->
                    navController.navigate(Screen.AssetDetail.createRoute(assetId))
                }
            )
        }

        composable(Screen.AssetDetail.route) { backStackEntry: NavBackStackEntry ->
            val assetId = backStackEntry.arguments?.getString("assetId") ?: return@composable

            AssetDetailScreen(
                assetId = assetId,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
