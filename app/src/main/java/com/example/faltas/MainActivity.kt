package com.example.faltas

import androidx.compose.material.icons.filled.Share
import com.example.faltas.ui.BackupScreen
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.faltas.ui.AnaliseScreen
import com.example.faltas.ui.CalendarioScreen
import com.example.faltas.ui.FaltasViewModel
import com.example.faltas.ui.ParticipantesScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(
                colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()
            ) {
                AppPrincipal()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppPrincipal(vm: FaltasViewModel = viewModel()) {
    var aba by rememberSaveable { mutableIntStateOf(0) }
    val titulos = listOf("Lançar faltas", "Participantes", "Análise", "Backup")
    val icones = listOf(
        Icons.Default.DateRange,
        Icons.Default.Person,
        Icons.Default.Warning,
        Icons.Default.Share
    )

    Scaffold(
        topBar = { TopAppBar(title = { Text(titulos[aba]) }) },
        bottomBar = {
            NavigationBar {
                titulos.forEachIndexed { i, titulo ->
                    NavigationBarItem(
                        selected = aba == i,
                        onClick = { aba = i },
                        icon = { Icon(icones[i], contentDescription = null) },
                        label = { Text(titulo) }
                    )
                }
            }
        }
    ) { padding ->
        val modifier = Modifier.padding(padding)
        when (aba) {
            0 -> CalendarioScreen(vm, modifier)
            1 -> ParticipantesScreen(vm, modifier)
            2 -> AnaliseScreen(vm, modifier)
            else -> BackupScreen(vm, modifier)
        }
    }
}
