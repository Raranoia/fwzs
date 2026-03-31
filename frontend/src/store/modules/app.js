const state = () => ({
  collapsed: false,
  unreadMessageCount: 0,
  pendingHouseAuditCount: 0,
})

const mutations = {
  TOGGLE_COLLAPSE(state) {
    state.collapsed = !state.collapsed
  },
  SET_UNREAD_MESSAGE_COUNT(state, n) {
    state.unreadMessageCount = Number(n || 0)
  },
  SET_PENDING_HOUSE_AUDIT_COUNT(state, n) {
    state.pendingHouseAuditCount = Number(n || 0)
  },
}

export default {
  namespaced: true,
  state,
  mutations,
}

