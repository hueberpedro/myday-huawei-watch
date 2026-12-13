package com.hueberpedro.myday.companheiro

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

/**
 * Tela unica do companheiro MyDay, em portugues:
 * mostra/edita o JSON atual, importa um myday.json gerado externamente,
 * valida o contrato e "envia" os pacotes (teste local por ora).
 */
class MainActivity : Activity() {

    private val enviador: EnviadorRelogio = EnviadorTesteLocal()
    private lateinit var campoJson: EditText
    private lateinit var textoStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val raiz = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
            setBackgroundColor(Color.BLACK)
        }
        fun titulo(texto: String, tamanho: Float, cor: Int) = TextView(this).apply {
            this.text = texto
            textSize = tamanho
            setTextColor(cor)
        }
        raiz.addView(titulo("MyDay Companheiro", 26f, Color.rgb(0, 200, 180)))
        raiz.addView(titulo(
            "Cole ou importe um myday.json gerado externamente, valide e envie para o relogio.",
            15f, Color.LTGRAY
        ))

        campoJson = EditText(this).apply {
            setText(EXEMPLO_JSON)
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
            hint = "JSON do MyDay"
            minLines = 10
            gravity = android.view.Gravity.TOP
        }
        raiz.addView(campoJson, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        fun botao(texto: String, acao: () -> Unit) = Button(this).apply {
            this.text = texto
            setOnClickListener { acao() }
        }
        raiz.addView(botao("Importar myday.json") { importar() })
        raiz.addView(botao("Validar") { validar(mostrarOk = true) })
        raiz.addView(botao("Enviar para o relogio") { enviar() })

        textoStatus = titulo("", 15f, Color.WHITE)
        raiz.addView(ScrollView(this).apply { addView(textoStatus) },
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))

        setContentView(raiz)
    }

    private fun importar() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
        }
        startActivityForResult(intent, CODIGO_IMPORTAR)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != CODIGO_IMPORTAR || resultCode != RESULT_OK) return
        val uri: Uri = data?.data ?: return
        try {
            val texto = contentResolver.openInputStream(uri)
                ?.bufferedReader(Charsets.UTF_8)?.readText()
                ?: throw IllegalStateException("arquivo vazio")
            campoJson.setText(texto)
            validar(mostrarOk = true)
        } catch (e: Exception) {
            textoStatus.text = "Erro ao importar: " + e.message
        }
    }

    private fun validar(mostrarOk: Boolean): Boolean {
        val erros = Contrato.validar(campoJson.text.toString())
        textoStatus.text = if (erros.isEmpty()) {
            if (mostrarOk) "JSON valido: secoes hoje/sono/corpo/contas/meta, " +
                "resumo do sono e nivel de estresse presentes." else ""
        } else {
            "Problemas:\n- " + erros.joinToString("\n- ")
        }
        return erros.isEmpty()
    }

    private fun enviar() {
        if (!validar(mostrarOk = false)) return
        try {
            val pacotes = Contrato.empacotar(campoJson.text.toString())
            textoStatus.text = enviador.enviar(pacotes)
        } catch (e: Exception) {
            textoStatus.text = "Erro ao enviar: " + e.message
        }
    }

    companion object {
        private const val CODIGO_IMPORTAR = 1
        // Exemplo generico, igual ao myday-data.example.json.
        private const val EXEMPLO_JSON =
            "{\"versao\":1,\"atualizadoEm\":\"08/12 19:30\"," +
            "\"hoje\":{\"diaSemana\":\"TER\",\"data\":\"08/12\",\"compromissos\":[" +
            "{\"hora\":\"09:00\",\"titulo\":\"Compromisso de exemplo\"}]}," +
            "\"sono\":{\"horas\":\"7h 30min\",\"despertares\":2,\"qualidade\":\"Boa\"," +
            "\"resumo\":\"Sono bom, poucos despertares\"}," +
            "\"corpo\":{\"passos\":8432,\"batimentos\":72,\"spo2\":98,\"estresse\":35," +
            "\"nivelEstresse\":\"Baixo\"}," +
            "\"contas\":[{\"nome\":\"Conta de exemplo A\",\"valor\":\"R$ 100,00\",\"vence\":\"hoje\"}]," +
            "\"meta\":{\"titulo\":\"Reserva mensal\",\"guardado\":\"R$ 1.200,00\"," +
            "\"alvo\":\"R$ 2.000,00\",\"percentual\":60}}"
    }
}
