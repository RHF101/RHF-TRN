package com.rhf.devicemanager

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.rhf.devicemanager.scanner.ApkScanner
import kotlinx.coroutines.launch

private val Red=Color(0xFFE53935); private val Bg=Color(0xFF08090B); private val Panel=Color(0xFF15171B)
class MainActivity: ComponentActivity() { override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState); setContent{RHFApp()}} }
@Composable fun RHFApp(){ MaterialTheme(colorScheme=darkColorScheme(primary=Red,background=Bg,surface=Panel)){ var tab by remember{mutableIntStateOf(0)}; Scaffold(containerColor=Bg,bottomBar={NavigationBar(containerColor=Panel){listOf(Icons.Default.Home to "Dashboard",Icons.Default.Security to "Scanner",Icons.Default.Devices to "Perangkat",Icons.Default.Settings to "Pengaturan").forEachIndexed{i,(icon,label)->NavigationBarItem(selected=tab==i,onClick={tab=i},icon={Icon(icon,label)},label={Text(label)})}}}){p->Box(Modifier.padding(p).fillMaxSize()){when(tab){0->Dashboard();1->ScannerScreen();2->DeviceScreen();else->Settings()}}}} }
@Composable fun Header(title:String,sub:String){Column(Modifier.padding(20.dp)){Text("RHF TRN",style=MaterialTheme.typography.labelLarge,color=Red);Text(title,style=MaterialTheme.typography.headlineMedium);Text(sub,color=Color.LightGray)}}
@Composable fun Dashboard(){Column{Header("Security Center","Analisis dan kelola perangkat dengan persetujuan."); Card(Modifier.padding(16.dp).fillMaxWidth(),colors=CardDefaults.cardColors(Panel)){Column(Modifier.padding(18.dp)){Text("STATUS SISTEM",color=Red);Text("Proteksi aktif",style=MaterialTheme.typography.titleLarge);Text("Scanner read-only siap digunakan.",color=Color.LightGray)}}; Row(Modifier.padding(16.dp),horizontalArrangement=Arrangement.spacedBy(12.dp)){Stat("0","Laporan");Stat("0","Perangkat")}}}
@Composable fun Stat(a:String,b:String){Card(Modifier.weight(1f),colors=CardDefaults.cardColors(Panel)){Column(Modifier.padding(16.dp)){Text(a,style=MaterialTheme.typography.headlineMedium,color=Red);Text(b,color=Color.LightGray)}}}
@Composable fun ScannerScreen(){val scope=rememberCoroutineScope(); val context=androidx.compose.ui.platform.LocalContext.current; var report by remember{mutableStateOf<com.rhf.devicemanager.scanner.ScanReport?>(null)}; var loading by remember{mutableStateOf(false)}; val picker=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()){uri:Uri?->uri?:return@rememberLauncherForActivityResult; scope.launch{loading=true; report=runCatching{ApkScanner(context).scan(uri)}.getOrElse{com.rhf.devicemanager.scanner.ScanReport(notes=listOf(it.message?:"Gagal scan"))}; loading=false}}; Column{Header("APK Scanner","Pemeriksaan lokal tanpa mengubah file asli.");Button(onClick={picker.launch(arrayOf("application/vnd.android.package-archive","application/zip"))},modifier=Modifier.padding(horizontal=16.dp).fillMaxWidth()){Icon(Icons.Default.FolderOpen,null);Spacer(Modifier.width(8.dp));Text("Pilih APK")};if(loading)LinearProgressIndicator(Modifier.padding(16.dp).fillMaxWidth());report?.let{ScanCard(it)}}}
@Composable fun ScanCard(r:com.rhf.devicemanager.scanner.ScanReport){LazyColumn(Modifier.padding(16.dp)){item{Card(colors=CardDefaults.cardColors(Panel)){Column(Modifier.padding(16.dp)){Text(r.status,color=if(r.status=="SAFE")Color(0xFF66BB6A) else Red,style=MaterialTheme.typography.titleLarge);Text(r.packageName,style=MaterialTheme.typography.titleMedium);Text("Versi: ${r.versionName} (${r.versionCode})");Text("SHA-256: ${r.sha256}",style=MaterialTheme.typography.bodySmall);Text("Exported components: ${r.exportedComponents}");Text("Permission: ${r.permissions.size}; URL: ${r.suspiciousUrls}");r.notes.forEach{Text("• $it",color=Color.Yellow)}}}}}}
@Composable fun DeviceScreen(){Column{Header("Perangkat","Enrollment terlihat dan berbasis consent.");Card(Modifier.padding(16.dp).fillMaxWidth(),colors=CardDefaults.cardColors(Panel)){Column(Modifier.padding(18.dp)){Text("Belum ada perangkat terdaftar");Text("Registrasi akan meminta persetujuan pemilik dan approval administrator.",color=Color.LightGray);Spacer(Modifier.height(12.dp));Button(onClick={}){Text("Ajukan registrasi")}}}}}
@Composable fun Settings(){Column{Header("Pengaturan","Konfigurasi aplikasi dan privasi.");Text("Firebase: rhf-malwer",Modifier.padding(20.dp));Text("Tidak ada password yang disimpan di aplikasi.",Modifier.padding(horizontal=20.dp),color=Color.LightGray)}}
