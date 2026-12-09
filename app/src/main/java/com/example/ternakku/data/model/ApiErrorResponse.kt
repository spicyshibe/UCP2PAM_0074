package com.example.ternakku.data.model

data class ApiErrorResponse(
    val success: Boolean? = null,
    val message: String? = null,
    val errors: List<ValidationFieldError>? = null
)

data class ValidationFieldError(
    val msg: String? = null,
    val path: String? = null
)
