<template>
  <AppShell title="后台支付记录" subtitle="管理员视角查看与管理全平台支付流水">
    <div class="content-card" style="padding: 20px; margin-bottom: 20px">
      <div class="toolbar">
        <el-input v-model="query.taskId" clearable placeholder="任务 ID" />
        <el-select v-model="query.status" clearable placeholder="支付状态">
          <el-option v-for="item in paymentOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
        <el-button type="primary" @click="search">查询</el-button>
        <el-button @click="reset">重置</el-button>
      </div>
    </div>
    <div class="content-card">
      <el-table v-loading="loading" :data="list" stripe>
        <el-table-column prop="id" label="支付 ID" width="100" />
        <el-table-column prop="taskId" label="任务 ID" width="100" />
        <el-table-column prop="employerId" label="雇主 ID" width="100" />
        <el-table-column prop="freelancerId" label="威客 ID" width="100" />
        <el-table-column label="金额" width="120">
          <template slot-scope="{ row }">{{ formatMoney(row.amount) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="120">
          <template slot-scope="{ row }">
            <StatusTag :value="row.status" :label="labelOf(PAYMENT_STATUS_LABELS, row.status)" />
          </template>
        </el-table-column>
        <el-table-column prop="orderNo" label="订单号" min-width="200" show-overflow-tooltip />
        <el-table-column label="支付时间" min-width="180">
          <template slot-scope="{ row }">{{ formatDateTime(row.paidAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="220">
          <template slot-scope="{ row }">
            <el-button type="text" @click="viewDetail(row.id)">详情</el-button>
            <el-button type="text" @click="sync(row.id)">同步</el-button>
            <el-button v-if="row.status === 'PAID'" type="text" @click="openRefund(row)">退款</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
    <PaginationBar :page-num="query.pageNum" :page-size="query.pageSize" :total="total" @change="handlePage" />

    <el-dialog title="支付详情" :visible.sync="detailVisible" width="620px">
      <el-descriptions v-if="current" :column="2" border>
        <el-descriptions-item label="支付 ID">{{ current.id }}</el-descriptions-item>
        <el-descriptions-item label="任务 ID">{{ current.taskId }}</el-descriptions-item>
        <el-descriptions-item label="订单号">{{ current.orderNo || "-" }}</el-descriptions-item>
        <el-descriptions-item label="支付宝流水号">{{ current.alipayTradeNo || "-" }}</el-descriptions-item>
        <el-descriptions-item label="金额">{{ formatMoney(current.amount) }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ labelOf(PAYMENT_STATUS_LABELS, current.status) }}</el-descriptions-item>
        <el-descriptions-item label="支付时间">{{ formatDateTime(current.paidAt) }}</el-descriptions-item>
        <el-descriptions-item label="退款时间">{{ formatDateTime(current.refundedAt) }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <el-dialog title="发起退款" :visible.sync="refundVisible" width="480px">
      <el-form :model="refundForm" label-position="top" class="dialog-form">
        <el-form-item label="退款原因">
          <el-input v-model="refundForm.reason" type="textarea" :rows="4" />
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="refundVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRefund">确认退款</el-button>
      </span>
    </el-dialog>
  </AppShell>
</template>

<script>
import AppShell from "../../components/AppShell.vue";
import PaginationBar from "../../components/PaginationBar.vue";
import StatusTag from "../../components/StatusTag.vue";
import { fetchAdminPayments } from "../../api/admin";
import { fetchPaymentDetail, refundPayment, syncPayment } from "../../api/payments";
import { PAYMENT_STATUS_LABELS, labelOf } from "../../utils/constants";
import { formatDateTime, formatMoney } from "../../utils/format";

export default {
  name: "AdminPaymentsView",
  components: { AppShell, PaginationBar, StatusTag },
  data() {
    return {
      loading: false,
      total: 0,
      list: [],
      detailVisible: false,
      refundVisible: false,
      current: null,
      refundForm: {
        id: null,
        reason: "任务支付退款"
      },
      query: {
        taskId: "",
        status: "",
        pageNum: 1,
        pageSize: 10
      }
    };
  },
  computed: {
    paymentOptions() {
      return Object.keys(PAYMENT_STATUS_LABELS).map((value) => ({
        value,
        label: labelOf(PAYMENT_STATUS_LABELS, value)
      }));
    }
  },
  created() {
    this.load();
  },
  methods: {
    PAYMENT_STATUS_LABELS,
    labelOf,
    formatDateTime,
    formatMoney,
    async load() {
      this.loading = true;
      try {
        const data = await fetchAdminPayments(this.query);
        this.list = data.records || [];
        this.total = data.total || 0;
      } finally {
        this.loading = false;
      }
    },
    search() {
      this.query.pageNum = 1;
      this.load();
    },
    reset() {
      this.query = {
        taskId: "",
        status: "",
        pageNum: 1,
        pageSize: 10
      };
      this.load();
    },
    handlePage({ pageNum, pageSize }) {
      this.query.pageNum = pageNum;
      this.query.pageSize = pageSize;
      this.load();
    },
    async viewDetail(id) {
      this.current = await fetchPaymentDetail(id);
      this.detailVisible = true;
    },
    async sync(id) {
      await syncPayment(id);
      this.$message.success("支付状态已同步");
      this.load();
    },
    openRefund(row) {
      this.refundForm = {
        id: row.id,
        reason: "任务支付退款"
      };
      this.refundVisible = true;
    },
    async submitRefund() {
      await refundPayment(this.refundForm.id, this.refundForm.reason);
      this.refundVisible = false;
      this.$message.success("退款请求已提交");
      this.load();
    }
  }
};
</script>
