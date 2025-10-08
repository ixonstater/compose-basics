package com.example.learningcompose

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import dagger.hilt.android.AndroidEntryPoint
import java.util.UUID

// This is very important, and if you forget it you get a nonsense message that doesn't help at all :(
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppMainScreen()
        }
    }
}

@Composable
fun AppMainScreen(mainViewModel: MainViewModel = viewModel()) {
    val showDialog = rememberSaveable { mutableStateOf(false) }


    Scaffold(floatingActionButton = {
        AnimatedVisibility(visible = !mainViewModel.isLoading.value) { AppFloatingButton(click = { showDialog.value = true })
    }}) { padding -> AppScaffoldContent(showDialog, padding) }
}

@Composable
fun AppScaffoldContent(
    showDialog: MutableState<Boolean>,
    padding: PaddingValues,
    mainViewModel: MainViewModel = viewModel()
) {
    val messages by mainViewModel.messages.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding),
        contentAlignment = Alignment.TopStart
    ) {
        if (mainViewModel.isLoading.value) {
            CircularProgressIndicator()
        } else {
            if (showDialog.value) {
                AddMessageDialog(
                    onDismiss = { showDialog.value = false },
                    onConfirm = { msg: String ->
                        showDialog.value = false
                        mainViewModel.addMessage(MessageDTO(UUID.randomUUID(), msg))
                    })
            }
            Spacer(modifier = Modifier.height(50.dp))
            MessageList(messages) {
                mainViewModel.deleteMessage(it)
            };
        }
    }
}

@Preview(name = "Preview App FAB")
@Composable
fun AppFloatingActionButtonPreview() {
    AppFloatingButton { {} }
}

@Composable
fun AppFloatingButton(click: () -> Unit) {
    FloatingActionButton(
        onClick = click,
    ) { Text("New Msg", modifier = Modifier.padding(horizontal = 4.dp)) }
}

@Composable
fun AddMessageDialog(onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var textInput by rememberSaveable { mutableStateOf("") }

    AlertDialog(onDismissRequest = onDismiss, title = { Text("Enter Text") }, text = {
        TextField(
            value = textInput,
            onValueChange = { textInput = it },
            label = { Text("Your input") })
    }, confirmButton = {
        Button(
            onClick = {
                onConfirm(textInput)
            }) {
            Text("Confirm")
        }
    }, dismissButton = {
        Button(onClick = onDismiss) {
            Text("Cancel")
        }
    })
}

@Preview
@Composable
fun PreviewMessageList() {
    val messages: List<MessageDTO> =
        listOf(
            MessageDTO(UUID.randomUUID(), "test message"),
            MessageDTO(UUID.randomUUID(), "test message"),
            MessageDTO(UUID.randomUUID(), "test message"),
            MessageDTO(UUID.randomUUID(), "test message")
        )
    MessageList(messages) {}
}

@Composable
fun MessageList(messages: List<MessageDTO>, removeMessage: (MessageDTO) -> Unit) {
    val scrollState = rememberScrollState()

    Column(modifier = Modifier.verticalScroll(scrollState)) {
        Spacer(Modifier.height(40.dp))
        messages.forEach { msg: MessageDTO ->
            MessageTile(
                msg, removeMessage
            )
        }
    }
}

@Preview(name = "Preview Message Tile")
@Composable
fun PreviewMessageTile() {
    MessageTile(MessageDTO(UUID.randomUUID(), "Lorem")) {}
}

@Composable
fun MessageTile(message: MessageDTO, remove: (msg: MessageDTO) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp, horizontal = 16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = message.message)
            IconButton(onClick = {
                remove(message)
            }) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Delete Message"
                )
            }
        }
    }
}