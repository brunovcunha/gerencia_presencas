package com.example.faltas.ui

import android.net.Uri
import com.example.faltas.data.Backup
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
import com.example.faltas.data.AppDatabase
import com.example.faltas.data.Falta
import com.example.faltas.data.FaltaRegistro
import com.example.faltas.data.Participante
import com.example.faltas.data.Reuniao
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import kotlinx.coroutines.flow.map

// Critérios de "falta recorrente" (ajuste como preferir)
const val LIMITE_FALTAS = 3      // 3 ou mais faltas no período
const val LIMITE_SEQUENCIA = 2   // ou 2 faltas seguidas nas últimas reuniões

data class ItemAnalise(
    val participanteId: Long,
    val nome: String,
    val faltas: Int,
    val totalReunioes: Int,
    val sequenciaAtual: Int,
    val datas: List<LocalDate>
) {
    val percentual: Int get() = if (totalReunioes == 0) 0 else faltas * 100 / totalReunioes
    val recorrente: Boolean get() = faltas >= LIMITE_FALTAS || sequenciaAtual >= LIMITE_SEQUENCIA
}

data class Analise(
    val totalReunioes: Int = 0,
    val itens: List<ItemAnalise> = emptyList()
)

@OptIn(ExperimentalCoroutinesApi::class)
class FaltasViewModel(app: Application) : AndroidViewModel(app) {

    private val db = AppDatabase.obter(app)
    private val participanteDao = db.participanteDao()
    private val reuniaoDao = db.reuniaoDao()
    private val faltaDao = db.faltaDao()

    private fun <T> kotlinx.coroutines.flow.Flow<T>.comoEstado(inicial: T): StateFlow<T> =
        stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), inicial)

    // ---------- Participantes (CRUD) ----------

    val participantes: StateFlow<List<Participante>> =
        participanteDao.observarTodos().comoEstado(emptyList())

    val ativos: StateFlow<List<Participante>> =
        participanteDao.observarAtivos().comoEstado(emptyList())

    fun adicionar(nome: String) {
        viewModelScope.launch { participanteDao.inserir(Participante(nome = nome)) }
    }

    fun atualizar(participante: Participante) {
        viewModelScope.launch { participanteDao.atualizar(participante) }
    }

    fun excluir(participante: Participante) {
        viewModelScope.launch { participanteDao.excluir(participante) }
    }

    // ---------- Lançamento de faltas por data ----------

    private val _data = MutableStateFlow(LocalDate.now())
    val data: StateFlow<LocalDate> = _data.asStateFlow()

    private val _marcados = MutableStateFlow<Set<Long>>(emptySet())
    val marcados: StateFlow<Set<Long>> = _marcados.asStateFlow()

    private val _listaSalva = MutableStateFlow(false)
    val listaSalva: StateFlow<Boolean> = _listaSalva.asStateFlow()

    val datasComReuniao: StateFlow<Set<Long>> =
        reuniaoDao.todasAsDatas().map { it.toSet() }.comoEstado(emptySet())

    init {
        carregarDia(_data.value)
    }

    fun selecionarData(nova: LocalDate) {
        _data.value = nova
        carregarDia(nova)
    }

    private fun carregarDia(dia: LocalDate) {
        viewModelScope.launch {
            val reuniao = reuniaoDao.buscarPorData(dia.toEpochDay())
            _listaSalva.value = reuniao != null
            _marcados.value =
                if (reuniao == null) emptySet() else faltaDao.idsDaReuniao(reuniao.id).toSet()
        }
    }

    fun alternarFalta(participanteId: Long) {
        _marcados.update { if (participanteId in it) it - participanteId else it + participanteId }
    }

    fun salvarLista(aoConcluir: () -> Unit) {
        viewModelScope.launch {
            val dia = _data.value.toEpochDay()
            db.withTransaction {
                val reuniaoId = reuniaoDao.buscarPorData(dia)?.id
                    ?: reuniaoDao.inserir(Reuniao(data = dia))
                faltaDao.limparDaReuniao(reuniaoId)
                faltaDao.inserirTodas(
                    _marcados.value.map { Falta(reuniaoId = reuniaoId, participanteId = it) }
                )
            }
            _listaSalva.value = true
            aoConcluir()
        }
    }

    fun excluirLista() {
        viewModelScope.launch {
            reuniaoDao.excluirPorData(_data.value.toEpochDay())
            _listaSalva.value = false
            _marcados.value = emptySet()
        }
    }

    // ---------- Backup ----------

    fun exportarBackup(uri: Uri, aoConcluir: (String) -> Unit) {
        viewModelScope.launch {
            val mensagem = try {
                Backup.exportar(getApplication<Application>(), db, uri)
                "Backup salvo com sucesso"
            } catch (e: Exception) {
                "Não foi possível salvar o backup: ${e.message}"
            }
            aoConcluir(mensagem)
        }
    }

    fun importarBackup(uri: Uri, aoConcluir: (String) -> Unit) {
        viewModelScope.launch {
            val mensagem = try {
                Backup.importar(getApplication<Application>(), db, uri)
                carregarDia(_data.value) // atualiza a lista de faltas da data aberta
                "Backup restaurado com sucesso"
            } catch (e: Exception) {
                "Não foi possível restaurar: ${e.message}"
            }
            aoConcluir(mensagem)
        }
    }

    // ---------- Análise ----------

    private val _dias = MutableStateFlow(30)
    val dias: StateFlow<Int> = _dias.asStateFlow()

    fun definirPeriodo(dias: Int) {
        _dias.value = dias
    }

    val analise: StateFlow<Analise> = _dias.flatMapLatest { dias ->
        val fim = LocalDate.now().toEpochDay()
        val inicio = fim - (dias - 1)
        combine(
            participanteDao.observarTodos(),
            reuniaoDao.idsNoPeriodo(inicio, fim),
            faltaDao.noPeriodo(inicio, fim)
        ) { participantes, reunioes, faltas ->
            calcularAnalise(participantes, reunioes, faltas)
        }
    }.comoEstado(Analise())
}

private fun calcularAnalise(
    participantes: List<Participante>,
    reunioesRecentesPrimeiro: List<Long>,
    faltas: List<FaltaRegistro>
): Analise {
    val faltasPorParticipante: Map<Long, List<FaltaRegistro>> =
        faltas.groupBy { it.participanteId }

    val itens = participantes.mapNotNull { p ->
        val registros = faltasPorParticipante[p.id] ?: return@mapNotNull null
        val reunioesFaltadas = registros.map { it.reuniaoId }.toSet()

        var sequencia = 0
        for (reuniaoId in reunioesRecentesPrimeiro) {
            if (reuniaoId in reunioesFaltadas) sequencia++ else break
        }

        ItemAnalise(
            participanteId = p.id,
            nome = p.nome,
            faltas = reunioesFaltadas.size,
            totalReunioes = reunioesRecentesPrimeiro.size,
            sequenciaAtual = sequencia,
            datas = registros.map { LocalDate.ofEpochDay(it.data) }.sortedDescending()
        )
    }.sortedWith(compareByDescending<ItemAnalise> { it.faltas }.thenBy { it.nome.lowercase() })

    return Analise(totalReunioes = reunioesRecentesPrimeiro.size, itens = itens)
}
