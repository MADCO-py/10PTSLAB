package com.example.a10ptslab.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class AssetsResponse(
    val data: List<AssetDto>,
    val timestamp: Long
)
