package com.example.faltas.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ParticipanteDao {
    @Query("SELECT * FROM participante ORDER BY nome COLLATE NOCASE")
    fun observarTodos(): Flow<List<Participante>>

    @Query("SELECT * FROM participante WHERE ativo = 1 ORDER BY nome COLLATE NOCASE")
    fun observarAtivos(): Flow<List<Participante>>

    @Insert
    suspend fun inserir(participante: Participante): Long

    @Update
    suspend fun atualizar(participante: Participante)

    @Delete
    suspend fun excluir(participante: Participante)

    @Query("SELECT * FROM participante")
    suspend fun listarTodos(): List<Participante>

    @Insert
    suspend fun inserirTodos(participantes: List<Participante>)

    @Query("DELETE FROM participante")
    suspend fun apagarTodos()
}

@Dao
interface ReuniaoDao {
    @Query("SELECT * FROM reuniao WHERE data = :data LIMIT 1")
    suspend fun buscarPorData(data: Long): Reuniao?

    @Insert
    suspend fun inserir(reuniao: Reuniao): Long

    @Query("DELETE FROM reuniao WHERE data = :data")
    suspend fun excluirPorData(data: Long)

    @Query("SELECT data FROM reuniao")
    fun todasAsDatas(): Flow<List<Long>>

    /** IDs das reuniões do período, da mais recente para a mais antiga. */
    @Query("SELECT id FROM reuniao WHERE data BETWEEN :inicio AND :fim ORDER BY data DESC")
    fun idsNoPeriodo(inicio: Long, fim: Long): Flow<List<Long>>

    @Query("SELECT * FROM reuniao")
    suspend fun listarTodas(): List<Reuniao>

    @Insert
    suspend fun inserirTodas(reunioes: List<Reuniao>)

    @Query("DELETE FROM reuniao")
    suspend fun apagarTodas()
}

@Dao
interface FaltaDao {
    @Query("SELECT participanteId FROM falta WHERE reuniaoId = :reuniaoId")
    suspend fun idsDaReuniao(reuniaoId: Long): List<Long>

    @Query("DELETE FROM falta WHERE reuniaoId = :reuniaoId")
    suspend fun limparDaReuniao(reuniaoId: Long)

    @Insert
    suspend fun inserirTodas(faltas: List<Falta>)

    @Query(
        """
    SELECT f.participanteId AS participanteId, f.reuniaoId AS reuniaoId, r.data AS data
    FROM falta f
    INNER JOIN reuniao r ON r.id = f.reuniaoId
    WHERE r.data BETWEEN :inicio AND :fim
    """
    )
    fun noPeriodo(inicio: Long, fim: Long): Flow<List<FaltaRegistro>>

    @Query("SELECT * FROM falta")
    suspend fun listarTodas(): List<Falta>

    @Query("DELETE FROM falta")
    suspend fun apagarTodas()
}
