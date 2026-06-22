<template>
  <AppShell title="账号设置" subtitle="维护个人资料、密码和登录状态">
    <div class="data-grid">
      <div class="content-card" style="padding: 24px">
        <div class="section-title">
          <h3>个人资料</h3>
        </div>
        <el-form :model="profileForm" label-position="top" class="dialog-form">
          <el-form-item label="用户 ID">
            <el-input :value="userIdText" disabled />
          </el-form-item>
          <el-form-item label="用户名">
            <el-input v-model="profileForm.username" />
          </el-form-item>
          <el-form-item label="邮箱">
            <el-input v-model="profileForm.email" />
          </el-form-item>
          <el-form-item label="手机号">
            <el-input v-model="profileForm.phone" />
          </el-form-item>
          <el-button type="primary" :loading="savingProfile" @click="saveProfile">保存资料</el-button>
        </el-form>
      </div>

      <div class="content-card" style="padding: 24px">
        <div class="section-title">
          <h3>修改密码</h3>
        </div>
        <el-form :model="passwordForm" label-position="top" class="dialog-form">
          <el-form-item label="原密码">
            <el-input v-model="passwordForm.oldPassword" show-password />
          </el-form-item>
          <el-form-item label="新密码">
            <el-input v-model="passwordForm.newPassword" show-password />
          </el-form-item>
          <el-button type="primary" :loading="savingPassword" @click="savePassword">修改密码</el-button>
        </el-form>
      </div>
    </div>
  </AppShell>
</template>

<script>
import AppShell from "../components/AppShell.vue";
import { changePassword, updateMe } from "../api/auth";

export default {
  name: "SettingsView",
  components: { AppShell },
  computed: {
    userIdText() {
      const user = this.$store.state.session.user || {};
      return user.id || "未分配";
    }
  },
  data() {
    const user = this.$store.state.session.user || {};
    return {
      savingProfile: false,
      savingPassword: false,
      profileForm: {
        username: user.username || "",
        email: user.email || "",
        phone: user.phone || ""
      },
      passwordForm: {
        oldPassword: "",
        newPassword: ""
      }
    };
  },
  methods: {
    async saveProfile() {
      this.savingProfile = true;
      try {
        const user = await updateMe(this.profileForm);
        this.$store.commit("session/setUser", user);
        this.$message.success("资料已更新");
      } finally {
        this.savingProfile = false;
      }
    },
    async savePassword() {
      this.savingPassword = true;
      try {
        await changePassword(this.passwordForm);
        this.passwordForm = {
          oldPassword: "",
          newPassword: ""
        };
        this.$message.success("密码已修改");
      } finally {
        this.savingPassword = false;
      }
    }
  }
};
</script>
