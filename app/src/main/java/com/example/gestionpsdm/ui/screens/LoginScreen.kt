package com.example.gestionpsdm.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.gestionpsdm.R
import com.example.gestionpsdm.model.Usuario
import com.example.gestionpsdm.ui.components.MensajeError
import com.example.gestionpsdm.viewmodel.LoginViewModel
import androidx.compose.material3.Surface
import androidx.compose.ui.text.style.TextAlign

@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onInicioCorrecto: (Usuario) -> Unit,
    modifier: Modifier = Modifier
) {

    val estado by viewModel.estado.collectAsState()

    var mensajePrueba by remember {
        mutableStateOf<String?>(null)
    }

    var mostrarContrasena by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            12.dp,
            Alignment.CenterVertically
        )
    ) {

        Image(
            painter = painterResource(id = R.drawable.homeicon),
            contentDescription = "Ilustración de bienvenida",
            modifier = Modifier.size(140.dp)
        )

        Text(
            text = "Junta de Vecinos Zaror",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = "Inicia sesión para continuar",
            style = MaterialTheme.typography.bodyLarge
        )

        OutlinedTextField(
            value = estado.correo,
            enabled = !estado.cargando,
            onValueChange = {
                viewModel.actualizarCorreo(it)
            },
            label = {
                Text("Correo electrónico")
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email
            ),
            singleLine = true,
            isError = estado.errorCorreo != null,
            supportingText = {
                MensajeError(estado.errorCorreo)
            },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = estado.contrasena,
            enabled = !estado.cargando,
            onValueChange = {
                viewModel.actualizarContrasena(it)
            },
            label = {
                Text("Contraseña")
            },
            visualTransformation = if (mostrarContrasena) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            trailingIcon = {
                IconButton(
                    onClick = {
                        mostrarContrasena = !mostrarContrasena
                    },
                    modifier = Modifier.semantics {
                        contentDescription = if (mostrarContrasena) {
                            "Ocultar contraseña"
                        } else {
                            "Mostrar contraseña"
                        }
                    }
                ) {
                    Text(
                        text = if (mostrarContrasena) "🙈" else "👁"
                    )
                }
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password
            ),
            singleLine = true,
            isError = estado.errorContrasena != null,
            supportingText = {
                MensajeError(estado.errorContrasena)
            },
            modifier = Modifier.fillMaxWidth()
        )

        MensajeError(estado.errorGeneral)

        Button(
            onClick = {

                mensajePrueba = null

                viewModel.iniciarSesionRemota { respuesta ->

                    mensajePrueba =
                        "Autenticación correcta\n" +
                                "Nombre: ${respuesta.usuario.nombre}\n" +
                                "Rol: ${respuesta.usuario.rol}\n" +
                                "ID: ${respuesta.usuario.id}\n" +
                                "Duración de sesión: ${respuesta.expiraEn} segundos"
                }
            },
            enabled = !estado.cargando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (estado.cargando) {
                    "Iniciando sesión..."
                } else {
                    "Iniciar sesión"
                }
            )
        }
        mensajePrueba?.let { mensaje ->

            Text(
                text = mensaje,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Text(
            text = "Las cuentas son creadas por el administrador.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}