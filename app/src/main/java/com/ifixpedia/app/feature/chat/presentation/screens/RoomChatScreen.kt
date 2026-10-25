package com.ifixpedia.app.feature.chat.presentation.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ifixpedia.app.feature.chat.presentation.utils.components.ChatBubble
import com.ifixpedia.app.feature.chat.presentation.utils.components.ChatInputBox
import com.ifixpedia.app.ui.theme.IFixPediaTheme


// Not yet implement realtime chat, just try some components
@Composable
fun RoomChatScreen(
    modifier: Modifier = Modifier.Companion
) {
    // State lokal untuk menyimpan ketikan user
    var textInput by remember { mutableStateOf("") }

    Column(
        modifier = modifier.fillMaxSize()
    ) {
        // TODO: Add Top Bar
        // TODO: Add Scroll Pane
        // TODO: Add Time

        // Area pesan chat (LazyColumn membuat daftar pesan bisa di-scroll)
        LazyColumn(
            modifier = Modifier
                .weight(1f) // Mengambil sisa ruang layar dan mendorong ChatInputBox ke bawah
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            item {
                ChatBubble(
                    message = "Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since 1966, when designers at Letraset and James Mosley, the librarian at St Bride Printing Library in London, took a 1914 Cicero translation and scrambled it to make dummy text for Letraset's Body Type sheets. It has survived not only many decades, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised thanks to these sheets and more recently with desktop publishing software like Aldus PageMaker and Microsoft Word including versions of Lorem Ipsum.",
                    isFromMe = false
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            item {
                ChatBubble(
                    message = "Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since 1966, when designers at Letraset and James Mosley, the librarian at St Bride Printing Library in London, took a 1914 Cicero translation and scrambled it to make dummy text for Letraset's Body Type sheets. It has survived not only many decades, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised thanks to these sheets and more recently with desktop publishing software like Aldus PageMaker and Microsoft Word including versions of Lorem Ipsum.",
                    isFromMe = true
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        // Input Box di bagian paling bawah
        ChatInputBox(
            value = textInput,
            onValueChange = { textInput = it },
            onSendClick = {
                if (textInput.isNotBlank()) {
                    // Logic kirim pesan
                    textInput = "" // Reset input setelah terkirim
                }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewRoomChatScreen() {
    IFixPediaTheme {
        RoomChatScreen()
    }
}