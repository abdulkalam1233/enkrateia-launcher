package com.minimal.launcher.domain

import kotlinx.serialization.Serializable
import java.time.LocalDate

const val MAX_OPEN_TODAY_TASKS = 10
const val TASK_HISTORY_DAYS = 30

@Serializable
data class TodayTask(val text: String, val doneOnEpochDay: Long? = null) {
    val isDone get() = doneOnEpochDay != null
}

@Serializable
data class TodayTasks(
    val items: List<TodayTask> = emptyList(),
    val doneCountsByEpochDay: Map<Long, Int> = emptyMap(),
) {

    fun on(day: LocalDate): TodayTasks {
        val today = day.toEpochDay()
        val (cleared, current) = items.partition { task -> task.doneOnEpochDay.let { it != null && it < today } }
        val counts = cleared.mapNotNull { it.doneOnEpochDay }
            .fold(doneCountsByEpochDay) { acc, doneDay -> acc + (doneDay to (acc[doneDay] ?: 0) + 1) }
            .filterKeys { it > today - TASK_HISTORY_DAYS }
        return copy(items = current, doneCountsByEpochDay = counts)
    }

    fun doneOn(day: LocalDate): Int {
        val epochDay = day.toEpochDay()
        return (doneCountsByEpochDay[epochDay] ?: 0) + items.count { it.doneOnEpochDay == epochDay }
    }

    fun streakUpTo(today: LocalDate): Int {
        val start = if (doneOn(today) > 0) today else today.minusDays(1)
        return generateSequence(start) { it.minusDays(1) }
            .take(TASK_HISTORY_DAYS)
            .takeWhile { doneOn(it) > 0 }
            .count()
    }

    fun canAdd() = items.count { !it.isDone } < MAX_OPEN_TODAY_TASKS

    fun add(text: String): TodayTasks {
        val task = text.trim()
        return if (task.isEmpty() || !canAdd()) this else copy(items = items + TodayTask(task))
    }

    fun edit(index: Int, text: String): TodayTasks {
        val task = text.trim()
        return if (task.isEmpty()) delete(index)
        else copy(items = items.mapIndexed { i, item -> if (i == index) item.copy(text = task) else item })
    }

    fun delete(index: Int) = copy(items = items.filterIndexed { i, _ -> i != index })

    fun toggle(index: Int, day: LocalDate) = copy(
        items = items.mapIndexed { i, task ->
            if (i != index) task else task.copy(doneOnEpochDay = if (task.isDone) null else day.toEpochDay())
        },
    )
}
