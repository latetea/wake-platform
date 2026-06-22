<template>
  <AppShell title="统计分析" subtitle="查看平台用户、任务和支付的总体指标">
    <div class="page-header">
      <h1>平台统计概览</h1>
      <p>面向管理员展示用户结构、任务状态和支付流水的核心指标。</p>
    </div>
    <div v-loading="loading" class="data-grid">
      <div v-for="item in metrics" :key="item.label" class="content-card metric-card">
        <div class="label">{{ item.label }}</div>
        <div class="value">{{ item.value }}</div>
      </div>
    </div>
  </AppShell>
</template>

<script>
import AppShell from "../../components/AppShell.vue";
import { fetchAdminStats } from "../../api/admin";
import { formatMoney } from "../../utils/format";

export default {
  name: "AdminStatsView",
  components: { AppShell },
  data() {
    return {
      loading: false,
      stats: {}
    };
  },
  computed: {
    metrics() {
      return [
        { label: "用户总数", value: this.stats.userCount || 0 },
        { label: "雇主数", value: this.stats.employerCount || 0 },
        { label: "威客数", value: this.stats.freelancerCount || 0 },
        { label: "任务总数", value: this.stats.taskCount || 0 },
        { label: "待承接任务", value: this.stats.openTaskCount || 0 },
        { label: "进行中任务", value: this.stats.inProgressTaskCount || 0 },
        { label: "已完成任务", value: this.stats.completedTaskCount || 0 },
        { label: "已关闭任务", value: this.stats.closedTaskCount || 0 },
        { label: "已支付笔数", value: this.stats.paidCount || 0 },
        { label: "已退款笔数", value: this.stats.refundedCount || 0 },
        { label: "成交金额", value: formatMoney(this.stats.paidAmount || 0) }
      ];
    }
  },
  created() {
    this.load();
  },
  methods: {
    async load() {
      this.loading = true;
      try {
        this.stats = await fetchAdminStats();
      } finally {
        this.loading = false;
      }
    }
  }
};
</script>
