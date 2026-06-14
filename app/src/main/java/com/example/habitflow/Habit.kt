package com.example.habitflow

data class Habit(
    val id: String,
    var name: String,
    val completions: MutableList<String> = mutableListOf()
)