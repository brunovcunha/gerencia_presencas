package com.example.faltas.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** Pessoa que participa das reuniões. */
@Entity(tableName = "participante")
data class Participante(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nome: String,
    val ativo: Boolean = true
)

/** Uma reunião lançada. `data` guarda LocalDate.toEpochDay() (dias desde 1970). */
@Entity(tableName = "reuniao", indices = [Index(value = ["data"], unique = true)])
data class Reuniao(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val data: Long
)

/** Registro de que um participante FALTOU em uma reunião. */
@Entity(
    tableName = "falta",
    foreignKeys = [
        ForeignKey(
            entity = Participante::class,
            parentColumns = ["id"],
            childColumns = ["participanteId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Reuniao::class,
            parentColumns = ["id"],
            childColumns = ["reuniaoId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["reuniaoId", "participanteId"], unique = true),
        Index(value = ["participanteId"])
    ]
)
data class Falta(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val reuniaoId: Long,
    val participanteId: Long
)

/** Resultado simples de consulta (não é tabela). */
data class FaltaRegistro(
    val participanteId: Long,
    val reuniaoId: Long,
    val data: Long
)
