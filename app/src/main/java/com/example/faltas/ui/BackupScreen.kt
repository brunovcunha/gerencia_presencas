package com.example.faltas.ui

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.time.LocalDate

@Composable
fun BackupScreen(vm: FaltasViewModel, modifier: Modifier = Modifier) {
    val contexto = LocalContext.current
    var arquivoParaImportar by remember { mutableStateOf<Uri?>(null) }
    val avisar: (String) -> Unit = { Toast.makeText(contexto, it, Toast.LENGTH_LONG).show() }

    // Seletor "Salvar como..." do Android
    val criarArquivo = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) vm.exportarBackup(uri, avisar)
    }

    // Seletor "Abrir arquivo" do Android
    val abrirArquivo = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) arquivoParaImportar = uri
    }

    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("Salvar backup", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Gera um arquivo com todos os participantes, reuniões e faltas. " +
                            "Guarde-o fora do celular (Google Drive, e-mail, computador) " +
                            "para não perder os dados se o app for desinstalado ou o aparelho trocado.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { criarArquivo.launch("backup-faltas-${LocalDate.now()}.json") },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Exportar backup") }
            }
        }

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("Restaurar backup", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Escolha um arquivo de backup gerado por este app. " +
                            "Atenção: os dados atuais serão substituídos pelos do arquivo.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = { abrirArquivo.launch(arrayOf("*/*")) },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Importar backup") }
            }
        }
    }

    arquivoParaImportar?.let { uri ->
        AlertDialog(
            onDismissRequest = { arquivoParaImportar = null },
            title = { Text("Restaurar backup?") },
            text = {
                Text("Todos os dados atuais do app serão apagados e substituídos pelos do arquivo escolhido.")
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.importarBackup(uri, avisar)
                    arquivoParaImportar = null
                }) { Text("Restaurar") }
            },
            dismissButton = {
                TextButton(onClick = { arquivoParaImportar = null }) { Text("Cancelar") }
            }
        )
    }
}