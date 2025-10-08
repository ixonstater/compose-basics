package com.example.learningcompose.message.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "messages")
data class Message(
    @PrimaryKey var id: UUID,
    @ColumnInfo(name = "message") var message: String
)