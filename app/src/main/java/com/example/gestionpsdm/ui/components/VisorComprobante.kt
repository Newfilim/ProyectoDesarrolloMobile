package com.example.gestionpsdm.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.gestionpsdm.model.Pago
import com.example.gestionpsdm.remote.client.mensaje
import com.example.gestionpsdm.viewmodel.ComprobantesViewModel

@Composable
fun VisorComprobante(pago: Pago, vm: ComprobantesViewModel) {
    if (pago.comprobante == null) return
    var abierto by remember(pago) { mutableStateOf(false) }
    var error by remember(pago) { mutableStateOf<String?>(null) }
    var imagen by remember(pago) { mutableStateOf<ByteArray?>(null) }
    TextButton(onClick = { abierto = !abierto }) { Text(if (abierto) "Cerrar comprobante" else "Ver comprobante") }
    LaunchedEffect(abierto, pago) {
        imagen = null
        error = null
        if (abierto) try { imagen = vm.descargar(pago) } catch (e: Exception) { error = e.mensaje() }
    }
    if (abierto) {
        val bytes = imagen
        if (bytes != null) {
            val contexto = LocalContext.current
            val solicitud = remember(bytes) { ImageRequest.Builder(contexto).data(bytes)
                .memoryCachePolicy(CachePolicy.DISABLED).diskCachePolicy(CachePolicy.DISABLED).build() }
            AsyncImage(solicitud, "Comprobante de pago", Modifier.fillMaxWidth().height(300.dp), contentScale = ContentScale.Fit)
        } else if (error != null) Text(error.orEmpty()) else CircularProgressIndicator()
    }
}
