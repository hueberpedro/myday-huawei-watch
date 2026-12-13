import store from '../../common/store.js';
export default {
    data: {
        titulo: store.meta.titulo,
        percentual: store.meta.percentual,
        guardado: store.meta.guardado,
        alvo: store.meta.alvo
    }
};
