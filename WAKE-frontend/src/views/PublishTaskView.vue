<template>
  <AppShell title="发布任务" subtitle="创建新的任务需求并进入平台流转">
    <div class="page-header">
      <h1>发布新任务</h1>
      <p>填写任务标题、描述与预算，提交后将立即出现在任务大厅。</p>
    </div>
    <div class="content-card" style="padding: 24px; max-width: 860px">
      <el-form ref="form" :model="form" :rules="rules" label-position="top" class="dialog-form">
        <el-form-item label="任务标题" prop="title">
          <el-input v-model="form.title" maxlength="120" show-word-limit />
        </el-form-item>
        <el-form-item label="任务描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="8" maxlength="5000" show-word-limit />
        </el-form-item>
        <el-form-item label="任务预算" prop="budget">
          <el-input-number v-model="form.budget" :min="0.01" :precision="2" />
        </el-form-item>
        <el-button type="primary" :loading="loading" @click="submit">发布任务</el-button>
      </el-form>
    </div>
  </AppShell>
</template>

<script>
import AppShell from "../components/AppShell.vue";
import { createTask } from "../api/tasks";

export default {
  name: "PublishTaskView",
  components: { AppShell },
  data() {
    return {
      loading: false,
      form: {
        title: "",
        description: "",
        budget: 100
      },
      rules: {
        title: [{ required: true, message: "请输入任务标题", trigger: "blur" }],
        description: [{ required: true, message: "请输入任务描述", trigger: "blur" }],
        budget: [{ required: true, message: "请输入任务预算", trigger: "change" }]
      }
    };
  },
  methods: {
    async submit() {
      const valid = await this.$refs.form.validate().catch(() => false);
      if (!valid) return;
      this.loading = true;
      try {
        const task = await createTask(this.form);
        this.$message.success("任务发布成功");
        this.$router.push(`/tasks/${task.id}`);
      } finally {
        this.loading = false;
      }
    }
  }
};
</script>
