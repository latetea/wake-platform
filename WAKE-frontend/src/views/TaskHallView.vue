<template>
  <AppShell title="任务大厅" subtitle="浏览并筛选平台中的开放任务">
    <div class="page-header">
      <h1>任务大厅</h1>
      <p>支持按标题、状态、预算和发布日期筛选，快速找到匹配的项目。</p>
    </div>

    <div class="content-card" style="padding: 20px; margin-bottom: 20px">
      <div class="toolbar">
        <el-input v-model="query.title" clearable placeholder="任务标题关键字" />
        <el-select v-model="query.status" clearable placeholder="任务状态">
          <el-option v-for="item in taskStatusOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
        <el-input-number v-model="query.minBudget" :min="0" :precision="2" placeholder="最低预算" />
        <el-input-number v-model="query.maxBudget" :min="0" :precision="2" placeholder="最高预算" />
        <el-date-picker v-model="dateRange" type="daterange" start-placeholder="开始日期" end-placeholder="结束日期" value-format="yyyy-MM-dd" />
        <el-button type="primary" :loading="loading" @click="search">查询</el-button>
        <el-button @click="reset">重置</el-button>
      </div>
    </div>

    <div v-loading="loading">
      <div v-if="list.length" style="display: grid; gap: 16px">
        <TaskCard
          v-for="task in list"
          :key="task.id"
          :task="task"
          :can-accept="isFreelancer && task.status === 'OPEN'"
          :loading="acceptingId === task.id"
          @accept="accept"
        />
      </div>
      <div v-else class="content-card empty-tip">暂无任务数据</div>
    </div>
    <PaginationBar :page-num="query.pageNum" :page-size="query.pageSize" :total="total" @change="handlePage" />
  </AppShell>
</template>

<script>
import AppShell from "../components/AppShell.vue";
import PaginationBar from "../components/PaginationBar.vue";
import TaskCard from "../components/TaskCard.vue";
import { acceptTask, fetchTaskList } from "../api/tasks";
import { TASK_STATUS_LABELS, labelOf } from "../utils/constants";

export default {
  name: "TaskHallView",
  components: { AppShell, PaginationBar, TaskCard },
  data() {
    return {
      loading: false,
      acceptingId: null,
      total: 0,
      list: [],
      dateRange: [],
      query: {
        title: "",
        status: "",
        minBudget: undefined,
        maxBudget: undefined,
        startDate: "",
        endDate: "",
        pageNum: 1,
        pageSize: 10
      }
    };
  },
  computed: {
    isFreelancer() {
      return this.$store.getters["session/role"] === "FREELANCER";
    },
    taskStatusOptions() {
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
    syncDateRange() {
      this.query.startDate = this.dateRange && this.dateRange[0];
      this.query.endDate = this.dateRange && this.dateRange[1];
    },
    async load() {
      this.syncDateRange();
      this.loading = true;
      try {
        const data = await fetchTaskList(this.query);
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
      this.dateRange = [];
      this.query = {
        title: "",
        status: "",
        minBudget: undefined,
        maxBudget: undefined,
        startDate: "",
        endDate: "",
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
    async accept(task) {
      this.acceptingId = task.id;
      try {
        await acceptTask(task.id);
        this.$message.success("任务承接成功");
        this.load();
      } finally {
        this.acceptingId = null;
      }
    }
  }
};
</script>
