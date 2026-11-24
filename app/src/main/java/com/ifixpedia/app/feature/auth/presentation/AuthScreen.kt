package com.ifixpedia.app.feature.auth.presentation

import android.app.Activity
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.ifixpedia.app.BuildConfig
import com.ifixpedia.app.R
import com.ifixpedia.app.domain.model.Role
import com.ifixpedia.app.domain.model.User
import com.ifixpedia.app.ui.theme.AppThemeState
import com.ifixpedia.app.ui.theme.BackgroundLight
import com.ifixpedia.app.ui.theme.BorderColor
import com.ifixpedia.app.ui.theme.BrandNavy
import com.ifixpedia.app.ui.theme.ErrorRed
import com.ifixpedia.app.ui.theme.InterFontFamily
import com.ifixpedia.app.ui.theme.PrimaryOrange
import com.ifixpedia.app.ui.theme.PrimaryOrangeDark
import com.ifixpedia.app.ui.theme.PrimaryOrangeLight
import com.ifixpedia.app.ui.theme.SuccessGreen
import com.ifixpedia.app.ui.theme.SurfaceWhite
import com.ifixpedia.app.ui.theme.TextDark
import com.ifixpedia.app.ui.theme.TextMuted
import kotlinx.coroutines.launch
import java.security.MessageDigest
import java.util.UUID

private val ErrorBgLight: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFF3B1818) else Color(0xFFFEF2F2)
private val ErrorBorderLight: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFF7F1D1D) else Color(0xFFFECACA)
private val SuccessBgLight: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFF143322) else Color(0xFFF0FDF4)
private val SuccessBorderLight: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFF166534) else Color(0xFFBBF7D0)

private suspend fun launchNativeGoogleSignIn(
    context: Context,
    viewModel: AuthViewModel,
    role: String = Role.CLIENT
) {
    val webClientId = BuildConfig.GOOGLE_WEB_CLIENT_ID
    if (webClientId.isBlank()) {
        viewModel.setAuthError("GOOGLE_WEB_CLIENT_ID belum dikonfigurasi di local.properties.")
        return
    }
    val rawNonce = UUID.randomUUID().toString()
    val digest = MessageDigest.getInstance("SHA-256").digest(rawNonce.toByteArray())
    val hashedNonce = digest.joinToString("") { "%02x".format(it) }

    val googleOption = GetSignInWithGoogleOption.Builder(webClientId)
        .setNonce(hashedNonce)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleOption)
        .build()

    try {
        val credentialManager = CredentialManager.create(context)
        val result = credentialManager.getCredential(
            request = request,
            context = context
        )
        val googleCred = GoogleIdTokenCredential.createFrom(result.credential.data)
        viewModel.loginWithGoogleIdToken(
            idToken = googleCred.idToken,
            rawNonce = rawNonce,
            role = role
        )
    } catch (_: GetCredentialCancellationException) {
        // Pengguna menutup pop-up pilih akun Google
    } catch (e: GetCredentialException) {
        viewModel.setAuthError(
            e.errorMessage?.toString()
                ?: e.message
                ?: "Gagal membuka pop-up Google. Pastikan Android OAuth Client (SHA-1) sudah ditambahkan di Google Cloud Console."
        )
    } catch (e: Exception) {
        viewModel.setAuthError(e.message ?: "Gagal memproses akun Google.")
    }
}

@Composable
private fun AuthSystemBars() {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = BackgroundLight.toArgb()
            window.navigationBarColor = BackgroundLight.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !AppThemeState.isDarkMode
                isAppearanceLightNavigationBars = !AppThemeState.isDarkMode
            }
        }
    }
}

@Composable
private fun Section01TopBar(
    eyebrow: String,
    title: String,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().background(SurfaceWhite)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(R.drawable.section00_arrow_back),
                contentDescription = "Kembali",
                tint = PrimaryOrange,
                modifier = Modifier
                    .size(24.dp)
                    .clickable(onClick = onBack)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 14.dp)
            ) {
                Text(
                    text = eyebrow,
                    color = TextMuted,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    letterSpacing = 0.4.sp
                )
                Text(
                    text = title,
                    color = TextDark,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 18.sp
                )
            }
            Icon(
                painter = painterResource(R.drawable.section00_bell),
                contentDescription = "Notifikasi",
                tint = TextMuted,
                modifier = Modifier.size(22.dp)
            )
        }
        HorizontalDivider(color = BorderColor, thickness = 1.dp)
    }
}

@Composable
private fun BrandWordmark() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Image(
            painter = painterResource(R.drawable.section00_app_mark),
            contentDescription = "IFixPedia",
            modifier = Modifier.size(32.dp)
        )
        Text(
            text = "IFixPedia",
            color = BrandNavy,
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 22.sp,
            modifier = Modifier.padding(start = 10.dp)
        )
    }
}

@Composable
private fun AuthTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    isError: Boolean = false,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onTogglePassword: (() -> Unit)? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    trailingIconRes: Int? = null
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            color = TextDark,
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp
        )
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            isError = isError,
            placeholder = {
                Text(
                    text = placeholder,
                    color = TextMuted,
                    fontFamily = InterFontFamily,
                    fontSize = 14.sp
                )
            },
            visualTransformation = if (isPassword && !passwordVisible) {
                PasswordVisualTransformation()
            } else {
                VisualTransformation.None
            },
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            trailingIcon = {
                if (isPassword && onTogglePassword != null) {
                    IconButton(onClick = onTogglePassword) {
                        Icon(
                            painter = painterResource(R.drawable.section01_eye_off_icon),
                            contentDescription = if (passwordVisible) "Sembunyikan password" else "Lihat password",
                            tint = if (passwordVisible) PrimaryOrange else TextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                } else if (trailingIconRes != null) {
                    Icon(
                        painter = painterResource(trailingIconRes),
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            },
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SurfaceWhite,
                unfocusedContainerColor = SurfaceWhite,
                errorContainerColor = SurfaceWhite,
                focusedBorderColor = PrimaryOrange,
                unfocusedBorderColor = BorderColor,
                errorBorderColor = ErrorRed,
                focusedTextColor = TextDark,
                unfocusedTextColor = TextDark
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun LoginScreen(
    onBack: () -> Unit,
    onLoginSuccess: (User) -> Unit,
    onNavigateToRegister: () -> Unit,
    onNavigateToForgotPassword: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    AuthSystemBars()
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    LaunchedEffect(state.user) {
        val loggedInUser = state.user
        if (loggedInUser != null && loggedInUser.id.isNotBlank()) {
            onLoginSuccess(loggedInUser)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Section01TopBar(
            eyebrow = "AKSES BERSAMA",
            title = "Login",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            BrandWordmark()
            Spacer(Modifier.height(22.dp))

            Text(
                text = "Selamat datang kembali",
                color = BrandNavy,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                lineHeight = 32.sp
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Masuk untuk melanjutkan ke akun Anda.",
                color = TextMuted,
                fontFamily = InterFontFamily,
                fontSize = 14.sp
            )

            if (state.error != null) {
                Spacer(Modifier.height(16.dp))
                Surface(
                    color = ErrorBgLight,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ErrorBorderLight),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.section01_alert_icon),
                            contentDescription = "Error",
                            tint = ErrorRed,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.padding(start = 10.dp)) {
                            Text(
                                text = "Masuk gagal",
                                color = ErrorRed,
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = state.error.orEmpty(),
                                color = TextMuted,
                                fontFamily = InterFontFamily,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            AuthTextField(
                label = "Email",
                value = email,
                onValueChange = {
                    email = it
                    if (state.error != null) viewModel.clearMessages()
                },
                placeholder = "nadia.putri@contoh.id",
                keyboardType = KeyboardType.Email,
                trailingIconRes = R.drawable.section01_mail_icon
            )

            Spacer(Modifier.height(14.dp))
            AuthTextField(
                label = "Password",
                value = password,
                onValueChange = {
                    password = it
                    if (state.error != null) viewModel.clearMessages()
                },
                placeholder = "Masukkan password",
                isError = state.error != null,
                isPassword = true,
                passwordVisible = passwordVisible,
                onTogglePassword = { passwordVisible = !passwordVisible },
                keyboardType = KeyboardType.Password
            )

            if (state.fieldError != null) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = state.fieldError.orEmpty(),
                    color = ErrorRed,
                    fontFamily = InterFontFamily,
                    fontSize = 12.sp
                )
            }

            Spacer(Modifier.height(10.dp))
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                Text(
                    text = "Lupa Password?",
                    color = PrimaryOrange,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    modifier = Modifier.clickable(onClick = onNavigateToForgotPassword)
                )
            }

            Spacer(Modifier.height(18.dp))
            Button(
                onClick = { viewModel.login(email, password) },
                enabled = !state.isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Text(
                        text = "Masuk",
                        color = Color.White,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            OrContinueDivider("atau lanjutkan dengan Google")
            Spacer(Modifier.height(14.dp))

            OutlinedButton(
                onClick = {
                    coroutineScope.launch {
                        launchNativeGoogleSignIn(context, viewModel, Role.CLIENT)
                    }
                },
                enabled = !state.isLoading,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderColor),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = SurfaceWhite),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = "Masuk dengan Google",
                    color = BrandNavy,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
            }

            Spacer(Modifier.height(20.dp))
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = TextMuted)) {
                        append("Belum punya akun? ")
                    }
                    withStyle(SpanStyle(color = PrimaryOrange, fontWeight = FontWeight.SemiBold)) {
                        append("Daftar sekarang")
                    }
                },
                fontFamily = InterFontFamily,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onNavigateToRegister)
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun RegisterScreen(
    initialRole: String = Role.CLIENT,
    onBack: () -> Unit,
    onRegisterSuccess: (User) -> Unit,
    onNavigateToLogin: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    AuthSystemBars()
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val isTechnician = initialRole == Role.TEKNISI
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmVisible by remember { mutableStateOf(false) }
    var agreedToTerms by remember { mutableStateOf(false) }
    var showTermsDialog by remember { mutableStateOf(false) }

    LaunchedEffect(state.registered, state.user) {
        val createdUser = state.user
        if (state.registered && createdUser != null && createdUser.id.isNotBlank()) {
            onRegisterSuccess(createdUser)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Section01TopBar(
            eyebrow = "AKSES & PENDAFTARAN",
            title = "Buat akun",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            BrandWordmark()
            Spacer(Modifier.height(18.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(PrimaryOrangeLight)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = if (isTechnician) "Peran: Penyedia Servis" else "Peran: Butuh Servis",
                    color = PrimaryOrangeDark,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }

            Spacer(Modifier.height(16.dp))
            Text(
                text = "Mulai dengan akun Anda",
                color = BrandNavy,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                lineHeight = 32.sp
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (isTechnician) {
                    "Setelah membuat akun, lengkapi pendaftaran mitra untuk ditinjau admin."
                } else {
                    "Temukan teknisi dan koordinasikan perbaikan dengan mudah."
                },
                color = TextMuted,
                fontFamily = InterFontFamily,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )

            if (state.error != null) {
                Spacer(Modifier.height(14.dp))
                Surface(
                    color = ErrorBgLight,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ErrorBorderLight),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.section01_alert_icon),
                            contentDescription = "Error",
                            tint = ErrorRed,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = state.error.orEmpty(),
                            color = ErrorRed,
                            fontFamily = InterFontFamily,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(start = 10.dp)
                        )
                    }
                }
            }

            if (state.infoMessage != null) {
                Spacer(Modifier.height(14.dp))
                Surface(
                    color = SuccessBgLight,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, SuccessBorderLight),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = state.infoMessage.orEmpty(),
                        color = SuccessGreen,
                        fontFamily = InterFontFamily,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            AuthTextField(
                label = "Email",
                value = email,
                onValueChange = {
                    email = it
                    if (state.error != null) viewModel.clearMessages()
                },
                placeholder = if (isTechnician) "budi.santoso@contoh.id" else "nadia.putri@contoh.id",
                keyboardType = KeyboardType.Email,
                trailingIconRes = R.drawable.section01_mail_icon
            )

            Spacer(Modifier.height(14.dp))
            AuthTextField(
                label = "Password",
                value = password,
                onValueChange = {
                    password = it
                    if (state.error != null) viewModel.clearMessages()
                },
                placeholder = "Masukkan password",
                isPassword = true,
                passwordVisible = passwordVisible,
                onTogglePassword = { passwordVisible = !passwordVisible },
                keyboardType = KeyboardType.Password
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Minimal 8 karakter, sertakan huruf dan angka.",
                color = TextMuted,
                fontFamily = InterFontFamily,
                fontSize = 12.sp
            )

            Spacer(Modifier.height(14.dp))
            AuthTextField(
                label = "Konfirmasi password",
                value = confirmPassword,
                onValueChange = {
                    confirmPassword = it
                    if (state.error != null) viewModel.clearMessages()
                },
                placeholder = "Ulangi password",
                isPassword = true,
                passwordVisible = confirmVisible,
                onTogglePassword = { confirmVisible = !confirmVisible },
                keyboardType = KeyboardType.Password
            )

            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Checkbox(
                    checked = agreedToTerms,
                    onCheckedChange = { checked ->
                        if (checked) showTermsDialog = true else agreedToTerms = false
                    },
                    colors = CheckboxDefaults.colors(
                        checkedColor = PrimaryOrange,
                        uncheckedColor = BorderColor,
                        checkmarkColor = Color.White
                    ),
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = TextMuted)) {
                            append("Saya menyetujui ")
                        }
                        withStyle(SpanStyle(color = PrimaryOrange, fontWeight = FontWeight.SemiBold)) {
                            append("Syarat dan Ketentuan serta Kebijakan Privasi IFixPedia")
                        }
                        withStyle(SpanStyle(color = TextMuted)) {
                            append(".")
                        }
                    },
                    fontFamily = InterFontFamily,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    modifier = Modifier
                        .padding(start = 10.dp)
                        .clickable { showTermsDialog = true }
                )
            }

            if (isTechnician) {
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(PrimaryOrangeLight)
                        .padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        painter = painterResource(R.drawable.section00_info),
                        contentDescription = "Info",
                        tint = PrimaryOrange,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Akun menunggu verifikasi akan diarahkan ke status pendaftaran, bukan beranda teknisi.",
                        color = TextMuted,
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        modifier = Modifier.padding(start = 10.dp)
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            Button(
                onClick = {
                    viewModel.register(
                        email = email,
                        password = password,
                        confirmPassword = confirmPassword,
                        agreedToTerms = agreedToTerms,
                        role = initialRole
                    )
                },
                enabled = !state.isLoading && agreedToTerms,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryOrange,
                    disabledContainerColor = PrimaryOrange.copy(alpha = 0.4f),
                    disabledContentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Text(
                        text = "Buat Akun",
                        color = Color.White,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            OrContinueDivider("atau lanjutkan dengan Google")
            Spacer(Modifier.height(14.dp))

            OutlinedButton(
                onClick = {
                    coroutineScope.launch {
                        launchNativeGoogleSignIn(context, viewModel, initialRole)
                    }
                },
                enabled = !state.isLoading,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderColor),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = SurfaceWhite),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = "Daftar dengan Google",
                    color = BrandNavy,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
            }

            Spacer(Modifier.height(18.dp))
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = TextMuted)) {
                        append("Sudah punya akun? ")
                    }
                    withStyle(SpanStyle(color = PrimaryOrange, fontWeight = FontWeight.SemiBold)) {
                        append("Masuk")
                    }
                },
                fontFamily = InterFontFamily,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onNavigateToLogin)
            )

            Spacer(Modifier.height(16.dp))
        }
    }

    if (showTermsDialog) {
        TermsAndPrivacyDialog(
            onDismiss = { showTermsDialog = false },
            onAgree = { agreedToTerms = true }
        )
    }
}

@Composable
private fun OrContinueDivider(text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = BorderColor,
            thickness = 1.dp
        )
        Text(
            text = text,
            color = TextMuted,
            fontFamily = InterFontFamily,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = BorderColor,
            thickness = 1.dp
        )
    }
}

@Composable
fun TermsAndPrivacyDialog(
    onDismiss: () -> Unit,
    onAgree: (() -> Unit)? = null
) {
    val requireScrollToBottom = onAgree != null
    val scrollState = rememberScrollState()
    var hasReachedBottom by remember { mutableStateOf(false) }

    LaunchedEffect(scrollState.value, scrollState.maxValue) {
        if (scrollState.maxValue != Int.MAX_VALUE && scrollState.value >= (scrollState.maxValue - 16).coerceAtLeast(0)) {
            hasReachedBottom = true
        }
    }

    val canAgree = !requireScrollToBottom || hasReachedBottom

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceWhite,
        title = {
            Text(
                text = "Syarat & Ketentuan serta Kebijakan Privasi IFixPedia",
                color = BrandNavy,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                lineHeight = 23.sp
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                        .verticalScroll(scrollState),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TermsSectionItem(
                        title = "1. Peran Platform",
                        body = "IFixPedia adalah platform penghubung antara klien (pemilik perangkat) dan mitra teknisi independen, bukan penyedia jasa perbaikan langsung."
                    )
                    TermsSectionItem(
                        title = "2. Estimasi Biaya Berbasis AI",
                        body = "Hasil estimasi dari AI bersifat perkiraan awal berdasarkan gejala kerusakan dan referensi pasar, bukan harga final. Harga akhir disepakati bersama teknisi setelah pemeriksaan fisik perangkat."
                    )
                    TermsSectionItem(
                        title = "3. Akun & Keamanan Pengguna",
                        body = "Pengguna wajib memberikan informasi yang akurat dan menjaga kerahasiaan kredensial akun."
                    )
                    TermsSectionItem(
                        title = "4. Privasi & Penggunaan Data Kontak/Foto",
                        body = "Nama, nomor telepon, dan foto kondisi perangkat yang diunggah hanya digunakan untuk analisis estimasi awal serta koordinasi servis setelah pemesanan diterima."
                    )
                    TermsSectionItem(
                        title = "5. Transaksi & Garansi Layanan",
                        body = "Kesepakatan biaya servis, waktu pengerjaan, dan garansi perbaikan dilakukan secara transparan antara klien dan mitra teknisi."
                    )
                }
                if (requireScrollToBottom && !hasReachedBottom) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Gulir sampai akhir untuk menyetujui syarat & ketentuan.",
                        color = TextMuted,
                        fontFamily = InterFontFamily,
                        fontSize = 11.sp
                    )
                }
            }
        },
        dismissButton = if (requireScrollToBottom) {
            {
                TextButton(onClick = onDismiss) {
                    Text(
                        text = "Tutup",
                        color = TextMuted,
                        fontFamily = InterFontFamily
                    )
                }
            }
        } else {
            null
        },
        confirmButton = {
            TextButton(
                enabled = canAgree,
                onClick = {
                    onAgree?.invoke()
                    onDismiss()
                }
            ) {
                Text(
                    text = "Saya Mengerti & Setuju",
                    color = if (canAgree) PrimaryOrange else TextMuted.copy(alpha = 0.5f),
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    )
}

@Composable
private fun TermsSectionItem(
    title: String,
    body: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = title,
            color = BrandNavy,
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )
        Text(
            text = body,
            color = TextMuted,
            fontFamily = InterFontFamily,
            fontSize = 12.5.sp,
            lineHeight = 18.sp
        )
    }
}

@Composable
fun ForgotPasswordScreen(
    onBack: () -> Unit,
    onBackToLogin: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    AuthSystemBars()
    val state by viewModel.state.collectAsState()
    var email by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Section01TopBar(
            eyebrow = "AKSES BERSAMA",
            title = "Pemulihan akun",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            BrandWordmark()
            Spacer(Modifier.height(24.dp))

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.section01_forgot_password_illustration),
                    contentDescription = "Pemulihan akun",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(120.dp)
                )
            }

            Spacer(Modifier.height(24.dp))
            Text(
                text = "Lupa Password?",
                color = BrandNavy,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Masukkan email yang terdaftar. Kami akan mengirimkan tautan untuk mengatur ulang password Anda.",
                color = TextMuted,
                fontFamily = InterFontFamily,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )

            Spacer(Modifier.height(18.dp))
            AuthTextField(
                label = "Email",
                value = email,
                onValueChange = {
                    email = it
                    if (state.error != null || state.resetSent) viewModel.clearMessages()
                },
                placeholder = "nadia.putri@contoh.id",
                keyboardType = KeyboardType.Email,
                trailingIconRes = R.drawable.section01_mail_icon
            )

            if (state.error != null) {
                Spacer(Modifier.height(12.dp))
                Surface(
                    color = ErrorBgLight,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ErrorBorderLight),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = state.error.orEmpty(),
                        color = ErrorRed,
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            if (state.infoMessage != null) {
                Spacer(Modifier.height(12.dp))
                Surface(
                    color = SuccessBgLight,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, SuccessBorderLight),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = state.infoMessage.orEmpty(),
                        color = SuccessGreen,
                        fontFamily = InterFontFamily,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(PrimaryOrangeLight)
                    .padding(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    painter = painterResource(R.drawable.section01_shield_icon),
                    contentDescription = "Keamanan",
                    tint = PrimaryOrangeDark,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Demi keamanan akun, jangan bagikan tautan reset kepada siapa pun.",
                    color = TextMuted,
                    fontFamily = InterFontFamily,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    modifier = Modifier.padding(start = 10.dp)
                )
            }

            Spacer(Modifier.height(22.dp))
            Button(
                onClick = { viewModel.sendPasswordReset(email) },
                enabled = !state.isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Text(
                        text = "Kirim Tautan Reset",
                        color = Color.White,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onBackToLogin,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderColor),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = SurfaceWhite),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = "Kembali ke Login",
                    color = BrandNavy,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
            }
        }
    }
}
