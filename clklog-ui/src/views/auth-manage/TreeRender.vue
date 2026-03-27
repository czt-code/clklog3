<template>
  <span
    style="
      flex: 1;
      display: flex;
      align-items: center;
      font-size: 14px;
      padding-right: 8px;
    "
  >
    <span @click="WatchInfo(STORE, DATA, NODE)" style="width: 80%">
      <span>{{ DATA.name }}</span>
    </span>
    <span class="span_icon">
      <el-button
        style="font-size: 12px"
        type="text"
        @click="Append(STORE, DATA, NODE)"
      >
        <i class="el-icon-plus"></i>
      </el-button>
      <el-button
        style="font-size: 12px"
        type="text"
        v-if="DATA.menuId != ''"
        @click="Delete(STORE, DATA, NODE)"
      >
        <i class="el-icon-delete"></i>
      </el-button>
    </span>
  </span>
</template>

<script>
export default {
  name: "TreeComp",
  data() {
    return {};
  },
  props: ["NODE", "DATA", "STORE"],
  methods: {
    Append(s, d, n) {
      //添加节点事件
      this.$emit("Append", s, d, n);
    },
    Delete(s, d, n) {
      if (window.globalConfig.is_clklog_demo_environment) {
        return this.$bus.$emit("$demo_event");
      }
      this.$emit("Delete", s, d, n);
    },
    WatchInfo(s, d, n) {
      this.$emit("WatchInfo", s, d, n);
    },
  },
};
</script>
