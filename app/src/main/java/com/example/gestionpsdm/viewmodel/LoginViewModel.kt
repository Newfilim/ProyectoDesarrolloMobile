
package com.example.gestionpsdm.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import com.example.gestionpsdm.model.LoginUiState
import com.example.gestionpsdm.model.Usuario
import com.example.gestionpsdm.repository.UsuariosDemoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import androidx.lifecycle.viewModelScope
import com.example.gestionpsdm.remote.dto.LoginResponse
import com.example.gestionpsdm.repository.AuthRemoteRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import java.io.IOException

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

    fun iniciarSesion(): Usuario? {

        if (!validarFormulario()) {
            return null
        }

        val datos = _estado.value

        val usuario = UsuariosDemoRepository.iniciarSesion(
            datos.correo,
            datos.contrasena
        )

        if (usuario == null) {
            _estado.value = _estado.value.copy(
                errorGeneral = "Correo o contraseña incorrectos"
            )
        }

        return usuario
    }


    fun iniciarSesionRemota(
        onExito: (LoginResponse) -> Unit
    ) {
        if (solicitudLogin?.isActive == true) {
            return
        }

        if (!validarFormulario()) {
            return
        }

        val datos = _estado.value

        solicitudLogin = viewModelScope.launch {

            _estado.value = _estado.value.copy(
                cargando = true
            )

            try {

                val respuesta = AuthRemoteRepository.login(
                    datos.correo.trim(),
                    datos.contrasena
                )

                val resultado = respuesta.body()

                if (respuesta.isSuccessful && resultado != null) {

                    _estado.value = _estado.value.copy(
                        contrasena = "",
                        errorGeneral = null
                    )

                    onExito(resultado)

                } else {

                    val mensaje = when (respuesta.code()) {
                        400 -> "Datos de inicio de sesión inválidos"
                        401 -> "Correo o contraseña incorrectos"
                        403 -> "Acceso denegado"
                        503 -> "Servicio temporalmente no disponible"
                        else -> "No se pudo iniciar sesión"
                    }

                    _estado.value = _estado.value.copy(
                        errorGeneral = mensaje
                    )
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: IOException) {

                _estado.value = _estado.value.copy(
                    errorGeneral = "No se pudo conectar con el servidor"
                )

            } catch (e: Exception) {

                _estado.value = _estado.value.copy(
                    errorGeneral = "Error inesperado al iniciar sesión"
                )

            } finally {

                _estado.value = _estado.value.copy(
                    cargando = false
                )
            }
        }
    }


}
