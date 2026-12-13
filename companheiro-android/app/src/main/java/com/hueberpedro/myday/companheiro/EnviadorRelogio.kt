package com.hueberpedro.myday.companheiro

import android.util.Log

/** Envia os pacotes do MyDay para o relogio, um a um. */
interface EnviadorRelogio {
    /** Retorna uma descricao em portugues do que aconteceu. */
    fun enviar(pacotes: List<String>): String
}

/**
 * Implementacao local de teste: NAO envia nada ao relogio.
 * So registra os pacotes no log, para conferir tamanho e conteudo.
 */
class EnviadorTesteLocal : EnviadorRelogio {
    override fun enviar(pacotes: List<String>): String {
        for ((indice, pacote) in pacotes.withIndex()) {
            val bytes = pacote.toByteArray(Charsets.UTF_8).size
            Log.i("MyDayCompanheiro", "Pacote ${indice + 1}/${pacotes.size} ($bytes bytes): $pacote")
        }
        return "Teste local: ${pacotes.size} pacote(s) registrados no log. " +
            "Nada foi enviado ao relogio (Wear Engine ainda nao ligado)."
    }
}
