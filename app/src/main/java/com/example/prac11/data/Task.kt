package com.example.prac11.data

data class Task(
    val id: Long = System.currentTimeMillis(),
    val title: String,
    val isDone: Boolean = false,
    val date: Long? = null
)