
package com.example.gestionpsdm.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import com.example.gestionpsdm.model.EstadoClima

@Composable
fun TarjetaClima(
    estado: EstadoClima,
    fecha: String,
    modifier: Modifier = Modifier
) {

    val uriHandler = LocalUriHandler.current

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor =
                MaterialTheme.colorScheme.surfaceContainer
        )
    ) {

        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Text(
                text = "Pronóstico meteorológico",
                style = MaterialTheme.typography.titleMedium
            )

            val pronostico = estado.pronostico

            when {

                estado.cargando || estado.fecha != fecha -> {

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp)
                        )

                        Text("Consultando pronóstico...")
                    }
                }

                pronostico != null -> {

                    Text(
                        text = describirClima(pronostico.codigoClima),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )

                    HorizontalDivider()

                    Text(
                        "Temperatura máxima: " +
                                formatearDato(
                                    pronostico.temperaturaMaxima,
                                    "°C"
                                )
                    )

                    Text(
                        "Temperatura mínima: " +
                                formatearDato(
                                    pronostico.temperaturaMinima,
                                    "°C"
                                )
                    )

                    Text(
                        "Probabilidad máxima de precipitación: " +
                                formatearDato(
                                    pronostico.probabilidadPrecipitacion,
                                    "%"
                                )
                    )

                    Text(
                        "Viento máximo: " +
                                formatearDato(
                                    pronostico.velocidadViento,
                                    "km/h"
                                )
                    )
                }

                else -> {

                    Text(
                        text = estado.mensaje
                            ?: "No hay pronóstico disponible.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = "Pronóstico diario · Santiago (referencial)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            TextButton(
                onClick = {
                    uriHandler.openUri("https://open-meteo.com/")
                }
            ) {
                Text("Fuente: Open-Meteo")
            }
        }
    }
}

private fun formatearDato(
    valor: Number?,
    unidad: String
): String {

    if (valor == null) {
        return "No disponible"
    }

    return "$valor $unidad"
}

fun describirClima(codigo: Int?): String {

    return when (codigo) {

        0 -> "Despejado"
        1 -> "Mayormente despejado"
        2 -> "Parcialmente nublado"
        3 -> "Cubierto"

        45, 48 -> "Niebla"

        51, 53, 55 -> "Llovizna"
        56, 57 -> "Llovizna helada"

        61, 63, 65 -> "Lluvia"
        66, 67 -> "Lluvia helada"

        71, 73, 75, 77 -> "Nieve"

        80, 81, 82 -> "Chubascos"
        85, 86 -> "Chubascos de nieve"

        95, 96, 99 -> "Tormenta eléctrica"

        else -> "Condición meteorológica no disponible"
    }
}
