<template>
  <div class="chartsIcon">
    <div class="public-block">
      <!-- 新老访客 no 对比 -->
      <div
        v-loading="loadingRefresh"
        class="setSpace public-hoverItem block-main"
      >
        <div v-show="!contrastValue" class="visitLog">
          <div class="visitLeft">
            <div class="contrast">
              <div>新访客</div>
              <img
                src="@/assets/images/newVisit.png"
                style="
                  width: 113px;
                  height: 113px;
                  object-fit: cover;
                  margin: 18px 0;
                "
              />
              <div>{{ newVisitorList.uvRate | percentage }}</div>
            </div>
            <div>
              <div class="pointItem">
                <div class="pointFornt pointTh">浏览量：</div>
                <div class="pointFornt">
                  {{ newVisitorList.pv || "--" }}
                  {{ newVisitorList.pvRate | percenBracket }}
                </div>
              </div>
              <div class="pointItem">
                <div class="pointFornt pointTh">访客数：</div>
                <div class="pointFornt">
                  {{ newVisitorList.uv || "--" }}
                  {{ newVisitorList.uvRate | percenBracket }}
                </div>
              </div>
              <div class="pointItem">
                <div class="pointFornt pointTh">IP 数：</div>
                <div class="pointFornt">
                  {{ newVisitorList.ipCount || "--" }}
                </div>
              </div>
              <div class="pointItem">
                <div class="pointFornt pointTh">跳出率：</div>
                <div class="pointFornt">
                  {{ newVisitorList.bounceRate | percentage }}
                </div>
              </div>
              <div class="pointItem">
                <div class="pointFornt pointTh">访问次数：</div>
                <div class="pointFornt">
                  {{ newVisitorList.visitCount || "--" }}
                </div>
              </div>
              <div class="pointItem">
                <div class="pointFornt pointTh">平均访问时长：</div>
                <div class="pointFornt">
                  {{ newVisitorList.avgVisitTime | formatTime }}
                </div>
              </div>
              <div class="pointItem">
                <div class="pointFornt pointTh">平均访问页数：</div>
                <div class="pointFornt">
                  {{ newVisitorList.avgPv | averageRules }}
                </div>
              </div>
            </div>
          </div>
          <div class="visitRight">
            <div class="contrast">
              <div style="color: #4d4d4d">老访客</div>
              <img
                src="@/assets/images/oldVisit.png"
                style="
                  width: 113px;
                  height: 113px;
                  object-fit: cover;
                  margin: 18px 0;
                "
              />
              <div style="color: #4d4d4d">
                {{ oldVisitorList.uvRate | percentage }}
              </div>
            </div>
            <div>
              <div class="pointItem">
                <div class="pointFornt pointTh">浏览量：</div>
                <div class="pointFornt">
                  {{ oldVisitorList.pv || "--" }}
                  {{ oldVisitorList.pvRate | percenBracket }}
                </div>
              </div>
              <div class="pointItem">
                <div class="pointFornt pointTh">访客数：</div>
                <div class="pointFornt">
                  {{ oldVisitorList.uv || "--" }}
                  {{ oldVisitorList.uvRate | percenBracket }}
                </div>
              </div>
              <div class="pointItem">
                <div class="pointFornt pointTh">IP 数：</div>
                <div class="pointFornt">
                  {{ oldVisitorList.ipCount || "--" }}
                </div>
              </div>
              <div class="pointItem">
                <div class="pointFornt pointTh">跳出率：</div>
                <div class="pointFornt">
                  {{ oldVisitorList.bounceRate | percentage }}
                </div>
              </div>
              <div class="pointItem">
                <div class="pointFornt pointTh">访问次数：</div>
                <div class="pointFornt">
                  {{ oldVisitorList.visitCount || "--" }}
                </div>
              </div>
              <div class="pointItem">
                <div class="pointFornt pointTh">平均访问时长：</div>
                <div class="pointFornt">
                  {{ oldVisitorList.avgVisitTime | formatTime }}
                </div>
              </div>
              <div class="pointItem">
                <div class="pointFornt pointTh">平均访问页数：</div>
                <div class="pointFornt">
                  {{ oldVisitorList.avgPv | averageRules }}
                </div>
              </div>
            </div>
          </div>
        </div>
        <!-- 对比情况下 -->
        <div v-show="contrastValue" class="visitLog">
          <div class="contrast hascontrast" style="width: 15%">
            <div>新访客</div>
            <img
              src="@/assets/images/newVisit.png"
              style="
                width: 113px;
                height: 113px;
                object-fit: cover;
                margin: 18px 0;
              "
            />
            <div>{{ newVisitorList.uvRate | percentage }}</div>
          </div>
          <div style="width: 70%">
            <div class="tableVisit">
              <div
                style="width: 20%"
                v-for="(item, index) in allVisitTableList"
                :key="index"
              >
                <div class="bid-list-header">
                  {{ item.dateTime || "" }}
                </div>
                <div class="bid-list-record">
                  <div v-show="index != 2" class="bidFont">
                    {{ item.pv || "--" }}
                    {{ item.pvRate | percenBracket }}
                  </div>
                  <div v-show="index == 2" class="bidFont">
                    {{ item.pv }}
                  </div>
                  <div v-show="index != 2" class="bidFont">
                    {{ item.uv || "--" }}
                    {{ item.uvRate | percenBracket }}
                  </div>
                  <div v-show="index == 2" class="bidFont">
                    {{ item.uv }}
                  </div>
                  <div class="bidFont">
                    {{ item.ipCount || "--" }}
                  </div>
                  <div v-show="index != 2" class="bidFont">
                    {{ item.bounceRate | percentage }}
                  </div>
                  <div v-show="index == 2" class="bidFont">
                    {{ item.bounceRate }}
                  </div>
                  <div class="bidFont">
                    {{ item.visitCount || "--" }}
                  </div>
                  <div v-show="index != 2" class="bidFont">
                    {{ item.avgVisitTime | formatTime }}
                  </div>
                  <div v-show="index == 2" class="bidFont">
                    {{ item.avgVisitTime }}
                  </div>
                  <div v-show="index != 2" class="bidFont">
                    {{ item.avgPv | averageRules }}
                  </div>
                  <div v-show="index == 2" class="bidFont">
                    {{ item.avgPv }}
                  </div>
                </div>
              </div>
            </div>
          </div>
          <div class="contrast hascontrast" style="width: 15%">
            <div style="color: #4d4d4d">老访客</div>
            <img
              src="@/assets/images/oldVisit.png"
              style="
                width: 113px;
                height: 113px;
                object-fit: cover;
                margin: 18px 0;
              "
            />
            <div style="color: #4d4d4d">
              {{ oldVisitorList.uvRate | percentage }}
            </div>
          </div>
        </div>
      </div>

      <!-- echarts -->
      <div
        v-loading="loadingSecond"
        class="trendDiv setSpace public-hoverItem block-main"
      >
        <div class="block-head">
          <div class="block-title">访客分析</div>
          <div>
            <el-radio-group
              size="mini"
              v-model="timeType"
              style="font-size: 13px; height: 30px; padding-left: 20px"
              @change="changeDateEvent"
            >
              <el-radio-button label="hour">按时</el-radio-button>
              <el-radio-button label="day">按日</el-radio-button>
              <el-radio-button label="week">按周</el-radio-button>
              <el-radio-button label="month">按月</el-radio-button>
            </el-radio-group>
          </div>
          <div class="check_item public_border_color" v-show="contrastValue">
            <span>访客:</span>
            <el-radio-group
              v-model="visitorRadio"
              class="checkBoxStyle"
              @change="changeVisitEvent"
            >
              <el-radio label="新访客">新访客</el-radio>
              <el-radio label="老访客">老访客</el-radio>
            </el-radio-group>
          </div>
        </div>
        <div
          style="
            display: flex;
            border: 1px solid #d8e2ef;
            border-radius: 4px;
            align-items: center;
            height: 30px;
            margin-left: 78px;
            width: 220px;
          "
        >
          <div style="font-size: 12px; color: #4d4d4d; padding-left: 6px">
            指标:
          </div>
          <el-select
            class="appli_select"
            v-model="headLege"
            placeholder="请选择指标"
            size="small"
            style="width: 175px"
          >
            <el-option
              v-for="item in options"
              :key="item.value"
              :label="item.label"
              :value="item.value"
              @click.native="checkPointEvent(item)"
            >
            </el-option>
          </el-select>
        </div>
        <div
          id="countLine"
          style="width: 90%; height: 400px; margin-top: 20px"
        ></div>
      </div>
    </div>
  </div>
</template>

<script>
import echarts from "echarts";
import { copyObj } from "@/utils/copy";
import { getVisitorDetailApi } from "@/api/trackingapi/visitor";
import { getFlowDetailApi } from "@/api/trackingapi/flow";
export default {
  components: {},
  props: {},
  mounted() {},
  watch: {},
  computed: {},
  data() {
    return {
      loadingRefresh: false,
      loadingSecond: false,
      tableList: [],
      countLineChart: null,
      timeType: "hour",
      headLege: "pv",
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
        {
          value: "avgVisitTime",
          label: "平均访问时长",
        },
        {
          value: "avgPv",
          label: "平均访问页数",
        },
      ],
      commonParams: {},

      // 新老对比
      newVisitorList: {},
      oldVisitorList: {},
      visitTime: [],
      twoVisitTime: [],
      allVisitTableList: [
        {},
        {},
        {
          dateTime: "指标",
          pv: "浏览量",
          uv: "访客数",
          ipCount: "IP数",
          bounceRate: "跳出率",
          visitCount: "访问次数",
          avgVisitTime: "平均访问时长",
          avgPv: "平均访问页数",
        },
        {},
        {},
      ],
      // echarts
      visitorRadio: "新访客",
      xAxisVisitor: [],
      newEchartList: [],
      oldEchartList: [],
      echartsName: "浏览量",
      newAllList: [],
      oldAllList: [],
      contrastValue: [],
      dateFlag: null,
      visitorName: "新访客",
      visitorNameTwo: "老访客",
      endValue: 24,
    };
  },
  methods: {
    getVisitorDetail(item, dateFlag) {
      this.dateFlag = dateFlag;
      this.contrastValue = item.contrastValue;
      let rows = copyObj(item);
      delete rows.contrastValue;
      this.commonParams = copyObj(item);
      // 新老访客对比事件
      this.visitContrastApiEvent(rows);
    },

    //编写访客对比时间
    visitContrastApiEvent(rows) {
      let params = copyObj(this.commonParams);
      delete params.contrastValue;
      if (this.dateFlag == 1) {
        this.getVisitorApi(params);
        //echarts接口对比事件
        this.newAnalysisEvent(params);
      } else if (this.dateFlag == 2) {
        let secondParams = copyObj(rows);
        delete params.contrastValue;
        params.startTime = this.commonParams.contrastValue[0];
        params.endTime = this.commonParams.contrastValue[1];
        this.getVisitorApi(params, true);
        this.newAnalysisEvent(secondParams, true);
      } else if (!this.dateFlag) {
        this.getVisitorApi(params);
        this.newAnalysisEvent(params);
        this.visitorName = "新访客";
        this.visitorNameTwo = "老访客";
      } else if (this.dateFlag == 3) {
        //  渠道事件调用两个接口
        this.getVisitorApi(params);
        let secondParams = copyObj(params);
        this.newAnalysisEvent(params, true);
        setTimeout(() => {
          secondParams.startTime = this.commonParams.contrastValue[0];
          secondParams.endTime = this.commonParams.contrastValue[1];
          this.getVisitorApi(secondParams, true);
        }, 200);
      }
    },
    getVisitorApi(rows, flag) {
      this.loadingRefresh = true;
      getVisitorDetailApi(rows)
        .then((res) => {
          if (res.code == 200) {
            this.loadingRefresh = false;
            if (flag) {
              // 对比事件
              if (res.data && res.data.length > 0) {
                let oldValue = res.data.find(
                  (item) => item.visitorType == "老访客"
                ) || { visitorType: "老访客" };
                let newValue = res.data.find(
                  (item) => item.visitorType == "新访客"
                ) || { visitorType: "新访客" };
                let allVisitor = [];
                allVisitor.push(oldValue, newValue);
                allVisitor.map((item) => {
                  if (item.visitorType == "老访客") {
                    this.oldVisitorList = item;
                    item.dateTime = rows.startTime + " ~ " + rows.endTime;
                    this.$set(this.allVisitTableList, 4, item);
                  }
                  if (item.visitorType == "新访客") {
                    this.newVisitorList = item;
                    item.dateTime = rows.startTime + " ~ " + rows.endTime;
                    this.$set(this.allVisitTableList, 1, item);
                  }
                });
              } else {
                this.$set(this.allVisitTableList, 4, {
                  dateTime: rows.startTime + " ~ " + rows.endTime,
                });
                this.$set(this.allVisitTableList, 1, {
                  dateTime: rows.startTime + " ~ " + rows.endTime,
                });
              }
            } else {
              // 没有对比接口事件
              // if (res.data && res.data.length > 0) {
              if (res.data) {
                //处理缺少数据的问题
                let oldValue = res.data.find(
                  (item) => item.visitorType == "老访客"
                ) || { visitorType: "老访客" };
                let newValue = res.data.find(
                  (item) => item.visitorType == "新访客"
                ) || { visitorType: "新访客" };
                let allVisitor = [];
                allVisitor.push(oldValue, newValue);
                this.compareEvent(allVisitor, rows);
              } else {
                this.$set(this.allVisitTableList, 3, {
                  dateTime: rows.startTime + " ~ " + rows.endTime,
                });
                this.$set(this.allVisitTableList, 0, {
                  dateTime: rows.startTime + " ~ " + rows.endTime,
                });
              }
            }
          }
        })
        .catch(() => {
          this.loadingRefresh = false;
        });
    },
    compareEvent(allVisitor, rows) {
      allVisitor.map((item) => {
        if (item.visitorType == "新访客") {
          this.newVisitorList = item;
          item.dateTime = rows.startTime + " ~ " + rows.endTime;
          this.$set(this.allVisitTableList, 0, item);
        }
        if (item.visitorType == "老访客") {
          this.oldVisitorList = item;
          item.dateTime = rows.startTime + " ~ " + rows.endTime;
          this.$set(this.allVisitTableList, 3, this.oldVisitorList);
        }
      });
    },
    checkPointEvent(item) {
      this.echartsName = item.label;
      let val = item.value;
      this.newEchartList = [];
      this.oldEchartList = [];
      this.newAllList.map((item) => {
        this.newEchartList.push(item[val]);
      });
      this.oldAllList.map((item) => {
        this.oldEchartList.push(item[val]);
      });
      this.countLineEcharts();
    },
    // echarts 图标触发
    changeDateEvent(val) {
      if (!this.dateFlag) {
        this.newAnalysisEvent(this.commonParams);
      } else {
        let params = copyObj(this.commonParams);
        delete params.contrastValue;
        this.newAnalysisEvent(params, true);
      }
    },
    changeVisitEvent(val) {
      let params = copyObj(this.commonParams);
      delete params.contrastValue;
      this.newAnalysisEvent(params, true);
    },

    //第一级接口
    newAnalysisEvent(rows, flag) {
      let params = copyObj(rows);
      params.timeType = this.timeType;
      if (flag) {
        params.visitorType = this.visitorRadio;
      } else {
        params.visitorType = "新访客";
      }
      this.loadingSecond = true;
      getFlowDetailApi(params)
        .then((res) => {
          if (res.code == 200) {
            this.loadingSecond = false;
            if (flag) {
              // 对比
              this.newAllList = res.data;
              this.newEchartList = [];
              this.xAxisVisitor = [];
              this.visitorName =
                // this.visitorRadio +
                // "：" +
                params.startTime + " ~ " + params.endTime;
              res.data.map((item) => {
                if (item[this.headLege]) {
                  this.newEchartList.push(item[this.headLege]);
                } else {
                  this.newEchartList.push(0);
                }
              });
              // 老访客
              this.oldAnalysisEvent(rows, flag); //echarts 图标
            } else {
              // 没有对比
              this.newAllList = res.data;
              this.newEchartList = [];
              this.xAxisVisitor = [];
              res.data.map((item) => {
                if (item[this.headLege]) {
                  this.newEchartList.push(item[this.headLege]);
                } else {
                  this.newEchartList.push(0);
                }
                // if (item.pv) {
                //   this.newEchartList.push(item.pv);
                // } else {
                //   this.newEchartList.push(0);
                // }
                //日期
                if (item.statTime) {
                  // item.statTime = item.statTime.replace(/2023-/g, "");
                  if (item.statTime.length <= 2) {
                    item.statTime = item.statTime + "时";
                  }
                  this.xAxisVisitor.push(item.statTime);
                }
              });
              // 老访客
              this.oldAnalysisEvent(rows); //echarts 图标
            }
          }
        })
        .catch(() => {
          this.loadingSecond = false;
        });
    },
    // echarts 老访客
    oldAnalysisEvent(rows, flag) {
      if (this.timeType != "hour") {
        this.endValue = 13;
      } else {
        this.endValue = 24;
      }
      let params;
      params = copyObj(rows);
      params.timeType = this.timeType;
      if (flag) {
        params.visitorType = this.visitorRadio;
        params.startTime = this.commonParams.contrastValue[0];
        params.endTime = this.commonParams.contrastValue[1];
        this.visitorNameTwo = params.startTime + " ~ " + params.endTime;
      } else {
        params.visitorType = "老访客";
      }
      getFlowDetailApi(params).then((res) => {
        if (res.code == 200) {
          this.xAxisVisitor = [];
          if (flag) {
            // 对比状态
            this.oldAllList = res.data;
            this.oldEchartList = [];
            for (let i = 0; i < this.oldAllList.length; i++) {
              for (let j = 0; j < this.newAllList.length; j++) {
                if (i == j) {
                  if (this.timeType != "hour") {
                    this.xAxisVisitor.push(
                      this.newAllList[i].statTime +
                        "与" +
                        this.oldAllList[i].statTime
                    );
                  } else {
                    if (this.newAllList[i].statTime) {
                      if (this.newAllList[i].statTime.length <= 2) {
                        this.newAllList[i].statTime =
                          this.newAllList[i].statTime + "时";
                      }
                      this.xAxisVisitor.push(this.newAllList[i].statTime);
                    } else {
                      this.xAxisVisitor.push(0);
                    }
                  }
                }
              }
            }

            res.data.map((item) => {
              if (item[this.headLege]) {
                this.oldEchartList.push(item[this.headLege]);
              } else {
                this.oldEchartList.push(0);
              }
            });
          } else {
            this.oldAllList = res.data;
            this.oldEchartList = [];
            res.data.map((item) => {
              if (item[this.headLege]) {
                this.oldEchartList.push(item[this.headLege]);
              } else {
                this.oldEchartList.push(0);
              }
              if (item.statTime) {
                if (item.statTime.length <= 2) {
                  item.statTime = item.statTime + "时";
                }
                this.xAxisVisitor.push(item.statTime);
              }
            });
          }
          this.countLineEcharts();
        }
      });
    },
    countLineEcharts() {
      this.countLineChart = echarts.init(document.getElementById("countLine"));
      let _this = this;
      let option = {
        tooltip: {
          trigger: "axis",
          showContent: true,
          formatter: function (params) {
            var res = "";
            if (_this.contrastValue) {
              if (_this.timeType == "hour") {
                res =
                  "<div style='display:flex;justify-content: space-between;padding:7px'>" +
                  "<div>" +
                  params[0].name +
                  "</div>" +
                  "<div>" +
                  _this.echartsName +
                  "</div>" +
                  "</div>";
                let newName = "";

                for (var i = 0; i < params.length; i++) {
                  res +=
                    "<div style='display:flex;padding:5px 7px;'>" +
                    params[i].seriesName.split("：")[0] +
                    "<div style='min-width:100px;text-align:right;margin-right:20px'>" +
                    params[i].data +
                    "</div>" +
                    "</div>";
                }
                return res;
              } else {
                res =
                  "<div style='display:flex;justify-content: space-between;padding:7px'>" +
                  "<div>" +
                  "时间" +
                  "</div>" +
                  "<div>" +
                  _this.echartsName +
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
            } else {
              // 没有对比
              res =
                "<div style='display:flex;justify-content: space-between;padding:7px'>" +
                "<div style='margin-right:20px'>" +
                params[0].name +
                "</div>" +
                "<div style=''>" +
                _this.echartsName +
                "</div>" +
                "</div>";
              for (var i = 0; i < params.length; i++) {
                res +=
                  "<div style='display:flex;padding:5px 7px;justify-content: space-between;'>" +
                  params[i].seriesName.split("：")[0] +
                  "<div style='min-width:100px;text-align:right;margin-right:20px'>" +
                  params[i].data +
                  "</div>" +
                  "</div>";
              }
              return res;
            }
          },
        },
        legend: {
          x: "center",
          y: "top",
        },
        grid: {
          left: "5%",
          right: "0%",
          top: "15%",
          bottom: "5%",
          containLabel: true,
        },

        dataZoom: [
          {
            type: "inside",
            startValue: 0,
            endValue: this.endValue,
            minValueSpan: 10,
            zoomOnMouseWheel: false,
            moveOnMouseWheel: true,
            moveOnMouseMove: true,
          },
        ],

        xAxis: {
          type: "category",
          data: this.xAxisVisitor,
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
            rotate:45,
            textStyle: {
              fontSize: 12,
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
            data: this.newEchartList,
            type: "line",
            name: this.visitorName + "：" + this.echartsName,
            color: "#2c7be5",
          },
          {
            data: this.oldEchartList,
            type: "line",
            name: this.visitorNameTwo + "：" + this.echartsName,
            color: "#FFDE84",
          },
        ],
      };
      this.countLineChart.setOption(option);
      window.addEventListener("resize", () => {
        this.countLineChart && this.countLineChart.resize();
      });
    },
  },
};
</script>
<style lang="scss" scoped>
@import "~@/styles/components/custom-select.scss";
.check_item {
  background-color: #ffffff;
  margin-left: 20px;
  height: 30px;
  border-radius: 4px;
  display: flex;
  align-items: center;
  span {
    font-size: 12px;
    font-weight: 400;
    line-height: 13px;
    color: #4d4d4d;
    padding: 0 10px;
  }
  .checkBoxStyle {
    padding-right: 10px;
  }
}
::v-deep {
  .el-radio__label {
    font-size: 12px;
  }
  .el-radio-button--mini .el-radio-button__inner {
    height: 30px;
  }
  .appli_select .el-input__inner {
    border-radius: 0px;
    border-top-width: 0px;
    border-left-width: 0px;
    border-right-width: 0px;
    border-bottom-width: 1px;
    border-bottom: 1px solid #acb2ba;
    background-color: transparent;
    font-size: 13px;
    transform: scale(0.9);
    height: 30px;
    line-height: 37px;
    border-bottom-width: 0;
  }
}
.visitorAll {
  display: flex;
  height: 654px;
  justify-content: space-between;
  .newVisitor {
    width: calc(50% - 10px);
    background-color: #fff;
  }
  .oldVisitor {
    width: calc(50% - 10px);
    background-color: #fff;
  }
}
.visitLog {
  min-height: 311px;
  background-color: #fff;
  border-radius: 6px;
  padding: 60px;
  box-sizing: border-box;
  display: flex;
  .contrast {
    text-align: center;
    font-size: 18px;
    font-weight: bold;
    line-height: 33px;
    color: #6ba3ed;
  }
  .pointItem {
    display: flex;
    margin-left: 54px;
    .pointTh {
      width: 150px;
      // width: 30%;
      text-align: right;
      margin-right: 10px;
    }
    .pointFornt {
      font-size: 13px;
      font-weight: 400;
      line-height: 33px;
      color: #4d4d4d;
    }
  }
  .visitLeft {
    width: 50%;
    display: flex;
  }
  .visitRight {
    width: 50%;
    display: flex;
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
.tableVisit {
  display: flex;
  .bid-list-header {
    height: 38px;
    line-height: 38px;
    font-size: 13px;
    font-weight: bold;
    color: #4d4d4d;
    border-bottom: 1px solid #dee0ec;
    text-align: center;
  }
  .bidFont {
    height: 38px;
    line-height: 38px;
    font-size: 13px;
    font-weight: 400;
    color: #4d4d4d;
    border-bottom: 1px solid #dee0ec;
    text-align: center;
  }
}
.hascontrast {
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
}
</style>
