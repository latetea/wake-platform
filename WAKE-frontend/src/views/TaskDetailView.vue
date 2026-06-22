<template>
  <AppShell title="任务详情" subtitle="查看任务进度、执行操作并串联支付与评价流程">
    <div v-loading="loading">
      <div v-if="task" class="content-card detail-card">
        <div class="section-title">
          <div>
            <h2>{{ task.title }}</h2>
            <p>{{ task.description || "暂无任务描述" }}</p>
          </div>
          <StatusTag :value="task.status" :label="taskStatusLabel" />
        </div>

        <div class="data-grid" style="margin-bottom: 22px">
          <div class="metric-card content-card">
            <div class="label">任务预算</div>
            <div class="value">{{ budgetText }}</div>
          </div>
          <div class="metric-card content-card">
            <div class="label">发布时间</div>
            <div class="value" style="font-size: 18px">{{ publishedAt }}</div>
          </div>
          <div class="metric-card content-card">
            <div class="label">雇主</div>
            <div class="value user-metric">
              <div class="user-metric__primary">{{ getUserDisplay(task, "employer").primary }}</div>
              <div v-if="getUserDisplay(task, 'employer').secondary || getUserDisplay(task, 'employer').id" class="user-metric__secondary">
                {{ getUserMeta(task, "employer") }}
              </div>
            </div>
          </div>
          <div class="metric-card content-card">
            <div class="label">威客</div>
            <div class="value user-metric">
              <div class="user-metric__primary">{{ getUserDisplay(task, "freelancer").primary }}</div>
              <div v-if="getUserDisplay(task, 'freelancer').secondary || getUserDisplay(task, 'freelancer').id" class="user-metric__secondary">
                {{ getUserMeta(task, "freelancer") }}
              </div>
            </div>
          </div>
        </div>

        <div class="actions-row">
          <el-button v-if="canAccept" type="success" @click="runAction('accept')">承接任务</el-button>
          <el-button v-if="canDeliver" type="primary" @click="dialogs.deliver = true">提交交付</el-button>
          <el-button v-if="canConfirmDelivery" type="success" @click="runAction('confirm')">确认交付</el-button>
          <el-button v-if="canRejectDelivery" @click="dialogs.reject = true">驳回交付</el-button>
          <el-button v-if="canEdit" @click="dialogs.edit = true">修改任务</el-button>
          <el-button v-if="canClose" type="danger" plain @click="dialogs.close = true">关闭任务</el-button>
          <el-button v-if="canPay" type="primary" @click="createPayment">发起支付</el-button>
          <el-button v-if="canReview" @click="dialogs.review = true">提交评价</el-button>
        </div>

        <div v-if="task.closeReason" class="content-card" style="padding: 18px; margin-top: 22px">
          <h3 style="margin: 0 0 10px">关闭原因</h3>
          <p style="margin: 0; color: var(--muted)">{{ task.closeReason }}</p>
        </div>
      </div>
    </div>

    <el-dialog title="修改任务" :visible.sync="dialogs.edit" width="520px">
      <el-form :model="editForm" label-position="top" class="dialog-form">
        <el-form-item label="任务标题">
          <el-input v-model="editForm.title" />
        </el-form-item>
        <el-form-item label="任务描述">
          <el-input v-model="editForm.description" type="textarea" :rows="5" />
        </el-form-item>
        <el-form-item label="任务预算">
          <el-input-number v-model="editForm.budget" :min="0.01" :precision="2" />
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="dialogs.edit = false">取消</el-button>
        <el-button type="primary" @click="saveEdit">保存</el-button>
      </span>
    </el-dialog>

    <el-dialog title="提交交付" :visible.sync="dialogs.deliver" width="520px">
      <el-form :model="deliverForm" label-position="top" class="dialog-form">
        <el-form-item label="交付说明">
          <el-input v-model="deliverForm.deliveryNote" type="textarea" :rows="6" />
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="dialogs.deliver = false">取消</el-button>
        <el-button type="primary" @click="submitDelivery">提交</el-button>
      </span>
    </el-dialog>

    <el-dialog title="驳回交付" :visible.sync="dialogs.reject" width="520px">
      <el-form :model="rejectForm" label-position="top" class="dialog-form">
        <el-form-item label="驳回原因">
          <el-input v-model="rejectForm.reason" type="textarea" :rows="5" />
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="dialogs.reject = false">取消</el-button>
        <el-button @click="submitReject">确认驳回</el-button>
      </span>
    </el-dialog>

    <el-dialog title="关闭任务" :visible.sync="dialogs.close" width="520px">
      <el-form :model="closeForm" label-position="top" class="dialog-form">
        <el-form-item label="关闭原因">
          <el-input v-model="closeForm.reason" type="textarea" :rows="5" />
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="dialogs.close = false">取消</el-button>
        <el-button type="danger" @click="submitClose">确认关闭</el-button>
      </span>
    </el-dialog>

    <el-dialog title="提交评价" :visible.sync="dialogs.review" width="520px">
      <el-form :model="reviewForm" label-position="top" class="dialog-form">
        <el-form-item label="评分">
          <el-rate v-model="reviewForm.score" />
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input v-model="reviewForm.content" type="textarea" :rows="5" />
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="dialogs.review = false">取消</el-button>
        <el-button type="primary" @click="submitReview">提交评价</el-button>
      </span>
    </el-dialog>
  </AppShell>
</template>

<script>
import AppShell from "../components/AppShell.vue";
import StatusTag from "../components/StatusTag.vue";
import { createReview } from "../api/reviews";
import { createPaymentOrder } from "../api/payments";
import {
  acceptTask,
  closeTask,
  confirmDelivery,
  deliverTask,
  fetchTaskDetail,
  rejectDelivery,
  updateTask
} from "../api/tasks";
import { TASK_STATUS_LABELS, labelOf } from "../utils/constants";
import { formatDateTime, formatMoney } from "../utils/format";
import { resolveUserDisplay } from "../utils/userDisplay";

export default {
  name: "TaskDetailView",
  components: { AppShell, StatusTag },
  props: {
    id: { type: [String, Number], required: true }
  },
  data() {
    return {
      loading: false,
      task: null,
      dialogs: {
        edit: false,
        deliver: false,
        reject: false,
        close: false,
        review: false
      },
      editForm: {
        title: "",
        description: "",
        budget: 0
      },
      deliverForm: {
        deliveryNote: ""
      },
      rejectForm: {
        reason: ""
      },
      closeForm: {
        reason: ""
      },
      reviewForm: {
        taskId: null,
        score: 5,
        content: ""
      }
    };
  },
  computed: {
    currentUserId() {
      const user = this.$store.state.session.user;
      return user && user.id;
    },
    role() {
      return this.$store.getters["session/role"];
    },
    isTaskOwner() {
      if (!this.task || this.currentUserId == null || this.task.employerId == null) {
        return false;
      }
      return String(this.currentUserId) === String(this.task.employerId);
    },
    taskStatusLabel() {
      return labelOf(TASK_STATUS_LABELS, this.task && this.task.status);
    },
    budgetText() {
      return formatMoney(this.task && this.task.budget);
    },
    publishedAt() {
      return formatDateTime(this.task && this.task.publishedAt);
    },
    canAccept() {
      return this.role === "FREELANCER" && this.task && this.task.status === "OPEN";
    },
    canDeliver() {
      return this.role === "FREELANCER" && this.task && this.task.status === "IN_PROGRESS";
    },
    canConfirmDelivery() {
      return this.role === "EMPLOYER" && this.isTaskOwner && this.task && this.task.status === "DELIVERED";
    },
    canRejectDelivery() {
      return this.role === "EMPLOYER" && this.isTaskOwner && this.task && this.task.status === "DELIVERED";
    },
    canEdit() {
      return this.role === "EMPLOYER" && this.isTaskOwner && this.task && ["OPEN", "IN_PROGRESS"].includes(this.task.status);
    },
    canClose() {
      return this.role === "EMPLOYER" && this.isTaskOwner && !["COMPLETED", "CLOSED"].includes(this.task.status);
    },
    canPay() {
      return this.role === "EMPLOYER" && this.isTaskOwner && this.task && ["DELIVERED", "COMPLETED"].includes(this.task.status);
    },
    canReview() {
      return this.task && this.task.status === "COMPLETED" && ["EMPLOYER", "FREELANCER"].includes(this.role);
    }
  },
  created() {
    this.load();
  },
  methods: {
    getUserDisplay(record, roleKey) {
      return resolveUserDisplay(record, roleKey);
    },
    getUserMeta(record, roleKey) {
      const { secondary, id } = this.getUserDisplay(record, roleKey);
      return [secondary, id ? `ID: ${id}` : ""].filter(Boolean).join(" | ");
    },
    async load() {
      this.loading = true;
      try {
        this.task = await fetchTaskDetail(this.id);
        this.editForm = {
          title: this.task.title,
          description: this.task.description,
          budget: this.task.budget
        };
        this.reviewForm.taskId = this.task.id;
      } finally {
        this.loading = false;
      }
    },
    async runAction(action) {
      if (action === "accept") {
        await acceptTask(this.id);
        this.$message.success("承接成功");
      } else if (action === "confirm") {
        await confirmDelivery(this.id);
        this.$message.success("交付已确认");
      }
      this.load();
    },
    async saveEdit() {
      await updateTask(this.id, this.editForm);
      this.dialogs.edit = false;
      this.$message.success("任务已更新");
      this.load();
    },
    async submitDelivery() {
      await deliverTask(this.id, this.deliverForm);
      this.dialogs.deliver = false;
      this.deliverForm.deliveryNote = "";
      this.$message.success("交付已提交");
      this.load();
    },
    async submitReject() {
      await rejectDelivery(this.id, this.rejectForm);
      this.dialogs.reject = false;
      this.rejectForm.reason = "";
      this.$message.success("已驳回交付");
      this.load();
    },
    async submitClose() {
      const reason = (this.closeForm.reason || "").trim();
      if (!reason) {
        this.$message.warning("请输入关闭原因");
        return;
      }

      this.closeForm.reason = reason;
      await closeTask(this.id, this.closeForm);
      this.dialogs.close = false;
      this.closeForm.reason = "";
      this.$message.success("任务已关闭");
      this.load();
    },
    async submitReview() {
      await createReview(this.reviewForm);
      this.dialogs.review = false;
      this.reviewForm = { taskId: this.task.id, score: 5, content: "" };
      this.$message.success("评价已提交");
    },
    async createPayment() {
      const data = await createPaymentOrder(this.id);
      this.$message.success("支付单已创建，准备跳转支付宝");
      const container = document.createElement("div");
      container.innerHTML = data.paymentForm || "";
      document.body.appendChild(container);
      const form = container.querySelector("form");
      if (form) {
        form.submit();
      } else if (data.payment && data.payment.id) {
        this.$router.push({ path: "/payments/success", query: { id: data.payment.id } });
      }
    }
  }
};
</script>

<style scoped>
.detail-card {
  padding: 24px;
}

.detail-card h2 {
  margin: 0 0 10px;
}

.detail-card p {
  margin: 0;
  color: var(--muted);
  line-height: 1.8;
}

.actions-row {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.user-metric {
  font-size: 18px;
}

.user-metric__primary {
  color: #1f2937;
  font-weight: 600;
  line-height: 1.4;
}

.user-metric__secondary {
  margin-top: 4px;
  color: #6b7280;
  font-size: 12px;
  line-height: 1.4;
}
</style>
