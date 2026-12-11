package com.example.corrutinas.ui.carrera


import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.corrutinas.data.CarreraUiState
import com.example.corrutinas.data.Corredor
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlin.random.Random

class CarreraViewModel : ViewModel() {

    private val corredoresIniciales = listOf(
        Corredor(1, "Rojo", Color(0xFFF44336)),
        Corredor(2, "Azul", Color(0xFF2196F3))
    )

    private val _uiState = MutableStateFlow(CarreraUiState(corredores = corredoresIniciales))
    val uiState: StateFlow<CarreraUiState> = _uiState.asStateFlow()

    private var carreraJob: Job? = null

    fun iniciar() {
        if (_uiState.value.enCurso) return
        reiniciar()
        _uiState.update { it.copy(enCurso = true) }

        carreraJob = viewModelScope.launch {
            val trabajos = _uiState.value.corredores.map { corredor ->
                launch { correr(corredor.id) }
            }
            trabajos.joinAll()
            _uiState.update { it.copy(enCurso = false) }
        }
    }

    fun detener() {
        carreraJob?.cancel()
        _uiState.update { it.copy(enCurso = false) }
    }

    fun reiniciar() {
        carreraJob?.cancel()
        carreraJob = null
        _uiState.value = CarreraUiState(corredores = corredoresIniciales)
    }

    private suspend fun correr(id: Int) {
        var progreso = 0f
        while (progreso < 1f) {
            delay(Random.nextLong(100, 400))
            progreso = (progreso + Random.nextFloat() * 0.08f).coerceAtMost(1f)
            actualizarProgreso(id, progreso)
        }
        registrarLlegada(id)
    }

    private fun actualizarProgreso(id: Int, progreso: Float) {
        _uiState.update { estado ->
            estado.copy(corredores = estado.corredores.map {
                if (it.id == id) it.copy(progreso = progreso) else it
            })
        }
    }

    private fun registrarLlegada(id: Int) {
        _uiState.update { estado ->
            val posicion = estado.corredores.count { it.posicion != null } + 1
            val corredores = estado.corredores.map {
                if (it.id == id) it.copy(posicion = posicion) else it
            }
            val ganador = estado.ganador ?: corredores.first { it.id == id }.nombre
            estado.copy(corredores = corredores, ganador = ganador)
        }
    }
}