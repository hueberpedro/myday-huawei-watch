import store from '../../common/store.js';
export default {
    data: {
        passos: store.corpo.passos,
        batimentos: store.corpo.batimentos,
        spo2: store.corpo.spo2,
        estresse: store.corpo.estresse,
        nivelEstresse: store.corpo.nivelEstresse
    }
};
