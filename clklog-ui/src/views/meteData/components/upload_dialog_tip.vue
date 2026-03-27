<template>
  <div>
    <el-dialog title="提示" :visible.sync="visibleProject" width="550px" center>
      <div style="display: flex; flex-wrap: wrap; word-wrap: break-word">
        {{ title.tp1 }}
        <span
          style="
            text-align: center;
            border-bottom: 1px solid #ccd1d4;
            color: #2c7be5;
            white-space: nowrap;
            padding: 0 10px;
          "
        >
          “{{ filterEvent(projectName) }}”
        </span>
        {{ title.tp2 }}
      </div>

      <span slot="footer" class="dialog-footer" style="display: flex">
        <el-button class="zc_btn" style="margin-left: 20px" @click="confirm"
          >确 定</el-button
        >
        <el-button class="zc_btn_default" @click="visibleProject = false"
          >取 消</el-button
        >
      </span>
    </el-dialog>
  </div>
</template>

<script>
export default {
  data() {
    return {
      visibleProject: false,
      title: {
        tp1: "",
        tp2: "",
      },
    };
  },
  computed: {
    projectName() {
      return this.$store.getters.projectName;
    },
  },
  methods: {
    confirm() {
      this.visibleProject = false;
      this.$emit("Secondary");
    },
    projectDialogTip(title) {
      this.title = title;
      this.visibleProject = true;
    },
    filterEvent(val) {
      let projectList = JSON.parse(localStorage.getItem("projectList"));
      let projectDisplayName = "";
      projectList.map((item) => {
        if (item.projectName == val) {
          projectDisplayName = item.projectDisplayName;
        }
      });
      return projectDisplayName;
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
