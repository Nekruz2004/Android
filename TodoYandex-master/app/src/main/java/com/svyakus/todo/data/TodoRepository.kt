package com.svyakus.todo.data

import android.util.Log
import com.svyakus.todo.data.local.dao.TodoDao
import com.svyakus.todo.data.network.TodoApi
import com.svyakus.todo.data.network.TodoItemResponse
import com.svyakus.todo.model.TodoItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TodoRepository @Inject constructor(
    private val todoDao: TodoDao,
    private val api: TodoApi
) {

    private var currentRevision: Int = 0


    val items: Flow<List<TodoItem>> = todoDao.getAllTodosFlow().map { entities ->
        entities.map { it.toDomain() }
    }


    suspend fun fetchFromNetwork() = withContext(Dispatchers.IO) {
        try {
            val response = api.getList()
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                currentRevision = body.revision // Запоминаем ревизию

                val networkItems = body.list

                // Используем мапперы из файла Mappers.kt
                val entities = networkItems.map { dto ->
                    dto.toDomain().toEntity()
                }

                // Перезаписываем данные в БД
                todoDao.clearAll()
                todoDao.saveAll(entities)
                Log.d("Repo", "Data fetched from network and saved to DB")
            } else {
                Log.e("Repo", "Network error: ${response.code()}")
            }
        } catch (e: Exception) {
            Log.e("Repo", "Fetch failed", e)
        }
    }

    suspend fun getById(uid: String): TodoItem? = withContext(Dispatchers.IO) {
        return@withContext todoDao.getTodoById(uid)?.toDomain()
    }


    suspend fun add(item: TodoItem) = withContext(Dispatchers.IO) {
        todoDao.saveTodo(item.toEntity())

        try {
            val requestBody = TodoItemResponse("ok", item.toDto(), currentRevision)
            val response = api.addItem(currentRevision, requestBody)

            if (response.isSuccessful) {
                currentRevision = response.body()?.revision ?: currentRevision
            } else {
                Log.e("Repo", "Add to network failed: ${response.code()}")
            }
        } catch (e: Exception) {
            Log.e("Repo", "Add failed", e)
        }
    }


    suspend fun update(item: TodoItem) = withContext(Dispatchers.IO) {
        todoDao.saveTodo(item.toEntity())

        try {
            val requestBody = TodoItemResponse("ok", item.toDto(), currentRevision)
            val response = api.updateItem(item.uid, currentRevision, requestBody)

            if (response.isSuccessful) {
                currentRevision = response.body()?.revision ?: currentRevision
            }
        } catch (e: Exception) {
            Log.e("Repo", "Update failed", e)
        }
    }


    suspend fun delete(uid: String) = withContext(Dispatchers.IO) {
        todoDao.deleteTodoById(uid)

        try {
            val response = api.deleteItem(uid, currentRevision)
            if (response.isSuccessful) {
                currentRevision = response.body()?.revision ?: currentRevision
            }
        } catch (e: Exception) {
            Log.e("Repo", "Delete failed", e)
        }
    }
}