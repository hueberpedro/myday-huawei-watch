import store from '../../common/store.js';
export default {
    data: {
        diaSemana: store.hoje.diaSemana,
        data: store.hoje.data,
        compromissos: store.hoje.compromissos
    }
};
