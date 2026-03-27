<template>
  <div>
    <div class="public-block table_contain" style="border-radius: 6px">
      <div
        class="block_online block-main public-hoverItem"
        style="min-height: 300px"
      >
        <el-row>
          <div class="public-firstHead"></div>
          <span class="public_firstHead">分群详情</span>
          <div style="margin: 15px 15px 15px">
            <div class="public-secondHead" style="display: flex">
              {{ groupDetail.name }}
              <div
                class="public-threeHead"
                style="margin-left: 30px; color: #2c7be5"
              >
                {{ groupDetail.status }}
              </div>
            </div>
            <div
              class="public-threeHead"
              style="color: #a5a5a5; margin: 10px; height: 15px"
            >
              {{ groupDetail.description }}
            </div>

            <div
              class="public-threeHead"
              style="
                color: #2c7be5;
                margin: 10px;
                height: 15px;

                font-weight: 600;
                align-items: baseline;
                display: flex;
              "
            >
              <div
                style="cursor: pointer"
                @click="handleUsersDetail(groupDetail)"
              >
                <!-- <el-popover
                  placement="top-start"
                  title="标题"
                  width="200"
                  trigger="hover"
                  content="这是一段内容,这是一段内容,这是一段内容,这是一段内容。"
                >
                  <p slot="reference">2000人</p> -->
                <!-- </el-popover> -->
                20001人
              </div>
              <div
                style="
                  margin-left: 15px;
                  color: #a5a5a5;
                  font-weight: 500;
                  font-size: 12px;
                "
              >
                {{ groupDetail.updateTime | formatDateHMS }}
              </div>
            </div>
            <div
              class="public-threeHead"
              style="
                color: #2c7be5;
                margin: 10px;
                height: 15px;
                cursor: pointer;
                display: flex;
                font-size: 12px;
              "
              @click="findGroupHandle()"
            >
              查看分群规则 <i class="el-icon-arrow-right"></i>
            </div>
            <!-- tabs -->
            <div
              id="historyLine"
              style="width: 100%; height: 300px; margin-top: 15px"
            ></div>
            <el-table
              class="public-radius"
              :header-cell-style="{
                textAlign: 'center',
                background: '#f7fafe  ',
              }"
              border
              :cell-style="{ textAlign: 'center' }"
              :data="tableData"
              style="width: 90%; margin: 30px"
            >
              <el-table-column prop="name" label="计算基准时间">
              </el-table-column>
              <!-- historyParams[0].name -->
              <el-table-column prop="rate" :label="'计算详情'">
                <template slot-scope="{ row }">
                  <div
                    style="
                      display: flex;
                      justify-content: center;
                      padding: 5px 0;
                    "
                  >
                    <div>成功</div>
                    <div style="margin-left: 10px">2024-9-09 12:09:28</div>
                  </div>
                </template>
              </el-table-column>
              <el-table-column :label="'分群人数'"></el-table-column>
              <el-table-column :label="'操作'">
                <template>
                  <i
                    class="el-icon-user-solid"
                    style="
                      background-color: #27b927;
                      color: #0d782e;
                      cursor: pointer;
                      font-size: 18px;
                      border-radius: 2px;
                    "
                  ></i>
                </template>
              </el-table-column>
            </el-table>
            <el-date-picker
              v-if="activePrototype == 'history'"
              style="position: absolute; right: 16px; top: 70px; height: 30px"
              v-model="historydate"
              type="daterange"
              align="right"
              unlink-panels
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              :picker-tagOptions="pickerOptions"
            >
            </el-date-picker>
          </div>
        </el-row>
      </div>
    </div>
    <usersDialog ref="usersdialog"></usersDialog>
  </div>
</template>

<script>
import usersDialog from "./components/users-dialog.vue";
import moment from "moment";
import echarts from "echarts";
import _ from "lodash";
import { get } from "@/api/upsapi/usergroup";
import resize from "@/components/Charts/mixins/resize";
export default {
  mixins: [resize],
  components: {
    usersDialog,
  },
  mounted() {
    this.historyEchart();
    get({ id: this.$route.query.id }).then((res) => {
      this.groupDetail = res.data;
    });
  },
  data() {
    return {
      tagSort: "按标签值降序",
      tagOptions: [
        {
          value: "按标签值升序",
          label: "按标签值升序",
        },
        {
          value: "按标签值降序",
          label: "按标签值降序",
        },
        {
          value: "按标签覆盖人数升序",
          label: "按标签覆盖人数升序",
        },
        {
          value: "按标签覆盖人数降序",
          label: "按标签覆盖人数降序",
        },
      ],
      pickerOptions: {
        shortcuts: [
          {
            text: "最近一周",
            onClick(picker) {
              const end = new Date();
              const start = new Date();
              start.setTime(start.getTime() - 3600 * 1000 * 24 * 7);
              picker.$emit("pick", [start, end]);
            },
          },
          {
            text: "最近一个月",
            onClick(picker) {
              const end = new Date();
              const start = new Date();
              start.setTime(start.getTime() - 3600 * 1000 * 24 * 30);
              picker.$emit("pick", [start, end]);
            },
          },
          {
            text: "最近三个月",
            onClick(picker) {
              const end = new Date();
              const start = new Date();
              start.setTime(start.getTime() - 3600 * 1000 * 24 * 90);
              picker.$emit("pick", [start, end]);
            },
          },
        ],
      },
      historydate: "",
      activePrototype: "history",
      customColor: "#409eff",
      dialogVisible: false,
      groupDetail: {},
      peopleLineChart: "",
      chart: "",
      historyParams: {
        name: "10-17",
      },
      tableData: [
        {
          name: "全部",
          rate: 100,
          num: 660,
        },
        {
          name: "高度活跃",
          rate: 25,
          num: 220,
        },
        {
          name: "中度活跃",
          rate: 75,
          num: 120,
        },
        {
          name: "低度活跃",
          rate: 75,
          num: 320,
        },
      ],
    };
  },
  computed: {
    dateTime() {
      return moment().startOf("day").format("YYYY-MM-DD HH:mm:ss");
    },
    loadingTime() {
      return moment().format("YYYY-MM-DD HH:mm:ss");
    },
  },
  methods: {
    handleUsersDetail(obj) {
      this.$refs.usersdialog.openDialog(obj);
    },
    findGroupHandle() {
      this.$router.push({
        path: "creator",
        query: {
          from: "detail",
          id: this.groupDetail.id,
          createIndex: 1,
        },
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
            data: [220, 182, 191, 234, 290, 330, 310],
          },
        ],
      };
      this.chart.setOption(option);

      this.chart.on("click", function (params) {
        // 检查点击的是不是柱状图
        let dataIndex = params.dataIndex;
        _that.tableData = [];
        option.series.map((item) => {
          _that.tableData.push({
            name: item.name,
            num: item.data[dataIndex],
            rate: 30 + Math.random().toFixed(1) / 10,
          });
        });
        _that.historyParams = params;
      });
      //   window.addEventListener("resize", this.handleResize());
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
::v-deep {
  .el-range-editor--medium.el-input__inner {
    height: 33px;
  }
  .el-input--medium .el-input__inner {
    height: 33px;
  }
  .el-dialog__header {
    text-align: left;
  }
  .el-dialog__headerbtn .el-dialog__close {
    font-size: 20px;
  }
  .el-dialog {
    border-radius: 6px;
  }
  .el-dialog--center .el-dialog__body {
    padding: 15px;
    padding-top: 0px;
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
</style>
