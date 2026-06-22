import { fetchMe } from "../api/auth";
import { clearToken, clearUser, getToken, getUser, setToken, setUser } from "../utils/storage";

export const session = {
  namespaced: true,
  state: () => ({
    token: getToken(),
    user: getUser(),
    loading: false
  }),
  getters: {
    isAuthenticated(state) {
      return Boolean(state.token);
    },
    role(state) {
      return state.user && state.user.role;
    }
  },
  mutations: {
    setLoading(state, loading) {
      state.loading = loading;
    },
    setSession(state, { token, user }) {
      state.token = token;
      state.user = user;
      setToken(token);
      setUser(user);
    },
    setUser(state, user) {
      state.user = user;
      setUser(user);
    },
    clearSession(state) {
      state.token = "";
      state.user = null;
      clearToken();
      clearUser();
    }
  },
  actions: {
    async refreshMe({ commit, state }) {
      if (!state.token) return null;
      commit("setLoading", true);
      try {
        const user = await fetchMe();
        commit("setUser", user);
        return user;
      } finally {
        commit("setLoading", false);
      }
    }
  }
};

export function bootstrapSession(store) {
  if (getToken() && !getUser()) {
    store.dispatch("session/refreshMe").catch(() => {
      store.commit("session/clearSession");
    });
  }
}
