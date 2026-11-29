package com.romero.cedicard.data.remote.dto

data class ApiResponseDto<T>(
    val success: Boolean,
    val data: T?,
    val message: String? = null,
    val timestamp: String? = null
)