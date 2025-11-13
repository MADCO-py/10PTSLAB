package com.example.a10ptslab.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class AssetDetailResponse(
    val data: AssetDto,
    val timestamp: Long
)
