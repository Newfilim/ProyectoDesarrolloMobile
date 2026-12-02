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

private fun GastoViewModel.completarGasto() {
    actualizarDescripcion("Pintura")
    actualizarMonto("3000000000")
    actualizarFecha("29/02/2024")
    actualizarCategoria(CategoriaGasto.MEJORAS)
}

@OptIn(ExperimentalCoroutinesApi::class)
class FormulariosFinanzasTest : FunSpec({
    test("El gasto vacío señala los cuatro campos y no consulta el repositorio") {
        val repo = mockk<FinanzasRepository>()
        probarViewModel({ GastoViewModel(repo) }) { vm ->
            vm.registrarGasto()
            runCurrent()
            vm.errores.value shouldBe GastoErrores("La descripción es obligatoria",
                "El monto es obligatorio", "La fecha es obligatoria", "Seleccione una categoría")
            vm.estado.value.formularioValido shouldBe false
            vm.guardando.value shouldBe false
            confirmVerified(repo)
        }
    }

    test("Corregir un campo borra su error y distingue monto, fecha imposible y fecha futura") {
        val repo = mockk<FinanzasRepository>()
        probarViewModel({ GastoViewModel(repo) }) { vm ->
            vm.actualizarDescripcion("AB")
            vm.actualizarMonto("1,5")
            vm.actualizarFecha("31/02/2024")
            vm.actualizarCategoria(CategoriaGasto.INSUMOS)
            vm.validarFormulario() shouldBe false
            vm.errores.value shouldBe GastoErrores("Ingrese entre 5 y 250 caracteres",
                "Ingrese un monto entero válido", "Ingrese una fecha válida (DD/MM/AAAA)", null)

            vm.actualizarDescripcion("Brochas")
            vm.errores.value.descripcion shouldBe null
            vm.errores.value.monto shouldBe "Ingrese un monto entero válido"
            vm.actualizarMonto("0")
            vm.actualizarFecha("12/12/2099")
            vm.validarFormulario() shouldBe false
            vm.errores.value shouldBe GastoErrores(monto = "El monto debe ser mayor que cero",
                fecha = "No puede registrar un gasto futuro")
            confirmVerified(repo)
        }
    }

    test("Un gasto en curso bloquea ediciones y doble envío hasta confirmar y refrescar") {
        val repo = mockk<FinanzasRepository>()
        val gasto = Gasto("000000000000000000000031", "Pintura", 3_000_000_000, "29/02/2024", CategoriaGasto.MEJORAS)
        coEvery { repo.gastos() } returnsMany listOf(Lectura(emptyList()), Lectura(listOf(gasto)))
        coJustRun { repo.agregarGasto("Pintura", 3_000_000_000, "29/02/2024", CategoriaGasto.MEJORAS) }
        probarViewModel({ GastoViewModelFactory(repo).create(GastoViewModel::class.java) }) { vm ->
            vm.actualizar()
            runCurrent()
            vm.completarGasto()
            vm.registrarGasto()
            vm.guardando.value shouldBe true
            vm.registrarGasto()
            vm.actualizarMonto("100")
            vm.actualizarFecha("01/01/2020")
            vm.actualizarDescripcion("Cambio")
            vm.actualizarCategoria(CategoriaGasto.OTROS)
            vm.estado.value shouldBe GastoFormularioUiState("Pintura", "3000000000", "29/02/2024", CategoriaGasto.MEJORAS, true)

            runCurrent()

            vm.guardando.value shouldBe false
            vm.gastoGuardado.value shouldBe true
            vm.pantalla.value.datos shouldBe listOf(gasto)
            vm.estado.value shouldBe GastoFormularioUiState()
            vm.errores.value shouldBe GastoErrores()
            vm.limpiarMensajeGuardado()
            vm.gastoGuardado.value shouldBe false
            coVerify(exactly = 1) { repo.agregarGasto("Pintura", 3_000_000_000, "29/02/2024", CategoriaGasto.MEJORAS) }
        }
    }

    test("Un fallo al guardar el gasto conserva el formulario y avisa si el refresco usa copia") {
        val repo = mockk<FinanzasRepository>()
        coEvery { repo.gastos() } returnsMany listOf(Lectura(emptyList()), Lectura(emptyList(), 123))
        coEvery { repo.agregarGasto(any(), any(), any(), any()) } throws IOException()
        probarViewModel({ GastoViewModel(repo) }) { vm ->
            vm.actualizar()
            runCurrent()
            vm.completarGasto()
            vm.registrarGasto()
            runCurrent()

            val incierto = "Resultado incierto. Actualiza y verifica el registro antes de volver a enviarlo."
            vm.errorGuardado.value shouldBe incierto
            vm.pantalla.value.aviso shouldBe "$incierto La lectura actual falló."
            vm.pantalla.value.guardado shouldBe 123L
            vm.guardando.value shouldBe false
            vm.gastoGuardado.value shouldBe false
            vm.estado.value.descripcion shouldBe "Pintura"
            vm.registrarGasto()
            runCurrent()
            vm.errorGuardado.value shouldBe "Actualiza los datos antes de continuar."
            coVerify(exactly = 1) { repo.agregarGasto(any(), any(), any(), any()) }
        }
    }

    test("El ingreso inválido informa al formulario sin iniciar una escritura") {
        val repo = mockk<FinanzasRepository>()
        probarViewModel({ IngresoViewModel(repo) }) { vm ->
            val avisos = mutableListOf<String?>()
            fun intentar(descripcion: String = "Aporte", monto: String = "10", fecha: String = "01/02/2024") {
                vm.registrarIngreso(descripcion, monto, fecha) { avisos.add(it) }
            }
            intentar(descripcion = " ")
            intentar(monto = "1.5")
            intentar(monto = "-1")
            intentar(fecha = "2024-02-01")
            intentar(fecha = "30/02/2024")
            intentar(fecha = "12/12/2099")
            runCurrent()

            avisos shouldBe listOf("Ingresa una descripción de 1 a 250 caracteres.",
                "Ingresa un monto entero mayor que cero.", "Ingresa un monto entero mayor que cero.",
                "La fecha debe tener formato DD/MM/AAAA.", "Ingresa una fecha válida.",
                "No puedes registrar ingresos con fecha futura.")
            confirmVerified(repo)
        }
    }

    test("El ingreso requiere datos vigentes y rechaza una segunda pulsación mientras guarda") {
        val repo = mockk<FinanzasRepository>()
        val ingreso = Ingreso("000000000000000000000032", "Aporte", 4_000_000_000, "01/02/2024")
        coEvery { repo.ingresos() } returnsMany listOf(Lectura(emptyList()), Lectura(listOf(ingreso)))
        coJustRun { repo.agregarIngreso("Aporte", 4_000_000_000, "01/02/2024") }
        probarViewModel({ IngresoViewModelFactory(repo).create(IngresoViewModel::class.java) }) { vm ->
            val avisos = mutableListOf<String?>()
            fun intentar() = vm.registrarIngreso("Aporte", "4000000000", "01/02/2024") { avisos.add(it) }
            intentar()
            vm.actualizar()
            runCurrent()
            intentar()
            intentar()
            vm.pantalla.value.ocupado shouldBe true
            runCurrent()

            avisos shouldBe listOf("Actualiza los datos antes de continuar.", "Hay una operación en curso.", null)
            vm.pantalla.value.datos shouldBe listOf(ingreso)
            vm.pantalla.value.aviso shouldBe "Cambio confirmado por el servidor."
            coVerify(exactly = 1) { repo.agregarIngreso("Aporte", 4_000_000_000, "01/02/2024") }
        }
    }
})
