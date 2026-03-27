<template>
  <div
    class="documentation-container"
    style="white-space: nowrap; box-sizing: border-box"
  >
    <div class="headerFilter" id="headerFilter">
      <div id="tabBar">
        <div
          class="TopFilter setFilter"
          id="setFilter"
          style="
            position: relative;
            border-bottom: none;
            padding-left: 20px;
            padding-right: 20px;
            flex-wrap: wrap;
            display: flex;
            flex-direction: column;
          "
        >
          <div style="display: flex; align-items: center">
            <div
              style="
                margin-right: 0;
                line-height: 30px;
                width: 30vw;
                text-align: left;
              "
            >
              {{ filterProjectEvent(projectName) }}
            </div>
            <!-- 日历 -->
            <div id="calendar">
              <div
                style="
                  display: flex;
                  align-items: center;
                  width: calc(100vw - 30vw - 60px);
                  text-align: right;
                "
              >
                <div class="accumulate_title" style="line-height: 30px">
                  截止时间：
                </div>
                <div>
                  <el-date-picker
                    v-model="checkDateTime"
                    align="right"
                    type="date"
                    placeholder="选择日期"
                    @change="checkDateEvent"
                    value-format="yyyy-MM-dd"
                    style="width: 150px; height: 30px"
                  >
                  </el-date-picker>
                </div>
              </div>
            </div>
          </div>

          <!-- 换行1 -->
          <div id="timeFlag" style="width: 60vw">
            累计数据统计时间：{{ filterUpdateTime(totalFlowDetail.statTime) }}
          </div>
        </div>
      </div>
    </div>

    <div class="public-block" style="box-sizing: border-box">
      <div class="block_online">
        <div v-loading="tableLoading" class="block-main public-hoverItem">
          <div>
            <div class="accumulate_title">用户数</div>
            <div class="accumulate_num">
              {{ totalFlowDetail.uvCount }}
              <div class="colFont">累计</div>
            </div>
          </div>
          <!-- 本周月 -->
          <div class="col_warry">
            <div class="col_item setSpace">
              <div class="arrange">本周</div>
              <div class="arrange totalNum">
                {{ filterNumEvent("currentWeek", "uvCount") || "--" }}
              </div>
            </div>
            <div class="col_item setSpace">
              <div class="arrange">本月</div>
              <div class="arrange totalNum">
                {{ filterNumEvent("currentMonth", "uvCount") || "--" }}
              </div>
            </div>
            <div class="col_item setSpace">
              <div class="arrange">本年</div>
              <div class="arrange totalNum">
                {{ filterNumEvent("currentYear", "uvCount") || "--" }}
              </div>
            </div>
          </div>
          <!-- 上周月 -->
          <div class="col_warry">
            <div class="col_item setSpace">
              <div class="arrange">上周</div>
              <div class="arrange totalNum">
                {{ filterNumEvent("previousWeek", "uvCount") || "--" }}
              </div>
            </div>
            <div class="col_item setSpace">
              <div class="arrange">上月</div>
              <div class="arrange totalNum">
                {{ filterNumEvent("previousMonth", "uvCount") || "--" }}
              </div>
            </div>
            <div class="col_item setSpace">
              <div class="arrange">上年</div>
              <div class="arrange totalNum">
                {{ filterNumEvent("previousYear", "uvCount") || "--" }}
              </div>
            </div>
          </div>
        </div>
      </div>
      <div class="block_online">
        <div v-loading="tableLoading" class="block-main public-hoverItem">
          <div>
            <div class="accumulate_title">访问次数</div>
            <div class="accumulate_num">
              {{ totalFlowDetail.visitCount }}
              <div class="colFont">累计</div>
            </div>
          </div>

          <!-- 本周月 -->
          <div class="col_warry">
            <div class="col_item setSpace">
              <div class="arrange">本周</div>
              <div class="arrange totalNum">
                {{ filterNumEvent("currentWeek", "visitCount") || "--" }}
              </div>
            </div>
            <div class="col_item setSpace">
              <div class="arrange">本月</div>
              <div class="arrange totalNum">
                {{ filterNumEvent("currentMonth", "visitCount") || "--" }}
              </div>
            </div>
            <div class="col_item setSpace">
              <div class="arrange">本年</div>
              <div class="arrange totalNum">
                {{ filterNumEvent("currentYear", "visitCount") || "--" }}
              </div>
            </div>
          </div>
          <!-- 上周月 -->
          <div class="col_warry">
            <div class="col_item setSpace">
              <div class="arrange">上周</div>
              <div class="arrange totalNum">
                {{ filterNumEvent("previousWeek", "visitCount") || "--" }}
              </div>
            </div>
            <div class="col_item setSpace">
              <div class="arrange">上月</div>
              <div class="arrange totalNum">
                {{ filterNumEvent("previousMonth", "visitCount") || "--" }}
              </div>
            </div>
            <div class="col_item setSpace">
              <div class="arrange">上年</div>
              <div class="arrange totalNum">
                {{ filterNumEvent("previousYear", "visitCount") || "--" }}
              </div>
            </div>
          </div>
        </div>
      </div>
      <!-- 访客总数 -->
      <div class="block_online">
        <div v-loading="tableLoading" class="block-main public-hoverItem">
          <div>
            <div class="accumulate_title">访客数</div>
            <div class="accumulate_num">
              {{ totalFlowDetail.uv }}
              <div class="colFont">累计</div>
            </div>
          </div>
          <!-- 本周月 -->
          <div class="col_warry">
            <div class="col_item">
              <div class="arrange"></div>
              <div class="arrange">总计</div>
              <div class="arrange">新用户</div>
            </div>
            <div class="col_item setSpace">
              <div class="arrange">本周</div>
              <div class="arrange totalNum">
                {{ filterNumEvent("currentWeek", "uv") || "--" }}
              </div>
              <div class="arrange">
                {{ filterNumEvent("currentWeek", "newUv") || "--" }}
              </div>
            </div>
            <div class="col_item setSpace">
              <div class="arrange">本月</div>
              <div class="arrange totalNum">
                {{ filterNumEvent("currentMonth", "uv") || "--" }}
              </div>
              <div class="arrange">
                {{ filterNumEvent("currentMonth", "newUv") || "--" }}
              </div>
            </div>
            <div class="col_item setSpace">
              <div class="arrange">本年</div>
              <div class="arrange totalNum">
                {{ filterNumEvent("currentYear", "uv") || "--" }}
              </div>
              <div class="arrange">
                {{ filterNumEvent("currentYear", "newUv") || "--" }}
              </div>
            </div>
          </div>
          <!-- 上周月 -->
          <div class="col_warry">
            <div class="col_item">
              <div class="arrange"></div>
              <div class="arrange">总计</div>
              <div class="arrange">新用户</div>
            </div>
            <div class="col_item setSpace">
              <div class="arrange">上周</div>
              <div class="arrange totalNum">
                {{ filterNumEvent("previousWeek", "uv") || "--" }}
              </div>
              <div class="arrange">
                {{ filterNumEvent("previousWeek", "newUv") || "--" }}
              </div>
            </div>
            <div class="col_item setSpace">
              <div class="arrange">上月</div>
              <div class="arrange totalNum">
                {{ filterNumEvent("previousMonth", "uv") || "--" }}
              </div>
              <div class="arrange">
                {{ filterNumEvent("previousMonth", "newUv") || "--" }}
              </div>
            </div>
            <div class="col_item setSpace">
              <div class="arrange">上年</div>
              <div class="arrange totalNum">
                {{ filterNumEvent("previousYear", "uv") || "--" }}
              </div>
              <div class="arrange">
                {{ filterNumEvent("previousYear", "newUv") || "--" }}
              </div>
            </div>
          </div>
        </div>
      </div>
      <div class="block_online">
        <div v-loading="tableLoading" class="block-main public-hoverItem">
          <div>
            <div class="accumulate_title">平均访问时长</div>
            <div class="accumulate_num">
              {{ totalFlowDetail.avgVisitTime | formatTime }}
            </div>
            <div>
              <!-- 本周月 -->
              <div class="col_warry">
                <div class="col_item">
                  <div class="arrange">本周</div>
                  <div class="arrange totalNum">
                    {{ filterNumEvent("currentWeek", "avgVisitTime") || "--" }}
                  </div>
                </div>
                <div class="col_item setSpace">
                  <div class="arrange">本月</div>
                  <div class="arrange totalNum">
                    {{ filterNumEvent("currentMonth", "avgVisitTime") || "--" }}
                  </div>
                </div>
                <div class="col_item setSpace">
                  <div class="arrange">本年</div>
                  <div class="arrange totalNum">
                    {{ filterNumEvent("currentYear", "avgVisitTime") || "--" }}
                  </div>
                </div>
              </div>
              <!-- 上周月 -->
              <div class="col_warry">
                <div class="col_item">
                  <div class="arrange">上周</div>
                  <div class="arrange totalNum">
                    {{ filterNumEvent("previousWeek", "avgVisitTime") || "--" }}
                  </div>
                </div>
                <div class="col_item setSpace">
                  <div class="arrange">上月</div>
                  <div class="arrange totalNum">
                    {{
                      filterNumEvent("previousMonth", "avgVisitTime") || "--"
                    }}
                  </div>
                </div>
                <div class="col_item setSpace">
                  <div class="arrange">上年</div>
                  <div class="arrange totalNum">
                    {{ filterNumEvent("previousYear", "avgVisitTime") || "--" }}
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
      <div class="block_online">
        <div v-loading="tableLoading" class="block-main public-hoverItem">
          <div>
            <div class="accumulate_title">平均访问页数</div>
            <div class="accumulate_num">
              {{ totalFlowDetail.avgPv | averageRulesTable }}
            </div>
          </div>
          <div>
            <div>
              <!-- 本周月 -->
              <div class="col_warry">
                <div class="col_item">
                  <div class="arrange">本周</div>
                  <div class="arrange totalNum">
                    {{ filterNumEvent("currentWeek", "avgPv") || "--" }}
                  </div>
                </div>
                <div class="col_item setSpace">
                  <div class="arrange">本月</div>
                  <div class="arrange totalNum">
                    {{ filterNumEvent("currentMonth", "avgPv") || "--" }}
                  </div>
                </div>
                <div class="col_item setSpace">
                  <div class="arrange">本年</div>
                  <div class="arrange totalNum">
                    {{ filterNumEvent("currentYear", "avgPv") || "--" }}
                  </div>
                </div>
              </div>
              <!-- 上周月 -->
              <div class="col_warry">
                <div class="col_item">
                  <div class="arrange">上周</div>
                  <div class="arrange totalNum">
                    {{ filterNumEvent("previousWeek", "avgPv") || "--" }}
                  </div>
                </div>
                <div class="col_item setSpace">
                  <div class="arrange">上月</div>
                  <div class="arrange totalNum">
                    {{ filterNumEvent("previousMonth", "avgPv") || "--" }}
                  </div>
                </div>
                <div class="col_item setSpace">
                  <div class="arrange">上年</div>
                  <div class="arrange totalNum">
                    {{ filterNumEvent("previousYear", "avgPv") || "--" }}
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 活跃用户 -->
      <div v-loading="loadingSecond" class="block_online">
        <div
          class="SourceWebsite block-main public-hoverItem"
          style="width: 100%; margin-bottom: 0"
        >
          <div
            style="
              display: flex;
              justify-content: space-between;
              align-items: center;
            "
          >
            <div class="accumulate_title">活跃用户数据</div>
            <div>
              <el-radio-group
                size="mini"
                v-model="timeFlag"
                style="font-size: 13px; height: 30px; padding-left: 20px"
                @change="changeDateEvent"
              >
                <!-- <el-radio-button label="hour">按时</el-radio-button> -->
                <el-radio-button label="day">按日</el-radio-button>
                <el-radio-button label="week">按周</el-radio-button>
                <el-radio-button label="month">按月</el-radio-button>
              </el-radio-group>
            </div>
          </div>

          <div
            id="countLine"
            style="width: 95%; height: 600px; margin-top: 20px"
          ></div>

          <div class="block-index-form">
            <el-table
              :data="activeList"
              :cell-style="tableHeaderColor"
              class="public-radius"
              style="width: 100%"
              border
            >
              <el-table-column
                label="时间"
                align="center"
                width="115px"
                prop="statTime"
              ></el-table-column>
              <el-table-column label="用户总数" align="center">
                <template slot-scope="{ row }">
                  {{ row.uvCount || 0 }}
                </template>
              </el-table-column>
              <el-table-column
                :label="activeCountLabel"
                align="center"
                prop="activeCount"
              >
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
      tableLoading: false,
      loadingSecond: false,
      dataListBlock: [],
      activeList: [],
      totalFlowDetail: {}, //总计
      uvTotal: [],
      activeCount: [],
      startTime: [],
      checkDateTime: this.$options.filters.todateFunc(),
      timeFlag: "month",
      statTime: this.$options.filters.getTwelveMonthsAgoFirstDay(
        this.$options.filters.todateFunc()
      ),
      endTime: this.$options.filters.todateFunc(),
      showDateFlag: false,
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
    this.$bus.$on("$downPage", (val) => {
      this.showDateFlag = true;
    });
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
    checkDateEvent(val) {
      if (val) {
        this.endTime = val;
        this.clickDate(this.timeFlag);
        this.getActiveList();
        this.getChannelDetail();
      }
    },
    mobileEvent() {
      this.showDateFlag = false;
    },
    clickDate(val) {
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
    },
    changeDateEvent(val) {
      this.timeFlag = val;
      this.clickDate(this.timeFlag);
      this.getActiveList();
    },
    getChannelDetail() {
      this.tableLoading = true;
      let params = {
        projectName: this.projectName,
        endTime: this.endTime,
      };
      getChannelOverviewApi(params)
        .then((res) => {
          if (res.code == 200) {
            this.tableLoading = false;
            this.dataListBlock = res.data.rows;
            this.totalFlowDetail = res.data.totalFlowDetail;
          } else {
            this.tableLoading = false;
          }
        })
        .catch(() => {
          this.tableLoading = false;
        });
    },
    getActiveList() {
      this.loadingSecond = true;
      let params = {
        projectName: this.projectName,
        startTime: this.statTime,
        endTime: this.endTime,
        timeType: this.timeFlag,
      };

      getVisitorActiveTrendApi(params)
        .then((res) => {
          if (res.code == 200) {
            this.loadingSecond = false;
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
          this.loadingSecond = false;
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
    filterNumEvent(current, num) {
      let amount = "";
      this.dataListBlock.map((item) => {
        if (current == item.timeType) {
          if (num == "uvCount") {
            // amount = item.rows.reduce((acc, curr) => acc + curr.uvCount, 0);
            if (item.rows && item.rows.length > 0) {
              let totals =
                item.rows.filter((item) => item.channel == "全部") || 0;
              amount = totals ? totals[0][num] : 0;
            } else {
              amount = 0;
            }
          }
          if (num == "visitCount") {
            // amount = item.rows.reduce((acc, curr) => acc + curr.visitCount, 0);
            if (item.rows && item.rows.length > 0) {
              let totals =
                item.rows.filter((item) => item.channel == "全部") || 0;
              amount = totals ? totals[0][num] : 0;
            } else {
              amount = 0;
            }
          }
          if (num == "uv") {
            // amount = item.rows.reduce((acc, curr) => acc + curr.uv, 0);
            // amount = 101;
            if (item.rows && item.rows.length > 0) {
              let totals =
                item.rows.filter((item) => item.channel == "全部") || 0;
              amount = totals ? totals[0][num] : 0;
            } else {
              amount = 0;
            }
          }
          if (num == "avgVisitTime") {
            // amount = item.rows.reduce(
            //   (acc, curr) => acc + curr.avgVisitTime,
            //   0
            // );
            if (item.rows && item.rows.length > 0) {
              let totals =
                item.rows.filter((item) => item.channel == "全部") || 0;
              amount = totals ? totals[0][num] : 0;
            } else {
              amount = 0;
            }
            amount = this.$options.filters.formatTime(amount);
          }
          if (num == "avgPv") {
            // amount = item.rows.reduce((acc, curr) => acc + curr.avgPv, 0);
            if (item.rows && item.rows.length > 0) {
              let totals =
                item.rows.filter((item) => item.channel == "全部") || 0;
              amount = totals ? totals[0][num] : 0;
            } else {
              amount = 0;
            }
            amount = this.$options.filters.averageRulesTable(amount);
          }

          if (num == "newUv") {
            if (item.rows && item.rows.length > 0) {
              let totals =
                item.rows.filter((item) => item.channel == "全部") || 0;
              amount = totals ? totals[0][num] : 0;
            } else {
              amount = 0;
            }
          }
        }
      });
      return amount;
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

    filterProjectEvent(code) {
      let projectList = JSON.parse(localStorage.getItem("projectList"));
      for (let i = 0; i < projectList.length; i++) {
        if (projectList[i].projectName == code) {
          return projectList[i].projectDisplayName;
        }
      }
    },
    // 合计
    filterTotal(total, name) {
      if (name == "uvCount") {
        return total.reduce((acc, curr) => acc + curr.uvCount, 0);
      } else if (name == "visitCount") {
        return total.reduce((acc, curr) => acc + curr.visitCount, 0);
      } else if (name == "uv") {
        return total.reduce((acc, curr) => acc + curr.uv, 0);
      } else if (name == "newUv") {
        return total.reduce((acc, curr) => acc + curr.newUv, 0);
      }
    },
    filterWebEvent(array, name) {
      for (let i = 0; i < array.length; i++) {
        if (array[i].channel == "网站") {
          if (name == "uvCount") {
            return array[i].uvCount;
          } else if (name == "visitCount") {
            return array[i].visitCount;
          } else if (name == "uv") {
            return array[i].uv;
          } else if (name == "newUv") {
            return array[i].newUv;
          } else if (name == "avgVisitTime") {
            // return array[i].avgVisitTime;
            return this.$options.filters.formatTime(array[i].avgVisitTime);
          } else if (name == "avgPv") {
            // return array[i].avgPv;
            return this.$options.filters.averageRulesTable(array[i].avgPv);
          }
        }
      }
    },
    filterAndroEvent(array, name) {
      for (let i = 0; i < array.length; i++) {
        if (array[i].channel == "安卓") {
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
    filterIosEvent(array, name) {
      for (let i = 0; i < array.length; i++) {
        if (array[i].channel == "苹果") {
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
    filterAppletEvent(array, name) {
      for (let i = 0; i < array.length; i++) {
        if (array[i].channel == "小程序") {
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
            endValue: 5,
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
            rotate: "60",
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
  },
};
</script>

<style lang="scss" scoped>
@import "~@/styles/components/TopFilter.scss";
::v-deep {
  .el-input--medium .el-input__inner {
    height: 30px;
    line-height: 30px;
  }
  .warryCalendar {
    height: 45px;
    padding-left: 20px;
    padding-right: 20px;
    padding-bottom: 20px;
    box-sizing: border-box;
    width: 100%;
    background-color: #fff;
  }
}

#calendar {
  display: flex;
}
#timeFlag {
  margin-top: 15px;
}
.col_warry {
  display: flex;
  justify-content: space-between;
  margin-top: 7px;
  .col_item {
    text-align: center;
    overflow: auto;
  }
  .totalNum {
    color: rgb(77, 77, 77);
    font-weight: 400;
  }
  .arrange {
    color: rgb(77, 77, 77) !important;
    height: 32px;
    line-height: 32px;
  }
  .setSpace {
    padding-left: 10px;
  }
}

.documentation-container {
  height: auto;
  overflow-y: auto;
}
.headerFilter {
  height: 90px;
  font-size: 14px;
  font-weight: 600;
  color: #414243;
  background-color: #fff;
  box-sizing: border-box;
  #tabBar {
    position: fixed;
    background-color: #fff;
    width: 100%;
    z-index: 1000;
  }

  .setFilter {
    justify-content: space-between;
    // flex-wrap: nowrap !important;
    // overflow-x: auto;
  }
}
.block_online {
  display: flex;
  width: 100%;
  justify-content: space-between;
}
.public-block {
  .block-main {
    width: 100%;
    min-height: 170px;
    margin-bottom: 20px;
    box-sizing: border-box;
  }

  .accumulate_title {
    font-size: 15px;
    font-weight: 600;
    color: #3b3c3e;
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
}
</style>
