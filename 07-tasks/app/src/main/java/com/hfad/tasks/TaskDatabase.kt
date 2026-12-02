package com.hfad.tasks

import android.content.Context
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import io.realm.kotlin.Realm
import io.realm.kotlin.RealmConfiguration
import io.realm.kotlin.ext.query
import io.realm.kotlin.query.Sort
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class TaskDatabase private constructor() : TaskDao {

    private val realm: Realm
    private var apiService: TaskApiService? = null

    init {
        val config = RealmConfiguration.Builder(schema = setOf(Task::class))
            .name("tasks.realm")
            .schemaVersion(1)
            .build()
        realm = Realm.open(config)

        if (BACKEND_BASE_URL.isNotEmpty()) {
            val retrofit = Retrofit.Builder()
                .baseUrl(BACKEND_BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
            apiService = retrofit.create(TaskApiService::class.java)
            Log.d("TaskDatabase", "REST API initialized with URL: $BACKEND_BASE_URL")
        }
    }

    override suspend fun insert(task: Task) {
        if (task.taskId == 0L) {
            task.taskId = System.currentTimeMillis()
        }

        realm.write {
            copyToRealm(task)
        }

        val service = apiService
        if (service != null) {
            val taskDto = TaskDto.fromTask(task)
            CoroutineScope(Dispatchers.IO).launch {
                runCatching {
                    val response = service.insertTask(taskDto)
                    if (response.isSuccessful) {
                        Log.d("TaskDatabase", "Successfully synced inserted task to MongoDB Atlas: ${task.taskName}")
                    } else {
                        Log.e("TaskDatabase", "Failed to sync inserted task to MongoDB Atlas. Code: ${response.code()}")
                    }
                }.onFailure { ex ->
                    Log.e("TaskDatabase", "Error syncing inserted task: ${ex.message}", ex)
                }
            }
        }
    }

    override suspend fun update(task: Task) {
        realm.write {
            val existing = query<Task>("taskId == $0", task.taskId).first().find()
            if (existing != null) {
                existing.taskName = task.taskName
                existing.taskDone = task.taskDone
            }
        }

        val service = apiService
        if (service != null) {
            val taskDto = TaskDto.fromTask(task)
            CoroutineScope(Dispatchers.IO).launch {
                runCatching {
                    val response = service.updateTask(task.taskId, taskDto)
                    if (response.isSuccessful) {
                        Log.d("TaskDatabase", "Successfully synced updated task to MongoDB Atlas: ${task.taskName}")
                    } else {
                        Log.e("TaskDatabase", "Failed to sync updated task. Code: ${response.code()}")
                    }
                }.onFailure { ex ->
                    Log.e("TaskDatabase", "Error syncing updated task: ${ex.message}", ex)
                }
            }
        }
    }

    override suspend fun delete(task: Task) {
        realm.write {
            val existing = query<Task>("taskId == $0", task.taskId).first().find()
            if (existing != null) {
                findLatest(existing)?.let { delete(it) }
            }
        }

        val service = apiService
        if (service != null) {
            CoroutineScope(Dispatchers.IO).launch {
                runCatching {
                    val response = service.deleteTask(task.taskId)
                    if (response.isSuccessful) {
                        Log.d("TaskDatabase", "Successfully synced deleted task from MongoDB Atlas: ${task.taskId}")
                    } else {
                        Log.e("TaskDatabase", "Failed to sync deleted task. Code: ${response.code()}")
                    }
                }.onFailure { ex ->
                    Log.e("TaskDatabase", "Error syncing deleted task: ${ex.message}", ex)
                }
            }
        }
    }

    override fun get(key: Long): LiveData<Task?> {
        return realm.query<Task>("taskId == $0", key)
            .first()
            .asFlow()
            .map { it.obj }
            .asLiveData()
    }

    override fun getAll(): LiveData<List<Task>> {
        return realm.query<Task>()
            .sort("taskId", Sort.DESCENDING)
            .asFlow()
            .map { it.list.toList() }
            .asLiveData()
    }

    val taskDao: TaskDao
        get() = this

    companion object {
        // Base URL of your deployed cloud REST API backend on Render / Vercel
        const val BACKEND_BASE_URL = ""

        @Volatile
        private var INSTANCE: TaskDatabase? = null

        fun getInstance(context: Context? = null): TaskDatabase {
            synchronized(this) {
                var instance = INSTANCE
                if (instance == null) {
                    instance = TaskDatabase()
                    INSTANCE = instance
                }
                return instance
            }
        }
    }
}
