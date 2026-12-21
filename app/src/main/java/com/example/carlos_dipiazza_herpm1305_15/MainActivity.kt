package com.example.carlos_dipiazza_herpm1305_15

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.carlos_dipiazza_herpm1305_15.data.DatabaseHelper
import com.example.carlos_dipiazza_herpm1305_15.model.Infraccion

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val db = DatabaseHelper(this)
        setContent { MaterialTheme { InfraccionesScreen(db) } }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InfraccionesScreen(db: DatabaseHelper) {
    var records by remember { mutableStateOf(db.listar()) }
    var showForm by remember { mutableStateOf(false) }
    var rut by remember { mutableStateOf("") }
    var local by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var detail by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<Infraccion?>(null) }

    fun refresh() { records = db.listar() }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Registro de Infracciones") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                selected = null; rut = ""; local = ""; address = ""; detail = ""; showForm = true
            }) { Text("+") }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            Text("Municipalidad de Pelotillehue", style = MaterialTheme.typography.titleMedium)
            Text("Registros guardados: ${records.size}")
            Spacer(Modifier.height(12.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(records, key = { it.folio }) { item ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp)) {
                            Text("Folio ${item.folio}", style = MaterialTheme.typography.titleMedium)
                            Text("Inspector: ${item.rutInspector}")
                            Text("Local: ${item.local}")
                            Text("Dirección: ${item.direccion}")
                            Text("Infracción: ${item.infraccion}")
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(onClick = {
                                    selected = item
                                    rut = item.rutInspector; local = item.local
                                    address = item.direccion; detail = item.infraccion
                                    showForm = true
                                }) { Text("Editar") }
                                TextButton(onClick = { db.eliminar(item.folio); refresh() }) {
                                    Text("Eliminar")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        AlertDialog(
            onDismissRequest = { showForm = false },
            title = { Text(if (selected == null) "Nueva infracción" else "Editar infracción") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(rut, { rut = it }, label = { Text("RUT inspector") })
                    OutlinedTextField(local, { local = it }, label = { Text("Local comercial") })
                    OutlinedTextField(address, { address = it }, label = { Text("Dirección") })
                    OutlinedTextField(detail, { detail = it }, label = { Text("Detalle de infracción") })
                }
            },
            confirmButton = {
                TextButton(
                    enabled = listOf(rut, local, address, detail).all { it.isNotBlank() },
                    onClick = {
                        val old = selected
                        val item = Infraccion(
                            folio = old?.folio ?: 0L,
                            rutInspector = rut.trim(), local = local.trim(),
                            direccion = address.trim(), infraccion = detail.trim(),
                            createdAt = old?.createdAt ?: System.currentTimeMillis()
                        )
                        if (old == null) db.insertar(item) else db.actualizar(item)
                        refresh(); showForm = false
                    }
                ) { Text("Guardar") }
            },
            dismissButton = { TextButton(onClick = { showForm = false }) { Text("Cancelar") } }
        )
    }
}
