<template>
  <div>
    <div class="chartsIcon public-echart-block">
      <div class="chartLeft public-hoverItem">
        <div class="trendHead">
          <div class="public-firstHead" style="padding: 0 13px 0 0">趋势图</div>
          <div class="block" v-show="!dateFlag">
            <el-select class="custom_select" v-model="headLege" multiple placeholder="请选择" style="min-width: 280px"
              @change="changeChartValue">
              <el-option v-for="item in options" :key="item.value" :label="item.label" :value="item.value"
                style="min-width: 280px !important">
                <div style="display: flex; align-items: center">
                  <span class="checkbox__inner">
                    <div class="inner-box"></div>
                  </span>
                  <span style="">{{ item.label }}</span>
                </div>
              </el-option>
            </el-select>
          </div>
          <!-- 单选 -->
          <div class="block" v-show="dateFlag">
            <el-select class="custom_select" v-model="headLegeRadio" placeholder="请选择" style="min-width: 280px"
              @change="changeChartRadio">
              <el-option v-for="item in options" :key="item.value" :label="item.label" :value="item.value"
                style="min-width: 280px !important">
                {{ item.label }}
              </el-option>
            </el-select>
          </div>
        </div>
        <div v-if="!dateFlag" id="indicator" style="height: 400px; width: 97%"></div>
        <div v-if="dateFlag" id="radioEchart" style="height: 400px;width: 97%"></div>
      </div>
    </div>
  </div>
</template>

<script>
import echarts from "echarts";
import resize from "@/components/Charts/mixins/resize";
import Chart from "@/components/Charts/LineMarker";
import pieChart from "@/components/Charts/pieMarker.vue";
import { copyObj } from "@/utils/copy";
export default {
  name: "TrendChart",
  components: { Chart, pieChart },
  mixins: [resize],
  props: ["flowTrendListed"],
  data() {
    return {
      firstDateRadio: [],
      secondDateRadio: [],
      dateTimeX: [],
      headLegeRadio: "pv",
      disabledSelect: [],
      timeTypeValue: "day",
      chart: null,
      pointValue: ["pv", "visitCount"],
      options: [
        {
          value: "pv",
          label: "浏览量",
        },
        {
          value: "uv",
          label: "访客数",
        },
        {
          value: "visitCount",
          label: "访问次数",
        },
        {
          value: "ipCount",
          label: "IP数",
        },
        {
          value: "bounceRate",
          label: "跳出率",
        },
      ],
      pv: [],
      uv: [],
      visitCount: [],
      ipCount: [],
      bounceRate: [],
      time: [],
      headLege: ["pv", "visitCount"],
      headLeges: [],
      flowTrendList: [],
      cologStyle: this.$store.state.settings.cologStyle,
      dateFlag: null, //日期区别
      countLineChart: null,
      allRadioList: [],
      dateName: "",
      dateNameTwo: "",
      endValue: 24,
      timeFlag: "",
      pointered: "浏览量",
    };
  },
  watch: {
    flowTrendList(val) {
      if (val && val.length > 0) {
        this.checkSearchValue(this.pointValue);
      } else {
        this.checkSearchValue([]);
      }
    },
  },
  mounted() {
    let headName = [];
    for (let i = 0; i <= this.pointValue.length; i++) {
      this.options.find((item) => {
        if (item.value == this.pointValue[i]) {
          headName.push(item.label);
        }
      });
    }
    this.headLeges = headName;
    this.initChart();
  },
  beforeDestroy() {
    if (!this.chart) {
      return;
    }
    this.chart.dispose();
    this.chart = null;
  },
  methods: {
    // echarts radio 单选
    changeChartRadio(val) {
      let pointer;
      this.options.map((item) => {
        if (this.headLegeRadio == item.value) {
          pointer = item.label;
          this.pointered = item.label;
        }
      });
      this.dateName = this.allRadioList[0].dateTime + " ";
      this.dateNameTwo = this.allRadioList[1].dateTime + " ";
      if (this.dateFlag) {
        this.firstDateRadio = [];
        this.secondDateRadio = [];
        this.allRadioList[0].map((item) => {
          this.firstDateRadio.push(item[val]);
        });
        this.allRadioList[1].map((item) => {
          this.secondDateRadio.push(item[val]);
        });
        this.countLineEcharts();
      }
    },
    // 传递数据内容
    apiDetailList(val, dateFlag, commonParams) {
      this.timeFlag = commonParams.timeType;
      this.allRadioList = val;
      this.dateFlag = dateFlag;
      if (dateFlag) {
        let pointer;
        this.options.map((item) => {
          if (this.headLegeRadio == item.value) {
            pointer = item.label;
            this.pointered = item.label;
          }
        });
        this.dateName = val[0].dateTime + " ";
        this.dateNameTwo = val[1].dateTime + " ";
        if (this.chart) {
          this.chart.dispose();
          this.chart = null;
        }
        this.firstDateRadio = [];
        this.secondDateRadio = [];
        this.dateTimeX = [];
        if (val[0].length > val[1].length) {
          val[1].push({
            statTime: 0,
            pv: 0,
            uv: 0,
            visitCount: 0,
            ipCount: 0,
            bounceRate: 0,
          });
        } else if (val[0].length < val[1].length) {
          val[0].push({
            statTime: 0,
            pv: 0,
            uv: 0,
            visitCount: 0,
            ipCount: 0,
            bounceRate: 0,
          });
        }
        val[0].map((item) => {
          if (item[this.headLegeRadio]) {
            this.firstDateRadio.push(item[this.headLegeRadio]);
          } else {
            this.firstDateRadio.push(0);
          }
        });
        val[1].map((item) => {
          if (item[this.headLegeRadio]) {
            this.secondDateRadio.push(item[this.headLegeRadio]);
          } else {
            this.secondDateRadio.push(0);
          }
        });

        for (let i = 0; i < val[1].length; i++) {
          for (let j = 0; j < val[0].length; j++) {
            if (i == j) {
              if (val[0][i] && val[0][i].statTime) {
                if (commonParams.timeType != "hour") {
                  this.dateTimeX.push(
                    val[0][i].statTime + "与" + val[1][i].statTime
                  );
                } else {
                  if (val[0][i].statTime) {
                    this.dateTimeX.push(val[0][i].statTime);
                  } else {
                    this.dateTimeX.push(0);
                  }
                }
              }
            }
          }
        }
        this.$nextTick(() => {
          this.countLineEcharts();
        });
      } else {
        let toDateTime = this.$options.filters.formatDateToday();
        if (
          commonParams.timeType == "hour" &&
          commonParams.endTime == commonParams.startTime &&
          commonParams.startTime == toDateTime
        ) {
          let currentHout = this.$options.filters.getCurrentHour();
          let newArray = copyObj(val);
          // const index = newArray.findIndex(
          //   (item) => item.statTime == currentHout
          // );
          // this.flowTrendList = index !== -1 ? newArray.slice(0,index + 1) : [];
          this.flowTrendList = val;
        } else {
          this.flowTrendList = val;
        }

        if (this.countLineChart) {
          this.countLineChart.dispose();
          this.countLineChart = null;
        }
      }
    },
    // 单选事件
    countLineEcharts() {
      this.countLineChart = echarts.init(
        document.getElementById("radioEchart")
      );
      this.countLineChart.clear();
      let _this = this;
      let option = {
        tooltip: {
          trigger: "axis",
          showContent: true,
          formatter: function (params) {
            var res = "";
            if (_this.timeFlag == "hour") {
              res =
                "<div style='display:flex;justify-content: space-between;padding:7px'>" +
                "<div style=''>" +
                params[0].name +
                "</div>" +
                "<div style=''>" +
                _this.pointered +
                "</div>" +
                "</div>";
              for (var i = 0; i < params.length; i++) {
                res +=
                  "<div style='display:flex;padding:5px 7px;'>" +
                  params[i].seriesName +
                  "<div style='min-width:100px;text-align:right;margin-right:20px'>" +
                  params[i].data +
                  "</div>" +
                  "</div>";
              }
              return res;
            } else {
              res =
                "<div style='display:flex;justify-content: space-between;padding:7px'>" +
                "<div style=''>" +
                "时间" +
                "</div>" +
                "<div style=''>" +
                _this.pointered +
                "</div>" +
                "</div>";
              let result = [0, 0];
              if (params[0].name) {
                result = params[0].name.split("与");
              }

              for (var i = 0; i < params.length; i++) {
                if (i == 0) {
                  params[i].newTime = result[0];
                } else if (i == 1) {
                  params[i].newTime = result[1];
                }
                res +=
                  "<div style='padding:5px 0;'>" +
                  "<div style='display:flex;justify-content: space-between;margin-left:8px;'>" +
                  params[i].newTime +
                  "<div style='min-width:100px;text-align:right;margin-right:20px'>" +
                  params[i].data +
                  "</div>" +
                  "</div>";

                ("</div>");
              }

              return res;
            }
          },
        },
        legend: {
          // orient: "vertical",
          x: "center",
          y: "top",
        },
        grid: {
          top: "15%",
          left: "2%",
          right: "2%",
          bottom: "2%",
          containLabel: true,
        },
        dataZoom: [
          {
            type: "inside",
            startValue: 0,
            endValue: 30,
            minValueSpan: 10,
            zoomOnMouseWheel: false,
            moveOnMouseWheel: true,
            moveOnMouseMove: true,
          },
        ],
        xAxis: {
          type: "category",
          data: this.dateTimeX,
          axisTick: {
            show: true,
          },

          axisLabel: {
            formatter: function (value) {
              if (value) {
                return value.length > 10 ? value.slice(0, 20) + "..." : value;
              }
            },
            show: true,
            interval: 1,
            rotate: "45",
            textStyle: {
              fontSize: 12, // 可选：设置字体大小
            },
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
            data: this.firstDateRadio,
            type: "line",
            name: this.dateName,
            color: "#2c7be5",
          },
          {
            data: this.secondDateRadio,
            type: "line",
            name: this.dateNameTwo,
            color: "#FFDE84",
          },
        ],
      };
      this.countLineChart.setOption(option);
      window.addEventListener("resize", () => {
        this.countLineChart && this.countLineChart.resize();
      });
    },
    initChart() {

      this.chart = echarts.init(document.getElementById("indicator"));
      this.chart.clear();
      this.chart.setOption({
        backgroundColor: "#fff",
        tooltip: {
          trigger: "axis",
          axisPointer: {
            lineStyle: {
              color: "#C0CADB",
              width: 3,
            },
          },
        },
        legend: {
          // orient: "vertical",
          x: "center",
          y: "top",
          data: this.headLeges,
          textStyle: {
            fontSize: 12,
            color: "black",
          },
        },
        dataZoom: [
          {
            type: "inside",
            startValue: 0,
            endValue: 30,
            minValueSpan: 10,
            zoomOnMouseWheel: false, // 关闭滚轮缩放
            moveOnMouseWheel: true, // 开启滚轮平移
            moveOnMouseMove: true, // 鼠标移动能触发数据窗口平移
          },
        ],
        grid: {
          top: "15%",
          left: "2%",
          right: "2%",
          bottom: "2%",
          containLabel: true,
        },
        xAxis: [
          {
            type: "category",
            boundaryGap: false,
            data: this.time,
            nameTextStyle: {
              fontWeight: 600,
              fontSize: 18,
            },
            axisTick: {
              show: false,
            },
            axisLabel: {
              formatter: function (value) {
                if (value) {
                  return value.length > 10 ? value.slice(0, 20) + "..." : value;
                }
              },
              show: true,
              interval: 1,
              rotate: "45",
              textStyle: {
                fontSize: 12, // 可选：设置字体大小
              },
            },
          },
        ],
        yAxis: [
          {
            type: "value",
            nameTextStyle: {
              fontWeight: 600,
              fontSize: 18,
            },
            axisTick: {
              show: false,
            },
          },
        ],
        series: [
          {
            name: "浏览量",
            type: "line",
            itemStyle: {
              normal: {
                color: this.cologStyle.$pv,
              },
            },
            lineStyle: {
              width: 3,
            },
            data: this.pv,
          },
          {
            name: "访客数",
            type: "line",
            itemStyle: {
              normal: {
                color: this.cologStyle.$uv,
              },
            },
            lineStyle: {
              width: 3,
            },
            data: this.uv,
          },
          {
            name: "访问次数",
            type: "line",
            itemStyle: {
              normal: {

                color: this.cologStyle.$visitCount,

              },
            },
            lineStyle: {
              width: 3,
            },
            data: this.visitCount,
          },
          {
            name: "IP数",
            type: "line",
            itemStyle: {
              normal: {
                color: this.cologStyle.$ipCount,
              },
            },
            lineStyle: {
              width: 3,
            },
            data: this.ipCount,
          },
          {
            name: "跳出率",
            type: "line",
            itemStyle: {
              normal: {
                color: this.cologStyle.$bounceRate,
              },
            },
            lineStyle: {
              width: 3,
            },
            data: this.bounceRate,
          },
        ],
      });
    },
    changeChartValue(val) {
      let headName = [];
      let headId = [];
      for (let i = 0; i <= val.length; i++) {
        this.options.find((item) => {
          if (item.value == val[i]) {
            headName.push(item.label);
            headId.push(item.value);
          }
        });
      }
      this.headLeges = headName;
      this.pointValue = headId;
      this.checkSearchValue(headId);
    },
    checkSearchValue(val) {
      this.time = [];
      this.pv = [];
      this.uv = [];
      this.visitCount = [];
      this.ipCount = [];
      this.bounceRate = [];
      const { time, pv, uv, visitCount, ipCount, bounceRate } = this;
      this.flowTrendList.map((item) => {
        if (item.statTime) {
          // item.statTime = item.statTime.replace(/2023-/g, "");
          if (item.statTime.length <= 2) {
            item.statTime = item.statTime + "时";
          }
          return time.push(item.statTime);
        } else {
          time.push(0);
        }
      });
      if (val.includes("pv")) {
        this.flowTrendList.map((item) => {
          if (item.pv) {
            return pv.push(item.pv);
          } else {
            pv.push(0);
          }
        });
      } else {
        this.pv = [];
      }
      if (val.includes("uv")) {
        this.flowTrendList.map((item) => {
          if (item.uv) {
            return uv.push(item.uv);
          } else {
            uv.push(0);
          }
        });
      } else {
        this.uv = [];
      }
      if (val.includes("ipCount")) {
        this.flowTrendList.map((item) => {
          if (item.ipCount) {
            return ipCount.push(item.ipCount);
          } else {
            ipCount.push(0);
          }
        });
      } else {
        this.ipCount = [];
      }
      if (val.includes("visitCount")) {
        this.flowTrendList.map((item) => {
          if (item.visitCount) {
            return visitCount.push(item.visitCount);
          } else {
            visitCount.push(0);
          }
        });
      } else {
        this.visitCount = [];
      }

      if (val.includes("bounceRate")) {
        this.flowTrendList.map((item) => {
          if (item.bounceRate) {
            return bounceRate.push(item.bounceRate);
          } else {
            bounceRate.push(0);
          }
        });
      } else {
        this.bounceRate = [];
      }
      this.$nextTick(() => {
        this.initChart();
      });
    },
  },
};
</script>
<style lang="scss" scoped>
@import "~@/styles/components/custom-select.scss";

::v-deep {
  @import "~@/styles/components/el-checkbox.scss";
}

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
  // margin:20px 0;
  // width: calc(100% -20px);
  // min-height: 300px;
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
