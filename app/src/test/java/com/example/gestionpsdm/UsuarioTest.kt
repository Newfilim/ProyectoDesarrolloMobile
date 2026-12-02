package com.example.gestionpsdm

import com.example.gestionpsdm.model.Usuario
import com.example.gestionpsdm.model.RolUsuario
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class UsuarioTest : FunSpec({

    test("Un administrador activo puede administrar espacios") {

        val usuario = Usuario(
            id = "1",
            nombre = "Administrador de prueba",
            correo = "admin@zaror.cl",
            rol = RolUsuario.ADMINISTRADOR,
            activo = true
        )

        val resultado = usuario.puedeAdministrarEspacios()

        resultado shouldBe true
    }

    test("Un administrador desactivado no puede administrar espacios") {

        val usuario = Usuario(
            id = "1",
            nombre = "Administrador de prueba",
            correo = "admin@zaror.cl",
            rol = RolUsuario.ADMINISTRADOR,
            activo = false
        )

        val resultado = usuario.puedeAdministrarEspacios()

        resultado shouldBe false
    }

    test("Un residente activo no puede administrar espacios") {

        val usuario = Usuario(
            id = "1",
            nombre = "Residente de prueba",
            correo = "residente@zaror.cl",
            rol = RolUsuario.RESIDENTE,
            activo = true
        )

        val resultado = usuario.puedeAdministrarEspacios()

        resultado shouldBe false
    }

    test("Un residente activo puede solicitar reservas") {

        val usuario = Usuario(
            id = "1",
            nombre = "Residente de prueba",
            correo = "residente@zaror.cl",
            rol = RolUsuario.RESIDENTE,
            activo = true
        )

        val resultado = usuario.puedeSolicitarReserva()

        resultado shouldBe true
    }

})