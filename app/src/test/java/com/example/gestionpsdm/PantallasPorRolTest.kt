package com.example.gestionpsdm

import com.example.gestionpsdm.model.*
import com.example.gestionpsdm.repository.*
import com.example.gestionpsdm.viewmodel.*
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.mockk.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class PantallasPorRolTest : FunSpec({
    val id = "000000000000000000000051"

    test("Editar las credenciales limpia solo el error del campo modificado") {
        probarViewModel({ LoginViewModel() }) { vm ->
            vm.estado.value shouldBe LoginUiState()
            vm.iniciarSesionRemota()
            vm.estado.value shouldBe LoginUiState(errorCorreo = "El correo es obligatorio",
                errorContrasena = "La contraseña es obligatoria")
            vm.actualizarCorreo("vecino@example.invalid")
            vm.estado.value.errorCorreo shouldBe null
            vm.estado.value.errorContrasena shouldBe "La contraseña es obligatoria"
            vm.actualizarContrasena("sintética")
            vm.estado.value shouldBe LoginUiState(correo = "vecino@example.invalid", contrasena = "sintética")
        }
    }

    test("Administración distingue aprobar, rechazar y rechazar por impago") {
        val repo = mockk<ReservasRoomRepository>()
        coEvery { repo.todas() } returns Lectura(emptyList())
        coJustRun { repo.aprobar(id) }
        coJustRun { repo.rechazar(id) }
        coEvery { repo.rechazarImpago(id) } throws IOException()
        probarViewModel({ GestionReservasViewModelFactory(repo).create(GestionReservasViewModel::class.java) }) { vm ->
            val resultados = mutableListOf<Boolean>()
            vm.actualizar()
            runCurrent()
            vm.cambiarEstado(id, EstadoReserva.APROBADA) { resultados.add(it) }
            runCurrent()
            vm.cambiarEstado(id, EstadoReserva.RECHAZADA) { resultados.add(it) }
            runCurrent()
            vm.rechazarImpago(id) { resultados.add(it) }
            runCurrent()

            resultados shouldBe listOf(true, true, false)
            coVerifySequence {
                repo.todas()
                repo.aprobar(id)
                repo.todas()
                repo.rechazar(id)
                repo.todas()
                repo.rechazarImpago(id)
                repo.todas()
            }
        }
    }

    test("Tesorería confirma el comprobante y actualiza su bandeja de revisión") {
        val pagos = mockk<PagosRoomRepository>()
        val reservas = mockk<ReservasRoomRepository>()
        coEvery { pagos.pagos() } returns Lectura(emptyList())
        coJustRun { pagos.revisar(id, EstadoPago.CONFIRMADO) }
        probarViewModel({ ComprobantesViewModel(pagos, reservas, RolUsuario.TESORERIA) }) { vm ->
            val avisos = mutableListOf<String?>()
            vm.actualizar()
            runCurrent()
            vm.actualizarEstadoPago(id, EstadoPago.CONFIRMADO) { avisos.add(it) }
            runCurrent()

            avisos shouldBe listOf(null)
            vm.pantalla.value.aviso shouldBe "Cambio confirmado por el servidor."
            coVerifySequence { pagos.pagos(); pagos.revisar(id, EstadoPago.CONFIRMADO); pagos.pagos() }
            confirmVerified(reservas)
        }
    }

    test("El residente adjunta un comprobante a su reserva y puede volver a descargarlo") {
        val pagos = mockk<PagosRoomRepository>()
        val reservas = mockk<ReservasRoomRepository>()
        val uri = mockk<android.net.Uri>()
        val pago = Pago(id, EstadoPago.EN_REVISION, "/api/pagos/$id/comprobante")
        val reserva = Reserva(id, id, id, "29/02/2024", "11:00", "12:00", EstadoReserva.APROBADA,
            "Vecino", "Sala", pago, "2024-02-29T14:00:00Z", "2024-02-29T15:00:00Z")
        coEvery { reservas.propias() } returnsMany listOf(
            Lectura(listOf(reserva.copy(pago = pago.copy(estado = EstadoPago.PENDIENTE, comprobante = null)))),
            Lectura(listOf(reserva))
        )
        coEvery { pagos.subir(id, uri) } returns reserva
        coEvery { pagos.descargar(pago) } returns byteArrayOf(8, 9)
        probarViewModel({ ComprobantesViewModel(pagos, reservas, RolUsuario.RESIDENTE) }) { vm ->
            vm.actualizar()
            runCurrent()
            var terminados = 0
            vm.guardarComprobante(id, uri) { terminados++ }
            runCurrent()

            terminados shouldBe 1
            vm.pantalla.value.datos shouldBe listOf(reserva)
            vm.descargar(pago).toList() shouldBe listOf<Byte>(8, 9)
            coVerify(exactly = 1) { pagos.subir(id, uri) }
            coVerify(exactly = 0) { pagos.pagos() }
        }
    }
})
