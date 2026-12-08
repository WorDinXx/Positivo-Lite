package com.positivo.lite

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class PositivoApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Inicialização lazy de componentes pesados se necessário
    }
}