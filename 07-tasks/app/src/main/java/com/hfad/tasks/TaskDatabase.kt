package com.hfad.tasks

import android.content.Context
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import io.realm.kotlin.Realm
import io.realm.kotlin.RealmConfiguration
import io.realm.kotlin.UpdatePolicy
import io.realm.kotlin.ext.query
import io.realm.kotlin.query.Sort
import kotlinx.coroutines.flow.map

class TaskDatabase private constructor() : TaskDao {

    private val realm: Realm

    init {
        val config = RealmConfiguration.Builder(schema = setOf(Task::class))
            .name("tasks.realm")
            .schemaVersion(1)
            .build()
        realm = Realm.open(config)
        Log.d("TaskDatabase", "MongoDB Realm file location: ${realm.configuration.path}")
    }

    override suspend fun insert(task: Task) {
        if (task.taskId == 0L) {
            task.taskId = System.currentTimeMillis()
        }

        realm.write {
            copyToRealm(task, updatePolicy = UpdatePolicy.ALL)
        }
        Log.d("TaskDatabase", "INSERTED TASK -> ID: ${task.taskId}, Name: '${task.taskName}', Done: ${task.taskDone}")
    }

    override suspend fun update(task: Task) {
        realm.write {
            val existing = query<Task>("taskId == $0", task.taskId).first().find()
            if (existing != null) {
                existing.taskName = task.taskName
                existing.taskDone = task.taskDone
            }
        }
        Log.d("TaskDatabase", "UPDATED TASK -> ID: ${task.taskId}, Name: '${task.taskName}', Done: ${task.taskDone}")
    }

    override suspend fun delete(task: Task) {
        realm.write {
            val existing = query<Task>("taskId == $0", task.taskId).first().find()
            if (existing != null) {
                findLatest(existing)?.let { delete(it) }
            }
        }
        Log.d("TaskDatabase", "DELETED TASK -> ID: ${task.taskId}")
    }

    override fun get(key: Long): LiveData<Task?> {
        return realm.query<Task>("taskId == $0", key)
            .first()
            .asFlow()
            .map {
                Log.d("TaskDatabase", "GET TASK BY ID [$key] -> ${it.obj?.taskName}")
                it.obj
            }
            .asLiveData()
    }

    override fun getAll(): LiveData<List<Task>> {
        return realm.query<Task>()
            .sort("taskId", Sort.DESCENDING)
            .asFlow()
            .map { results ->
                val list = results.list.toList()
                Log.d("TaskDatabase", "GET ALL TASKS (${list.size} total) -> ${list.map { "ID:${it.taskId} '${it.taskName}' (done:${it.taskDone})" }}")
                list
            }
            .asLiveData()
    }

    fun getLocalTasksList(): List<Task> {
        return realm.query<Task>().find().toList()
    }

    val taskDao: TaskDao
        get() = this

    companion object {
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
