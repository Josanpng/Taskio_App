
package com.example.taskio_app.data.model

import java.time.Instant
import java.time.ZoneId

enum class TaskStatus {
    PENDING,
    OVERDUE,
    COMPLETED
}

fun Task.statusAt(
    currentTime: Long,
    zoneId: ZoneId = ZoneId.systemDefault()
): TaskStatus {

    if (isCompleted) {
        return TaskStatus.COMPLETED
    }

    val deadline = dueDate
        ?: return TaskStatus.PENDING

    val today = Instant
        .ofEpochMilli(currentTime)
        .atZone(zoneId)
        .toLocalDate()

    val deadlineDate = Instant
        .ofEpochMilli(deadline)
        .atZone(zoneId)
        .toLocalDate()

    return if (deadlineDate.isBefore(today)) {
        TaskStatus.OVERDUE
    } else {
        TaskStatus.PENDING
    }
}
