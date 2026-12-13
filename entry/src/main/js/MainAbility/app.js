// MyDay - ponto de entrada do app Lite Wearable (FA model).
// Dados iniciais: common/store.js (exemplo).
// Recepção implementada em common/receber.js (montagem de pacotes,
// validação e atualização do store). TODO ao compilar no DevEco:
// criar o P2pClient conforme a documentação oficial da Huawei e
// chamar receber.conectarP2p(cliente,
// 'com.hueberpedro.myday.companheiro', fingerprintDoCompanheiro,
// recebedor, callback). A criação/importação do P2pClient não foi
// confirmada no texto da doc consultada, por isso não é inventada
// aqui. Ver README.md.
export default {
    onCreate: function () {
        console.info('MyDay onCreate');
    },
    onDestroy: function () {
        console.info('MyDay onDestroy');
    }
};
