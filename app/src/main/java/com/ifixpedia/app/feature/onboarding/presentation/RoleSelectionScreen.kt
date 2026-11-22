package com.ifixpedia.app.feature.onboarding.presentation

import android.app.Activity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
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
import com.ifixpedia.app.ui.theme.PrimaryOrangeLight
import com.ifixpedia.app.ui.theme.SurfaceWhite
import com.ifixpedia.app.ui.theme.TextDark
import com.ifixpedia.app.ui.theme.TextMuted

enum class UserRole { CLIENT, TECHNICIAN }

@Composable
fun RoleSelectionScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    onClientSelected: () -> Unit = {},
    onTechnicianSelected: () -> Unit = {}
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

    var selectedRole by remember { mutableStateOf(UserRole.CLIENT) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 8.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth().height(48.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painterResource(R.drawable.section00_arrow_back),
                "Kembali",
                tint = PrimaryOrange,
                modifier = Modifier.size(24.dp).clickable(onClick = onBack)
            )
            Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                Text("AKSES & PENDAFTARAN", color = TextMuted, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 0.4.sp)
                Text("Selamat datang", color = TextDark, fontFamily = InterFontFamily, fontSize = 18.sp)
            }
            Icon(painterResource(R.drawable.section00_bell), "Notifikasi", tint = TextMuted, modifier = Modifier.size(22.dp))
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(12.dp))
            Text("Anda ingin menggunakan IFixPedia sebagai?", color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 23.sp, lineHeight = 28.sp)
            Spacer(Modifier.height(6.dp))
            Text("Pilih peran yang sesuai dengan kebutuhan Anda.", color = TextMuted, fontFamily = InterFontFamily, fontSize = 14.sp, lineHeight = 20.sp)
            Spacer(Modifier.height(14.dp))

            RoleCard(
                title = "Butuh Servis",
                description = "Temukan teknisi untuk memperbaiki laptop atau HP Anda.",
                buttonText = "Pilih sebagai Klien",
                iconRes = R.drawable.section00_role_client_icon,
                selected = selectedRole == UserRole.CLIENT,
                onSelect = { selectedRole = UserRole.CLIENT },
                onContinue = onClientSelected
            )
            Spacer(Modifier.height(12.dp))
            RoleCard(
                title = "Penyedia Servis",
                description = "Jangkau lebih banyak klien dan kelola pesanan servis Anda.",
                buttonText = "Daftar sebagai Teknisi",
                iconRes = R.drawable.section00_role_technician_icon,
                selected = selectedRole == UserRole.TECHNICIAN,
                onSelect = { selectedRole = UserRole.TECHNICIAN },
                onContinue = onTechnicianSelected
            )
            Spacer(Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(PrimaryOrangeLight).padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(painterResource(R.drawable.section00_info), "Informasi", tint = PrimaryOrange, modifier = Modifier.size(18.dp))
                Text("Mitra teknisi melalui verifikasi manual sebelum dapat menerima pesanan.", color = TextMuted, fontFamily = InterFontFamily, fontSize = 12.sp, lineHeight = 17.sp, modifier = Modifier.padding(start = 10.dp))
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}

@Composable
private fun RoleCard(
    title: String,
    description: String,
    buttonText: String,
    iconRes: Int,
    selected: Boolean,
    onSelect: () -> Unit,
    onContinue: () -> Unit
) {
    val border = if (selected) PrimaryOrange else BorderColor
    val background = if (selected) PrimaryOrangeLight else SurfaceWhite
    Column(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(background).border(if (selected) 1.5.dp else 1.dp, border, RoundedCornerShape(16.dp)).clickable(onClick = onSelect).padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Image(painterResource(iconRes), null, modifier = Modifier.size(36.dp))
            Column(modifier = Modifier.padding(start = 12.dp)) {
                Text(title, color = TextDark, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(Modifier.height(3.dp))
                Text(description, color = TextMuted, fontFamily = InterFontFamily, fontSize = 13.sp, lineHeight = 18.sp)
            }
        }
        Spacer(Modifier.height(14.dp))
        if (selected) {
            Button(onClick = onContinue, colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange), shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth().height(44.dp)) {
                Text(buttonText, color = Color.White, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold)
            }
        } else {
            OutlinedButton(onClick = onContinue, shape = MaterialTheme.shapes.medium, border = BorderStroke(1.dp, BorderColor), modifier = Modifier.fillMaxWidth().height(44.dp)) {
                Text(buttonText, color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
