<template>
  <div v-loading="loadingRefresh" class="bar_chart" style="width: 100%">
    <div id="depEchart" style="width: 89vw; height: 300px"></div>
    <div class="public-Table-minHeight" style="margin: 63px 25px 350px">
      <el-table
        :summary-method="getSummaries"
        show-summary
        :data="tableList"
        :header-cell-style="{ textAlign: 'center', background: '#f7fafe ' }"
        :cell-style="{ textAlign: 'center' }"
        border
        class="public-radius"
        style="width: 100%"
      >
        <el-table-column label="序号" type="index" width="200">
        </el-table-column>
        <el-table-column
          prop="key"
          label="单次访问页数(页面去重)"
          align="center"
        />
        <el-table-column
          prop="value"
          label="访问次数"
          sortable
          align="center"
        />

        <el-table-column label="所占比列" align="center">
          <template slot-scope="{ row }">
            {{ row.rate | toFixedPoint }}
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script>
import echarts from "echarts";
import { getUserVisitUriApi } from "@/api/trackingapi/uservisit";
export default {
  data() {
    return {
      chart: null,
      emptyList: "",
      xData: [],
      yData: [],
      tableList: [],
      loadingRefresh: false,
    };
  },
  methods: {
    getDepthEvent(commonParams) {
      this.loadingRefresh = true;
      getUserVisitUriApi(commonParams)
        .then((res) => {
          if (res.code == 200) {
            this.loadingRefresh = false;
            this.tableList = res.data;
            this.xData = [];
            this.yData = [];
            res.data.map((item) => {
              if (item) {
                this.xData.push(item.key);
                this.yData.push(item.value);
              }
            });
            this.initEcharts();
          }
        })
        .catch(() => {
          this.loadingRefresh = false;
        });
    },
    getSummaries(param) {
      const { columns, data } = param;
      const sums = [];
      columns.forEach((column, index) => {
        if (index === 1) {
          sums[index] = "当前汇总";
          return;
        }
        const values = data.map((item) => Number(item[column.property]));
        if (!values.every((value) => isNaN(value))) {
          sums[index] = values.reduce((prev, curr) => {
            const value = Number(curr);
            if (!isNaN(value)) {
              return prev + curr;
            } else {
              return prev;
            }
          }, 0);
        }
        if (index == 3) {
          return (sums[index] = "100%");
        }
      });
      return sums;
    },
    initEcharts() {
      const mulColumnZZTData = {
        xAxis: {
          data: this.xData,
          axisTick: {
            show: false,
            alignWithLabel: true,
          },
          axisLabel: {
            show: true,
            interval: 0,
            rotate: 35,
          },
        },
        legend: {
          orient: "vertical",
          x: "center",
          y: "top",
        },
        dataZoom: [
          {
            type: "inside",
            startValue: 0,
            endValue: 16,
            zoomOnMouseWheel: false,
            moveOnMouseWheel: true,
            moveOnMouseMove: true,
          },
        ],
        yAxis: {},
        series: [
          {
            type: "bar",
            data: this.yData,
            barWidth: 30,
            name: "访问次数",
            label: {
              show: true,
              position: "top",
            },
            itemStyle: {
              color: "#2c7be5",
            },
          },
        ],
      };
      const numChart = echarts.init(document.getElementById("depEchart"));
      numChart.setOption(mulColumnZZTData);
      window.addEventListener("resize", () => {
        numChart.resize();
      });
    },
  },
  beforeDestroy() {
    if (!this.chart) {
      return;
    }
    this.chart.dispose();
    this.chart = null;
  },
};
</script>

<style lang="scss" scoped>
.labelItem {
  .w156 {
    font-size: 15px;
    font-weight: 400;
    line-height: 16px;
    color: #4d4d4d;
  }
  .parentPosition {
    position: relative;
    .popImg {
      width: 11.44px;
      position: absolute;
      left: 12px;
      top: 2px;
      transform: translate(0, -50%);
      img {
        width: 11.44px;
      }
    }
  }
}
.userLoyalty {
  height: 1109px;
  margin: 15px;
  background-color: #fafafb;
  padding-top: 18px;
  padding-left: 16px;
  padding-bottom: 30px;
  span {
    font-size: 14px;
    font-weight: 500;
    line-height: 33px;
    color: #4d4d4d;
  }
  .bar_chart {
    min-height: 337px;
    background: #fff;
    span {
      font-size: 12px;
      line-height: 15px;
      color: #656d92;
    }
  }
  .setSpace {
    margin-top: 15px;
  }
}
</style>
