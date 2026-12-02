package com.hfad.tasks

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class EditTaskViewModel(taskId: Long, val dao: TaskDao): ViewModel() {
    val task = dao.get(taskId)
    private val _navigateToList = MutableLiveData<Boolean>(false)
    val navigateToList: LiveData<Boolean>
        get() = _navigateToList

    fun updateTask() {
        viewModelScope.launch {
            task.value?.let {
                dao.update(it)
                _navigateToList.value = true
            }
        }
    }

    fun deleteTask() {
        viewModelScope.launch {
            task.value?.let {
                dao.delete(it)
                _navigateToList.value = true
            }
        }
    }

    fun onNavigatedToList() {
        _navigateToList.value = false
    }
}