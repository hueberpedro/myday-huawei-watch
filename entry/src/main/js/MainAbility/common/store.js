// MyDay - dados exibidos nas telas.
//
// ATENÇÃO: os valores abaixo são EXEMPLO (genéricos), apenas para o
// protótipo. Não são dados reais de saúde, contas ou finanças.
//
// Integração: common/receber.js monta os pacotes de até 1 KB
// enviados pelo companheiro Android, valida o JSON contra o
// contrato (myday-data.example.json) e atualiza este objeto.
// Falta ligar o P2pClient real no app.js (cliente injetado em
// conectarP2p) e a permissão Wear Engine. Ver README.md.
var dadosExemplo = {
    atualizadoEm: '08/12 19:30',
    hoje: {
        diaSemana: 'TER',
        data: '08/12',
        compromissos: [
            { hora: '09:00', titulo: 'Compromisso de exemplo' },
            { hora: '18:30', titulo: 'Atividade de exemplo' }
        ]
    },
    sono: {
        horas: '7h 30min',
        despertares: 2,
        qualidade: 'Boa',
        resumo: 'Sono bom, poucos despertares'
    },
    corpo: {
        passos: 8432,
        batimentos: 72,
        spo2: 98,
        estresse: 35,
        nivelEstresse: 'Baixo'
    },
    contas: [
        { nome: 'Conta de exemplo A', valor: 'R$ 100,00', vence: 'hoje' },
        { nome: 'Conta de exemplo B', valor: 'R$ 250,00', vence: 'em 3 dias' }
    ],
    meta: {
        titulo: 'Reserva mensal',
        guardado: 'R$ 1.200,00',
        alvo: 'R$ 2.000,00',
        percentual: 60
    }
};

export default dadosExemplo;
