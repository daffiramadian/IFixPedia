package com.ifixpedia.app.feature.onboarding.presentation

import android.app.Activity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.ifixpedia.app.ui.theme.BrandNavy
import com.ifixpedia.app.ui.theme.InterFontFamily
import com.ifixpedia.app.ui.theme.PrimaryOrange
import com.ifixpedia.app.ui.theme.PrimaryOrangeDark
import com.ifixpedia.app.ui.theme.SurfaceWhite
import com.ifixpedia.app.ui.theme.TextMuted
import kotlinx.coroutines.launch

private data class OnboardingPage(
    val eyebrow: String,
    val title: String,
    val subtitle: String,
    val illustration: Int
)

private val pages = listOf(
    OnboardingPage("DEKAT DENGAN ANDA", "Temukan Teknisi Terdekat", "Lihat lokasi teknisi di sekitar Anda dan pilih layanan yang sesuai dengan kebutuhan.", R.drawable.section00_onboarding_map),
    OnboardingPage("LEBIH JELAS SEJAK AWAL", "Ketahui Estimasi Biaya", "Dapatkan gambaran awal biaya servis berdasarkan deskripsi kerusakan sebelum berdiskusi dengan teknisi.", R.drawable.section00_onboarding_estimate),
    OnboardingPage("SEPAKAT SEBELUM SERVIS", "Diskusikan dan Sepakati Servis", "Hubungi teknisi melalui chat, diskusikan kebutuhan perbaikan, dan sepakati harga serta jadwal servis.", R.drawable.section00_onboarding_chat)
)

@Composable
fun OnboardingScreen(
    modifier: Modifier = Modifier,
    onFinished: () -> Unit = {},
    onSkip: () -> Unit = {}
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

    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()

    Column(
        modifier = modifier.fillMaxSize().background(BackgroundLight).statusBarsPadding().navigationBarsPadding().padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(modifier = Modifier.fillMaxWidth().height(40.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(R.drawable.section00_app_mark), "IFixPedia", Modifier.width(32.dp))
            Text("IFixPedia", color = BrandNavy, fontFamily = InterFontFamily, fontSize = 22.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(start = 8.dp))
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onSkip) { Text("Lewati", color = TextMuted, fontFamily = InterFontFamily) }
        }

        HorizontalPager(state = pagerState, modifier = Modifier.weight(1f).fillMaxWidth()) { index ->
            val page = pages[index]
            Column(modifier = Modifier.fillMaxSize().padding(top = 12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Image(painterResource(page.illustration), null, Modifier.fillMaxWidth().aspectRatio(1f), contentScale = ContentScale.Fit)
                Spacer(Modifier.height(20.dp))
                Text(page.eyebrow, color = PrimaryOrangeDark, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 0.3.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(8.dp))
                Text(page.title, color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 27.sp, lineHeight = 32.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(8.dp))
                Text(page.subtitle, color = TextMuted, fontFamily = InterFontFamily, fontSize = 15.sp, lineHeight = 22.sp, textAlign = TextAlign.Center, modifier = Modifier.width(320.dp))
            }
        }

        Row(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                pages.indices.forEach { index ->
                    Box(Modifier.width(if (pagerState.currentPage == index) 24.dp else 8.dp).height(6.dp).clip(CircleShape).background(if (pagerState.currentPage == index) PrimaryOrange else TextMuted.copy(alpha = 0.25f)))
                }
            }
            Spacer(Modifier.weight(1f))
            Button(onClick = {
                if (pagerState.currentPage == pages.lastIndex) onFinished()
                else scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
            }, colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange), shape = MaterialTheme.shapes.medium, modifier = Modifier.height(48.dp)) {
                Text(if (pagerState.currentPage == pages.lastIndex) "Mulai" else "Lanjut", color = Color.White, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 28.dp))
            }
        }
    }
}
