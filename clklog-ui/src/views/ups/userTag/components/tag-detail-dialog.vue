<template>
  <div class="public-block">
    <div @click="taskCenter" class="downTask">
      <i class="el-icon-download downIcon"></i>
      <span style="font-size: 8px; color: #2c7be5; margin: 1px">下载任务</span>
    </div>
    <taskCenter ref="taskCenterRef"></taskCenter>
    <el-dialog
      :close-on-click-modal="false"
      :visible.sync="dialogVisible"
      width="1200px"
      top="3vh"
      title="标签详情"
    >
      <div class="tag_list">
        <div style="min-height: 400px">
          <el-row>
            <div>
              <!-- 标签头部 -->
              <div
                style="
                  display: flex;
                  align-items: center;
                  justify-content: space-between;
                "
              >
                <div style="display: flex; align-items: center">
                  <p>标签名称：</p>
                  <p style="font-size: 13px; color: rgb(147 142 142)">
                    {{ tagDetail.displayName }}
                  </p>
                  <p style="margin-left: 60px">标签值类型：</p>
                  <p
                    style="
                      color: rgb(147 142 142);
                      font-size: 12px;
                      margin-left: 0px;
                    "
                  >
                    {{ tagDetail.valueType | filterText }}
                  </p>
                </div>
                <div style="display: flex; align-items: center">
                  <div
                    style="display: flex; margin-right: 20px; font-size: 13px"
                  >
                    <p>标签状态：</p>
                    <p style="color: #2c7be5">
                      {{ tagDetail.status }}
                    </p>
                  </div>
                  <!-- v-show="activePrototype != 'history'" -->
                  <div
                    v-loading="downLoading"
                    class="btnEvent"
                    @click="downLoad"
                  >
                    <i
                      class="el-icon-download"
                      style="padding-right: 3px; font-size: 14px"
                    ></i
                    >导出
                  </div>
                </div>
              </div>
              <div
                class="public-threeHead"
                style="color: #a5a5a5; line-height: 20px; margin-top: 10px"
              >
                {{ tagDetail.description }}
              </div>
              <div
                class="public-threeHead"
                style="
                  color: #a5a5a5;
                  line-height: 20px;
                  margin-top: 10px;
                  display: flex;
                  color: #303133;
                  overflow: hidden;
                  text-overflow: ellipsis;
                  min-width: 200px;
                "
              >
                标签值：
                <div style="color: #2c7be5">
                  <div
                    v-if="tagValue.length > 0"
                    style="
                      display: flex;
                      overflow: hidden;
                      text-overflow: ellipsis;
                      width: 1000px;
                      flex-wrap: nowrap;
                    "
                  >
                    <div
                      @click="findGroupHandle"
                      v-for="(item, index) in tagValue"
                      :key="index"
                    >
                      <div style="white-space: nowrap; cursor: pointer">
                        {{ item }} {{ filterLable(index) }}
                      </div>
                    </div>
                  </div>

                  <div v-else style="width: 150px; cursor: pointer">
                    暂无标签值
                  </div>
                </div>
              </div>
              <!-- tab切换 -->
              <div style="margin-top: 25px; position: relative">
                <el-tabs
                  v-model="activePrototype"
                  @tab-click="handleTabClick"
                  style="position: relative"
                >
                  <el-tab-pane label="标签人数分布" name="people">
                    <div style="min-height: 300px; padding: 20px">
                      <div style="display: flex; align-items: center">
                        覆盖人数：{{
                          tagDetail.matchUserCount != null
                            ? tagDetail.matchUserCount
                            : "--"
                        }}，
                        <div
                          style="
                            width: 5px;
                            height: 5px;
                            border-radius: 50%;
                            background-color: #2c7be5;
                            margin: 0 5px;
                          "
                        ></div>
                        基准时间：
                        {{
                          tagDetail.lastExecuteStartTime | formatDateHMS
                        }}，计算完成于：
                        {{ tagDetail.lastExecuteEndTime | formatDateHMS }}
                      </div>
                      <div
                        v-show="distributeList.length > 0"
                        id="peopleLine"
                        style="width: 1150px; height: 300px; margin-top: 15px"
                      ></div>
                      <div
                        style="
                          width: 1150px;
                          height: 300px;
                          padding-top: 130px;
                          text-align: center;
                        "
                        v-show="distributeList.length == 0"
                      >
                        暂无数据
                      </div>
                    </div>
                  </el-tab-pane>
                  <el-tab-pane label="标签历史详情" name="history">
                    <div
                      v-if="activePrototype == 'history'"
                      id="historyLine"
                      style="width: 1150px; height: 300px; margin-top: 15px"
                    ></div>
                    <el-table
                      class="public-radius"
                      :header-cell-style="{
                        textAlign: 'center',
                        background: '#f7fafe  ',
                      }"
                      max-height="300px"
                      :cell-style="{ textAlign: 'center' }"
                      :data="checkTableList"
                      style="width: 90%; margin: 30px"
                    >
                      <el-table-column prop="name" label="标签值">
                      </el-table-column>
                      <el-table-column
                        prop="rate"
                        :label="'打标时间：' + historyParams.name"
                      >
                        <template slot-scope="{ row }">
                          <div
                            style="
                              display: flex;
                              justify-content: center;
                              padding: 5px 0;
                            "
                          >
                            <div>{{ row.num }}</div>
                            <div style="color: rgb(166 161 164)">
                              （{{ row.rate }}%）
                              <!-- {{ filterRateEvent(row.num) }} -->
                            </div>
                          </div>
                          <el-progress
                            :show-text="false"
                            :percentage="Number(row.rate)"
                            :color="customColor"
                          ></el-progress>
                        </template>
                      </el-table-column>
                    </el-table>
                  </el-tab-pane>
                </el-tabs>
                <div
                  style="
                    position: absolute;
                    right: 16px;
                    top: 0px;
                    display: flex;
                  "
                >
                  <div
                    style="display: flex"
                    v-show="activePrototype != 'history'"
                  >
                    <el-select
                      v-model="termMany"
                      placeholder="请选择"
                      style="width: 100px"
                      @change="handleNumber"
                    >
                      <el-option
                        v-for="item in termManyList"
                        :key="item.value"
                        :label="item.label"
                        :value="item.value"
                      >
                      </el-option>
                    </el-select>
                    <el-select
                      v-model="tagSort"
                      placeholder="请选择"
                      style="width: 150px; margin-left: 15px"
                      @change="handleSort"
                    >
                      <el-option
                        v-for="item in tagOptions"
                        :key="item.value"
                        :label="item.label"
                        :value="item.value"
                      >
                      </el-option>
                    </el-select>
                  </div>
                  <div
                    style="display: flex"
                    v-show="activePrototype == 'history'"
                  >
                    <div style="display: flex; align-items: center">
                      <p>显示设置：</p>
                      <customSelect
                        @echartLazy="echartLazy"
                        ref="customSelectRef"
                        style="margin-right: 15px"
                      ></customSelect>
                    </div>

                    <el-date-picker
                      style="width: 270px"
                      v-model="historydate"
                      value-format="yyyy-MM-dd"
                      @change="handlePicker"
                      type="daterange"
                      align="right"
                      unlink-panels
                      range-separator="至"
                      start-placeholder="开始日期"
                      end-placeholder="结束日期"
                      :picker-options="pickerOptions"
                    >
                    </el-date-picker>
                  </div>
                </div>
              </div>
            </div>
          </el-row>
        </div>
      </div>
      <!-- 用户列表 -->
      <div style="padding-bottom: 50px">
        <div
          style="
            display: flex;
            justify-content: space-between;
            align-items: center;
          "
        >
          <p class="public-firstHead" style="margin: 20px 0">用户列表</p>
          <div style="display: flex; align-items: center">
            <el-input
              placeholder="请输入用户ID/业务系统用户ID"
              v-model="userId"
              style="width: 300px"
              @keyup.enter.native="handleClick()"
            >
              <i
                slot="suffix"
                class="el-input__icon el-icon-search"
                @click="handleClick()"
              ></i>
            </el-input>
          </div>
        </div>

        <el-table
          class="public-radius"
          :header-cell-style="{
            textAlign: 'center',
            background: '#f7fafe  ',
          }"
          v-loading="userLoading"
          :cell-style="{ textAlign: 'center' }"
          :data="userListData"
          style="width: 100%"
          border
        >
          <el-table-column type="index" width="80" label="序号">
          </el-table-column>
          <el-table-column
            prop="userId"
            :show-overflow-tooltip="true"
            label="用户ID"
          >
            <template slot-scope="scope">
              <div
                style="
                  display: flex;
                  align-items: center;
                  justify-content: space-between;
                  cursor: pointer;
                "
              >
                <div style="overflow: hidden; text-overflow: ellipsis">
                  {{ scope.row.userId }}
                </div>
                <div
                  @click="copyRowId(scope.row.userId)"
                  class="el-icon-document-copy"
                  style="color: #2c7be5; margin-left: 5px"
                ></div>
              </div>
            </template>
          </el-table-column>
          <el-table-column
            prop="loginId"
            :show-overflow-tooltip="true"
            label="业务系统用户ID"
          >
            <template slot-scope="scope">
              <div
                style="
                  display: flex;
                  align-items: center;
                  justify-content: space-between;
                  cursor: pointer;
                "
              >
                <div style="overflow: hidden; text-overflow: ellipsis">
                  {{ scope.row.loginId }}
                </div>
                <div
                  v-if="scope.row.loginId"
                  @click="copyRowId(scope.row.loginId)"
                  class="el-icon-document-copy"
                  style="color: #2c7be5; margin-left: 5px"
                ></div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="value" label="标签值"> </el-table-column>
          <el-table-column prop="baseTime" width="200" label="标签更新时间">
            <template slot-scope="{ row }">
              {{ row.baseTime | formatDateHMS }}
            </template>
          </el-table-column>
        </el-table>
        <div class="block">
          <el-pagination
            next-text="下一页"
            :pager-count="5"
            :current-page="pageNum"
            :page-size="pageSize"
            :total="total"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
          />
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import moment from "moment";
import echarts from "echarts";
import customSelect from "./custom-select.vue";
import taskCenter from "@/views/ups/components/tast-center.vue";
import {
  getHistoryDataByDay,
  getHistoryDataPageList,
  getUserDistributeStats,
  getUserPageList,
  tagUserHistoryData,
  tagUserDistributeData,
} from "@/api/upsapi/tagmanage";
import _ from "lodash";
import { tagLabelIndex } from "@/utils/modelOptions/up-manage";
export default {
  components: {
    customSelect,
    taskCenter,
  },
  mounted() {},
  data() {
    return {
      userNumber: {
        pageSize: 10,
        pageNum: 1,
        total: 0,
      },
      userId: "",
      distributeList: [],
      distributeLable: [],
      pageSize: 10,
      pageNum: 1,
      total: 0,
      tagSort: "tagDesc",
      tagOptions: [
        {
          value: "tagAsc",
          label: "按标签值升序",
        },
        {
          value: "tagDesc",
          label: "按标签值降序",
        },
        {
          value: "matchUserCountAsc",
          label: "按标签覆盖人数升序",
        },
        {
          value: "matchUserCountDesc",
          label: "按标签覆盖人数降序",
        },
      ],
      pickerOptions: {
        disabledDate(date) {
          const today = new Date();
          return date.getTime() > today.getTime();
        },
        shortcuts: [
          {
            text: "近一周",
            onClick(picker) {
              const end = new Date();
              const start = new Date();
              start.setTime(start.getTime() - 3600 * 1000 * 24 * 7);
              picker.$emit("pick", [start, end]);
            },
          },
          {
            text: "近一个月",
            onClick(picker) {
              const end = new Date();
              const start = new Date();
              start.setTime(start.getTime() - 3600 * 1000 * 24 * 30);
              picker.$emit("pick", [start, end]);
            },
          },
          {
            text: "近三个月",
            onClick(picker) {
              const end = new Date();
              const start = new Date();
              start.setTime(start.getTime() - 3600 * 1000 * 24 * 90);
              picker.$emit("pick", [start, end]);
            },
          },
          {
            text: "近六个月",
            onClick(picker) {
              const end = new Date();
              const start = new Date();
              start.setTime(start.getTime() - 3600 * 1000 * 24 * 180);
              picker.$emit("pick", [start, end]);
            },
          },
          {
            text: "近一年",
            onClick(picker) {
              const end = new Date();
              const start = new Date();
              start.setTime(start.getTime() - 3600 * 1000 * 24 * 365);
              picker.$emit("pick", [start, end]);
            },
          },
        ],
      },
      historydate: [],
      userListDate: [],
      activePrototype: "people",
      customColor: "#409eff",
      dialogVisible: false,
      tagDetail: {},
      peopleLineChart: "",
      historyLineChart: "",
      historyParams: {
        name: "",
      },
      userListData: [],
      checkTableList: [],

      termMany: 10,
      termManyList: [
        {
          label: "前5项",
          value: 5,
        },
        {
          label: "前10项",
          value: 10,
        },
        {
          label: "前15项",
          value: 15,
        },
        {
          label: "前20项",
          value: 20,
        },
        {
          label: "前25项",
          value: 25,
        },
        {
          label: "前30项",
          value: 30,
        },
        {
          label: "前50项",
          value: 50,
        },
      ],
      tagHistoryList: [],
      history_chart: {
        legend: [],
        xAxis: [],
        series: [],
      },
      fieldsLable: [],
      userLoading: false,
      tagValue: [],
      downLoading: false,
    };
  },
  computed: {
    dateTime(time) {
      return moment().startOf("day").format("YYYY-MM-DD HH:mm:ss");
    },
    loadingTime() {
      return moment().format("YYYY-MM-DD HH:mm:ss");
    },
    projectName() {
      return this.$store.getters.projectName;
    },
  },
  methods: {
    taskCenter() {
      this.$refs.taskCenterRef.openDialogTask();
    },
    downLoad() {
      if (!this.downLoading) {
        this.downExport();
      }
    },
    downExport() {
      this.downLoading = true;

      if (this.activePrototype == "people") {
        let params = {
          projectName: this.projectName,
          id: this.tagDetail.id,
          userId: "",
        };
        tagUserDistributeData(params)
          .then((res) => {
            setTimeout(() => {
              this.downLoading = false;
              this.$refs.taskCenterRef.openDialogTask();
            }, 500);
          })
          .catch(() => {
            this.downLoading = false;
          });
      } else {
        let params = {
          projectName: this.projectName,
          id: this.tagDetail.id,
          userId: "",
          startTime: this.historydate[0],
          endTime: this.historydate[1],
          // startTime: this.userListDate[0],
          // endTime: this.userListDate[1],
        };
        tagUserHistoryData(params)
          .then((res) => {
            setTimeout(() => {
              this.downLoading = false;
              this.$refs.taskCenterRef.openDialogTask();
            }, 500);
          })
          .catch(() => {
            this.downLoading = false;
          });
      }
    },

    sliceTypeFile(res) {
      let fileName = res.headers["content-disposition"] || "";
      const regex = /filename\*=utf-8''(.*)/;
      const match = fileName.match(regex);
      if (match && match[1]) {
        // URL解码匹配到的编码字符串
        const encodedFileName = match[1];
        const decodedFileName = decodeURIComponent(encodedFileName);
        return decodedFileName;
      } else {
        return null;
      }
    },
    handleSort(val) {
      switch (val) {
        case "tagDesc":
          this.distributeList = this.sortArrayByField(
            this.distributeList,
            "name",
            "desc"
          );
          break;
        case "tagAsc":
          this.distributeList = this.sortArrayByField(
            this.distributeList,
            "name",
            "asc"
          );
          break;
        case "matchUserCountAsc":
          this.distributeList = this.sortArrayByField(
            this.distributeList,
            "count",
            "asc"
          );
          break;
        case "matchUserCountDesc":
          this.distributeList = this.sortArrayByField(
            this.distributeList,
            "count",
            "desc"
          );
          break;
      }
      this.distributeLable = this.distributeList.map((item) => item.name);
      this.peopleEchart();
    },
    sortArrayByField(array, field, order = "asc") {
      return array.sort((a, b) => {
        // 根据字段名获取比较的值
        let isNumber = /^\d+(\.\d+)?$/.test(a[field]);
        if (isNumber) {
          let valueA = parseFloat(a[field]);
          let valueB = parseFloat(b[field]);
          if (order === "asc") {
            return valueB - valueA;
          } else if (order === "desc") {
            return valueA - valueB;
          }
        } else {
          let valueA = a[field];
          let valueB = b[field];
          let comparison = valueA.localeCompare(valueB, "zh-Hans-CN");
          return order === "asc" ? comparison : -comparison;
        }
      });
    },
    handleNumber(val) {
      this.getDistributeCount();
    },
    getDistributeCount(sort) {
      getUserDistributeStats({
        projectName: this.projectName,
        id: this.tagDetail.id,
        tableName: this.tagDetail.tableName,
      }).then((res) => {
        if (res.data && res.data.length > 0) {
          let data = res.data;
          const totalValue = data.reduce((sum, item) => sum + item.value, 0);
          this.distributeLable = [];
          this.tagValue = [];
          data.forEach((item, index) => {
            item.count = item.value;
            item.value = ((item.value / totalValue) * 100).toFixed(2);
            this.tagValue.push(item.name);
          });
          this.distributeList = data.slice(0, this.termMany);
          // 默认排序
          if (sort) {
            this.distributeList = this.sortArrayByField(
              this.distributeList,
              "name",
              "desc"
            );
          }
          this.distributeLable = this.distributeList.map((item) => item.name);
          // this.tagValue = this.distributeLable;
        }
        this.$nextTick(() => {
          this.peopleEchart();
          this.getPageListNumberApi();
        });
      });
    },
    peopleEchart() {
      this.peopleLineChart = echarts.init(
        document.getElementById("peopleLine")
      );
      let option = {
        color: [
          "#2c7be5",
          "#80bdef",
          "#c4ebad",
          "#85dec8",
          "#fff2ce",
          "#ffde84",
          "#4cabce",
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
            lineStyle: {
              color: "#C0CADB", // 颜色
              width: 1, // 线宽
            },
          },
          formatter(params) {
            let content = params
              .map((param) => {
                return `
                <div style="padding: 5px;">
                  <div style='font-size: 12px;'>${param.name}</div>
                  <p style='text-align: left; margin-top: 5px;'>
                    人数：${param.data.count || 0}<br/>
                    占比：${param.value || 0} %<br/>
                  </p>
                </div>
              `;
              })
              .join(""); // 使用 join('') 将数组中的 HTML 字符串连接起来
            return `<div>${content}</div>`;
          },
        },

        grid: {
          left: "3%",
          top: "3%",
          right: "12%",
          bottom: "3%",
          containLabel: true,
        },
        xAxis: {
          type: "value",
          axisLabel: {
            formatter: "{value} %", // X轴标签显示为百分比
          },
          axisTick: {
            show: false,
          },
          axisLine: {
            show: false,
          },
        },
        yAxis: {
          type: "category",

          axisTick: {
            show: false,
          },
          axisLine: {
            show: false,
          },
          data: this.distributeLable,
        },
        series: [
          {
            name: "2011",
            type: "bar",
            barWidth: 20,
            color: "#2c7be5",
            label: {
              show: true, // 显示标签
              position: "right", // 标签位置顶部
              formatter: function (params) {
                return `${params.value}% （${params.data.count}人）`;
              },
            },
            data: this.distributeList,
          },
        ],
      };
      this.peopleLineChart.setOption(option, true);
    },
    openDialogEvent(row) {
      this.pageSize = 10;
      this.pageNum = 1;
      this.tagDetail = row;
      this.dialogVisible = true;
      this.activePrototype = "people";
      // this.tagSort = ""; //默认排序
      let toDate = moment().startOf("day").format("YYYY-MM-DD");
      const seventhDayAgo = moment().subtract(7, "days").format("YYYY-MM-DD");
      this.historydate = [seventhDayAgo, toDate];
      this.$nextTick(() => {
        this.userListDate = [toDate, toDate]; //初始设置为最后一天日期
        this.distributeList = [];
        this.distributeLable = [];
        this.getDistributeCount("desc"); //标签人数分布接口
      });
    },
    handleTabClick(val) {
      this.userId = "";
      this.pageSize = 10;
      this.pageNum = 1;
      switch (val.name) {
        case "people":
          this.getDistributeCount("desc");
          this.tagSort = "tagDesc";
          break;
        case "history":
          this.groupbydayApi();
          break;
      }
    },
    getPageListNumberApi() {
      this.userLoading = true;
      let params = {
        pageSize: this.pageSize,
        pageIndex: this.pageNum,
        projectName: this.projectName,
        id: this.tagDetail.id,
        tableName: this.tagDetail.tableName,
        userId: this.userId,
      };
      getUserPageList(params)
        .then((res) => {
          this.userLoading = false;
          this.userListData = res.data.rows || [];
          this.total = res.data.total || 0;
        })
        .catch(() => {
          this.userLoading = false;
        });
    },
    getPageListHistoryApi() {
      this.userLoading = true;
      let params = {
        pageSize: this.pageSize,
        pageIndex: this.pageNum,
        projectName: this.projectName,
        id: this.tagDetail.id,
        startTime: this.userListDate[0],
        endTime: this.userListDate[1],
        userId: this.userId,
      };
      getHistoryDataPageList(params)
        .then((res) => {
          if (res.data) {
            this.userLoading = false;
            this.userListData = res.data.rows || [];
            this.total = res.data.total || 0;
          }
        })
        .catch(() => {
          this.userLoading = false;
        });
    },
    copyRowId(id) {
      const textarea = document.createElement("textarea");
      textarea.value = id;
      document.body.appendChild(textarea);
      textarea.select();
      document.execCommand("copy");
      document.body.removeChild(textarea);
      this.$message.success("复制成功！");
    },
    handleClick() {
      switch (this.activePrototype) {
        case "people":
          this.getPageListNumberApi();
          break;
        default:
          this.getPageListHistoryApi();
          break;
      }
    },
    filterLable(index) {
      if (this.tagValue.length == index + 1) {
        return ">";
      } else {
        return "，";
      }
    },
    findGroupHandle() {
      this.$router.push({
        path: "/ups/userTag/create",
        query: {
          from: "detail",
          id: this.tagDetail.id,
          createIndex: tagLabelIndex(this.tagDetail.createType),
        },
      });
    },
    handleSizeChange(val) {
      this.pageNum = 1;
      this.pageSize = val;
      switch (this.activePrototype) {
        case "people":
          this.getPageListNumberApi();
          break;
        default:
          this.getPageListHistoryApi();
          break;
      }
    },
    handleCurrentChange(val) {
      this.pageNum = val;
      switch (this.activePrototype) {
        case "people":
          this.getPageListNumberApi();
          break;
        default:
          this.getPageListHistoryApi();
          break;
      }
    },

    filterRateEvent(rate) {
      return rate;
    },
    handlePicker() {
      this.pageNum = 1;
      this.pageSize = 10;
      this.groupbydayApi();
    },

    groupbydayApi() {
      let params = {
        projectName: this.projectName,
        id: this.tagDetail.id,
        startTime: this.historydate[0],
        endTime: this.historydate[1],
      };
      getHistoryDataByDay(params).then((res) => {
        this.getPageListHistoryApi();
        this.tagHistoryList = res.data;
        if (res.data) {
          // x轴
          this.history_chart.xAxis = res.data.map((item) => item.day);
          const keys = Object.keys(res.data[0]).filter((key) => key !== "day");
          this.tagValue = keys; // all tag value
          // 设置标签历史详情截取的数组长度
          let spliceLength = 10;
          this.fieldsLable = keys ? keys.slice(0, spliceLength) : [];
          // this.tagValue = this.fieldsLable;
          this.$refs.customSelectRef.initOptions(keys || [], spliceLength);
          this.historyLazyLoad();
        } else {
          // 接口值为空的情况下
          this.history_chart.legend = [];
          this.history_chart.series = [];
          this.history_chart.xAxis = [];
          this.initHistoryEchart();
          this.checkTableList = [];
          this.historyParams.name = this.historydate[1];
          this.fieldsLable = [];
        }
      });
    },
    // 显示设置进行匹配操作
    echartLazy(check) {
      this.historyLazyLoad(check);
      // this.tagValue = check;
    },
    historyLazyLoad(check) {
      let newObject = {};
      if (check) {
        //显示设置-->分页渲染格式
        newObject = this.transformData(this.tagHistoryList, check);
      } else {
        newObject = this.transformData(this.tagHistoryList, this.fieldsLable);
      }
      let currentIdx = 0;
      let name = this.fieldsLable[0];
      if (newObject[name] && newObject[name].length > 0) {
        currentIdx = newObject[name].length - 1;
      }
      let sum = this.calculateSumAtIndex(newObject, currentIdx);
      if (!check) {
        this.checkTableList = this.fieldsLable
          .map((item) => {
            if (newObject[item]) {
              return {
                name: item,
                num: newObject[item][currentIdx], // 取出数组中的第一个值
                rate:
                  ((Number(newObject[item][currentIdx]) / sum) * 100).toFixed(
                    2
                  ) == "NaN"
                    ? 0
                    : (
                        (Number(newObject[item][currentIdx]) / sum) *
                        100
                      ).toFixed(2),
              };
            }
          })
          .filter((item) => item !== undefined);
        this.historyParams.name = this.historydate[1];
      }

      // 设置渲染格式
      this.history_chart.series = Object.keys(newObject).map((key) => ({
        name: key,
        data: newObject[key],
        type: "bar",
        barWidth: 30,
        stack: "total",
        label: {
          show: true,
        },
        emphasis: {
          focus: "series",
        },
        itemStyle: {
          triggerOn: "mousemove", // 调整触发范围为鼠标经过
        },
        // barMinHeight: 0.5, // 设置最小柱状图高度
        silent: false, // 确保点击事件触发
        label: {
          normal: {
            show: true,
            formatter: function (params) {
              if (params.value > 0) {
                return params.value;
              } else {
                return " ";
              }
            },
          },
        },
      }));
      this.initHistoryEchart();
    },
    historyEchart(legend_list, xAxis_list, series_list) {
      let _that = this;
      this.historyLineChart = echarts.init(
        document.getElementById("historyLine")
      );
      let option = {
        color: [
          "#2c7be5",
          "#80bdef",
          "#c4ebad",
          "#ffde84",
          "#85dec8",
          "#4cabce",
          "#fff2ce",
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
            lineStyle: {
              color: "#C0CADB",
              width: 1,
            },
          },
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
            endValue: 20,
            minValueSpan: 5,
            zoomOnMouseWheel: false,
            moveOnMouseWheel: true,
            moveOnMouseMove: true,
          },
        ],
        legend: {},
        grid: {
          left: "3%",
          right: "4%",
          bottom: "3%",
          containLabel: true,
        },
        xAxis: {
          axisTick: {
            show: false,
          },
          type: "category",
          data: xAxis_list,
        },
        yAxis: {
          axisTick: {
            show: false,
          },
          axisLine: {
            show: false,
          },
          type: "value",
        },
        itemStyle: {
          normal: {
            color: (item) => {
              return COLORS[item.dataIndex % COLORS.length];
            },
          },
        },
        series: series_list,
      };

      this.historyLineChart.setOption(option, true);
      this.historyLineChart.off("click");
      this.historyLineChart.on("click", function (params) {
        _that.checkTableList = [];
        _that.checkChartsTable(params);
        _that.historyParams = params;
        _that.userListDate = [params.name, params.name];
        _that.getPageListHistoryApi();
      });
    },
    checkChartsTable(params) {
      let current_list = this.tagHistoryList.filter(
        (item) => item.day == params.name
      );

      let sum = current_list.reduce((total, obj) => {
        for (let key in obj) {
          if (typeof obj[key] === "number" && key !== "day") {
            total += obj[key];
          }
        }
        return total;
      }, 0);

      this.checkTableList = [];
      current_list.forEach((obj) => {
        for (let key in obj) {
          if (key !== "day") {
            this.checkTableList.push({
              name: key,
              num: obj[key],
              rate: ((obj[key] / sum) * 100).toFixed(2),
            });
          }
        }
      });
    },
    initHistoryEchart() {
      this.historyEchart(
        this.history_chart.legend,
        this.history_chart.xAxis,
        this.history_chart.series
      );
    },
    calculateSumAtIndex(obj, index) {
      return Object.values(obj).reduce((sum, array) => {
        return sum + (array[index] || 0) || 0; // 如果 array[index] 是 undefined，则使用 0
      }, 0);
    },

    transformData(data, fields) {
      const result = {};
      // 遍历传入的字段数组
      fields.forEach((field) => {
        result[field] = data.map((item) => item[field]);
      });
      return result;
    },

    handleResize() {
      this.peopleLineChart && this.peopleLineChart.resize();
    },
  },
  beforeDestroy() {
    // 在组件或者页面卸载的地方删除监听
    window.removeEventListener("resize", this.handleResize());
  },
};
</script>

<style lang="scss" scoped>
@import "~@/styles/components/el-pagination.scss";
::v-deep {
  .el-loading-spinner .circular {
    height: 20px;
    margin-top: 12px;
  }
  .el-range-editor--medium.el-input__inner {
    height: 33px;
  }
  .el-input--medium .el-input__inner {
    height: 33px;
  }
  .el-dialog__header {
    text-align: left;
  }
  .el-dialog {
    border-radius: 6px;
  }
  .el-dialog__body {
    padding: 0 25px;
  }
  .el-dialog__footer {
    margin-left: 0 !important;
    width: 100%;
    display: flex;
    justify-content: center;
  }
}
.public-secondHead {
  line-height: 30px;
}
.btnEvent {
  cursor: pointer;
  width: 65px;
  height: 28px;
  color: #194580;
  font-weight: 600px;
  border: 1px solid #d8e2ef;
  border-radius: 4px;
  font-size: 12px;
  line-height: 28px;
  text-align: center;
}
.downTask {
  display: flex;
  flex-direction: column;
  align-items: center;
  position: absolute;
  right: 20px;
  bottom: 20px;
  z-index: 9999;
  cursor: pointer;
  box-sizing: border-box;
  border-radius: 50%;
  background: #fff;
  padding: 3px;
  border: 2px solid #2c7be5;
  width: 52px;
  height: 52px;
  .downIcon {
    font-size: 28px;
    color: #2c7be5;
    padding: 0px;
    margin-top: -2px;
    font-weight: 700px;
  }
}
</style>
