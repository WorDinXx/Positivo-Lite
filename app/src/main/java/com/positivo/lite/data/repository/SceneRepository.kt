package com.positivo.lite.data.repository

import com.positivo.lite.data.local.AppDatabase
import com.positivo.lite.data.local.dao.SceneDao
import com.positivo.lite.domain.model.Scene
import com.positivo.lite.domain.repository.SceneRepository as SceneRepositoryInterface
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SceneRepository @Inject constructor(
    private val sceneDao: SceneDao,
    private val database: AppDatabase
) : SceneRepositoryInterface {

    override val allScenes: Flow<List<Scene>> = sceneDao.getAll()

    override val customScenes: Flow<List<Scene>> = sceneDao.getCustom()

    override val builtInScenes: Flow<List<Scene>> = sceneDao.getBuiltIn()

    override suspend fun getScene(id: Long): Scene? = withContext(Dispatchers.IO) {
        sceneDao.getById(id)
    }

    override suspend fun insertScene(scene: Scene): Long = withContext(Dispatchers.IO) {
        sceneDao.insert(scene)
    }

    override suspend fun insertScenes(scenes: List<Scene>) = withContext(Dispatchers.IO) {
        sceneDao.insertAll(scenes)
    }

    override suspend fun updateScene(scene: Scene) = withContext(Dispatchers.IO) {
        sceneDao.update(scene)
    }

    override suspend fun deleteScene(id: Long) = withContext(Dispatchers.IO) {
        sceneDao.deleteById(id)
    }

    override suspend fun deleteScene(scene: Scene) = withContext(Dispatchers.IO) {
        sceneDao.delete(scene)
    }

    override suspend fun deleteAllCustomScenes() = withContext(Dispatchers.IO) {
        sceneDao.deleteAllCustom()
    }

    override suspend fun initializeBuiltInScenes() = withContext(Dispatchers.IO) {
        val existing = sceneDao.getBuiltIn().first()
        if (existing.isEmpty()) {
            Scene.getBuiltInScenes().forEach { scene ->
                sceneDao.insert(scene)
            }
        }
    }
}