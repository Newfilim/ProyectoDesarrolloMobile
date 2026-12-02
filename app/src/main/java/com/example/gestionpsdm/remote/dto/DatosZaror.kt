package com.example.gestionpsdm.remote.dto

import com.example.gestionpsdm.model.*
import com.example.gestionpsdm.utils.FechasApi
import com.example.gestionpsdm.utils.HorariosReserva

private val patronId = Regex("[a-fA-F0-9]{24}")
fun String.idMongo() = also { require(patronId.matches(it)) }
private fun String.texto() = also { require(it.isNotBlank()) }

fun UsuarioResponse.modelo() = Usuario(id.idMongo(), nombre.texto(), correo.texto(), RolUsuario.valueOf(rol), requireNotNull(activo))

data class CrearUsuario(val nombre: String, val correo: String, val contrasena: String, val rol: RolUsuario)
data class EditarUsuario(val nombre: String, val correo: String)
data class EstadoUsuario(val activo: Boolean)
data class EstadoEspacio(val habilitado: Boolean)
data class EspacioResponse(val id: String, val nombre: String, val capacidadMaxima: Int?, val habilitado: Boolean?) {
    fun modelo() = Espacio(id.idMongo(), nombre.texto(), requireNotNull(capacidadMaxima), requireNotNull(habilitado))
}

data class BloqueResponse(val inicio: String, val fin: String, val disponible: Boolean?) {
    fun modelo(habilitado: Boolean): BloqueHorario {
        val libre = requireNotNull(disponible)
        val desde = FechasApi.instante(inicio)
        val hasta = FechasApi.instante(fin)
        require(hasta.after(desde))
        return BloqueHorario(desde, hasta, habilitado && libre && desde.time > System.currentTimeMillis(), inicio, fin)
    }
}
data class DisponibilidadResponse(val espacioId: String, val fechaOperativa: String, val habilitado: Boolean?, val bloques: List<BloqueResponse>)
data class SolicitudReserva(val espacioId: String, val fechaOperativa: String, val inicio: String, val fin: String)
data class PagoEmbebido(val estado: EstadoPago, val comprobanteUrl: String?) {
    fun modelo(id: String): Pago {
        require(comprobanteUrl == null || comprobanteUrl == "/api/pagos/$id/comprobante")
        return Pago(id, requireNotNull(estado), comprobanteUrl)
    }
}
data class ReservaResponse(
    val id: String, val usuarioId: String, val nombreUsuario: String, val espacioId: String,
    val nombreEspacio: String, val fechaOperativa: String, val inicio: String, val fin: String,
    val estado: EstadoReserva, val pago: PagoEmbebido?
) {
    fun modelo(): Reserva {
        require(estado != EstadoReserva.APROBADA || pago != null)
        return Reserva(id.idMongo(), usuarioId.idMongo(), espacioId.idMongo(), FechasApi.legible(fechaOperativa),
            HorariosReserva.hora(FechasApi.instante(inicio)), HorariosReserva.hora(FechasApi.instante(fin)),
            requireNotNull(estado), nombreUsuario.texto(), nombreEspacio.texto(), pago?.modelo(id), inicio, fin)
    }
}

data class PagoResponse(
    val reservaId: String, val usuarioId: String, val nombreUsuario: String, val espacioId: String,
    val nombreEspacio: String, val fechaOperativa: String, val inicio: String, val fin: String,
    val estadoReserva: EstadoReserva, val estadoPago: EstadoPago, val comprobanteUrl: String?
) {
    fun reserva() = ReservaResponse(reservaId, usuarioId, nombreUsuario, espacioId, nombreEspacio,
        fechaOperativa, inicio, fin, estadoReserva, PagoEmbebido(estadoPago, comprobanteUrl)).modelo()
}

data class CrearIngreso(val descripcion: String, val monto: Long, val fecha: String)
data class CrearGasto(val descripcion: String, val monto: Long, val fecha: String, val categoria: CategoriaGasto)
data class IngresoResponse(val id: String, val descripcion: String, val monto: Long?, val fecha: String) {
    fun modelo() = Ingreso(id.idMongo(), descripcion.texto(), requireNotNull(monto), FechasApi.legible(fecha))
}
data class GastoResponse(val id: String, val descripcion: String, val monto: Long?, val fecha: String, val categoria: CategoriaGasto) {
    fun modelo() = Gasto(id.idMongo(), descripcion.texto(), requireNotNull(monto), FechasApi.legible(fecha), requireNotNull(categoria))
}
data class ResumenResponse(val ingresos: Long?, val gastos: Long?, val balance: Long?)
data class CategoriaResponse(val categoria: CategoriaGasto, val total: Long?)
