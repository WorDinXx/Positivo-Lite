package com.positivo.lite.presentation.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import com.positivo.lite.domain.model.Device
import com.positivo.lite.domain.model.DeviceType
import com.positivo.lite.domain.model.LightState

@Composable
fun LightControlCard(
    device: Device,
    onPowerClick: () -> Unit,
    onBrightnessChange: (Int) -> Unit,
    onColorTempChange: (Int) -> Unit,
    onColorChange: (Int, Int, Int) -> Unit,
    onNavigate: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state = device.currentState
    val capabilities = device.capabilities
    val isOnline = device.isOnline

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(16.dp),
        onClick = onNavigate
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header com ícone do dispositivo e status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(
                                id = when (device.type) {
                                    DeviceType.LIGHT -> com.positivo.lite.R.drawable.ic_lightbulb
                                    DeviceType.PLUG -> com.positivo.lite.R.drawable.ic_plug
                                    DeviceType.SWITCH -> com.positivo.lite.R.drawable.ic_switch
                                    else -> com.positivo.lite.R.drawable.ic_device
                                }
                            ),
                            contentDescription = device.type.name,
                            tint = if (state.power && isOnline) Color(0xFFFFD600) else Color.Gray,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Column(crossAxisAlignment = Alignment.Start) {
                        Text(
                            text = device.name,
                            fontSize = 18.sp,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                            color = if (isOnline) Color.Black else Color.Gray
                        )
                        Text(
                            text = if (isOnline) "Online" : "Offline",
                            fontSize = 12.sp,
                            color = if (isOnline) Color(0xFF4CAF50) else Color(0xFFF44336)
                        )
                    }
                }

                // Botão power principal
                IconButton(
                    onClick = onPowerClick,
                    enabled = isOnline,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        painter = painterResource(
                            id = if (state.power) com.positivo.lite.R.drawable.ic_power_on else com.positivo.lite.R.drawable.ic_power_off
                        ),
                        contentDescription = if (state.power) "Desligar" else "Ligar",
                        tint = if (state.power) Color(0xFFFFD600) else Color.Gray,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))

            // Controles de brilho (se suportado)
            if (capabilities.supportsBrightness && state.power && isOnline) {
                BrightnessSlider(
                    value = state.brightness,
                    onValueChange = onBrightnessChange,
                    enabled = isOnline
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
            }

            // Controles de temperatura de cor (se suportado)
            if (capabilities.supportsColorTemp && state.power && isOnline) {
                ColorTempSlider(
                    value = state.colorTemp,
                    min = capabilities.minColorTemp,
                    max = capabilities.maxColorTemp,
                    onValueChange = onColorTempChange,
                    enabled = isOnline
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
            }

            // Seletor de cor (se suportado)
            if (capabilities.supportsColor && state.power && isOnline) {
                ColorPicker(
                    hue = state.hue,
                    saturation = state.saturation,
                    value = state.value,
                    onColorChange = onColorChange,
                    enabled = isOnline
                )
            }
        }
    }
}

@Composable
fun BrightnessSlider(
    value: Int,
    onValueChange: (Int) -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    var sliderValue by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(value.toFloat()) }

    androidx.compose.material3.Slider(
        modifier = modifier.fillMaxWidth(),
        value = sliderValue,
        onValueChange = { newValue ->
            sliderValue = newValue
            onValueChange(newValue.roundToInt())
        },
        onValueChangeFinished = {},
        enabled = enabled,
        valueRange = 0f..1000f,
        steps = 100,
        colors = androidx.compose.material3.SliderDefaults.colors(
            thumbColor = Color(0xFFFFD600),
            activeTrackColor = Color(0xFFFFD600),
            inactiveTrackColor = Color.LightGray,
            disabledThumbColor = Color.Gray,
            disabledActiveTrackColor = Color.Gray
        )
    )
}

@Composable
fun ColorTempSlider(
    value: Int,
    min: Int,
    max: Int,
    onValueChange: (Int) -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    var sliderValue by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(value.toFloat()) }

    androidx.compose.material3.Slider(
        modifier = modifier.fillMaxWidth(),
        value = sliderValue,
        onValueChange = { newValue ->
            sliderValue = newValue
            onValueChange(newValue.roundToInt())
        },
        onValueChangeFinished = {},
        enabled = enabled,
        valueRange = min.toFloat()..max.toFloat(),
        steps = 20,
        colors = androidx.compose.material3.SliderDefaults.colors(
            thumbColor = Color(0xFFFF9800),
            activeTrackColor = Color(0xFFFF9800),
            inactiveTrackColor = Color.LightGray,
            disabledThumbColor = Color.Gray,
            disabledActiveTrackColor = Color.Gray
        )
    )
}

@Composable
fun ColorPicker(
    hue: Int,
    saturation: Int,
    value: Int,
    onColorChange: (Int, Int, Int) -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    var currentHue by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(hue) }
    var currentSaturation by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(saturation) }
    var currentValue by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(value) }

    Column(modifier = modifier.fillMaxWidth()) {
        // Hue slider com gradiente
        androidx.compose.material3.Slider(
            modifier = Modifier.fillMaxWidth(),
            value = currentHue.toFloat(),
            onValueChange = { newValue ->
                currentHue = newValue.roundToInt()
                onColorChange(currentHue, currentSaturation, currentValue)
            },
            onValueChangeFinished = {},
            enabled = enabled,
            valueRange = 0f..360f,
            steps = 36,
            colors = androidx.compose.material3.SliderDefaults.colors(
                thumbColor = Color.HSVToColor(floatArrayOf(currentHue.toFloat(), 1f, 1f)),
                activeTrackColor = Color.HSVToColor(floatArrayOf(currentHue.toFloat(), 1f, 1f)),
                inactiveTrackColor = Color.LightGray
            )
        )

        // Saturation slider
        androidx.compose.material3.Slider(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            value = currentSaturation.toFloat() / 1000f,
            onValueChange = { newValue ->
                currentSaturation = (newValue * 1000).roundToInt()
                onColorChange(currentHue, currentSaturation, currentValue)
            },
            onValueChangeFinished = {},
            enabled = enabled,
            valueRange = 0f..1f,
            colors = androidx.compose.material3.SliderDefaults.colors(
                thumbColor = Color.HSVToColor(floatArrayOf(currentHue.toFloat(), 1f, 1f)),
                activeTrackColor = Color.HSVToColor(floatArrayOf(currentHue.toFloat(), 1f, 1f)),
                inactiveTrackColor = Color.LightGray
            )
        )

        // Value/Brightness slider
        androidx.compose.material3.Slider(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            value = currentValue.toFloat() / 1000f,
            onValueChange = { newValue ->
                currentValue = (newValue * 1000).roundToInt()
                onColorChange(currentHue, currentSaturation, currentValue)
            },
            onValueChangeFinished = {},
            enabled = enabled,
            valueRange = 0f..1f,
            colors = androidx.compose.material3.SliderDefaults.colors(
                thumbColor = Color.HSVToColor(floatArrayOf(currentHue.toFloat(), currentSaturation / 1000f, 1f)),
                activeTrackColor = Color.HSVToColor(floatArrayOf(currentHue.toFloat(), currentSaturation / 1000f, 1f)),
                inactiveTrackColor = Color.LightGray
            )
        )

        // Preview da cor
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .padding(top = 8.dp)
                .background(Color.HSVToColor(floatArrayOf(
                    currentHue.toFloat(),
                    currentSaturation / 1000f,
                    currentValue / 1000f
                )))
        )
    }
}