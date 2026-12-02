package com.example.gestionpsdm.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gestionpsdm.model.Ingreso
import com.example.gestionpsdm.repository.FinanzasRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class IngresoViewModel(
    private val repository: FinanzasRepository
) : PantallaRemotaViewModel<List<Ingreso>>() {
    override suspend fun leer() = repository.ingresos()

    fun registrarIngreso(
        descripcion: String,
        monto: String,
        fecha: String,
        onResultado: (String?) -> Unit
    ) {



        // Validar descripción
        if (descripcion.trim().length !in 1..250) {
            onResultado("Ingresa una descripción de 1 a 250 caracteres.")
            return
        }

        // Validar monto
        val montoNumerico = monto.toLongOrNull()

        if (montoNumerico == null || montoNumerico <= 0) {
            onResultado("Ingresa un monto entero mayor que cero.")
            return
        }

        // Validar fecha
        val patronFecha = Regex("""\d{2}/\d{2}/\d{4}""")

        if (!patronFecha.matches(fecha)) {
            onResultado("La fecha debe tener formato DD/MM/AAAA.")
            return
        }

        val formato = SimpleDateFormat(
            "dd/MM/yyyy",
            Locale.forLanguageTag("es-CL")
        )

        formato.timeZone = java.util.TimeZone.getTimeZone("America/Santiago")
        formato.isLenient = false

        val fechaIngresada = try {
            formato.parse(fecha)
        } catch (e: Exception) {
            null
        }

        if (fechaIngresada == null) {
            onResultado("Ingresa una fecha válida.")
            return
        }

        if (fechaIngresada.after(Date())) {
            onResultado("No puedes registrar ingresos con fecha futura.")
            return
        }

        modificar(onResultado) { repository.agregarIngreso(descripcion, montoNumerico, fecha) }
    }
}
