package com.positivo.lite.presentation.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import com.positivo.lite.domain.model.LightState
import com.positivo.lite.presentation.ui.components.BrightnessSlider
import com.positivo.lite.presentation.ui.components.ColorPicker
import com.positivo.lite.presentation.ui.components.ColorTempSlider
import com.positivo.lite.presentation.viewmodel.DeviceDetailViewModel
import javax.inject.Inject

@Composable
fun DeviceDetailScreen(
    device: Device,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier,
    viewModel: DeviceDetailViewModel = hiltViewModel()
) {
    viewModel.setDevice(device)

    val state by viewModel.state.observeAsState(initialValue = null)
    val isLoading by viewModel.isLoading.observeAsState(initialValue = false)
    val isOnline by viewModel.isOnline.observeAsState(initialValue = false)
    val error by viewModel.error.observeAsState(initialValue = null)
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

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
                title = { Text(text = device.name, fontSize = 20.sp) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer
                ),
                actions = {
                    IconButton(onClick = { viewModel.refresh() }, enabled = !isLoading) {
                        Icon(
                            imageVector = if (isLoading)
                                androidx.compose.material.icons.Icons.Default.HourglassEmpty
                            else
                                androidx.compose.material.icons.Icons.Default.Refresh,
                            contentDescription = "Atualizar",
                            modifier = androidx.compose.ui.Modifier.padding(16.dp)
                        )
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (isLoading && state == null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Status card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(24.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = if (isOnline) "Online" : "Offline",
                                        fontSize = 18.sp,
                                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                                        color = if (isOnline) Color(0xFF4CAF50) else Color(0xFFF44336)
                                    )
                                    Text(
                                        text = "IP: ${device.ip}",
                                        fontSize = 12.sp,
                                        color = Color.Gray
                                    )
                                }
                                // Power toggle grande
                                IconButton(
                                    onClick = { viewModel.setPower(!(state?.power ?: false)) },
                                    enabled = isOnline,
                                    modifier = Modifier.size(64.dp)
                                ) {
                                    Icon(
                                        painter = androidx.compose.ui.res.painterResource(
                                            id = if (state?.power == true)
                                                com.positivo.lite.R.drawable.ic_power_on
                                            else
                                                com.positivo.lite.R.drawable.ic_power_off
                                        ),
                                        contentDescription = if (state?.power == true) "Desligar" else "Ligar",
                                        tint = if (state?.power == true) Color(0xFFFFD600) else Color.Gray,
                                        modifier = Modifier.size(40.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Controles (apenas se ligado e online)
                    state?.let { lightState ->
                        if (lightState.power && isOnline) {
                            val capabilities = device.capabilities

                            // Brilho
                            if (capabilities.supportsBrightness) {
                                ControlSection(
                                    title = "Brilho",
                                    icon = androidx.compose.material.icons.Icons.Default.BrightnessHigh,
                                    iconColor = Color(0xFFFFD600)
                                ) {
                                    BrightnessSlider(
                                        value = lightState.brightness,
                                        onValueChange = { viewModel.setBrightness(it) },
                                        enabled = isOnline
                                    )
                                }
                            }

                            // Temperatura de cor
                            if (capabilities.supportsColorTemp) {
                                ControlSection(
                                    title = "Temperatura de Cor",
                                    icon = androidx.compose.material.icons.Icons.Default.WbIncandescent,
                                    iconColor = Color(0xFFFF9800)
                                ) {
                                    ColorTempSlider(
                                        value = lightState.colorTemp,
                                        min = capabilities.minColorTemp,
                                        max = capabilities.maxColorTemp,
                                        onValueChange = { viewModel.setColorTemp(it) },
                                        enabled = isOnline
                                    )
                                }
                            }

                            // Cor HSV
                            if (capabilities.supportsColor) {
                                ControlSection(
                                    title = "Cor",
                                    icon = androidx.compose.material.icons.Icons.Default.Palette,
                                    iconColor = Color(0xFFE91E63)
                                ) {
                                    ColorPicker(
                                        hue = lightState.hue,
                                        saturation = lightState.saturation,
                                        value = lightState.value,
                                        onColorChange = { h, s, v -> viewModel.setColor(h, s, v) },
                                        enabled = isOnline
                                    )
                                }
                            }
                        }
                    }

                    // Info do dispositivo
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Informações do Dispositivo", fontSize = 16.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
                            InfoRow("ID", device.id)
                            InfoRow("Tipo", device.type.name)
                            InfoRow("Product Key", device.productKey)
                            InfoRow("IP", device.ip)
                            InfoRow("Última vez visto", formatTimestamp(device.lastSeen))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ControlSection(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(imageVector = icon, contentDescription = "", tint = iconColor, modifier = Modifier.size(24.dp).padding(end = 8.dp))
                Text(text = title, fontSize = 16.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Medium)
            }
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 14.sp, color = Color.Gray)
        Text(text = value, fontSize = 14.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Medium, maxLines = 1, overflow = androidx.compose.ui.text.TextOverflow.Ellipsis)
    }
}

fun formatTimestamp(timestamp: Long): String {
    if (timestamp == 0L) return "Nunca"
    return java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault()).format(java.util.Date(timestamp))
}