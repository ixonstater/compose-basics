package com.example.learningcompose.message.repository

import com.example.learningcompose.message.MessageDTO
import com.example.learningcompose.message.dao.MessageDao
import com.example.learningcompose.message.entities.Message
import java.util.stream.Collectors
import javax.inject.Inject


class MessageRepository @Inject constructor(private val messageDao: MessageDao) {

    suspend fun loadMessages(): List<MessageDTO> {
        return messageDao.getAll().stream().map { MessageDTO(it.id, it.message) }
            .collect(Collectors.toList())
    }

    suspend fun createMessage(msg: MessageDTO) {
        messageDao.insertMessage(Message(msg.id, msg.message))
    }

    suspend fun deleteMessage(msg: MessageDTO) {
        messageDao.deleteMessage(Message(msg.id, msg.message))
    }
}