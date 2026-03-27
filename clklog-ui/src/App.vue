<template>
  <div id="app">
    <router-view />
    <dialog-page ref="dialogPage"></dialog-page>
    <modifyPsw />
  </div>
</template>

<script>
import dialogPage from "@/views/sys-manage/component/dialog";
import modifyPsw from "@/components/ModifyPsw/index";
import iconpath from "@/assets/images/image/icon.png";

export default {
  name: "App",
  components: { modifyPsw, dialogPage },
  mounted() {
    this.$bus.$on("$demo_event", () => {
      this.handleDemoEvent();
    });
    let link = document.createElement("link");
    link.rel = "icon";
    link.href = window.globalConfig.appPath
      ? `${window.globalConfig.appPath}image/icon.png`
      : iconpath;
    document.getElementsByTagName("head")[0].appendChild(link);
    console.log("客户端version号：", process.env.clklogVersion);
  },
  data() {
    return {};
  },
  methods: {
    handleDemoEvent() {
      this.$refs.dialogPage.dialogEvent();
    },
  },
};
</script>
<style lang="scss">
/*调换两个按钮的位置*/
.el-message-box__btns {
  display: flex;
  flex-direction: row-reverse;
}

/*拉开两个按钮的距离10像素，给取消按钮10像素的左margin。*/
.custom-cancel-button {
  margin-left: 10px;
  // margin-right: 10px;
}
.el-message-box__btns button:nth-child(2) {
  margin-right: 10px;
}

// el-table 设置滚动条统一样式
.el-table {
  .el-table__body-wrapper::-webkit-scrollbar {
    width: 7px;
    height: 7px;
  }

  .el-table__body-wrapper::-webkit-scrollbar-thumb {
    background: #888;
    border-radius: 5px;
  }
}
/* 定义滚动条的宽度、颜色和圆角 */
::-webkit-scrollbar {
  width: 7px;
  height: 7px;
}

::-webkit-scrollbar-track {
  border-radius: 0 6px 0 0;
  background: #f1f1f1;
}

::-webkit-scrollbar-thumb {
  background: #888;
  border-radius: 5px;
}

/* 鼠标悬停时滚动条 thumb 的颜色 */
::-webkit-scrollbar-thumb:hover {
  background: #555;
}
.el-dialog__title {
  font-size: 15px;
  font-weight: 600;
  line-height: 25px;
  color: #4d4d4d;
}
.el-scrollbar__wrap {
  overflow: auto;
}
.zc_refreshApi {
  // .el-loading-spinner {
  //   margin-top: -6px;
  // }
}
</style>
