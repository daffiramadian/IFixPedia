package com.ifixpedia.app.feature.onboarding.presentation

import android.app.Activity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.ifixpedia.app.R
import com.ifixpedia.app.ui.theme.AppThemeState
import com.ifixpedia.app.ui.theme.BackgroundLight
import com.ifixpedia.app.ui.theme.BorderColor
import com.ifixpedia.app.ui.theme.BrandNavy
import com.ifixpedia.app.ui.theme.InterFontFamily
import com.ifixpedia.app.ui.theme.PrimaryOrange
import com.ifixpedia.app.ui.theme.SurfaceWhite
import com.ifixpedia.app.ui.theme.TextMuted

@Composable
fun WelcomeScreen(
    modifier: Modifier = Modifier,
    onContinue: () -> Unit = {},
    onExistingAccount: () -> Unit = {}
) {
    val view = LocalView.current
    SideEffect {
        val window = (view.context as Activity).window
        window.statusBarColor = BackgroundLight.toArgb()
        window.navigationBarColor = BackgroundLight.toArgb()
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = !AppThemeState.isDarkMode
            isAppearanceLightNavigationBars = !AppThemeState.isDarkMode
        }
    }

    Column(
        modifier = modifier.fillMaxSize().background(BackgroundLight).statusBarsPadding().navigationBarsPadding().padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(modifier = Modifier.fillMaxWidth().height(40.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(R.drawable.section00_app_mark), "IFixPedia", Modifier.size(32.dp))
            Text("IFixPedia", color = BrandNavy, fontFamily = InterFontFamily, fontSize = 22.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(start = 8.dp))
        }

        Column(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(painterResource(R.drawable.section00_welcome_repair_scene), null, Modifier.size(300.dp), contentScale = ContentScale.Fit)
            Spacer(Modifier.height(20.dp))
            Text("PERBAIKAN DIMULAI DI SINI", color = PrimaryOrange, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 0.3.sp)
            Spacer(Modifier.height(8.dp))
            Text("Perangkat Bermasalah?", color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 34.sp, textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            Text("Temukan teknisi laptop dan HP di sekitar Anda dengan lebih mudah.", color = TextMuted, fontFamily = InterFontFamily, fontSize = 15.sp, lineHeight = 22.sp, textAlign = TextAlign.Center, modifier = Modifier.width(320.dp))
        }

        Button(onClick = onContinue, colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange), shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth().height(48.dp)) {
            Text("Mulai Sekarang", color = Color.White, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(10.dp))
        OutlinedButton(onClick = onExistingAccount, shape = MaterialTheme.shapes.medium, border = BorderStroke(1.dp, BorderColor), modifier = Modifier.fillMaxWidth().height(48.dp)) {
            Text("Saya Sudah Punya Akun", color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(12.dp))
    }
}
