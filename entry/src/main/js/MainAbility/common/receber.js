// MyDay - recepcao dos dados enviados pelo app companheiro.
//
// Protocolo proprio do MyDay (a Huawei so transporta mensagens de
// ate 1 KB; o formato abaixo e nosso):
//   {"tipo":"myday","parte":1,"total":N,"dados":"<trecho do JSON>"}
// Concatenando "dados" na ordem das partes, volta o myday.json.
//
// API P2P usada em conectarP2p: somente metodos documentados
// oficialmente pela Huawei para wearable JS (setPeerPkgName,
// setPeerFingerPrint, registerReceiver com onSuccess/onFailure/
// onReceiveMessage, onde a mensagem chega em data como string).
// Fonte: https://developer.huawei.com/consumer/en/doc/development/connectivity-References/point-to-point-message-0000001052164296
// A criacao/importacao do objeto P2pClient nao estava no texto da
// documentacao consultada, por isso o cliente e INJETADO por quem
// chama (app.js), sem inventar construtor nem import aqui.

function validarDados(dados) {
    var erros = [];
    var secoes = ['hoje', 'sono', 'corpo', 'contas', 'meta'];
    var i;
    if (!dados || typeof dados !== 'object') {
        return ['dados nao sao um objeto JSON'];
    }
    if (dados.versao !== 1) {
        erros.push('versao deve ser 1');
    }
    for (i = 0; i < secoes.length; i++) {
        if (!dados[secoes[i]]) {
            erros.push('falta secao: ' + secoes[i]);
        }
    }
    if (dados.sono && !dados.sono.resumo) {
        erros.push('falta sono.resumo (resumo do sono)');
    }
    if (dados.corpo) {
        if (!dados.corpo.nivelEstresse) {
            erros.push('falta corpo.nivelEstresse (nivel de estresse)');
        }
        var campos = ['passos', 'batimentos', 'spo2', 'estresse'];
        for (i = 0; i < campos.length; i++) {
            var valor = dados.corpo[campos[i]];
            if (typeof valor !== 'number' || valor < 0) {
                erros.push('corpo.' + campos[i] + ' deve ser numero >= 0');
            }
        }
        if (typeof dados.corpo.spo2 === 'number' && dados.corpo.spo2 > 100) {
            erros.push('corpo.spo2 deve ser <= 100');
        }
    }
    if (dados.contas && Object.prototype.toString.call(dados.contas) !== '[object Array]') {
        erros.push('contas deve ser uma lista');
    }
    if (dados.meta && (typeof dados.meta.percentual !== 'number' ||
            dados.meta.percentual < 0 || dados.meta.percentual > 100)) {
        erros.push('meta.percentual deve estar entre 0 e 100');
    }
    return erros;
}

function atualizarStore(store, dados) {
    store.versao = dados.versao;
    store.atualizadoEm = dados.atualizadoEm;
    store.hoje = dados.hoje;
    store.sono = dados.sono;
    store.corpo = dados.corpo;
    store.contas = dados.contas;
    store.meta = dados.meta;
}

// Cria um recebedor que monta os pacotes (aceita fora de ordem e
// duplicados) e, ao completar, valida e atualiza o store.
// aoCompletar(erro, dados): erro e string ou null.
function criarRecebedor(store, aoCompletar) {
    var total = 0;
    var partes = {};
    var recebidas = 0;

    function reiniciar(novoTotal) {
        total = novoTotal;
        partes = {};
        recebidas = 0;
    }

    return {
        receberTexto: function (texto) {
            var pacote;
            try {
                pacote = JSON.parse(texto);
            } catch (e) {
                aoCompletar('pacote nao e JSON valido', null);
                return;
            }
            if (!pacote || pacote.tipo !== 'myday' ||
                    typeof pacote.parte !== 'number' ||
                    typeof pacote.total !== 'number' ||
                    typeof pacote.dados !== 'string' ||
                    pacote.parte < 1 || pacote.parte > pacote.total) {
                aoCompletar('pacote fora do protocolo myday', null);
                return;
            }
            if (pacote.total !== total) {
                reiniciar(pacote.total);
            }
            if (!partes[pacote.parte]) {
                partes[pacote.parte] = pacote.dados;
                recebidas++;
            }
            if (recebidas < total) {
                return; // ainda faltam partes
            }
            var textoCompleto = '';
            var i;
            for (i = 1; i <= total; i++) {
                textoCompleto += partes[i];
            }
            reiniciar(0);
            var dados;
            try {
                dados = JSON.parse(textoCompleto);
            } catch (e2) {
                aoCompletar('JSON montado invalido', null);
                return;
            }
            var erros = validarDados(dados);
            if (erros.length > 0) {
                aoCompletar('dados invalidos: ' + erros.join('; '), null);
                return;
            }
            atualizarStore(store, dados);
            aoCompletar(null, dados);
        }
    };
}

// Liga um P2pClient (injetado) ao recebedor, usando so a API
// documentada. fingerprint: SHA-256 do app companheiro, sem ":".
function conectarP2p(cliente, pacoteCompanheiro, fingerprint, recebedor, aoRegistrar) {
    cliente.setPeerPkgName(pacoteCompanheiro);
    if (fingerprint) {
        cliente.setPeerFingerPrint(fingerprint);
    }
    cliente.registerReceiver({
        onSuccess: function () {
            if (aoRegistrar) { aoRegistrar(null); }
        },
        onFailure: function () {
            if (aoRegistrar) { aoRegistrar('falha ao registrar receptor P2P'); }
        },
        onReceiveMessage: function (mensagem) {
            // Mensagem de texto: conteudo em mensagem.data (string).
            if (mensagem && typeof mensagem.data === 'string') {
                recebedor.receberTexto(mensagem.data);
            }
        }
    });
}

export default {
    validarDados: validarDados,
    criarRecebedor: criarRecebedor,
    conectarP2p: conectarP2p
};
