<template>
  <el-dialog
    title="错误详情"
    :modal-append-to-body="false"
    :close-on-click-modal="false"
    :close-on-press-escape="false"
    :visible.sync="visibleErrorFlag"
    width="500px"
    center
  >
    <div
      style="
        line-height: 1.5;
        display: flex;
        flex-wrap: wrap;
        word-wrap: break-word;
      "
    >
      {{ msg }}
    </div>

    <span slot="footer" class="dialog-footer" style="text-align: left">
      <el-button class="zc_btn_default" @click="visibleErrorFlag = false"
        >已知晓</el-button
      >
    </span>
  </el-dialog>
</template>

<script>
export default {
  data() {
    return {
      visibleErrorFlag: false,
      msg: "",
    };
  },
  methods: {
    openErrorMsg(msg) {
      if (msg.includes("JSON parse error")|| msg.includes("JSON parse error:")) {
        this.msg = "书签内的查询分析模型已变更，请重新调整模型后再查询！";
      } else {
        this.msg = msg;
      }
      this.visibleErrorFlag = true;
    },
  },
};
</script>

<style lang="scss" scoped>
::v-deep {
  .el-dialog {
    border-radius: 6px;
  }

  .el-dialog__header {
    background-color: #fff !important;
    border-radius: 6px;
  }
  .el-dialog__body {
    padding: 20px;
    background-color: #fff !important;
    border-radius: 6px;
  }
  .el-dialog__footer {
    margin-left: 0 !important;
    width: 100%;
    display: flex;
    justify-content: center;
  }
}
</style>
