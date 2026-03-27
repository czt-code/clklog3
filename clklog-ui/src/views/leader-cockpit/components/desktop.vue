<template>
  <div class="documentation-container" style="white-space: nowrap">
    <div class="headerFilter" id="headerFilter">
      <div id="tabBar">
        <div class="TopFilter setFilter" style="position: relative; border-bottom: none" :style="device == 'mobile'
            ? 'width:100%;justify-content:center;'
            : 'width : calc(100% - 210px); position: relative;border-bottom: none;'
          ">
          <div style="display: flex; padding-left: 50px; align-items: center" v-if="device != 'mobile'">
            <div>项目名称：</div>
            <div>{{ filterProjectEvent(projectName) }}</div>
            <!-- 日期 -->
            <div id="calendar">
              <div style="display: flex">
                <div class="accumulate_title" style="
                    padding-left: 20px;
                    line-height: 30px;
                    margin-left: 50px;
                  ">
                  截止时间：
                </div>
                <div>
                  <el-date-picker v-model="checkDateTime" align="right" type="date" placeholder="选择日期"
                    :picker-options="pickerOptions" @change="checkDateEvent" value-format="yyyy-MM-dd"
                    style="width: 250px; height: 30px">
                  </el-date-picker>
                </div>
              </div>
            </div>
          </div>

          <div style="display: flex; align-items: center; justify-content: center">
            <div :style="device != 'mobile' ? 'padding-right:110px' : 'padding-right:0;'
              ">
              累计数据统计时间：{{ filterUpdateTime(totalFlowDetail.statTime) }}
            </div>
            <el-button icon="el-icon-refresh-right" class="zc_btn zc_refreshApi" v-loading="loadingApi"
              @click="resetApiList" element-loading-spinner="el-icon-loading"
              element-loading-background="#fff">刷新</el-button>
          </div>
        </div>
      </div>
    </div>
    <div class="public-block">
      <!-- 第一列 -->
      <div class="block_online">
        <!-- 累计用户总数 -->
        <div class="SourceWebsite block-main public-hoverItem" style="width: calc(50% - 10px)">
          <div>
            <div class="accumulate_title">用户数</div>
            <div class="accumulate_num">
              {{ totalFlowDetail.uvCount || "--" }}
              <div class="colFont">累计</div>
            </div>
          </div>
          <div class="block-index-form">
            <el-table v-loading="tableLoading" :data="dataListBlock" :cell-style="tableHeaderColor"
              class="public-radius" style="width: 100%">
              <el-table-column align="left" prop="sourcesite" :show-overflow-tooltip="true">
                <template slot-scope="{ row }">
                  <el-popover placement="bottom-start" width="180" trigger="hover" class="popImg">
                    <div style="padding: 5px; font-size: 12px">
                      {{ row.statDate }}
                    </div>
                    <div class="icon-question" slot="reference" style="cursor: pointer">
                      {{ filterLable(row.timeType) }}
                    </div>
                  </el-popover>
                </template>
              </el-table-column>

              <el-table-column v-for="(item, index) in allChaneList" :label="item.displayName" :key="index"
                align="center">
                <template slot-scope="{ row }">
                  <div>
                    {{ filterChannelEvent(row.rows, "uvCount", item) || 0 }}
                  </div>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </div>
        <!-- 累计访问总次数  -->
        <div class="SourceWebsite block-main public-hoverItem" style="width: calc(50% - 10px)">
          <div>
            <div class="accumulate_title">访问次数</div>
            <div class="accumulate_num">
              {{ totalFlowDetail.visitCount || "--" }}
              <div class="colFont">累计</div>
            </div>
          </div>
          <div class="block-index-form">
            <el-table :data="dataListBlock" :cell-style="tableHeaderColor" class="public-radius" style="width: 100%"
              v-loading="tableLoading">
              <el-table-column align="left" prop="sourcesite" label="" :show-overflow-tooltip="true">
                <template slot-scope="{ row }">
                  <el-popover placement="bottom-start" width="180" trigger="hover" class="popImg">
                    <div style="padding: 5px; font-size: 12px">
                      {{ row.statDate }}
                    </div>
                    <div class="icon-question" slot="reference" style="cursor: pointer">
                      {{ filterLable(row.timeType) }}
                    </div>
                  </el-popover>
                </template>
              </el-table-column>
              <el-table-column v-for="(item, index) in allChaneList" :label="item.displayName" :key="index"
                align="center">
                <template slot-scope="{ row }">
                  <div>
                    {{ filterChannelEvent(row.rows, "visitCount", item) || 0 }}
                  </div>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </div>
      </div>
      <!-- 第二例 -->
      <div class="block_online" style="margin-top: 20px">
        <div class="SourceWebsite block-main public-hoverItem" style="width: calc(50% - 10px)">
          <div>
            <div class="accumulate_title">访客数</div>
            <div class="accumulate_num">
              {{ totalFlowDetail.uv || "--" }}
              <div class="colFont">累计</div>
            </div>
          </div>
          <!-- 访客总数 -->
          <div class="block-index-form">
            <el-table v-loading="tableLoading" :data="dataListBlock" :cell-style="tableHeaderColor"
              class="public-radius" style="width: 100%">
              <el-table-column align="left" prop="sourcesite" label="" :show-overflow-tooltip="true">
                <template slot-scope="{ row }">
                  <el-popover placement="bottom-start" width="180" trigger="hover" class="popImg">
                    <div style="padding: 5px; font-size: 12px">
                      {{ row.statDate }}
                    </div>
                    <div class="icon-question" slot="reference" style="cursor: pointer">
                      {{ filterLable(row.timeType) }}
                    </div>
                  </el-popover>
                </template>
              </el-table-column>

              <el-table-column v-for="(item, index) in allChaneList" :label="item.displayName" :key="index"
                align="center">
                <template slot-scope="{ row }">
                  <div>
                    {{ filterChannelEvent(row.rows, "uv", item) || 0 }}
                  </div>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </div>
        <!-- 新访客数 -->
        <div class="SourceWebsite block-main public-hoverItem" style="width: calc(50% - 10px)">
          <div>
            <div class="accumulate_title">新访客数</div>
            <div class="accumulate_num">
              {{ totalFlowDetail.newUv || "--" }}
              <div class="colFont">累计</div>
            </div>
          </div>
          <div class="block-index-form">
            <el-table v-loading="tableLoading" :data="dataListBlock" :cell-style="tableHeaderColor"
              class="public-radius" style="width: 100%">
              <el-table-column align="left" prop="sourcesite" label="" :show-overflow-tooltip="true">
                <template slot-scope="{ row }">
                  <el-popover placement="bottom-start" width="180" trigger="hover" class="popImg">
                    <div style="padding: 5px; font-size: 12px">
                      {{ row.statDate }}
                    </div>
                    <div class="icon-question" slot="reference" style="cursor: pointer">
                      {{ filterLable(row.timeType) }}
                    </div>
                  </el-popover>
                </template>
              </el-table-column>
              <el-table-column v-for="(item, index) in allChaneList" :label="item.displayName" :key="index"
                align="center">
                <template slot-scope="{ row }">
                  <div>
                    {{ filterChannelEvent(row.rows, "newUv", item) || 0 }}
                  </div>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </div>
      </div>
      <!-- 第三列 -->
      <div class="block_online" style="margin-top: 20px">
        <div class="SourceWebsite block-main public-hoverItem" style="width: calc(40% - 10px)">
          <div>
            <div class="accumulate_title">平均访问页数</div>
            <div class="accumulate_num">
              {{ totalFlowDetail.avgPv | averageRules }}
            </div>
          </div>
          <div class="block-index-form">
            <el-table :data="dataListBlock" :cell-style="tableHeaderColor" class="public-radius" style="width: 100%"
              v-loading="tableLoading">
              <el-table-column align="left" prop="sourcesite" label="" :show-overflow-tooltip="true">
                <template slot-scope="{ row }">
                  <el-popover placement="bottom-start" width="180" trigger="hover" class="popImg">
                    <div style="padding: 5px; font-size: 12px">
                      {{ row.statDate }}
                    </div>
                    <div class="icon-question" slot="reference" style="cursor: pointer">
                      {{ filterLable(row.timeType) }}
                    </div>
                  </el-popover>
                </template>
              </el-table-column>
              <el-table-column v-for="(item, index) in deleteSumEvent(allChaneList)" :label="item.displayName"
                :key="index" align="center">
                <template slot-scope="{ row }">
                  <div>
                    {{ filterChannelEvent(row.rows, "avgPv", item) || 0 }}
                  </div>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </div>
        <div class="SourceWebsite block-main public-hoverItem" style="width: calc(60% - 10px)">
          <div>
            <div class="accumulate_title">平均访问时长</div>
            <div class="accumulate_num">
              {{ totalFlowDetail.avgVisitTime | formatTime }}
            </div>
          </div>
          <div class="block-index-form">
            <el-table :data="dataListBlock" :cell-style="tableHeaderColor" class="public-radius" style="width: 100%"
              v-loading="tableLoading">
              <el-table-column align="left" prop="sourcesite" label="" :show-overflow-tooltip="true">
                <template slot-scope="{ row }">
                  <el-popover placement="bottom-start" width="180" trigger="hover" class="popImg">
                    <div style="padding: 5px; font-size: 12px">
                      {{ row.statDate }}
                    </div>
                    <div class="icon-question" slot="reference" style="cursor: pointer">
                      {{ filterLable(row.timeType) }}
                    </div>
                  </el-popover>
                </template>
              </el-table-column>
              <el-table-column v-for="(item, index) in deleteSumEvent(allChaneList)" :label="item.displayName"
                :key="index" align="center">
                <template slot-scope="{ row }">
                  <div>
                    {{
                      filterChannelEvent(row.rows, "avgVisitTime", item) || 0
                    }}
                  </div>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </div>
      </div>
      <!-- echarts -->
      <div class="block_online" style="margin-top: 20px" v-loading="loadingEchart">
        <div class="SourceWebsite block-main public-hoverItem" style="width: 100%">
          <div style="display: flex; justify-content: space-between">
            <div class="accumulate_title">活跃用户数据</div>
            <div>
              <el-radio-group size="mini" v-model="timeFlag" style="font-size: 13px; height: 30px; padding-left: 20px"
                @change="changeDateEvent">
                <!-- <el-radio-button label="hour">按时</el-radio-button> -->
                <el-radio-button label="day">按日</el-radio-button>
                <el-radio-button label="week">按周</el-radio-button>
                <el-radio-button label="month">按月</el-radio-button>
              </el-radio-group>
            </div>
          </div>

          <div id="countLine" style="width: 95%; height: 600px; margin-top: 20px"></div>

          <div class="block-index-form">
            <el-table :data="activeList" :cell-style="tableHeaderColor" :header-cell-style="{
              textAlign: 'center',
              background: '#f7fafe ',
            }" class="public-radius" style="width: 100%" border>
              <el-table-column label="时间" align="center" prop="statTime"></el-table-column>
              <el-table-column label="用户总数" align="center">
                <template slot-scope="{ row }">
                  {{ row.uvCount || 0 }}
                </template>
              </el-table-column>
              <el-table-column label="新用户数" align="center">
                <template slot-scope="{ row }">
                  {{ row.newCount || 0 }}
                </template>
              </el-table-column>
              <el-table-column label="老用户数" align="center">
                <template slot-scope="{ row }">
                  {{ row.historyCount || 0 }}
                </template>
              </el-table-column>
              <el-table-column :label="activeCountLabel" align="center" prop="activeCount">
                <template slot-scope="{ row }">
                  {{ row.activeCount || 0 }}
                </template>
              </el-table-column>
            </el-table>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { getVisitorActiveTrendApi } from "@/api/trackingapi/visitor";
import { getChannelOverviewApi } from "@/api/trackingapi/channel";
import { mapState } from "vuex";
import { copyObj } from "@/utils/copy";
import echarts from "echarts";
export default {
  data() {
    return {
      pickerOptions: {
        disabledDate(time) {
          return time.getTime() > Date.now();
        },
        shortcuts: [
          {
            text: "今天",
            onClick(picker) {
              picker.$emit("pick", new Date());
            },
          },
          {
            text: "昨天",
            onClick(picker) {
              const date = new Date();
              date.setTime(date.getTime() - 3600 * 1000 * 24);
              picker.$emit("pick", date);
            },
          },
          {
            text: "一周前",
            onClick(picker) {
              const date = new Date();
              date.setTime(date.getTime() - 3600 * 1000 * 24 * 7);
              picker.$emit("pick", date);
            },
          },
        ],
      },

      checkDateTime: this.$options.filters.todateFunc(),
      dataListBlock: [],
      activeList: [],
      totalFlowDetail: {}, //总计
      uvTotal: [],
      activeCount: [],
      startTime: [],
      tableLoading: false,
      timeFlag: "month",
      // statTime: this.getPrevious12Months(),
      statTime: this.$options.filters.getTwelveMonthsAgoFirstDay(
        this.$options.filters.todateFunc()
      ),
      endTime: this.$options.filters.todateFunc(),
      loadingApi: false,
      loadingEchart: false,
    };
  },
  computed: {
    ...mapState({
      sidebar: (state) => state.app.sidebar,
      device: (state) => state.app.device,
      showSettings: (state) => state.settings.showSettings,
      needTagsView: (state) => state.settings.tagsView,
      fixedHeader: (state) => state.settings.fixedHeader,
    }),
    projectName() {
      return this.$store.getters.projectName;
    },
    allChaneList() {
      let chaneTypeList = copyObj(this.$store.getters.channelList);
      chaneTypeList.map((item) => {
        if (item.displayName == "全部") {
          item.displayName = "总计";
          item.id = "总计";
        }
      });
      return chaneTypeList;
    },
    // 根据时间类型动态生成活跃数标签
    activeCountLabel() {
      switch (this.timeFlag) {
        case "day":
          return "日活跃数";
        case "week":
          return "周活跃数";
        case "month":
          return "月活跃数";
        default:
          return "月活跃数";
      }
    },
  },
  watch: {
    projectName() {
      this.getChannelDetail();
      this.getActiveList();
    },
  },
  mounted() {
    this.getChannelDetail();
    this.getActiveList();
  },
  methods: {
    filterUpdateTime(dateRangeString) {
      const regex =
        /(\d{4}-\d{2}-\d{2})~(\d{4}-\d{2}-\d{2}) \d{2}:\d{2}:\d{2}\.\d/;
      let match = "";
      if (dateRangeString) {
        match = dateRangeString.match(regex) || "";
      }
      if (match) {
        const startDate = match[1];
        const endDate = match[2];
        return `${startDate} ~ ${endDate}`;
      } else {
        return dateRangeString || "--";
      }
    },
    resetApiList() {
      this.loadingApi = true;
      this.getChannelDetail();
      this.getActiveList();
      setTimeout(() => {
        this.loadingApi = false;
      }, 1000);
    },
    checkDateEvent(val) {
      if (val) {
        this.endTime = val;
        switch (this.timeFlag) {
          case "month":
            this.statTime = this.$options.filters.getTwelveMonthsAgoFirstDay(
              this.endTime
            );
            break;
          case "week":
            let todat = this.$options.filters.get3WeekdaysFromDate(
              this.endTime
            );
            this.statTime = this.$options.filters.formatDateYMD(
              new Date(todat)
            );
            break;
          case "day":
            this.statTime = this.$options.filters.getThirtyDaysAgo(
              this.endTime
            );
            break;
        }
        this.getActiveList();
        this.getChannelDetail();
      }
    },
    changeDateEvent(val) {
      this.timeFlag = val;
      switch (val) {
        case "month":
          this.statTime = this.$options.filters.getTwelveMonthsAgoFirstDay(
            this.endTime
          );
          break;
        case "week":
          let todat = this.$options.filters.get3WeekdaysFromDate(this.endTime);
          this.statTime = this.$options.filters.formatDateYMD(new Date(todat));
          break;
        case "day":
          this.statTime = this.$options.filters.getThirtyDaysAgo(this.endTime);
          break;
      }
      this.getActiveList();
    },
    getPrevious12Months() {
      var today = new Date();
      var currentMonth = today.getMonth();
      var currentYear = today.getFullYear();
      var previousYear = currentYear - 1;
      var previousMonth = (currentMonth + 12) % 12;
      return (
        previousYear +
        "-" +
        (previousMonth + 1 < 10
          ? "0" + (previousMonth + 1)
          : previousMonth + 1) +
        "-" +
        "01"
      );
    },
    getActiveList() {
      this.loadingEchart = true;
      let params = {
        projectName: this.projectName,
        startTime: this.statTime,
        endTime: this.endTime,
        timeType: this.timeFlag,
      };

      getVisitorActiveTrendApi(params)
        .then((res) => {
          if (res.code == 200) {
            this.loadingEchart = false;
            this.uvTotal = [];
            this.activeCount = [];
            this.startTime = [];
            this.activeList = copyObj(res.data).reverse();
            res.data.map((item) => {
              this.startTime.push(item.statTime || 0);
              this.uvTotal.push(item.uvCount || 0);
              this.activeCount.push(item.activeCount || 0);
            });
            this.countLineEcharts();
          }
        })
        .catch(() => {
          this.loadingEchart = true;
        });
    },
    filterProjectEvent(code) {
      let projectList = JSON.parse(localStorage.getItem("projectList"));
      for (let i = 0; i < projectList.length; i++) {
        if (projectList[i].projectName == code) {
          return projectList[i].projectDisplayName;
        }
      }
    },
    deleteSumEvent(allChaneList) {
      let channelList = allChaneList.filter(
        (item) => item.displayName != "总计"
      );
      return channelList;
    },
    totalSumEvent(array, name) {
      if (array) {
        let totals = array.filter((item) => item.channel == "全部") || 0;
        return totals ? totals[0][name] : 0;
      } else {
        return 0;
      }
    },
    filterChannelEvent(array, name, channel) {
      if (channel.displayName == "总计") {
        if (name == "uvCount") {
          // return array.reduce((acc, curr) => acc + curr.uvCount, 0);
          if (array.length > 0) {
            let totals = array.filter((item) => item.channel == "全部") || 0;
            return totals ? totals[0][name] : 0;
          } else {
            return 0;
          }
        } else if (name == "visitCount") {
          if (array.length > 0) {
            let totals = array.filter((item) => item.channel == "全部") || 0;
            return totals ? totals[0][name] : 0;
          } else {
            return 0;
          }
        } else if (name == "uv") {
          // this.totalSumEvent(array, name);
          if (array.length > 0) {
            let totals = array.filter((item) => item.channel == "全部") || 0;
            return totals ? totals[0][name] : 0;
          } else {
            return 0;
          }
        } else if (name == "newUv") {
          if (array.length > 0) {
            let totals = array.filter((item) => item.channel == "全部") || 0;
            return totals ? totals[0][name] : 0;
          } else {
            return 0;
          }
        }
        return;
      }

      for (let i = 0; i < array.length; i++) {
        if (array[i].channel == channel.displayName) {
          if (name == "uvCount") {
            return array[i].uvCount;
          } else if (name == "visitCount") {
            return array[i].visitCount;
          } else if (name == "uv") {
            return array[i].uv;
          } else if (name == "newUv") {
            return array[i].newUv;
          } else if (name == "avgVisitTime") {
            return this.$options.filters.formatTime(array[i].avgVisitTime);
          } else if (name == "avgPv") {
            return this.$options.filters.averageRulesTable(array[i].avgPv);
          }
        }
      }
    },

    filterLable(lable) {
      switch (lable) {
        case "currentWeek":
          return "本周";
        case "previousWeek":
          return "上周";
        case "currentMonth":
          return "本月";
        case "previousMonth":
          return "上月";
        case "currentYear":
          return "本年";
        case "previousYear":
          return "上年";
      }
    },
    tableHeaderColor({ row, column, rowIndex, columnIndex }) {
      if (columnIndex === 0) {
        return "text-align:left";
      } else {
        return "text-align:center";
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
          left: "5%",
          right: "0",
          top: "10%",
          bottom: "10%",
          containLabel: true,
        },

        dataZoom: [
          {
            type: "inside",
            startValue: 0,
            endValue: 13,
            minValueSpan: 10,
            zoomOnMouseWheel: false,
            moveOnMouseWheel: true,
            moveOnMouseMove: true,
          },
        ],

        xAxis: {
          type: "category",
          data: this.startTime,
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
            data: this.activeCount,
            name: this.activeCountLabel,
            type: "line",
            color: "#2c7be5",
          },
          {
            data: this.uvTotal,
            type: "line",
            name: "用户总数",
            color: "#FFDE84",
          },
        ],
      };
      this.countLineChart.setOption(option);
      window.addEventListener("resize", () => {
        this.countLineChart && this.countLineChart.resize();
      });
    },
    getChannelDetail() {
      let params = {
        projectName: this.projectName,
        endTime: this.endTime,
      };
      this.tableLoading = true;
      getChannelOverviewApi(params).then((res) => {
        if (res.code == 200) {
          this.tableLoading = false;
          this.dataListBlock = res.data.rows;
          this.totalFlowDetail = res.data.totalFlowDetail;
        } else {
          this.tableLoading = false;
        }
      });
    },
  },
};
</script>

<style lang="scss" scoped>
@import "~@/styles/components/TopFilter.scss";

::v-deep {
  .el-range-editor--medium .el-range-input {
    font-size: 13px;
  }

  .el-date-editor .el-range__icon {
    font-size: 13px;
    line-height: 25px;
  }

  .el-range-editor--medium .el-range-separator {
    font-size: 13px;
    line-height: 25px;
  }

  .el-input__prefix {
    top: -2px;
  }

  .el-input--medium .el-input__inner {
    height: 30px;
    line-height: 30px;
  }
}

.headerFilter {
  height: 60px;
  color: #194580;
  font-size: 13px;
  background: #fff;

  #tabBar {
    position: fixed;
    width: 100%;
    z-index: 999;
    background: #fff;
  }

  .setFilter {
    position: relative;
    display: flex;
    align-items: center;
    justify-content: space-between;
    flex-wrap: nowrap !important;
    overflow-x: auto;
  }
}

.block_online {
  display: flex;
  width: 100%;
  justify-content: space-between;
}

.public-block {
  .accumulate_title {
    font-size: 14px;
    font-weight: 600;
  }

  .accumulate_num {
    color: #2c7be5;
    margin-top: 10px;
    font-size: 15px;
    font-weight: 600;
    display: flex;

    .colFont {
      font-size: 13px;
      color: #3b3c3e;
      margin-left: 5px;
      font-weight: 400;
      align-items: center;
    }
  }

  .block-index-form {
    margin-top: 10px;
  }
}
</style>
