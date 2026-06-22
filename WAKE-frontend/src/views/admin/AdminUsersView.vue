<template>
  <AppShell title="用户管理" subtitle="查询平台用户并调整启用状态">
    <div class="content-card" style="padding: 20px; margin-bottom: 20px">
      <div class="toolbar">
        <el-input v-model="query.keyword" clearable placeholder="用户名 / 邮箱 / 手机号" />
        <el-select v-model="query.role" clearable placeholder="角色">
          <el-option v-for="item in roleOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
        <el-select v-model="query.status" clearable placeholder="状态">
          <el-option label="启用" value="ENABLED" />
          <el-option label="禁用" value="DISABLED" />
        </el-select>
        <el-button type="primary" @click="search">查询</el-button>
      </div>
    </div>
    <div class="content-card">
      <el-table v-loading="loading" :data="list" stripe>
        <el-table-column prop="id" label="用户 ID" width="100" />
        <el-table-column prop="username" label="用户名" min-width="140" />
        <el-table-column prop="email" label="邮箱" min-width="180" />
        <el-table-column prop="phone" label="手机号" min-width="140" />
        <el-table-column label="角色" width="120">
          <template slot-scope="{ row }">{{ labelOf(ROLE_LABELS, row.role) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="120">
          <template slot-scope="{ row }">
            <StatusTag :value="row.status" :label="labelOf(USER_STATUS_LABELS, row.status)" />
          </template>
        </el-table-column>
        <el-table-column label="注册时间" min-width="180">
          <template slot-scope="{ row }">{{ formatDateTime(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="140">
          <template slot-scope="{ row }">
            <el-button type="text" @click="toggleStatus(row)">
              {{ row.status === 'ENABLED' ? '禁用' : '启用' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
    <PaginationBar :page-num="query.pageNum" :page-size="query.pageSize" :total="total" @change="handlePage" />
  </AppShell>
</template>

<script>
import AppShell from "../../components/AppShell.vue";
import PaginationBar from "../../components/PaginationBar.vue";
import StatusTag from "../../components/StatusTag.vue";
import { fetchAdminUsers, updateUserStatus } from "../../api/admin";
import { ROLE_LABELS, USER_STATUS_LABELS, labelOf } from "../../utils/constants";
import { formatDateTime } from "../../utils/format";

export default {
  name: "AdminUsersView",
  components: { AppShell, PaginationBar, StatusTag },
  data() {
    return {
      loading: false,
      total: 0,
      list: [],
      query: {
        keyword: "",
        role: "",
        status: "",
        pageNum: 1,
        pageSize: 10
      }
    };
  },
  computed: {
    roleOptions() {
      return Object.keys(ROLE_LABELS).map((value) => ({
        value,
        label: labelOf(ROLE_LABELS, value)
      }));
    }
  },
  created() {
    this.load();
  },
  methods: {
    ROLE_LABELS,
    USER_STATUS_LABELS,
    labelOf,
    formatDateTime,
    async load() {
      this.loading = true;
      try {
        const data = await fetchAdminUsers(this.query);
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
    },
    async toggleStatus(row) {
      const status = row.status === "ENABLED" ? "DISABLED" : "ENABLED";
      await updateUserStatus(row.id, { status });
      this.$message.success("用户状态已更新");
      this.load();
    }
  }
};
</script>
