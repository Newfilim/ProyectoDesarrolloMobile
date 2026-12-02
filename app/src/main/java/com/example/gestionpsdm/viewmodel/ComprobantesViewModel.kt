package com.example.gestionpsdm.viewmodel

import android.net.Uri
import com.example.gestionpsdm.model.*
import com.example.gestionpsdm.repository.*

class ComprobantesViewModel(
    private val pagos: PagosRoomRepository,
    private val reservas: ReservasRoomRepository,
    private val rol: RolUsuario
) : PantallaRemotaViewModel<List<Reserva>>() {
    override suspend fun leer() = if (rol == RolUsuario.TESORERIA) pagos.pagos() else reservas.propias()
    fun guardarComprobante(id: String, uri: Uri, terminado: () -> Unit = {}) =
        modificar({ terminado() }) { pagos.subir(id, uri) }

    fun actualizarEstadoPago(id: String, estado: EstadoPago, resultado: (String?) -> Unit = {}) =
        modificar(resultado) { pagos.revisar(id, estado) }

    suspend fun descargar(pago: Pago) = pagos.descargar(pago)
}
