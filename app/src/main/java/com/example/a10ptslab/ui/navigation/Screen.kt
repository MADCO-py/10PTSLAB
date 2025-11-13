package com.example.a10ptslab.ui.navigation

sealed class Screen(val route: String) {
    object AssetList : Screen("asset_list")
    object AssetDetail : Screen("asset_detail/{assetId}") {
        fun createRoute(assetId: String) = "asset_detail/$assetId"
    }
}
