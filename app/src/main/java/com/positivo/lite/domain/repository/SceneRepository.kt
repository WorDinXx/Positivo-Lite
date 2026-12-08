package com.positivo.lite.domain.repository

import com.positivo.lite.domain.model.Scene
import kotlinx.coroutines.flow.Flow

interface SceneRepository {
    val allScenes: Flow<List<Scene>>
    val customScenes: Flow<List<Scene>>
    val builtInScenes: Flow<List<Scene>>

    suspend fun getScene(id: Long): Scene?
    suspend fun insertScene(scene: Scene): Long
    suspend fun insertScenes(scenes: List<Scene>)
    suspend fun updateScene(scene: Scene)
    suspend fun deleteScene(id: Long)
    suspend fun deleteScene(scene: Scene)
    suspend fun deleteAllCustomScenes()
    suspend fun initializeBuiltInScenes()
}