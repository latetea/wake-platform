<template>
  <el-tag :type="tagType" effect="plain" size="small">{{ label }}</el-tag>
</template>

<script>
import { STATUS_TAG_TYPES } from "../utils/constants";

export default {
  name: "StatusTag",
  props: {
    value: { type: String, default: "" },
    label: { type: String, default: "" }
  },
  computed: {
    tagType() {
      return STATUS_TAG_TYPES[this.value] || "info";
    }
  }
};
</script>
