package com.example.faltas.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

import androidx.compose.foundation.clickable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import java.time.format.DateTimeFormatter
import java.util.Locale
private val formatoDatas: DateTimeFormatter =
    DateTimeFormatter.ofPattern("dd/MM/yyyy (EEEE)", Locale.forLanguageTag("pt-BR"))

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnaliseScreen(vm: FaltasViewModel, modifier: Modifier = Modifier) {
    val dias by vm.dias.collectAsState()
    val analise by vm.analise.collectAsState()

    Column(modifier.fillMaxSize()) {
        Row(
            Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(30, 60, 90).forEach { d ->
                FilterChip(
                    selected = dias == d,
                    onClick = { vm.definirPeriodo(d) },
                    label = { Text("$d dias") }
                )
            }
        }

        val n = analise.totalReunioes
        Text(
            if (n == 1) "1 reunião lançada no período" else "$n reuniões lançadas no período",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Text(
            "Recorrente = $LIMITE_FALTAS ou mais faltas, ou $LIMITE_SEQUENCIA faltas seguidas nas últimas reuniões.",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        )

        if (analise.itens.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Nenhuma falta registrada no período.")
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(analise.itens, key = { it.participanteId }) { item ->
                    CartaoAnalise(item)
                }
            }
        }
    }
}

@Composable
private fun CartaoAnalise(item: ItemAnalise) {
    var expandido by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (item.recorrente) MaterialTheme.colorScheme.errorContainer
            else MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            Modifier
                .clickable { expandido = !expandido }
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    item.nome,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                if (item.recorrente) {
                    Icon(
                        Icons.Default.Warning,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        "Recorrente",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
            Text("${item.faltas} de ${item.totalReunioes} reuniões (${item.percentual}%)")
            when {
                item.sequenciaAtual >= 2 ->
                    Text("Faltou nas últimas ${item.sequenciaAtual} reuniões seguidas")
                item.sequenciaAtual == 1 ->
                    Text("Faltou na última reunião")
            }

            if (expandido) {
                Column(Modifier.padding(top = 8.dp)) {
                    Text(
                        "Faltou nas reuniões de:",
                        style = MaterialTheme.typography.labelLarge
                    )
                    item.datas.forEach { data ->
                        Text(
                            "• " + data.format(formatoDatas),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            Text(
                if (expandido) "Ocultar datas ▲" else "Ver datas ▼",
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}
