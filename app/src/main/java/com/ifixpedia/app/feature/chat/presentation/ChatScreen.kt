package com.ifixpedia.app.feature.chat.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview


@Preview(showBackground = true)
@Composable
private fun ChatScreenPreview() {
    ChatScreen(
        uiState = ChatViewState(
            messageInput = "Halo!",
            isLoading = false
        ),
        isTechnician = true,
        onMessageChange = {},
        onSendMessage = {},
        onSendPriceOffer = {}
    )
}

@Composable
fun ChatScreen (
    uiState: ChatViewState,
    isTechnician: Boolean,
    onMessageChange: (String) -> Unit,
    onSendMessage: () -> Unit,
    onSendPriceOffer: () -> Unit
) {
    Column {
        // Daftar Pesan


        // Input Pesan
        OutlinedTextField(
            value = uiState.messageInput,
            onValueChange = onMessageChange,
            label = { Text("Ketik pesan ...") }
        )

        Button(onClick = onSendMessage) {
            Text("Kirim")
        }

        if (isTechnician) {
            Button(onClick = onSendPriceOffer) {
                Text("Ajukan harga")
            }
        }
    }
}