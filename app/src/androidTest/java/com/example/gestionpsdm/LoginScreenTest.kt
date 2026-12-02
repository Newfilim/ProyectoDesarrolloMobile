
package com.example.gestionpsdm

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.gestionpsdm.ui.screens.LoginScreen
import com.example.gestionpsdm.ui.theme.GestionPSDMTheme
import com.example.gestionpsdm.viewmodel.LoginViewModel
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LoginScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun formularioVacioMuestraErrores() {

        // Arrange
        val viewModel = LoginViewModel()

        composeTestRule.setContent {
            GestionPSDMTheme {
                LoginScreen(viewModel = viewModel)
            }
        }

        // Act
        composeTestRule
            .onNodeWithText("Iniciar sesión")
            .performScrollTo()
            .performClick()

        // Assert
        composeTestRule
            .onNodeWithText("El correo es obligatorio")
            .performScrollTo()
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("La contraseña es obligatoria")
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun formularioInicialVisible() {

        // Arrange
        val viewModel = LoginViewModel()

        composeTestRule.setContent {
            GestionPSDMTheme {
                LoginScreen(viewModel = viewModel)
            }
        }

        // Assert
        composeTestRule
            .onNodeWithText("Junta de Vecinos Zaror")
            .performScrollTo()
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Correo electrónico")
            .performScrollTo()
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Contraseña")
            .performScrollTo()
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Iniciar sesión")
            .performScrollTo()
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("El correo es obligatorio")
            .assertDoesNotExist()
    }

    @Test
    fun correoInvalidoMuestraError() {

        // Arrange
        val viewModel = LoginViewModel()

        composeTestRule.setContent {
            GestionPSDMTheme {
                LoginScreen(viewModel = viewModel)
            }
        }

        // Act
        composeTestRule
            .onNodeWithText("Correo electrónico")
            .performScrollTo()
            .performTextInput("correo-invalido")

        composeTestRule
            .onNodeWithText("Iniciar sesión")
            .performScrollTo()
            .performClick()

        // Assert
        composeTestRule
            .onNodeWithText("Ingrese un correo válido")
            .performScrollTo()
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("La contraseña es obligatoria")
            .performScrollTo()
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("El correo es obligatorio")
            .assertDoesNotExist()
    }
}
