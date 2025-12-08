package com.example.cna.domain

import java.util.UUID

data class Alarm(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "",
    val dateTimeMillis: Long = 0L,
    val isActive: Boolean = true
)
