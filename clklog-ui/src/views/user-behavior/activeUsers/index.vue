<template>
  <div>
    <FilterBar
      ByActive
      ByTimeSlot
      ByArea
      :ByCalendar="false"
      :ByTime="false"
      :ByVisitor="false"
      :ByDownLoad="false"
      @setFilterBarParams="setFilterBarParams"
    ></FilterBar>
    <div class="public-block" style="margin-top: 20px">
      <div
        v-loading="loadingRefresh"
        class="trendDiv setSpace public-hoverItem block-main"
      >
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
        <div id="countLine" style="width: 95%; height: 400px"></div>
      </div>
      <div
        v-loading="loadingRefresh"
        class="statistics setSpace public-hoverItem block-main"
      >
        <div class="block-head">
          <div class="block-title">数据统计</div>
          <div class="block-head-icon"></div>
        </div>
        <div style="width: 100%">
          <el-table
            :data="tableList"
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
              min-width="30%"
              :show-overflow-tooltip="true"
              label="日期"
            >
            </el-table-column>
            <el-table-column
              prop="uvCount"
              label="用户总数"
              min-width="30%"
              :show-overflow-tooltip="true"
            />
            <el-table-column
              prop="activeCount"
              :label="timeTypeActive"
              min-width="30%"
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
              <td>活跃用户</td>
              <td>打开应用的用户即为活跃用户，不考虑用户的使用情况</td>
            </tr>
            <tr>
              <td>日活跃用户</td>
              <td>一日 (统计日)之内，访问了应用的用户 (去除重复访问的用户)</td>
            </tr>
            <tr>
              <td>周活跃用户</td>
              <td>一周 (统计周)之内，访问了应用的用户 (去除重复访问的用户)</td>
            </tr>
            <tr>
              <td>月活跃用户</td>
              <td>一月 (统计月) 之内，访问了应用的用户 (去除重复访问的用户)</td>
            </tr>
          </table>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { FilterBar } from "@/layout/components";
import { copyObj } from "@/utils/copy";
import { getVisitorActiveTrendApi } from "@/api/trackingapi/visitor";
import echarts from "echarts";
export default {
  components: {
    FilterBar,
  },
  data() {
    return {
      loadingRefresh: false,
      timeTypeActive: "日活跃数",
      headLege: ["日活跃数"],
      cologStyle: this.$store.state.settings.cologStyle,
      options: [
        {
          value: "用户总数",
          label: "用户总数",
        },
        {
          value: "日活跃数",
          label: "日活跃数",
        },
      ],
      activeDataList: [],
      countLineChart: null,
      filterBarParams: {},
      originData: null,
      pageNum: 1,
      pageSize: 10,
      sortName: null,
      sortOrder: null,
      startTime: [],
      activeCount: [],
      uvCount: [],
      tableList: [],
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
      this.activeTableEvent();
    },
  },
  methods: {
    handleCheckPointer() {
      this.filterEvent();
    },
    activeTableEvent() {
      this.loadingRefresh = true;
      getVisitorActiveTrendApi(this.commonParams)
        .then((res) => {
          if (res.code == 200) {
            this.loadingRefresh = false;
            this.tableList = copyObj(res.data).reverse();
            this.activeDataList = res.data;
            switch (this.commonParams.timeType) {
              case "day":
                this.timeTypeActive = "日活跃数";
                this.options[1] = {
                  value: "日活跃数",
                  label: "日活跃数",
                };
                // this.headLege = ["日活跃数"];
                this.headLege = this.headLege.map((item) =>
                  item.includes("活跃数") ? "日活跃数" : item
                );

                break;
              case "week":
                this.timeTypeActive = "周活跃数";
                this.options[1] = {
                  value: "周活跃数",
                  label: "周活跃数",
                };
                this.headLege = this.headLege.map((item) =>
                  item.includes("活跃数") ? "周活跃数" : item
                );
                break;
              case "month":
                this.timeTypeActive = "月活跃数";
                this.options[1] = {
                  value: "月活跃数",
                  label: "月活跃数",
                };
                this.headLege = this.headLege.map((item) =>
                  item.includes("活跃数") ? "月活跃数" : item
                );
                break;
            }

            this.filterEvent();
          }
        })
        .catch(() => {
          this.loadingRefresh = false;
        });
    },
    filterEvent() {
      this.startTime = [];
      this.activeCount = [];
      this.uvCount = [];

      for (let i = 0; i < this.activeDataList.length; i++) {
        for (let j = 0; j < this.headLege.length; j++) {
          if (
            this.headLege[j] == "日活跃数" ||
            this.headLege[j] == "周活跃数" ||
            this.headLege[j] == "月活跃数"
          ) {
            this.activeCount.push(this.activeDataList[i].activeCount);
          }
          if (this.headLege[j] == "用户总数") {
            this.uvCount.push(this.activeDataList[i].uvCount);
          }
        }
        this.startTime.push(this.activeDataList[i].statTime);
      }

      this.countLineEcharts();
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
          x: "center",
          y: "top",
          data: this.headLege,
        },
        grid: {
          left: "5%",
          right: "0",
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
          data: this.startTime,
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
            data: this.activeCount,
            name: this.timeTypeActive,
            type: "line",
            color: "#2c7be5",
          },
          {
            data: this.uvCount,
            type: "line",
            name: "用户总数",
            color: "#FFDE84",
          },
        ],
      };
      this.countLineChart.setOption(option);
      window.addEventListener("resize", () => {
        this.countLineChart && this.countLineChart.resize();
      });
    },
    setFilterBarParams(val) {
      this.filterBarParams = copyObj(val);
    },
  },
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
