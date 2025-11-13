package com.example.a10ptslab.ui.screens.list

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a10ptslab.data.repository.CryptoRepository
import com.example.a10ptslab.domain.model.Asset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class AssetListUiState {
    object Loading : AssetListUiState()
    data class Success(val assets: List<Asset>, val lastUpdate: String?) : AssetListUiState()
    data class Error(val message: String) : AssetListUiState()
}

class AssetListViewModel(context: Context) : ViewModel() {

    private val repository = CryptoRepository(context)

    private val _uiState = MutableStateFlow<AssetListUiState>(AssetListUiState.Loading)
    val uiState: StateFlow<AssetListUiState> = _uiState.asStateFlow()

    init {
        loadAssets()
    }

    fun loadAssets() {
        viewModelScope.launch {
            _uiState.value = AssetListUiState.Loading

            repository.getAssets().fold(
                onSuccess = { (assets, lastUpdate) ->
                    _uiState.value = AssetListUiState.Success(assets, lastUpdate)
                },
                onFailure = { error ->
                    _uiState.value =
                        AssetListUiState.Error(error.message ?: "Error desconocido")
                }
            )
        }
    }

    fun saveOffline(assets: List<Asset>) {
        viewModelScope.launch {
            repository.saveAssetsOffline(assets)
            loadAssets()
        }
    }
}
