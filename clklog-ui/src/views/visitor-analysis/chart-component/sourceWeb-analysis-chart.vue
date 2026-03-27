<template>
  <div>
    <div class="chartsIcon">
      <div class="chartLeft public-hoverItem">
        <div class="trendHead">
          <div class="trafficHead">TOP10来源网站指标展示</div>
          <div class="block">
            <el-select class="custom_select" v-model="pointValue" placeholder="请选择" style="min-width: 280px"
              @change="changeChartValue">
              <el-option v-for="item in options" :key="item.value" :label="item.label" :value="item.value">
              </el-option>
            </el-select>
          </div>
        </div>
        <div id="mychart" :style="myChartStyle"></div>
      </div>
    </div>
  </div>
</template>

<script>
import echarts from "echarts";
export default {
  data() {
    return {
      sourceChartList: [],
      chart: null,
      emptyList: "",
      options: [
        {
          value: "浏览量",
          label: "浏览量",
          sortName: "pv"
        },
        {
          value: "访客数",
          label: "访客数",
          sortName: "uv"
        },
        {
          value: "访问次数",
          label: "访问次数",
          sortName: "visitCount"
        },
        {
          value: "IP数",
          label: "IP数",
          sortName: "ipCount"
        },
        {
          value: "跳出率",
          label: "跳出率",
          sortName: "bounceRate"
        },
      ],
      xData: [], //website
      myChartStyle: { float: "left", width: "100%", height: "400px" },
      pv: [],
      uv: [],
      visitCount: [],
      ipCount: [],
      bounceRate: [],
      time: [],
      headLege: [],
      // pointValue: [ "访客数","访问次数"],
      pointValue: "浏览量",
      disabledSelect: [],
      seriesdata: [],
      cologStyle: this.$store.state.settings.cologStyle,
    };
  },
  mounted() { },
  methods: {
    getSourceChart(val) {
      this.pv = [];
      this.uv = [];
      this.visitCount = [];
      this.ipCount = [];
      this.bounceRate = [];
      this.xData = [];
      // this.sourceChartList = val.detail;
      this.sourceChartList = val;
      this.sourceChartList.map((item) => {
        if (item.sourcesite) {
          let hostName = this.getHost(item.sourcesite);
          this.xData.push(hostName);
        } else {
          this.xData.push(0);
        }
      });
      this.filterData(this.pointValue);
    },
    getHost(url) {
      let host = "";
      let regex = /^\w+\:\/\/([^\/]*).*/;
      let match = url.match(regex);
      if (match) {
        host = match[1];
      } else {
        host = url;
      }
      return host;
    },
    changeChartValue(e) {
      this.pv = [];
      this.uv = [];
      this.visitCount = [];
      this.ipCount = [];
      this.bounceRate = [];
      
      // 找到选中的选项，获取对应的sortName
      const selectedOption = this.options.find(option => option.value === e);
      if (selectedOption) {
        // 调用父组件的排序方法
        this.$emit('sortChange', {
          sortName: selectedOption.sortName,
          sortOrder: 'desc'
        });
      }
      
      this.filterData(this.pointValue);
    },
    filterData(val) {
      const { pv, uv, visitCount, ipCount, bounceRate } = this;
      if (val === "浏览量") {
        this.sourceChartList.map((item) => {
          if (item.pv) {
            return pv.push(item.pv);
          } else {
            pv.push(0);
          }
        });
      } else {
        this.pv = [];
      }
      if (val === "访客数") {
        this.sourceChartList.map((item) => {
          if (item.uv) {
            return uv.push(item.uv);
          } else {
            uv.push(0);
          }
        });
      } else {
        this.uv = [];
      }
      if (val === "IP数") {
        this.sourceChartList.map((item) => {
          if (item.ipCount) {
            return ipCount.push(item.ipCount);
          } else {
            ipCount.push(0);
          }
        });
      } else {
        this.ipCount = [];
      }
      if (val === "访问次数") {
        this.sourceChartList.map((item) => {
          if (item.visitCount) {
            return visitCount.push(item.visitCount);
          } else {
            visitCount.push(0);
          }
        });
      } else {
        this.visitCount = [];
      }

      if (val === "跳出率") {
        this.sourceChartList.map((item) => {
          if (item.bounceRate) {
            return bounceRate.push(item.bounceRate);
          } else {
            bounceRate.push(0);
          }
        });
      } else {
        this.bounceRate = [];
      }
      // #2c7be5,#4c8fe9,#6ba3ed,#8bb6f1,#abcaf5
      let seriesdata = [
        {
          type: "bar",
          data: this.pv,
          barWidth: 20,
          barGap: "100%",
          name: "浏览量",
          label: {
            show: true,
            position: "top",
          },
          itemStyle: {
            color: this.cologStyle.$pv,
          },
        },
        {
          type: "bar",
          data: this.uv,
          barWidth: 20,
          name: "访客数",
          label: {
            show: true,
            position: "top",
          },
          itemStyle: {
            color: this.cologStyle.$uv,
          },
        },
        {
          type: "bar",
          data: this.visitCount,
          barWidth: 20,
          name: "访问次数",
          label: {
            show: true,
            position: "top",
          },
          itemStyle: {
            color: this.cologStyle.$visitCount,
          },
        },
        {
          type: "bar",
          data: this.ipCount,
          barWidth: 20,
          name: "IP数",
          label: {
            show: true,
            position: "top",
          },
          itemStyle: {
            color: this.cologStyle.$ipCount,
          },
        },
        {
          type: "bar",
          data: this.bounceRate,
          barWidth: 20,
          name: "跳出率",
          label: {
            show: true,
            position: "top",
          },
          itemStyle: {
            color: this.cologStyle.$bounceRate,
          },
        },
      ];
      for (let i = 0; i < seriesdata.length; i++) {
        if (this.pointValue !== seriesdata[i].name) {
          seriesdata.splice(i--, 1);
        }
      }
      this.initEcharts(seriesdata);
    },
    initEcharts(val) {
      const sourceChart = {
        tooltip: {
          trigger: "axis",
          showContent: true,
          formatter: function (params) {
            var res = "<div><p>" + params[0].name + "</p></div>";
            for (var i = 0; i < params.length; i++) {
              res +=
                "<p>" + params[i].seriesName + ":" + params[i].value + "</p>";
            }
            return res;
          },
        },
        xAxis: {
          type: "category",
          boundaryGap: true,
          data: this.xData,
          axisLabel: {
            interval: 0, //强制文字产生间隔
            rotate: "30", //旋转角度
          },
          axisLine: {
            onZero: false,

          },
          axisTick: {
            show: false,
            alignWithLabel: true,
          },
        },
        grid: {
          bottom: "22%",
        },
        legend: {
          data: [this.pointValue],
          top: "0%",
        },
        dataZoom: [
          {
            type: "inside",
            startValue: 0,
            endValue: 10,
            zoomOnMouseWheel: false, // 关闭滚轮缩放
            moveOnMouseWheel: true, // 开启滚轮平移
            moveOnMouseMove: true, // 鼠标移动能触发数据窗口平移
          },
        ],
        yAxis: {
        },
        series: val,
      };
      const myChart = echarts.init(document.getElementById("mychart"));
      myChart.setOption(sourceChart, true);
      window.addEventListener("resize", () => {
        myChart.resize();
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
@import "~@/styles/components/custom-select.scss";

.trafficHead {
  font-size: 16px;
  font-weight: 600;
  color: #4d4d4d;
  padding: 15px 13px 18px 0px;
}

img {
  width: 11.44px;
  height: 11.44px;
  margin-left: 12px;
  cursor: pointer;
}

.trendHead {
  display: flex;
  align-items: center;
  position: relative;

  .iconFlag {
    position: absolute;
    right: 13px;
    top: 19px;
    color: #acaaaa;
    font-size: 16px;
    cursor: pointer;
  }
}

.chartsIcon {
  margin: 20px;
  // width: calc(100% -20px);
  box-sizing: border-box;
  min-height: 300px;
  display: flex;
  justify-content: space-between;

  .chartLeft {
    background-color: #fff;
    padding: 15px;
    width: 100%;
    min-height: 400px;

    .point {
      padding-right: 10px;
    }
  }
}
</style>
