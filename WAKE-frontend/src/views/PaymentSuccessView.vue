<template>
  <AppShell title="支付结果" subtitle="展示支付状态并支持主动同步">
    <div class="success-wrap">
      <div class="content-card panel">
        <div class="icon">✓</div>
        <h1>支付流程已提交</h1>
        <p>若支付宝已完成支付，可点击下方按钮同步最新状态；如未完成，平台会继续保留支付记录。</p>
        <div class="actions">
          <el-button type="primary" :loading="loading" @click="sync">同步支付状态</el-button>
          <el-button @click="$router.push('/payments')">返回支付管理</el-button>
        </div>
        <el-descriptions v-if="payment" :column="2" border style="margin-top: 24px">
          <el-descriptions-item label="支付 ID">{{ payment.id }}</el-descriptions-item>
          <el-descriptions-item label="任务 ID">{{ payment.taskId }}</el-descriptions-item>
          <el-descriptions-item label="支付状态">{{ labelOf(PAYMENT_STATUS_LABELS, payment.status) }}</el-descriptions-item>
          <el-descriptions-item label="支付金额">{{ formatMoney(payment.amount) }}</el-descriptions-item>
        </el-descriptions>
      </div>
    </div>
  </AppShell>
</template>

<script>
import AppShell from "../components/AppShell.vue";
import { fetchPaymentDetail, syncPayment } from "../api/payments";
import { PAYMENT_STATUS_LABELS, labelOf } from "../utils/constants";
import { formatMoney } from "../utils/format";

export default {
  name: "PaymentSuccessView",
  components: { AppShell },
  data() {
    return {
      loading: false,
      payment: null
    };
  },
  created() {
    this.load();
  },
  methods: {
    PAYMENT_STATUS_LABELS,
    labelOf,
    formatMoney,
    async load() {
      const id = this.$route.query.id;
      if (!id) return;
      this.payment = await fetchPaymentDetail(id);
    },
    async sync() {
      const id = this.$route.query.id;
      if (!id) {
        this.$message.warning("缺少支付记录 ID");
        return;
      }
      this.loading = true;
      try {
        this.payment = await syncPayment(id);
        this.$message.success("支付状态已同步");
      } finally {
        this.loading = false;
      }
    }
  }
};
</script>

<style scoped>
.success-wrap {
  min-height: calc(100vh - 180px);
  display: flex;
  align-items: center;
  justify-content: center;
}

.panel {
  max-width: 760px;
  width: 100%;
  padding: 44px;
  text-align: center;
}

.icon {
  width: 96px;
  height: 96px;
  border-radius: 50%;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 106, 97, 0.12);
  color: var(--secondary);
  font-size: 52px;
  margin-bottom: 20px;
}

.panel h1 {
  margin: 0 0 12px;
}

.panel p {
  margin: 0 auto;
  max-width: 520px;
  color: var(--muted);
  line-height: 1.8;
}

.actions {
  margin-top: 24px;
  display: flex;
  justify-content: center;
  gap: 12px;
}
</style>
