package com.example.taskio_app.ui.components


import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

enum class Tela {
    LISTA,
    ESTATISTICAS
}

@Composable
fun OrdemBottomBar(
    abaAtiva: Tela,
    onLista: () -> Unit,
    onEstatisticas: () -> Unit
) {

    NavigationBar {

        NavigationBarItem(

            selected = abaAtiva == Tela.LISTA,

            onClick = onLista,

            icon = {
                Icon(
                    Icons.Default.Checklist,
                    contentDescription = "Tarefas"
                )
            },

            label = {
                Text("Tarefas")
            }
        )

        NavigationBarItem(

            selected = abaAtiva == Tela.ESTATISTICAS,

            onClick = onEstatisticas,

            icon = {
                Icon(
                    Icons.Default.BarChart,
                    contentDescription = "Estatísticas"
                )
            },

            label = {
                Text("Estatísticas")
            }
        )
    }
}