import { createStore } from 'vuex'
import createPersistedState from 'vuex-persistedstate'

export default createStore({
    state: {
        menu: []
    },
    mutations: {
        SET_MENU(state, menuList) {
            state.menu = menuList
            // 这里不用再调用 addNewRoute 了
        }
    },
    getters: {
        GET_MENU: state => state.menu
    },
    plugins: [
        createPersistedState()
    ]
})