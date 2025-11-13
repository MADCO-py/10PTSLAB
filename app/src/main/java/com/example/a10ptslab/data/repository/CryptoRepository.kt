package com.example.a10ptslab.data.repository

import android.content.Context
import android.util.Log
import com.example.a10ptslab.data.local.DataStoreManager
import com.example.a10ptslab.data.local.entity.AssetEntity
import com.example.a10ptslab.data.remote.CoinCapApi
import com.example.a10ptslab.data.remote.dto.AssetDto
import com.example.a10ptslab.domain.model.Asset
import com.example.a10ptslab.util.NetworkUtil
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CryptoRepository(context: Context) {

    private val api = CoinCapApi()
    private val dataStore = DataStoreManager(context.applicationContext)
    private val appContext = context.applicationContext

    suspend fun getAssets(): Result<Pair<List<Asset>, String?>> {
        return try {
            // 1) Si NO hay red, intentamos directo desde DataStore
            if (!NetworkUtil.isNetworkAvailable(appContext)) {
                Log.d("CryptoRepository", "Sin red: cargando desde DataStore")
                val localAssets = dataStore.getAssets()
                val lastUpdate = dataStore.getLastUpdateTime()

                if (localAssets != null) {
                    val domainAssets = localAssets.map { assetEntityToDomain(it) }
                    Result.success(domainAssets to lastUpdate)
                } else {
                    Result.failure(
                        Exception("No hay conexión a internet y no hay datos guardados.")
                    )
                }
            } else {
                // 2) Hay red → intentamos online
                Log.d("CryptoRepository", "Con red: llamando a CoinCap API")
                val assets = api.getAssets()
                val domainAssets = assets.map { assetDtoToDomain(it) }
                Result.success(domainAssets to null) // null => data más reciente
            }
        } catch (e: Exception) {
            // 3) Algo explotó (timeout, 5xx, etc.)
            Log.e("CryptoRepository", "Error al obtener assets", e)

            val localAssets = dataStore.getAssets()
            val lastUpdate = dataStore.getLastUpdateTime()

            if (localAssets != null) {
                val domainAssets = localAssets.map { assetEntityToDomain(it) }
                Result.success(domainAssets to lastUpdate)
            } else {
                Result.failure(
                    Exception(
                        "No se pudo obtener la información y no hay datos guardados.\n" +
                                "Detalle: ${e.message ?: e.javaClass.simpleName}"
                    )
                )
            }
        }
    }

    suspend fun getAssetById(id: String): Result<Pair<Asset, String?>> {
        return try {
            if (!NetworkUtil.isNetworkAvailable(appContext)) {
                Log.d("CryptoRepository", "Sin red: detalle desde DataStore")
                val localAssets = dataStore.getAssets()
                val lastUpdate = dataStore.getLastUpdateTime()
                val localAsset = localAssets?.find { it.id == id }

                if (localAsset != null) {
                    Result.success(assetEntityToDomain(localAsset) to lastUpdate)
                } else {
                    Result.failure(
                        Exception("No hay conexión y el asset no está guardado offline.")
                    )
                }
            } else {
                Log.d("CryptoRepository", "Con red: detalle desde API")
                val asset = api.getAssetById(id)
                Result.success(assetDtoToDomain(asset) to null)
            }
        } catch (e: Exception) {
            Log.e("CryptoRepository", "Error al obtener asset por id", e)

            val localAssets = dataStore.getAssets()
            val lastUpdate = dataStore.getLastUpdateTime()
            val localAsset = localAssets?.find { it.id == id }

            if (localAsset != null) {
                Result.success(assetEntityToDomain(localAsset) to lastUpdate)
            } else {
                Result.failure(
                    Exception(
                        "No se pudo obtener información del asset y no hay datos guardados.\n" +
                                "Detalle: ${e.message ?: e.javaClass.simpleName}"
                    )
                )
            }
        }
    }

    suspend fun saveAssetsOffline(assets: List<Asset>) {
        val timestamp = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
            .format(Date())
        val entities = assets.map { assetToEntity(it) }
        dataStore.saveAssets(entities, timestamp)
    }

    // Mappers
    private fun assetDtoToDomain(dto: AssetDto): Asset = Asset(
        id = dto.id,
        rank = dto.rank,
        symbol = dto.symbol,
        name = dto.name,
        supply = dto.supply,
        maxSupply = dto.maxSupply,
        marketCapUsd = dto.marketCapUsd,
        volumeUsd24Hr = dto.volumeUsd24Hr,
        priceUsd = dto.priceUsd,
        changePercent24Hr = dto.changePercent24Hr,
        vwap24Hr = dto.vwap24Hr
    )

    private fun assetEntityToDomain(entity: AssetEntity): Asset = Asset(
        id = entity.id,
        rank = entity.rank,
        symbol = entity.symbol,
        name = entity.name,
        supply = entity.supply,
        maxSupply = entity.maxSupply,
        marketCapUsd = entity.marketCapUsd,
        volumeUsd24Hr = entity.volumeUsd24Hr,
        priceUsd = entity.priceUsd,
        changePercent24Hr = entity.changePercent24Hr,
        vwap24Hr = entity.vwap24Hr
    )

    private fun assetToEntity(asset: Asset): AssetEntity = AssetEntity(
        id = asset.id,
        rank = asset.rank,
        symbol = asset.symbol,
        name = asset.name,
        supply = asset.supply,
        maxSupply = asset.maxSupply,
        marketCapUsd = asset.marketCapUsd,
        volumeUsd24Hr = asset.volumeUsd24Hr,
        priceUsd = asset.priceUsd,
        changePercent24Hr = asset.changePercent24Hr,
        vwap24Hr = asset.vwap24Hr
    )
}
