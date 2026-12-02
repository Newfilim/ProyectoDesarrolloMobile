package com.example.gestionpsdm.viewmodel

import android.util.Patterns
import com.example.gestionpsdm.model.*
import com.example.gestionpsdm.remote.dto.*
import com.example.gestionpsdm.repository.*

class GestionUsuariosViewModel(private val repository: UsuariosRepository) : PantallaRemotaViewModel<List<Usuario>>() {
    override suspend fun leer() = Lectura(repository.usuarios())

    fun guardar(id: String?, nombre: String, correo: String, clave: String, rol: RolUsuario, resultado: (String?) -> Unit) {
        val nombreLimpio = nombre.trim()
        val correoLimpio = correo.trim()
        if (nombreLimpio.length !in 1..100 || correoLimpio.length > 254 || !Patterns.EMAIL_ADDRESS.matcher(correoLimpio).matches()) {
            resultado("Revisa el nombre y el correo.")
            return
        }
        if (id == null) {
            // Rechazar caracteres de control sin modificar la contraseña.
            for (caracter in clave) {
                if (caracter.isISOControl()) {
                    resultado("La contraseña no puede contener tabulaciones, saltos de línea ni otros caracteres de control.")
                    return
                }
            }
        }
        if (id == null && (clave.isBlank() || clave.codePointCount(0, clave.length) < 8 || clave.toByteArray().size > 72)) {
            resultado("La contraseña debe tener al menos 8 caracteres y hasta 72 bytes UTF-8.")
            return
        }
        modificar(resultado) {
            if (id == null) repository.crear(CrearUsuario(nombreLimpio, correoLimpio, clave, rol))
            else repository.editar(id, EditarUsuario(nombreLimpio, correoLimpio))
        }
    }
    fun cambiarEstadoUsuario(id: String, activo: Boolean) = modificar { repository.estado(id, activo) }
}
