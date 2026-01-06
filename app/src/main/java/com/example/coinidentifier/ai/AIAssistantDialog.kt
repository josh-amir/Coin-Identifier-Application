package com.example.coinidentifier.ai

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

/**
 * AI Assistant Dialog Component
 *
 * A comprehensive FAQ-based assistant that provides instant answers to user questions
 * about the Sinsilyo coin identification app. Uses keyword matching to deliver
 * relevant responses covering 150+ topics.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AIAssistantDialog(onDismiss: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    var userInput by remember { mutableStateOf("") }
    var chatMessages by remember { mutableStateOf(listOf<ChatMessage>()) }
    val scrollState = rememberScrollState()

    // Comprehensive FAQ responses covering ALL app features
    val faqResponses = AIAssistantResponses.getAllResponses()

    LaunchedEffect(chatMessages.size) {
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.85f),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = cs.surface)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                AIAssistantHeader(onDismiss = onDismiss)

                // Welcome message if empty
                if (chatMessages.isEmpty()) {
                    AIAssistantWelcome(
                        onQuestionClick = { question ->
                            userInput = question
                            // Auto-send the question
                            if (userInput.isNotBlank()) {
                                chatMessages = chatMessages + ChatMessage(userInput, true)
                                val response = getAIResponse(userInput, faqResponses)
                                chatMessages = chatMessages + ChatMessage(response, false)
                                userInput = ""
                            }
                        }
                    )
                } else {
                    // Chat messages
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(scrollState)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        chatMessages.forEach { message ->
                            ChatBubble(message, cs)
                        }
                    }
                }

                // Input area
                AIAssistantInput(
                    userInput = userInput,
                    onInputChange = { userInput = it },
                    onSend = {
                        if (userInput.isNotBlank()) {
                            chatMessages = chatMessages + ChatMessage(userInput, true)
                            val response = getAIResponse(userInput, faqResponses)
                            chatMessages = chatMessages + ChatMessage(response, false)
                            userInput = ""
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun AIAssistantHeader(onDismiss: () -> Unit) {
    val cs = MaterialTheme.colorScheme

    Surface(
        color = cs.primaryContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(cs.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.SmartToy,
                        contentDescription = null,
                        tint = cs.onPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        "Sinsilyo AI Assistant",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = cs.onPrimaryContainer
                    )
                    Text(
                        "Always here to help",
                        fontSize = 12.sp,
                        color = cs.onPrimaryContainer.copy(alpha = 0.7f)
                    )
                }
            }
            IconButton(onClick = onDismiss) {
                Icon(
                    Icons.Filled.Close,
                    contentDescription = "Close",
                    tint = cs.onPrimaryContainer
                )
            }
        }
    }
}

@Composable
private fun ColumnScope.AIAssistantWelcome(onQuestionClick: (String) -> Unit) {
    val cs = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Outlined.SmartToy,
            contentDescription = null,
            tint = cs.primary,
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "Hi! I'm your Sinsilyo AI Assistant",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = cs.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Ask me anything about the app!",
            fontSize = 14.sp,
            color = cs.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Quick questions
        Text(
            "Try asking:",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = cs.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(12.dp))

        listOf(
            "How do I scan a coin?",
            "What guides are available?",
            "How to organize my collection?",
            "Tell me about rare coins",
            "How do I backup my data?",
            "What are commemorative coins?",
            "How does the Explore section work?"
        ).forEach { question ->
            SuggestionChip(
                onClick = { onQuestionClick(question) },
                label = { Text(question, fontSize = 13.sp) },
                modifier = Modifier.padding(vertical = 4.dp),
                icon = {
                    Icon(
                        Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            )
        }
    }
}

@Composable
private fun AIAssistantInput(
    userInput: String,
    onInputChange: (String) -> Unit,
    onSend: () -> Unit
) {
    val cs = MaterialTheme.colorScheme

    Surface(
        color = cs.surfaceVariant.copy(alpha = 0.3f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            OutlinedTextField(
                value = userInput,
                onValueChange = onInputChange,
                modifier = Modifier.weight(1f),
                placeholder = { Text("Ask me anything...") },
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = cs.primary,
                    unfocusedBorderColor = cs.outline.copy(alpha = 0.3f)
                ),
                maxLines = 3
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = onSend,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (userInput.isNotBlank()) cs.primary else cs.surfaceVariant)
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Send",
                    tint = if (userInput.isNotBlank()) cs.onPrimary else cs.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun ChatBubble(message: ChatMessage, cs: ColorScheme) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start
    ) {
        if (!message.isUser) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(cs.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Outlined.SmartToy,
                    contentDescription = null,
                    tint = cs.onPrimaryContainer,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (message.isUser) cs.primary else cs.surfaceVariant
            ),
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (message.isUser) 16.dp else 4.dp,
                bottomEnd = if (message.isUser) 4.dp else 16.dp
            ),
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Text(
                text = message.text,
                modifier = Modifier.padding(12.dp),
                color = if (message.isUser) cs.onPrimary else cs.onSurface,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
        }

        if (message.isUser) {
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(cs.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.Person,
                    contentDescription = null,
                    tint = cs.onPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

/**
 * Data class representing a chat message
 */
data class ChatMessage(val text: String, val isUser: Boolean)

/**
 * Keyword matching function to find appropriate responses
 */
fun getAIResponse(question: String, faqResponses: Map<String, String>): String {
    val lowerQuestion = question.lowercase()

    // Check for keywords
    for ((keyword, response) in faqResponses) {
        if (lowerQuestion.contains(keyword)) {
            return response
        }
    }

    // Default response
    return AIAssistantResponses.getDefaultResponse()
}

