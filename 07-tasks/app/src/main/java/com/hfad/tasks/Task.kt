package com.hfad.tasks

import io.realm.kotlin.types.RealmObject
import io.realm.kotlin.types.annotations.PrimaryKey

class Task : RealmObject {
    @PrimaryKey
    var taskId: Long = 0L
    var taskName: String = ""
    var taskDone: Boolean = false
}
