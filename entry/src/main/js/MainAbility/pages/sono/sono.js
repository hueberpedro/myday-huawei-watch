import store from '../../common/store.js';
export default {
    data: {
        horas: store.sono.horas,
        despertares: store.sono.despertares,
        qualidade: store.sono.qualidade,
        resumo: store.sono.resumo
    }
};
