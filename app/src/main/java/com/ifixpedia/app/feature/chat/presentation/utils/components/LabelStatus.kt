package com.ifixpedia.app.feature.chat.presentation.utils.components

import android.R
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ifixpedia.app.ui.theme.Brown
import com.ifixpedia.app.ui.theme.InterFontFamily
import com.ifixpedia.app.ui.theme.PrimaryOrangeDark
import com.ifixpedia.app.ui.theme.PrimaryOrangeLight


@Composable
fun LabelStatus(
    status: String,
    bgColor: Color,
    textColor: Color

) {
    val shape = RoundedCornerShape(16.dp)

    Box(
        modifier = Modifier
            .clip(shape)
            .background(bgColor),
        contentAlignment = Alignment.Center
    ) {
        Text(
            status,
            color = textColor,
            style = MaterialTheme.typography.labelSmall,
            fontFamily = InterFontFamily,
            modifier = Modifier.padding(8.dp,0.dp),
            fontWeight = FontWeight.Bold
        )
    }
}

@Preview
@Composable
fun PreviewLabelStatus () {
    Column{

    }
    LabelStatus(
        "Menunggu Persetujuan Klien",
        MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.3f),
        MaterialTheme.colorScheme.onSurfaceVariant
    )
}
