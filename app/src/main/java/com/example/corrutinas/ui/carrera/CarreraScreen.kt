package com.example.corrutinas.ui.carrera

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.corrutinas.data.Corredor

@Composable
fun CarreraScreen(
    modifier: Modifier = Modifier,
    viewModel: CarreraViewModel = viewModel()
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Carrera de corrutinas", style = MaterialTheme.typography.headlineMedium)

        estado.corredores.forEach { corredor ->
            FilaCorredor(corredor)
        }

        estado.ganador?.let {
            Text("Ganador: $it", style = MaterialTheme.typography.titleLarge)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = viewModel::iniciar, enabled = !estado.enCurso) {
                Text("Iniciar")
            }
            OutlinedButton(onClick = viewModel::detener, enabled = estado.enCurso) {
                Text("Detener")
            }
            TextButton(onClick = viewModel::reiniciar) {
                Text("Reiniciar")
            }
        }
    }
}

@Composable
fun FilaCorredor(corredor: Corredor) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(corredor.nombre)
            Text(corredor.posicion?.let { "Lugar $it" } ?: "${(corredor.progreso * 100).toInt()}%")
        }
        LinearProgressIndicator(
            progress = { corredor.progreso },
            color = corredor.color,
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
        )
    }
}