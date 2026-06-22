<template>
  <AppShell :title="pageTitle" subtitle="查看当前账号关联的任务清单">
    <div class="content-card" style="padding: 20px; margin-bottom: 20px">
      <div class="toolbar">
        <el-input v-model="query.title" clearable placeholder="任务标题关键字" />
        <el-select v-model="query.status" clearable placeholder="任务状态">
          <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
        <el-button type="primary" @click="search">查询</el-button>
        <el-button @click="reset">重置</el-button>
      </div>
    </div>

    <div class="content-card" style="padding: 0">
      <el-table v-loading="loading" :data="list" stripe>
        <el-table-column prop="id" label="任务 ID" width="100" />
        <el-table-column prop="title" label="任务标题" min-width="220" />
        <el-table-column label="预算" width="120">
          <template slot-scope="{ row }">{{ formatMoney(row.budget) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="120">
          <template slot-scope="{ row }">
            <StatusTag :value="row.status" :label="labelOf(TASK_STATUS_LABELS, row.status)" />
          </template>
        </el-table-column>
        <el-table-column label="发布时间" min-width="180">
          <template slot-scope="{ row }">{{ formatDateTime(row.publishedAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="140">
          <template slot-scope="{ row }">
            <el-button type="text" @click="$router.push(`/tasks/${row.id}`)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
    <PaginationBar :page-num="query.pageNum" :page-size="query.pageSize" :total="total" @change="handlePage" />
  </AppShell>
</template>

<script>
import AppShell from "../components/AppShell.vue";
import PaginationBar from "../components/PaginationBar.vue";
import StatusTag from "../components/StatusTag.vue";
import { fetchMyEmployerTasks, fetchMyFreelancerTasks } from "../api/tasks";
import { TASK_STATUS_LABELS, labelOf } from "../utils/constants";
import { formatDateTime, formatMoney } from "../utils/format";

export default {
  name: "MyTasksView",
  components: { AppShell, PaginationBar, StatusTag },
  data() {
    return {
      loading: false,
      total: 0,
      list: [],
      query: {
        title: "",
        status: "",
        pageNum: 1,
        pageSize: 10
      }
    };
  },
  computed: {
    role() {
      return this.$store.getters["session/role"];
    },
    pageTitle() {
      return this.role === "EMPLOYER" ? "我的发布" : "我的参与任务";
    },
    statusOptions() {
      return Object.keys(TASK_STATUS_LABELS).map((value) => ({
        value,
        label: labelOf(TASK_STATUS_LABELS, value)
      }));
    }
  },
  created() {
    this.load();
  },
  methods: {
    TASK_STATUS_LABELS: TASK_STATUS_LABELS,
    labelOf,
    formatMoney,
    formatDateTime,
    async load() {
      this.loading = true;
      try {
        const request = this.role === "EMPLOYER" ? fetchMyEmployerTasks : fetchMyFreelancerTasks;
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
    reset() {
      this.query = {
        title: "",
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
    }
  }
};
</script>
