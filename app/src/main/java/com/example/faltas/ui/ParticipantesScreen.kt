package com.example.faltas.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.faltas.data.Participante

@Composable
fun ParticipantesScreen(vm: FaltasViewModel, modifier: Modifier = Modifier) {
    val lista by vm.participantes.collectAsState()
    var criando by remember { mutableStateOf(false) }
    var editando by remember { mutableStateOf<Participante?>(null) }
    var excluindo by remember { mutableStateOf<Participante?>(null) }

    Box(modifier.fillMaxSize()) {
        if (lista.isEmpty()) {
            Text(
                "Nenhum participante cadastrado.\nToque em + para adicionar.",
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(32.dp),
                textAlign = TextAlign.Center
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 96.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(lista, key = { it.id }) { p ->
                    Card(Modifier.fillMaxWidth()) {
                        Row(
                            Modifier.padding(start = 16.dp, top = 4.dp, bottom = 4.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(p.nome, style = MaterialTheme.typography.titleMedium)
                                if (!p.ativo) {
                                    Text(
                                        "Inativo",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                }
                            }
                            IconButton(onClick = { editando = p }) {
                                Icon(Icons.Default.Edit, contentDescription = "Editar")
                            }
                            IconButton(onClick = { excluindo = p }) {
                                Icon(Icons.Default.Delete, contentDescription = "Excluir")
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { criando = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Adicionar participante")
        }
    }

    if (criando) {
        DialogoParticipante(
            inicial = null,
            onConfirmar = { nome, _ ->
                vm.adicionar(nome)
                criando = false
            },
            onCancelar = { criando = false }
        )
    }

    editando?.let { p ->
        DialogoParticipante(
            inicial = p,
            onConfirmar = { nome, ativo ->
                vm.atualizar(p.copy(nome = nome, ativo = ativo))
                editando = null
            },
            onCancelar = { editando = null }
        )
    }

    excluindo?.let { p ->
        AlertDialog(
            onDismissRequest = { excluindo = null },
            title = { Text("Excluir participante?") },
            text = { Text("${p.nome} e todas as faltas registradas dele(a) serão apagados.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.excluir(p)
                    excluindo = null
                }) { Text("Excluir") }
            },
            dismissButton = { TextButton(onClick = { excluindo = null }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun DialogoParticipante(
    inicial: Participante?,
    onConfirmar: (nome: String, ativo: Boolean) -> Unit,
    onCancelar: () -> Unit
) {
    var nome by remember { mutableStateOf(inicial?.nome ?: "") }
    var ativo by remember { mutableStateOf(inicial?.ativo ?: true) }

    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(if (inicial == null) "Novo participante" else "Editar participante") },
        text = {
            Column {
                OutlinedTextField(
                    value = nome,
                    onValueChange = { nome = it },
                    label = { Text("Nome") },
                    singleLine = true
                )
                if (inicial != null) {
                    Row(
                        Modifier.padding(top = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Switch(checked = ativo, onCheckedChange = { ativo = it })
                        Text("Ativo", Modifier.padding(start = 8.dp))
                    }
                    Text(
                        "Participantes inativos não aparecem na lista de lançamento, mas o histórico é mantido.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirmar(nome.trim(), ativo) },
                enabled = nome.isNotBlank()
            ) { Text("Salvar") }
        },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar") } }
    )
}
