<template>
  <div class="wrapItem">
    <FilterBar
      :ByCalendar="false"
      :ByTime="false"
      ByActive
      ByTimeSlot
      ByArea
      ByDimension
      :ByVisitor="false"
      :ByDownLoad="false"
      @setFilterBarParams="setFilterBarParams"
    ></FilterBar>
    <div class="public-block">
      <div class="blockDiv setSpace">
        <div
          v-loading="loadingRefresh"
          class="blockLeft public-hoverItem block-main"
        >
          <div class="block-head">
            <div v-show="dimension == 'out'" class="block-title">流失趋势</div>
            <div v-show="dimension == 'save'" class="block-title">留存趋势</div>
          </div>
          <div
            id="trendChart"
            ref="trendChart"
            style="width: 100%; height: 550px"
          ></div>
        </div>

        <div
          v-loading="loadingRefresh"
          class="blockRight public-hoverItem block-main"
        >
          <div class="block-head">
            <div v-show="dimension == 'out'" class="block-title">流失变化</div>
            <div v-show="dimension == 'save'" class="block-title">留存变化</div>
            <div class="block-head-icon"></div>
          </div>
          <div
            id="dataChart"
            ref="dataChart"
            style="width: 100%; height: 550px"
          ></div>
        </div>
      </div>

      <div
        v-loading="loadingRefresh"
        class="statistics setSpace public-hoverItem block-main"
      >
        <div class="block-head">
          <div v-show="dimension == 'out'" class="block-title">流失分析图</div>
          <div v-show="dimension == 'save'" class="block-title">留存分析图</div>
          <div class="block-head-icon"></div>
        </div>
        <div style="width: 100%">
          <el-table
            :data="outSaveTableList"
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
              prop="rawStatTime"
              :show-overflow-tooltip="true"
              fixed
              width="200"
              label="日期"
            >
            </el-table-column>

            <el-table-column
              fixed
              prop="rawUvCount"
              label="用户数"
              width="100"
              :show-overflow-tooltip="true"
            />
            <el-table-column
              width="180"
              v-for="(item, index) in tableLabel"
              :key="index"
              :label="item.label"
              style="cursor: pointer; height: 60px"
            >
              <template slot-scope="scope">
                <div v-show="dimension == 'out'">
                  <div
                    v-if="
                      (scope.row.rows &&
                        scope.row.rows[index] &&
                        scope.row.rows[index] &&
                        scope.row.rows[index].churnCount) ||
                      scope.row.rows[index].churnCount == 0
                    "
                    :style="{
                      backgroundColor: `rgba(102,148,227,${scope.row.rows[index].churnRate})`,
                      padding: '5px 0',
                    }"
                  >
                    <div>{{ scope.row.rows[index].statTime }}</div>
                    <div>
                      {{ scope.row.rows[index].churnRate | percenTableNull }}
                    </div>
                    <div style="margin-top: 3px">
                      {{
                        scope.row.rows[index].churnCount
                          ? "(" + scope.row.rows[index].churnCount + ")"
                          : 0
                      }}
                    </div>
                  </div>
                </div>
                <!-- &&
                      scope.row.rows[index].remainCount -->
                <div v-show="dimension == 'save'">
                  <div
                    v-if="
                      (scope.row.rows &&
                        scope.row.rows[index] &&
                        scope.row.rows[index].remainCount) ||
                      scope.row.rows[index].remainCount == 0
                    "
                    :style="{
                      backgroundColor: `rgba(102,148,227, ${scope.row.rows[index].remainRate})`,
                      padding: '5px 0',
                    }"
                  >
                    <div>{{ scope.row.rows[index].statTime }}</div>
                    <div>
                      {{ scope.row.rows[index].remainRate | percenTableNull }}
                    </div>
                    <div style="margin-top: 3px">
                      {{
                        scope.row.rows[index].remainCount
                          ? "(" + scope.row.rows[index].remainCount + ")"
                          : 0
                      }}
                    </div>
                  </div>
                </div>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
      <div class="explain public-hoverItem block-main">
        <div class="block-head">
          <div class="block-title">名词解释</div>
          <div class="block-head-icon"></div>
        </div>
        <!-- 流失 -->
        <div
          v-show="dimension == 'out'"
          style="width: 100%"
          class="customTable"
        >
          <div class="customTable" style="width: 100%">
            <table
              border="1"
              width="100%"
              cellpadding="0"
              cellspacing="0"
              align="center"
            >
              <tr>
                <td style="width: 20%">流失用户</td>
                <td colspan="2">
                  选定时间范围开始日期前一日/周/月访问过但在选定时间范围内连续N日/周/月都没有访问过的用户
                </td>
              </tr>
              <tr>
                <td style="width: 20%" rowspan="3">流失率</td>
                <td>按日返回</td>
                <td>
                  返回选定范围内每一日的流失数据，以选定时间范围开始前一日的用户数为基准，计算之后的第一日、第
                  二日、第三日至第N日的流失率
                </td>
              </tr>
              <tr>
                <td style="width: 15%; background-color: #fff">按周返回</td>
                <td>
                  返回选定范围内每一周的流失数据，以选定时间范围开始前一周的用户数为基准，计算之后的第一周、第
                  二周、第三周至第N周的流失率
                </td>
              </tr>
              <tr>
                <td style="width: 15%; background-color: #fff">按月返回</td>
                <td>
                  返回选定范围内每个月的流失数据，以选定时间范围开始前一月的用户数为基准，计算之后的第一月、第
                  二月、第三月至第N月的流失率
                </td>
              </tr>
            </table>
          </div>
        </div>
        <!-- 留存解释 -->
        <div
          v-show="dimension == 'save'"
          class="customTable"
          style="width: 100%"
        >
          <table
            border="1"
            width="100%"
            cellpadding="0"
            cellspacing="0"
            align="center"
          >
            <tr>
              <td style="width: 20%">留存用户</td>
              <td colspan="2">
                选定时间范围开始日期前一日/周/月访问过且在选定时间范围内任意一日/周/月也有访问过的用户
              </td>
            </tr>
            <tr>
              <td style="width: 20%" rowspan="3">留存率</td>
              <td>按日返回</td>
              <td>
                返回选定范围内每一日的留存数据，以选定时间范围开始前一日的用户数为基准，计算之后的第一日、第
                二日、第三日至第N日的留存率
              </td>
            </tr>
            <tr>
              <td style="width: 15%; background-color: #fff">按周返回</td>
              <td>
                返回选定范围内每一周的留存数据，以选定时间范围开始前一周的用户数为基准，计算之后的第一周、第
                二周、第三周至第N周的留存率
              </td>
            </tr>
            <tr>
              <td style="width: 15%; background-color: #fff">按月返回</td>
              <td>
                返回选定范围内每个月的留存数据，以选定时间范围开始前一月的用户数为基准，计算之后的第一月、第
                二月、第三月至第N月的留存率
              </td>
            </tr>
          </table>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import echarts from "echarts";
import {
  getVisitorChunrAndRemainTrendApi,
  getVisitorRemainTrendApi,
  getVisitorChurnTrendApi,
} from "@/api/trackingapi/visitor";
import { FilterBar } from "@/layout/components";
import { copyObj } from "@/utils/copy";

import { percentage } from "@/utils/percent";
import { timestampToTime } from "@/utils/timestampToTime";
export default {
  components: {
    FilterBar,
  },
  data() {
    return {
      loadingRefresh: false,
      dimension: "save",
      dynamicOpacity: 0.7,
      dataChart: {
        legend: [],
        seriesData: [],
        roundsData: [],
        tooltip: {
          index: null,
          timer: null,
        },
      },
      dataChart2: {
        legend: [],
        seriesData: [],
        roundsData: [],
        tooltip: {
          index: null,
          timer: null,
        },
      },
      outEchartsLine: null,
      countLineChart: null,
      trendChartLine: null,
      filterBarParams: {},
      originData: null,
      pageNum: 1,
      pageSize: 10,
      sortName: null,
      sortOrder: null,
      outSaveTableList: [],
      tableLabel: [
        {
          label: "次日",
        },
        {
          label: "第2日",
        },
        {
          label: "第3日",
        },
        {
          label: "第4日",
        },
      ],
      startTime: [],
      resultList: [],
      teamDiff: 0,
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
    commonParams(val) {
      this.outAndSaveTableEvent();
    },
  },
  methods: {
    outAndSaveTableEvent() {
      this.loadingRefresh = true;
      let params = copyObj(this.commonParams);
      // this.diffTimeEvent();
      this.dimension = this.commonParams.dimensionValue;
      delete params.dimensionValue;
      if (this.dimension == "out") {
        // 流失
        getVisitorChurnTrendApi(params)
          .then((res) => {
            if (res.code == 200) {
              this.loadingRefresh = false;
              let labelName = [];
              this.outSaveTableList = [];
              this.outSaveTableList = copyObj(res.data);
              this.outSaveTableList.map((item, index) => {
                let a = this.initLabelEvent(index);
                labelName.push(a);
              });
              this.tableLabel = labelName;
              this.getChartsData(this.outSaveTableList);
            }
          })
          .catch(() => {
            this.loadingRefresh = false;
          });
      } else {
        // 留存
        getVisitorRemainTrendApi(params)
          .then((res) => {
            if (res.code == 200) {
              this.loadingRefresh = false;
              let labelName = [];
              this.outSaveTableList = [];
              this.outSaveTableList = copyObj(res.data);
              this.outSaveTableList.map((item, index) => {
                let a = this.initLabelEvent(index);
                labelName.push(a);
              });
              this.tableLabel = labelName;
              this.getChartsData(this.outSaveTableList);
            }
          })
          .catch(() => {
            this.loadingRefresh = false;
          });
      }
    },
    diffTimeEvent() {
      let endTime = new Date(this.commonParams.endTime).getTime();
      let startTime = new Date(this.commonParams.startTime).getTime();
      this.teamDiff = endTime - startTime;
    },

    initLabelEvent(index) {
      let a;
      if (this.commonParams.timeType == "day") {
        a =
          index == 0 ? { label: "次日" } : { label: "第" + (index + 1) + "日" };
      } else if (this.commonParams.timeType == "week") {
        a =
          index == 0 ? { label: "次周" } : { label: "第" + (index + 1) + "周" };
      } else {
        a =
          index == 0 ? { label: "次月" } : { label: "第" + (index + 1) + "月" };
      }
      return a;
    },
    emptyObjEvent(data) {
      const targetLength = data[0].rows.length;
      data.forEach((item) => {
        const currentLength = item.rows.length;
        const diff = targetLength - currentLength;
        if (diff > 0) {
          for (let i = 0; i < diff; i++) {
            item.rows.push({});
          }
        }
      });
    },

    getChartsData(data) {
      this.startTime = [];
      this.emptyObjEvent(data);

      for (let i = 0; i < data.length; i++) {
        for (let j = 0; j < data[i].rows.length; j++) {
          if (this.commonParams.timeType == "day") {
            data[i].rows[j].headLead = j == 0 ? "次日" : "第" + (1 + j) + "日";
          } else if (this.commonParams.timeType == "week") {
            data[i].rows[j].headLead = j == 0 ? "次周" : "第" + (1 + j) + "周";
          } else {
            data[i].rows[j].headLead = j == 0 ? "次月" : "第" + (1 + j) + "月";
          }

          if (!data[i].newArray) {
            data[i].newArray = [];
            data[i].changeRate = [];
          }
          if (this.dimension == "out") {
            if (this.commonParams.timeType == "day") {
              data[i].newArray.push({
                [j == 0 ? "次日" : "第" + (j + 1) + "日"]: this.formatterEvent(
                  data[i].rows[j].churnRate
                ),
              });
            } else if (this.commonParams.timeType == "week") {
              data[i].newArray.push({
                [j == 0 ? "次周" : "第" + (j + 1) + "周"]: this.formatterEvent(
                  data[i].rows[j].churnRate
                ),
              });
            } else {
              data[i].newArray.push({
                [j == 0 ? "次月" : "第" + (j + 1) + "月"]: this.formatterEvent(
                  data[i].rows[j].churnRate
                ),
              });
            }

            data[i].changeRate.push({
              [data[i].rawStatTime]: this.formatterEvent(
                data[i].rows[j].churnRate
              ),
            });
          } else {
            if (this.commonParams.timeType == "day") {
              data[i].newArray.push({
                [j == 0 ? "次日" : "第" + (j + 1) + "日"]: this.formatterEvent(
                  data[i].rows[j].remainRate
                ),
              });
            } else if (this.commonParams.timeType == "week") {
              data[i].newArray.push({
                [j == 0 ? "次周" : "第" + (j + 1) + "周"]: this.formatterEvent(
                  data[i].rows[j].remainRate
                ),
              });
            } else {
              data[i].newArray.push({
                [j == 0 ? "次月" : "第" + (j + 1) + "月"]: this.formatterEvent(
                  data[i].rows[j].remainRate
                ),
              });
            }
            data[i].changeRate.push({
              [data[i].rawStatTime]: this.formatterEvent(
                data[i].rows[j].remainRate
              ),
            });
          }
        }
        this.startTime.push(data[i].rawStatTime);
      }

      let XtoDay = data[0].rows.map((item) => item.headLead);
      // 变化趋势
      let abc = data.map((item) => item.newArray);

      // 过滤为0的值
      // abc = abc.map((subArray) =>
      //   subArray.filter((obj) => Object.values(obj)[0] !== 0)
      // );

      // 变化率
      let changeRate = data.map((item) => item.changeRate);
      // changeRate = changeRate.map((subArray) =>
      //   subArray.filter((obj) => Object.values(obj)[0] !== 0)
      // );
      this.changeRateEvent(changeRate, XtoDay);
      // ----end-----
      const organizedData = {};
      abc.forEach((dayData) => {
        dayData.forEach((entry) => {
          const key = Object.keys(entry)[0];
          const value = entry[key];

          if (!organizedData[key]) {
            organizedData[key] = [];
          }

          organizedData[key].push(value);
        });
      });

      this.resultList = [];
      this.resultList = Object.keys(organizedData).map((key) => ({
        name: key,
        data: organizedData[key],
      }));
      let res = {
        // data: [
        //   {
        //     name: "第1日",
        //     data: [120, 132, 101, 134, 90, 230, 210],
        //   },
        //   {
        //     name: "第2日",
        //     data: [220, 182, 191, 234, 290, 330, 310],
        //   },
        //   {
        //     name: "第3日",
        //     data: [150, 232, 201, 154, 190, 330, 410],
        //   },
        //   {
        //     name: "第4日",
        //     data: [320, 332, 301, 334, 390, 330, 320],
        //   },
        //   {
        //     name: "第5日",
        //     data: [320, 332, 301, 334, 390, 330, 1320],
        //   },
        // ],
        // round: ["Email", "Union Ads", "Video Ads", "Direct", "www.baidu.com"],
      };

      // 超过七天按七天展示数据
      if (this.commonParams.timeType == "day") {
        this.dataChart.seriesData = this.resultList.slice(0, 7);
      } else {
        this.dataChart.seriesData = this.resultList;
      }

      this.dataChart.roundsData = this.startTime;
      for (let i = 0; i < this.dataChart.seriesData.length; i++) {
        this.dataChart.seriesData[i].type = "line";
        // this.dataChart.seriesData[i].smooth = true;
        this.dataChart.legend.push(this.dataChart.seriesData[i].name);
      }

      // this.dataChart.legend =  this.dataChart.legend
      this.tendEcharts(
        this.dataChart.legend,
        this.dataChart.roundsData,
        this.dataChart.seriesData
      );
    },
    formatterEvent(s) {
      if (s) {
        return (s * 100).toFixed(2);
      }
      return "";
    },
    // 流失趋势
    tendEcharts(legendData, xAxisData, seriesData) {
      this.trendChartLine = this.$echarts.init(
        document.getElementById("trendChart")
      );
      const option = {
        color: [
          "#2c7be5",
          "#80bdef",
          "#c4ebad",
          "#85dec8",
          "#fff2ce",
          "#ffde84",
          // "#003366",
          // "#006699",
          "#4cabce",
          // "#e5323e",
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
          showContent: true,
          formatter: function (params) {
            let res = "";
            for (let i = 0; i < params.length; i++) {
              if (i == 0) {
                res += "<div>" + params[i].name + "</div>";
              }
              if (params[i].value) {
                res +=
                  "<div style='display:flex;align-items:center;'>" +
                  ` <div style=' width: 10px; height: 10px; border-radius: 50%;background-color: ${params[i].color};'>
                </div>` +
                  "<div style='margin-left:3px;'>" +
                  params[i].seriesName +
                  " :" +
                  params[i].value +
                  "%" +
                  "</div>" +
                  "</div>";
              }
            }
            return res;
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
          y: "top",
          x: "center",
        },
        grid: {
          left: "5%",
          right: "10%",
          bottom: "2%",
          top: "22%",
          containLabel: true,
        },
        dataZoom: [
          {
            type: "inside",
            startValue: 0,
            endValue: 10,
            zoomOnMouseWheel: false,
            moveOnMouseWheel: true,
            moveOnMouseMove: true,
          },
        ],
        xAxis: {
          type: "category",
          boundaryGap: false,
          data: xAxisData,
          axisLabel: {
            interval: 0,
            rotate: "45",
          },
          axisTick: {
            show: false,
          },
        },
        yAxis: {
          type: "value",
          // name: "流失率",
          type: "value",
          nameTextStyle: {
            fontWeight: 400,
            fontSize: 13,
            color: "#4D4D4D",
          },
          axisTick: {
            show: false,
          },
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
        series: seriesData,
      };
      this.trendChartLine.setOption(option, true);
      window.addEventListener("resize", () => {
        this.trendChartLine && this.trendChartLine.resize();
      });
    },
    // 流失变化
    changeRateEvent(changeRate, XtoDay) {
      const changeValue = {};
      changeRate.forEach((dayData) => {
        dayData.forEach((entry) => {
          const key = Object.keys(entry)[0];
          const value = entry[key];

          if (!changeValue[key]) {
            changeValue[key] = [];
          }

          changeValue[key].push(value);
        });
      });
      let changeList = [];
      changeList = Object.keys(changeValue).map((key) => ({
        name: key,
        data: changeValue[key],
      }));

      // 超过七天按七天展示数据
      if (this.commonParams.timeType == "day") {
        this.dataChart2.seriesData = changeList;
        this.dataChart2.roundsData = XtoDay.slice(0, 7);
      } else {
        this.dataChart2.seriesData = changeList;
        this.dataChart2.roundsData = XtoDay;
      }

      for (let i = 0; i < this.dataChart2.seriesData.length; i++) {
        this.dataChart2.seriesData[i].type = "line";
        // this.dataChart2.seriesData[i].smooth = true;
        this.dataChart2.legend.push(this.dataChart2.seriesData[i].name);
      }
      this.drawEcharts(
        this.dataChart2.legend,
        this.dataChart2.roundsData,
        this.dataChart2.seriesData
      );
    },
    drawEcharts(legendData, xAxisData, seriesData) {
      this.outEchartsLine = this.$echarts.init(
        document.getElementById("dataChart")
      );

      var option = {
        color: [
          "#2c7be5",
          "#80bdef",
          "#c4ebad",
          "#85dec8",
          "#fff2ce",
          "#ffde84",
          // "#003366",
          // "#006699",
          "#4cabce",
          // "#e5323e",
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
          // show: true,
          // appendToBody: true,
          // confine: true,
          trigger: "axis",
          position: "bottom",
          confine: true,
          axisPointer: {
            type: "none",
          },
          textStyle: {
            color: "fff",
          },
          enterable: true, //允许鼠标进入提示框浮层中，默认为false
          extraCssText:
            "min-width:150px;max-height:450px;overflow:auto;background:rgba(50, 50, 50, 0.7);color:#fff;", //出现滚动条

          // extraCssText: 'box-shadow: inset 0px 0px 20px 0px rgba(0,87,161,1);z-index: 1000',
          // position: "center",
          formatter: function (params) {
            let res = "";
            for (let i = 0; i < params.length; i++) {
              if (i == 0) {
                res += "<div>" + params[i].name + "</div>";
              }
              if (params[i].value) {
                res +=
                  "<div style='display:flex;align-items:center;'>" +
                  ` <div style=' width: 10px; height: 10px; border-radius: 50%;background-color: ${params[i].color};'>
                </div>` +
                  "<div style='margin-left:3px;'>" +
                  params[i].seriesName +
                  " :" +
                  params[i].value +
                  "%" +
                  "</div>" +
                  "</div>";
              }
            }
            return res;
          },
        },
        dataZoom: [
          {
            type: "inside",
            startValue: 0,
            endValue: 10,
            minValueSpan: 10,
            zoomOnMouseWheel: false,
            moveOnMouseWheel: true,
            moveOnMouseMove: true,
          },
        ],
        legend: {
          // y: "top",
          // x: "center",
          type: "scroll", // 使用滚动型分页
          pageIconColor: "#1890ff", // 页码图标的颜色
          pageTextStyle: {
            color: "#1890ff", // 页码文本的颜色
          },
        },
        grid: {
          left: "5%",
          right: "10%",
          bottom: "5%",
          top: "20%",
          containLabel: true,
        },
        xAxis: {
          type: "category",
          boundaryGap: false,
          data: xAxisData,
        },
        yAxis: {
          type: "value",
          // name: "流失率",
          type: "value",
          nameTextStyle: {
            fontWeight: 400,
            fontSize: 13,
            color: "#4D4D4D",
          },
          axisTick: {
            show: false,
          },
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
        series: seriesData,
      };
      this.outEchartsLine.setOption(option, true);
      window.addEventListener("resize", () => {
        this.outEchartsLine && this.outEchartsLine.resize();
      });
    },

    tableHeaderColor({ row, column, rowIndex, columnIndex }) {
      if (columnIndex === 1) {
        return "text-align:left";
      } else {
        if (columnIndex === 1) {
          return "background:red";
        }
        return "text-align:center";
      }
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
  },
};
</script>

<style lang="scss" scoped>
::v-deep {
  .el-table tr {
    height: 46px;
  }
  .el-table .cell {
    padding-right: 0;
    padding-left: 0;
  }
  .el-table--medium th,
  .el-table--medium td {
    padding: 0 0 !important;
  }
}

.wrapItem {
  .personTh {
    width: 58px;
    height: 30px;
    background: rgba(255, 255, 255, 0.39);
    border: 1px solid #dee0ec;
    border-radius: 6px 0px 0px 6px;
    line-height: 30px;
    text-align: center;
    font-size: 16px;
    font-weight: bold;
    color: #2c7be5;
  }
  .timeTd {
    width: 99px;
    height: 30px;
    background: rgba(255, 255, 255, 0.39);
    border: 1px solid #dee0ec;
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
    height: 585px;
    background-color: #fff;
    border-radius: 6px;
  }
}
</style>
