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
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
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
import com.positivo.lite.presentation.viewmodel.SettingsViewModel
import javax.inject.Inject

@Composable
fun SettingsScreen(
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val theme by viewModel.theme.observeAsState(initialValue = "system")
    val language by viewModel.language.observeAsState(initialValue = "pt")
    val discoveryInterval by viewModel.discoveryInterval.observeAsState(initialValue = 300000L)
    val autoDiscovery by viewModel.autoDiscovery.observeAsState(initialValue = true)
    val showOffline by viewModel.showOffline.observeAsState(initialValue = true)
    val sortBy by viewModel.sortBy.observeAsState(initialValue = "name")
    val hapticFeedback by viewModel.hapticFeedback.observeAsState(initialValue = true)
    val animationsEnabled by viewModel.animationsEnabled.observeAsState(initialValue = true)
    val firstRun by viewModel.firstRun.observeAsState(initialValue = true)
    val error by viewModel.error.observeAsState(initialValue = null)
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(text = "Configurações", fontSize = 20.sp) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Aparência
            SettingsSection("Aparência") {
                SettingRow(
                    title = "Tema",
                    subtitle = viewModel.themeOptions.first { it.first == theme }.second,
                    trailing = {
                        androidx.compose.material3.MenuAnchor { anchor ->
                            androidx.compose.material3.DropdownMenu(
                                expanded = true, // Simplificado
                                onDismissRequest = {},
                                anchor = anchor
                            ) {
                                viewModel.themeOptions.forEach { (value, label) ->
                                    androidx.compose.material3.DropdownMenuItem(
                                        onClick = { viewModel.setTheme(value) },
                                        text = { Text(label) },
                                        leadingIcon = {
                                            if (value == theme) {
                                                Icon(
                                                    imageVector = androidx.compose.material.icons.Icons.Default.Check,
                                                    contentDescription = "",
                                                    tint = androidx.compose.material3.MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                )

                SettingRow(
                    title = "Idioma",
                    subtitle = viewModel.languageOptions.first { it.first == language }.second,
                    trailing = {
                        // Similar dropdown
                    }
                )
            }

            // Descoberta
            SettingsSection("Descoberta de Dispositivos") {
                SettingRow(
                    title = "Descoberta Automática",
                    subtitle = "Escaneia a rede periodicamente",
                    trailing = {
                        Switch(
                            checked = autoDiscovery,
                            onCheckedChange = { viewModel.setAutoDiscovery(it) }
                        )
                    }
                )

                SettingRow(
                    title = "Intervalo de Escaneamento",
                    subtitle = viewModel.discoveryIntervalOptions.first { it.first == discoveryInterval }.second,
                    trailing = {
                        // Dropdown para intervalo
                    }
                )

                SettingRow(
                    title = "Mostrar Dispositivos Offline",
                    subtitle = "Exibe dispositivos que não respondem",
                    trailing = {
                        Switch(
                            checked = showOffline,
                            onCheckedChange = { viewModel.setShowOffline(it) }
                        )
                    }
                )

                SettingRow(
                    title = "Ordenar por",
                    subtitle = viewModel.sortOptions.first { it.first == sortBy }.second,
                    trailing = {
                        // Dropdown
                    }
                )
            }

            // Interface
            SettingsSection("Interface") {
                SettingRow(
                    title = "Feedback Tátil",
                    subtitle = "Vibração ao interagir com controles",
                    trailing = {
                        Switch(
                            checked = hapticFeedback,
                            onCheckedChange = { viewModel.setHapticFeedback(it) }
                        )
                    }
                )

                SettingRow(
                    title = "Animações",
                    subtitle = "Transições suaves na interface",
                    trailing = {
                        Switch(
                            checked = animationsEnabled,
                            onCheckedChange = { viewModel.setAnimationsEnabled(it) }
                        )
                    }
                )
            }

            // Sobre
            SettingsSection("Sobre") {
                SettingRow(
                    title = "Versão",
                    subtitle = "1.0.0",
                    trailing = {}
                )

                SettingRow(
                    title = "Licenças Open Source",
                    subtitle = "Ver bibliotecas utilizadas",
                    trailing = {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.ArrowForwardIos,
                            contentDescription = "",
                            tint = Color.Gray,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    onClick = { /* TODO: Open licenses */ }
                )

                SettingRow(
                    title = "Privacidade",
                    subtitle = "Política de privacidade",
                    trailing = {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.ArrowForwardIos,
                            contentDescription = "",
                            tint = Color.Gray,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    onClick = { /* TODO: Open privacy */ }
                )
            }

            // Reset
            if (!firstRun) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    colors = CardDefaults.cardColors(containerColor = androidx.compose.material3.MaterialTheme.colorScheme.errorContainer)
                ) {
                    Button(
                        onClick = { /* TODO: Show confirm dialog */ },
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = androidx.compose.material3.MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text("Resetar App (Apagar todos os dados)", color = androidx.compose.material3.MaterialTheme.colorScheme.onError)
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsSection(title: String, content: @Composable () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Text(
            text = title,
            fontSize = 14.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
            color = androidx.compose.material3.MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(8.dp)) {
                content()
            }
        }
    }
}

@Composable
fun SettingRow(
    title: String,
    subtitle: String,
    trailing: @Composable () -> Unit,
    onClick: (() -> Unit)? = null
) {
    val modifier = if (onClick != null) Modifier
        .fillMaxWidth()
        .padding(16.dp)
        .background(androidx.compose.material3.MaterialTheme.colorScheme.surface)
        .clickable(onClick = onClick)
    else Modifier.fillMaxWidth().padding(16.dp)

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(crossAxisAlignment = Alignment.Start) {
            Text(text = title, fontSize = 16.sp)
            Text(text = subtitle, fontSize = 12.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
        }
        trailing()
    }
}