package com.example.carlos_dipiazza_herpm1305_15

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.carlos_dipiazza_herpm1305_15.data.DatabaseHelper
import com.example.carlos_dipiazza_herpm1305_15.model.Infraccion
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Purple = Color(0xFF6650A4)
private val PurpleDark = Color(0xFF4B3785)
private val PurpleSoft = Color(0xFFECE7F8)
private val Background = Color(0xFFF8F7FC)
private val Danger = Color(0xFFB3261E)

class MainActivity : ComponentActivity() {
    private lateinit var db: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = DatabaseHelper(this)
        setContent {
            MaterialTheme {
                Surface(Modifier.fillMaxSize(), color = Background) {
                    InfraccionesApp(db, ::shareInfraccion)
                }
            }
        }
    }

    private fun shareInfraccion(item: Infraccion) {
        val detail = """
            REGISTRO DE INFRACCIÓN MUNICIPAL
            Folio: ${item.folio}
            RUT inspector: ${item.rutInspector}
            Local comercial: ${item.local}
            Dirección: ${item.direccion}
            Infracción: ${item.infraccion}
        """.trimIndent()
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, detail)
        }
        startActivity(Intent.createChooser(sendIntent, "Compartir infracción"))
    }
}

@Composable
private fun InfraccionesApp(db: DatabaseHelper, share: (Infraccion) -> Unit) {
    var records by remember { mutableStateOf(db.listar()) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var showCreate by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Infraccion?>(null) }
    var deleting by remember { mutableStateOf<Infraccion?>(null) }

    fun refresh() { records = db.listar() }

    Scaffold(
        containerColor = Background,
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                NavigationBarItem(selectedTab == 0, { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Infracciones") },
                    label = { Text("Infracciones") })
                NavigationBarItem(selectedTab == 1, { selectedTab = 1 },
                    icon = { Icon(Icons.Default.BarChart, contentDescription = "Estadísticas") },
                    label = { Text("Estadísticas") })
                NavigationBarItem(selectedTab == 2, { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Configuración") },
                    label = { Text("Configuración") })
            }
        },
        floatingActionButton = {
            if (selectedTab == 0) {
                FloatingActionButton(onClick = { showCreate = true }, containerColor = Purple) {
                    Icon(Icons.Default.Add, contentDescription = "Nueva infracción", tint = Color.White)
                }
            }
        }
    ) { padding ->
        when (selectedTab) {
            0 -> HomeScreen(Modifier.padding(padding), records,
                onEdit = { editing = it }, onDelete = { deleting = it }, onShare = share)
            1 -> StatsScreen(Modifier.padding(padding), records)
            else -> ConfigScreen(Modifier.padding(padding))
        }
    }

    if (showCreate) {
        InfraccionFormDialog("Nueva infracción", onDismiss = { showCreate = false }) { rut, local, address, detail ->
            db.insertar(Infraccion(0L, rut, local, address, detail, System.currentTimeMillis()))
            refresh()
            showCreate = false
        }
    }
    editing?.let { item ->
        InfraccionFormDialog("Modificar infracción", item, onDismiss = { editing = null }) { rut, local, address, detail ->
            db.actualizar(item.copy(rutInspector = rut, local = local, direccion = address, infraccion = detail))
            refresh()
            editing = null
        }
    }
    deleting?.let { item ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            icon = { Icon(Icons.Default.Delete, null, tint = Danger) },
            title = { Text("Eliminar infracción") },
            text = { Text("¿Deseas eliminar el folio ${item.folio}? Esta acción no se puede deshacer.") },
            confirmButton = {
                Button(onClick = { db.eliminar(item.folio); refresh(); deleting = null },
                    colors = ButtonDefaults.buttonColors(containerColor = Danger)) { Text("Eliminar") }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun HomeScreen(
    modifier: Modifier,
    records: List<Infraccion>,
    onEdit: (Infraccion) -> Unit,
    onDelete: (Infraccion) -> Unit,
    onShare: (Infraccion) -> Unit
) {
    LazyColumn(
        modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Box(
                Modifier.fillMaxWidth().height(138.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(listOf(PurpleDark, Purple, Color(0xFF9A83CF))))
                    .padding(20.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Column {
                    Text("MUNICIPALIDAD DE PELOTILLEHUE", color = Color.White.copy(alpha = .8f), fontSize = 11.sp)
                    Text("Registro de Infracciones", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text("Gestión de fiscalización comercial", color = Color.White.copy(alpha = .9f), fontSize = 13.sp)
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Infracciones registradas", fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    Text("Administra los registros comerciales", color = Color.Gray, fontSize = 12.sp)
                }
                Surface(color = PurpleSoft, shape = RoundedCornerShape(14.dp)) {
                    Text("${records.size}", Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        color = PurpleDark, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                }
            }
        }
        if (records.isEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(Modifier.fillMaxWidth().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.InsertDriveFile, null, tint = Purple, modifier = Modifier.size(44.dp))
                        Spacer(Modifier.height(10.dp))
                        Text("No existen infracciones", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("Pulsa + para registrar la primera infracción.", color = Color.Gray)
                    }
                }
            }
        } else {
            items(records, key = { it.folio }) { item ->
                InfraccionCard(item, onEdit, onDelete, onShare)
            }
        }
    }
}

@Composable
private fun InfraccionCard(
    item: Infraccion,
    onEdit: (Infraccion) -> Unit,
    onDelete: (Infraccion) -> Unit,
    onShare: (Infraccion) -> Unit
) {
    val date = remember(item.createdAt) {
        SimpleDateFormat("dd-MM-yyyy • HH:mm", Locale.getDefault()).format(Date(item.createdAt))
    }
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(20.dp), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Folio ${item.folio}", Modifier.weight(1f), color = PurpleDark,
                    fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text(date, color = Color.Gray, fontSize = 11.sp)
            }
            HorizontalDivider()
            Text("Inspector: ${item.rutInspector}")
            Text("Local: ${item.local}")
            Text("Dirección: ${item.direccion}")
            Text("Infracción: ${item.infraccion}")
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = { onShare(item) }) {
                    Icon(Icons.Default.Share, null); Spacer(Modifier.width(4.dp)); Text("Compartir")
                }
                TextButton(onClick = { onEdit(item) }) {
                    Icon(Icons.Default.Edit, null); Spacer(Modifier.width(4.dp)); Text("Editar")
                }
                TextButton(onClick = { onDelete(item) }) {
                    Icon(Icons.Default.Delete, null, tint = Danger); Spacer(Modifier.width(4.dp)); Text("Eliminar", color = Danger)
                }
            }
        }
    }
}

@Composable
private fun InfraccionFormDialog(
    title: String,
    initial: Infraccion? = null,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit
) {
    var rut by remember(initial) { mutableStateOf(initial?.rutInspector.orEmpty()) }
    var local by remember(initial) { mutableStateOf(initial?.local.orEmpty()) }
    var address by remember(initial) { mutableStateOf(initial?.direccion.orEmpty()) }
    var detail by remember(initial) { mutableStateOf(initial?.infraccion.orEmpty()) }
    val rutValid = RutValidator.isValid(rut)
    val valid = listOf(rut, local, address, detail).all { it.isNotBlank() } &&
        rutValid && local.length <= 120 && address.length <= 250 && detail.length <= 2000

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = rut,
                    onValueChange = { if (it.length <= 12) rut = it },
                    label = { Text("RUT inspector") },
                    singleLine = true,
                    isError = rut.isNotBlank() && !rutValid,
                    supportingText = {
                        if (rut.isNotBlank() && !rutValid) {
                            Text("Ingresa un RUT chileno válido, por ejemplo 12.345.678-5")
                        }
                    }
                )
                OutlinedTextField(local, { local = it }, label = { Text("Local comercial") }, singleLine = true)
                OutlinedTextField(address, { address = it }, label = { Text("Dirección") }, singleLine = true)
                OutlinedTextField(detail, { detail = it }, label = { Text("Infracción cometida") }, minLines = 2)
            }
        },
        confirmButton = {
            Button(onClick = { onSave(rut.trim(), local.trim(), address.trim(), detail.trim()) },
                enabled = valid, colors = ButtonDefaults.buttonColors(containerColor = Purple)) {
                Text("Guardar")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
private fun StatsScreen(modifier: Modifier, records: List<Infraccion>) {
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Text("Estadísticas", fontSize = 29.sp, fontWeight = FontWeight.Bold, color = PurpleDark)
            Text("Resumen de los registros almacenados", color = Color.Gray)
        }
        item {
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Purple),
                shape = RoundedCornerShape(24.dp)) {
                Column(Modifier.padding(22.dp)) {
                    Text("Total de infracciones", color = Color.White.copy(alpha = .8f))
                    Text("${records.size}", fontSize = 48.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("registros guardados localmente", color = Color.White.copy(alpha = .8f))
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(18.dp)) {
                    Text("Tecnologías utilizadas", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("• Kotlin y Jetpack Compose")
                    Text("• SQLite / SQLiteOpenHelper")
                    Text("• ContentProvider privado")
                    Text("• Android Intents para compartir")
                }
            }
        }
    }
}

@Composable
private fun ConfigScreen(modifier: Modifier) {
    Column(modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Configuración", fontSize = 29.sp, fontWeight = FontWeight.Bold, color = PurpleDark)
        Text("Información técnica de la aplicación", color = Color.Gray)
        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text("Municipalidad de Pelotillehue", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                HorizontalDivider()
                Text("Aplicación: Registro de Infracciones Comerciales")
                Text("Persistencia: SQLite local")
                Text("Proveedor: InfraccionContentProvider (no exportado)")
                Text("Lenguaje: Kotlin")
                Text("Interfaz: Jetpack Compose + Material 3")
                Text("Versión: 1.1.0")
            }
        }
        Text("Los registros se almacenan localmente. Evita compartir datos personales con destinatarios no autorizados.",
            color = Color.Gray, fontSize = 12.sp)
    }
}
