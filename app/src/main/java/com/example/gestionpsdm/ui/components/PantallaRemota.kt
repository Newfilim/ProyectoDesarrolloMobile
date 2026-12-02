package com.example.gestionpsdm.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.gestionpsdm.viewmodel.PantallaRemotaViewModel
import java.text.DateFormat
import java.util.Date

@Composable
fun <T> PantallaRemota(vm: PantallaRemotaViewModel<T>, contenido: @Composable (T) -> Unit) {
    val estado by vm.pantalla.collectAsState()
    LaunchedEffect(vm) { vm.actualizar() }
    Column {
        estado.aviso?.let { Text(it) }
        estado.guardado?.let { Text("Datos guardados el " + DateFormat.getDateTimeInstance().format(Date(it)) + ". Solo lectura.") }
        if (estado.ocupado) LinearProgressIndicator(Modifier.fillMaxWidth())
        else TextButton(onClick = vm::actualizar) { Text("Actualizar") }
        estado.datos?.let { contenido(it) }
    }
}
