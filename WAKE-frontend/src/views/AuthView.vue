<template>
  <div class="auth-page">
    <div class="auth-card">
      <section class="auth-side">
        <div>
          <div class="logo">WAKE</div>
          <h1>威客任务平台</h1>
          <p>连接雇主与威客，覆盖任务发布、承接、评价、支付与平台管理的完整流程。</p>
        </div>
        <div class="stats">
          <div>
            <strong>安全交易</strong>
            <span>支付与交付全流程可追踪</span>
          </div>
          <div>
            <strong>角色清晰</strong>
            <span>支持雇主、威客、管理员三端联动</span>
          </div>
        </div>
      </section>
      <section class="auth-main">
        <el-tabs v-model="activeTab" stretch>
          <el-tab-pane label="登录" name="login">
            <el-form ref="loginForm" :model="loginForm" :rules="loginRules" label-position="top">
              <el-form-item label="用户名" prop="username">
                <el-input v-model="loginForm.username" placeholder="请输入用户名" />
              </el-form-item>
              <el-form-item label="密码" prop="password">
                <el-input v-model="loginForm.password" show-password placeholder="请输入密码" />
              </el-form-item>
              <el-button type="primary" :loading="loading" style="width: 100%" @click="submitLogin">
                登录平台
              </el-button>
            </el-form>
            <div class="link-row">
              <a @click="resetVisible = true">忘记密码</a>
            </div>
          </el-tab-pane>
          <el-tab-pane label="注册" name="register">
            <el-form ref="registerForm" :model="registerForm" :rules="registerRules" label-position="top">
              <el-form-item label="用户名" prop="username">
                <el-input v-model="registerForm.username" />
              </el-form-item>
              <el-form-item label="邮箱" prop="email">
                <el-input v-model="registerForm.email" />
              </el-form-item>
              <el-form-item label="手机号">
                <el-input v-model="registerForm.phone" />
              </el-form-item>
              <el-form-item label="角色" prop="role">
                <el-select v-model="registerForm.role">
                  <el-option label="雇主" value="EMPLOYER" />
                  <el-option label="威客" value="FREELANCER" />
                  <el-option label="管理员" value="ADMIN" />
                </el-select>
              </el-form-item>
              <el-form-item label="密码" prop="password">
                <el-input v-model="registerForm.password" show-password />
              </el-form-item>
              <el-button type="primary" :loading="loading" style="width: 100%" @click="submitRegister">
                注册账号
              </el-button>
            </el-form>
          </el-tab-pane>
        </el-tabs>
      </section>
    </div>

    <el-dialog title="重置密码" :visible.sync="resetVisible" width="440px">
      <el-form ref="resetForm" :model="resetForm" :rules="resetRules" label-position="top" class="dialog-form">
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="resetForm.email" />
        </el-form-item>
        <el-form-item label="验证码" prop="code">
          <el-input v-model="resetForm.code">
            <el-button slot="append" :disabled="codeLoading" @click="sendCode">发送验证码</el-button>
          </el-input>
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="resetForm.newPassword" show-password />
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="resetVisible = false">取消</el-button>
        <el-button type="primary" :loading="loading" @click="submitReset">确认重置</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import { login, register, resetPassword, sendResetCode } from "../api/auth";

export default {
  name: "AuthView",
  data() {
    return {
      activeTab: "login",
      loading: false,
      codeLoading: false,
      resetVisible: false,
      loginForm: {
        username: "",
        password: ""
      },
      registerForm: {
        username: "",
        email: "",
        phone: "",
        role: "EMPLOYER",
        password: ""
      },
      resetForm: {
        email: "",
        code: "",
        newPassword: ""
      },
      loginRules: {
        username: [{ required: true, message: "请输入用户名", trigger: "blur" }],
        password: [{ required: true, message: "请输入密码", trigger: "blur" }]
      },
      registerRules: {
        username: [{ required: true, message: "请输入用户名", trigger: "blur" }],
        email: [{ required: true, message: "请输入邮箱", trigger: "blur" }],
        role: [{ required: true, message: "请选择角色", trigger: "change" }],
        password: [{ required: true, message: "请输入密码", trigger: "blur" }]
      },
      resetRules: {
        email: [{ required: true, message: "请输入邮箱", trigger: "blur" }],
        code: [{ required: true, message: "请输入验证码", trigger: "blur" }],
        newPassword: [{ required: true, message: "请输入新密码", trigger: "blur" }]
      }
    };
  },
  methods: {
    async submitLogin() {
      const valid = await this.$refs.loginForm.validate().catch(() => false);
      if (!valid) return;
      this.loading = true;
      try {
        const data = await login(this.loginForm);
        this.$store.commit("session/setSession", data);
        this.$router.replace(this.$route.query.redirect || this.defaultHome(data.user.role));
      } finally {
        this.loading = false;
      }
    },
    async submitRegister() {
      const valid = await this.$refs.registerForm.validate().catch(() => false);
      if (!valid) return;
      this.loading = true;
      try {
        await register(this.registerForm);
        this.$message.success("注册成功，请直接登录");
        this.activeTab = "login";
      } finally {
        this.loading = false;
      }
    },
    async sendCode() {
      if (!this.resetForm.email) {
        this.$message.warning("请先输入邮箱");
        return;
      }
      this.codeLoading = true;
      try {
        await sendResetCode({ email: this.resetForm.email });
        this.$message.success("验证码已发送");
      } finally {
        this.codeLoading = false;
      }
    },
    async submitReset() {
      const valid = await this.$refs.resetForm.validate().catch(() => false);
      if (!valid) return;
      this.loading = true;
      try {
        await resetPassword(this.resetForm);
        this.$message.success("密码已重置");
        this.resetVisible = false;
      } finally {
        this.loading = false;
      }
    },
    defaultHome(role) {
      if (role === "ADMIN") return "/admin/stats";
      if (role === "EMPLOYER") return "/my/tasks";
      return "/my/assignments";
    }
  }
};
</script>

<style scoped>
.auth-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 32px;
  background:
    radial-gradient(circle at top left, rgba(0, 106, 97, 0.16), transparent 22%),
    radial-gradient(circle at bottom right, rgba(9, 20, 38, 0.18), transparent 28%),
    linear-gradient(135deg, #eef4ff, #f8fbff);
}

.auth-card {
  width: 100%;
  max-width: 1180px;
  min-height: 720px;
  display: grid;
  grid-template-columns: 1.1fr 0.9fr;
  background: #fff;
  border-radius: 28px;
  overflow: hidden;
  box-shadow: 0 36px 80px rgba(9, 20, 38, 0.18);
}

.auth-side {
  padding: 48px;
  background: linear-gradient(160deg, #091426, #123753 65%, #006a61 100%);
  color: #fff;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.logo {
  width: 72px;
  height: 72px;
  border-radius: 22px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.12);
  margin-bottom: 24px;
  font-size: 24px;
  font-weight: 800;
}

.auth-side h1 {
  margin: 0 0 18px;
  font-size: 44px;
  line-height: 1.15;
}

.auth-side p {
  margin: 0;
  max-width: 420px;
  line-height: 1.8;
  color: rgba(255, 255, 255, 0.82);
}

.stats {
  display: grid;
  gap: 18px;
}

.stats strong {
  display: block;
  margin-bottom: 8px;
}

.stats span {
  color: rgba(255, 255, 255, 0.8);
}

.auth-main {
  padding: 48px;
  display: flex;
  align-items: center;
}

.auth-main .el-tabs {
  width: 100%;
}

.link-row {
  margin-top: 16px;
  text-align: right;
}

.link-row a {
  color: var(--secondary);
  cursor: pointer;
}

@media (max-width: 980px) {
  .auth-card {
    grid-template-columns: 1fr;
  }

  .auth-side {
    display: none;
  }
}
</style>
