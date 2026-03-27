<template>
  <div>
    <FilterBar
      :ByCalendar="ByCalendar"
      :ByTime="ByTime"
      ByArea
      ref="filterbar"
      @setFilterBarParams="setFilterBarParams"
    ></FilterBar>
    <div class="userLoyalty public-hoverItem">
      <el-tabs @tab-click="handleClick" v-model="activeTab">
        <el-tab-pane label="访问页数" name="访问页数">
          <visitPage v-loading="loadingRefresh" ref="visitPage"></visitPage>
        </el-tab-pane>
        <el-tab-pane label="访问深度" name="访问深度">
          <visitDepth
            ref="visitDepth"
            class="colItem"
          ></visitDepth>
        </el-tab-pane>
        <el-tab-pane label="访问时长" name="访问时长">
          <visitTime v-loading="loadingRefresh" ref="visitTime" class="colItem">
          </visitTime>
        </el-tab-pane>
        <el-tab-pane label="上次访问时间" name="上次访问时间">
          <visitLastTime
            v-loading="loadingRefresh"
            ref="visitLastTime"
            class="colItem"
          ></visitLastTime>
        </el-tab-pane>
        <el-tab-pane label="访问频次" name="访问频次">
          <visitNum
            v-loading="loadingRefresh"
            ref="visitNum"
            class="colItem"
          ></visitNum>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script>
import { FilterBar } from "@/layout/components";
import {
  getUserVisitApi,
  getUserVisitTimeApi,
  getUserPvApi,
} from "@/api/trackingapi/uservisit";
import {
  visitNum,
  visitPage,
  visitTime,
  visitDepth,
  visitLastTime,
} from "./components/index";
import { copyObj } from "@/utils/copy";
export default {
  components: {
    FilterBar,
    visitNum,
    visitPage,
    visitTime,
    visitDepth,
    visitLastTime,
  },
  data() {
    return {
      loadingRefresh: false,
      ByCalendar: true,
      ByTime: true,
      filterBarParams: {},
      originData: null,
      activeTab: "访问页数",
    };
  },
  computed: {
    projectName() {
      return this.$store.getters.projectName;
    },
    commonParams() {
      const { projectName } = this;
      return Object.assign({ projectName }, this.filterBarParams);
    },
  },
  watch: {
    commonParams(val) {
      switch (this.activeTab) {
        case "访问页数":
          this.getUserPv(); //页数
          break;
        case "访问频次":
          this.getUserVisit(); //频次
          break;
        case "访问时长":
          this.getUserVisitTime(); //时长
          break;
        case "上次访问时间":
          this.$refs.visitLastTime.initApiEvent(val);
          break;
        case "访问深度":
          this.$refs.visitDepth.getDepthEvent(val);
          break;
      }
    },
  },
  methods: {
    handleClick(val) {
      if (val.label == "上次访问时间") {
        this.ByTime = false;
        this.ByCalendar = false;
        this.$refs.visitLastTime.initApiEvent(this.commonParams);
      } else {
        this.ByTime = true;
        this.ByCalendar = true;
        switch (val.label) {
          case "访问页数":
            this.getUserPv(); //页数
            break;
          case "访问频次":
            this.getUserVisit(); //频次
            break;
          case "访问时长":
            this.getUserVisitTime(); //时长
            break;
          case "访问深度":
            this.$refs.visitDepth.getDepthEvent(this.commonParams);
            break;
        }
      }
    },
    setFilterBarParams(val) {
      this.filterBarParams = copyObj(val);
    },
    getUserVisit() {
      this.loadingRefresh = true;
      getUserVisitApi(this.commonParams)
        .then((res) => {
          if (res.code == 200) {
            this.loadingRefresh = false;
            this.$refs.visitNum.getVisitNum(res.data);
          }
        })
        .catch(() => {
          this.loadingRefresh = false;
        });
    },
    getUserVisitTime() {
      this.loadingRefresh = true;
      getUserVisitTimeApi(this.commonParams)
        .then((res) => {
          if (res.code == 200) {
            this.loadingRefresh = false;
            this.$refs.visitTime.getVisitTime(res.data);
          }
        })
        .catch(() => {
          this.loadingRefresh = false;
        });
    },
    getUserPv() {
      this.loadingRefresh = true;
      getUserPvApi(this.commonParams)
        .then((res) => {
          if (res.code == 200) {
            this.loadingRefresh = false;
            this.$refs.visitPage.getVisitPage(res.data);
          }
        })
        .catch(() => {
          this.loadingRefresh = false;
        });
    },
  },
};
</script>

<style lang="scss" scoped>
::v-deep {
  .el-tabs__header {
    background-color: #f9fafd;
    margin: 0 0;
    border-radius: 6px 6px 0 0;
  }
  .el-tabs__item.is-active {
    background-color: #fff;
    border-radius: 6px 0 0 0;
  }
  .el-tabs__nav-wrap::after {
    background-color: #fff;
  }
  .el-tabs__item {
    padding: 0 0;
    width: 130px;
    height: 65px;
    line-height: 65px;
    text-align: center;
    font-size: 15px;
    font-weight: bold;
    color: #4d4d4d;
  }
}
.colItem {
  margin-top: 20px;
}
.userLoyalty {
  height: 1109px;
  margin: 20px;
  background: #fff;
  border-radius: 6px !important;
}
</style>
