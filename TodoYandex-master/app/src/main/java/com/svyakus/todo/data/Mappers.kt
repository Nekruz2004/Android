package com.svyakus.todo.data

import android.graphics.Color
import com.svyakus.todo.data.local.entity.TodoItemEntity
import com.svyakus.todo.data.network.TodoItemDto
import com.svyakus.todo.model.Importance
import com.svyakus.todo.model.TodoItem
import org.threeten.bp.Instant
import org.threeten.bp.LocalDateTime
import org.threeten.bp.ZoneId
import org.threeten.bp.ZoneOffset



fun LocalDateTime?.toEpochMillis(): Long? {
    return this?.toInstant(ZoneOffset.UTC)?.toEpochMilli()
}

fun Long?.toLocalDateTime(): LocalDateTime? {
    return this?.let {
        LocalDateTime.ofInstant(Instant.ofEpochMilli(it), ZoneId.systemDefault())
    }
}



fun TodoItemEntity.toDomain(): TodoItem {
    val importanceEnum = when (this.importance) {
        "low" -> Importance.LOW
        "important", "high" -> Importance.HIGH
        else -> Importance.NORMAL
    }

    val colorInt = try {
        if (this.color != null) Color.parseColor(this.color) else Color.WHITE
    } catch (e: Exception) {
        Color.WHITE
    }

    return TodoItem(
        uid = this.id,
        text = this.text,
        importance = importanceEnum,
        deadline = this.deadline.toLocalDateTime(),
        isDone = this.isDone,
        color = colorInt
    )
}

fun TodoItem.toEntity(): TodoItemEntity {
    val importanceStr = when (this.importance) {
        Importance.LOW -> "low"
        Importance.HIGH -> "important"
        Importance.NORMAL -> "basic"
    }

    val colorStr = String.format("#%06X", (0xFFFFFF and this.color))
    val currentTime = System.currentTimeMillis()

    return TodoItemEntity(
        id = this.uid,
        text = this.text,
        importance = importanceStr,
        deadline = this.deadline.toEpochMillis(),
        isDone = this.isDone,
        color = colorStr,
        createdAt = currentTime,
        changedAt = currentTime,
        lastUpdatedBy = "android_device"
    )
}



fun TodoItemDto.toDomain(): TodoItem {
    return TodoItem(
        uid = id,
        text = text,
        importance = when (importance) {
            "low" -> Importance.LOW
            "important" -> Importance.HIGH
            else -> Importance.NORMAL
        },
        deadline = deadline.toLocalDateTime(),
        isDone = done,
        color = try { android.graphics.Color.parseColor(color) } catch (e: Exception) { android.graphics.Color.WHITE }
    )
}

fun TodoItem.toDto(): TodoItemDto {
    val now = System.currentTimeMillis()
    return TodoItemDto(
        id = uid,
        text = text,
        importance = when (importance) {
            Importance.LOW -> "low"
            Importance.HIGH -> "important"
            Importance.NORMAL -> "basic"
        },
        deadline = deadline.toEpochMillis(),
        done = isDone,
        color = "#FFFFFF",
        createdAt = now,
        changedAt = now,
        lastUpdatedBy = "android_device"
    )
}