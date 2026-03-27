<template>
  <div class="wrapItem">
    <FilterBar :ByCalendar="false" :ByTime="false" :ByDownLoad="false" @setFilterBarParams="setFilterBarParams">
    </FilterBar>
    <div class="public-block" style="margin-top: 20px">
      <div class="blockDiv setSpace">
        <div class="blockLeft public-hoverItem block-main" v-loading="loadingRefresh">
          <div class="block-head" style="cursor: auto">
            <div class="block-title" style="cursor: auto">访问量</div>
            <div class="block-head-icon" style="cursor: auto">
              <div class="personTh">{{ mintotalList.uv }}人</div>
              <div class="timeTd">(近半小时)</div>
            </div>
          </div>
          <div id="countLine" style="width: 100%; height: 400px"></div>
        </div>

        <div class="blockRight public-hoverItem block-main" v-loading="loadingSecond">
          <div class="block-head">
            <div class="block-title" style="cursor: auto">热门页面</div>
            <div class="block-head-icon"></div>
          </div>
          <div style="width: 100%">
            <el-table :data="getVisitList" class="public-radius" :header-cell-style="{
              textAlign: 'center',
              background: '#f7fafe ',
            }" :cell-style="tableHeaderColor" style="width: 100%" border>
              <el-table-column type="index" label="排名" min-width="15%" :show-overflow-tooltip="true" />
              <el-table-column prop="uri" min-width="55%" :show-overflow-tooltip="true" label="页面Url">
                <template slot-scope="scope">
                  <div v-if="scope.row.title" class="text-ellipsis">{{ scope.row.title }}</div>
                  <div class="text-ellipsis">{{ scope.row.uri }}</div>
                </template>
              </el-table-column>
              <el-table-column prop="pv" label="访问量" min-width="30%" :show-overflow-tooltip="true" />
            </el-table>
          </div>
        </div>
      </div>
      <!-- 地域分布图暂时不需要 -->
      <!-- <div
        class="localMap setSpace public-hoverItem  block-main"
      >
        <regionalDistribu></regionalDistribu>
      </div> -->
      <!-- <div v-loading="loadingThird" class="visitLog public-hoverItem block-main"> -->
      <visitLog ref="visitLog"></visitLog>
      <!-- </div> -->
    </div>
  </div>
</template>

<script>
import echarts from "echarts";
import { getVisitUriApi } from "@/api/trackingapi/visituri";
import { FilterBar } from "@/layout/components";
import { copyObj } from "@/utils/copy";
import { regionalDistribu, visitLog } from "./components/index";
import {
  getFlowDetailApi,
  getFlowPreviousMinTotalApi,
} from "@/api/trackingapi/flow";

export default {
  components: {
    FilterBar,
    regionalDistribu,
    visitLog,
  },
  data() {
    return {
      countLineChart: null,
      filterBarParams: {},
      originData: null,
      pageNum: 1,
      pageSize: 10,
      sortName: null,
      sortOrder: null,
      tableData: [],
      getVisitList: [],
      mintotalList: {},
      visitCountArray: [],
      pvArray: [],
      uvArray: [],
      cologStyle: this.$store.state.settings.cologStyle,
      xAxis: [],
      intervalId: null,
      loadingRefresh: false,
      loadingSecond: false,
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
  mounted() {
    this.startInterval();
  },
  watch: {
    commonParams() {
      this.getVisitUri();
      this.getMinTotalEvent();
    },
  },
  methods: {
    getMinTotalEvent() {
      let params = copyObj(this.commonParams);
      params.previousMin = 30;
      this.loadingRefresh = true;
      getFlowPreviousMinTotalApi(params)
        .then((res) => {
          if (res.code == 200) {
            this.loadingRefresh = false;
            this.mintotalList = res.data;
            this.getFlowDetailEvent();
          }
        })
        .catch(() => {
          this.loadingRefresh = false;
        });
    },
    getFlowDetailEvent() {
      let params = copyObj(this.commonParams);
      params.previousHour = 5;
      params.timeType = "hour";
      getFlowDetailApi(params).then((res) => {
        if (res.code == 200) {
          this.xAxis = [];
          this.visitCountArray = [];
          this.uvArray = [];
          this.pvArray = [];
          res.data.map((item) => {
            this.xAxis.push(item.statTime + "时");
            this.visitCountArray.push(item.visitCount);
            this.pvArray.push(item.pv);
            this.uvArray.push(item.uv);
          });
          this.countLineEcharts();
        }
      });
    },
    startInterval() {
      this.intervalId = setInterval(this.performQuery, 60000);
    },
    stopInterval() {
      clearInterval(this.intervalId);
    },
    performQuery() {
      this.getMinTotalEvent();
      this.getVisitUri();
    },
    getVisitUri() {
      this.loadingSecond = true;
      getVisitUriApi(this.commonParams)
        .then((res) => {
          this.loadingSecond = false;
          this.getVisitList = res.data;
          this.$refs.visitLog.visitLogEvent(this.commonParams, true);
        })
        .catch(() => {
          this.loadingSecond = false;
        });
    },
    tableHeaderColor({ row, column, rowIndex, columnIndex }) {
      if (columnIndex === 1) {
        return "text-align:left";
      } else {
        return "text-align:center";
      }
    },
    countLineEcharts() {
      this.countLineChart = echarts.init(document.getElementById("countLine"));
      var option = {
        tooltip: {
          trigger: "axis",
          axisPointer: {
            lineStyle: {
              color: "#C0CADB",
              width: 2,
            },
          },
        },
        legend: {
          x: "center",
          y: "top",
        },
        grid: {
          left: "5%",
          right: "5%",
          top: "15%",
          bottom: "10%",
          containLabel: true,
        },

        dataZoom: [
          {
            type: "inside",
            startValue: 0,
            endValue: 24,
            minValueSpan: 10,
            zoomOnMouseWheel: false, // 关闭滚轮缩放
            moveOnMouseWheel: true, // 开启滚轮平移
            moveOnMouseMove: true, // 鼠标移动能触发数据窗口平移
          },
        ],

        xAxis: {
          type: "category",
          data: this.xAxis,
          axisTick: {
            show: false,
          },
          axisLabel: {
            interval: 0,
            rotate: "45",
          },
        },
        yAxis: {
          axisTick: {
            show: false,
          },
          type: "value",
        },
        series: [
          {
            name: "访问次数",
            data: this.visitCountArray,
            type: "line",
            itemStyle: {
              normal: {
                color: this.cologStyle.$visitCount,
              },
            },
          },
          {
            name: "访问量",
            data: this.pvArray,
            type: "line",
            itemStyle: {
              normal: {
                color: this.cologStyle.$pv,
              },
            },
          },
          {
            name: "访客数",
            data: this.uvArray,
            type: "line",
            itemStyle: {
              normal: {
                color: this.cologStyle.$uv,
              },
            },
          },
        ],
      };
      this.countLineChart.setOption(option);
      window.addEventListener("resize", this.handleSize);
    },
    handleSize() {
      this.countLineChart && this.countLineChart.resize();
    },

    setFilterBarParams(val) {
      this.filterBarParams = copyObj(val);
    },
    currentPage(val) {
      this.getVisitUriDetail(val);
    },
  },
  beforeDestroy() {
    window.removeEventListener("resize", this.handleSize);
    this.stopInterval();
  },
};
</script>

<style lang="scss" scoped>
.wrapItem {
  .personTh {
    width: 58px;
    height: 30px;
    background: rgba(255, 255, 255, 0.39);
    // border: 1px solid #dee0ec;
    border-radius: 6px 0px 0px 6px;
    line-height: 30px;
    text-align: center;
    font-size: 16px;
    font-weight: bold;
    color: #2c7be5;
  }

  .timeTd {
    width: 70px;
    height: 30px;
    background: rgba(255, 255, 255, 0.39);
    // border: 1px solid #dee0ec;
    border-radius: 0px 6px 6px 0px;
    line-height: 30px;
    text-align: center;
    font-size: 13px;
    font-weight: 400;
    color: #4d4d4d;
  }

  .innerFont {
    font-size: 13px;
    font-weight: 400;
    color: #4d4d4d;
    margin-left: 8px;
  }

  .setSpace {
    margin-bottom: 20px;
  }

  .blockDiv {
    box-sizing: border-box;
    min-height: 300px;
    display: flex;
    justify-content: space-between;

    .blockLeft {
      width: calc(50% - 10px);
      background-color: #fff;
      min-height: 502px;
      border-radius: 6px;
    }

    .blockRight {
      width: calc(50% - 10px);
      background-color: #fff;
      min-height: 502px;
      border-radius: 6px;
    }
  }

  .localMap {
    height: 514px;
    background-color: #fff;
    border-radius: 6px;
  }

  .visitLog {
    min-height: 585px;
    background-color: #fff;
    border-radius: 6px;
  }

  .text-ellipsis {
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
    max-width: 100%;
    line-height: 1.4;
    margin-bottom: 2px;
  }
}
</style>
