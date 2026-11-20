package com.ifixpedia.app.feature.chat.presentation.utils.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import com.ifixpedia.app.feature.chat.presentation.utils.icons.PriceOfferIcon

@Composable
fun ChatInputBoxClient(
    value: String,
    onValueChange: (String) -> Unit,
    onSendClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        verticalAlignment = Alignment.Bottom
    ) {
        InputBox(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .weight(1f)
        )

        Spacer(modifier = Modifier.width(8.dp))

        SendButton(
            modifier = Modifier.size(44.dp),
            onClick = onSendClick
        )
    }
}

@Composable
fun ChatInputBoxTechnician(
    value: String,
    onValueChange: (String) -> Unit,
    onSendClick: () -> Unit,
    onPriceProposalClick: () -> Unit,
    enabled: Boolean,
    onMeetingProposalClick: () -> Unit = {},
    meetingProposalEnabled: Boolean = false,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        verticalAlignment = Alignment.Bottom
    ) {
        MakePriceProposal(onClick = onPriceProposalClick, enabled = enabled)
        Spacer(modifier = Modifier.width(4.dp))
        MakeMeetingProposal(onClick = onMeetingProposalClick, enabled = meetingProposalEnabled)
        Spacer(modifier = Modifier.width(6.dp))
        InputBox(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .weight(1f)
        )

        Spacer(modifier = Modifier.width(8.dp))

        SendButton(
            modifier = Modifier.size(44.dp),
            onClick = onSendClick
        )
    }
}

@Composable
fun InputBox(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val inputShape = RoundedCornerShape(16.dp)

    Box(
        contentAlignment = Alignment.CenterStart,
        modifier = modifier
            .defaultMinSize(minHeight = 44.dp)
            .background(
                color = MaterialTheme.colorScheme.surface,
                shape = inputShape
            )
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline,
                shape = inputShape
            )
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        if (value.isEmpty()) {
            Text(
                text = "Tulis pesan...",
                color = MaterialTheme.colorScheme.secondary,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onSurface
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            modifier = Modifier.fillMaxWidth(),
            minLines = 1,
            maxLines = 4
        )
    }
}

@Composable
fun SendButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val buttonShape = RoundedCornerShape(16.dp)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(buttonShape)
            .background(MaterialTheme.colorScheme.primary)
            .clickable { onClick() }
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.Send,
            contentDescription = "Kirim",
            tint = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun MakePriceProposal(
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(8.dp)
            .alpha(if (enabled) 1f else 0.4f)
    ) {
        PriceOfferIcon()
    }
}

@Composable
private fun MakeMeetingProposal(
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(8.dp)
            .alpha(if (enabled) 1f else 0.4f)
    ) {
        Icon(
            imageVector = Icons.Outlined.Event,
            contentDescription = "Usulkan jadwal pertemuan",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
    }
}

//@Preview(showBackground = true)
//@Composable
//private fun ChatInputBoxPreview() {
//    IFixPediaTheme {
//        ChatInputBoxTechnician(
//            value = "",
//            onValueChange = {},
//            onSendClick = {},
//            onPriceProposalClick = {}
//        )
//    }
//}