
package com.example.taskio_app.data.model

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

class TaskStatusTest {

    private val zone = ZoneId.of("America/Bahia")

    private val referenceDate = LocalDate.of(2026, 12, 11)

    private val currentTime = LocalDateTime
        .of(2026, 12, 11, 15, 0)
        .atZone(zone)
        .toInstant()
        .toEpochMilli()

    private fun timestamp(
        date: LocalDate,
        zoneId: ZoneId = zone
    ): Long {
        return date
            .atStartOfDay(zoneId)
            .toInstant()
            .toEpochMilli()
    }

    // ST01 - Tarefa sem vencimento

    @Test
    fun taskWithoutDeadlineIsPending() {

        val task = Task(
            title = "Tarefa sem vencimento"
        )

        assertEquals(
            TaskStatus.PENDING,
            task.statusAt(currentTime, zone)
        )
    }

    // ST02 - Vencimento ontem

    @Test
    fun taskDueYesterdayIsOverdue() {

        val task = Task(
            title = "Tarefa vencida",
            dueDate = timestamp(referenceDate.minusDays(1))
        )

        assertEquals(
            TaskStatus.OVERDUE,
            task.statusAt(currentTime, zone)
        )
    }

    // ST03 - Vencimento hoje

    @Test
    fun taskDueTodayRemainsPending() {

        val task = Task(
            title = "Tarefa de hoje",
            dueDate = timestamp(referenceDate)
        )

        assertEquals(
            TaskStatus.PENDING,
            task.statusAt(currentTime, zone)
        )
    }

    // ST04 - Vencimento amanhã

    @Test
    fun taskDueTomorrowIsPending() {

        val task = Task(
            title = "Tarefa futura",
            dueDate = timestamp(referenceDate.plusDays(1))
        )

        assertEquals(
            TaskStatus.PENDING,
            task.statusAt(currentTime, zone)
        )
    }

    // ST05 - Tarefa concluída sem vencimento

    @Test
    fun completedTaskWithoutDeadlineIsCompleted() {

        val task = Task(
            title = "Tarefa concluída",
            isCompleted = true
        )

        assertEquals(
            TaskStatus.COMPLETED,
            task.statusAt(currentTime, zone)
        )
    }

    // ST06 - Tarefa concluída com prazo vencido

    @Test
    fun completedOverdueTaskRemainsCompleted() {

        val task = Task(
            title = "Tarefa vencida concluída",
            dueDate = timestamp(referenceDate.minusDays(1)),
            isCompleted = true
        )

        assertEquals(
            TaskStatus.COMPLETED,
            task.statusAt(currentTime, zone)
        )
    }

    // ST07 - Reabertura de tarefa vencida

    @Test
    fun reopeningExpiredTaskMakesItOverdue() {

        val task = Task(
            title = "Reabrir tarefa vencida",
            dueDate = timestamp(referenceDate.minusDays(1)),
            isCompleted = true
        )

        val reopenedTask = task.toggleCompletion()

        assertEquals(
            TaskStatus.OVERDUE,
            reopenedTask.statusAt(currentTime, zone)
        )
    }

    // ST08 - Reabertura antes do vencimento

    @Test
    fun reopeningFutureTaskMakesItPending() {

        val task = Task(
            title = "Reabrir tarefa futura",
            dueDate = timestamp(referenceDate.plusDays(1)),
            isCompleted = true
        )

        val reopenedTask = task.toggleCompletion()

        assertEquals(
            TaskStatus.PENDING,
            reopenedTask.statusAt(currentTime, zone)
        )
    }

    // ST09 - Remoção de vencimento

    @Test
    fun removingDeadlineMakesTaskPending() {

        val task = Task(
            title = "Remover vencimento",
            dueDate = timestamp(referenceDate.minusDays(1))
        )

        val updatedTask = task.copy(dueDate = null)

        assertEquals(
            TaskStatus.PENDING,
            updatedTask.statusAt(currentTime, zone)
        )
    }

    // ST10 - Mudança de dia

    @Test
    fun taskBecomesOverdueAtNextLocalMidnight() {

        val task = Task(
            title = "Mudança de dia",
            dueDate = timestamp(referenceDate)
        )

        val nextMidnight = timestamp(
            referenceDate.plusDays(1)
        )

        assertEquals(
            TaskStatus.PENDING,
            task.statusAt(nextMidnight - 1, zone)
        )

        assertEquals(
            TaskStatus.OVERDUE,
            task.statusAt(nextMidnight, zone)
        )
    }

    // ST11 - Classificação em fusos horários diferentes

    @Test
    fun taskStatusRespectsLocalTimeZone() {

        val utcZone = ZoneId.of("UTC")

        val deadline = timestamp(referenceDate, zone)

        val evaluationTime = LocalDateTime
            .of(2026, 12, 11, 22, 30)
            .atZone(zone)
            .toInstant()
            .toEpochMilli()

        val task = Task(
            title = "Teste de fuso horário",
            dueDate = deadline
        )

        assertEquals(
            TaskStatus.PENDING,
            task.statusAt(evaluationTime, zone)
        )

        assertEquals(
            TaskStatus.OVERDUE,
            task.statusAt(evaluationTime, utcZone)
        )
    }

    // ST12 - Consistência dos estados

    @Test
    fun taskStatusesAreMutuallyExclusive() {

        val tasks = listOf(

            Task(
                title = "Sem vencimento"
            ),

            Task(
                title = "Vence hoje",
                dueDate = timestamp(referenceDate)
            ),

            Task(
                title = "Venceu ontem",
                dueDate = timestamp(referenceDate.minusDays(1))
            ),

            Task(
                title = "Concluída",
                isCompleted = true
            ),

            Task(
                title = "Vencida concluída",
                dueDate = timestamp(referenceDate.minusDays(1)),
                isCompleted = true
            ),

            Task(
                title = "Venceu anteriormente",
                dueDate = timestamp(referenceDate.minusDays(5))
            )
        )

        val counts = tasks.groupingBy {
            it.statusAt(currentTime, zone)
        }.eachCount()

        val pending = counts[TaskStatus.PENDING] ?: 0
        val overdue = counts[TaskStatus.OVERDUE] ?: 0
        val completed = counts[TaskStatus.COMPLETED] ?: 0

        assertEquals(2, pending)
        assertEquals(2, overdue)
        assertEquals(2, completed)

        assertEquals(
            tasks.size,
            pending + overdue + completed
        )
    }
}
