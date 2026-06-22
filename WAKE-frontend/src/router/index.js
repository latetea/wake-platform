import Vue from "vue";
import Router from "vue-router";
import store from "../store";

Vue.use(Router);

const router = new Router({
  mode: "hash",
  routes: [
    { path: "/", redirect: "/tasks" },
    { path: "/auth", component: () => import("../views/AuthView.vue"), meta: { public: true } },
    { path: "/tasks", component: () => import("../views/TaskHallView.vue") },
    { path: "/tasks/:id", component: () => import("../views/TaskDetailView.vue"), props: true },
    { path: "/publish", component: () => import("../views/PublishTaskView.vue"), meta: { roles: ["EMPLOYER"] } },
    { path: "/my/tasks", component: () => import("../views/MyTasksView.vue"), meta: { roles: ["EMPLOYER", "FREELANCER"] } },
    { path: "/my/assignments", component: () => import("../views/AssignmentsView.vue"), meta: { roles: ["FREELANCER", "ADMIN"] } },
    { path: "/reviews", component: () => import("../views/ReviewsView.vue"), meta: { roles: ["EMPLOYER", "FREELANCER", "ADMIN"] } },
    { path: "/payments", component: () => import("../views/PaymentsView.vue"), meta: { roles: ["EMPLOYER", "ADMIN"] } },
    { path: "/payments/success", component: () => import("../views/PaymentSuccessView.vue"), meta: { roles: ["EMPLOYER", "ADMIN"] } },
    { path: "/settings", component: () => import("../views/SettingsView.vue") },
    { path: "/admin/stats", component: () => import("../views/admin/AdminStatsView.vue"), meta: { roles: ["ADMIN"] } },
    { path: "/admin/users", component: () => import("../views/admin/AdminUsersView.vue"), meta: { roles: ["ADMIN"] } },
    { path: "/admin/tasks", component: () => import("../views/admin/AdminTasksView.vue"), meta: { roles: ["ADMIN"] } },
    { path: "/admin/reviews", component: () => import("../views/admin/AdminReviewsView.vue"), meta: { roles: ["ADMIN"] } },
    { path: "/admin/payments", component: () => import("../views/admin/AdminPaymentsView.vue"), meta: { roles: ["ADMIN"] } }
  ]
});

router.beforeEach(async (to, from, next) => {
  const isPublic = to.matched.some((record) => record.meta.public);
  const token = store.state.session.token;
  const user = store.state.session.user;
  if (!isPublic && !token) {
    next({ path: "/auth", query: { redirect: to.fullPath } });
    return;
  }
  if (token && !user) {
    try {
      await store.dispatch("session/refreshMe");
    } catch (error) {
      next("/auth");
      return;
    }
  }
  if (to.path === "/auth" && store.getters["session/isAuthenticated"]) {
    next(defaultHome(store.getters["session/role"]));
    return;
  }
  const roles = to.meta.roles || [];
  if (roles.length && !roles.includes(store.getters["session/role"])) {
    next(defaultHome(store.getters["session/role"]));
    return;
  }
  next();
});

function defaultHome(role) {
  if (role === "ADMIN") return "/admin/stats";
  if (role === "EMPLOYER") return "/my/tasks";
  if (role === "FREELANCER") return "/my/assignments";
  return "/tasks";
}

export default router;
