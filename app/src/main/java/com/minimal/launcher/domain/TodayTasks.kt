package com.minimal.launcher.domain

import kotlinx.serialization.Serializable
import java.time.LocalDate

const val MAX_OPEN_TODAY_TASKS = 10

@Serializable
data class TodayTask(val text: String, val doneOnEpochDay: Long? = null) {
    val isDone get() = doneOnEpochDay != null
}

@Serializable
data class TodayTasks(val items: List<TodayTask> = emptyList()) {

    fun on(day: LocalDate) = copy(items = items.filter { task -> task.doneOnEpochDay.let { it == null || it >= day.toEpochDay() } })

    fun canAdd() = items.count { !it.isDone } < MAX_OPEN_TODAY_TASKS

    fun add(text: String): TodayTasks {
        val task = text.trim()
        return if (task.isEmpty() || !canAdd()) this else copy(items = items + TodayTask(task))
    }

    fun edit(index: Int, text: String): TodayTasks {
        val task = text.trim()
        return if (task.isEmpty()) copy(items = items.filterIndexed { i, _ -> i != index })
        else copy(items = items.mapIndexed { i, item -> if (i == index) item.copy(text = task) else item })
    }

    fun toggle(index: Int, day: LocalDate) = copy(
        items = items.mapIndexed { i, task ->
            if (i != index) task else task.copy(doneOnEpochDay = if (task.isDone) null else day.toEpochDay())
        },
    )
}
