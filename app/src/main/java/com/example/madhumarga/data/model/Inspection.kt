package com.example.madhumarga.data.model

data class Inspection(
    val id: String = "",
    val date: String = "",
    val queenSeen: Boolean = false,
    val pestsSeen: Boolean = false,
    val activityLevel: String = "Medium", // "Low" | "Medium" | "High"
    val honeyFlow: Boolean = false
)
