package com.hfad.tasks

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class EditTaskViewModel(val taskId: Long, val dao: TaskDao) : ViewModel() {

    val task: LiveData<Task?> = dao.get(taskId)

    val taskName = MutableLiveData<String>()
    val taskDone = MutableLiveData<Boolean>()

    private val taskObserver = Observer<Task?> { currentTask ->
        currentTask?.let {
            if (taskName.value == null) {
                taskName.value = it.taskName
            }
            if (taskDone.value == null) {
                taskDone.value = it.taskDone
            }
        }
    }

    init {
        task.observeForever(taskObserver)
    }

    override fun onCleared() {
        super.onCleared()
        task.removeObserver(taskObserver)
    }

    fun updateTask() {
        viewModelScope.launch {
            val currentTask = task.value
            val updatedTask = Task().apply {
                this.taskId = this@EditTaskViewModel.taskId
                this.taskName = this@EditTaskViewModel.taskName.value ?: (currentTask?.taskName ?: "")
                this.taskDone = this@EditTaskViewModel.taskDone.value ?: (currentTask?.taskDone ?: false)
            }
            dao.update(updatedTask)
            _navigateToList.value = true
        }
    }

    fun deleteTask() {
        viewModelScope.launch {
            val currentTask = task.value ?: Task().apply { this.taskId = this@EditTaskViewModel.taskId }
            dao.delete(currentTask)
            _navigateToList.value = true
        }
    }

    private val _navigateToList = MutableLiveData<Boolean>(false)
    val navigateToList: LiveData<Boolean>
        get() = _navigateToList

    fun onNavigatedToList() {
        _navigateToList.value = false
    }
}
