package com.example.learningcompose

import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.learningcompose.message.MessageDTO
import com.example.learningcompose.message.repository.MessageRepository
import com.example.learningcompose.timedisplay.TimeDataClient
import com.example.learningcompose.timedisplay.TimeZones
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.TreeMap
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val _messageRepository: MessageRepository, private val _timeDataClient: TimeDataClient
) : ViewModel() {
    private val _messagesContainer: TreeMap<UUID, MessageDTO> = TreeMap()
    private val _messagesState: MutableStateFlow<List<MessageDTO>> = MutableStateFlow(listOf())
    val messages: StateFlow<List<MessageDTO>> = _messagesState.asStateFlow();

    val isLoading = mutableStateOf(true)

    private val _timeZoneState: MutableStateFlow<TimeZones> =
        MutableStateFlow(TimeZones.AMERICA_CHICAGO)
    val timeZone: StateFlow<TimeZones> = _timeZoneState.asStateFlow()

    init {
        viewModelScope.launch {
            val messages = _messageRepository.loadMessages()
            _messagesContainer.putAll(messages.associateBy { it.id })
            updateState()
            isLoading.value = false
        }
    }

    private fun updateState() {
        _messagesState.value = _messagesContainer.values.toList()
    }

    fun addMessage(msg: MessageDTO) {
        _messagesContainer.put(msg.id, msg)
        viewModelScope.launch(Dispatchers.IO) {
            _messageRepository.createMessage(msg)
        }
        updateState()
    }

    fun deleteMessage(msg: MessageDTO) {
        _messagesContainer.remove(msg.id)
        viewModelScope.launch(Dispatchers.IO) {
            _messageRepository.deleteMessage(msg)
        }
        updateState()
    }

    fun setTimeZone(timeZone: TimeZones) {
        _timeZoneState.value = timeZone
    }

    fun getTimeAndShowToast(context: Context) {
        viewModelScope.launch {
            val timeData = _timeDataClient.getTimeDataJson(timeZone.value)
            Toast.makeText(context, "Got time: ${timeData.datetime}", Toast.LENGTH_LONG).show()
        }
    }
}