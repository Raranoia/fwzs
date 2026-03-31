import { login as loginApi, getCurrentUser } from '../../api/user'
import { unreadCount } from '../../api/message'
import { adminPendingHouseCount } from '../../api/house'
import { getToken, setToken, removeToken } from '../../utils/auth'

const state = () => ({
  token: getToken(),
  info: null,
})

const mutations = {
  SET_TOKEN(state, token) {
    state.token = token
  },
  SET_INFO(state, info) {
    state.info = info
  },
}

const actions = {
  async login({ commit, dispatch }, payload) {
    const token = await loginApi(payload)
    setToken(token)
    commit('SET_TOKEN', token)
    // 登录后同步拉取未读数，刷新侧边栏红点
    const c = await unreadCount().catch(() => 0)
    commit('app/SET_UNREAD_MESSAGE_COUNT', c || 0, { root: true })
    await dispatch('fetchUserInfo')
  },
  async fetchUserInfo({ commit, rootState }) {
    const info = await getCurrentUser()
    commit('SET_INFO', info)
    // 管理员同步待审核数量
    if (info?.role === 2 && rootState?.user?.token) {
      const n = await adminPendingHouseCount().catch(() => 0)
      commit('app/SET_PENDING_HOUSE_AUDIT_COUNT', n || 0, { root: true })
    }
    return info
  },
  logout({ commit }) {
    removeToken()
    commit('SET_TOKEN', '')
    commit('SET_INFO', null)
    commit('app/SET_UNREAD_MESSAGE_COUNT', 0, { root: true })
    commit('app/SET_PENDING_HOUSE_AUDIT_COUNT', 0, { root: true })
  },
}

export default {
  namespaced: true,
  state,
  mutations,
  actions,
}

