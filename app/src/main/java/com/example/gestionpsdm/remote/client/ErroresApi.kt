package com.example.gestionpsdm.remote.client

import com.google.gson.JsonParser
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

fun <T> Response<T>.contenido(): T {
    if (!isSuccessful) throw HttpException(this)
    return requireNotNull(body())
}

fun Exception.mensaje(escritura: Boolean = false): String {
    if (this is CancellationException) throw this
    if (this is com.example.gestionpsdm.repository.ArchivoInvalido) return message.orEmpty()
    val codigo = (this as? HttpException)?.code()
    if (escritura && (codigo == null || codigo >= 500)) {
        return "Resultado incierto. Actualiza y verifica el registro antes de volver a enviarlo."
    }
    if (this is HttpException) {
        val mensaje = runCatching {
            JsonParser.parseString(response()?.errorBody()?.string()).asJsonObject["mensaje"].asString
        }.getOrNull()
        return mensaje?.takeIf { it.isNotBlank() } ?: when (codigo) {
            400 -> "Revisa los datos enviados."
            401 -> "Credenciales o sesión inválidas."
            403 -> "Tu cuenta no tiene permiso."
            404 -> "El recurso ya no está disponible."
            409 -> "Conflicto con el estado actual. Actualiza los datos."
            413 -> "La imagen supera los 10 MiB."
            415 -> "Se requiere un archivo JPEG o PNG."
            else -> "Servicio no disponible (HTTP $codigo)."
        }
    }
    return if (this is IOException) "No se pudo conectar con el servicio."
    else "La respuesta del servicio es incompatible."
}
