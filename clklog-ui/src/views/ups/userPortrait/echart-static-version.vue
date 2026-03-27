<template>
  <div class="container" ref="example">
    <div
      class="blockArea"
      ref="scrollContainer"
      :style="contrastList.length > 0 ? 'width: 100%;' : ' width : 48%'"
      v-for="(item, index) in portraitInfoList"
      :key="index"
    >
      <div class="header" style="cursor: move">
        <div class="header_left">
          <span
            >{{
              filterDisplay(item)
            }}
            &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;的分布</span
          >
          <div class="reasonFont">
            <p>画像目标人群中</p>
            <span>{{ 80.21 }} %</span>
            <p>拥有</p>
            <span
              style="
                margin: 0 3px;
                max-width: 250px;
                overflow: hidden;
                text-overflow: ellipsis;
              "
              >{{ filterDisplay(item) }}</span
            >
            <p>属性;</p>
          </div>
        </div>
        <div class="header_right">
          <span @click="handleEdite(item)">编辑</span>
          <span @click="handleDelete(item, index)">删除</span>
        </div>
      </div>
      <!-- 条件筛选 -->
      <div style="display: flex; padding: 10px; position: relative">
        <el-select
          v-model="item.formula.filters.type"
          placeholder="请选择"
          class="custom_select"
          @change="handleEchartType(index)"
        >
          <el-option
            v-for="item in chartTypeList"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
        <el-select
          v-model="item.formula.filters.count"
          placeholder="请选择"
          class="custom_select"
          style="margin-left: 10px"
        >
          <el-option
            v-for="item in firstFewItemsList"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
        <el-select
          v-model="item.formula.filters.sort"
          placeholder="请选择"
          class="custom_select"
          style="margin-left: 10px"
        >
          <el-option
            v-for="item in targetTypeList"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
        <!-- 设置锚点定位功能 -->
        <div
          v-if="contrastList.length > 0"
          style="
            position: absolute;
            display: flex;
            top: 20px;
            left: 48%;
            width: 50%;
            padding-bottom: 5px;
            z-index: 999;
            border-bottom: 1px solid rgb(211 211 211);
          "
        >
          <div
            v-for="(contrastItem, contrastIdx) in contrastList"
            :key="contrastIdx"
            class="anchorPoint"
          >
            <div
              @click.prevent="
                scrollToSection(
                  'contrastChart' + index + contrastIdx,
                  item.formula.filters.type
                )
              "
              id="myAnchor"
            >
              {{ contrastItem.displayName }}
            </div>
          </div>
        </div>
        <!-- 行为分析模块下的筛选条件 -->
        <!-- 画像区间设置 start -->
        <el-popover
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
            <!-- 区间范围 -->
            <div
              v-if="item.formula.filters.setInterval.name == '使用自定义区间'"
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
                      style="margin-left: 10px; width: 60px; text-align: center"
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
                    <!-- 最后一个正无穷 -->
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
                      @input="intervalBlur($event, index, item.formula.filters)"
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
                @click="addDevideEvent(item.formula.filters.setInterval.params)"
              >
                <i class="el-icon-plus"></i>增加区间
              </div>
            </div>
            <!-- end -->
          </div>
          <div style="display: flex; justify-content: center; margin-top: 15px">
            <el-button class="zc_btn_default" @click="closePopover(index)"
              >取消</el-button
            >
            <el-button class="zc_btn" @click="confirmPopover">确定</el-button>
          </div>
        </el-popover>

        <!-- end -->
      </div>

      <div class="selectTabs"></div>

      <div
        style="display: flex; overflow: auto; width: 100%; position: relative"
      >
        <div
          style="
            font-size: 12px;
            color: #8a8989;
            margin-left: 15px;
            position: absolute;
          "
        >
          目标人群
        </div>
        <!-- 目标人群-chart -->
        <div
          v-show="item.formula.filters.type == 'bar'"
          :id="'targerChart' + index"
          :ref="'targerChart' + index"
          style="height: 300px; flex: 1; margin-top: 15px"
          :style="contrastList.length > 0 ? 'width: 48%' : 'width: 100%'"
        ></div>

        <!-- 切换为table表格 -->
        <div
          v-show="item.formula.filters.type == 'table'"
          style="margin-top: 15px"
          :style="contrastList.length > 0 ? 'width: 48%' : 'width: 100%'"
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
            <el-table-column prop="name" label="画像人群1">
              {{ "画像目标人群" }}
            </el-table-column>
            <el-table-column sortable prop="date" :label="item.name">
            </el-table-column>

            <el-table-column sortable prop="pv" label="用户数">
            </el-table-column>
            <el-table-column sortable prop="pvRate" label="用户占比">
            </el-table-column>
          </el-table>
        </div>

        <!-- 对比人群-chart -->
        <div
          v-if="contrastList.length > 0"
          style="
            display: flex;
            overflow-x: auto;
            width: 52%;
            white-space: nowrap;
          "
        >
          <div
            v-for="(contrastItem, contrastIdx) in contrastList"
            :key="contrastIdx"
            style="min-width: 96%; position: relative"
          >
            <div
              style="
                text-align: left;
                font-size: 12px;
                height: 15px;
                color: #8a8989;
                z-index: 999;
                overflow: hidden;
                text-overflow: ellipsis;
              "
            >
              {{ contrastItem.displayName }}
              <!-- <a :href="'#' + 'contrastChart' + index + contrastIdx">{{
                contrastItem.displayName
              }}</a> -->
            </div>
            <div
              v-show="item.formula.filters.type === 'bar'"
              :id="'contrastChart' + index + contrastIdx"
              :ref="'contrastChart' + index + contrastIdx"
              style="height: 300px; flex: 1; width: 100%"
            ></div>
            <!-- 切换为table表格 -->
            <div
              v-show="item.formula.filters.type === 'table'"
              style="height: 300px; flex: 1; width: 100%"
              :ref="'contrastChart' + index + contrastIdx"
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
                <el-table-column prop="name" label="画像人群2">
                  {{ "画像目标人群" }}
                </el-table-column>
                <el-table-column sortable prop="date" :label="item.name">
                </el-table-column>

                <el-table-column sortable prop="pv" label="用户数">
                </el-table-column>
                <el-table-column sortable prop="pvRate" label="用户占比">
                </el-table-column>
              </el-table>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import echarts from "echarts";
import resize from "@/components/Charts/mixins/resize";

import {
  getlistportrait, //获取画像信息列表
  deleteportrait,
} from "@/api/upsapi/groupportrait";
import Sortable from "sortablejs";
export default {
  mixins: [resize],
  mounted() {
    const el = this.$refs.example;
    let _this = this;
    new Sortable(el, {
      onEnd({ newIndex, oldIndex }) {
        // console.log(newIndex, oldIndex, "执行了----");
        // console.log(_this.portraitInfoList, "_this.portraitInfoList---");
        // const movedItem = this.portraitInfoList[oldIndex];
        // this.portraitInfoList.splice(oldIndex, 1); // 删除
        // this.portraitInfoList.splice(newIndex, 0, movedItem); //添加元素
      },
    });
  },
  data() {
    return {
      tableData: [
        {
          date: "2024-05-02",
          pv: "2132",
          pvRate: "1234",
        },
        {
          date: "2023-05-04",
          pv: "3210",
          pvRate: "9873",
        },
        {
          date: "2023-11-04",
          pv: "3110",
          pvRate: "98173",
        },
        {
          date: "2022-05-04",
          pv: "13210",
          pvRate: "49873",
        },
      ],
      radioOptions: [
        {
          label: "使用默认区间",
          value: "使用默认区间",
        },
        // {
        //   label: "使用离散数字",
        //   value: "使用离散数字",
        // },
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
      // firstFewItems: 7,
      firstFewItemsList: [
        {
          value: 7,
          label: "前7项",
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
      targetType: "按目标人群的覆盖人数降序",
      targetTypeList: [
        {
          value: "按目标人群的覆盖人数降序",
          label: "按目标人群的覆盖人数降序",
        },
        {
          value: "按目标人群的覆盖人数升序",
          label: "按目标人群的覆盖人数升序",
        },
        {
          value: "按纬度值升序",
          label: "按纬度值升序",
        },
        {
          value: "按纬度值降序",
          label: "按纬度值降序",
        },
      ],
      // chartType: "柱状图",
      portraitInfoList: [],
      chart: "",
      echartsInstances: [],
      contrastList: [], //对比列表
      contrastInstances: [], //对比充值resize
    };
  },
  methods: {
    scrollToSection(refName, type) {
      const element = this.$refs[refName];
      (type === "bar" ? element[0] : element[1]).scrollIntoView({
        behavior: "smooth",
        block: "nearest",
        inline: "start",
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
    initApiList(data, contrastList) {
      this.portraitInfoList = data;
      this.portraitInfoList.map((item) => {
        if (item.formula && this.isJsonString(item.formula)) {
          item.formula = JSON.parse(item.formula);
        } else {
          item.formula = item.formula;
        }
      });
      // console.log(this.portraitInfoList, "this.portraitInfoList---F");
      // **** 新增 目标人群-画像信息事件
      // this.drawDevice(data.length - 1, this.mathRandomEvent());
      this.$nextTick(() => {
        this.statementStart();
        // 对比人群 - 画像信息事件
        this.contrastGroupInit();
      });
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
        onEnd({ newIndex, oldIndex }) {},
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
    //******  画像信息 目标人群图形列表******
    // statementData数据为调用借口返回的数据，本处不多做展示，数据结构如下方图
    // ***** start  *****
    statementStart() {
      this.portraitInfoList.forEach((item, index) => {
        let series = this.mathRandomEvent();
        let XData = this.mathRandomEvent();
        this.drawDevice(index, series, XData);
      });
    },
    drawDevice(index, series, XData, unit) {
      var seriesArray = [];
      // 基于准备好的dom，初始化echarts实例
      let _that = this;
      let series2 = this.mathRandomEvent();
      this.$nextTick(() => {
        const myChart = echarts.init(
          document.getElementById("targerChart" + index)
        );
        let num1 = parseInt(Math.random() * 1000);
        let num2 = parseInt(Math.random() * 1000);
        let num3 = parseInt(Math.random() * 1000);
        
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
          legend: {
            show: true,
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
          xAxis: [
            {
              type: "category",
              data: ["高度活跃", "中度活跃", "低度活跃"],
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
            },
          ],
          yAxis: {
            type: "value",
            axisTick: {
              show: false,
              alignWithLabel: true,
            },
            axisLine: {
              show: false,
            },
          },

          series: [
            {
              name: "高度活跃",
              stack: "total",
              // barWidth: 40,
              type: "bar",
              label: {
                show: true,
                position: "top",
              },
              itemStyle: {
                normal: {
                  color: "#85dec8",
                },
              },
              data: [num1, null],
            },
            {
              name: "中度活跃",
              stack: "total",
              type: "bar",
              label: {
                show: true,
                position: "top",
              },
              itemStyle: {
                normal: {
                  color: "#ffde84",
                },
              },
              data: ["", num2, ""],
            },
            {
              name: "低度活跃",
              stack: "total",
              type: "bar",
              label: {
                show: true,
                position: "top",
              },
              itemStyle: {
                normal: {
                  color: "#c4ebad",
                },
              },

              data: ["", "", num3],
            },
          ],
        };
        myChart.setOption(option);
        this.echartsInstances[index] = myChart;
        window.addEventListener("resize", this.handleResize);
      });
    },
    //****** 对比人群 图形列表事件 ******
    contrastGroupInit() {
      // console.log(this.portraitInfoList, "画像信息");
      // console.log(this.contrastList, "对比数据");
      this.portraitInfoList.map((item, index) => {
        this.contrastList.map((contrastItem, contrastIdx) => {
          let series = this.mathRandomEvent();
          let XData = this.mathRandomEvent();
          let indexAdd = `${index}` + `${contrastIdx}`;
          this.contrastDrawDevice(indexAdd, series, XData);
        });
      });
    },
    contrastDrawDevice(index, series, XData, unit) {
      let series2 = this.mathRandomEvent();
      this.$nextTick(() => {
        const myChart = echarts.init(
          document.getElementById("contrastChart" + index)
        );

        let mCharts = echarts.init(
          document.getElementById("contrastChart" + index)
        );
        // 测试下标
        let num1 = parseInt(Math.random() * 1000);
        let num2 = parseInt(Math.random() * 1000);
        let num3 = parseInt(Math.random() * 1000);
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
          legend: {
            show: true,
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
          xAxis: [
            {
              type: "category",
              data: ["高度活跃", "中度活跃", "低度活跃"],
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
            },
          ],
          yAxis: {
            type: "value",
            axisTick: {
              show: false,
              alignWithLabel: true,
            },
            axisLine: {
              show: false,
            },
          },

          series: [
            {
              name: "高度活跃",
              stack: "total",
              // barWidth: 40,
              type: "bar",
              label: {
                show: true,
                position: "top",
              },
              itemStyle: {
                normal: {
                  color: "#85dec8",
                },
              },
              data: [num1, null],
            },
            {
              name: "中度活跃",
              stack: "total",
              type: "bar",
              label: {
                show: true,
                position: "top",
              },
              itemStyle: {
                normal: {
                  color: "#ffde84",
                },
              },
              data: ["", num2, ""],
            },
            {
              name: "低度活跃",
              stack: "total",
              type: "bar",
              label: {
                show: true,
                position: "top",
              },
              itemStyle: {
                normal: {
                  color: "#c4ebad",
                },
              },

              data: ["", "", num3],
            },
          ],
        };
        mCharts.setOption(option);
        this.contrastInstances.push(myChart);
        window.addEventListener("resize", this.handleResize);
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
    // 是否拥有对比事件
    contrastEvent(contrastList) {
      this.contrastList = contrastList;
      //初始化对比图表展示
      this.$nextTick(() => {
        this.contrastGroupInit();
      });
      // console.log(this.contrastList, "对比数据来源---");
      this.$nextTick(() => {
        // let myAnchor = document.getElementById("myAnchor");
        // console.log(myAnchor, "234myAnchor");
        // if (myAnchor) {
        //   document
        //     .getElementById("myAnchor")
        //     .addEventListener("click", function () {
        //       console.log("执行了");
        //       this.style.color = "#2c7be5"; // 直接设置元素的颜色属性
        //     });
        // }
        // document
        //   .getElementById("myAnchor")
        //   .addEventListener("click", function () {
        //     this.style.color = "#2c7be5"; // 直接设置元素的颜色属性
        //     // 如果你想在之后能够恢复原始颜色，你可以保存原始颜色
        //     // var originalColor = this.style.color;
        //     // 然后在需要的时候恢复它
        //     // this.style.color = originalColor;
        //     // 或者，你可以添加一个类来改变颜色，并在需要时移除它
        //     // this.classList.add('clicked');
        //     // ...
        //     // this.classList.remove('clicked');
        //   });
      });
    },

    historyEchart() {
      let _that = this;
      this.chart = echarts.init(document.getElementById("historyLine"));
      let option = {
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
          data: ["10-14", "10-15", "10-16", "10-17"],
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
        series: [
          {
            name: "高活跃度",
            type: "bar",
            stack: "total",
            label: {
              show: true,
            },
            emphasis: {
              focus: "series",
            },
            itemStyle: {
              normal: {
                color: "#85dec8",
              },
            },
            barWidth: 40,
            data: [320, 302, 301, 334],
          },
          {
            name: "低活跃度",
            barWidth: 40,
            type: "bar",
            stack: "total",
            label: {
              show: true,
            },
            emphasis: {
              focus: "series",
            },
            itemStyle: {
              normal: {
                color: "#2c7be5",
              },
            },
            data: [120, 132, 101, 134],
          },
          {
            name: "中度跃度",
            barWidth: 40,
            type: "bar",
            stack: "total",
            label: {
              show: true,
            },
            emphasis: {
              focus: "series",
            },
            itemStyle: {
              normal: {
                color: "#ffde84",
              },
            },
            data: [220, 182, 191, 234],
          },
        ],
      };
      this.chart.setOption(option);
    },
  },
  beforeDestroy() {
    window.removeEventListener("resize", this.handleResize);
  },
};
</script>

<style lang="scss" scoped>
.sortable-chosen {
  // background-color: #7aa4e0 !important;
}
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
// .anchorPoint:focus{
//   color: #2c7be5;
// }
.anchorPoint:hover {
  color: #2c7be5 !important;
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
      display: flex;
      justify-content: space-between;
      align-items: center;
      border-bottom: 1px solid #eeecec;
      .header_left {
        width: calc(100% - 100px);
        padding: 10px;
        box-sizing: border-box;

        line-height: 20px;
        p {
          font-size: 12px;
          color: #8a8989;
        }
        span {
          font-size: 13px;
          white-space: nowrap;
        }
        .reasonFont {
          display: flex;
          flex-wrap: wrap;
        }
      }
      .header_right {
        width: 100px;
        text-align: right;

        span {
          font-size: 13px;
          color: #2c7be5;
          cursor: pointer;
        }
        span:nth-child(2) {
          margin: 0 15px;
        }
      }
    }
    .selectTabs {
      display: flex;
    }
    .singItem {
    }
  }
}
</style>
