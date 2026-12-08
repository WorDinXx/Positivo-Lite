package com.positivo.lite.presentation.ui.screen

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.positivo.lite.domain.model.Device
import com.positivo.lite.domain.model.DiscoveredDevice
import com.positivo.lite.presentation.ui.components.LightControlCard
import com.positivo.lite.presentation.viewmodel.DeviceListViewModel
import com.positivo.lite.presentation.viewmodel.PairingWizardViewModel
import javax.inject.Inject

@Composable
fun DeviceListScreen(
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier,
    viewModel: DeviceListViewModel = hiltViewModel()
) {
    val devices by viewModel.devices.observeAsState(initialValue = emptyList())
    val discoveredDevices by viewModel.discoveredDevices.observeAsState(initialValue = emptyList())
    val isDiscovering by viewModel.isDiscovering.observeAsState(initialValue = false)
    val pairingState by viewModel.pairingState.observeAsState(initialValue = DeviceListViewModel.PairingState.Idle)
    val error by viewModel.error.observeAsState(initialValue = null)
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Mostra snackbar de erro
    androidx.compose.runtime.LaunchedEffect(error) {
        error?.let { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(text = "Positivo Lite", fontSize = 20.sp) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer
                ),
                actions = {
                    IconButton(onClick = { viewModel.scanOnce() }, enabled = !isDiscovering) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.Search,
                            contentDescription = "Escanear",
                            modifier = androidx.compose.ui.Modifier.padding(16.dp)
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { viewModel.startDiscovery() },
                icon = { Icon(imageVector = androidx.compose.material.icons.Icons.Default.Add, contentDescription = "Adicionar") },
                text = { Text("Nova Lâmpada") },
                enabled = !isDiscovering
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Dispositivos pareados
                if (devices.isNotEmpty()) {
                    Text(
                        text = "Meus Dispositivos (${devices.size})",
                        fontSize = 16.sp,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                        modifier = Modifier.padding(16.dp).fillMaxWidth()
                    )
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(devices) { device ->
                            LightControlCard(
                                device = device,
                                onPowerClick = { viewModel.togglePower(device) },
                                onBrightnessChange = { brightness ->
                                    // TODO: Implementar via viewModel
                                },
                                onColorTempChange = { temp ->
                                    // TODO: Implementar via viewModel
                                },
                                onColorChange = { h, s, v ->
                                    // TODO: Implementar via viewModel
                                },
                                onNavigate = {
                                    // TODO: Navegar para DeviceDetailScreen
                                }
                            )
                        }
                    }
                }

                // Dispositivos descobertos (não pareados)
                val unpairedDiscovered = discoveredDevices.filter { discovered ->
                    !devices.any { it.id == discovered.deviceId }
                }

                if (unpairedDiscovered.isNotEmpty()) {
                    Text(
                        text = "Dispositivos Encontrados (${unpairedDiscovered.size})",
                        fontSize = 16.sp,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                        modifier = Modifier.padding(16.dp).fillMaxWidth()
                    )
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(unpairedDiscovered) { discovered ->
                            DiscoveredDeviceCard(
                                discovered = discovered,
                                onPairClick = {
                                    // TODO: Abrir PairingWizardScreen
                                }
                            )
                        }
                    }
                }

                // Estado vazio
                if (devices.isEmpty() && unpairedDiscovered.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.Default.LightbulbOutline,
                                contentDescription = "",
                                modifier = Modifier.size(64.dp),
                                tint = Color.Gray
                            )
                            Text(
                                text = "Nenhum dispositivo encontrado",
                                fontSize = 18.sp,
                                color = Color.Gray
                            )
                            Text(
                                text = "Toque no botão + para descobrir lâmpadas",
                                fontSize = 14.sp,
                                color = Color.Gray
                            )
                            if (!isDiscovering) {
                                Button(onClick = { viewModel.scanOnce() }) {
                                    Text("Escanear Rede")
                                }
                            } else {
                                CircularProgressIndicator()
                            }
                        }
                    }
                }

                // Indicador de descoberta ativa
                if (isDiscovering) {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp))
                            androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
                            Text("Escaneando rede...", fontSize = 14.sp, color = Color.Gray)
                        }
                    }
                }
            }

            // Overlay de pareamento
            when (pairingState) {
                is DeviceListViewModel.PairingState.Pairing -> {
                    PairingOverlay(message = pairingState.message)
                }
                is DeviceListViewModel.PairingState.Success -> {
                    PairingOverlay(message = "Pareamento concluído!", isSuccess = true)
                }
                is DeviceListViewModel.PairingState.Error -> {
                    PairingOverlay(message = pairingState.message, isError = true)
                }
            }
        }
    }
}

@Composable
fun DiscoveredDeviceCard(
    discovered: DiscoveredDevice,
    onPairClick: () -> Unit,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth().padding(16.dp),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 2.dp),
        onClick = onPairClick
    ) {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            androidx.compose.foundation.layout.Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = androidx.compose.ui.res.painterResource(
                            id = when (discovered.type) {
                                com.positivo.lite.domain.model.DeviceType.LIGHT -> com.positivo.lite.R.drawable.ic_lightbulb
                                com.positivo.lite.domain.model.DeviceType.PLUG -> com.positivo.lite.R.drawable.ic_plug
                                com.positivo.lite.domain.model.DeviceType.SWITCH -> com.positivo.lite.R.drawable.ic_switch
                                else -> com.positivo.lite.R.drawable.ic_device
                            }
                        ),
                        contentDescription = discovered.type.name,
                        tint = Color.Gray,
                        modifier = Modifier.size(32.dp)
                    )
                }
                androidx.compose.foundation.layout.Column(crossAxisAlignment = Alignment.Start) {
                    Text(
                        text = discovered.name,
                        fontSize = 16.sp,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Medium
                    )
                    Text(
                        text = "IP: ${discovered.ip} • ID: ${discovered.deviceId.take(12)}...",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }
            Icon(
                imageVector = androidx.compose.material.icons.Icons.Default.ArrowForwardIos,
                contentDescription = "Parear",
                tint = Color.Gray,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
fun PairingOverlay(
    message: String,
    isSuccess: Boolean = false,
    isError: Boolean = false,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier
) {
    Box(
        modifier = modifier.fillMaxSize()
            .background(Color.Black.copy(alpha = 0.5f))
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            androidx.compose.foundation.layout.Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (isSuccess) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.CheckCircle,
                        contentDescription = "Sucesso",
                        tint = Color(0xFF4CAF50),
                        modifier = Modifier.size(48.dp)
                    )
                } else if (isError) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.Error,
                        contentDescription = "Erro",
                        tint = Color(0xFFF44336),
                        modifier = Modifier.size(48.dp)
                    )
                } else {
                    androidx.compose.material3.CircularProgressIndicator(modifier = Modifier.size(48.dp))
                }
                Text(
                    text = message,
                    fontSize = 16.sp,
                    textAlign = androidx.compose.ui.text.TextAlign.Center
                )
            }
        }
    }
}