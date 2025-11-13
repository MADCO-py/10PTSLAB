package com.example.a10ptslab.ui.screens.detail

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a10ptslab.domain.model.Asset
import com.example.a10ptslab.ui.screens.list.formatPrice

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssetDetailScreen(
    assetId: String,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val viewModel = remember { AssetDetailViewModel(context) }
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(assetId) {
        viewModel.loadAsset(assetId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle del Asset") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (val state = uiState) {
                is AssetDetailUiState.Loading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                is AssetDetailUiState.Success -> {
                    AssetDetailContent(
                        asset = state.asset,
                        lastUpdate = state.lastUpdate
                    )
                }

                is AssetDetailUiState.Error -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "❌ Error",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = state.message)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.loadAsset(assetId) }) {
                            Text("Reintentar")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AssetDetailContent(asset: Asset, lastUpdate: String?) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.secondaryContainer,
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(
                text = if (lastUpdate != null) {
                    "📊 Viendo data del $lastUpdate"
                } else {
                    "🔴 Viendo data más reciente"
                },
                modifier = Modifier.padding(12.dp),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = asset.name,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = asset.symbol,
                    fontSize = 18.sp,
                    color = Color.Gray
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Precio USD:", fontWeight = FontWeight.Bold)
                    Text(
                        text = "$${formatPrice(asset.priceUsd)}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                val changePercent = asset.changePercent24Hr.toDoubleOrNull() ?: 0.0
                val changeColor = if (changePercent >= 0) Color(0xFF4CAF50) else Color(0xFFF44336)
                val changeSymbol = if (changePercent >= 0) "▲" else "▼"

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Cambio 24h:", fontWeight = FontWeight.Bold)
                    Text(
                        text = "$changeSymbol ${String.format("%.2f", changePercent)}%",
                        fontSize = 18.sp,
                        color = changeColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Información Adicional",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Divider()

                DetailRow("Supply:", formatLargeNumber(asset.supply))
                DetailRow(
                    "Máximo Supply:",
                    asset.maxSupply?.let { formatLargeNumber(it) } ?: "N/A"
                )
                DetailRow("Market Cap:", "$${formatLargeNumber(asset.marketCapUsd)}")
                DetailRow("Volumen 24h:", "$${formatLargeNumber(asset.volumeUsd24Hr)}")
                DetailRow("Rank:", "#${asset.rank}")
            }
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontWeight = FontWeight.Medium)
        Text(text = value, fontWeight = FontWeight.Bold)
    }
}

fun formatLargeNumber(number: String): String {
    val num = number.toDoubleOrNull() ?: return number
    return when {
        num >= 1_000_000_000_000 -> String.format("%.2fT", num / 1_000_000_000_000)
        num >= 1_000_000_000 -> String.format("%.2fB", num / 1_000_000_000)
        num >= 1_000_000 -> String.format("%.2fM", num / 1_000_000)
        num >= 1_000 -> String.format("%,.0f", num)
        else -> String.format("%.2f", num)
    }
}
