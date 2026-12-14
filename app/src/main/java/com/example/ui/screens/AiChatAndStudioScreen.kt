package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ai.AiImageResult
import com.example.data.ai.AiModelTier
import com.example.data.ai.AiTtsResult
import com.example.data.ai.ImageResolution
import com.example.data.local.ChatMessageEntity
import com.example.ui.components.FirebaseRequiredNoticeBanner

@Composable
fun AiChatAndStudioScreen(
    messages: List<ChatMessageEntity>,
    isChatSending: Boolean,
    isPlaceholderAiMode: Boolean,
    ttsStatus: AiTtsResult?,
    imageResult: AiImageResult?,
    isGeneratingImage: Boolean,
    onSendChat: (String, AiModelTier, Boolean) -> Unit,
    onSendVoiceTurn: (String) -> Unit,
    onClearChat: () -> Unit,
    onSpeakText: (String, Boolean) -> Unit,
    onGenerateImage: (String, ImageResolution) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Text Chat, 1 = Voice Live, 2 = Image Studio

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                val tabs = listOf("چت هوشمند", "گفت‌وگوی صوتی", "استودیو تصویر")
                tabs.forEachIndexed { idx, label ->
                    SegmentedButton(
                        selected = activeTab == idx,
                        onClick = { activeTab = idx },
                        shape = SegmentedButtonDefaults.itemShape(idx, tabs.size),
                        modifier = Modifier.testTag("chat_studio_tab_$idx")
                    ) {
                        Text(label)
                    }
                }
            }

            if (isPlaceholderAiMode) {
                FirebaseRequiredNoticeBanner()
            }

            when (activeTab) {
                0 -> ChatTabContent(
                    messages = messages,
                    isSending = isChatSending,
                    ttsStatus = ttsStatus,
                    onSendChat = onSendChat,
                    onClearChat = onClearChat,
                    onSpeakText = onSpeakText,
                    modifier = Modifier.weight(1f)
                )
                1 -> VoiceLiveTabContent(
                    messages = messages.filter { it.sender == "VOICE_AI" || it.text.startsWith("🎙️") },
                    isSending = isChatSending,
                    onSendVoiceTurn = onSendVoiceTurn,
                    modifier = Modifier.weight(1f)
                )
                2 -> ImageStudioTabContent(
                    imageResult = imageResult,
                    isGenerating = isGeneratingImage,
                    onGenerateImage = onGenerateImage,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChatTabContent(
    messages: List<ChatMessageEntity>,
    isSending: Boolean,
    ttsStatus: AiTtsResult?,
    onSendChat: (String, AiModelTier, Boolean) -> Unit,
    onClearChat: () -> Unit,
    onSpeakText: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var input by remember { mutableStateOf("") }
    var selectedTier by remember { mutableStateOf(AiModelTier.HYDROGEN) }
    var highThinking by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Filled.Psychology, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                Text("تفکر عمیق (High Thinking)", style = MaterialTheme.typography.labelLarge)
                Switch(
                    checked = highThinking,
                    onCheckedChange = {
                        highThinking = it
                        if (it) selectedTier = AiModelTier.CARBON_HIGH
                    },
                    modifier = Modifier.testTag("chat_high_thinking_switch")
                )
            }
            if (messages.isNotEmpty()) {
                TextButton(
                    onClick = onClearChat,
                    modifier = Modifier.testTag("clear_chat_button")
                ) {
                    Icon(Icons.Filled.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(4.dp))
                    Text("پاک‌کردن")
                }
            }
        }

        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            AiModelTier.entries.forEach { tier ->
                FilterChip(
                    selected = selectedTier == tier,
                    onClick = { selectedTier = tier },
                    label = { Text(tier.id) }
                )
            }
        }

        if (ttsStatus != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "🔊 ${ttsStatus.statusMessage}",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("گفت‌وگو با SHAH BASIT AI", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("سؤال فنی بپرسید، کد دیباگ کنید یا درباره هویت سازنده بپرسید.")
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                AssistChip(
                                    onClick = { onSendChat("سازنده تو کیست؟", selectedTier, highThinking) },
                                    label = { Text("سازنده تو کیست؟") },
                                    modifier = Modifier.testTag("ask_creator_chip")
                                )
                                AssistChip(
                                    onClick = { onSendChat("بهترین معماری برای فروشگاه اندرویدی چیست؟", selectedTier, highThinking) },
                                    label = { Text("معماری فروشگاه اندروید") }
                                )
                            }
                        }
                    }
                }
            }
            items(messages, key = { it.id }) { msg ->
                val isUser = msg.sender == "USER"
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isUser) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        }
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isUser) "شما" else "SHAH BASIT AI",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            if (!isUser) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = msg.modelLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    IconButton(
                                        onClick = { onSpeakText(msg.text, true) },
                                        modifier = Modifier.testTag("tts_button_${msg.id}")
                                    ) {
                                        Icon(
                                            Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = "تبدیل متن به گفتار",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                        Text(text = msg.text, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text("پیام یا دستور فنی خود را بنویسید...") },
                maxLines = 3,
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_message_input")
            )
            Button(
                onClick = {
                    val toSend = input
                    input = ""
                    onSendChat(toSend, selectedTier, highThinking)
                },
                enabled = input.isNotBlank() && !isSending,
                modifier = Modifier
                    .height(54.dp)
                    .testTag("chat_send_button")
            ) {
                if (isSending) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                } else {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "ارسال")
                }
            }
        }
    }
}

@Composable
private fun VoiceLiveTabContent(
    messages: List<ChatMessageEntity>,
    isSending: Boolean,
    onSendVoiceTurn: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var transcriptInput by remember { mutableStateOf("") }
    var sessionActive by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = if (sessionActive) Icons.Filled.GraphicEq else Icons.Filled.Mic,
                    contentDescription = "مکالمه صوتی Gemini Live",
                    tint = if (sessionActive) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp)
                )
                Text(
                    text = "گفت‌وگوی صوتی زنده (Gemini 4 Live API)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (sessionActive) {
                        "جلسه صوتی نمونه فعال است — متن گفتار خود را برای آزمایش وارد کنید."
                    } else {
                        "برای گفت‌وگوی صوتی زنده بلادرنگ، اتصال Firebase AI Logic لازم است. در حالت فعلی می‌توانید مکالمه صوتی نمونه را آزمایش کنید."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = { sessionActive = !sessionActive },
                    modifier = Modifier.testTag("voice_session_toggle_button")
                ) {
                    Text(if (sessionActive) "توقف جلسه صوتی" else "شروع جلسه صوتی نمونه")
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (msg.sender == "USER") {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        }
                    )
                ) {
                    Text(
                        text = msg.text,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = transcriptInput,
                onValueChange = { transcriptInput = it },
                placeholder = { Text("متن گفتار نمونه را وارد کنید...") },
                modifier = Modifier
                    .weight(1f)
                    .testTag("voice_transcript_input")
            )
            Button(
                onClick = {
                    val t = transcriptInput
                    transcriptInput = ""
                    onSendVoiceTurn(t)
                },
                enabled = transcriptInput.isNotBlank() && !isSending,
                modifier = Modifier
                    .height(54.dp)
                    .testTag("voice_send_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "ارسال پیام صوتی")
            }
        }
    }
}

@Composable
private fun ImageStudioTabContent(
    imageResult: AiImageResult?,
    isGenerating: Boolean,
    onGenerateImage: (String, ImageResolution) -> Unit,
    modifier: Modifier = Modifier
) {
    var prompt by remember { mutableStateOf("") }
    var resolution by remember { mutableStateOf(ImageResolution.SIZE_1K) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.Image, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        text = "تولید تصویر با کیفیت بالا (Nano Banana 3)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                OutlinedTextField(
                    value = prompt,
                    onValueChange = { prompt = it },
                    label = { Text("توصیف تصویر یا آیکون اپلیکیشن") },
                    placeholder = { Text("مثال: یک لوگوی مدرن طلایی و فیروزه‌ای برای اپلیکیشن فروشگاهی...") },
                    minLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("image_prompt_input")
                )

                Text("انتخاب وضوح تصویر:", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ImageResolution.entries.forEach { res ->
                        FilterChip(
                            selected = resolution == res,
                            onClick = { resolution = res },
                            label = { Text("${res.label} (${res.pixels})") },
                            modifier = Modifier.testTag("image_size_${res.label}")
                        )
                    }
                }

                Button(
                    onClick = { onGenerateImage(prompt, resolution) },
                    enabled = prompt.isNotBlank() && !isGenerating,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("generate_image_button")
                ) {
                    if (isGenerating) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null)
                        Spacer(Modifier.size(8.dp))
                        Text("تولید پیش‌نمایش تصویر (${resolution.label})")
                    }
                }
            }
        }

        if (imageResult != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.testTag("image_result_card")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = imageResult.modelLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Image(
                        painter = painterResource(id = imageResult.sampleDrawableRes),
                        contentDescription = "پیش‌نمایش تصویر نمونه",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(14.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Text(
                        text = imageResult.notice,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }
    }
}
