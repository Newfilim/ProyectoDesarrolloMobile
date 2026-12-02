package com.example.gestionpsdm.model

data class Pago(val idReserva: String, val estado: EstadoPago, val comprobante: String?) {
    fun estaConfirmado() = estado == EstadoPago.CONFIRMADO
    fun permiteEnvio() = estado == EstadoPago.PENDIENTE || estado == EstadoPago.RECHAZADO
}
