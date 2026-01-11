package com.example.bacanow.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val username: String,
    val email: String,
    val password: String, // Note: In a real app, passwords should be hashed!
    val phoneNumber: String? = null,
    val dateOfBirth: String? = null
)