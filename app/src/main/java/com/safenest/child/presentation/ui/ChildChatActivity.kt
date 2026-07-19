package com.safenest.child.presentation.ui

import com.safenest.child.constants.FirebaseConstants
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.google.firebase.firestore.FieldValue
import com.safenest.child.core.firebase.FirebaseManager
import com.safenest.child.core.data.DataStoreManager
import com.safenest.child.ui.components.LiquidGlassWrapper
import com.safenest.child.ui.theme.*
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

@AndroidEntryPoint
class ChildChatActivity : ComponentActivity() {

    @Inject
    lateinit var firebase: FirebaseManager

    @Inject
    lateinit var dataStore: DataStoreManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            SafeNestTheme {
                LiquidGlassWrapper {
                    ChatScreenContent(
                        onBack = { finish() },
                        firebase = firebase,
                        dataStore = dataStore
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreenContent(
    onBack: () -> Unit,
    firebase: FirebaseManager,
    dataStore: DataStoreManager
) {
    var messages by remember { mutableStateOf<List<ChatMessage>>(emptyList()) }
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    // Listen for messages
    LaunchedEffect(Unit) {
        val childId = dataStore.getChildIdSync() ?: return@LaunchedEffect
        firebase.childCollection(childId, FirebaseConstants.Collections.CHAT)
            .orderBy("timestamp")
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                if (snapshot != null) {
                    val newMessages = snapshot.documents.map { doc ->
                        val text = doc.getString("text") ?: ""
                        val senderRole = doc.getString("senderRole") ?: ""
                        val isChild = senderRole == "child"
                        val timestamp = doc.getTimestamp("timestamp")?.toDate()?.time ?: System.currentTimeMillis()
                        ChatMessage(text, isChild, timestamp)
                    }
                    messages = newMessages
                    scope.launch {
                        if (messages.isNotEmpty()) {
                            listState.animateScrollToItem(messages.size - 1)
                        }
                    }
                }
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Family Chat", color = PrimaryText) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = PrimaryText)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = Color.Transparent
                )
            )
        },
        containerColor = Color.Transparent
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(messages) { message ->
                    ChatBubble(message)
                }
            }

            // Input Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Surface)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Type a message...", color = TextMuted) },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = PrimaryText,
                        unfocusedTextColor = PrimaryText
                    ),
                    singleLine = true
                )
                
                IconButton(
                    onClick = {
                        val text = inputText.trim()
                        if (text.isNotEmpty()) {
                            scope.launch {
                                val childId = dataStore.getChildIdSync() ?: return@launch
                                try {
                                    firebase.childCollection(childId, FirebaseConstants.Collections.CHAT).add(
                                        mapOf(
                                            "senderId" to childId,
                                            "senderRole" to "child",
                                            "text" to text,
                                            "type" to "text",
                                            "timestamp" to FieldValue.serverTimestamp()
                                        )
                                    ).await()
                                    
                                    val repo = com.safenest.child.core.firebase.FirebaseRepository(firebase, dataStore)
                                    repo.sendChatNotificationToParent(text)
                                    inputText = ""
                                } catch (e: Exception) {
                                    // Handle error silently or show toast
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Primary)
                ) {
                    Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White)
                }
            }
        }
    }
}

@Composable
fun ChatBubble(message: ChatMessage) {
    val formatter = remember { SimpleDateFormat("h:mm a", Locale.getDefault()) }
    val time = formatter.format(Date(message.timestamp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isChild) Arrangement.End else Arrangement.Start
    ) {
        Column(
            horizontalAlignment = if (message.isChild) Alignment.End else Alignment.Start
        ) {
            Box(
                modifier = Modifier
                    .clip(
                        RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 16.dp,
                            bottomStart = if (message.isChild) 16.dp else 4.dp,
                            bottomEnd = if (message.isChild) 4.dp else 16.dp
                        )
                    )
                    .background(if (message.isChild) Primary else Surface3)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = message.text,
                    color = PrimaryText,
                    fontSize = 15.sp
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = time,
                color = TextMuted,
                fontSize = 11.sp
            )
        }
    }
}

data class ChatMessage(
    val text: String,
    val isChild: Boolean,
    val timestamp: Long
)
