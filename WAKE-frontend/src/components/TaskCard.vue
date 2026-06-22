<template>
  <div class="content-card task-card">
    <div class="head">
      <div>
        <h3>{{ task.title }}</h3>
        <p>{{ task.description || "暂无任务描述" }}</p>
      </div>
      <StatusTag :value="task.status" :label="statusLabel" />
    </div>
    <div class="meta">
      <span>预算 {{ budgetText }}</span>
      <span>发布时间 {{ publishedAt }}</span>
      <span>ID {{ task.id }}</span>
    </div>
    <div class="actions">
      <el-button size="mini" @click="$router.push(`/tasks/${task.id}`)">查看详情</el-button>
      <el-button
        v-if="canAccept"
        size="mini"
        type="success"
        :loading="loading"
        @click="handleAccept"
      >
        承接任务
      </el-button>
    </div>
  </div>
</template>

<script>
import StatusTag from "./StatusTag.vue";
import { TASK_STATUS_LABELS, labelOf } from "../utils/constants";
import { formatDateTime, formatMoney } from "../utils/format";

export default {
  name: "TaskCard",
  components: { StatusTag },
  props: {
    task: { type: Object, required: true },
    canAccept: { type: Boolean, default: false },
    loading: { type: Boolean, default: false }
  },
  computed: {
    statusLabel() {
      return labelOf(TASK_STATUS_LABELS, this.task.status);
    },
    budgetText() {
      return formatMoney(this.task.budget);
    },
    publishedAt() {
      return formatDateTime(this.task.publishedAt);
    }
  },
  methods: {
    handleAccept() {
      this.$emit("accept", this.task);
    }
  }
};
</script>

<style scoped>
.task-card {
  padding: 20px;
}

.head {
  display: flex;
  justify-content: space-between;
  gap: 16px;
}

.head h3 {
  margin: 0 0 8px;
  font-size: 20px;
  color: var(--primary);
}

.head p {
  margin: 0;
  color: var(--muted);
  line-height: 1.7;
}

.meta {
  margin-top: 16px;
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  color: var(--muted);
  font-size: 13px;
}

.actions {
  margin-top: 18px;
  display: flex;
  gap: 10px;
}
</style>
