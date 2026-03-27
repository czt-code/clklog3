<template>
  <div class="block_online block-main public-hoverItem" style="min-height: 300px; margin: 20px">
    <!-- 列表头部 -->
    <div style="margin: 35px; margin-bottom: 20px">
      <div style="
          display: flex;
          justify-content: space-between;
          margin-bottom: 20px;
        ">
        <p class="public-firstHead">用户群画像分析</p>
      </div>
      <p class="public-secondHead" style="margin-top: 35px; width: 100px">
        画像人群
      </p>
      <!-- 目标对象 -->
      <div class="portrait_block">
        <div class="portrait_block">
          <div class="targer_corwd">
            <div class="inner">
              <div class="targetPerson">目标人群</div>
              <div class="portraitName">目标人群</div>
              <div style="display: flex">
                <p class="portraitNum">
                  {{ (comparisonList.targetUser.count || 0) + "人" }}
                </p>
              </div>
              <div style="display: flex; margin-left: 30px">
                <p>占用全部用户：</p>
                {{ allRateFormate(comparisonList.targetUser) }}%
              </div>
            </div>
          </div>
        </div>
      </div>
      <!--  对比人群-->
      <div class="portrait_block" v-for="(item, index) in contrastCrowdList" :key="index">
        <div class="targer_corwd">
          <div class="inner">
            <div class="contrastPerson">对比人群</div>
            <div class="portraitName">{{ item.name }}</div>
            <div style="display: flex">
              <p class="portraitNum">
                {{
                  ((comparisonList.contrastUser[index] &&
                    comparisonList.contrastUser[index].count) ||
                    0) + "人"
                }}
              </p>
            </div>
            <div style="display: flex; margin-left: 30px">
              <p>占用全部用户：</p>
              {{ allRateFormate(comparisonList.contrastUser[index]) }}%
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 图表 -->
    <div class="block_online block-main public-hoverItem" style="min-height: 400px; margin: 20px">
      <p class="public-firstHead">画像信息</p>
      <div style="
          width: 100%;
          display: flex;
          justify-content: right;
          align-items: center;
        "></div>
      <div class="container" ref="example">
        <div class="blockArea" ref="scrollContainer" :style="contrastCrowdList.length > 0 ? 'width: 100%;' : ' width : 100%'
          " v-for="(item, index) in portraitInfoList" :key="index" :id="index">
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
                  <span class="ectItem">{{ item.userRate }} %</span>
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
                      (item.targerChartList && item.targerChartList[0].count) ||
                      0
                    }}
                  </div>
                  <p>次</p>
                </div>
              </div>

              <!-- 筛选条件 -->
              <div style="
                  display: flex;
                  padding: 10px 10px 0px 0;
                  position: relative;
                ">
                <el-select :disabled="!targetCrowdInfo.creator" v-model="defaultType" placeholder="请选择"
                  class="custom_select" @change="handleEchartType(index, $event, item)">
                  <el-option v-for="item in chartTypeList" :key="item.value" :label="item.label" :value="item.value" />
                </el-select>
                <el-select v-model="item.formula.filters.count" :disabled="!targetCrowdInfo.creator" placeholder="请选择"
                  class="custom_select" @change="handleFirstFewItems($event, item, index)" style="margin-left: 10px">
                  <el-option v-for="item in firstFewItemsList" :key="item.value" :label="item.label"
                    :value="item.value" />
                </el-select>
                <el-select :disabled="!targetCrowdInfo.creator" v-model="item.formula.filters.sort" placeholder="请选择"
                  class="custom_select" style="margin-left: 10px; width: 180px"
                  @change="handleDescAsc($event, item, index)">
                  <el-option v-for="item in targetTypeList" :key="item.value" :label="item.label" :value="item.value" />
                </el-select>
              </div>
            </div>
            <div class="time_stamp">
              最后计算时间：
              {{ item.timestamp || "--" }}
            </div>
          </div>
          <!-- 筛选条件 -->
          <div style="width: 100%; position: relative">
            <!-- 合并后的图表内容 -->
            <div v-show="defaultType == 'bar'" :id="'pdfCharts' + index" :ref="'pdfCharts' + index"
              style="width: 100%; height: 300px; margin-top: 15px"></div>

            <!-- 切换为table表格 -->
            <!-- <div
              v-show="item.formula.filters.type == 'table'"
              style="margin-top: 15px"
              :style="
                contrastCrowdList.length > 0 ? 'width: 100%' : 'width: 100%'
              "
            >
              <el-table
                height="260"
                :header-cell-style="{
                  textAlign: 'center',
                  background: '#f7fafe  ',
                }"
                :cell-style="{ textAlign: 'center' }"
                border
                class="public-radius"
                :data="tableData"
                style="width: 90%; margin-left: 5%; margin-top: 10px"
              >
                <el-table-column prop="name" label="画像人群">
                  {{ "画像目标人群" }}
                </el-table-column>
                <el-table-column sortable prop="date" :label="item.name">
                </el-table-column>

                <el-table-column sortable prop="pv" label="用户数">
                </el-table-column>
                <el-table-column sortable prop="pvRate" label="用户占比">
                </el-table-column>
              </el-table>
            </div> -->
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import echarts from "echarts";
import resize from "@/components/Charts/mixins/resize";
import moment from "moment";
import {
  getlistportrait, //获取画像信息列表
  deleteportrait,
} from "@/api/upsapi/groupportrait";
import Sortable from "sortablejs";
import { copyObj } from "@/utils/copy";
export default {
  mixins: [resize],
  mounted() { },
  data() {
    return {
      defaultType: "bar",
      isMergeViews: true,
      targetCrowdInfo: {},
      tableData: [],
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
      echartsInstances: [],
      contrastCrowdList: [], //对比列表
      contrastInstances: [], //对比充值resize
      dimensionList: ["高度活跃", "中度活跃", "低度活跃", "零度活跃"],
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
      mergeXAxis: [],
      comparisonList: {
        targetUser: {},
        contrastUser: [],
      },
    };
  },
  methods: {
    filterDatePicker(item) {
      let measures = (item.formula.measures && item.formula.measures[0]) || [];
      // let pdValue = moment(measures.earlistTime, "YYYY-MM-DD", true).isValid();
      let pdValue = (typeof measures.latestTime === 'number' && typeof measures.earlistTime === 'number');
      if (pdValue) {
        // return measures.latestTime + "至" + measures.earlistTime;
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
    allRateFormate(item) {
      if (item && item.count) {
        return ((item.count / item.totalUser) * 100).toFixed(2);
      } else {
        return 0;
      }
    },
    handleDetail() { },
    initApiList(data, contrastCrowdList, targetCrowd, comparisonList) {
      this.comparisonList = comparisonList;
      this.contrastCrowdList = contrastCrowdList;
      this.targetCrowdInfo = targetCrowd;
      // 合并图表名称
      this.mergeXAxis = [
        targetCrowd.displayName,
        ...contrastCrowdList.map((item) => item.displayName),
      ];
      this.portraitOrigin = data;
      this.portraitInfoList = copyObj(data);
      this.portraitInfoList.map((item, index) => {
        let series_list = [],
          xAxisList = [],
          unit = [];
        if (item.formula && this.isJsonString(item.formula)) {
          item.formula = JSON.parse(item.formula);
        } else {
          item.formula = item.formula;
        }
        series_list = this.processData(
          item.targerChartList,
          item.contrastChartlist
        );
        xAxisList = item.targerChartList.map((item) => item.name);
        unit = series_list.map((item) => item.name);
        this.drawDevice(index, series_list, xAxisList, unit);
      });
      setTimeout(() => {
        this.$emit("allowDownPdf");
      }, 3500);
    },
    processData(targetList, contrastList) {
      let targetNames = [];
      targetList = targetList.map((item) => {
        item.value = item.count;
        targetNames.push(item.name);
        return item;
      });
      // 创建目标人群数据
      let newArray = [
        {
          name: "目标人群",
          type: "bar",
          data: targetList,
          barMaxWidth: 100,
          label: {
            show: true,
            position: "top",
          },
        },
      ];

      // 创建对比视图数据
      contrastList.forEach((contrast) => {
        let filteredData = targetNames.map((name) => {
          let item = contrast.distributions.find((item) => {
            item.value = item.count;
            return item.name === name;
          });
          return item;
        });

        newArray.push({
          name: contrast.name,
          type: "bar",
          data: filteredData,
          barMaxWidth: 100,
          label: {
            show: true,
            position: "top",
          },
        });
      });

      return newArray;
    },

    // 设置动态目标人群-图表
    drawDevice(index, series, xAxisList, unit) {
      let _that = this;
      let setEndValue = 30;
      this.$nextTick(() => {
        const myChart = echarts.init(
          document.getElementById("pdfCharts" + index)
        );
        var option = {
          legend: {
            show: true,
            data: unit,
          },
          tooltip: {
            trigger: "axis",
            axisPointer: {
              type: "shadow", // 确保 tooltip 显示的是柱状图
            },
          },
          xAxis: {
            type: "category",
            data: xAxisList,
            axisLabel: {
              interval: 0,
            },
          },
          yAxis: {
            type: "value",
          },
          dataZoom: [
            {
              type: "inside",
              startValue: 0,
              endValue: 20,
              minValueSpan: 10,
              zoomOnMouseWheel: false,
              moveOnMouseWheel: true,
              moveOnMouseMove: true,
            },
          ],

          series: series,
          color: _that.colorList,
        };
        if (series[0].data.length > setEndValue) {
          option.dataZoom[0].show = true;
        }
        myChart.setOption(option);
        this.echartsInstances[index] = myChart;
        window.addEventListener("resize", this.handleResize);
      });
    },

    isJsonString(str) {
      try {
        JSON.parse(str);
        return true; // 如果没有抛出异常，说明是有效的 JSON 字符串
      } catch (e) {
        return false; // 如果抛出异常，说明不是有效的 JSON 字符串
      }
    },

    filterDisplay(item) {
      if (item.type == "标签属性分布") {
        return item.formula.measures[0].displayName;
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
    handleEchartType(index, item, $event) {
      // return
      this.$nextTick(() => {
        if (
          this.echartsInstances[index] &&
          this.echartsInstances[index].resize
        ) {
          this.echartsInstances[index].resize();
        }
        this.contrastInstances.map((item) => {
          if (item.resize) {
            item.resize();
          }
        });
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
      // event.target.value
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
    mathRandomEvent() {
      return [
        parseInt(Math.random() * 100),
        parseInt(Math.random() * 100),
        parseInt(Math.random() * 100),
        parseInt(Math.random() * 100),
      ];
    },
    portraitInfoListApi() {
      let query = this.$route.query;
      getlistportrait({ id: query.id }).then((res) => {
        if (res.code == 200) {
          this.portraitInfoList = res.data;
          this.portraitInfoList.map((item) => {
            if (item.formula) {
              item.formula = JSON.parse(item.formula);
            }
          });
          this.$nextTick(() => {
            this.statementStart();
          });
        }
      });
    },

    // ****** end ******
    handleResize() {
      this.echartsInstances.map((item) => {
        if (item) {
          item.resize();
        }
      });
      this.contrastInstances.map((item) => {
        if (item) {
          item.resize();
        }
      });
    },
    // ***** end  *****
    handleEdite(item) {
      this.$emit("editPortraitInfo", item);
    },
    handleDelete(item, index) {
      deleteportrait({ id: item.id }).then((res) => {
        this.$message.success("删除成功");
        this.portraitInfoListApi();
        // 重置echarts
        this.handleEchartType();
      });
    },
  },
  beforeDestroy() {
    window.removeEventListener("resize", this.handleResize);
  },
};
</script>

<style lang="scss" scoped>
// .sortable-chosen {
//   background-color: #7aa4e0 !important;
// }
// .sortable-drag {
//   background-color: #7aa4e0 !important;
// }
// .sortable-ghost {
//   opacity: 0.4;
//   // background-color: #7aa4e0 !important;
//   box-shadow: 10px 0px 12px 0 rgba(0, 0, 0, 0.7);
// }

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

  .blockArea {
    height: 450px;
    border-radius: 6px;
    border: 1px solid #eeecec;
    margin-bottom: 20px;

    .header {
      position: relative;
      display: flex;
      justify-content: space-between;
      align-items: center;
      border-bottom: 1px solid #eeecec;

      .header_left {
        width: calc(100% - 100px);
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

      .time_stamp {
        display: flex;
        color: #8a8989;
        font-size: 12px;
        position: absolute;
        right: 20px;
        top: 20px;
      }
    }

    .selectTabs {
      display: flex;
    }
  }
}

.portrait_block {
  display: flex;
  align-items: center;
  margin-top: 20px;
  width: 100%;

  .targer_corwd {
    width: 80%;
    min-height: 40px;
    border: 1px solid #e8e8e9;

    border-radius: 2px;
    box-sizing: border-box;
    display: flex;
    align-items: center;

    .inner {
      position: relative;
      display: flex;
      padding: 0 10px;
      height: 25px;
      line-height: 25px;
      color: #4d4d4d;
      font-size: 12px;
      width: 100%;

      .targetPerson {
        height: 25px;
        padding: 0 3px;
        color: #2c7be5;
        border-radius: 2px;
        background: #a6c9f7;
      }

      .contrastPerson {
        height: 25px;
        padding: 0 3px;
        color: #168126;
        border-radius: 2px;
        background: #d2f8d8;
      }

      .portraitName {
        margin: 0 10px;
        width: 200px;
        overflow: hidden;
        text-overflow: ellipsis;
        font-size: 14px;
        white-space: nowrap;
      }

      .portraitNum {
        padding: 0 2px;
        border-bottom: 1px solid #2c7be5;
        cursor: pointer;
      }

      .portraitNum:hover {
        color: #2c7be5;
      }
    }
  }

  .zc_btn {
    margin-left: 20px;
  }
}
</style>
