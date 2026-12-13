package com.hueberpedro.myday.companheiro

import org.json.JSONObject

/** Validacao do contrato myday.json (versao 1) e empacotamento. */
object Contrato {
    const val LIMITE_PACOTE_BYTES = 1024

    fun validar(textoJson: String): List<String> {
        val dados = try {
            JSONObject(textoJson)
        } catch (e: Exception) {
            return listOf("JSON invalido: " + e.message)
        }
        val erros = mutableListOf<String>()
        if (dados.optInt("versao", -1) != 1) erros.add("versao deve ser 1")
        for (secao in listOf("hoje", "sono", "corpo", "contas", "meta")) {
            if (!dados.has(secao)) erros.add("falta secao: $secao")
        }
        val sono = dados.optJSONObject("sono")
        if (sono != null && sono.optString("resumo").isBlank()) {
            erros.add("falta sono.resumo (resumo do sono)")
        }
        val corpo = dados.optJSONObject("corpo")
        if (corpo != null) {
            if (corpo.optString("nivelEstresse").isBlank()) {
                erros.add("falta corpo.nivelEstresse (nivel de estresse)")
            }
            for (campo in listOf("passos", "batimentos", "spo2", "estresse")) {
                if (!corpo.has(campo) || corpo.optDouble(campo, -1.0) < 0) {
                    erros.add("corpo.$campo deve ser numero >= 0")
                }
            }
            if (corpo.optDouble("spo2", 0.0) > 100) erros.add("corpo.spo2 deve ser <= 100")
        }
        if (dados.has("contas") && dados.optJSONArray("contas") == null) {
            erros.add("contas deve ser uma lista")
        }
        val percentual = dados.optJSONObject("meta")?.optDouble("percentual", -1.0) ?: -1.0
        if (percentual < 0 || percentual > 100) {
            erros.add("meta.percentual deve estar entre 0 e 100")
        }
        return erros
    }

    /**
     * Divide o JSON em pacotes do protocolo MyDay, cada um com no
     * maximo 1 KB em UTF-8:
     * {"tipo":"myday","parte":1,"total":N,"dados":"<trecho>"}
     */
    fun empacotar(textoJson: String): List<String> {
        val compacto = JSONObject(textoJson).toString()
        val trechos = mutableListOf<String>()
        var resto = compacto
        while (resto.isNotEmpty()) {
            var trecho = ""
            for (caractere in resto) {
                val candidato = trecho + caractere
                val pacote = JSONObject()
                    .put("tipo", "myday").put("parte", 999).put("total", 999)
                    .put("dados", candidato).toString()
                if (pacote.toByteArray(Charsets.UTF_8).size > LIMITE_PACOTE_BYTES) break
                trecho = candidato
            }
            require(trecho.isNotEmpty()) { "caractere nao cabe em um pacote de 1 KB" }
            trechos.add(trecho)
            resto = resto.substring(trecho.length)
        }
        require(trechos.size <= 999) { "JSON grande demais: mais de 999 pacotes" }
        return trechos.mapIndexed { indice, trecho ->
            JSONObject()
                .put("tipo", "myday")
                .put("parte", indice + 1)
                .put("total", trechos.size)
                .put("dados", trecho)
                .toString()
        }
    }
}
