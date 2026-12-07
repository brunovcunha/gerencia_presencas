package com.example.faltas.data

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.time.LocalDateTime

object Backup {
    private const val VERSAO = 1

    /** Grava todos os dados do app no arquivo escolhido pelo usuário. */
    suspend fun exportar(context: Context, db: AppDatabase, uri: Uri) {
        val participantes = db.participanteDao().listarTodos()
        val reunioes = db.reuniaoDao().listarTodas()
        val faltas = db.faltaDao().listarTodas()

        val json = JSONObject()
        json.put("app", "faltas")
        json.put("versao", VERSAO)
        json.put("exportadoEm", LocalDateTime.now().toString())
        json.put("participantes", JSONArray().also { arr ->
            participantes.forEach {
                arr.put(JSONObject().put("id", it.id).put("nome", it.nome).put("ativo", it.ativo))
            }
        })
        json.put("reunioes", JSONArray().also { arr ->
            reunioes.forEach {
                arr.put(JSONObject().put("id", it.id).put("data", it.data))
            }
        })
        json.put("faltas", JSONArray().also { arr ->
            faltas.forEach {
                arr.put(
                    JSONObject()
                        .put("id", it.id)
                        .put("reuniaoId", it.reuniaoId)
                        .put("participanteId", it.participanteId)
                )
            }
        })

        withContext(Dispatchers.IO) {
            val saida = context.contentResolver.openOutputStream(uri, "wt")
                ?: throw IllegalStateException("Não foi possível criar o arquivo")
            saida.use { it.write(json.toString(2).toByteArray(Charsets.UTF_8)) }
        }
    }

    /** Lê o arquivo e SUBSTITUI todos os dados atuais pelos do backup. */
    suspend fun importar(context: Context, db: AppDatabase, uri: Uri) {
        val texto = withContext(Dispatchers.IO) {
            val entrada = context.contentResolver.openInputStream(uri)
                ?: throw IllegalStateException("Não foi possível abrir o arquivo")
            entrada.use { it.readBytes().toString(Charsets.UTF_8) }
        }

        // Lê e valida tudo ANTES de mexer no banco
        val (participantes, reunioes, faltas) = try {
            val json = JSONObject(texto)
            if (json.optString("app") != "faltas") {
                throw IllegalArgumentException("Este arquivo não é um backup deste aplicativo")
            }
            if (json.optInt("versao", 0) > VERSAO) {
                throw IllegalArgumentException("Backup gerado por uma versão mais nova do app")
            }
            Triple(
                json.getJSONArray("participantes").mapObjetos {
                    Participante(it.getLong("id"), it.getString("nome"), it.getBoolean("ativo"))
                },
                json.getJSONArray("reunioes").mapObjetos {
                    Reuniao(it.getLong("id"), it.getLong("data"))
                },
                json.getJSONArray("faltas").mapObjetos {
                    Falta(it.getLong("id"), it.getLong("reuniaoId"), it.getLong("participanteId"))
                }
            )
        } catch (e: JSONException) {
            throw IllegalArgumentException("Arquivo de backup inválido ou corrompido")
        }

        // Tudo ou nada: se algo falhar, os dados atuais são mantidos
        db.withTransaction {
            db.faltaDao().apagarTodas()
            db.reuniaoDao().apagarTodas()
            db.participanteDao().apagarTodos()
            db.participanteDao().inserirTodos(participantes)
            db.reuniaoDao().inserirTodas(reunioes)
            db.faltaDao().inserirTodas(faltas)
        }
    }

    private fun <T> JSONArray.mapObjetos(transformar: (JSONObject) -> T): List<T> =
        List(length()) { i -> transformar(getJSONObject(i)) }
}