package com.ifixpedia.app.feature.storagetest

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ifixpedia.app.domain.repository.StorageRepository
import com.ifixpedia.app.util.ImageUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import kotlinx.coroutines.launch
import javax.inject.Inject

// =====================================================
// FILE UJI SEMENTARA. HAPUS setelah storage terbukti jalan.
// ViewModel ini sengaja menerima SupabaseClient hanya untuk login cepat saat tes.
// =====================================================

@HiltViewModel
class StorageTestViewModel @Inject constructor(
    private val supabase: SupabaseClient,
    private val storage: StorageRepository
) : ViewModel() {

    var log by mutableStateOf("Siap. Tekan Login dulu.")
        private set

    fun login(email: String, password: String) {
        viewModelScope.launch {
            log = "Login..."
            runCatching {
                supabase.auth.signInWith(Email) {
                    this.email = email
                    this.password = password
                }
            }
                .onSuccess { log = "Login berhasil.\nUID = ${supabase.auth.currentUserOrNull()?.id}" }
                .onFailure { log = "Login gagal: ${it.message}" }
        }
    }

    fun uploadProfile(bytes: ByteArray) = runTest("Upload foto profil (${bytes.size} byte)") {
        storage.uploadProfilePhoto(bytes)
            .map { path -> "path = $path\nURL = ${storage.profilePhotoUrl(path)}" }
    }

    fun uploadKtp(bytes: ByteArray, onPathReady: (String) -> Unit) =
        runTest("Upload KTP (${bytes.size} byte)") {
            storage.uploadKtp(bytes).map { path ->
                onPathReady(path)
                "path = $path"
            }
        }

    fun downloadKtp(path: String) =
        runTest("Unduh KTP: $path") {
            storage.downloadKtp(path.trim())
                .map { "Berhasil, ${it.size} byte" }
        }

    private fun runTest(
        title: String,
        block: suspend () -> Result<String>
    ) {
        viewModelScope.launch {
            log = "$title ..."

            try {
                val result = block()

                result
                    .onSuccess {
                        log = "$title\nBERHASIL\n$it"
                    }
                    .onFailure {
                        log = "$title\nGAGAL: ${it.message}"
                    }
            } catch (e: Exception) {
                log = "$title\nGAGAL: ${e::class.simpleName}: ${e.message}"
            }
        }
    }
}

@Composable
fun StorageTestScreen(modifier: Modifier, vm: StorageTestViewModel = hiltViewModel()) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var email by remember { mutableStateOf("tes1@gmail.com") }
    var password by remember { mutableStateOf("123456") }
    var path by remember { mutableStateOf("") }

    val pickProfile = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        if (uri != null) scope.launch {
            vm.uploadProfile(ImageUtils.uriToJpegBytes(context, uri, maxSize = 256, quality = 70))
        }
    }
    val pickKtp = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        if (uri != null) scope.launch {
            vm.uploadKtp(
                ImageUtils.uriToJpegBytes(
                    context, uri, maxSize = 1280, quality = 78
                )
            ) { uploadedPath ->
                path = uploadedPath
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(email, { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(password, { password = it }, label = { Text("Password") }, modifier = Modifier.fillMaxWidth())
        Button(onClick = { vm.login(email, password) }) { Text("1. Login") }

        Button(onClick = { pickProfile.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) }) {
            Text("2. Pilih foto, upload sebagai FOTO PROFIL")
        }
        Button(onClick = { pickKtp.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) }) {
            Text("3. Pilih foto, upload sebagai KTP")
        }

        OutlinedTextField(
            path,
            { path = it },
            label = { Text("Path KTP untuk diunduh (uid/ktp.jpg)") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(onClick = { vm.downloadKtp(path) }) {
            Text("4. Unduh KTP dari path itu")
        }
        Text(vm.log)
    }
}