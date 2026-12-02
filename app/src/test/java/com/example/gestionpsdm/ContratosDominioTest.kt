package com.example.gestionpsdm

import com.example.gestionpsdm.model.*
import com.example.gestionpsdm.remote.client.contenido
import com.example.gestionpsdm.remote.client.mensaje
import com.example.gestionpsdm.remote.dto.*
import com.example.gestionpsdm.repository.ArchivoInvalido
import com.example.gestionpsdm.utils.FechasApi
import com.example.gestionpsdm.utils.HorariosReserva
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response
import java.text.ParseException

class ContratosDominioTest : FunSpec({
    val id = "abcdef000000000000000001"

    test("Un gasto de mejora admite un peso y descarta montos de cero o negativos") {
        val gasto = GastoResponse(id, "Pintura", 1L, "2024-02-29", CategoriaGasto.MEJORAS).modelo()
        gasto shouldBe Gasto(id, "Pintura", 1L, "29/02/2024", CategoriaGasto.MEJORAS)
        gasto.esMontoValido() shouldBe true
        gasto.esGastoDeMejora() shouldBe true
        gasto.copy(monto = 0).esMontoValido() shouldBe false
        gasto.copy(monto = -1).esMontoValido() shouldBe false
        gasto.copy(categoria = CategoriaGasto.INSUMOS).esGastoDeMejora() shouldBe false
    }

    test("El comprobante vuelve a admitir envío solo si quedó pendiente o rechazado") {
        val enlace = "/api/pagos/$id/comprobante"
        for (estado in EstadoPago.entries) {
            val pago = PagoEmbebido(estado, enlace).modelo(id)
            pago shouldBe Pago(id, estado, enlace)
            pago.permiteEnvio() shouldBe (estado in setOf(EstadoPago.PENDIENTE, EstadoPago.RECHAZADO))
            pago.estaConfirmado() shouldBe (estado == EstadoPago.CONFIRMADO)
        }
    }

    test("Solo un residente activo puede solicitar una reserva") {
        val vecino = Usuario(id, "Vecino", "vecino@example.invalid", RolUsuario.RESIDENTE, false)
        vecino.puedeSolicitarReserva() shouldBe false
        for (rol in listOf(RolUsuario.DIRECTIVA, RolUsuario.TESORERIA, RolUsuario.ADMINISTRADOR)) {
            vecino.copy(activo = true, rol = rol).puedeSolicitarReserva() shouldBe false
        }
    }

    test("Las fechas del contrato aceptan el día bisiesto y rechazan textos ambiguos") {
        FechasApi.aIso("29/02/2024") shouldBe "2024-02-29"
        shouldThrow<ParseException> { FechasApi.legible("2023-02-29") }
        shouldThrow<IllegalArgumentException> { FechasApi.aIso("1/02/2024") }
        shouldThrow<IllegalArgumentException> { FechasApi.instante("2024-02-29T04:00:00Zextra") }
        HorariosReserva.convertir("31/02/2024", "08:00") shouldBe null
        HorariosReserva.convertir("1/02/2024", "08:00") shouldBe null
        HorariosReserva.bloques("31/02/2024") shouldBe emptyList()
    }

    test("Dos bloques libres separados por una hora vacía no forman una selección") {
        val bloques = HorariosReserva.bloques("12/02/2024")
        val formulario = ReservaFormularioUiState(bloques = listOf(
            bloques[0].copy(disponible = true), bloques[2].copy(disponible = true)
        )).seleccionar(1)
        formulario.seleccionar(0).seleccion shouldBe 1..1
        formulario.copy(seleccion = 0..1).rangoDisponible shouldBe false
    }

    test("El calendario remoto rechaza intervalos sin duración y bloquea horas pasadas") {
        val pasado = BloqueResponse("2020-01-01T12:00:00Z", "2020-01-01T13:00:00Z", true)
        pasado.modelo(true).disponible shouldBe false
        shouldThrow<IllegalArgumentException> { pasado.copy(fin = pasado.inicio).modelo(true) }
        shouldThrow<IllegalArgumentException> { pasado.copy(disponible = null).modelo(true) }
    }

    test("Una respuesta HTTP sin cuerpo o sin éxito no entrega un modelo") {
        shouldThrow<IllegalArgumentException> { Response.success<String>(null).contenido() }
        val error = shouldThrow<HttpException> {
            Response.error<String>(401, "{}".toResponseBody()).contenido()
        }
        error.code() shouldBe 401
    }

    test("Los errores HTTP sin mensaje legible conservan un aviso específico") {
        val mensajes = mapOf(
            400 to "Revisa los datos enviados.",
            401 to "Credenciales o sesión inválidas.",
            404 to "El recurso ya no está disponible.",
            409 to "Conflicto con el estado actual. Actualiza los datos.",
            413 to "La imagen supera los 10 MiB.",
            415 to "Se requiere un archivo JPEG o PNG.",
            502 to "Servicio no disponible (HTTP 502)."
        )
        for ((codigo, aviso) in mensajes) {
            HttpException(Response.error<Unit>(codigo, "{}".toResponseBody())).mensaje() shouldBe aviso
        }
        ArchivoInvalido("Imagen ilegible").mensaje(escritura = true) shouldBe "Imagen ilegible"
        IllegalArgumentException().mensaje() shouldBe "La respuesta del servicio es incompatible."
    }
})
