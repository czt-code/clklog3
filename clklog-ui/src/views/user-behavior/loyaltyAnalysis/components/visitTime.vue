<template>
  <div class="bar_chart setSpace">
    <div id="timeChart" :style="myChartStyle"></div>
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
        <el-table-column label="序号" type="index" width="200" >
        </el-table-column>
        <el-table-column prop="key" label="单次访问时长" align="center" />
        <el-table-column prop="value" label="访问次数" sortable align="center" />

        <el-table-column label="所占比列" align="center">
          <template slot-scope="{ row }"> {{ row.rate | toFixedPoint }} </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script>
import echarts from "echarts";

export default {
  data() {
    return {
      chart: null,
      tableList: [],
      xData: [], //横坐标
      yData: [], //人数数据
      myChartStyle: { width: "90vw", height: "300px" }, //图表样式
    };
  },
  mounted() {
    this.initEcharts();
  },
  beforeDestroy() {
    if (!this.chart) {
      return;
    }
    this.chart.dispose();
    this.chart = null;
  },
  methods: {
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
    getVisitTime(val) {
      this.xData = [];
      this.yData = [];
      this.tableList = val;
      val.map((item) => {
        if (item) {
          this.xData.push(item.key);
          this.yData.push(item.value);
        }
      });
      this.initEcharts();
    },
    initEcharts() {
      // 多列柱状图
      const visitTimeData = {
        legend: {
          orient: "vertical",
          x: "center",
          y: "top",
        },
        xAxis: {
          data: this.xData,
          axisTick: {
            show: false,
            alignWithLabel: true,
          },
          axisLabel: {
            show: true,
            interval: 0,
            // rotate:45,
          },
        },

        dataZoom: [
          {
            type: "inside",
            startValue: 0,
            endValue: 10,
            minValueSpan: 10,
            zoomOnMouseWheel: false, // 关闭滚轮缩放
            moveOnMouseWheel: true, // 开启滚轮平移
            moveOnMouseMove: true, // 鼠标移动能触发数据窗口平移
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

      const timeChart = echarts.init(document.getElementById("timeChart"));
      timeChart.setOption(visitTimeData);

      window.addEventListener("resize", () => {
        timeChart.resize();
      });
    },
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
