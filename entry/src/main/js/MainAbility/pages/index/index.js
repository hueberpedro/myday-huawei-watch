import router from '@system.router';
import store from '../../common/store.js';
export default {
    data: { atualizadoEm: store.atualizadoEm },
    abrirHoje: function () { router.push({ uri: 'pages/hoje/hoje' }); },
    abrirSono: function () { router.push({ uri: 'pages/sono/sono' }); },
    abrirCorpo: function () { router.push({ uri: 'pages/corpo/corpo' }); },
    abrirContas: function () { router.push({ uri: 'pages/contas/contas' }); },
    abrirMeta: function () { router.push({ uri: 'pages/meta/meta' }); }
};
