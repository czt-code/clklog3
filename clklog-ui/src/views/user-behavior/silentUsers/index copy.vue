<template>
  <div>
    <FilterBar
      ByActive
      ByTimeSlot
      ByArea
      :ByCalendar="false"
      :ByTime="false"
      :ByVisitor="false"
      @setFilterBarParams="setFilterBarParams"
    ></FilterBar>
    <div class="public-block">
      <div class="trendDiv setSpace public-hoverItem block-main">
        <div class="block-head">
          <div class="block-title">趋势图</div>
          <el-select
            class="custom_select"
            v-model="headLege"
            multiple
            placeholder="请选择"
            style="margin-left: 20px; min-width: 280px"
            @change="handleCheckPointer"
          >
            <el-option
              v-for="item in options"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            >
              <div style="display: flex; align-items: center">
                <span class="checkbox__inner"
                  ><div class="inner-box"></div
                ></span>
                <span style="">{{ item.label }}</span>
              </div>
            </el-option>
          </el-select>

          <div class="block-head-icon">
            <img src="@/assets/images/icon.png" alt="" width="10px" />
          </div>
        </div>
        <div id="countLine" style="width: 90%; height: 400px"></div>
      </div>
      <div class="statistics setSpace public-hoverItem block-main">
        <div class="block-head">
          <div class="block-title">数据统计</div>
          <div class="block-head-icon"></div>
        </div>
        <div style="width: 100%">
          <el-table
            :data="silientTableList"
            class="public-radius"
            :header-cell-style="{
              textAlign: 'center',
              background: '#f7fafe ',
            }"
            :cell-style="{
              textAlign: 'center',
            }"
            style="width: 100%"
            border
          >
            <el-table-column
              prop="statTime"
              min-width="20%"
              :show-overflow-tooltip="true"
              label="日期"
            >
            </el-table-column>
            <el-table-column
              prop="uvCount"
              label="用户总数"
              min-width="16%"
              :show-overflow-tooltip="true"
            />
            <el-table-column
              prop="revisitCount"
              label="回流用户数"
              min-width="16%"
              :show-overflow-tooltip="true"
            />
            <el-table-column
              prop="silentCount"
              label="沉默用户数"
              min-width="16%"
              :show-overflow-tooltip="true"
            />
            <el-table-column
              prop="historyCount"
              label="老用户数"
              min-width="16%"
              :show-overflow-tooltip="true"
            />
            <el-table-column
              prop="newCount"
              label="新用户数"
              min-width="16%"
              :show-overflow-tooltip="true"
            />
          </el-table>
        </div>
      </div>
      <div class="explain public-hoverItem block-main">
        <div class="block-head">
          <div class="block-title">名词解释</div>
          <div class="block-head-icon"></div>
        </div>
        <div class="customTable" style="width: 100%">
          <table
            border="1"
            width="100%"
            cellpadding="0"
            cellspacing="0"
            align="center"
          >
            <tr>
              <td style="width: 20%" rowspan="3">留存用户</td>
              <td>按日返回</td>
              <td>老访客中，当天有访问但前一天未访问的独立访客数。</td>
            </tr>
            <tr>
              <td style="background-color: #fff">按周返回</td>
              <td>老访客中，当周有访问但前一周未访问的独立访客数。</td>
            </tr>
            <tr>
              <td style="background-color: #fff">按月返回</td>
              <td>老访客中，当月有访问但前一月未访问的独立访客数。</td>
            </tr>

            <tr>
              <td style="width: 20%" rowspan="3">沉默用户</td>
              <td>按日返回</td>
              <td>老访客中，当天未访问但前一天有访问的独立访客数。</td>
            </tr>
            <tr>
              <td style="background-color: #fff">按周返回</td>
              <td>老访客中，当周未访问但前一周有访问的独立访客数。</td>
            </tr>
            <tr>
              <td style="background-color: #fff">按月返回</td>
              <td>老访客中，当月未访问但前一月有访问的独立访客数。</td>
            </tr>
          </table>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { FilterBar } from "@/layout/components";
import { getVisitorRevisitAndSilentTrendApi } from "@/api/trackingapi/visitor";
import echarts from "echarts";
import { copyObj } from "@/utils/copy";
export default {
  components: {
    FilterBar,
  },
  data() {
    return {
      dataTotalList: [
        {
          date: "2016-05-02",
          pv: "4324",
          active: "上海市普陀区金沙江路 1518 弄",
        },
        {
          date: "2016-05-14",
          pv: "4324",
          active: "上海市普陀区金沙江路 1517 弄",
        },
        {
          date: "2016-05-14",
          pv: "4324",
          active: "上海市普陀区金沙江路 1517 弄",
        },
        {
          date: "2016-05-14",
          pv: "4324",
          active: "上海市普陀区金沙江路 1517 弄",
        },
        {
          date: "2016-05-14",
          pv: "4324",
          active: "上海市普陀区金沙江路 1517 弄",
        },
      ],
      silientTableList: [],
      countLineChart: null,
      filterBarParams: {},
      originData: null,
      pageNum: 1,
      pageSize: 10,
      sortName: null,
      sortOrder: null,
      headLege: ["newCount", "historyCount"],
      cologStyle: this.$store.state.settings.cologStyle,
      options: [
        {
          value: "uvCount",
          label: "所有用户",
          disabled: false,
        },
        {
          value: "revisitCount",
          label: "回流用户",
          disabled: false,
        },
        {
          value: "silentCount",
          label: "沉默用户",
          disabled: false,
        },
        {
          value: "historyCount",
          label: "老用户",
          disabled: false,
        },
        {
          value: "newCount",
          label: "新用户",
          disabled: false,
        },
      ],
      uvCount: [],
      revisitCount: [],
      silentCount: [],
      historyCount: [],
      newCount: [],
      statTime: [],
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
  mounted() {},
  watch: {
    commonParams() {
      this.silientTableEvent();
    },
  },
  methods: {
    silientTableEvent() {
      let params = copyObj(this.commonParams);
      delete params.dimensionValue;
      getVisitorRevisitAndSilentTrendApi(params).then((res) => {
        if (res.code == 200) {
          this.silientTableList = res.data;
          this.uvCount = [];
          this.revisitCount = [];
          this.silentCount = [];
          this.historyCount = [];
          this.newCount = [];
          this.statTime = [];
          this.filterEvent()
          this.countLineEcharts();
        }
      });
    },
    filterEvent() {
      for (let i = 0; i < this.silientTableList.length; i++) {
        for (let j = 0; j < this.headLege.length; j++) {
          if (this.headLege[j] == "revisitCount") {
            this.revisitCount.push(this.silientTableList[i].revisitCount);
          }
          if (this.headLege[j] == "uvCount") {
            this.uvCount.push(this.silientTableList[i].uvCount);
          }
          if (this.headLege[j] == "silentCount") {
            this.silentCount.push(this.silientTableList[i].silentCount);
          }
          if (this.headLege[j] == "historyCount") {
            this.historyCount.push(this.silientTableList[i].historyCount);
          }
          if (this.headLege[j] == "newCount") {
            this.newCount.push(this.silientTableList[i].newCount);
          }
        }
        this.statTime.push(this.silientTableList[i].statTime);
      }
    },

    countLineEcharts() {
      this.countLineChart = echarts.init(document.getElementById("countLine"));
      let option = {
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
          // orient: "vertical",
          x: "center",
          y: "top",
          data: [],
        },
        grid: {
          left: "10%",
          right: "2%",
          top: "10%",
          bottom: "10%",
          containLabel: true,
        },

        dataZoom: [
          {
            type: "inside",
            startValue: 0,
            endValue: 24,
            minValueSpan: 10,
            zoomOnMouseWheel: false,
            moveOnMouseWheel: true,
            moveOnMouseMove: true,
          },
        ],

        xAxis: {
          type: "category",
          data: this.statTime,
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
            data: this.uvCount,
            type: "line",
            name: "所有用户",
            color: this.cologStyle.$pv,
          },
          {
            data: this.revisitCount,
            type: "line",
            name: "回流用户",
            color: this.cologStyle.$uv,
          },
          {
            data: this.silentCount,
            type: "line",
            name: "沉默用户",
            color: this.cologStyle.$visitCount,
          },
          {
            data: this.historyCount,
            type: "line",
            name: "老用户",
            color: this.cologStyle.$ipCount,
          },
          {
            data: this.newCount,
            type: "line",
            name: "新用户",
            color: this.cologStyle.$bounceRate,
          },
        ],
      };
      this.countLineChart.setOption(option);
      window.addEventListener("resize", () => {
        this.countLineChart && this.countLineChart.resize();
      });
    },
    handleCheckPointer(val) {
    },
    tableHeaderColor({ row, column, rowIndex, columnIndex }) {
      if (columnIndex === 1) {
        return "text-align:left";
      } else {
        return "text-align:center";
      }
    },

    setFilterBarParams(val) {
      this.filterBarParams = copyObj(val);
    },
  },
  beforeDestroy() {},
};
</script>

<style lang="scss" scoped>
@import "~@/styles/components/custom-select.scss";
::v-deep {
  .el-radio-button--mini .el-radio-button__inner {
    height: 30px;
  }
}
.trendDiv {
  min-height: 462px;
  background-color: #fff;
  border-radius: 6px;
}
.setSpace {
  margin-bottom: 20px;
}
.statistics {
  min-height: 364px;
  background-color: #fff;
  border-radius: 6px;
}
.explain {
  min-height: 243px;
  background-color: #fff;
  border-radius: 6px;
}
</style>
