<template>
  <div>
    <customBar ByRefresh ByDayOrHour @setFilterBarParams="setFilterBarParams" @startAnalysiApi="startAnalysiApi"
      ref="customBar"></customBar>
    <div class="public-block">
      <div class="block_online block-main public-hoverItem" style="overflow: none !important">
        <funnelModel @modelDataList="modelDataList" @lodingEvents="lodingEvents" @updataPercent="updataPercent"
          ref="funnelModel"></funnelModel>
      </div>
    </div>
    <!-- 图表 -->
    <div class="custom_lodaing">
      <div class="public-block" ref="chartContent" v-loading="isLoading" :element-loading-text="loadingText"
        element-loading-spinner="el-icon-loading">
        <div v-if="isLoading" class="block_online block-main public-hoverItem">
          <div style="height: 300px"></div>
        </div>

        <div v-if="!isLoading && resDataList" class="block_online block-main public-hoverItem">
          <chartModel ref="chartModel"></chartModel>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { copyObj } from "@/utils/copy";
import customBar from "../analysis-modules/custom-analysis/components/customBar.vue";
import funnelModel from "./components/funnelModel.vue";
import chartModel from "./components/chartModel.vue";
export default {
  name: "funnelAnalysis",
  components: {
    customBar,
    funnelModel,
    chartModel,
  },
  mounted() { },
  data() {
    return {
      loadingText: "查询中",
      filterBarParams: "",
      isLoading: false,
      resDataList: "",
      seconds: "",
    };
  },
  computed: {
    projectName() {
      if (this.$route.query.query) {
        let query = JSON.parse(this.$route.query.query);
        this.$bus.$emit("$CHECKPROJECT", query.projectName);
        return query.projectName;
      } else {
        return this.$store.getters.projectName;
      }
    },
    commonParams() {
      const { projectName } = this;
      return Object.assign({ projectName }, this.filterBarParams);
    },
  },
  watch: {
    commonParams: {
      deep: false,
      immediate: false,
      handler(newVal, oldVal) {
        if (JSON.stringify(newVal) !== JSON.stringify(oldVal)) {
          this.$refs.funnelModel.modelListEvent(newVal);
        }
      },
    },
  },
  methods: {
    updataPercent(seconds, percent) {
      if (seconds >= 1) {
        this.loadingText =
          // "查询中 " + (seconds ? "，已耗时：" : "") + seconds + "s";
          "查询中 " + '已耗时：' + seconds + "s";
      }
      if (seconds == -1) {
        return (this.loadingText = "查询中");
      }
    },
    modelDataList(res, modelList) {
      if (res) {
        this.resDataList = [res];
      } else {
        return (this.resDataList = "");
      }
      this.$nextTick(() => {
        this.$refs.chartModel.modelListEvent(res, modelList);
        if (this.resDataList) {
          setTimeout(() => {
            const divTop = this.$refs.chartContent;
            const offsetTop =
              divTop.getBoundingClientRect().top + window.scrollY;
            window.scrollTo(0, offsetTop - 245);
          }, 200);
        }
      });
    },
    lodingEvents(res) {
      this.isLoading = res;
    },
    setFilterBarParams(val) {
      this.filterBarParams = copyObj(val);
    },
    startAnalysiApi(isRefresh) {
      // console.log("startAnalysiApi==>刷新");
      //增加只有来自于书签页才允许请求接口模型 || 刷新事件
      let isBookMark = this.$route.query.isBookMark;
      if (isBookMark) {
        this.$refs.funnelModel.routeUrlInitAnalysis("BookMarkCall");
      } else if (isRefresh == "refresh") {
        this.$refs.funnelModel.handleRefreshApi();
      }
    },
  },
};
</script>

<style lang="scss" scoped>
::v-deep {
  .custom_lodaing .el-loading-mask {
    border-radius: 6px;
  }
}
</style>
