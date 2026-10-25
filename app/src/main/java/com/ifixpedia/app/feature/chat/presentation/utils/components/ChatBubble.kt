package com.ifixpedia.app.feature.chat.presentation.utils.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ifixpedia.app.ui.theme.IFixPediaTheme
import com.ifixpedia.app.ui.theme.SuperlightOrange
import com.ifixpedia.app.ui.theme.White
import org.intellij.lang.annotations.JdkConstants

@Composable
fun ChatBubble (
    message: String,
    isFromMe: Boolean,
    modifier: Modifier = Modifier
) {
    val bubbleShape = if (isFromMe) {
        RoundedCornerShape(
            topStart = 16.dp,
            topEnd = 16.dp,
            bottomStart = 16.dp,
            bottomEnd = 2.dp
        )
    } else {
        RoundedCornerShape(
            topStart = 16.dp,
            topEnd = 16.dp,
            bottomStart = 2.dp,
            bottomEnd = 16.dp
        )
    }

    val bubbleColor = if (isFromMe) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface
    val textColor = if (isFromMe) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = if (isFromMe) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        // Inner Box untuk visual bubble & padding teks
        Box(
            modifier = Modifier
                .shadow(2.dp, shape = bubbleShape)
                .widthIn(max = 280.dp)
                .background(color = bubbleColor, shape = bubbleShape)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Text(
                text = message,
                color = textColor
            )
        }
    }
}

@Preview
@Composable
fun PreviewChatBubble() {
    IFixPediaTheme {
        Column {
            ChatBubble(
                message = "Dia",
                isFromMe = false
            )
            Spacer(Modifier.height(6.dp))
            ChatBubble(
                message = "Saya",
                isFromMe = true
            )
        }
    }
}