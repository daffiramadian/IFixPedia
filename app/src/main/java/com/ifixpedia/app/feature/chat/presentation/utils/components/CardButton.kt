package com.ifixpedia.app.feature.chat.presentation.utils.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ifixpedia.app.ui.theme.IFixPediaTheme
import com.ifixpedia.app.ui.theme.PrimaryOrange
import com.ifixpedia.app.ui.theme.TextMuted
import com.ifixpedia.app.ui.theme.White
import org.intellij.lang.annotations.JdkConstants


@Composable
fun CardButton (
    text: String,
    bgColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val buttonShape = RoundedCornerShape(8.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                1.dp,
                shape = buttonShape
            )
            .background(
                color = bgColor,
                shape = buttonShape
            )
            .clip(buttonShape)
            .clickable { onClick() }
            .border(
                width = 0.5.dp,
                color = TextMuted,
                shape = buttonShape
            )
            .padding(10.dp),
        Alignment.Center
    ) {
        Text(
            text,
            style = MaterialTheme.typography.bodySmall,
            color = if (bgColor == MaterialTheme.colorScheme.primary) White else MaterialTheme.colorScheme.onSurface
        )
    }

}

fun approved() {
    // add function for approve price
}

fun reject() {
    // add function for reject price
}

@Preview
@Composable
fun PreviewBtn() {
    IFixPediaTheme {
        Column {
            CardButton(
                "Setujui Harga",
                bgColor = MaterialTheme.colorScheme.primary,
                { approved() }
            )
            Spacer(Modifier.height(12.dp))
            CardButton(
                "Minta Diskusi",
                bgColor = MaterialTheme.colorScheme.surface,
                { reject() }
            )
        }
    }
}