package com.example.gestionpsdm

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.gestionpsdm.model.RolUsuario
import com.example.gestionpsdm.navigation.Screen
import com.example.gestionpsdm.ui.screens.PanelRolScreen
import com.example.gestionpsdm.ui.theme.GestionPSDMTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PanelRolScreenTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun directivaPuedeConsultarElInformeSinOpcionesDeRegistro() {
        val rutas = mutableListOf<String>()
        compose.setContent {
            GestionPSDMTheme { PanelRolScreen(RolUsuario.DIRECTIVA, { rutas.add(it) }, {}) }
        }

        compose.onNodeWithText("Registrar gastos", substring = true).assertDoesNotExist()
        compose.onNodeWithText("Revisar comprobantes", substring = true).assertDoesNotExist()
        compose.onNodeWithText("Consultar informe", substring = true).performScrollTo().performClick()
        compose.runOnIdle { assertEquals(listOf(Screen.InformeFinanciero.route), rutas) }
    }

    @Test
    fun tesoreriaAbreElRegistroManualDeIngresos() {
        val rutas = mutableListOf<String>()
        compose.setContent {
            GestionPSDMTheme { PanelRolScreen(RolUsuario.TESORERIA, { rutas.add(it) }, {}) }
        }

        compose.onNodeWithText("Gestionar usuarios", substring = true).assertDoesNotExist()
        compose.onNodeWithText("Ver ingresos", substring = true).performScrollTo().performClick()
        compose.runOnIdle { assertEquals(listOf(Screen.ConsultarIngresos.route), rutas) }
    }
}
