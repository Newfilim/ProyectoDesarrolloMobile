package com.example.gestionpsdm.model

data class Reserva(
    val id: String,
    val idUsuario: String,
    val idEspacio: String,
    val fecha: String,
    val horaInicio: String,
    val horaFin: String,
    val estado: EstadoReserva,
    val nombreUsuario: String,
    val nombreEspacio: String,
    val pago: Pago?,
    val inicioUtc: String,
    val finUtc: String
) {
    fun estaPendiente(): Boolean{
        if(estado == EstadoReserva.PENDIENTE){
            return true
        }
        return false
    }

}
