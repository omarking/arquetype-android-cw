package com.codeway.core.domain.model

/**
 * Domain model representing a User.
 * This is the single source of truth for user data across the app.
 */
data class User(
    val id: String,
    val name: String,
    val email: String,
    val avatarUrl: String? = null
)
