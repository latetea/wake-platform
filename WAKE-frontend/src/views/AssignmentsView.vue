<template>
  <AppShell title="承接记录" subtitle="查看任务承接、交付和确认状态">
    <div class="content-card" style="padding: 20px; margin-bottom: 20px">
      <div class="toolbar">
        <el-input v-model="query.taskId" clearable placeholder="任务 ID" />
        <el-input v-if="isAdmin" v-model="query.freelancerId" clearable placeholder="威客 ID" />
        <el-button type="primary" @click="search">查询</el-button>
      </div>
    </div>
    <div class="content-card">
      <el-table v-loading="loading" :data="list" stripe>
        <el-table-column prop="id" label="承接 ID" width="100" />
        <el-table-column prop="taskId" label="任务 ID" width="100" />
        <el-table-column prop="freelancerId" label="威客 ID" width="100" />
        <el-table-column label="承接时间" min-width="170">
          <template slot-scope="{ row }">{{ formatDateTime(row.acceptedAt) }}</template>
        </el-table-column>
        <el-table-column label="交付时间" min-width="170">
          <template slot-scope="{ row }">{{ formatDateTime(row.deliveredAt) }}</template>
        </el-table-column>
        <el-table-column label="交付状态" width="120">
          <template slot-scope="{ row }">
            <StatusTag :value="row.deliveryStatus" :label="labelOf(DELIVERY_STATUS_LABELS, row.deliveryStatus)" />
          </template>
        </el-table-column>
        <el-table-column prop="deliveryNote" label="交付说明" min-width="220" show-overflow-tooltip />
      </el-table>
    </div>
    <PaginationBar :page-num="query.pageNum" :page-size="query.pageSize" :total="total" @change="handlePage" />
  </AppShell>
</template>

<script>
import AppShell from "../components/AppShell.vue";
import PaginationBar from "../components/PaginationBar.vue";
import StatusTag from "../components/StatusTag.vue";
import { fetchAssignments, fetchMyAssignments } from "../api/assignments";
import { DELIVERY_STATUS_LABELS, labelOf } from "../utils/constants";
import { formatDateTime } from "../utils/format";

export default {
  name: "AssignmentsView",
  components: { AppShell, PaginationBar, StatusTag },
  data() {
    return {
      loading: false,
      total: 0,
      list: [],
      query: {
        taskId: "",
        freelancerId: "",
        pageNum: 1,
        pageSize: 10
      }
    };
  },
  computed: {
    isAdmin() {
      return this.$store.getters["session/role"] === "ADMIN";
    }
  },
  created() {
    this.load();
  },
  methods: {
    DELIVERY_STATUS_LABELS,
    labelOf,
    formatDateTime,
    async load() {
      this.loading = true;
      try {
        const request = this.isAdmin ? fetchAssignments : fetchMyAssignments;
        const data = await request(this.query);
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
    handlePage({ pageNum, pageSize }) {
      this.query.pageNum = pageNum;
      this.query.pageSize = pageSize;
      this.load();
    }
  }
};
</script>
