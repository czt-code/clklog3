<template>
  <div></div>
</template>

<script>
export default {
  methods: {
    initEvent() {
      // 假设动态数据存储在一个数组中，每个元素代表一天的数据
      let dailyData = [10, 52, 200, 334, 390, 330, 220]; // 动态数据：例如一周的每一天

      // 动态构建 series
      let series = dailyData.map((data, index) => {
        return {
          name: ["Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"][index], // 对应图例项
          type: "bar",
          barWidth: "60%",
          data: Array(7)
            .fill(0)
            .map((_, i) => (i === index ? data : 0)), // 只展示对应日期的柱状图
        };
      });

      let option = {
        legend: {
          show: true,
          data: ["Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"], // 图例项
        },
        tooltip: {
          trigger: "axis",
          axisPointer: {
            type: "shadow",
          },
        },
        grid: {
          left: "3%",
          right: "4%",
          bottom: "3%",
          containLabel: true,
        },
        xAxis: [
          {
            type: "category",
            data: ["Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"], // X轴数据
            axisTick: {
              alignWithLabel: true,
            },
          },
        ],
        yAxis: [
          {
            type: "value",
          },
        ],
        series: series, // 动态生成的 series
      };
    },
    handleFuction() {
      // 动态更新数据
      let newData = [20, 30, 150, 200, 250, 180, 100]; // 新的动态数据
      dailyData = newData; // 更新数据

      // 重新构建 series
      let updatedSeries = dailyData.map((data, index) => {
        return {
          name: ["Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"][index],
          type: "bar",
          barWidth: "60%",
          data: Array(7)
            .fill(0)
            .map((_, i) => (i === index ? data : 0)),
        };
      });

      // 更新 option
      option.series = updatedSeries;
      myChart.setOption(option); // 重新渲染图表
    },
  },
};
</script>

<style></style>
