<template>
  <div id="screenshot-box">
    <div v-if="device == 'desktop'">
      <desktop></desktop>
    </div>
    <div v-else>
      <mobile ref="mobile" style="box-sizing:border-box;"></mobile>
      <el-dialog :visible.sync="dialogVisible" width="80%">
        <div style="color: #194580; font-size: 14px;box-sizing:border-box;">长按下图保存</div>
        <img
          :src="newImg"
          style="
            width: 100%;
            border: 1px solid #8bb2e5;
            border-radius: 4px;
            margin-top: 15px;
            box-sizing:border-box;
          "
        />
      </el-dialog>
    </div>
  </div>
</template>

<script>
import html2canvas from "html2canvas";
import desktop from "./components/desktop";
import mobile from "./components/mobile";
import { getVisitorActiveTrendApi } from "@/api/trackingapi/visitor";
import { getChannelOverviewApi } from "@/api/trackingapi/channel";
import { mapState } from "vuex";
import { copyObj } from "@/utils/copy";
import echarts from "echarts";
export default {
  components: {
    desktop,
    mobile,
  },
  data() {
    return {
      dataListBlock: [],
      activeList: [],
      totalFlowDetail: {}, //总计
      uvTotal: [],
      activeCount: [],
      startTime: [],
      tableLoading: false,
      newImg: "",
      dialogVisible: false,
      loadingEvent:false,
    };
  },
  computed: {
    ...mapState({
      sidebar: (state) => state.app.sidebar,
      device: (state) => state.app.device,
      showSettings: (state) => state.settings.showSettings,
      needTagsView: (state) => state.settings.tagsView,
      fixedHeader: (state) => state.settings.fixedHeader,
    }),
    projectName() {
      return this.$store.getters.projectName;
    },
  },
  mounted() {
    this.$bus.$on("$downPage", (val) => {
      this.openFullScreen2()
      if (this.device == "desktop") {
        this.onSaveCanvas();
      } else {
        this.generateCanvas();
      }
    });
  },
  destroyed() {
    this.$bus.$off("$downPage");
  },
  methods: {
    async generateCanvas() {
      // 获取需要转换的HTML元素，可以是整个页面或特定的元素
      document.getElementById('calendar').style.display = 'none';
      document.getElementById('tabBar').style.position ='relative';
      document.getElementById('headerFilter').style.height ='90px';
      document.getElementById('timeFlag').style.marginTop ='15px';
      const element = document.querySelector("#screenshot-box");
      const canvas = await html2canvas(element);
      // 可选：将Canvas图像转换为DataURL格式，以便保存为图片或进行其他操作
      const dataURL = canvas.toDataURL("image/jpeg", 1.0) || null;
      this.newImg = dataURL;
      if (dataURL) {
        this.dialogVisible = true;
      }
      this.loadingEvent.close();
      document.getElementById('calendar').style.display = 'block';
      document.getElementById('tabBar').style.position ='fixed';
      document.getElementById('headerFilter').style.height ='90px';
      document.getElementById('timeFlag').style.marginTop ='15px';
      this.$refs.mobile.mobileEvent()
    },
    openFullScreen2() {
      this.loadingEvent = this.$loading({
        lock: true,
        text: "下载中",
        spinner: "el-icon-loading",
        background: "rgba(0, 0, 0, 0.7)",
      });
    },
    onSaveCanvas() {
      // 这里的类名要与点击事件里的一样
      document.getElementById('calendar').style.display = 'none';
      document.getElementById('tabBar').style.position ='relative';
      document.getElementById('headerFilter').style.lineHeight ='30px';
      const canvas = document.querySelector("#screenshot-box");
      let that = this;
      html2canvas(canvas, { scale: 2, logging: false, useCORS: true }).then(
        function (canvas) {
          const type = "png";
          let imgData = canvas.toDataURL(type);
          // 图片格式处理
          let _fixType = function (type) {
            type = type.toLowerCase().replace(/jpg/i, "jpeg");
            let r = type.match(/png|jpeg|bmp|gif/)[0];
            return "image/" + r;
          };
          imgData = imgData.replace(_fixType(type), "image/octet-stream");
          let toTime = that.$options.filters.todateFunc()
          let filename = "数据汇总-" + toTime + "." + type;
          // 保存为文件
          //  以bolb文件下载
          that.downFileToLocal(filename, that.convertBase64ToBlob(imgData));
        }
      );
    },
    // base64转化为Blob对象
    convertBase64ToBlob(imageEditorBase64) {
      let base64Arr = imageEditorBase64.split(",");
      let imgtype = "";
      let base64String = "";
      if (base64Arr.length > 1) {
        //如果是图片base64，去掉头信息
        base64String = base64Arr[1];
        imgtype = base64Arr[0].substring(
          base64Arr[0].indexOf(":") + 1,
          base64Arr[0].indexOf(";")
        );
      }
      // 将base64解码
      let bytes = atob(base64String);
      //let bytes = base64;
      let bytesCode = new ArrayBuffer(bytes.length);
      // 转换为类型化数组
      let byteArray = new Uint8Array(bytesCode);

      // 将base64转换为ascii码
      for (let i = 0; i < bytes.length; i++) {
        byteArray[i] = bytes.charCodeAt(i);
      }
      // 生成Blob对象（文件对象）
      return new Blob([bytesCode], { type: imgtype });
    },
    // 下载Blob流文件
    downFileToLocal(fileName, blob) {
      // 创建用于下载文件的a标签
      const d = document.createElement("a");
      // 设置下载内容
      d.href = URL.createObjectURL(blob);
      // 设置下载文件的名字
      d.download = fileName;
      // 界面上隐藏该按钮
      d.style.display = "none";
      // 放到页面上
      document.body.appendChild(d);
      // 点击下载文件
      d.click();
      // 从页面移除掉
      document.body.removeChild(d);
      // 释放 URL.createObjectURL() 创建的 URL 对象
      window.URL.revokeObjectURL(d.href);
      document.getElementById('calendar').style.display = 'block';
      document.getElementById('tabBar').style.position ='fixed';
      this.loadingEvent.close();
     
    },
  },
};
</script>

<style lang="scss" scoped>
@import "~@/styles/components/TopFilter.scss";
#screenshot-box{
  background-color: #E9F1FA !important;
}
::v-deep{
  .el-dialog__body {
  padding: 0 20px !important;
}
.el-dialog__headerbtn {
  top: 14px !important;
}
}

.headerFilter {
  height: 40px;
  color: #194580;
  font-size: 13px;
  .setFilter {
    justify-content: space-between;
    flex-wrap: nowrap !important;
    overflow-x: auto;
  }
}
.block_online {
  display: flex;
  width: 100%;
  justify-content: space-between;
}
.public-block {
  .accumulate_title {
    font-size: 14px;
    font-weight: 500;
  }
  .accumulate_num {
    color: #2c7be5;
    margin-top: 10px;
    font-size: 15px;
  }
  .block-index-form {
    margin-top: 10px;
  }
}
</style>
