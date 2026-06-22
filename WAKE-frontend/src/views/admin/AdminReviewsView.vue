<template>
  <AppShell title="后台评价管理" subtitle="管理员视角查看全量评价记录">
    <div class="content-card" style="padding: 20px; margin-bottom: 20px">
      <div class="toolbar">
        <el-input v-model="query.taskId" clearable placeholder="任务 ID" />
        <el-input v-model="query.reviewerId" clearable placeholder="评价人 ID" />
        <el-input v-model="query.revieweeId" clearable placeholder="被评价人 ID" />
        <el-button type="primary" @click="search">查询</el-button>
      </div>
    </div>
    <div class="content-card">
      <el-table v-loading="loading" :data="list" stripe>
        <el-table-column prop="id" label="评价 ID" width="100" />
        <el-table-column prop="taskId" label="任务 ID" width="100" />
        <el-table-column label="评价人" min-width="220">
          <template slot-scope="{ row }">
            <div class="user-cell">
              <div class="user-cell__primary">{{ getUserDisplay(row, "reviewer").primary }}</div>
              <div v-if="getUserDisplay(row, 'reviewer').secondary || getUserDisplay(row, 'reviewer').id" class="user-cell__secondary">
                {{ getUserMeta(row, "reviewer") }}
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="被评价人" min-width="220">
          <template slot-scope="{ row }">
            <div class="user-cell">
              <div class="user-cell__primary">{{ getUserDisplay(row, "reviewee").primary }}</div>
              <div v-if="getUserDisplay(row, 'reviewee').secondary || getUserDisplay(row, 'reviewee').id" class="user-cell__secondary">
                {{ getUserMeta(row, "reviewee") }}
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="评分" width="140">
          <template slot-scope="{ row }">
            <el-rate :value="row.score" disabled text-color="#ff9900" />
          </template>
        </el-table-column>
        <el-table-column prop="content" label="评价内容" min-width="260" show-overflow-tooltip />
        <el-table-column label="评价时间" min-width="180">
          <template slot-scope="{ row }">{{ formatDateTime(row.reviewedAt) }}</template>
        </el-table-column>
      </el-table>
    </div>
    <PaginationBar :page-num="query.pageNum" :page-size="query.pageSize" :total="total" @change="handlePage" />
  </AppShell>
</template>

<script>
import AppShell from "../../components/AppShell.vue";
import PaginationBar from "../../components/PaginationBar.vue";
import { fetchAdminReviews } from "../../api/admin";
import { formatDateTime } from "../../utils/format";
import { resolveUserDisplay } from "../../utils/userDisplay";

export default {
  name: "AdminReviewsView",
  components: { AppShell, PaginationBar },
  data() {
    return {
      loading: false,
      total: 0,
      list: [],
      query: {
        taskId: "",
        reviewerId: "",
        revieweeId: "",
        pageNum: 1,
        pageSize: 10
      }
    };
  },
  created() {
    this.load();
  },
  methods: {
    formatDateTime,
    getUserDisplay(row, roleKey) {
      return resolveUserDisplay(row, roleKey);
    },
    getUserMeta(row, roleKey) {
      const { secondary, id } = this.getUserDisplay(row, roleKey);
      return [secondary, id ? `ID: ${id}` : ""].filter(Boolean).join(" | ");
    },
    async load() {
      this.loading = true;
      try {
        const data = await fetchAdminReviews(this.query);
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

<style scoped>
.user-cell__primary {
  color: #1f2937;
  font-weight: 600;
}

.user-cell__secondary {
  margin-top: 4px;
  color: #6b7280;
  font-size: 12px;
  line-height: 1.4;
}
</style>
