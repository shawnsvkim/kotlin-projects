package com.hfad.tasks

data class TaskDto(
    val taskId: Long = 0L,
    val taskName: String = "",
    val taskDone: Boolean = false
) {
    fun toTask(): Task {
        val task = Task()
        task.taskId = this.taskId
        task.taskName = this.taskName
        task.taskDone = this.taskDone
        return task
    }

    companion object {
        fun fromTask(task: Task): TaskDto {
            return TaskDto(
                taskId = task.taskId,
                taskName = task.taskName,
                taskDone = task.taskDone
            )
        }
    }
}
