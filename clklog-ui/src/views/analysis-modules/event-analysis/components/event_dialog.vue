<template>
  <div>
    <el-dialog ref="customDialog" :visible.sync="eventDialogVisible" :modal-append-to-body="false" :show-close="false"
      :close-on-press-escape="false" width="80vw" top="2vh" style="overflow-y: hidden">
      <div class="custom-header">
        <div>
          <div style="
              height: 44px;
              background: #fbfcfe;
              display: flex;
              justify-content: space-between;
              align-items: center;
              border-radius: 6px 6px 0 0;
            ">
            <div style="
                font-size: 16px;
                font-weight: bold;
                line-height: 44px;
                margin-left: 16px;
                color: #4d4d4d;
              ">
              事件名称：{{ rowList.eventDisplayName || "--" }}
            </div>
            <div @click="handleClose" class="closeIcon">
              <i class="el-icon-close"></i>
            </div>
          </div>
        </div>
        <div class="public-hoverItem" style="margin: 20px; box-sizing: border-box">
          <eventBar @setFilterBarParams="setFilterBarParams" class="event_x" ByDayOrHour ref="eventBar"></eventBar>
        </div>
      </div>

      <div style="height: 80vh; width: 80vw; overflow: auto; position: relative">
        <div style="
            margin: 16px;
            margin-top: 0;
            box-sizing: border-box;
            position: relative;
          ">
          <div v-loading="loadingRefresh" class="trendDiv public-hoverItem block-main">
            <div class="block-head">
              <div class="block-title">趋势图</div>
              <el-select class="custom_select" v-model="headLege" multiple placeholder="请选择"
                style="margin-left: 20px; min-width: 280px" @change="handleCheckPointer">
                <el-option v-for="item in options" :key="item.value" :label="item.label" :value="item.value">
                  <div style="display: flex; align-items: center">
                    <span class="checkbox__inner">
                      <div class="inner-box"></div>
                    </span>
                    <span style="">{{ item.label }}</span>
                  </div>
                </el-option>
              </el-select>
            </div>
            <div id="countLine" style="width: 95%; height: 400px"></div>
          </div>
          <!-- 趋势图 -->
          <div class="public-hoverItem block-main" style="min-height: 500px; margin-top: 20px">
            <div class="block-head">
              <div class="block-title">事件触发日志</div>
            </div>
            <div style="
                display: flex;
                justify-content: flex-end;
                margin: 20px 0;
                height: 30px;
              ">
              <el-input placeholder="请输入用户ID" v-model="searchValue" style="width: 300px"
                @keyup.enter.native="handleClick()">
                <i slot="suffix" class="el-input__icon el-icon-search" @click="handleClick()"></i>
              </el-input>
            </div>

            <el-table v-loading="loadingRefresh" :data="tableList" class="public-radius" :header-cell-style="{
              textAlign: 'center',
              background: '#f7fafe ',
            }" :cell-style="{
              textAlign: 'center',
            }" style="width: 100%; min-height: 500px" border>
              <el-table-column type="index" label="序号" width="50px">
                <template slot-scope="scope">
                  <div>
                    <span v-text="getIndex(scope.$index)"></span>
                  </div>
                </template>
              </el-table-column>
              <el-table-column width="160px" prop="logTime" label="时间" :show-overflow-tooltip="true" />
              <!-- <el-table-column
                prop="userId"
                label="用户ID"
                width="150px"
                :show-overflow-tooltip="true"
              /> -->
              <el-table-column prop="userId" label="用户ID" width="200px" :show-overflow-tooltip="true">
                <template slot-scope="scope">
                  <div style="
                      display: flex;
                      align-items: center;
                      justify-content: space-between;
                      cursor: pointer;
                    ">
                    <div style="overflow: hidden; text-overflow: ellipsis">
                      {{ scope.row.userId }}
                    </div>
                    <div v-if="scope.row.userId" @click="copyRowId(scope.row.userId)" class="el-icon-document-copy"
                      style="color: #2c7be5; margin-left: 5px; cursor: pointer"></div>
                  </div>
                </template>
              </el-table-column>
              <el-table-column v-for="(item, index) in tableLabelEvent" :key="index" :label="item.propertyDisplayName"
                :prop="filterEventProp(item.propertyName)" style="cursor: pointer"
                @click="conSelected(scope, item.prop)" :width="tableLabelEvent.length > 5 ? '150px' : ''"
                :show-overflow-tooltip="true">
                <template slot-scope="scope">
                  {{
                    formatTableData(
                      scope.row[item.propertyName],
                      item.propertyDataType
                    )
                  }}
                </template>
              </el-table-column>
              <el-table-column v-for="sub in tableLabelUser" :key="sub.propertyName" :label="sub.propertyDisplayName"
                :prop="filterUserProp(sub.propertyName)" style="cursor: pointer"
                :width="tableLabelUser.length > 5 ? '150px' : ''" :show-overflow-tooltip="true">
                <template slot-scope="scope">
                  {{
                    formatTableData(
                      scope.row.userProp[sub.propertyName],
                      sub.propertyDataType
                    )
                  }}
                </template>
              </el-table-column>
            </el-table>
            <div class="block" style="height: 70px">
              <el-pagination next-text="下一页" :current-page.sync="pageNum" :page-sizes="[10, 20, 30, 40]"
                :page-size="pageSize" layout="total, sizes, prev, pager, next, jumper" :total="total"
                @size-change="handleSizeChange" @current-change="handleCurrentChange" />
            </div>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import echarts from "echarts";
import { copyObj } from "@/utils/copy";
import eventBar from "./eventBar";
import {
  getEventDetailListApi,
  getEventDetailTrendApi,
  getEventPropertyListApi,
} from "@/api/sysmanage/eventAnalysis";
export default {
  data() {
    return {
      cologStyle: this.$store.state.settings.cologStyle,
      propTitle: "eventProp.",
      eventDialogVisible: false,
      regionalList: {},
      filterBarParams: {},
      rowList: {},
      options: [
        {
          value: "触发次数",
          label: "触发次数",
        },
        {
          value: "用户数",
          label: "用户数",
        },
      ],
      headLege: ["触发次数", "用户数"],
      searchValue: "",
      tableList: [],
      pageNum: 1,
      pageSize: 10,
      total: 0,
      tableLabelEvent: [],
      tableLabelUser: [],
      commonParams: {},
      trendChartList: [],
      pvList: [],
      uvList: [],
      statTime: [],
      loadingRefresh: false,
    };
  },
  components: {
    eventBar,
  },
  mounted() { },
  computed: {
    projectName() {
      return this.$store.getters.projectName;
    },
    proto1() {
      let a = `eventProp.`;
      return a;
    },
  },
  methods: {
    copyRowId(id) {
      const textarea = document.createElement("textarea");
      textarea.value = id;
      document.body.appendChild(textarea);
      textarea.select();
      document.execCommand("copy");
      document.body.removeChild(textarea);
      this.$message.success("复制成功！");
    },
    formatTableData(data, propertyDataType) {
      let value = "";
      if (propertyDataType == "DATETIME") {
        value = this.$options.filters.filterTimeFormatUnified(data);
      } else if (propertyDataType == "STRING") {
        value = data;
      } else if (propertyDataType == "BOOL") {
        value = this.$options.filters.foramtDataValue(data);
      } else {
        value = data;
      }
      return value;
    },
    parsedObject(props) {
      const parsedObject = JSON.parse(props, (key, value) => {
        // 如果值是字符串，并且看起来像数组字符串，则解析为数组
        if (
          typeof value === "string" &&
          value.startsWith("[") &&
          value.endsWith("]")
        ) {
          return JSON.parse(value);
        }
        // 否则返回原始值
        return value;
      });
      return parsedObject;
    },
    handleClose() {
      this.eventDialogVisible = false;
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
            name: "触发次数",
            type: "line",
            itemStyle: {
              normal: {
                color: this.cologStyle.$pv,
              },
            },
            lineStyle: {
              width: 3,
            },
            data: this.pvList,
          },
          {
            name: "用户数",
            type: "line",
            itemStyle: {
              normal: {
                color: this.cologStyle.$uv,
              },
            },
            lineStyle: {
              width: 3,
            },
            data: this.uvList,
          },
        ],
      };
      this.countLineChart.setOption(option);
      window.addEventListener("resize", () => {
        this.countLineChart && this.countLineChart.resize();
      });
    },
    setFilterBarParams(val) {
      this.pageNum = 1;
      // this.clearSearchValues();
      this.commonParams = copyObj(val);
      this.protoTypeApiEvent();
      this.trendApiEvent();
      this.getEventPropertyListEvent();
    },
    clearSearchValues() {
      this.searchValue = '';
    },
    filterEventProp(prop) {
      let a = `eventProp.${prop}`;
      return a;
    },
    filterUserProp(prop) {
      let b = `userProp.${prop}`;
      return b;
    },
    getIndex($index) {
      return (this.pageNum - 1) * this.pageSize + $index + 1;
    },
    handleCheckPointer() {
      this.filterEvent();
    },
    openDialogEvent(row, params) {
      this.commonParams = copyObj(params);
      this.commonParams.eventName = row.eventName;
      this.rowList = row;
      this.eventDialogVisible = true;
      this.$nextTick(() => {
        this.$refs.eventBar.statisticEvent(this.commonParams);
      });
    },
    // 请求接口事件
    protoTypeApiEvent() {
      this.loadingRefresh = true;
      let params = {
        pageNum: this.pageNum,
        pageSize: this.pageSize,
        projectName: this.projectName,
        eventName: this.rowList.eventName,
        // propertyValue: this.getProcessedSearchValue(),
        userId: this.getProcessedSearchValue(),
        startTime: this.commonParams.startTime,
        endTime: this.commonParams.endTime,
        timeType: this.commonParams.timeType,
      };
      getEventDetailListApi(params)
        .then((res) => {
          if (res.code == 200) {
            this.loadingRefresh = false;
            let newArray = [];
            if (res.data) {
              res.data.rows.map((item) => {
                let obj = copyObj(this.flattenObject(item));
                newArray.push(obj);
              });
            }

            this.tableList = newArray;
            this.total = res.data.total;
          }
        })
        .catch(() => {
          this.loadingRefresh = false;
        });
    },
    getEventPropertyListEvent() {
      let params = {
        projectName: this.projectName,
        eventName: this.rowList.eventName,
      };
      getEventPropertyListApi(params).then((res) => {
        if (res.code == 200) {
          this.tableLabelEvent = res.data.event;
          this.tableLabelUser = res.data.user;
        }
      });
    },
    flattenObject(obj) {
      const flattenedObject = { ...obj.eventProp, ...obj };
      delete flattenedObject.eventProp;
      return flattenedObject;
    },

    trendApiEvent() {
      let params = {
        projectName: this.projectName,
        startTime: this.commonParams.startTime,
        endTime: this.commonParams.endTime,
        timeType: this.commonParams.timeType,
        eventName: this.rowList.eventName,
      };
      getEventDetailTrendApi(params).then((res) => {
        if (res.code == 200) {
          if (res.data) {
            this.trendChartList = res.data;
          } else {
            this.trendChartList = [];
          }
          this.filterEvent();
        }
      });
    },
    filterEvent() {
      this.uvList = [];
      this.pvList = [];
      this.statTime = [];
      for (let i = 0; i < this.trendChartList.length; i++) {
        for (let j = 0; j < this.headLege.length; j++) {
          if (this.headLege[j] == "触发次数") {
            this.pvList.push(this.trendChartList[i].pv);
          }
          if (this.headLege[j] == "用户数") {
            this.uvList.push(this.trendChartList[i].uv);
          }
        }
        this.statTime.push(this.trendChartList[i].statTime);
      }
      this.countLineEcharts();
    },
    handleClick() {
      this.pageNum = 1;
      this.protoTypeApiEvent();
    },
    getProcessedSearchValue() {
      if (!this.searchValue) return '';
      
      let processedValue = copyObj(this.searchValue);
      let isDateFormat = this.dateSearchRules(this.searchValue);
      if (isDateFormat) {
        processedValue = this.$options.filters.dateTimeStringToTimestamp(processedValue);
      }
      return processedValue;
    },
    dateSearchRules(dateString) {
      // const regex = /^\d{4}-\d{2}-\d{2}$/;
      // return regex.test(dateString);
      const regex = /^\d{4}-\d{2}-\d{2} \d{2}:\d{2}:\d{2}$/;
      return regex.test(dateString);
    },
    handleSizeChange(val) {
      this.pageSize = val;
      this.protoTypeApiEvent();
    },
    handleCurrentChange(val) {
      this.pageNum = val;
      this.protoTypeApiEvent();
    },
  },
};
</script>

<style lang="scss" scoped>
::v-deep {
  @import "~@/styles/components/el-checkbox.scss";
  @import "~@/styles/components/el-pagination.scss";
}

.con_tip {
  width: 150px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-right: 20px;
}

::v-deep {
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

.closeIcon {
  margin-right: 30px;
  cursor: pointer;
  font-size: 20px;
}

.closeIcon:hover {
  color: #2c7be5;
}

.trendDiv {
  min-height: 462px;
  background-color: #fff;
  border-radius: 6px;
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
