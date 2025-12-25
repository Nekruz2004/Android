package com.svyakus.todo.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "todo_items")
data class TodoItemEntity(
    @PrimaryKey
    val id: String,
    val text: String,
    val importance: String,
    val deadline: Long?,
    val isDone: Boolean,
    val color: String? = null,
    val createdAt: Long,
    val changedAt: Long?,
    val lastUpdatedBy: String = "device"
)