package com.example.corrutinas.data

import androidx.compose.ui.graphics.Color

data class Corredor(
    val id: Int,
    val nombre: String,
    val color: Color,
    val progreso: Float = 0f,
    val posicion: Int? = null
)

data class CarreraUiState(
    val corredores: List<Corredor> = emptyList(),
    val enCurso: Boolean = false,
    val ganador: String? = null
)