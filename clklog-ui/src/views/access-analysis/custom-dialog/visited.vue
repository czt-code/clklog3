<template>
  <div>
    <el-dialog
      ref="customDialog"
      :visible.sync="centerDialogVisible"
      width="70%"
      top="5vh"
    >
      <div style="min-height: 900px">
        <div
          style="
            border-radius: 6px 6px 0px 0px;
            height: 44px;
            background: #fbfcfe;
          "
        >
          <div
            style="
              font-size: 16px;
              font-weight: bold;
              line-height: 44px;
              margin-left: 16px;
              margin-right: 50px;
              overflow: hidden;
              white-space: nowrap;
              text-overflow: ellipsis;
              color: #4d4d4d;
            "
          >
            <div
              style="
                overflow: hidden;
                white-space: nowrap;
                text-overflow: ellipsis;
              "
            >
              {{ scopeRowData.title }} /
              <a
                v-if="filterUrl(scopeRowData.uri)"
                :href="scopeRowData.uri"
                style="color: #2c7be5"
                target="_blank"
                >{{ scopeRowData.uri }}</a
              >
              <a v-else>{{ scopeRowData.uri }}</a>
            </div>
          </div>
        </div>

        <!-- body -->
        <div style="padding: 16px; box-sizing: border-box">
          <div
            class="public-hoverItem"
            style="
              height: 100px;
              width: 100%;
              background-color: #fbfcfe;
              border-radius: 6px;
            "
          >
            <dialogBar
              ref="dialogBar"
              ByArea
              :ByDownLoad="false"
              :Byhour="false"
              ByData
              @setFilterBarParams="setFilterBarParams"
            ></dialogBar>
          </div>
          <!-- 流量概览 -->
          <div
            class="public-hoverItem"
            style="
              height: 151px;
              background-color: #fbfcfe;
              margin-top: 16px;
              border-radius: 6px;
            "
            v-loading="loadingRefresh"
          >
            <div class="public-firstHead" style="padding: 15px">流量概览</div>
            <contrastFlow ref="originView" byVisitedPage isUpdateDuration></contrastFlow>
          </div>
          <!--  echarts-->
          <div
            class="public-hoverItem"
            v-loading="loadingSecond"
            v-if="vistedTableData.length > 1"
            style="
              width: 100%;
              min-height: 450px;
              background-color: #fbfcfe;
              margin-top: 16px;
              padding: 16px;
              box-sizing: border-box;
            "
          >
            <div style="display: flex">
              <div class="public-firstHead" style="line-height: 35px">
                访问趋势
              </div>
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
            </div>

            <div id="countLine" style="width: 90%; height: 400px"></div>
          </div>

          <!-- table -->
          <div
            class="public-hoverItem"
            v-loading="loadingSecond"
            style="
              margin-top: 16px;
              min-height: 488px;
              background-color: #fbfcfe;
              padding: 25px 16px;
              box-sizing: border-box;
            "
          >
            <div class="public-firstHead">数据统计</div>
            <div
              class="flow-indicator public_indicator"
              style="padding-bottom: 12px; margin-top: 15px"
            >
              <div class="flow-item">
                <div class="flow-title">流量基础指标</div>
                <el-checkbox-group
                  v-model="channelList"
                  class="checkBoxStyle"
                  @change="handelChannelList"
                >
                  <el-checkbox label="pv">浏览量</el-checkbox>
                  <el-checkbox label="uv">访客数</el-checkbox>
                  <el-checkbox label="ipCount" style="margin-right: 0"
                    >IP数</el-checkbox
                  >
                </el-checkbox-group>
              </div>
              <div class="flow-item">
                <div class="flow-title">流量质量指标</div>
                <el-checkbox-group
                  v-model="flowQuality"
                  class="checkBoxStyle"
                  @change="handelFlowQuality"
                >
                  <el-checkbox label="entryCount">入口页次数</el-checkbox>
                  <el-checkbox label="downPvCount">贡献下游浏览量</el-checkbox>
                  <el-checkbox label="exitCount">退出页次数</el-checkbox>
                  <el-checkbox label="avgVisitTime">页面平均浏览时长</el-checkbox>
                  <el-checkbox label="exitRate">退出率</el-checkbox>
                </el-checkbox-group>
              </div>
            </div>
            <div>
              <div class="public-Table-minHeight">
                <el-table
                  :data="
                    vistedTableData.slice(
                      (currentPage - 1) * pageSize,
                      currentPage * pageSize
                    )
                  "
                  border
                  class="public-radius"
                  style="width: 100%"
                  :header-cell-style="{
                    textAlign: 'center',
                    background: '#f7fafe ',
                  }"
                  :cell-style="tableHeaderColor"
                  @sort-change="sortChange($event)"
                >
                  <el-table-column
                    label="日期"
                    width="200"
                    :show-overflow-tooltip="true"
                  >
                    <template slot-scope="{ row }">
                      {{ row.statTime }}
                    </template>
                  </el-table-column>

                  <el-table-column label="流量基础指标">
                    <el-table-column
                      v-if="pv"
                      prop="pv"
                      label="浏览量"
                      sortable="custom"
                    />
                    <el-table-column
                      v-if="uv"
                      prop="uv"
                      label="访客数"
                      sortable="custom"
                    />
                    <el-table-column
                      v-if="ipCount"
                      prop="ipCount"
                      label="IP数"
                      sortable="custom"
                    />
                  </el-table-column>
                  <el-table-column prop="date" label="流量质量指标">
                    <el-table-column
                      v-if="entryCount"
                      prop="entryCount"
                      label="入口页次数"
                      sortable="custom"
                    />
                    <el-table-column
                      v-if="downPvCount"
                      prop="downPvCount"
                      label="贡献下游浏览量"
                      sortable="custom"
                    />
                    <el-table-column
                      v-if="exitCount"
                      prop="exitCount"
                      label="退出页次数"
                      sortable="custom"
                    />
                    <el-table-column
                      v-if="avgVisitTime"
                      prop="avgVisitTime"
                      label="页面平均浏览时长"
                      sortable="custom"
                    >
                      <template slot-scope="{ row }">
                        {{ row.avgVisitTime | formatTime }}
                      </template>
                    </el-table-column>
                    <el-table-column
                      v-if="exitRate"
                      prop="exitRate"
                      label="退出率"
                      sortable="custom"
                    >
                      <template slot-scope="{ row }">
                        {{ row.exitRate | percenTable }}
                      </template>
                    </el-table-column>
                  </el-table-column>
                </el-table>
              </div>
              <div class="block">
                <el-pagination
                  next-text="下一页"
                  :current-page.sync="currentPage"
                  :page-sizes="[10, 20, 30, 40]"
                  :page-size="pageSize"
                  layout="total, sizes, prev, pager, next, jumper"
                  :total="total"
                  @size-change="handleSizeChange"
                  @current-change="handleCurrentChange"
                />
              </div>
            </div>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { percentage, averageRules } from "@/utils/percent";

import flowPoint from "@/components/flowPoint/index";
import echarts from "echarts";
import { dialogBar } from "@/layout/components";
import { copyObj } from "@/utils/copy";
import contrastFlow from "@/components/contrastFlow/index";

import {
  getVisitOneUriTotalApi,
  getVisitOneUriTrendApi,
  getVisitUriDetailApi,
} from "@/api/trackingapi/visituri";

export default {
  components: { dialogBar, contrastFlow, flowPoint },
  data() {
    return {
      loadingSecond: false,
      loadingRefresh: false,
      flagApi: null,
      cologStyle: this.$store.state.settings.cologStyle,
      channelList: ["index", "uri", "uv", "ipCount", "pv", "title"],
      flowQuality: ["entryCount", "avgVisitTime"],
      vistedTableData: [],
      vistedTableData: [],
      uri: false,
      uv: false,
      pv: false,
      ipCount: false,
      exitCount: false,
      avgVisitTime: false,
      exitCount: false,
      entryCount: false,
      downPvCount: false,
      mergedArr: [],

      currentPage: 1,
      total: 0,
      pageSize: 10,

      current: {
        sortName: "",
        sortOrder: "",
      },

      centerDialogVisible: false,
      scopeRowData: {},
      dateFlag: null,
      filterBarParams: {},
      mapTableTop10: [],
      headLege: ["访问次数", "访客数"],
      options: [
        {
          value: "浏览量",
          label: "浏览量",
          disabled: false,
        },
        {
          value: "访客数",
          label: "访客数",
          disabled: false,
        },
        {
          value: "访问次数",
          label: "访问次数",
          disabled: false,
        },
        {
          value: "IP数",
          label: "IP数",
          disabled: false,
        },
        {
          value: "退出页",
          label: "退出页",
          disabled: false,
        },
      ],
      trenListChart: [],
      statTime: [],
      pv: [],
      uv: [],
      visitCount: [],
      ipCount: [],
      exitCount: [],
      exitRate: [],
    };
  },
  mounted() {},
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
      this.currentPage = 1;
      this.pageSize = 10;
      this.totalApiEvent();
      this.flagApi = localStorage.getItem("timeFlag");
    },
  },
  methods: {
    filterUrl(uri) {
      var regExp = /^(http:\/\/|https:\/\/|www\.)/;
      return regExp.test(uri);
    },
    openingEvent(rows, commonParams) {
      this.centerDialogVisible = true;
      this.scopeRowData = rows;
      this.initShowTable();
      if (this.flagApi == localStorage.getItem("timeFlag")) {
        this.totalApiEvent();
      }
      this.$nextTick(() => {
        this.$refs.dialogBar.dialogbarEvent(commonParams);
      });
    },
    // 多选事件
    handleCheckPointer(e) {
      this.filterEvent();
    },
    tableHeaderColor({ row, column, rowIndex, columnIndex }) {
      if (columnIndex === 1) {
        return "text-align:center";
      } else {
        return "text-align:center";
      }
    },
    handelChannelList() {
      this.initShowTable();
    },
    handelFlowQuality() {
      this.initShowTable();
    },
    initCurrentPage() {
      this.currentPage = 1;
    },
    initShowTable() {
      this.mergedArr = [];
      this.mergedArr = [...this.channelList, ...this.flowQuality];
      this.flowPoint(this.mergedArr);
    },

    averageRulesEvent(num) {
      return averageRules(num);
    },
    percentageFun(val) {
      if (val == 0) {
        return 0;
      } else {
        return percentage(val);
      }
    },
    sortChange(e) {
      if (e.order && e.order == "ascending") {
        // 降序
        this.current.sortName = e.prop;
        this.current.sortOrder = "ascending";
      } else if (e.order && e.order == "descending") {
        // 升序
        this.current.sortName = e.prop;
        this.current.sortOrder = "descending";
      } else {
        this.current.sortName = null;
        this.current.sortOrder = null;
        this.getCityTrend();
      }
      if (this.current.sortName == "statTime") {
      }
      this.ascDscEvent();
    },
    ascDscEvent() {
      let nameAttr = this.current.sortName;
      if (nameAttr && this.current.sortOrder === "ascending") {
        this.vistedTableData = this.vistedTableData.sort(function (a, b) {
          return a[nameAttr] - b[nameAttr];
        });
      } else if (nameAttr && this.current.sortOrder === "descending") {
        this.vistedTableData = this.vistedTableData.sort(function (a, b) {
          return b[nameAttr] - a[nameAttr];
        });
      }
    },
    handleSizeChange(val) {
      this.currentPage = 1;
      this.pageSize = val;
    },
    handleCurrentChange(val) {
      this.currentPage = val
    },
    flowPoint(val) {
      if (val.length > 0) {
        if (val.includes("pv")) {
          this.pv = true;
        } else {
          this.pv = false;
        }
        if (val.includes("uri")) {
          this.uri = true;
        } else {
          this.uri = false;
        }
        if (val.includes("uv")) {
          this.uv = true;
        } else {
          this.uv = false;
        }
        if (val.includes("ipCount")) {
          this.ipCount = true;
        } else {
          this.ipCount = false;
        }
        if (val.includes("exitCount")) {
          this.exitCount = true;
        } else {
          this.exitCount = false;
        }

        if (val.includes("avgVisitTime")) {
          this.avgVisitTime = true;
        } else {
          this.avgVisitTime = false;
        }
        if (val.includes("avgVisitTime")) {
          this.avgVisitTime = true;
        } else {
          this.avgVisitTime = false;
        }
        if (val.includes("exitRate")) {
          this.exitRate = true;
        } else {
          this.exitRate = false;
        }
        if (val.includes("downPvCount")) {
          this.downPvCount = true;
        } else {
          this.downPvCount = false;
        }
        if (val.includes("entryCount")) {
          this.entryCount = true;
        } else {
          this.entryCount = false;
        }
      }
    },
    // 测试区域地图事件
    fetchDataVApi(rows, list) {
      let mapCode = "450000_full";
      provinceCode.map((item) => {
        if (item.name == rows.province) {
          mapCode = item.adcode + "_full";
        }
      });
      let cityList = [];
      let maxList = [];
      list.map((item) => {
        let params = {
          name: item.city + "市",
          value: item.visitCount,
          visitCountRate: item.visitCountRate || 0,
        };
        cityList.push(params);
        maxList.push(item.visitCount);
      });
      let maxValue =
        maxList.sort(function (a, b) {
          return b - a;
        })[0] || 200;
      fetch(`https://geo.datav.aliyun.com/areas_v3/bound/${mapCode}.json`)
        .then((response) => response.json())
        .then((data) => {
          this.mapContainerEvent(data, cityList, maxValue);
        });
    },
    mapContainerEvent(data, cityList, maxValue) {
      echarts.registerMap("cityCode", data);
      var areaChartMap = echarts.init(document.getElementById("areaCityMap"));
      var option = {
        visualMap: {
          min: 0,
          max: maxValue,
          realtime: false,
          calculable: true,
          inRange: {
            // color: ["lightskyblue", "yellow", "orangered"],
            color: ["#fff", "#2c7be5"],
          },
        },
        grid: {
          top: 0,
          left: "0%",

          containLabel: true,
        },
        geo: {
          aspectScale: 0.75,
          zoom: 1.1,
        },
        tooltip: {
          formatter(params) {
            let visitCountRate = 0;
            if (params.data) {
              visitCountRate = params.data.visitCountRate;
            }
            let htmlStr = `
                <div style="padding:10px;">
                  <div style='font-size:14px;'> ${params.name}</div>
                  <p style='text-align:left;margin-top:10px;'>
                    访问次数：${params.value || 0}<br/>
                    访问占比：${visitCountRate || 0}<br/>
                  </p>
                </div>
                `;
            return htmlStr;
          },
        },
        series: [
          {
            name: "地图",
            type: "map",
            map: "cityCode",
            label: {
              show: true,
              textStyle: {
                fontSize: 8,
                position: "insideTop",
              },
            },

            data: cityList,
            // data: [
            //   { name: "钦州市", value: 22001 },
            //   { name: "河池市", value: 17001 },
            //   { name: "北海市", value: 12001 },
            //   { name: "防城港市", value: 2001 },
            // ],
          },
        ],
      };
      areaChartMap.setOption(option);
      window.addEventListener("resize", () => {
        areaChartMap.resize();
      });
    },
    totalApiEvent() {
      this.loadingRefresh = true;
      let params = copyObj(this.commonParams);
      params.uri = this.scopeRowData.uri;
      params.title = this.scopeRowData.title;
      getVisitOneUriTotalApi(params)
        .then((res) => {
          if (res.code == 200) {
            this.loadingRefresh = false;
            this.$refs.originView.originEvent(res.data, this.dateFlag);
            this.getCityTrend();
          } else {
            this.loadingRefresh = false;
          }
        })
        .catch(() => {
          this.loadingRefresh = false;
        });
    },
    getCityDetail() {
      let params = copyObj(this.commonParams);
      params.pageSize = this.pageSize;
      params.pageNum = this.currentPage;
      params.uriPath = this.scopeRowData.uri;
      params.needFuzzySearchUriPath = false;
      params.title = this.scopeRowData.title;
      getVisitUriDetailApi(params).then((res) => {
        if (res.code == 200) {
          this.vistedTableData = res.data.rows;
          this.total = res.data.total;
        }
      });
    },
    // 趋势接口
    getCityTrend() {
      let params = copyObj(this.commonParams);
      params.uri = this.scopeRowData.uri;
      params.title = this.scopeRowData.title;
      this.loadingSecond = true;
      getVisitOneUriTrendApi(params)
        .then((res) => {
          if (res.code == 200) {
            this.loadingSecond = false;
            this.trenListChart = res.data || [];
            //   表格数据
            this.vistedTableData = copyObj(res.data) || [];

            this.total = this.vistedTableData.length || 0;
            this.filterEvent();
          }else{
            this.loadingSecond = false;
          }
        })
        .catch(() => {
          this.loadingSecond = false;
        });
    },
    filterEvent() {
      this.pv = [];
      this.uv = [];
      this.visitCount = [];
      this.ipCount = [];
      this.exitCount = [];
      this.statTime = [];
      for (let i = 0; i < this.trenListChart.length; i++) {
        for (let j = 0; j < this.headLege.length; j++) {
          if (this.headLege[j] == "访问次数") {
            this.visitCount.push(this.trenListChart[i].visitCount);
          }
          if (this.headLege[j] == "浏览量") {
            this.pv.push(this.trenListChart[i].pv);
          }
          if (this.headLege[j] == "访客数") {
            this.uv.push(this.trenListChart[i].uv);
          }
          if (this.headLege[j] == "IP数") {
            this.ipCount.push(this.trenListChart[i].ipCount);
          }
          if (this.headLege[j] == "退出页") {
            this.exitCount.push(this.trenListChart[i].exitCount);
          }
        }
        this.statTime.push(this.trenListChart[i].statTime);
      }
      if (this.vistedTableData.length > 1) {
        this.$nextTick(() => {
          this.countLineEcharts();
        });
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
          left: "10%",
          right: "2%",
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
          data: this.statTime,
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
            name: "退出页",
            type: "line",
            itemStyle: {
              normal: {
                color: this.cologStyle.$exitCount,
              },
            },
            lineStyle: {
              width: 3,
            },
            data: this.exitCount,
          },
        ],
      };
      this.countLineChart.setOption(option);
      window.addEventListener("resize", () => {
        this.countLineChart && this.countLineChart.resize();
      });
    },

    setFilterBarParams(val, dateFlag) {
      this.filterBarParams = copyObj(val);
      this.dateFlag = dateFlag;
    },
  },
};
</script>

<style lang="scss" scoped>
// @import "~@/styles/components/el-checkbox.scss";
@import "~@/styles/components/custom-select.scss";
::v-deep {
  @import "~@/styles/components/el-pagination.scss";
}
::v-deep {
  .el-radio-button--mini .el-radio-button__inner {
    height: 30px;
  }
  .el-dialog {
    border-radius: 6px;
  }
  .el-dialog__headerbtn {
    top: 15px;
  }
  .el-dialog__header {
    padding: 0 !important;
    border-radius: 6px;
  }

  .el-dialog__body {
    padding: 0;
    background-color: #eef4fd;
    border-radius: 6px;
  }
}

.setSpace {
  margin-bottom: 8px;
  margin-left: 25px;
}
.setBody {
  margin-bottom: 8px;
}
.mapTable {
  width: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>
