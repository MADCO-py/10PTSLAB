package com.example.a10ptslab.ui.screens.detail

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a10ptslab.data.repository.CryptoRepository
import com.example.a10ptslab.domain.model.Asset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class AssetDetailUiState {
    object Loading : AssetDetailUiState()
    data class Success(val asset: Asset, val lastUpdate: String?) : AssetDetailUiState()
    data class Error(val message: String) : AssetDetailUiState()
}

class AssetDetailViewModel(context: Context) : ViewModel() {

    private val repository = CryptoRepository(context)

    private val _uiState = MutableStateFlow<AssetDetailUiState>(AssetDetailUiState.Loading)
    val uiState: StateFlow<AssetDetailUiState> = _uiState.asStateFlow()

    fun loadAsset(assetId: String) {
        viewModelScope.launch {
            _uiState.value = AssetDetailUiState.Loading

            repository.getAssetById(assetId).fold(
                onSuccess = { (asset, lastUpdate) ->
                    _uiState.value = AssetDetailUiState.Success(asset, lastUpdate)
                },
                onFailure = { error ->
                    _uiState.value =
                        AssetDetailUiState.Error(error.message ?: "Error desconocido")
                }
            )
        }
    }
}
