package com.ifixpedia.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.ifixpedia.app.feature.auth.presentation.AuthViewModel
import com.ifixpedia.app.ui.theme.IFixPediaTheme

class MainActivity : ComponentActivity() {

    private val runSeed = true // ubah ke false setelah registrasi berhasil

    private val authViewModel: AuthViewModel by viewModels {
        AuthViewModel.factory((application as iFixpediaApp).container.authRepository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (runSeed && savedInstanceState == null) {
            authViewModel.registerClient(
                name = "Siti Rahma",
                email = "siti.client@test.com",
                phone = "08123456789",
                password = "123456"
            )

            authViewModel.registerTechnician(
                name = "Agus Santoso",
                email = "agus.teknisi@test.com",
                phone = "08987654321",
                password = "123456",
                shopName = "Agus Service Center",
                bio = "Servis HP dan laptop, berpengalaman 5 tahun",
                specialization = "Ganti layar, baterai, install ulang",
                ktpNumber = "3573000000000001",
                latitude = -7.9519,
                longitude = 112.6147,
                photoBase64 = "dGVzdA=="
            )
        }

        enableEdgeToEdge()
        setContent {
            IFixPediaTheme {
                val state by authViewModel.state.collectAsState()
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Text(
                        text = when {
                            state.isLoading -> "Mendaftarkan teknisi..."
                            state.error != null -> "Gagal: ${state.error}"
                            state.registered -> "Berhasil! Cek console Firebase."
                            else -> "Menunggu..."
                        },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}