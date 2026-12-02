package com.example.gestionpsdm.repository

import android.content.ContentResolver
import android.graphics.BitmapFactory
import android.net.Uri
import com.example.gestionpsdm.model.*
import com.example.gestionpsdm.remote.api.ReservasApi
import com.example.gestionpsdm.remote.dto.idMongo
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream
import java.io.InputStream

class ArchivoInvalido(mensaje: String) : Exception(mensaje)

class PagosRoomRepository(
    private val api: ReservasApi, private val cache: CacheRepository, private val resolver: ContentResolver
) {
    suspend fun pagos() = cache.leer("pagos", object : TypeToken<List<Reserva>>() {}) {
        api.pagos().map { it.reserva() }
    }

    private fun leerImagen(entrada: InputStream): ByteArray {
        val salida = ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        while (true) {
            val leidos = entrada.read(buffer)
            if (leidos < 0) break
            if (salida.size() + leidos > 10 * 1024 * 1024) throw ArchivoInvalido("La imagen supera los 10 MiB.")
            salida.write(buffer, 0, leidos)
        }
        return salida.toByteArray()
    }

    suspend fun subir(id: String, uri: Uri) = withContext(Dispatchers.IO) {
        val bytes = try {
            resolver.openInputStream(uri)?.use(::leerImagen) ?: throw ArchivoInvalido("No se pudo abrir la imagen.")
        } catch (e: java.io.IOException) { throw ArchivoInvalido("No se pudo leer la imagen seleccionada.") }
        catch (e: SecurityException) { throw ArchivoInvalido("El permiso para leer la imagen ya no está vigente.") }
        val opciones = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opciones)
        val tipo = opciones.outMimeType
        if (opciones.outWidth <= 0 || opciones.outHeight <= 0 || tipo !in listOf("image/jpeg", "image/png"))
            throw ArchivoInvalido("Selecciona una imagen JPEG o PNG válida.")
        val nombre = if (tipo == "image/png") "comprobante.png" else "comprobante.jpg"
        val parte = MultipartBody.Part.createFormData("archivo", nombre, bytes.toRequestBody(tipo.toMediaType()))
        api.subir(id, parte).modelo()
    }

    suspend fun descargar(pago: Pago): ByteArray = withContext(Dispatchers.IO) {
        val id = pago.idReserva.idMongo()
        require(pago.comprobante == "/api/pagos/$id/comprobante")
        api.descargar(id).use { cuerpo -> cuerpo.byteStream().use(::leerImagen) }
    }

    suspend fun revisar(id: String, estado: EstadoPago) {
        if (estado == EstadoPago.CONFIRMADO) api.confirmarPago(id).reserva()
        else api.rechazarPago(id).reserva()
    }
}
