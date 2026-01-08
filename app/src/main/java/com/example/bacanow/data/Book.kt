package com.example.bacanow.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "books")
data class Book(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val author: String,
    val description: String,
    val imageResId: Int = 0, // Untuk gambar bawaan aplikasi (Drawable)
    val imageUri: String? = null // BARU: Untuk gambar dari galeri HP
) : Serializable