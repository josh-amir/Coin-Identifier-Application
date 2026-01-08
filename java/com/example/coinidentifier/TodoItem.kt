package com.example.coinidentifier

// USE THIS import (from kotlinx.serialization):
import kotlinx.serialization.Serializable

@Serializable
data class TodoItem(
    val id: Int,
    val title: String,
    val completed: Boolean
)