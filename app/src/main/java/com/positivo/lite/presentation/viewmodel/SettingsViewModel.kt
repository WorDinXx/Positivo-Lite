package com.positivo.lite.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.positivo.lite.data.local.prefs.AppPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val appPreferences: AppPreferences
) : ViewModel() {

    // Theme: "light", "dark", "system"
    private val _theme = MutableStateFlow("system")
    val theme: StateFlow<String> = combine(_theme, appPreferences.theme) { _, dt -> dt }
        .onEach { _theme.value = it }
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), "system")

    // Language: "pt", "en", "es"
    private val _language = MutableStateFlow("pt")
    val language: StateFlow<String> = combine(_language, appPreferences.language) { _, dl -> dl }
        .onEach { _language.value = it }
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), "pt")

    // Discovery interval in ms
    private val _discoveryInterval = MutableStateFlow(300000L)
    val discoveryInterval: StateFlow<Long> = combine(_discoveryInterval, appPreferences.discoveryInterval) { _, di -> di }
        .onEach { _discoveryInterval.value = it }
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), 300000L)

    // Auto discovery enabled
    private val _autoDiscovery = MutableStateFlow(true)
    val autoDiscovery: StateFlow<Boolean> = combine(_autoDiscovery, appPreferences.autoDiscovery) { _, ad -> ad }
        .onEach { _autoDiscovery.value = it }
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), true)

    // Show offline devices
    private val _showOffline = MutableStateFlow(true)
    val showOffline: StateFlow<Boolean> = combine(_showOffline, appPreferences.showOffline) { _, so -> so }
        .onEach { _showOffline.value = it }
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), true)

    // Sort by: "name", "type", "status", "last_seen"
    private val _sortBy = MutableStateFlow("name")
    val sortBy: StateFlow<String> = combine(_sortBy, appPreferences.sortBy) { _, sb -> sb }
        .onEach { _sortBy.value = it }
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), "name")

    // Haptic feedback
    private val _hapticFeedback = MutableStateFlow(true)
    val hapticFeedback: StateFlow<Boolean> = combine(_hapticFeedback, appPreferences.hapticFeedback) { _, hf -> hf }
        .onEach { _hapticFeedback.value = it }
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), true)

    // Animations enabled
    private val _animationsEnabled = MutableStateFlow(true)
    val animationsEnabled: StateFlow<Boolean> = combine(_animationsEnabled, appPreferences.animationsEnabled) { _, ae -> ae }
        .onEach { _animationsEnabled.value = it }
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), true)

    // First run
    val firstRun: StateFlow<Boolean> = appPreferences.firstRun
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), true)

    fun setTheme(value: String) {
        _theme.value = value
        viewModelScope.launch { appPreferences.setTheme(value) }
    }

    fun setLanguage(value: String) {
        _language.value = value
        viewModelScope.launch { appPreferences.setLanguage(value) }
    }

    fun setDiscoveryInterval(value: Long) {
        _discoveryInterval.value = value
        viewModelScope.launch { appPreferences.setDiscoveryInterval(value) }
    }

    fun setAutoDiscovery(value: Boolean) {
        _autoDiscovery.value = value
        viewModelScope.launch { appPreferences.setAutoDiscovery(value) }
    }

    fun setShowOffline(value: Boolean) {
        _showOffline.value = value
        viewModelScope.launch { appPreferences.setShowOffline(value) }
    }

    fun setSortBy(value: String) {
        _sortBy.value = value
        viewModelScope.launch { appPreferences.setSortBy(value) }
    }

    fun setHapticFeedback(value: Boolean) {
        _hapticFeedback.value = value
        viewModelScope.launch { appPreferences.setHapticFeedback(value) }
    }

    fun setAnimationsEnabled(value: Boolean) {
        _animationsEnabled.value = value
        viewModelScope.launch { appPreferences.setAnimationsEnabled(value) }
    }

    fun setFirstRunComplete() {
        viewModelScope.launch { appPreferences.setFirstRun(false) }
    }

    // Predefined discovery intervals
    val discoveryIntervalOptions = listOf(
        60000L to "1 minuto",
        300000L to "5 minutos",
        600000L to "10 minutos",
        1800000L to "30 minutos",
        3600000L to "1 hora"
    )

    // Predefined themes
    val themeOptions = listOf(
        "system" to "Sistema",
        "light" to "Claro",
        "dark" to "Escuro"
    )

    // Predefined languages
    val languageOptions = listOf(
        "pt" to "Português",
        "en" to "English",
        "es" to "Español"
    )

    // Predefined sort options
    val sortOptions = listOf(
        "name" to "Nome",
        "type" to "Tipo",
        "status" to "Status",
        "last_seen" to "Visto recentemente"
    )
}