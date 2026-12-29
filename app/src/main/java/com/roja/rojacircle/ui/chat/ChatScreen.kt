package com.roja.rojacircle.ui.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.roja.rojacircle.data.ChatMessage
import com.roja.rojacircle.data.Sender
import com.roja.rojacircle.data.WeatherReport
import com.roja.rojacircle.data.weatherCodeDescription
import com.roja.rojacircle.ui.theme.CircleGradient
import com.roja.rojacircle.ui.theme.RojaCircleTheme
import com.roja.rojacircle.ui.theme.WeatherGradient
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/** One topic chip: label shown, icon, and the message it sends. */
private data class TopicChip(
    val label: String,
    val icon: ImageVector,
    val message: String
)

private val topicChips = listOf(
    TopicChip("Weather", Icons.Filled.WbSunny, "Weather in Greer"),
    TopicChip("Movies", Icons.Filled.Movie, "Suggest a good movie"),
    TopicChip("Traffic", Icons.Filled.DirectionsCar, "How is the traffic?"),
    TopicChip("News", Icons.Filled.Article, "Tell me today's news"),
    TopicChip("Food", Icons.Filled.Restaurant, "What should I cook today?"),
    TopicChip("Music", Icons.Filled.MusicNote, "Suggest music for a happy mood")
)

private val examplePrompts = listOf(
    "🌦️  Weather in New York",
    "🎬  Suggest a good movie",
    "😄  Tell me a joke",
    "📍  Places to visit near me"
)

@Composable
fun ChatScreen(viewModel: ChatViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    ChatContent(
        uiState = uiState,
        onInputChange = viewModel::onInputChange,
        onSend = viewModel::sendMessage,
        onSuggestion = viewModel::sendSuggestion,
        onClear = viewModel::clearChat
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChatContent(
    uiState: ChatUiState,
    onInputChange: (String) -> Unit,
    onSend: () -> Unit,
    onSuggestion: (String) -> Unit,
    onClear: () -> Unit
) {
    val listState = rememberLazyListState()
    val showWelcome = uiState.messages.size <= 1 && !uiState.isAiTyping

    // Keep the newest message (or the typing bubble) in view.
    LaunchedEffect(uiState.messages.size, uiState.isAiTyping) {
        val target = uiState.messages.lastIndex + if (uiState.isAiTyping) 1 else 0
        if (target >= 0 && !showWelcome) listState.animateScrollToItem(target)
    }

    Scaffold(
        topBar = { CircleTopBar(onClear = onClear) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(screenBackground())
                .imePadding()
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (showWelcome) {
                    item(key = "welcome") {
                        WelcomeCard(onExample = onSuggestion)
                    }
                } else {
                    items(uiState.messages, key = { it.id }) { message ->
                        MessageRow(message)
                    }
                }
                if (uiState.isAiTyping) {
                    item(key = "typing") { TypingBubble() }
                }
            }

            TopicChipRow(onSuggestion = onSuggestion)

            MessageInput(
                value = uiState.input,
                onValueChange = onInputChange,
                onSend = onSend,
                sendEnabled = uiState.canSend
            )
        }
    }
}

/** Soft lavender-to-pink backdrop (deep violet in dark theme). */
@Composable
private fun screenBackground(): Brush {
    return if (isSystemInDarkTheme()) {
        Brush.verticalGradient(
            colors = listOf(Color(0xFF1D1530), Color(0xFF171221))
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(Color(0xFFF1EAFF), Color(0xFFFFF2F8))
        )
    }
}

@Composable
private fun CircleTopBar(onClear: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(CircleGradient)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Logo: white circle with the letter R.
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "R",
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "RojaCircle",
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "Weather, films, traffic, news & more",
                    color = Color.White.copy(alpha = 0.88f),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            IconButton(onClick = onClear) {
                Icon(
                    Icons.Filled.Delete,
                    contentDescription = "Clear chat",
                    tint = Color.White
                )
            }
        }
    }
}

@Composable
private fun WelcomeCard(onExample: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(22.dp)
    ) {
        Text(
            text = "Hello! 👋",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "I'm RojaCircle, your friendly chat for everyday " +
                "questions. Weather is live now — try a city name. " +
                "Tap an example or type your own question below.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(16.dp))
        examplePrompts.forEach { example ->
            val message = example.substringAfter("  ").trim()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { onExample(message) }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = example,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun MessageRow(message: ChatMessage) {
    val isUser = message.sender == Sender.USER
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        if (!isUser) {
            Avatar()
            Spacer(Modifier.width(8.dp))
        }
        Column(
            horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
        ) {
            if (message.weather != null) {
                WeatherCard(report = message.weather)
            } else {
                MessageBubble(text = message.text, isUser = isUser)
            }
            Spacer(Modifier.height(3.dp))
            Text(
                text = formatTime(message.timestampMillis),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
                    .copy(alpha = 0.75f),
                modifier = Modifier.padding(horizontal = 6.dp)
            )
        }
    }
}

@Composable
private fun MessageBubble(text: String, isUser: Boolean) {
    val shape = RoundedCornerShape(
        topStart = 20.dp,
        topEnd = 20.dp,
        bottomStart = if (isUser) 20.dp else 6.dp,
        bottomEnd = if (isUser) 6.dp else 20.dp
    )
    Box(
        modifier = Modifier
            .widthIn(max = 300.dp)
            .shadow(3.dp, shape)
            .clip(shape)
            .then(
                if (isUser) {
                    Modifier.background(CircleGradient)
                } else {
                    Modifier
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.outline, shape)
                }
            )
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = if (isUser) Color.White
            else MaterialTheme.colorScheme.onSurface
        )
    }
}

/** Live weather shown as a colourful card inside the chat. */
@Composable
private fun WeatherCard(report: WeatherReport) {
    val place = listOfNotNull(report.placeName, report.region, report.country)
        .joinToString(", ")
    Column(
        modifier = Modifier
            .widthIn(max = 320.dp)
            .shadow(6.dp, RoundedCornerShape(22.dp))
            .clip(RoundedCornerShape(22.dp))
            .background(WeatherGradient)
            .padding(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Filled.WbSunny,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = place,
                color = Color.White,
                style = MaterialTheme.typography.titleMedium
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = "${report.temperatureF.roundToInt()}°F",
                color = Color.White,
                fontSize = 44.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.padding(bottom = 6.dp)) {
                Text(
                    text = weatherCodeDescription(
                        report.weatherCode, report.isDay
                    ).replaceFirstChar { it.uppercase() },
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Feels like ${report.feelsLikeF.roundToInt()}°F",
                    color = Color.White.copy(alpha = 0.88f),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (report.highF != null && report.lowF != null) {
                WeatherDetail(
                    label = "High / Low",
                    value = "${report.highF.roundToInt()}° / " +
                        "${report.lowF.roundToInt()}°"
                )
            }
            if (report.rainChancePercent != null) {
                WeatherDetail(
                    label = "Rain chance",
                    value = "${report.rainChancePercent}%"
                )
            }
            WeatherDetail(label = "Humidity", value = "${report.humidityPercent}%")
            WeatherDetail(
                label = "Wind",
                value = "${report.windMph.roundToInt()} mph"
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = "Live weather from Open-Meteo",
            color = Color.White.copy(alpha = 0.75f),
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun WeatherDetail(label: String, value: String) {
    Column {
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.8f),
            style = MaterialTheme.typography.bodySmall
        )
        Text(
            text = value,
            color = Color.White,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
private fun TypingBubble() {
    Row(verticalAlignment = Alignment.Bottom) {
        Avatar()
        Spacer(Modifier.width(8.dp))
        Row(
            modifier = Modifier
                .shadow(3.dp, RoundedCornerShape(20.dp, 20.dp, 20.dp, 6.dp))
                .clip(RoundedCornerShape(20.dp, 20.dp, 20.dp, 6.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = "RojaCircle is typing…",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun Avatar() {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(CircleGradient),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "R",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopicChipRow(onSuggestion: (String) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(topicChips) { chip ->
            AssistChip(
                onClick = { onSuggestion(chip.message) },
                label = { Text(chip.label) },
                leadingIcon = {
                    Icon(
                        chip.icon,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                },
                colors = AssistChipDefaults.assistChipColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    labelColor = MaterialTheme.colorScheme.onSurface,
                    leadingIconContentColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    }
    Spacer(Modifier.height(8.dp))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MessageInput(
    value: String,
    onValueChange: (String) -> Unit,
    onSend: () -> Unit,
    sendEnabled: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text("Ask anything…") },
            modifier = Modifier
                .weight(1f)
                .shadow(3.dp, RoundedCornerShape(28.dp))
                .clip(RoundedCornerShape(28.dp)),
            shape = RoundedCornerShape(28.dp),
            maxLines = 4,
            colors = TextFieldDefaults.textFieldColors(
                containerColor = MaterialTheme.colorScheme.surface,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent
            )
        )
        Spacer(Modifier.width(10.dp))
        // Round gradient Send button; grey when there is nothing to send.
        Box(
            modifier = Modifier
                .size(52.dp)
                .shadow(4.dp, CircleShape)
                .clip(CircleShape)
                .then(
                    if (sendEnabled) Modifier.background(CircleGradient)
                    else Modifier.background(
                        MaterialTheme.colorScheme.surfaceVariant
                    )
                )
                .clickable(enabled = sendEnabled) { onSend() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Filled.Send,
                contentDescription = "Send message",
                tint = if (sendEnabled) Color.White
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun formatTime(timestampMillis: Long): String =
    SimpleDateFormat("h:mm a", Locale.US).format(Date(timestampMillis))

@Preview(showBackground = true)
@Composable
private fun ChatScreenPreview() {
    RojaCircleTheme {
        ChatContent(
            uiState = ChatUiState(
                messages = listOf(
                    ChatMessage(
                        text = "Weather in Greer",
                        sender = Sender.USER
                    ),
                    ChatMessage(
                        text = "Weather in Greer",
                        sender = Sender.AI,
                        weather = WeatherReport(
                            placeName = "Greer",
                            region = "South Carolina",
                            country = "United States",
                            temperatureF = 48.3,
                            feelsLikeF = 40.8,
                            humidityPercent = 65,
                            windMph = 10.9,
                            weatherCode = 0,
                            isDay = true,
                            highF = 48.7,
                            lowF = 34.9,
                            rainChancePercent = 1
                        )
                    ),
                    ChatMessage(
                        text = "Suggest a good movie",
                        sender = Sender.USER
                    ),
                    ChatMessage(
                        text = "Movie time 🎬 For a feel-good evening, a " +
                            "light comedy is always a safe pick. What " +
                            "kind do you like?",
                        sender = Sender.AI
                    )
                ),
                input = "Weather in New York"
            ),
            onInputChange = {},
            onSend = {},
            onSuggestion = {},
            onClear = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun WelcomePreview() {
    RojaCircleTheme {
        ChatContent(
            uiState = ChatUiState(),
            onInputChange = {},
            onSend = {},
            onSuggestion = {},
            onClear = {}
        )
    }
}
