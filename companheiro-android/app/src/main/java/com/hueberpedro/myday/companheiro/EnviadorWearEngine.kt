package com.hueberpedro.myday.companheiro

/**
 * TODO: envio real via Wear Engine P2P (ainda NAO implementado).
 *
 * O que a documentacao oficial da Huawei confirma (lado Android):
 * - Dependencia Maven: com.huawei.hms:wearengine (repositorio da
 *   Huawei no build.gradle do projeto).
 * - Autorizacao do usuario: HiWear.getAuthClient(contexto)
 *   .requestPermission(callback).
 * - Cliente P2P: HiWear.getP2pClient(contexto), com
 *   setPeerPkgName("com.hueberpedro.myday") (pacote do app do
 *   relogio) e setPeerFingerPrint(fingerprint do app do relogio).
 * - Envio: Message.Builder com setPayload(texto), builder.build()
 *   e p2pClient.send(mensagem, callback); mensagem de ate 1 KB,
 *   por isso o Contrato.empacotar divide em pacotes.
 * Fonte: https://developer.huawei.com/consumer/en/codelab/WearEngine/index.html?lang=en&cardName=WearEngine
 *
 * Passos antes de ligar isto (ver README do MyDay):
 * 1. Pedir a permissao Wear Engine no AppGallery Connect para o
 *    app companheiro (pacote com.hueberpedro.myday.companheiro),
 *    registrando o fingerprint SHA-256 da chave de assinatura.
 * 2. Adicionar o repositorio Maven da Huawei e a dependencia
 *    wearengine no Gradle.
 * 3. Implementar esta classe com as APIs acima e trocar o
 *    EnviadorTesteLocal por ela no MainActivity.
 * 4. No relogio, informar o fingerprint deste companheiro em
 *    conectarP2p (common/receber.js) e no config.json, se exigido.
 *
 * Nao foi implementado agora porque o SDK Wear Engine nao esta
 * neste ambiente e a permissao ainda nao foi aprovada; inventar
 * chamadas sem compilar seria fingir que funciona.
 */
class EnviadorWearEngine : EnviadorRelogio {
    override fun enviar(pacotes: List<String>): String {
        throw UnsupportedOperationException(
            "Wear Engine ainda nao ligado. Ver TODO em EnviadorWearEngine.kt"
        )
    }
}
