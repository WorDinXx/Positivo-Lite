package com.positivo.lite.data.local.prefs

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferencesKeys
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.preferencesKey
import androidx.datastore.preferences.rxjava3.RxPreferenceDataStoreBuilder
import androidx.datastore.rxjava3.RxDataStore
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.positivo.lite.util.CryptoUtil
import io.reactivex.rxjava3.core.Completable
import io.reactivex.rxjava3.core.Flowable
import io.reactivex.rxjava3.core.Single
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppPreferences @Inject constructor(
    private val context: Context
) {
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val encryptedPrefs = EncryptedSharedPreferences.create(
        "encrypted_prefs",
        masterKey,
        context,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    // Chaves para DataStore normal (não sensíveis)
    private val KEY_THEME = preferencesKey<String>("theme")
    private val KEY_LANGUAGE = preferencesKey<String>("language")
    private val KEY_DISCOVERY_INTERVAL = preferencesKey<Long>("discovery_interval")
    private val KEY_AUTO_DISCOVERY = preferencesKey<Boolean>("auto_discovery")
    private val KEY_SHOW_OFFLINE = preferencesKey<Boolean>("show_offline")
    private val KEY_SORT_BY = preferencesKey<String>("sort_by")
    private val KEY_HAPTIC_FEEDBACK = preferencesKey<Boolean>("haptic_feedback")
    private val KEY_ANIMATIONS_ENABLED = preferencesKey<Boolean>("animations_enabled")
    private val KEY_LAST_DISCOVERY = preferencesKey<Long>("last_discovery")
    private val KEY_FIRST_RUN = preferencesKey<Boolean>("first_run")

    // DataStore para prefs não sensíveis
    private val dataStore: RxDataStore<Preferences> = RxPreferenceDataStoreBuilder(context, "app_prefs").build()

    // ===== Encrypted SharedPreferences (para dados sensíveis) =====

    fun saveLocalKey(deviceId: String, localKey: String): Completable = Completable.fromAction {
        val encrypted = CryptoUtil.encrypt(localKey)
        encryptedPrefs.edit().putString("local_key_$deviceId", encrypted).apply()
    }

    fun getLocalKey(deviceId: String): String? {
        val encrypted = encryptedPrefs.getString("local_key_$deviceId", null)
        return encrypted?.let { CryptoUtil.decrypt(it) }
    }

    fun deleteLocalKey(deviceId: String): Completable = Completable.fromAction {
        encryptedPrefs.edit().remove("local_key_$deviceId").apply()
    }

    fun saveWifiCredentials(ssid: String, password: String): Completable = Completable.fromAction {
        val encryptedSsid = CryptoUtil.encrypt(ssid)
        val encryptedPass = CryptoUtil.encrypt(password)
        encryptedPrefs.edit()
            .putString("wifi_ssid", encryptedSsid)
            .putString("wifi_password", encryptedPass)
            .apply()
    }

    fun getWifiSsid(): String? {
        val encrypted = encryptedPrefs.getString("wifi_ssid", null)
        return encrypted?.let { CryptoUtil.decrypt(it) }
    }

    fun getWifiPassword(): String? {
        val encrypted = encryptedPrefs.getString("wifi_password", null)
        return encrypted?.let { CryptoUtil.decrypt(it) }
    }

    fun clearWifiCredentials(): Completable = Completable.fromAction {
        encryptedPrefs.edit()
            .remove("wifi_ssid")
            .remove("wifi_password")
            .apply()
    }

    // ===== DataStore (prefs não sensíveis) =====

    val theme: Flowable<String> = dataStore.data.map { it[KEY_THEME] ?: "system" }
    val language: Flowable<String> = dataStore.data.map { it[KEY_LANGUAGE] ?: "pt" }
    val discoveryInterval: Flowable<Long> = dataStore.data.map { it[KEY_DISCOVERY_INTERVAL] ?: 300000L }
    val autoDiscovery: Flowable<Boolean> = dataStore.data.map { it[KEY_AUTO_DISCOVERY] ?: true }
    val showOffline: Flowable<Boolean> = dataStore.data.map { it[KEY_SHOW_OFFLINE] ?: true }
    val sortBy: Flowable<String> = dataStore.data.map { it[KEY_SORT_BY] ?: "name" }
    val hapticFeedback: Flowable<Boolean> = dataStore.data.map { it[KEY_HAPTIC_FEEDBACK] ?: true }
    val animationsEnabled: Flowable<Boolean> = dataStore.data.map { it[KEY_ANIMATIONS_ENABLED] ?: true }
    val lastDiscovery: Flowable<Long> = dataStore.data.map { it[KEY_LAST_DISCOVERY] ?: 0L }
    val firstRun: Flowable<Boolean> = dataStore.data.map { it[KEY_FIRST_RUN] ?: true }

    suspend fun setTheme(value: String) = dataStore.edit { it[KEY_THEME] = value }
    suspend fun setLanguage(value: String) = dataStore.edit { it[KEY_LANGUAGE] = value }
    suspend fun setDiscoveryInterval(value: Long) = dataStore.edit { it[KEY_DISCOVERY_INTERVAL] = value }
    suspend fun setAutoDiscovery(value: Boolean) = dataStore.edit { it[KEY_AUTO_DISCOVERY] = value }
    suspend fun setShowOffline(value: Boolean) = dataStore.edit { it[KEY_SHOW_OFFLINE] = value }
    suspend fun setSortBy(value: String) = dataStore.edit { it[KEY_SORT_BY] = value }
    suspend fun setHapticFeedback(value: Boolean) = dataStore.edit { it[KEY_HAPTIC_FEEDBACK] = value }
    suspend fun setAnimationsEnabled(value: Boolean) = dataStore.edit { it[KEY_ANIMATIONS_ENABLED] = value }
    suspend fun setLastDiscovery(value: Long) = dataStore.edit { it[KEY_LAST_DISCOVERY] = value }
    suspend fun setFirstRun(value: Boolean) = dataStore.edit { it[KEY_FIRST_RUN] = value }

    // RxJava helpers
    fun setThemeRx(value: String): Completable = dataStore.updateDataAsync { it[KEY_THEME] = value }
    fun setLanguageRx(value: String): Completable = dataStore.updateDataAsync { it[KEY_LANGUAGE] = value }
    fun setDiscoveryIntervalRx(value: Long): Completable = dataStore.updateDataAsync { it[KEY_DISCOVERY_INTERVAL] = value }
    fun setAutoDiscoveryRx(value: Boolean): Completable = dataStore.updateDataAsync { it[KEY_AUTO_DISCOVERY] = value }
    fun setShowOfflineRx(value: Boolean): Completable = dataStore.updateDataAsync { it[KEY_SHOW_OFFLINE] = value }
    fun setSortByRx(value: String): Completable = dataStore.updateDataAsync { it[KEY_SORT_BY] = value }
    fun setHapticFeedbackRx(value: Boolean): Completable = dataStore.updateDataAsync { it[KEY_HAPTIC_FEEDBACK] = value }
    fun setAnimationsEnabledRx(value: Boolean): Completable = dataStore.updateDataAsync { it[KEY_ANIMATIONS_ENABLED] = value }
    fun setLastDiscoveryRx(value: Long): Completable = dataStore.updateDataAsync { it[KEY_LAST_DISCOVERY] = value }
    fun setFirstRunRx(value: Boolean): Completable = dataStore.updateDataAsync { it[KEY_FIRST_RUN] = value }
}