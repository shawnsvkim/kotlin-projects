package com.hfad.tasks

data class TaskDto(
    val taskId: Long = 0L,
    val taskName: String = "",
    val taskDone: Boolean = false
) {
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
