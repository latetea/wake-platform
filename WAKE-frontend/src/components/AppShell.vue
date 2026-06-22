<template>
  <div class="page-shell">
    <el-container>
      <el-aside width="248px" class="side">
        <div class="brand">
          <div class="badge">WAKE</div>
          <div>
            <div class="name">威客任务平台</div>
            <div class="sub">{{ roleLabel }}</div>
          </div>
        </div>
        <el-menu
          :default-active="$route.path"
          class="menu"
          background-color="transparent"
          text-color="#445066"
          active-text-color="#091426"
          @select="handleSelect"
        >
          <el-menu-item index="/tasks">任务大厅</el-menu-item>
          <el-menu-item v-if="isEmployer || isFreelancer" index="/my/tasks">我的任务</el-menu-item>
          <el-menu-item v-if="isFreelancer || isAdmin" index="/my/assignments">承接记录</el-menu-item>
          <el-menu-item v-if="isEmployer" index="/publish">发布任务</el-menu-item>
          <el-menu-item v-if="!isAdmin" index="/reviews">评价管理</el-menu-item>
          <el-menu-item v-if="isEmployer || isAdmin" index="/payments">支付管理</el-menu-item>
          <el-menu-item index="/settings">账号设置</el-menu-item>
          <el-submenu v-if="isAdmin" index="admin">
            <template #title>后台管理</template>
            <el-menu-item index="/admin/stats">统计分析</el-menu-item>
            <el-menu-item index="/admin/users">用户管理</el-menu-item>
            <el-menu-item index="/admin/tasks">任务管理</el-menu-item>
            <el-menu-item index="/admin/reviews">评价管理</el-menu-item>
            <el-menu-item index="/admin/payments">支付记录</el-menu-item>
          </el-submenu>
        </el-menu>
      </el-aside>
      <el-container>
        <el-header class="topbar">
          <div>
            <div class="top-title">{{ title }}</div>
            <div class="top-sub">{{ subtitle }}</div>
          </div>
          <div class="top-actions">
            <el-tag effect="plain">{{ roleLabel }}</el-tag>
            <el-dropdown @command="handleCommand">
              <span class="user-link">
                {{ (user && user.username) || "未登录用户" }}
                <i class="el-icon-arrow-down el-icon--right" />
              </span>
              <el-dropdown-menu slot="dropdown">
                <el-dropdown-item command="/settings">账号设置</el-dropdown-item>
                <el-dropdown-item command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </el-dropdown>
          </div>
        </el-header>
        <el-main class="main">
          <slot />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script>
import { mapState, mapGetters } from "vuex";
import { ROLE_LABELS } from "../utils/constants";
import { logout } from "../api/auth";

export default {
  name: "AppShell",
  props: {
    title: { type: String, default: "" },
    subtitle: { type: String, default: "" }
  },
  computed: {
    ...mapState("session", ["user"]),
    ...mapGetters("session", ["role"]),
    roleLabel() {
      return ROLE_LABELS[this.role] || "访客";
    },
    isAdmin() {
      return this.role === "ADMIN";
    },
    isEmployer() {
      return this.role === "EMPLOYER";
    },
    isFreelancer() {
      return this.role === "FREELANCER";
    }
  },
  methods: {
    handleSelect(path) {
      if (path !== this.$route.path) {
        this.$router.push(path);
      }
    },
    async handleCommand(command) {
      if (command === "logout") {
        try {
          await logout();
        } catch (error) {
          // Keep client logout even if the server session is already invalid.
        }
        this.$store.commit("session/clearSession");
        this.$router.replace("/auth");
        return;
      }
      this.$router.push(command);
    }
  }
};
</script>

<style scoped>
.side {
  min-height: 100vh;
  border-right: 1px solid var(--line);
  background: linear-gradient(180deg, #fdfefe 0%, #eef4ff 100%);
  padding: 18px 14px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 28px;
  padding: 10px;
}

.badge {
  width: 46px;
  height: 46px;
  border-radius: 14px;
  background: linear-gradient(135deg, #091426, #006a61);
  color: #fff;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
}

.name {
  font-weight: 700;
  color: var(--primary);
}

.sub {
  color: var(--muted);
  font-size: 13px;
  margin-top: 3px;
}

.menu {
  border: none;
}

.topbar {
  height: auto !important;
  min-height: 82px;
  padding: 18px 28px;
  background: rgba(255, 255, 255, 0.72);
  border-bottom: 1px solid var(--line);
  backdrop-filter: blur(12px);
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.top-title {
  font-size: 22px;
  font-weight: 700;
  color: var(--primary);
}

.top-sub {
  font-size: 13px;
  color: var(--muted);
  margin-top: 5px;
}

.top-actions {
  display: flex;
  align-items: center;
  gap: 16px;
}

.user-link {
  cursor: pointer;
  color: var(--primary);
  font-weight: 600;
}

.main {
  padding: 28px !important;
}

@media (max-width: 960px) {
  .side {
    display: none;
  }
}
</style>
