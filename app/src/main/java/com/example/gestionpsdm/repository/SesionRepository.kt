package com.example.gestionpsdm.repository

import com.example.gestionpsdm.model.Usuario
import com.example.gestionpsdm.remote.client.contenido
import com.example.gestionpsdm.remote.dto.modelo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import retrofit2.HttpException
import java.io.IOException
import java.util.UUID

class Sesion internal constructor(val usuario: Usuario, internal val token: String, val vence: Long) {
    val clave = UUID.randomUUID().toString()
}

class SesionRepository(private val auth: AuthRemoteRepository, private val reloj: () -> Long) {
    companion object {
        val compartida by lazy {
            SesionRepository(AuthRemoteRepository(com.example.gestionpsdm.remote.client.RetrofitClient.authApi),
                android.os.SystemClock::elapsedRealtime)
        }
    }
    private val actual = MutableStateFlow<Sesion?>(null)
    val sesion = actual.asStateFlow()

    suspend fun iniciar(correo: String, contrasena: String) {
        val login = auth.login(correo, contrasena).contenido()
        require(login.tipoToken == "Bearer" && login.token.isNotBlank() && login.expiraEn in 1..(Long.MAX_VALUE / 2000))
        val vence = reloj() + login.expiraEn * 1000
        val inicial = login.usuario.modelo()
        val usuario = auth.obtenerUsuarioActual(login.token).contenido().modelo()
        require(usuario.id == inicial.id && usuario.rol == inicial.rol && usuario.activo)
        actual.value = Sesion(usuario, login.token, vence)
    }

    fun tokenVigente(esperada: Sesion): String {
        if (actual.value !== esperada || reloj() >= esperada.vence) {
            cerrar(esperada)
            throw IOException("Sesión finalizada")
        }
        return esperada.token
    }

    suspend fun validar(esperada: Sesion) {
        try {
            val vigente = auth.obtenerUsuarioActual(tokenVigente(esperada)).contenido().modelo()
            if (!vigente.activo || vigente.id != esperada.usuario.id || vigente.rol != esperada.usuario.rol) cerrar(esperada)
        } catch (e: HttpException) {
            if (e.code() == 401) cerrar(esperada)
            throw e
        }
    }

    fun cerrar(esperada: Sesion) { actual.compareAndSet(esperada, null) }
}
