<template>
  <div style="display: flex; justify-content: flex-end; margin-top: 16px">
    <el-pagination
      :current-page="pageNum"
      :page-size="pageSize"
      :page-sizes="[10, 20, 50]"
      :total="total"
      background
      layout="total, sizes, prev, pager, next"
      @current-change="emitPage"
      @size-change="emitSize"
    />
  </div>
</template>

<script>
export default {
  name: "PaginationBar",
  props: {
    pageNum: { type: Number, default: 1 },
    pageSize: { type: Number, default: 10 },
    total: { type: Number, default: 0 }
  },
  methods: {
    emitPage(pageNum) {
      this.$emit("change", { pageNum, pageSize: this.pageSize });
    },
    emitSize(pageSize) {
      this.$emit("change", { pageNum: 1, pageSize });
    }
  }
};
</script>
