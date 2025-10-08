package com.example.learningcompose.message.dao;

import androidx.room.Dao;
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query;
import androidx.room.Update

import com.example.learningcompose.message.entities.Message;

@Dao
interface MessageDao {
    @Query("SELECT * FROM messages")
    suspend fun getAll(): MutableList<Message>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: Message)

    @Delete()
    suspend fun deleteMessage(message: Message)
}
