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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.positivo.lite.domain.model.Scene
import com.positivo.lite.presentation.viewmodel.SceneViewModel
import javax.inject.Inject

@Composable
fun SceneScreen(
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier,
    viewModel: SceneViewModel = hiltViewModel()
) {
    val scenes by viewModel.scenes.observeAsState(initialValue = emptyList())
    val customScenes by viewModel.customScenes.observeAsState(initialValue = emptyList())
    val builtInScenes by viewModel.builtInScenes.observeAsState(initialValue = emptyList())
    val isLoading by viewModel.isLoading.observeAsState(initialValue = false)
    val selectedScene by viewModel.selectedScene.observeAsState(initialValue = null)
    val error by viewModel.error.observeAsState(initialValue = null)
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showCreateDialog by remember { mutableStateOf(false) }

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
                title = { Text(text = "Cenas", fontSize = 20.sp) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer
                ),
                actions = {
                    IconButton(onClick = { showCreateDialog = true }) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.Add,
                            contentDescription = "Nova cena",
                            modifier = androidx.compose.ui.Modifier.padding(16.dp)
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showCreateDialog = true },
                icon = { Icon(imageVector = androidx.compose.material.icons.Icons.Default.Add, contentDescription = "Nova cena") },
                text = { Text("Nova Cena") }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (isLoading && scenes.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Cenas personalizadas
                    if (customScenes.isNotEmpty()) {
                        SectionHeader("Minhas Cenas (${customScenes.size})")
                        LazyColumn(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(customScenes) { scene ->
                                SceneCard(
                                    scene = scene,
                                    onClick = { viewModel.selectScene(scene) },
                                    onLongClick = { /* TODO: show edit/delete menu */ },
                                    isBuiltIn = false
                                )
                            }
                        }
                    }

                    // Cenas built-in
                    if (builtInScenes.isNotEmpty()) {
                        SectionHeader("Cenas Pré-definidas (${builtInScenes.size})")
                        LazyColumn(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(builtInScenes) { scene ->
                                SceneCard(
                                    scene = scene,
                                    onClick = { viewModel.selectScene(scene) },
                                    isBuiltIn = true
                                )
                            }
                        }
                    }

                    // Estado vazio
                    if (scenes.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Icon(
                                    imageVector = androidx.compose.material.icons.Icons.Default.PaletteOutline,
                                    contentDescription = "",
                                    modifier = Modifier.size(64.dp),
                                    tint = Color.Gray
                                )
                                Text(
                                    text = "Nenhuma cena criada",
                                    fontSize = 18.sp,
                                    color = Color.Gray
                                )
                                Text(
                                    text = "Crie cenas para controlar múltiplos dispositivos de uma vez",
                                    fontSize = 14.sp,
                                    color = Color.Gray,
                                    textAlign = androidx.compose.ui.text.TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            // Dialog de criar cena
            if (showCreateDialog) {
                CreateSceneDialog(onDismiss = { showCreateDialog = false })
            }
        }
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 16.sp,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
        modifier = Modifier.padding(horizontal = 16.dp, top = 8.dp, bottom = 4.dp).fillMaxWidth()
    )
}

@Composable
fun SceneCard(
    scene: Scene,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    isBuiltIn: Boolean,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier
) {
    val colors = androidx.compose.material3.MaterialTheme.colorScheme

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .then(if (onLongClick != null) Modifier.combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ) else Modifier),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(12.dp),
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = colors.surfaceContainerLow
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Preview da cor da cena
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(scene.color))
            )

            Column(
                modifier = Modifier
                    .padding(start = 16.dp)
                    .weight(1f),
                crossAxisAlignment = Alignment.Start
            ) {
                Row {
                    Text(
                        text = scene.name,
                        fontSize = 16.sp,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Medium
                    )
                    if (isBuiltIn) {
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
                        androidx.compose.material3.Badge(
                            modifier = Modifier.padding(top = 2.dp),
                            backgroundColor = colors.primaryContainer,
                            badgeContent = {
                                Text("Pré-definida", fontSize = 10.sp, color = colors.onPrimaryContainer)
                            }
                        )
                    }
                }
                Text(
                    text = "${scene.devices.size} dispositivo(s)",
                    fontSize = 12.sp,
                    color = colors.onSurfaceVariant
                )
            }

            Icon(
                imageVector = androidx.compose.material.icons.Icons.Default.ArrowForwardIos,
                contentDescription = "",
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
fun CreateSceneDialog(onDismiss: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf(0xFF6750A4) } // Primary color default
    var selectedIcon by remember { mutableStateOf("palette") }

    val colors = androidx.compose.material3.MaterialTheme.colorScheme
    val colorOptions = listOf(
        0xFF6750A4, 0xFF6200EE, 0xFF03DAC6, 0xFF018786,
        0xFF4CAF50, 0xFF2E7D32, 0xFFFF9800, 0xFFF57C00,
        0xFFF44336, 0xFFC62828, 0xFFE91E63, 0xFFAD1457,
        0xFF9C27B0, 0xFF7B1FA2, 0xFF3F51B5, 0xFF303F9F
    )

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nova Cena", fontSize = 20.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                androidx.compose.material3.OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nome da cena") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Text("Cor da cena", fontSize = 14.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Medium)
                LazyRow(
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(colorOptions) { color ->
                        val isSelected = color == selectedColor
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(color))
                                .border(
                                    if (isSelected) androidx.compose.ui.graphics.BorderStroke(2.dp, colors.primary) else androidx.compose.ui.graphics.BorderStroke(1.dp, colors.outline),
                                    RoundedCornerShape(8.dp)
                                )
                                .fillMaxWidth()
                                .clickable { selectedColor = color }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        // TODO: Criar cena via viewModel
                        onDismiss()
                    }
                },
                enabled = name.isNotBlank()
            ) {
                Text("Criar")
            }
        },
        dismissButton = {
            androidx.compose.material3.TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}