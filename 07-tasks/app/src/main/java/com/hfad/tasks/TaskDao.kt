package com.hfad.tasks

import androidx.lifecycle.LiveData

interface TaskDao {
    suspend fun insert(task: Task)
    suspend fun update(task: Task)
    suspend fun delete(task: Task)
    fun get(key: Long): LiveData<Task?>
    fun getAll(): LiveData<List<Task>>
}
