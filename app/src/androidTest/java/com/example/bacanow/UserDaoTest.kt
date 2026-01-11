package com.example.bacanow

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.bacanow.data.AppDatabase
import com.example.bacanow.data.User
import com.example.bacanow.data.UserDao
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class UserDaoTest {

    private lateinit var database: AppDatabase
    private lateinit var userDao: UserDao

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).allowMainThreadQueries().build()
        userDao = database.userDao()
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun registerUser_and_getUserByEmail() = runBlocking {
        // Arrange: Buat user baru
        val newUser = User(username = "testuser", email = "test@example.com", password = "password123")

        // Act: Daftarkan user dan ambil kembali berdasarkan email
        userDao.registerUser(newUser)
        val retrievedUser = userDao.getUserByEmail("test@example.com")

        // Assert: Pastikan user yang diambil kembali sama dengan yang didaftarkan
        assertEquals(newUser.email, retrievedUser?.email)
        assertEquals(newUser.username, retrievedUser?.username)
    }
}