<template>
  <div class="container" ref="example">
    <div class="blockArea" ref="scrollContainer" :style="contrastList.length > 0 ? 'width: 100%;' : ' width :calc(50% - 10px)'
      " v-for="(item, index) in portraitInfoList" :key="index">
      <div class="header handle" style="cursor: move">
        <div class="header_left">
          <div v-if="item.type == '标签属性分布'">
            <div class="ectTitle">
              <p style="padding-left: 0" class="ectItem">
                {{ filterDisplay(item) }}
              </p>
              &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;的属性分布
            </div>
            <div class="ectTitle">
              <div style="display: flex">
                画像
                <p class="ectItem">目标人群</p>
                中
              </div>
              <span class="ectItem">{{
                item.userRate ? item.userRate + "%" : "--"
              }}</span>
              <p>拥有</p>

              <span class="ectItem">{{ filterDisplay(item) }}</span>
              <p>属性;</p>
            </div>
          </div>
          <div v-else>
            <div class="ectTitle">
              在
              <span style="padding: 0 3px; color: #303133">
                {{ filterDatePicker(item) }}
              </span>
              完成
              <span style="padding: 0 3px; color: #303133">
                {{ filterDisplay(item) }}
              </span>
              的行为分布
            </div>
            <div class="ectTitle">
              画像
              <div class="ectItem">目标人群</div>
              <p>中完成</p>
              <span class="ectItem">{{ filterDisplay(item) }}</span>
              <p>共计</p>
              <div class="ectItem">
                {{
                  (item.targerChartList &&
                    item.targerChartList[0] &&
                    item.targerChartList[0].count) ||
                  0
                }}
              </div>
              <p>次</p>
            </div>
          </div>

          <!-- 筛选条件 -->
          <div style="display: flex; padding: 10px 10px 0px 0; position: relative">
            <el-select :disabled="!targetCrowdInfo.creator" v-model="item.formula.filters.type" placeholder="请选择"
              class="custom_select" @change="handleEchartType(index, $event, item)">
              <el-option v-for="item in chartTypeList" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
            <el-select v-model="item.formula.filters.count" :disabled="!targetCrowdInfo.creator" placeholder="请选择"
              class="custom_select" @change="handleFirstFewItems($event, item, index)" style="margin-left: 10px">
              <el-option v-for="item in firstFewItemsList" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
            <el-select :disabled="!targetCrowdInfo.creator" v-model="item.formula.filters.sort" placeholder="请选择"
              class="custom_select" style="margin-left: 10px; width: 180px"
              @change="handleDescAsc($event, item, index)">
              <el-option v-for="item in targetTypeList" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>

            <!--****  用户行为分析-区间设置  **** -->
            <!-- <el-popover
              v-if="item.type == '用户行为分布'"
              ref="customPopover"
              placement="bottom"
              width="300"
              style="background: #fff !important"
              trigger="click"
            >
              <div
                slot="reference"
                style="
                  font-size: 13px;
                  cursor: pointer;
                  color: #4d4d4d;
                  margin-left: 10px;
                  line-height: 28px;
                  border-radius: 4px;
                  white-space: nowrap;
                "
              >
                使用默认区间<i class="el-icon-caret-bottom"></i>
              </div>
              <div class="interval_ls">
                <div style="min-height: 50px; overflow: hidden">
                  <el-radio-group
                    v-model="item.formula.filters.setInterval.name"
                    style="display: flex; flex-direction: column"
                    @change="handelRandio($event, item.formula.filters)"
                  >
                    <el-radio
                      style="line-height: 30px"
                      v-for="item in radioOptions"
                      :key="item.value"
                      :value="item.value"
                      :label="item.value"
                    >
                      {{ item.label }}
                    </el-radio>
                  </el-radio-group>
                </div>
                <div
                  v-if="
                    item.formula.filters.setInterval.name == '使用自定义区间'
                  "
                  style="padding: 0 25px"
                >
                  <div
                    v-for="(subItem, index) in item.formula.filters.setInterval
                      .params"
                    :key="index"
                  >
                    <div
                      style="
                        display: flex;
                        align-items: center;
                        margin-bottom: 10px;
                        font-size: 14px;
                      "
                    >
                      <p>区间{{ index + 1 }}：</p>
                      <div style="display: flex; align-items: center">
                        {{ index == 0 ? "(" : "[" }}
                        <p
                          v-if="index == 0"
                          style="
                            margin-left: 10px;
                            width: 60px;
                            text-align: center;
                          "
                        >
                          {{ subItem.start }}
                        </p>
                        <el-input
                          style="
                            margin-left: 10px;
                            width: 60px;
                            height: 30px;
                            line-height: 30px;
                            font-size: 12px;
                          "
                          v-else
                          disabled
                          v-model="subItem.start"
                        ></el-input>
                        <span style="margin: 0 10px">,</span>
                        <div
                          style="width: 70px; text-align: center"
                          v-if="
                            item.formula.filters.setInterval.params.length ==
                            index + 1
                          "
                        >
                          {{ subItem.end }}
                        </div>
                        <el-input
                          v-else
                          v-model="subItem.end"
                          style="
                            width: 60px;
                            height: 30px;
                            margin-right: 10px;
                            font-size: 11px;
                          "
                          @input="
                            intervalBlur($event, index, item.formula.filters)
                          "
                          placeholder="请输入"
                        ></el-input>
                        )
                      </div>
                      <i
                        v-if="
                          index + 1 ==
                            item.formula.filters.setInterval.params.length &&
                          index > 1
                        "
                        class="el-icon-close"
                        @click="
                          deleteInterval(
                            index,
                            item.formula.filters.setInterval.params
                          )
                        "
                      ></i>
                    </div>
                  </div>
                  <div
                    style="
                      font-size: 14px;
                      color: #2c7be5;
                      cursor: pointer;
                      display: flex;
                      align-items: center;
                      margin-bottom: 20px;
                      margin-top: 10px;
                      width: 70px;
                    "
                    @click="
                      addDevideEvent(item.formula.filters.setInterval.params)
                    "
                  >
                    <i class="el-icon-plus"></i>增加区间
                  </div>
                </div>
              </div>
              <div
                style="display: flex; justify-content: center; margin-top: 15px"
              >
                <el-button class="zc_btn_default" @click="closePopover(index)"
                  >取消</el-button
                >
                <el-button class="zc_btn" @click="confirmPopover"
                  >确定</el-button
                >
              </div>
            </el-popover> -->
          </div>
        </div>
        <div>
          <div class="header_right" v-if="targetCrowdInfo.creator">
            <span v-if="!targetCrowdInfo.lastExecuteStartTime" @click="handleEdite(item)"
              style="margin-right: 15px">编辑</span>
            <span class="deleteBtn" @click="handleDelete(item, index)">删除</span>
          </div>
          <div v-if="item.timestamp" class="time_stamp">
            最后计算时间：
            {{ item.timestamp || "--" }}
          </div>
        </div>
      </div>
      <!-- 条件筛选 -->
      <div v-if="contrastList.length > 0" style="
          height: 50px;
          position: relative;
          display: flex;
          align-items: center;
        ">
        <div style="
            font-size: 14px;
            color: #2c7be5;
            margin-left: 15px;
            position: absolute;
            width: 45%;
            padding-bottom: 10px;
            box-sizing: border-box;
            border-bottom: 2.4px solid #e9edf3;
          ">
          目标人群
        </div>
        <!-- 对比-锚点定位 -->
        <div v-if="contrastList.length > 0" style="
            position: absolute;
            display: flex;
            top: 0px;
            left: 48%;
            width: 50%;
            padding-bottom: 0px;
            z-index: 999;
          ">
          <el-tabs style="width: 100%" v-model="item.lightUpName" @tab-click="handleClick($event, item, index)">
            <el-tab-pane v-for="(contrastItem, contrastIdx) in contrastList" :key="contrastIdx"
              :name="contrastItem.name" :label="contrastItem.name">
            </el-tab-pane>
          </el-tabs>
        </div>
      </div>
      <div v-else style="width: 100%; height: 40px"></div>

      <!-- 图表渲染规则 -->
      <div style="display: flex; overflow: auto; width: 100%; position: relative">
        <div v-if="
          compute_status == '待计算' ||
          compute_status == '计算失败' ||
          compute_status == '计算中'
        " :style="contrastList.length > 0 ? 'width: calc(50% - 10px)' : 'width: 100%'
          " class="distribute_status">
          <div class="info">
            <p>{{ compute_status }}</p>
          </div>
        </div>
        <div v-if="compute_status == '计算成功'" style="display: flex" :style="contrastList.length > 0
          ? 'width: calc(50% - 10px)!important'
          : 'width: 100%!important'
          ">
          <div v-loading="loadingFlag" element-loading-text="加载中" element-loading-spinner="el-icon-loading"
            v-show="item.formula.filters.type == 'bar'" :id="item.id + '_targerChart' + index"
            style="height: 300px; flex: 1; width: 100%" :style="contrastList.length > 0
              ? 'width: calc(50% - 10px)!important'
              : 'width: 100%!important'
              "></div>
          <!-- 环形图 pie -->
          <div v-show="item.formula.filters.type == 'pie'" :id="item.id + '_targerChartPie' + index"
            style="height: 300px; flex: 1" :style="contrastList.length > 0
              ? 'width: calc(50% - 10px)'
              : 'width: 100%'
              "></div>
          <!-- table -->
          <div v-show="item.formula.filters.type == 'table'" style="width: 100%">
            <el-table height="260" :header-cell-style="{
              textAlign: 'center',
              background: '#f7fafe  ',
            }" :cell-style="{ textAlign: 'center' }" border class="public-radius" :data="item.targerChartList"
              style="width: 90%; margin-left: 5%; margin-top: 10px">
              <el-table-column prop="name" label="画像人群">
                {{ targetCrowdInfo.displayName }}
              </el-table-column>
              <el-table-column prop="name" :label="filterDisplay(item)">
              </el-table-column>

              <el-table-column prop="count" label="用户数"> </el-table-column>
              <el-table-column label="用户占比">
                <template slot-scope="{ row }">
                  {{ handleTablePercent(row) }}
                </template>
              </el-table-column>
            </el-table>
          </div>
        </div>

        <!-- has contrast event  -->
        <div v-if="contrastList.length > 0" style="
            display: flex;
            overflow-x: auto;
            width: 52%;
            white-space: nowrap;
          ">
          <div v-for="(contrastItem, contrastIdx) in contrastList" :key="contrastIdx"
            style="min-width: 100%; position: relative">
            <div v-if="
              compute_status == '待计算' ||
              compute_status == '计算失败' ||
              compute_status == '计算中'
            " style="height: 300px; width: 100%" class="distribute_status">
              <div class="info">
                <p>{{ compute_status }}</p>
              </div>
            </div>
            <div v-if="compute_status == '计算成功'">
              <!-- 对比-柱状图 -->
              <div v-loading="loadingFlag" element-loading-text="加载中" element-loading-spinner="el-icon-loading"
                v-show="item.formula.filters.type === 'bar'" :id="item.id + '_contrastChart' + contrastIdx"
                :ref="item.id + '_contrastChart' + contrastIdx" style="height: 300px; flex: 1; width: 100%"></div>
              <!-- 对比-饼状图 -->
              <div v-show="item.formula.filters.type == 'pie' &&
                compute_status == '计算成功'
                " :id="item.id + '_contrastChartPie' + contrastIdx" :ref="item.id + '_contrastChart' + contrastIdx"
                style="height: 300px; flex: 1; width: 100%"></div>
              <!-- 切换为table表格 -->
              <div v-show="item.formula.filters.type === 'table' &&
                compute_status == '计算成功'
                " style="height: 300px; flex: 1; width: 100%" :ref="item.id + '_contrastChart' + contrastIdx">
                <el-table height="260" :header-cell-style="{
                  textAlign: 'center',
                  background: '#f7fafe  ',
                }" :cell-style="{ textAlign: 'center' }" border class="public-radius" :data="item.contrastChartlist && item.contrastChartlist.length > 0
                  ? item.contrastChartlist[contrastIdx].distributions
                  : tableDataList
                  " style="width: 90%; margin-left: 5%; margin-top: 10px">
                  <el-table-column prop="name" label="画像人群">
                    {{ "画像对比人群" + (contrastIdx + 1) }}
                  </el-table-column>
                  <el-table-column prop="name" :label="filterDisplay(item)">
                  </el-table-column>

                  <el-table-column prop="count" label="用户数">
                  </el-table-column>
                  <el-table-column label="用户占比">
                    <template slot-scope="{ row }">
                      {{ handleTablePercent(row) }}
                    </template>
                  </el-table-column>
                </el-table>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import echarts from "echarts";
import {
  deleteportrait,
  getDistribution, //画像信息
} from "@/api/upsapi/groupportrait";
import Sortable from "sortablejs";
import { copyObj } from "@/utils/copy";
import _ from "lodash";
import moment from "moment";
export default {
  mounted() {
    const el = this.$refs.example;
    new Sortable(el, {
      handle: ".handle",
      onStart(evt) { },
      onEnd({ newIndex, oldIndex }) { },
    });
  },
  watch: {
    targetCrowdInfo(newValue, oldValue) {
      if (!newValue.lastExecuteEndTime && !newValue.lastExecuteStatus) {
        this.compute_status = "待计算";
      } else if (newValue.lastExecuteStartTime && !newValue.lastExecuteStatus) {
        this.compute_status = "计算中";
      } else if (newValue.lastExecuteStatus == "计算成功") {
        this.compute_status = "计算成功";
        this.openDistribution = true;
        this.$nextTick(() => {
          setTimeout(() => {
            this.statementStart("bar");
          }, 800);
        });
      } else if (newValue.lastExecuteStatus == "计算失败") {
        this.compute_status = "计算失败";
      }
      this.$emit("handleComputeStatus", this.compute_status);
    },
  },
  data() {
    return {
      originCompareList: [],
      openDistribution: false,
      loadingFlag: true,
      compute_status: "待计算",
      debouncedHandleResize: null,
      targetCrowdInfo: {},
      tableDataList: [],
      radioOptions: [
        {
          label: "使用默认区间",
          value: "使用默认区间",
        },
        {
          label: "使用自定义区间",
          value: "使用自定义区间",
        },
      ],
      behaviorRadio: "使用自定义区间",
      chartTypeList: [
        {
          value: "bar",
          label: "柱状图",
        },
        {
          value: "table",
          label: "表格",
        },
        {
          value: "pie",
          label: "环形图",
        },
      ],
      firstFewItemsList: [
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
      targetType: "count_desc",
      targetTypeList: [
        {
          value: "count_desc",
          label: "按目标人群的覆盖人数降序",
        },
        {
          value: "count_asc",
          label: "按目标人群的覆盖人数升序",
        },
        {
          value: "dimension_asc",
          label: "按纬度值升序",
        },
        {
          value: "dimension_desc",
          label: "按纬度值降序",
        },
      ],
      portraitInfoList: [],
      chart: "",
      targer_chart_reset: [], //目标图表重置
      contrast_chart_reset: [], //对比下-resize bar
      targer_pieChart_reset: [], //目标图表重置
      contrastInstances_pie: [], //对比下-resize pie
      contrastList: [], //对比列表
      dimensionList: [],
      colorList: [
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
        "#2c7be5",
      ],
      selectedIdx: null,
    };
  },
  methods: {
    loadingEvent(result) {
      if (result) this.disposeEcharts();
      this.loadingFlag = result;
    },

    filterDatePicker(item) {
      let measures = (item.formula.measures && item.formula.measures[0]) || [];

      let pdValue = (typeof measures.latestTime === 'number' && typeof measures.earlistTime === 'number');
      if (pdValue) {
        let earlistTime = moment(measures.earlistTime * 1000).format("YYYY-MM-DD");
        let latestTime = moment(measures.latestTime * 1000).format("YYYY-MM-DD");

        return earlistTime + "至" + latestTime;
      } else {
        if (measures.latestTime == "now") {
          const endDate = moment().format("YYYY-MM-DD");
          const startDate = this.getDateRange(
            this.extractDays(measures.earlistTime)
          );
          return `${startDate}至${endDate}`;
        } else {
          const startDate = this.getDateRange(
            this.extractDays(measures.earlistTime)
          );
          const endDate = this.getDateRange(
            this.extractDays(measures.latestTime)
          );
          return `${startDate}至${endDate}`;
        }
      }
    },
    getDateRange(day) {
      const startDate = moment().subtract(day, "days").format("YYYY-MM-DD"); // 获取七天前的日期
      return startDate;
    },
    /**
     * 提取相对天数，如果是 '7day' 或 '-7day' 返回数字天数；
     * 如果是纯数字（如时间戳），直接返回 null 或 0（视业务需求）。
     * @param {string|number} relativeDateString
     * @returns {number|null}
     */
    extractDays(relativeDateString) {
      // 先判断是否为纯数字（时间戳），如果是则直接返回 null
      if (/^\d+$/.test(String(relativeDateString))) {
        // 你可以根据业务需要返回 null 或 0 或直接返回原值
        return null;
      }
      // 匹配 '7day' 或 '-7day' 这种格式
      const match = String(relativeDateString).match(/-?(\d+)day/);
      if (match) {
        return parseInt(match[1], 10);
      }
      return null;
    },
    handleTablePercent(row) {
      let userRate = (
        ((row.count || 0) / (row.totalTagged || 0)) *
        100
      ).toFixed(2);
      return userRate + "%";
    },
    copyPortraitList() {
      this.disposeEcharts();
      this.compute_status = "待计算";
      this.openDistribution = false;
    },
    disposeEcharts() {
      this.targer_chart_reset.map((item) => {
        if (item) {
          item.dispose();
        }
      });
      this.contrast_chart_reset.map((item) => {
        if (item) {
          item.dispose();
        }
      });
      this.targer_pieChart_reset.map((item) => {
        if (item) {
          item.dispose();
        }
      });
      this.contrastInstances_pie.map((item) => {
        if (item) {
          item.dispose();
        }
      });
    },
    // 前几项
    handleFirstFewItems($event, item, index) {
      this.commonSortItem(item, index);
    },
    // 升降序
    handleDescAsc($event, item, index) {
      this.commonSortItem(item, index);
    },
    commonSortItem(item, index) {
      let type = item.formula.filters.type;
      let sortItem = item.formula.filters.sort;
      let sort = [
        {
          property: sortItem.split("_")[0] || "count",
          direction: sortItem.split("_")[1] || "desc",
        },
      ];
      let takes = item.formula.filters.count || "10";
      getDistribution({
        id: item.id,
        takes: takes,
        sort: sort,
      }).then((res) => {
        item.contrastChartlist = [];
        let originList = this.getOriginList();
        // ******** 参数1：原始数据，参数2：对比数据 *******
        let dataList = this.processList(originList, res.data);
        dataList.forEach((subItem) => {
          if (subItem.name == this.getTargetName()) {
            item.targerChartList = subItem.distributions;
            let userRate = ((subItem.count / subItem.totalUser) * 100).toFixed(
              2
            );

            item.rate = userRate;
          } else {
            item.contrastChartlist.push(subItem);
          }
        });

        let xAxisList = [];
        let dailyData = []; // value
        item.targerChartList.forEach((chartItem) => {
          xAxisList.push(chartItem["name"]);
          dailyData.push(chartItem.count);
        });
        if (type == "bar") {
          let series = this.echartsTypeOptions(xAxisList, dailyData, "bar");
          this.$nextTick(() => {
            this.drawDevice_bar(index, series, xAxisList, item);
            if (this.contrastList.length > 0) {
              this.contrastGroupInit(
                "bar",
                item.contrastChartlist,
                index,
                item
              );
            }
          });
        } else if (type == "table") {
          this.portraitInfoList = this.portraitInfoList.map((item) => {
            item.userRate = item.rate;
            return item;
          });
        } else {
          this.statementStart(type, index, item);
          if (this.contrastList.length > 0) {
            this.contrastGroupInit(type, "", index, item);
          }
        }
      });
    },
    updateComputeStatus(targetCrowd, status, portraitInfoList) {
      if (targetCrowd) {
        setTimeout(() => {
          this.$nextTick(() => {
            this.targetCrowdInfo = targetCrowd;
          });
        }, 700);
      }
      this.compute_status = status;
    },
    getTargetName(index) {
      let portraitInfoList =
        JSON.parse(localStorage.getItem("gropPortraitInfo")) || {};
      if (portraitInfoList.formula && portraitInfoList.formula.length > 0) {
        return portraitInfoList.formula[index ? index : 0]?.name || "";
      } else {
        return "";
      }
    },
    handleDelete(item, index) {
      deleteportrait({ id: item.id }).then((res) => {
        this.$message.success("删除成功");
        this.portraitInfoList.splice(index, 1);
        if (this.portraitInfoList.length == 0) {
          this.$emit("clearPortraitInfo");
        }
        if (this.openDistribution) {
          for (const [index, item] of this.portraitInfoList.entries()) {
            let dailyData = [];
            let xAxisList = [];
            item.targerChartList.forEach((chartItem) => {
              xAxisList.push(chartItem["name"]);
              dailyData.push(chartItem.count);
            });

            const series = this.echartsTypeOptions(xAxisList, dailyData, "bar");
            this.$nextTick(() => {
              this.drawDevice_bar(index, series, xAxisList, item);
              if (this.contrastList.length > 0) {
                this.contrastGroupInit(
                  "bar",
                  item.contrastChartlist,
                  index,
                  item
                );
              }
            });
          }
        }
      });
    },
    async update_portrait_list(
      object,
      portraitList,
      contrastCrowdList,
      targetCrowd
    ) {
      this.contrastList = contrastCrowdList;
      this.targetCrowdInfo = targetCrowd;
      const addPortraitList = object.id || [];
      const matchedItems = portraitList.filter((item) =>
        addPortraitList.includes(item.id)
      );
      const updatedPortraitInfoList = [];

      // Function to implement timeout for API request
      const fetchWithTimeout = (promise, timeout = 5000) => {
        const timeoutPromise = new Promise((_, reject) =>
          setTimeout(() => reject(new Error("Request timed out")), timeout)
        );
        return Promise.race([promise, timeoutPromise]);
      };
      for (const item of matchedItems) {
        item.contrastChartlist = [];
        item.targerChartList = [];
        item.lightUpName = this.getTargetName(1);
        item.formula = JSON.parse(item.formula);
        updatedPortraitInfoList.push(item);
        // 如果计算完成 在调用信息分布接口
        if (this.openDistribution) {
          // Adding timeout
          try {
            const response = await fetchWithTimeout(
              getDistribution({
                id: item.id,
                takes: 10,
                sort: [
                  {
                    property: "count",
                    direction: "desc",
                  },
                ],
              })
            );
            if (response) {
              let originList = this.getOriginList();
              // ******** 参数1：原始数据，参数2：对比数据 *******
              let dataList = this.processList(originList, response.data);
              for (const subItem of dataList) {
                if (subItem.name === this.getTargetName()) {
                  item.targerChartList = subItem.distributions;
                  item.timestamp = dataList[0].timestamp;
                  let userRate = (
                    (subItem.count / subItem.totalUser) *
                    100
                  ).toFixed(2);
                  item.userRate = userRate;
                } else {
                  item.contrastChartlist.push(subItem);
                }
              }
            }
          } catch (error) { }
        }
      }

      // distinguish edit or add status
      if (object.type == "edit") {
        let editId = updatedPortraitInfoList[0].id;
        this.portraitInfoList = this.portraitInfoList.map((item) => {
          if (item.id == editId) {
            item = updatedPortraitInfoList[0];
          }
          return item;
        });
        this.$message.success("修改成功");
      } else {
        updatedPortraitInfoList.map((item) => {
          this.portraitInfoList.push(item);
        });
        this.$message.success("添加成功");
      }
      if (this.openDistribution) {
        for (const [index, item] of this.portraitInfoList.entries()) {
          let dailyData = [];
          let xAxisList = [];
          item.targerChartList.forEach((chartItem) => {
            xAxisList.push(chartItem["name"]);
            dailyData.push(chartItem.count);
          });

          const series = this.echartsTypeOptions(xAxisList, dailyData, "bar");
          this.$nextTick(() => {
            this.drawDevice_bar(index, series, xAxisList, item);

            if (this.contrastList.length > 0) {
              this.contrastGroupInit(
                "bar",
                item.contrastChartlist,
                index,
                item
              );
            }
          });
        }
      }
    },

    async contrastGroupInit(chartType, contrastChartlist, index, item) {
      if (chartType == "bar") {
        contrastChartlist.forEach((contrastItem, contrastIdx) => {
          const { distributions } = contrastItem;
          const { valueList, xaxisList } = distributions.reduce(
            (acc, abc) => {
              acc.valueList.push(abc.count);
              acc.xaxisList.push(abc.name);
              return acc;
            },
            { valueList: [], xaxisList: [] }
          );
          let series = this.echartsTypeOptions(xaxisList, valueList, chartType);
          this.contrastDrawDevice_bar(contrastIdx, series, xaxisList, item);
        });
      } else if (chartType == "pie") {
        this.portraitInfoList[index].contrastChartlist.forEach(
          (contrastItem, contrastIdx) => {
            let series = this.echartsTypeOptions(
              [],
              contrastItem,
              chartType,
              true
            );
            this.contrastDrawDevice_pie(contrastIdx, series, item);
          }
        );
      }
    },
    getOriginList() {
      let portraitInfoList = JSON.parse(
        localStorage.getItem("gropPortraitInfo")
      );
      // this.originCompareList = portraitInfoList.formula || [];
      return portraitInfoList.formula || [];
    },
    initApiList(data, contrastCrowdList, targetCrowd) {
      // this.disposeEcharts()
      this.contrastList = contrastCrowdList;
      this.targetCrowdInfo = targetCrowd;
      this.portraitInfoList = copyObj(data);
      this.portraitInfoList.map((item) => {
        item.lightUpName =
          (contrastCrowdList.length > 0 && contrastCrowdList[0].name) || "";
        if (item.formula && this.isJsonString(item.formula)) {
          item.formula = JSON.parse(item.formula);
        } else {
          item.formula = item.formula;
        }
      });
      // **** 新增 目标人群-画像信息事件
      this.targer_chart_reset = [];
      this.contrast_chart_reset = [];
      this.targer_pieChart_reset = [];
      this.contrastInstances_pie = [];
    },

    handleClick(e, item, index) {
      let refName = item.id + "_contrastChart" + e.index;
      let contrastItem = {
        displayName: e._props.label || "",
      };
      this.scrollToSection(
        refName,
        item.formula.filters.type,
        contrastItem,
        item,
        e.index
      );
    },
    scrollToSection(refName, type, contrastItem, item, index) {
      this.$set(item, "lightUpName", contrastItem.displayName);
      const element = this.$refs[refName];
      if (!element) return;
      (type === "bar"
        ? element[0]
        : type === "pie"
          ? element[1]
          : element[2]
      ).scrollIntoView({
        behavior: "auto", // auto smooth
        block: "nearest",
        inline: "start",
      });
    }, // 切换图表
    async handleEchartType(index, event, item) {
      this.$nextTick(() => {
        if (event == "bar") {
          this.updateEcharts();
        } else if (event == "pie") {
          this.statementStart(event, index, item);
          if (this.contrastList.length > 0) {
            this.contrastGroupInit(event, "", index, item);
          }
        }
      });
    },
    updateEcharts() {
      setTimeout(() => {
        this.handleResize();
      }, 1000);
    },

    async withTimeout(promise, timeout) {
      return Promise.race([
        promise,
        new Promise((_, reject) =>
          setTimeout(() => reject(new Error("Request timed out")), timeout)
        ),
      ]);
    },
    processList(originList, compareList) {
      let result = [];
      originList.forEach((compareItem) => {
        let originItem = compareList.find(
          (item) => item.name === compareItem.name
        );
        if (originItem) {
          result.push(originItem);
        } else {
          result.push({
            name: compareItem.name,
            count: 0,
            timestamp: "",
            totalUser: 0,
            totalTagged: 0,
            distributions: [],
          });
        }
      });
      return result;
    },

    async statementStart(type, idx_ls, item) {
      if (type == "bar") {
        if (this.openDistribution) {
          for (const [index, item] of this.portraitInfoList.entries()) {
            item.targerChartList = "";
            item.contrastChartlist = [];
            try {
              const res = await this.withTimeout(
                getDistribution({
                  id: item.id,
                  takes: 10,
                  sort: [
                    {
                      property: "count",
                      direction: "desc",
                    },
                  ],
                }),
                5000
              );
              if (res.data) {
                let originList = this.getOriginList();
                // ******** 参数1：原始数据，参数2：对比数据 *******
                let dataList = this.processList(originList, res.data);
                dataList.forEach((subItem) => {
                  if (subItem.name == this.getTargetName()) {
                    item.targerChartList = subItem.distributions;
                    item.timestamp = dataList[0].timestamp;
                    let userRate = (
                      (subItem.count / subItem.totalUser) *
                      100
                    ).toFixed(2);
                    item.rate = userRate;
                  } else {
                    item.contrastChartlist.push(subItem);
                  }
                });

                let xAxisList = [];
                let dailyData = [];
                item.targerChartList.forEach((chartItem) => {
                  xAxisList.push(chartItem["name"]);
                  dailyData.push(chartItem.count);
                });

                let series = this.echartsTypeOptions(
                  xAxisList,
                  dailyData,
                  type
                );
                this.$nextTick(() => {
                  this.drawDevice_bar(index, series, xAxisList, item);
                  if (this.contrastList.length > 0) {
                    this.contrastGroupInit(
                      "bar",
                      item.contrastChartlist,
                      index,
                      item
                    );
                  }
                });
              }
            } catch (error) {
              console.error("Error:", error);
              // 可以选择跳过当前项或记录错误日志
              continue; // 跳过当前循环迭代
            }
          }

          this.portraitInfoList = this.portraitInfoList.map((item) => {
            item.userRate = item.rate;
            return item;
          });
          this.loadingFlag = false;
        }
      } else if (type == "pie") {
        let series = this.echartsTypeOptions(
          [],
          this.portraitInfoList[idx_ls],
          type
        );
        this.drawDevice_pie(idx_ls, series, item);
      }
      this.$emit("openMergeEcharts");
    },

    validTimestep(item) {
      if (!isNaN(item) && item.length === 13 && /^\d+$/.test(item)) {
        // 时间戳
        return moment(parseInt(item)).format("YYYY-MM-DD HH:mm:ss");
      } else if (
        moment(item, "YYYY-MM-DD HH:mm:ss", true).isValid() ||
        moment(item, moment.ISO_8601, true).isValid()
      ) {
        // ISO 8601 日期字符串或类似格式
        return moment(item).format("YYYY-MM-DD HH:mm:ss");
      } else {
        // 其他情况
        return item;
      }
    },

    echartsTypeOptions(xAxisList, dailyData, type, isCompare) {
      let _that = this;
      if (type == "bar") {
        return dailyData.map((data, index) => {
          return {
            name: xAxisList[index], // 对应图例项
            type: "bar",
            barMaxWidth: 60,
            data: Array(xAxisList.length)
              .fill(0)
              .map((_, i) => (i === index ? data : null)), // 只展示对应日期的柱状图
            stack: "total",
            type: "bar",
            label: {
              show: true,
              position: "top",
            },
            itemStyle: {
              normal: {
                color:
                  index < 14
                    ? this.colorList[index]
                    : this.colorList[index % 14],
              },
            },
          };
        });
      } else if (type == "pie") {
        let dataList = [];
        if (isCompare) {
          dataList = dailyData.distributions.map((item, index) => {
            item.value = item.count;
            return item;
          });
        } else {
          dataList = dailyData.targerChartList.map((item, index) => {
            item.value = item.count;
            return item;
          });
        }

        return [
          {
            type: "pie",
            radius: ["40%", "60%"],
            avoidLabelOverlap: true,
            label: {
              show: true,
              position: "outside",
              fontSize: 12,
              color: "#3E3F40",
            },
            emphasis: {
              label: {
                show: true,
                fontSize: 14,
              },
              itemStyle: {
                shadowBlur: 10,
                shadowOffsetX: 0,
                shadowColor: "rgba(0, 0, 0, 0.5)",
              },
            },
            labelLine: {
              show: true,
              length: 15,
            },
            data: dataList,
            color: _that.colorList,
          },
        ];
      }
    },

    // 柱状图
    drawDevice_bar(index, series, xAxisList, item) {
      let xAxis_name = ''
      if (item && item.type == '用户行为分布') {
        let name = (item.formula.measures && item.formula.measures[0].name) || ""
        xAxis_name = name;
      } else {
        xAxis_name = (item.formula.measures && item.formula.measures[0].displayName) || "";
      }
      const formattedData = xAxisList.map((item) => {
        if (!isNaN(item) && item.length === 13 && /^\d+$/.test(item)) {
          // 时间戳
          return moment(parseInt(item)).format("YYYY-MM-DD HH:mm:ss");
        } else if (
          moment(item, "YYYY-MM-DD HH:mm:ss", true).isValid() ||
          moment(item, moment.ISO_8601, true).isValid()
        ) {
          // ISO 8601 日期字符串或类似格式
          return moment(item).format("YYYY-MM-DD HH:mm:ss");
        } else {
          // 其他情况
          return item;
        }
      });
      // 基于准备好的dom，初始化echarts实例
      this.$nextTick(() => {
        const myChart = echarts.init(
          document.getElementById(item.id + "_targerChart" + index)
        );
        let option = {
          legend: {
            type: "scroll",
            pageButtonItemGap: 20,
            pageButtonPosition: "end",
            scrollDataIndex: 0,
            padding: [0, 35],
          },
          tooltip: {
            trigger: "axis",
            axisPointer: {
              type: "cross",
              lineStyle: {
                color: "#C0CADB",
                width: 1,
              },
            },
            formatter: function (params) {
              let _that = this;
              let res = "";

              for (let i = 0; i < params.length; i++) {
                let seriesName = params[i].seriesName || "--";

                if (
                  !isNaN(seriesName) &&
                  seriesName.length === 13 &&
                  /^\d+$/.test(seriesName)
                ) {
                  // 时间戳
                  seriesName = moment(parseInt(seriesName)).format(
                    "YYYY-MM-DD HH:mm:ss"
                  );
                }
                if (i == 0) {
                  res += "<div>" + xAxis_name + "</div>";
                }
                if (params[i].value) {
                  res +=
                    "<div style='display:flex;align-items:center;'>" +
                    ` <div style=' width: 10px; height: 10px; border-radius: 50%;background-color: ${params[i].color};'>
                  </div>` +
                    "<div style='margin-left:3px;'>" +
                    seriesName +
                    "（总人数）" +
                    " :" +
                    params[i].value +
                    "</div>" +
                    "</div>";
                }
              }
              return res;
            },
          },
          xAxis: [
            {
              type: "category",
              data: formattedData,
              // name: xAxis_name,
              // nameTextStyle: {
              //   color: "#2c7be5",
              //   fontSize: 13, // 设置字体大小
              //   // fontWeight: "bold", // 可选：设置字体粗细
              //   italic: true, // 可选：设置字体为斜体
              //   overflow: "truncate", // 超出显示省略号
              //   formatter: function (value) {
              //     return value.length > 4
              //       ? value.substring(0, 4) + "..."
              //       : value;
              //   },
              // },
              // nameLocation: "end", // 将 name 放在右边
              // boundaryGap: true,
              axisLabel: {
                interval: 0, // 强制文字产生间隔
                rotate: 25, // 旋转角度
                overflow: "truncate", // 超出显示省略号
                formatter: function (value) {
                  if (value) {
                    return value.length > 10
                      ? value.substring(0, 10) + "..."
                      : value;
                  }
                },
              },
              axisLine: {
                onZero: false,
              },
              axisTick: {
                show: false,
                alignWithLabel: false,
              },
            },
          ],
          yAxis: [
            {
              type: "value",
              axisTick: {
                show: false,
                alignWithLabel: true,
              },
              // name: "总人数",
              nameTextStyle: {
                color: "#2c7be5",
                fontSize: 13,
                fontWeight: "bold",
                italic: true,
              },
              // min: 0,
              // max: 10000,
              position: "left",
              axisLabel: {
                formatter: "{value}",
              },
            },
          ],
          dataZoom: [
            {
              type: "inside",
              startValue: 0,
              endValue: 25,
              minValueSpan: 10,
              zoomOnMouseWheel: false,
              moveOnMouseWheel: true,
              moveOnMouseMove: true,
            },
          ],
          series: series,
        };
        myChart.setOption(option, true);
        this.targer_chart_reset[index] = myChart;
        window.addEventListener("resize", this.handleResize);
      });
    },
    contrastDrawDevice_bar(contrastIdx, series, xAxisList, item) {
      let xAxis_name = ''
      if (item && item.type == '用户行为分布') {
        let name = (item.formula.measures && item.formula.measures[0].name) || ""
        xAxis_name = name;
      } else {
        xAxis_name = (item.formula.measures && item.formula.measures[0].displayName) || "";
      }
      // console.log(item, "item==》动态名称")
      const formattedData = xAxisList.map((item) => {
        if (!isNaN(item) && item.length === 13 && /^\d+$/.test(item)) {
          // 时间戳
          return moment(parseInt(item)).format("YYYY-MM-DD HH:mm:ss");
        } else if (
          moment(item, "YYYY-MM-DD HH:mm:ss", true).isValid() ||
          moment(item, moment.ISO_8601, true).isValid()
        ) {
          // ISO 8601 日期字符串或类似格式
          return moment(item).format("YYYY-MM-DD HH:mm:ss");
        } else {
          // 其他情况
          return item;
        }
      });
      let contrast_bar_chart = echarts.init(
        document.getElementById(item.id + "_contrastChart" + contrastIdx)
      );
      let option = {
        legend: {
          type: "scroll",
          pageButtonItemGap: 20,
          pageButtonPosition: "end",
          scrollDataIndex: 0,
          padding: [0, 35],
        },
        tooltip: {
          trigger: "axis",
          axisPointer: {
            type: "cross",
            lineStyle: {
              color: "#C0CADB",
              width: 1,
            },
          },
          formatter: function (params) {
            let res = "";
            for (let i = 0; i < params.length; i++) {
              let seriesName = params[i].seriesName || "--";
              if (
                !isNaN(seriesName) &&
                seriesName.length === 13 &&
                /^\d+$/.test(seriesName)
              ) {
                // 时间戳
                seriesName = moment(parseInt(seriesName)).format(
                  "YYYY-MM-DD HH:mm:ss"
                );
              }
              if (i == 0) {
                res += "<div>" + xAxis_name + "</div>";
              }
              if (params[i].value) {
                res +=
                  "<div style='display:flex;align-items:center;'>" +
                  ` <div style=' width: 10px; height: 10px; border-radius: 50%;background-color: ${params[i].color};'>
                  </div>` +
                  "<div style='margin-left:3px;'>" +
                  seriesName +
                  "（总人数）" +
                  " :" +
                  params[i].value +
                  "</div>" +
                  "</div>";
              }
            }
            return res;
          },
        },
        xAxis: [
          {
            type: "category",
            data: formattedData,
            type: "category",
            boundaryGap: true,
            axisLabel: {
              interval: 0, //强制文字产生间隔
              rotate: "0", //旋转角度
            },
            axisLine: {
              onZero: false,
            },
            axisTick: {
              show: false,
              alignWithLabel: true,
            },
            axisLabel: {
              interval: 0,
              rotate: "25",
            },
          },
        ],
        yAxis: [
          {
            type: "value",
            axisTick: {
              show: false,
              alignWithLabel: true,
            },
            // name: "总人数",
            nameTextStyle: {
              color: "#2c7be5",
              fontSize: 13,
              fontWeight: "bold",
              italic: true,
            },
            position: "left",
            axisLabel: {
              formatter: "{value}",
            },
          },
        ],
        dataZoom: [
          {
            type: "inside",
            startValue: 0,
            endValue: 15,
            minValueSpan: 10,
            zoomOnMouseWheel: false,
            moveOnMouseWheel: true,
            moveOnMouseMove: true,
          },
        ],
        series: series,
      };
      contrast_bar_chart.setOption(option, true);
      this.contrast_chart_reset.push(contrast_bar_chart);
    },
    // 环形图
    drawDevice_pie(index, series, item) {
      let xAxis_name = ''
      if (item && item.type == '用户行为分布') {
        let name = (item.formula.measures && item.formula.measures[0].name) || ""
        xAxis_name = name;
      } else {
        xAxis_name = (item.formula.measures && item.formula.measures[0].displayName) || "";
      }
      const pie_chart = echarts.init(
        document.getElementById(item.id + "_targerChartPie" + index)
      );
      const option = {
        tooltip: {
          trigger: "item",
          axisPointer: {
            type: "cross",
            lineStyle: {
              color: "#C0CADB",
              width: 1,
            },
          },
          formatter: function (params) {
            let param = params;
            let res = `<div>${xAxis_name}</div>`;
            let seriesName = param.data.name || "--";
            if (
              !isNaN(seriesName) &&
              seriesName.length === 13 &&
              /^\d+$/.test(seriesName)
            ) {
              seriesName = moment(parseInt(seriesName)).format(
                "YYYY-MM-DD HH:mm:ss"
              );
            }
            res += `
          <div style='display:flex;align-items:center;'>
            <div style='width: 10px; height: 10px; border-radius: 50%; background-color: ${param.color};'></div>
            <div style='margin-left:3px;'>
              ${seriesName}（总人数）: ${param.value}
            </div>
          </div>
        `;
            return res;
          },
        },
        legend: {
          orient: "vertical",
          right: "5%",
          type: "scroll",
          height: "94%",
          itemHeight: 14,
        },
        series: series,
      };
      pie_chart.setOption(option, true);
      this.targer_pieChart_reset[index] = pie_chart;
      window.addEventListener("resize", this.handleResize);
    },
    contrastDrawDevice_pie(index, series, item) {
      let xAxis_name = ''
      if (item && item.type == '用户行为分布') {
        let name = (item.formula.measures && item.formula.measures[0].name) || ""
        xAxis_name = name;
      } else {
        xAxis_name = (item.formula.measures && item.formula.measures[0].displayName) || "";
      }
      const contrast_pie_chart = echarts.init(
        document.getElementById(item.id + "_contrastChartPie" + index)
      );
      const option = {
        tooltip: {
          trigger: "item",
          axisPointer: {
            type: "cross",
            lineStyle: {
              color: "#C0CADB",
              width: 1,
            },
          },
          formatter: function (params) {
            let param = params;
            let res = `<div>${xAxis_name}</div>`;
            let seriesName = param.data.name || "--";
            if (
              !isNaN(seriesName) &&
              seriesName.length === 13 &&
              /^\d+$/.test(seriesName)
            ) {
              seriesName = moment(parseInt(seriesName)).format(
                "YYYY-MM-DD HH:mm:ss"
              );
            }
            res += `
          <div style='display:flex;align-items:center;'>
            <div style='width: 10px; height: 10px; border-radius: 50%; background-color: ${param.color};'></div>
            <div style='margin-left:3px;'>
              ${seriesName}（总人数）: ${param.value}
            </div>
          </div>
        `;
            return res;
          },
        },
        legend: {
          orient: "vertical",
          right: "5%",
          type: "scroll",
          height: "94%",
          itemHeight: 14,
        },
        series: series, // 确保 series 变量在此上下文中已定义
      };
      contrast_pie_chart.setOption(option, true);
      this.contrastInstances_pie.push(contrast_pie_chart);
      window.addEventListener("resize", this.handleResize);
    },

    isJsonString(str) {
      try {
        JSON.parse(str);
        return true; // 如果没有抛出异常，说明是有效的 JSON 字符串
      } catch (e) {
        return false; // 如果抛出异常，说明不是有效的 JSON 字符串
      }
    },
    // 是否拥有对比事件
    filterDisplay(item) {
      if (item.type == "标签属性分布") {
        return (
          item.formula.measures &&
          item.formula.measures.length > 0 &&
          item.formula.measures[0].displayName
        );
      } else {
        return item.formula.measures[0].name;
      }
    },
    initSort() {
      const tbody = document.querySelector(".blockArea");
      const _this = this;
      Sortable.create(tbody, {
        ghostClass: "sortable-ghost", //拖拽样式
        chosenClass: "sortable-chosen", // 被选中项的css 类名
        dragClass: "sortable-drag", // 正在被拖拽中的css类名
        animation: 360, // 拖拽延时，效果更好看
        disabled: false, // 是否开启拖拽
        group: {
          // 是否开启跨表拖拽
          pull: false,
          put: false,
        },
        onEnd({ newIndex, oldIndex }) { },
      });
    },

    handelRandio($event, item) {
      if ($event == "使用自定义区间") {
        this.$set(item.setInterval, "params", [
          {
            start: "-∞",
            end: "",
          },
          {
            start: "",
            end: "+∞",
          },
        ]);
      }
    },
    confirmPopover() {
      this.closePopover();
    },
    closePopover() {
      if (this.$refs.customPopover.length > 0) {
        this.$refs.customPopover.map((item) => {
          item.doClose();
        });
      }
    },
    intervalBlur(event, index, item) {
      this.$set(item.setInterval.params[index + 1], "start", event);
    },
    addDevideEvent(list, item) {
      // 清空正无穷值
      this.$set(list[list.length - 1], "end", "");
      let itemObj = {
        start: "",
        end: "+∞",
      };
      list.push(itemObj);
    },
    deleteInterval(index, list) {
      list.splice(index, 1);
      this.$set(list[list.length - 1], "end", "+∞");
    },
    handleResize() {
      this.targer_chart_reset.map((item) => {
        if (item) {
          item.resize();
        }
      });
      this.contrast_chart_reset.map((item) => {
        if (item) {
          item.resize();
        }
      });
      this.targer_pieChart_reset.map((item) => {
        if (item) {
          item.resize();
        }
      });
      this.contrastInstances_pie.map((item) => {
        if (item) {
          item.resize();
        }
      });
    },
    handleEdite(item) {
      let newItem = copyObj(item);
      this.$emit("editPortraitInfo", newItem);
    },
  },
  beforeDestroy() {
    window.removeEventListener("resize", this.handleResize);
    // window.removeEventListener("resize", this.debouncedHandleResize);
  },
};
</script>

<style lang="scss" scoped>
.el-icon-close {
  margin-left: 5px;
  cursor: pointer;
}

.el-icon-close:hover {
  color: #2c7be5;
}

::v-deep {
  .el-input--medium .el-input__inner {
    height: 30px;
    line-height: 30px;
  }

  ::-webkit-scrollbar {
    height: 8px;
  }

  ::-webkit-scrollbar-thumb {
    background-color: #888;
    border-radius: 10px;
  }

  ::-webkit-scrollbar-thumb:hover {
    background-color: #555;
  }
}

.custom_select {
  width: 90px;

  ::v-deep {
    .el-input--medium .el-input__inner {
      height: 30px;
      line-height: 30px;
    }

    .el-input__suffix {
      display: flex;
      align-items: center;
    }

    .el-input--medium .el-input__icon {
      line-height: 30px;
    }

    .el-input--medium .el-input__inner {
      font-size: 12px;
    }
  }
}

.anchorPoint {
  display: flex;
  margin-right: 15px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 600px;
}

.container {
  padding: 20px;
  box-sizing: border-box;
  width: 100%;
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;

  .distribute_status {
    display: flex;
    justify-content: center;
    height: 300px;
    align-items: center;
    font-size: 15px;

    .info {
      height: 230px;
      width: 500px;

      border-radius: 6px;
      display: flex;
      justify-content: center;
      align-items: center;
      background: #eaf2fc;

      p {
        font-size: 20px;
        color: #4d4d4d;
        font-weight: 600;
        line-height: 40px;
      }
    }
  }

  .blockArea {
    height: 450px;
    border-radius: 6px;
    border: 1px solid #eeecec;
    margin-bottom: 20px;

    .header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      position: relative;
      border-bottom: 1px solid #eeecec;

      .header_left {
        width: calc(100% - 200px);
        padding: 10px;
        box-sizing: border-box;

        line-height: 20px;

        .ectTitle {
          color: #8a8989;
          display: flex;
          flex-wrap: wrap;
          font-size: 12px;

          .ectItem {
            padding: 0 3px;
            color: #0c0b0b;
          }
        }
      }

      .header_right {
        width: 200px;
        text-align: right;
        margin-right: 20px;
        margin-top: 10px;

        span {
          font-size: 13px;
          color: #2c7be5;
          cursor: pointer;
        }
      }

      .time_stamp {
        color: #8a8989;
        display: flex;
        font-size: 12px;
        position: absolute;
        right: 20px;
        top: 20px;
      }
    }
  }
}
</style>
