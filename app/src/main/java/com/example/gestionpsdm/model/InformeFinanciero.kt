package com.example.gestionpsdm.model

data class ResumenFinanciero(val ingresos: Long, val gastos: Long, val balance: Long)
data class GastoPorCategoria(val categoria: String, val total: Long)
data class InformeFinanciero(
    val resumen: ResumenFinanciero,
    val ingresos: List<Ingreso>,
    val gastos: List<Gasto>,
    val categorias: List<GastoPorCategoria>
)
