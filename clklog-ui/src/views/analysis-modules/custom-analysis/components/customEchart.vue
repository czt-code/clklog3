<template>
  <div class="logCon">
    <div v-if="transformedData.length > 0">
      <div style="margin-left: 100px; margin-top: -20px">
        <el-select
          v-model="byValue"
          placeholder="请选择"
          @change="startAnalys()"
        >
          <el-option
            v-for="item in optionList"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          >
          </el-option>
        </el-select>
      </div>
      <div id="dataChart" class="customEchart"></div>
    </div>
    <div v-else style="font-size: 18px; line-height: 438px; text-align: center">
      暂无数据
    </div>
  </div>
</template>

<script>
import { copyObj } from "@/utils/copy";
export default {
  data() {
    return {
      myChart: null,
      dataChart: {
        legend: [],
        echartList: [],
        seriesList: [],
        tooltip: {
          index: null,
          timer: null,
        },
      },
      byValue: 5,
      optionList: [
        {
          value: 5,
          label: "前5项",
        },
        {
          value: 10,
          label: "前10项",
        },
        {
          value: 15,
          label: "前15项",
        },
        {
          value: 20,
          label: "前20项",
        },
        {
          value: 30,
          label: "前30项",
        },
        {
          value: 50,
          label: "前50项",
        },
      ],
      dataList: {},
      transformedData: [],
    };
  },
  mounted() {},
  methods: {
    // 切换触发
    startAnalys() {
      this.$emit("startAnalysiApi");
    },
    initEchartEvent(val) {
      this.dataList = copyObj(val);
      // 渲染前5条数据
      if (this.dataList.rows) {
        this.dataList.rows = this.dataList.rows.slice(0, this.byValue);
      }
      function timestampToDateString(timestamp) {
        const date = new Date(parseInt(timestamp));
        return date.toISOString().split("T")[0];
      }
      this.dataList.rows.forEach((obj) => {
        obj.byValues.forEach((value, index) => {
          if (obj.byFields[index] === "DATETIME") {
            obj.byValues[index] = timestampToDateString(value);
          }
        });
      });
      this.transformedData = [];

      this.dataList.rows.forEach((item) => {
        item.pointList.forEach((point, index) => {
          const name = `${point}，${item.byValues.join("，")}`;
          const lableId = point;
          const smooth = false;
          const dataTyped = 123;
          const type = "line";
          const value = item.values.map((row) => {
            return {
              value: row[index] || 0,
              dataType: item.byFields[index],
            };
          });
          this.transformedData.push({
            dataTyped,
            name,
            smooth,
            type,
            value,
            lableId,
          });
        });
      });

      if (val.rows.length > 0) {
        this.dataChart.seriesList = val.series;
      } else {
        this.dataChart.seriesList = []; //时间
      }
      this.$nextTick(() => {
        if (this.transformedData.length > 0) {
          this.drawEcharts(
            this.dataChart.legend,
            this.dataChart.seriesList,
            this.transformedData
          );
        }
      });
    },
    toggleLegendSelect() {
      const chart = this.myChart;
      const legend = chart.getModel().getComponent("legend");
      const legendData = legend.getData();
      const selected = legendData.selected;
      // 全选或全不选逻辑
      const newSelected = {};
      legendData.each(function (item) {
        newSelected[item.name] = !selected[item.name];
      });
      chart.setOption({
        legend: {
          selected: newSelected,
        },
      });
    },
    drawEcharts(legendData, xAxisData, echartList) {
      echartList = echartList.map((item) => ({
        ...item,
        data: item.value,
      }));
      let _that = this;
      this.myChart = this.$echarts.init(document.getElementById("dataChart"));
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
          enterable: true, // 鼠标是否可进入提示框浮层中
          hideDelay: 200, // 浮层隐藏的延迟
          confine: true,
          backgroundColor: "rgba(255,255,255, 1)",
          formatter: function (params) {
            var htmlStr =
              '<div style="height: auto;max-height: 490px;overflow-y: auto;color:#666;"><p>' +
              "时间：" +
              params[0].name +
              "</p>";
            for (var i = 0; i < params.length; i++) {
              htmlStr +=
                '<p style="color: #666;">' +
                // '<div style="width:100px">' + params[i].marker + "</div>" +
                params[i].marker +
                params[i].seriesName +
                "：" +
                params[i].value +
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
          orient: "vertical", // 垂直排列
          right: 10,
          type: "scroll", // 使用滚动条
          top: 24,
          bottom: 20,
          textStyle: {
            fontSize: 12,
            color: "#666",
          },
        },
        grid: {
          left: "3%",
          right: "20%",
          bottom: "0%",
          containLabel: true,
        },
        xAxis: {
          type: "category",
          boundaryGap: false,
          data: xAxisData,
          axisLabel: {
            interval: 3,
              rotate: "45",
          },
        },
        yAxis: {
          type: "value",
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
    handleSize() {
      this.myChart.resize();
    },
  },
  beforeDestroy() {
    window.removeEventListener("resize", this.handleSize);
    if (this.myChart) {
      this.myChart.dispose();
      this.myChart = null;
    }
  },
};
</script>
<style>
.tooltip {
  max-width: 150px; /* 设置 tooltip 的最大宽度 */
  overflow: auto; /* 开启滚动条 */
}
</style>

<style lang="scss" scoped>
.logCon {
  width: 100%;
  min-height: 438px;
  background-color: #fff;
  .customEchart {
    width: 100%;
    height: 600px;
  }
}
</style>
