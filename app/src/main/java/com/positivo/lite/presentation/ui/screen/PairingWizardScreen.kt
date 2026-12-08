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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.positivo.lite.domain.model.DiscoveredDevice
import com.positivo.lite.presentation.viewmodel.PairingWizardViewModel
import javax.inject.Inject

@Composable
fun PairingWizardScreen(
    discovered: DiscoveredDevice,
    onPairingComplete: (com.positivo.lite.domain.model.Device) -> Unit,
    onCancel: () -> Unit,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier,
    viewModel: PairingWizardViewModel = hiltViewModel()
) {
    viewModel.setDiscoveredDevice(discovered)

    val step by viewModel.step.observeAsState(initialValue = PairingWizardViewModel.PairingStep.SelectMode)
    val ssid by viewModel.ssid.observeAsState(initialValue = "")
    val password by viewModel.password.observeAsState(initialValue = "")
    val apSsid by viewModel.apSsid.observeAsState(initialValue = "")
    val apPassword by viewModel.apPassword.observeAsState(initialValue = "")
    val progress by viewModel.progress.observeAsState(initialValue = "")
    val result by viewModel.result.observeAsState(initialValue = null)
    val error by viewModel.error.observeAsState(initialValue = null)

    var localSsid by remember { mutableStateOf(ssid) }
    var localPassword by remember { mutableStateOf(password) }
    var localApSsid by remember { mutableStateOf(apSsid) }
    var localApPassword by remember { mutableStateOf(apPassword) }
    var selectedMode by remember { mutableStateOf(0) } // 0 = SmartConfig, 1 = AP Mode

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(text = "Parear Dispositivo", fontSize = 20.sp) },
                navigationIcon = {
                    androidx.compose.material3.IconButton(onClick = onCancel) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.Close,
                            contentDescription = "Cancelar",
                            modifier = androidx.compose.ui.Modifier.padding(16.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Info do dispositivo descoberto
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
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
                            Column(crossAxisAlignment = Alignment.Start) {
                                Text(text = discovered.name, fontSize = 18.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                                Text(text = "IP: ${discovered.ip}", fontSize = 14.sp, color = Color.Gray)
                                Text(text = "ID: ${discovered.deviceId}", fontSize = 12.sp, color = Color.Gray)
                            }
                        }
                    }
                }

                when (step) {
                    PairingWizardViewModel.PairingStep.SelectMode -> {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            Text("Escolha o método de pareamento", fontSize = 16.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Medium)

                            // SmartConfig (EZ Mode)
                            PairingModeCard(
                                title = "Modo EZ (SmartConfig)",
                                description = "Mais simples: a lâmpada pisca rápido e recebe as credenciais via broadcast",
                                icon = androidx.compose.material.icons.Icons.Default.FlashOn,
                                isSelected = selectedMode == 0,
                                onClick = { selectedMode = 0 }
                            )

                            // AP Mode
                            PairingModeCard(
                                title = "Modo AP",
                                description = "Conecta no hotspot da lâmpada e envia credenciais via HTTP\n(Requer permissão de alterar WiFi)",
                                icon = androidx.compose.material.icons.Icons.Default.WifiTethering,
                                isSelected = selectedMode == 1,
                                onClick = { selectedMode = 1 },
                                enabled = true
                            )

                            if (selectedMode == 1) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    OutlinedTextField(
                                        value = localApSsid,
                                        onValueChange = { localApSsid = it },
                                        label = { Text("SSID do hotspot") },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = localApPassword,
                                        onValueChange = { localApPassword = it },
                                        label = { Text("Senha do hotspot") },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }

                            Button(
                                onClick = {
                                    if (selectedMode == 0) {
                                        viewModel.startSmartConfig()
                                    } else {
                                        viewModel.startApMode()
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = selectedMode != 0
                            ) {
                                Text("Continuar", fontSize = 16.sp)
                            }
                        }
                    }

                    PairingWizardViewModel.PairingStep.Pairing -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(48.dp))
                            Text(progress, fontSize = 16.sp, textAlign = androidx.compose.ui.text.TextAlign.Center)
                        }
                    }

                    PairingWizardViewModel.PairingStep.Success -> {
                        result?.let { r ->
                            r.device?.let { device ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    Icon(
                                        imageVector = androidx.compose.material.icons.Icons.Default.CheckCircle,
                                        contentDescription = "Sucesso",
                                        tint = Color(0xFF4CAF50),
                                        modifier = Modifier.size(64.dp)
                                    )
                                    Text("Pareamento concluído!", fontSize = 20.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                                    Text("${device.name} foi adicionado com sucesso", fontSize = 16.sp, color = Color.Gray)
                                    Button(onClick = { onPairingComplete(device) }, modifier = Modifier.fillMaxWidth()) {
                                        Text("Finalizar", fontSize = 16.sp)
                                    }
                                }
                            }
                        }
                    }

                    PairingWizardViewModel.PairingStep.Error -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.Default.Error,
                                contentDescription = "Erro",
                                tint = Color(0xFFF44336),
                                modifier = Modifier.size(64.dp)
                            )
                            Text("Falha no pareamento", fontSize = 20.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                            Text(error ?: "Erro desconhecido", fontSize = 16.sp, color = Color.Gray, textAlign = androidx.compose.ui.text.TextAlign.Center)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Button(onClick = { viewModel.reset() }, modifier = Modifier.weight(1f)) {
                                    Text("Tentar Novamente")
                                }
                                Button(onClick = onCancel, modifier = Modifier.weight(1f)) {
                                    Text("Cancelar")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PairingModeCard(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    enabled: Boolean = true,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier
) {
    val colors = androidx.compose.material3.MaterialTheme.colorScheme

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .then(if (enabled) Modifier else Modifier),
        elevation = if (isSelected) CardDefaults.cardElevation(defaultElevation = 4.dp) else CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(12.dp),
        onClick = if (enabled) onClick else null,
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = if (isSelected) colors.primaryContainer else colors.surfaceContainerLow
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = "",
                tint = if (isSelected) colors.primary else colors.onSurfaceVariant,
                modifier = Modifier.size(32.dp).padding(end = 16.dp)
            )
            Column(crossAxisAlignment = Alignment.Start) {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
                    color = if (enabled) colors.onSurface else colors.onSurface.copy(alpha = 0.38f)
                )
                Text(
                    text = description,
                    fontSize = 12.sp,
                    color = if (enabled) colors.onSurfaceVariant else colors.onSurface.copy(alpha = 0.38f)
                )
            }
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.weight(1f))
            if (isSelected) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.CheckCircle,
                    contentDescription = "Selecionado",
                    tint = colors.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}