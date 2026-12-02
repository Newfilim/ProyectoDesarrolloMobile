package com.example.gestionpsdm.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object FechasApi {
    private fun formato(patron: String, zona: String) = SimpleDateFormat(patron, Locale.ROOT).apply {
        isLenient = false
        timeZone = TimeZone.getTimeZone(zona)
    }

    fun instante(texto: String): Date {
        val formato = formato("yyyy-MM-dd'T'HH:mm:ss'Z'", "UTC")
        val fecha = requireNotNull(formato.parse(texto))
        require(formato.format(fecha) == texto)
        return fecha
    }

    fun aIso(fecha: String): String {
        val local = formato("dd/MM/yyyy", "America/Santiago")
        val dia = requireNotNull(local.parse(fecha))
        require(local.format(dia) == fecha)
        return formato("yyyy-MM-dd", "America/Santiago").format(dia)
    }

    fun legible(iso: String): String {
        val formato = formato("yyyy-MM-dd", "America/Santiago")
        val dia = requireNotNull(formato.parse(iso))
        require(formato.format(dia) == iso)
        return HorariosReserva.fecha(dia)
    }
}
