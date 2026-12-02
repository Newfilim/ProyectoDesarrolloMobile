package com.example.gestionpsdm

import com.example.gestionpsdm.model.*
import com.example.gestionpsdm.repository.*
import com.example.gestionpsdm.viewmodel.*
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.mockk.*
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import java.io.IOException
import java.time.Instant
import java.util.Date

private const val espacio = "000000000000000000000041"
private const val dia = "04/12/2099"
private fun bloque(inicio: String, fin: String) = BloqueHorario(
    Date.from(Instant.parse(inicio)), Date.from(Instant.parse(fin)), true, inicio, fin
)

@OptIn(ExperimentalCoroutinesApi::class)
class SolicitudesReservaTest : FunSpec({
    val primero = bloque("2099-12-04T13:00:00Z", "2099-12-04T14:00:00Z")
    val segundo = bloque("2099-12-04T14:00:00Z", "2099-12-04T15:00:00Z")

    test("Cambiar de fecha descarta una respuesta anterior que llega tarde") {
        val repo = mockk<ReservasRoomRepository>()
        val anterior = CompletableDeferred<List<BloqueHorario>>()
        coEvery { repo.disponibilidad(espacio, "2099-12-03") } coAnswers { anterior.await() }
        coEvery { repo.disponibilidad(espacio, "2099-12-04") } returns listOf(primero)
        probarViewModel({ ReservaViewModel(repo) }) { vm ->
            launch { vm.observarFecha(espacio, "03/12/2099") }
            runCurrent()
            vm.estado.value.cargando shouldBe true
            vm.observarFecha(espacio, dia)
            anterior.complete(emptyList())
            runCurrent()

            vm.estado.value shouldBe ReservaFormularioUiState(fecha = dia, bloques = listOf(primero), cargando = false)
            vm.observarFecha(espacio, null)
            vm.estado.value shouldBe ReservaFormularioUiState(fecha = null, cargando = false)
        }
    }

    test("Una solicitud continua envía los extremos UTC una vez y vuelve a leer el calendario") {
        val repo = mockk<ReservasRoomRepository>()
        coEvery { repo.disponibilidad(espacio, "2099-12-04") } returnsMany listOf(
            listOf(primero, segundo), listOf(primero.copy(disponible = false), segundo.copy(disponible = false))
        )
        coJustRun { repo.solicitar(espacio, dia, "2099-12-04T13:00:00Z", "2099-12-04T15:00:00Z") }
        coEvery { repo.propias() } returns Lectura(emptyList())
        probarViewModel({ ReservaViewModelFactory(repo).create(ReservaViewModel::class.java) }) { vm ->
            val resultados = mutableListOf<Pair<Boolean, String>>()
            vm.observarFecha(espacio, dia)
            vm.seleccionarBloque(3) shouldBe false
            vm.seleccionarBloque(0) shouldBe true
            vm.limpiarSeleccion()
            vm.estado.value.seleccion shouldBe null
            vm.registrarReserva(espacio) { ok, aviso -> resultados.add(ok to aviso) }
            vm.seleccionarBloque(1) shouldBe true
            vm.seleccionarBloque(0) shouldBe true
            vm.estado.value.seleccion shouldBe 0..1
            repeat(2) { vm.registrarReserva(espacio) { ok, aviso -> resultados.add(ok to aviso) } }
            vm.guardando.value shouldBe true
            runCurrent()

            vm.guardando.value shouldBe false
            vm.estado.value.seleccion shouldBe null
            vm.estado.value.bloques.map { it.disponible } shouldBe listOf(false, false)
            resultados shouldBe listOf(true to "Solicitud confirmada por el servidor.")
            coVerifySequence {
                repo.disponibilidad(espacio, "2099-12-04")
                repo.solicitar(espacio, dia, "2099-12-04T13:00:00Z", "2099-12-04T15:00:00Z")
                repo.propias()
                repo.disponibilidad(espacio, "2099-12-04")
            }
        }
    }

    test("Si la solicitud pierde conexión y el historial es una copia avisa sin reenviar") {
        val repo = mockk<ReservasRoomRepository>()
        coEvery { repo.disponibilidad(espacio, "2099-12-04") } returns listOf(primero)
        coEvery { repo.solicitar(any(), any(), any(), any()) } throws IOException()
        coEvery { repo.propias() } returns Lectura(emptyList(), guardado = 123L)
        probarViewModel({ ReservaViewModel(repo) }) { vm ->
            vm.observarFecha(espacio, dia)
            vm.seleccionarBloque(0)
            val resultados = mutableListOf<Pair<Boolean, String>>()
            vm.registrarReserva(espacio) { ok, aviso -> resultados.add(ok to aviso) }
            runCurrent()

            resultados shouldBe listOf(false to ("Resultado incierto. Actualiza y verifica el registro antes de volver a enviarlo." +
                " Revisa Mis reservas al recuperar conexión."))
            vm.guardando.value shouldBe false
            coVerify(exactly = 1) { repo.solicitar(any(), any(), any(), any()) }
        }
    }

    test("El calendario se recupera de un fallo y un bloque ya iniciado no genera solicitud") {
        val repo = mockk<ReservasRoomRepository>()
        val pasado = bloque("2020-12-04T13:00:00Z", "2020-12-04T14:00:00Z")
        coEvery { repo.disponibilidad(espacio, "2020-12-04") } throws IOException() andThen listOf(pasado)
        coEvery { repo.propias() } throws IOException()
        probarViewModel({ ReservaViewModel(repo) }) { vm ->
            vm.observarFecha(espacio, "04/12/2020")
            vm.estado.value.error shouldBe "No se pudo conectar con el servicio."
            vm.estado.value.cargando shouldBe false
            vm.observarFecha(espacio, "04/12/2020")
            vm.estado.value.error shouldBe null
            vm.seleccionarBloque(0) shouldBe true
            val resultados = mutableListOf<Pair<Boolean, String>>()
            vm.registrarReserva(espacio) { ok, aviso -> resultados.add(ok to aviso) }
            runCurrent()

            resultados shouldBe listOf(false to "El bloque ya comenzó. Revisa Mis reservas. No se pudo conectar con el servicio.")
            coVerify(exactly = 0) { repo.solicitar(any(), any(), any(), any()) }
        }
    }
})
