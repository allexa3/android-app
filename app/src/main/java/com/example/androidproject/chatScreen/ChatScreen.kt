package com.example.androidproject.chatScreen

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import com.example.androidproject.tripsScreen.MoreVertIcon
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.androidproject.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    username: String,
    onNavigateBack: () -> Unit,
    chatViewModel: ChatViewModel = viewModel()
) {
    var inputText by remember { mutableStateOf("") }
    var menuExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        chatViewModel.startAutomatedMessages()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("CalaTour App") },
                actions = {
                    IconButton(onClick = { menuExpanded = true }) {
                        MoreVertIcon()
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Design 1") },
                            onClick = {
                                chatViewModel.setDesign(ChatDesignMode.DESIGN_1)
                                menuExpanded = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Design 2") },
                            onClick = {
                                chatViewModel.setDesign(ChatDesignMode.DESIGN_2)
                                menuExpanded = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Both designs") },
                            onClick = {
                                chatViewModel.setDesign(ChatDesignMode.BOTH_DESIGNS)
                                menuExpanded = false
                            }
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            // Header: Username: Teodor
            Text(
                text = buildAnnotatedString {
                    append("Username: ")
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                        append(username)
                    }
                },
                fontSize = 20.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Input Row + Send Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        chatViewModel.sendUserMessage(username, inputText)
                        inputText = ""
                    }
                ) {
                    Text("Send")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Messages List
            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                items(chatViewModel.messages, key = { it.id }) { message ->
                    val useDesign2 = when (chatViewModel.designMode) {
                        ChatDesignMode.DESIGN_1 -> false
                        ChatDesignMode.DESIGN_2 -> true
                        ChatDesignMode.BOTH_DESIGNS -> !message.isComputer
                    }

                    ChatMessageRow(
                        message = message,
                        useDesign2 = useDesign2,
                        onClick = { chatViewModel.toggleStar(message.id) }
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
private fun ChatMessageRow(
    message: ChatMessage,
    useDesign2: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 10.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            if (!useDesign2) {
                // DESIGN 1: Sender bold -> Message -> Timestamp right-aligned
                Text(
                    text = message.sender,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = message.text,
                    fontSize = 15.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = message.timestamp,
                    fontStyle = FontStyle.Italic,
                    fontSize = 13.sp,
                    modifier = Modifier.align(Alignment.End)
                )
            } else {
                // DESIGN 2: "From <Sender> on <Timestamp>" -> Message
                Text(
                    text = buildAnnotatedString {
                        append("From ")
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                            append(message.sender)
                        }
                        append(" on ")
                        withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                            append(message.timestamp)
                        }
                    },
                    fontSize = 15.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = message.text,
                    fontSize = 15.sp
                )
            }
        }

        // Star icon toggled when message is clicked
        if (message.isStarred) {
            Spacer(modifier = Modifier.width(8.dp))
            Image(
                painter = painterResource(id = R.drawable.star),
                contentDescription = "Starred message",
                modifier = Modifier.size(28.dp)
            )
        }
    }
}