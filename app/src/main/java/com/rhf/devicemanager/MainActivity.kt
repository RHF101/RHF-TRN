package com.rhf.devicemanager

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.rhf.devicemanager.scanner.ApkScanner
import kotlinx.coroutines.launch

private val Red = Color(0xFFE53935)
private val Bg = Color(0xFF08090B)
private val Panel = Color(0xFF15171B)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RHFApp()
        }
    }
}

@Composable
fun RHFApp() {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Red,
            background = Bg,
            surface = Panel
        )
    ) {
        var tab by remember { mutableIntStateOf(0) }

        Scaffold(
            containerColor = Bg,
            bottomBar = {
                NavigationBar(containerColor = Panel) {
                    val items = listOf(
                        Icons.Default.Home to "Dashboard",
                        Icons.Default.Security to "Scanner",
                        Icons.Default.Devices to "Perangkat",
                        Icons.Default.Settings to "Pengaturan"
                    )

                    items.forEachIndexed { index, item ->
                        NavigationBarItem(
                            selected = tab == index,
                            onClick = { tab = index },
                            icon = { Icon(item.first, contentDescription = item.second) },
                            label = { Text(item.second) }
                        )
                    }
                }
            }
        ) { padding ->
            Box(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
            ) {
                when (tab) {
                    0 -> Dashboard()
                    1 -> ScannerScreen()
                    2 -> DeviceScreen()
                    else -> Settings()
                }
            }
        }
    }
}

@Composable
fun Header(title: String, subtitle: String) {
    Column(modifier = Modifier.padding(20.dp)) {
        Text("RHF TRN", color = Red, style = MaterialTheme.typography.labelLarge)
        Text(title, style = MaterialTheme.typography.headlineMedium)
        Text(subtitle, color = Color.LightGray)
    }
}

@Composable
fun Dashboard() {
    Column {
        Header(
            "Security Center",
            "Analisis dan kelola perangkat dengan persetujuan."
        )

        Card(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Panel)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text("STATUS SISTEM", color = Red)
                Text("Proteksi aktif", style = MaterialTheme.typography.titleLarge)
                Text("Scanner read-only siap digunakan.", color = Color.LightGray)
            }
        }

        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Stat("0", "Laporan")
            Stat("0", "Perangkat")
        }
    }
}

@Composable
fun RowScope.Stat(value: String, label: String) {
    Card(
        modifier = Modifier.weight(1f),
        colors = CardDefaults.cardColors(containerColor = Panel)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(value, color = Red, style = MaterialTheme.typography.headlineMedium)
            Text(label, color = Color.LightGray)
        }
    }
}

@Composable
fun ScannerScreen() {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var report by remember {
        mutableStateOf<com.rhf.devicemanager.scanner.ScanReport?>(null)
    }
    var loading by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult

        scope.launch {
            loading = true
            report = runCatching {
                ApkScanner(context).scan(uri)
            }.getOrElse {
                com.rhf.devicemanager.scanner.ScanReport(
                    notes = listOf(it.message ?: "Gagal scan")
                )
            }
            loading = false
        }
    }

    Column {
        Header(
            "APK Scanner",
            "Pemeriksaan lokal tanpa mengubah file asli."
        )

        Button(
            onClick = {
                picker.launch(
                    arrayOf(
                        "application/vnd.android.package-archive",
                        "application/zip"
                    )
                )
            },
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth()
        ) {
            Icon(Icons.Default.FolderOpen, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Pilih APK")
        }

        if (loading) {
            LinearProgressIndicator(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
            )
        }

        report?.let { ScanCard(it) }
    }
}

@Composable
fun ScanCard(report: com.rhf.devicemanager.scanner.ScanReport) {
    LazyColumn(modifier = Modifier.padding(16.dp)) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Panel)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        report.status,
                        color = if (report.status == "SAFE") {
                            Color(0xFF66BB6A)
                        } else {
                            Red
                        },
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        report.packageName,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text("Versi: ${report.versionName} (${report.versionCode})")
                    Text(
                        "SHA-256: ${report.sha256}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text("Exported components: ${report.exportedComponents}")
                    Text(
                        "Permission: ${report.permissions.size}; URL: ${report.suspiciousUrls}"
                    )

                    report.notes.forEach {
                        Text("• $it", color = Color.Yellow)
                    }
                }
            }
        }
    }
}

@Composable
fun DeviceScreen() {
    Column {
        Header(
            "Perangkat",
            "Enrollment terlihat dan berbasis consent."
        )

        Card(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Panel)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text("Belum ada perangkat terdaftar")
                Text(
                    "Registrasi akan meminta persetujuan pemilik dan approval administrator.",
                    color = Color.LightGray
                )
                Spacer(Modifier.height(12.dp))
                Button(onClick = {}) {
                    Text("Ajukan registrasi")
                }
            }
        }
    }
}

@Composable
fun Settings() {
    Column {
        Header("Pengaturan", "Konfigurasi aplikasi dan privasi.")
        Text("Firebase: rhf-malwer", Modifier.padding(20.dp))
        Text(
            "Tidak ada password yang disimpan di aplikasi.",
            Modifier.padding(horizontal = 20.dp),
            color = Color.LightGray
        )
    }
}
