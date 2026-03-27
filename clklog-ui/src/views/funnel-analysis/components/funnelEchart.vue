<template>
  <div>
    <div id="dataChart" class="customEchart"></div>
  </div>
</template>
<script>
import { copyObj } from "@/utils/copy";
export default {
  name: "funnelEchart",
  mounted() { },
  data() {
    return {
      startSize: 0,
      endSize: 10,
      stepPoint: 0, //默认总体
      resDataList: {},
      myChart: null,
      guideLine: [],
      dataList: {},
      processedData: [],
      dataChart: {
        legend: [],
        echartList: [],
        dateList: [],
        tooltip: {
          index: null,
          timer: null,
        },
      },
      groupsListShow: 0,
      measurementType:'UV'
    };
  },
  methods: {
    guideLineEvent(guideLine, stepPoint) {
      this.stepPoint = stepPoint;
      this.guideLine = guideLine;
      // Remove any existing guide line series
      this.transformedData = this.transformedData.filter(
        (item) => !item.markLine
      );

      if (this.guideLine.includes("line")) {
        let yAxisValue = 0.5; // Default value

        const maxValues = this.transformedData
          .map((series) => {
            if (series.value && series.value.length > 0) {
              return Math.max(...series.value);
            }
            return -Infinity;
          })
          .filter((val) => val !== -Infinity);

        if (maxValues.length > 0) {
          const sum = maxValues.reduce((a, b) => a + b, 0);
          yAxisValue = sum / maxValues.length;
        }
        const lineMark = {
          type: "line",
          stack: "all",
          symbolSize: 16,
          markLine: {
            data: [{ name: "start", yAxis: yAxisValue }],
            label: {
              distance: [20, 8],
            },
          },
        };
        this.transformedData.push(lineMark);
      }
      // Redraw the chart
      this.drawEcharts(
        this.dataChart.legend,
        this.dataChart.dateList,
        this.transformedData
      );
    },
    //响应res
    echartResEvent(res, stepPoint, groupsListShow,measurementType) {

      this.measurementType = measurementType; // 人数/次数
      this.groupsListShow = copyObj(groupsListShow); // 接口维度限制的条数
      this.stepPoint = stepPoint; // 图表步骤第几步转换
      this.resDataList = copyObj(res);
      this.updateFunnelChartBySlice();
    },
    // 新增：根据sliceLength和dateList筛选rows，动态渲染echarts
    updateFunnelChartBySlice() {
      if (!this.resDataList || !this.resDataList.byValuesList || !this.resDataList.dateList || !this.resDataList.rows) return;
      // 根据 this.sliceLength（如 ['中国,上海', ...]）与 byValuesList 匹配，保证顺序和内容一致
      const showByValuesList = this.groupsListShow.map(val => {
        // val 可能是 '中国,上海' 这种字符串
        // 在 byValuesList 里找到与之 join(',') 后相等的 byValues
        return this.resDataList.byValuesList.find(arr => arr.join(',') === val);
      }).filter(Boolean); // 过滤掉没找到的
      // 一.日期
      const dateList = (this.resDataList.dateList || []).slice(1); // 去掉$ALL
      // 二. 处理数据值
      const rows = this.resDataList.rows;
      const stepPoint = this.stepPoint; // 0 for overall, 1-based for steps
      const seriesData = showByValuesList.map((byValues) => {
        const legendName = byValues.join(',') === 'null,null' ? '总体' : byValues.join(',');
        const conversionRateValues = [];
        const convertedUserValues = [];
        dateList.forEach((date) => {
          const row = rows.find(
            (r) =>
              r.dimDate === date &&
              r.byValues.length === byValues.length &&
              r.byValues.every((v, i) => v === byValues[i])
          );
          let conversionRate = 0;
          let convertedUser = 0;


          if (row) {
            if (stepPoint == 'all') {
              // 总体转换
              conversionRate = row.conversionRate ?? 0;
              convertedUser = row.convertedUser ?? 0;
            } else if (row.steps && row.steps[stepPoint]) {
              // 各步骤转换 (stepPoint is 1-based, so index is stepPoint - 1)
              const stepData = row.steps[stepPoint];
              conversionRate = stepData.conversionRate ?? 0;
              convertedUser = stepData.convertedUser ?? 0;
            }
          }
          conversionRateValues.push(conversionRate);
          convertedUserValues.push(convertedUser);
        });
        return {
          name: legendName,
          type: 'line',
          smooth: false,
          value: conversionRateValues,
          convertedUser: convertedUserValues,
          lableId: legendName,
        };
      });
      this.transformedData = seriesData;
      this.dataChart.legend = seriesData.map(item => item.name);
      this.dataChart.dateList = dateList;


      this.$nextTick(() => {
        this.drawEcharts(
          this.dataChart.legend,
          this.dataChart.dateList,
          this.transformedData
        );
      });
    },
    drawEcharts(legendData, dateList, echartList) {
      echartList = echartList.map((item) => ({
        ...item,
        data: item.value,
      }));
      // console.log(echartList, "过滤后的图表");


      this.myChart = this.$echarts.init(document.getElementById("dataChart"));
      let _that = this;
      let measurementType = _that.measurementType == 'UV' ? '人数' : '次数'
      let option = {
        color: [
          "#2c7be5",
          "#80bdef",
          "#c4ebad",
          "#85dec8",
          "#fff2ce",
          "#ffde84",
          "#003366",
          "#006699",
          "#4cabce",
          "#e5323e",
          "#9AFF9A",
          "#7B68EE",
          "#87CEFA",
          "#E0FFFF",
          "#2E8B57",
          "#FFFFE0",
          "#E9967A",
        ],
        tooltip: {
          trigger: "axis",
          axisPointer: {
            type: "shadow", // 默认为直线，可选为：'line' | 'shadow'
          },
          showAssistTooltip: true,
          enterable: true, // 鼠标是否可进入提示框浮层中
          hideDelay: 200, // 浮层隐藏的延迟
          confine: true,
          backgroundColor: "rgba(255,255,255, 1)",
          formatter: function (params) {
            var htmlStr =
              '<div style="height: auto;max-height: 490px;overflow-y: auto;overflow-x:auto;max-width:500px;color:#666;"><p>' +
              "时间：" +
              params[0].name +
              "</p>";
            for (var i = 0; i < params.length; i++) {
              // 获取 convertedUser
              var convertedUser = '';
              if (params[i].dataIndex !== undefined && params[i].seriesIndex !== undefined && params[i].seriesIndex < echartList.length) {
                var series = echartList[params[i].seriesIndex];
                if (series.convertedUser && Array.isArray(series.convertedUser)) {
                  convertedUser = series.convertedUser[params[i].dataIndex];
                }
              }
              htmlStr +=
                '<p style="color: #666;">' +
                  params[i].marker +
                  (_that.filterLableLength(params[i].seriesName) === '$ALL' ? "总体" : _that.filterLableLength(params[i].seriesName)) +
                  "：" +
                  '（转换率：' + params[i].value + "%" + '）' +
                  (convertedUser !== '' ? '（' + measurementType + '：' + convertedUser + '）' : '') +
                "</p>";
            }
            htmlStr += "</div>";
            return htmlStr;
          },
          extraCssText: "box-shadow: 0 0 3px rgba(150,150,150, 0.7);",
          textStyle: {
            fontSize: 12,
            color: "#fff",
          },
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
        legend: {
          // orient: "vertical", // 垂直排列
          // right: 10,
          type: "scroll", // 使用滚动条
          // top: 24,
          x: "center",
          y: "bottom",
          textStyle: {
            fontSize: 12,
            color: "#666",
          },
        },
        grid: {
          left: "5%",
          right: "5%",
          bottom: "13%",
          containLabel: true,
        },
        xAxis: {
          type: "category",
          boundaryGap: false,
          data: dateList,
          axisLabel: {
            interval: 3,
              rotate: "45",
          },
        },
        yAxis: {
          type: "value",
          axisLabel: {
            formatter: "{value}%", // 设置 Y 轴标签的格式为百分比
          },
        },
        itemStyle: {
          normal: {
            color: (item) => {
              return COLORS[item.dataIndex % COLORS.length];
            },
          },
        },
        series: echartList,
      };
      this.myChart.setOption(option, true);
      window.addEventListener("resize", this.handleSize);
    },
    filterLableLength(val) {
      // if (val.length > 15) {
      //   return val.substring(0, 15) + "...";
      // } else {
      //   return val;
      // }
      return val;
    },

    handleSize() {
      this.myChart.resize();
    },
  },
};
</script>

<style lang="scss" scoped>
.customEchart {
  width: 100%;
  height: 500px;
}
</style>
