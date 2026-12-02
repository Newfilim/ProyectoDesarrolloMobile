package com.example.gestionpsdm.viewmodel

import com.example.gestionpsdm.model.InformeFinanciero
import com.example.gestionpsdm.repository.FinanzasRepository

class FinanzasViewModel(private val repository: FinanzasRepository, private val detallado: Boolean) :
    PantallaRemotaViewModel<InformeFinanciero>() {
    override suspend fun leer() = repository.informe(detallado)
}
