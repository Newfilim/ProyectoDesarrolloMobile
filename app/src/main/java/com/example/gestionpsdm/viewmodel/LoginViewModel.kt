package com.example.gestionpsdm.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import com.example.gestionpsdm.model.LoginUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import androidx.lifecycle.viewModelScope
import com.example.gestionpsdm.repository.SesionRepository
import com.example.gestionpsdm.remote.client.mensaje
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class LoginViewModel : ViewModel() {

    private val _estado = MutableStateFlow(LoginUiState())

    val estado: StateFlow<LoginUiState> = _estado

    private var solicitudLogin: Job? = null

    fun actualizarCorreo(nuevoCorreo: String) {
        _estado.value = _estado.value.copy(
            correo = nuevoCorreo,
            errorCorreo = null,
            errorGeneral = null
        )
    }

    fun actualizarContrasena(nuevaContrasena: String) {
        _estado.value = _estado.value.copy(
            contrasena = nuevaContrasena,
            errorContrasena = null,
            errorGeneral = null
        )
    }

    private fun validarFormulario(): Boolean {

        val datos = _estado.value

        var errorCorreo: String? = null
        var errorContrasena: String? = null

        if (datos.correo.isBlank()) {
            errorCorreo = "El correo es obligatorio"
        } else if (!Patterns.EMAIL_ADDRESS.matcher(
                datos.correo.trim()
            ).matches()
        ) {
            errorCorreo = "Ingrese un correo válido"
        }

        if (datos.contrasena.isBlank()) {
            errorContrasena = "La contraseña es obligatoria"
        }

        _estado.value = datos.copy(
            errorCorreo = errorCorreo,
            errorContrasena = errorContrasena,
            errorGeneral = null
        )

        return errorCorreo == null && errorContrasena == null
    }

    fun iniciarSesionRemota() {
        if (solicitudLogin?.isActive == true || !validarFormulario()) return
        val datos = _estado.value
        solicitudLogin = viewModelScope.launch {
            _estado.value = datos.copy(cargando = true)
            try {
                SesionRepository.compartida.iniciar(datos.correo.trim(), datos.contrasena)
                _estado.value = LoginUiState()
            } catch (e: Exception) {
                _estado.value = _estado.value.copy(errorGeneral = e.mensaje())
            } finally {
                _estado.value = _estado.value.copy(cargando = false)
            }
        }
    }
}
