
package com.example.gestionpsdm

import com.example.gestionpsdm.ui.components.describirClima
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class DescripcionClimaTest : FunSpec({

    test("Interpreta las condiciones de nubosidad") {

        describirClima(0) shouldBe "Despejado"
        describirClima(1) shouldBe "Mayormente despejado"
        describirClima(2) shouldBe "Parcialmente nublado"
        describirClima(3) shouldBe "Cubierto"
    }

    test("Interpreta los fenomenos meteorologicos") {

        describirClima(45) shouldBe "Niebla"
        describirClima(48) shouldBe "Niebla"

        describirClima(51) shouldBe "Llovizna"
        describirClima(53) shouldBe "Llovizna"
        describirClima(55) shouldBe "Llovizna"

        describirClima(56) shouldBe "Llovizna helada"
        describirClima(57) shouldBe "Llovizna helada"

        describirClima(61) shouldBe "Lluvia"
        describirClima(63) shouldBe "Lluvia"
        describirClima(65) shouldBe "Lluvia"

        describirClima(66) shouldBe "Lluvia helada"
        describirClima(67) shouldBe "Lluvia helada"

        describirClima(71) shouldBe "Nieve"
        describirClima(73) shouldBe "Nieve"
        describirClima(75) shouldBe "Nieve"
        describirClima(77) shouldBe "Nieve"

        describirClima(80) shouldBe "Chubascos"
        describirClima(81) shouldBe "Chubascos"
        describirClima(82) shouldBe "Chubascos"

        describirClima(85) shouldBe "Chubascos de nieve"
        describirClima(86) shouldBe "Chubascos de nieve"

        describirClima(95) shouldBe "Tormenta eléctrica"
        describirClima(96) shouldBe "Tormenta eléctrica"
        describirClima(99) shouldBe "Tormenta eléctrica"
    }

    test("Gestiona codigos desconocidos y nulos") {

        describirClima(999) shouldBe
                "Condición meteorológica no disponible"

        describirClima(null) shouldBe
                "Condición meteorológica no disponible"
    }
})
