package com.example.faltas.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.input.pointer.pointerInput
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle as NomeTextStyle
import java.util.Locale

private val localePtBr: Locale = Locale.forLanguageTag("pt-BR")
private val formatoData: DateTimeFormatter =
    DateTimeFormatter.ofPattern("EEEE, dd 'de' MMMM 'de' yyyy", localePtBr)

// Cor dos dias que tiveram reunião (troque aqui se quiser outra cor)
private val CorReuniao = Color(0xFF43A047)

@Composable
fun CalendarioScreen(vm: FaltasViewModel, modifier: Modifier = Modifier) {
    val dataSelecionada by vm.data.collectAsState()
    val ativos by vm.ativos.collectAsState()
    val marcados by vm.marcados.collectAsState()
    val listaSalva by vm.listaSalva.collectAsState()
    val datasComReuniao by vm.datasComReuniao.collectAsState()
    val contexto = LocalContext.current

    var mes by remember { mutableStateOf(YearMonth.from(dataSelecionada)) }
    var calendarioAberto by rememberSaveable { mutableStateOf(true) }
    var confirmarExclusao by remember { mutableStateOf(false) }

    Column(modifier.fillMaxSize()) {
        GavetaCalendario(
            aberta = calendarioAberto,
            onAlternar = { calendarioAberto = it },
            dataSelecionada = dataSelecionada,
            listaSalva = listaSalva
        ) {
            CalendarioMensal(
                mes = mes,
                selecionada = dataSelecionada,
                datasComReuniao = datasComReuniao,
                onMesChange = { mes = it },
                onSelecionar = {
                    vm.selecionarData(it)
                    calendarioAberto = false
                }
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
        ) {
            item {
                Text(
                    "Marque somente quem FALTOU:",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
            if (ativos.isEmpty()) {
                item { Text("Cadastre participantes na aba \"Participantes\".") }
            } else {
                items(ativos, key = { it.id }) { p ->
                    val faltou = p.id in marcados
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { vm.alternarFalta(p.id) }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = faltou, onCheckedChange = { vm.alternarFalta(p.id) })
                        Text(
                            p.nome,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f)
                        )
                        if (faltou) {
                            Text("Faltou", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }

        Row(
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    vm.salvarLista {
                        Toast.makeText(contexto, "Lista salva", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.weight(1f)
            ) { Text("Salvar lista") }

            if (listaSalva) {
                OutlinedButton(onClick = { confirmarExclusao = true }) { Text("Excluir lista") }
            }
        }
    }

    if (confirmarExclusao) {
        AlertDialog(
            onDismissRequest = { confirmarExclusao = false },
            title = { Text("Excluir lista desta data?") },
            text = { Text("A reunião e as faltas lançadas nesta data serão apagadas.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.excluirLista()
                    confirmarExclusao = false
                }) { Text("Excluir") }
            },
            dismissButton = {
                TextButton(onClick = { confirmarExclusao = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun GavetaCalendario(
    aberta: Boolean,
    onAlternar: (Boolean) -> Unit,
    dataSelecionada: LocalDate,
    listaSalva: Boolean,
    conteudo: @Composable () -> Unit
) {
    Card(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Column {
            // Cabeçalho sempre visível: toque ou arraste para abrir/fechar
            Column(
                Modifier
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        var total = 0f
                        detectVerticalDragGestures(
                            onDragStart = { total = 0f },
                            onVerticalDrag = { _, delta -> total += delta },
                            onDragEnd = {
                                if (total < -30f) onAlternar(false)      // arrastou para cima
                                else if (total > 30f) onAlternar(true)   // arrastou para baixo
                            }
                        )
                    }
                    .clickable { onAlternar(!aberta) }
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Alça da gaveta
                Box(
                    Modifier
                        .width(40.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(MaterialTheme.colorScheme.outline)
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            dataSelecionada.format(formatoData).replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            if (listaSalva) "Lista já lançada nesta data" else "Lista ainda não lançada",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Text(if (aberta) "▲" else "▼")
                }
            }

            AnimatedVisibility(visible = aberta) {
                conteudo()
            }
        }
    }
}

@Composable
private fun CalendarioMensal(
    mes: YearMonth,
    selecionada: LocalDate,
    datasComReuniao: Set<Long>,
    onMesChange: (YearMonth) -> Unit,
    onSelecionar: (LocalDate) -> Unit
) {
    val hoje = LocalDate.now()
    val deslocamento = mes.atDay(1).dayOfWeek.value % 7 // domingo = 0
    val totalDias = mes.lengthOfMonth()
    val semanas = (deslocamento + totalDias + 6) / 7

    Column(Modifier.padding(12.dp)) {
        // Cabeçalho: mês anterior / nome do mês / próximo mês
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { onMesChange(mes.minusMonths(1)) }) {
                Text("‹", style = MaterialTheme.typography.headlineSmall)
            }
            Text(
                mes.month.getDisplayName(NomeTextStyle.FULL, localePtBr)
                    .replaceFirstChar { it.uppercase() } + " " + mes.year,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = { onMesChange(mes.plusMonths(1)) }) {
                Text("›", style = MaterialTheme.typography.headlineSmall)
            }
        }

        // Dias da semana
        Row(Modifier.fillMaxWidth()) {
            listOf("D", "S", "T", "Q", "Q", "S", "S").forEach { letra ->
                Text(
                    letra,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        }

        // Semanas do mês
        for (semana in 0 until semanas) {
            Row(Modifier.fillMaxWidth()) {
                for (coluna in 0 until 7) {
                    val dia = semana * 7 + coluna - deslocamento + 1
                    if (dia < 1 || dia > totalDias) {
                        Spacer(Modifier.weight(1f).aspectRatio(1f))
                    } else {
                        val data = mes.atDay(dia)
                        DiaDoMes(
                            data = data,
                            selecionado = data == selecionada,
                            hoje = data == hoje,
                            temReuniao = data.toEpochDay() in datasComReuniao,
                            onClick = { onSelecionar(data) }
                        )
                    }
                }
            }
        }

        // Legenda
        Row(
            Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(CorReuniao)
            )
            Text("  Reunião lançada", style = MaterialTheme.typography.labelSmall)
            Spacer(Modifier.width(16.dp))
            Box(
                Modifier
                    .size(12.dp)
                    .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
            )
            Text("  Dia selecionado", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun RowScope.DiaDoMes(
    data: LocalDate,
    selecionado: Boolean,
    hoje: Boolean,
    temReuniao: Boolean,
    onClick: () -> Unit
) {
    val cores = MaterialTheme.colorScheme
    val fundo = when {
        temReuniao -> CorReuniao
        selecionado -> cores.primaryContainer
        else -> Color.Transparent
    }
    val corTexto = when {
        temReuniao -> Color.White
        selecionado -> cores.onPrimaryContainer
        else -> cores.onSurface
    }
    val borda = when {
        selecionado -> BorderStroke(2.dp, cores.primary)
        hoje -> BorderStroke(1.dp, cores.outline)
        else -> null
    }

    Box(
        modifier = Modifier
            .weight(1f)
            .aspectRatio(1f)
            .padding(2.dp)
            .clip(CircleShape)
            .background(fundo)
            .then(if (borda != null) Modifier.border(borda, CircleShape) else Modifier)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            data.dayOfMonth.toString(),
            color = corTexto,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (temReuniao || selecionado) FontWeight.Bold else FontWeight.Normal
        )
    }
}