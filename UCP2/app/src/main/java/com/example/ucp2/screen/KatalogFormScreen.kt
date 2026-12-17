package com.example.ucp2.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ucp2.model.Katalog
import com.example.ucp2.viewmodel.KatalogViewModel
import com.example.ucp2.viewmodel.UiState

private fun String.isHurufDanSpasi(): Boolean =
    isNotEmpty() && all { it.isLetter() || it.isWhitespace() }

/** id == null -> mode Tambah, id != null -> mode Edit */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KatalogFormScreen(
    id: Int?,
    onDone: () -> Unit,
    onBack: () -> Unit,
    onUnauthorized: () -> Unit,
    vm: KatalogViewModel = viewModel()
) {
    val detail by vm.detail.collectAsState()
    val saving by vm.saving.collectAsState()
    val message by vm.message.collectAsState()
    val unauthorized by vm.unauthorized.collectAsState()
    val snackbar = remember { SnackbarHostState() }

    var nama by remember { mutableStateOf("") }
    var jenis by remember { mutableStateOf("") }
    var harga by remember { mutableStateOf("") }
    var stok by remember { mutableStateOf("") }
    var deskripsi by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(id) { if (id != null) vm.loadDetail(id) }
    LaunchedEffect(detail) {
        if (id != null) (detail as? UiState.Success)?.data?.let {
            nama = it.nama
            jenis = it.jenis
            harga = it.harga.toLong().toString()
            stok = it.stok.toString()
            deskripsi = it.deskripsi.orEmpty()
        }
    }
    LaunchedEffect(unauthorized) { if (unauthorized) onUnauthorized() }
    LaunchedEffect(message) {
        message?.let {
            snackbar.showSnackbar(it)
            vm.clearMessage()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (id == null) "Tambah Hewan" else "Edit Hewan") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Kembali") } }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = nama,
                onValueChange = { input ->
                    nama = input.filter { it.isLetter() || it.isWhitespace() }
                },
                label = { Text("Nama") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = jenis,
                onValueChange = { input ->
                    jenis = input.filter { it.isLetter() || it.isWhitespace() }
                },
                label = { Text("Jenis") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = harga,
                onValueChange = { harga = it.filter(Char::isDigit) },
                label = { Text("Harga") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = stok,
                onValueChange = { stok = it.filter(Char::isDigit) },
                label = { Text("Stok") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = deskripsi,
                onValueChange = { deskripsi = it },
                label = { Text("Deskripsi") },
                modifier = Modifier.fillMaxWidth()
            )
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(
                enabled = !saving,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    val namaTrim = nama.trim()
                    val jenisTrim = jenis.trim()
                    val hargaAngka = harga.toDoubleOrNull()
                    val stokAngka = stok.toIntOrNull()

                    if (namaTrim.isEmpty() || jenisTrim.isEmpty() || harga.isBlank() || stok.isBlank()) {
                        error = "Nama, jenis, harga, dan stok wajib diisi"
                    } else if (!namaTrim.isHurufDanSpasi()) {
                        error = "Nama hanya boleh berisi huruf dan spasi"
                    } else if (!jenisTrim.isHurufDanSpasi()) {
                        error = "Jenis hanya boleh berisi huruf dan spasi"
                    } else if (hargaAngka == null) {
                        error = "Harga tidak valid"
                    } else if (stokAngka == null) {
                        error = "Stok terlalu besar"
                    } else {
                        error = null
                        vm.save(
                            id,
                            Katalog(
                                nama = namaTrim,
                                jenis = jenisTrim,
                                harga = hargaAngka,
                                stok = stokAngka,
                                deskripsi = deskripsi.trim().ifBlank { null }
                            ),
                            onDone
                        )
                    }
                }
            ) {
                Text(if (saving) "Menyimpan..." else "Simpan")
            }
        }
    }
}