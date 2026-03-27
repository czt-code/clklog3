<template>
  <div>
    <div class="chartsIcon">
      <div style="display: flex">
        <div id="chartOne" class="chartStyle"></div>
        <div id="chartTwo" class="chartStyle"></div>
      </div>
      <flowPoint
        ref="flowPoint"
        @flowPoint="flowPoint"
        style="margin-top: 50px"
      ></flowPoint>

      <div>
        <div class="public-Table-minHeight">
          <el-table
            :data="equipmentList"
            :header-cell-style="{ textAlign: 'center', background: '#f7fafe ' }"
            :cell-style="{ textAlign: 'center' }"
            border
            class="public-radius"
            @sort-change="sortChange($event)"
            style="width: 100%"
          >
            <el-table-column
              label="序号"
              type="index"
              width="80"
              align="center"
            >
              <template slot-scope="scope">
                <span v-text="getIndex(scope.$index)"> </span>
              </template>
            </el-table-column>
            <el-table-column prop="device" label="设备类型" width="150" />

            <el-table-column prop="date" label="流量基础指标">
              <el-table-column
                v-if="pv"
                prop="pv"
                label="浏览量"
                sortable="custom"
              />
              <el-table-column
                v-if="pvRate"
                prop="pvRate"
                label="浏览量占比"
                sortable="custom"
              >
                <template slot-scope="{ row }">
                  {{ row.pvRate | percenTable }}
                </template>
              </el-table-column>
              <el-table-column
                v-if="visitCount"
                prop="visitCount"
                label="访问次数"
                sortable="custom"
              />
              <el-table-column
                v-if="uv"
                prop="uv"
                label="访客数"
                sortable="custom"
              />
              <el-table-column
                v-if="newUv"
                prop="newUv"
                label="新访客数"
                sortable="custom"
              />

              <el-table-column
                v-if="newUvRate"
                prop="newUvRate"
                label="新访客数占比"
                sortable="custom"
              >
                <template slot-scope="{ row }">
                  {{ row.newUvRate | percenTable }}
                </template>
              </el-table-column>
              <el-table-column
                v-if="ipCount"
                prop="ipCount"
                label="IP数"
                sortable="custom"
              />
            </el-table-column>
            <el-table-column prop="date" label="流量质量指标">
              <el-table-column
                v-if="bounceRate"
                prop="bounceRate"
                label="跳出率"
                sortable="custom"
              >
                <template slot-scope="{ row }">
                  {{ row.bounceRate | percenTable }}
                </template>
              </el-table-column>
              <el-table-column
                v-if="avgVisitTime"
                prop="avgVisitTime"
                label="平均访问时长"
                sortable="custom"
              >
                <template slot-scope="{ row }">
                  {{ row.avgVisitTime | formatTime }}
                </template>
              </el-table-column>
              <el-table-column
                v-if="avgPv"
                prop="avgPv"
                label="平均访问页数"
                sortable="custom"
              >
                <template slot-scope="{ row }">
                  {{ row.avgPv | averageRules }}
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
            layout=" total,sizes, prev, pager, next, jumper"
            :total="total"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
          />
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import echarts from "echarts";
import flowPoint from "@/components/flowPoint/index";
import { averageRules } from "@/utils/percent";
import { getDeviceDetailApi } from "@/api/trackingapi/device";
import { copyObj } from "@/utils/copy";
export default {
  components: { flowPoint },
  data() {
    return {
      chartOne: null,
      chartTwo: null,
      cologStyle: this.$store.state.settings.cologStyle,
      checkLable: ["浏览量", "访客数", "访问次数"],
      channelList: ["pv", "visitCount", "newUvRate", "pvRate"],
      flowQuality: ["avgPv"],
      equipmentList: [],
      pv: false,
      visitCount: false,
      newUv: false,
      uv: false,
      ipCount: false,
      avgPv: false,
      avgVisitTime: false,
      bounceRate: false,
      pvRate: false,
      newUvRate: false,

      mergedArr: [],
      current: {
        size: 10,
        page: 1,
        sortName: null,
        sortOrder: null,
      },
      currentPage: 1,
      total: 0,
      pageSize: 10,
      commonParams: {},
      // 单选操作
      chekLabelList: {
        uvName: [],
        uv: [],
        avgPvName: [],
      },
    };
  },
  mounted() {},
  methods: {
    equipmentTableEvent(val, commonParams, pageNum) {
      this.commonParams = commonParams;
      this.equipmentList = val.rows;
      this.total = val.total;
      if (pageNum == 1) {
        let chartOneList = copyObj(val.rows);
        this.chekLabelList.uv = [];
        this.chekLabelList.uvName = [];
        let uvList = chartOneList.reverse();
        uvList.map((item) => {
          this.chekLabelList.uv.push(item.uv);
          this.chekLabelList.uvName.push(item.device);
        });
        this.uvApiEcharts();
      }
      this.getDeviceDetail("desc", "avgPv");
    },
    PagingEvent(res) {
      //分页事件
      this.equipmentList = res.rows;
      this.total = res.total;
    },
    getDeviceDetail(sort, label) {
      let params = copyObj(this.commonParams);
      params.sortName = label;
      params.sortOrder = sort;
      params.pageNum = 1;
      params.pageSize = 10;
      // if (params.province.length > 0) {
      //   params.country = ["中国"];
      // } else {
      //   params.country = [];
      // }
      getDeviceDetailApi(params).then((res) => {
        if (res.code == 200) {
          if (label == "uv") {
            this.chekLabelList.uv = [];
            this.chekLabelList.uvName = [];
            let uvList = res.data.rows.reverse();
            uvList.map((item) => {
              this.chekLabelList.uv.push(item.uv);
              this.chekLabelList.uvName.push(item.device);
            });
            this.uvApiEcharts();
          } else {
            this.chekLabelList.avgPv = [];
            this.chekLabelList.avgPvName = [];
            let avgList = res.data.rows.reverse();
            avgList.map((item) => {
              let avgPv = this.$options.filters.averageRulesTable(item.avgPv);
              this.chekLabelList.avgPv.push(avgPv);
              this.chekLabelList.avgPvName.push(item.device);
            });
            this.avgPvApiEcharts();
          }
        }
      });
    },

    uvApiEcharts() {
      this.chartOne = echarts.init(document.getElementById("chartOne"));
      const option = {
        tooltip: {
          trigger: "axis",
        },
        legend: {
          data: ["访客数"],
          x: "center",
        },
        grid: {
          left: "15%",
          top: "5%",
          bottom: "10%",
        },
        yAxis: [
          {
            type: "category",

            axisTick: {
              show: false,
              alignWithLabel: true,
            },
            data: this.chekLabelList.uvName,
          },
        ],
        xAxis: [
          {
            type: "value",
            axisTick: {
              show: false,
              alignWithLabel: true,
            },
            axisLabel: {
              interval: 0,
              rotate: "26",
            },
          },
        ],
        series: [
          {
            name: "访客数",
            type: "bar",
            barWidth: 10,
            data: this.chekLabelList.uv,
            label: {
              show: true,
              position: "right",
            },
            itemStyle: {
              color: "#2c7be5",
            },
          },
        ],
      };
      this.chartOne.setOption(option);
      window.addEventListener("resize", () => {
        if (this.chartOne) {
          this.chartOne.resize();
        }
      });
    },
    avgPvApiEcharts() {
      this.chartTwo = echarts.init(document.getElementById("chartTwo"));
      const option = {
        tooltip: {
          trigger: "axis",
        },
        legend: {
          data: ["平均访问页数"],
          x: "center",
        },
        grid: {
          left: "15%",
          top: "5%",
          bottom: "10%",
        },
        yAxis: [
          {
            type: "category",

            axisTick: {
              show: false,
              alignWithLabel: true,
            },
            data: this.chekLabelList.avgPvName,
          },
        ],
        xAxis: [
          {
            type: "value",
            axisTick: {
              show: false,
              alignWithLabel: true,
            },
            axisLabel: {
              interval: 0,
              rotate: "26",
            },
          },
        ],
        series: [
          {
            name: "平均访问页数",
            type: "bar",
            barWidth: 10,
            data: this.chekLabelList.avgPv,
            label: {
              show: true,
              position: "right",
            },
            itemStyle: {
              color: "#2c7be5",
            },
          },
        ],
      };
      this.chartTwo.setOption(option);
      window.addEventListener("resize", () => {
        if (this.chartTwo) {
          this.chartTwo.resize();
        }
      });
    },

    averageRulesEvent(num) {
      return averageRules(num);
    },
    getIndex($index) {
      return (this.currentPage - 1) * this.pageSize + $index + 1;
    },

    sortChange(e) {
      if (e.order && e.order == "ascending") {
        // 降序
        this.current.sortName = e.prop;
        this.current.sortOrder = "asc";
        this.$emit("currentPage", this.current);
      } else if (e.order && e.order == "descending") {
        // 升序
        this.current.sortName = e.prop;
        this.current.sortOrder = "desc";
        this.$emit("currentPage", this.current);
      } else {
        this.current.sortName = null;
        this.current.sortOrder = null;
        this.$emit("currentPage", this.current);
      }
    },
    handleSizeChange(val) {
      this.current.size = val;
      this.$emit("currentPage", this.current);
    },
    handleCurrentChange(val) {
      this.current.page = val;
      this.$emit("currentPage", this.current);
    },
    initCurrentPage() {
      this.currentPage = 1;
    },
    flowPoint(val) {
      if (val.length > 0) {
        if (val.includes("pv")) {
          this.pv = true;
        } else {
          this.pv = false;
        }
        if (val.includes("visitCount")) {
          this.visitCount = true;
        } else {
          this.visitCount = false;
        }
        if (val.includes("newUv")) {
          this.newUv = true;
        } else {
          this.newUv = false;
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
        if (val.includes("avgPv")) {
          this.avgPv = true;
        } else {
          this.avgPv = false;
        }
        if (val.includes("avgVisitTime")) {
          this.avgVisitTime = true;
        } else {
          this.avgVisitTime = false;
        }
        if (val.includes("bounceRate")) {
          this.bounceRate = true;
        } else {
          this.bounceRate = false;
        }
        if (val.includes("pvRate")) {
          this.pvRate = true;
        } else {
          this.pvRate = false;
        }
        if (val.includes("newUvRate")) {
          this.newUvRate = true;
        } else {
          this.newUvRate = false;
        }
      }
    },
  },
};
</script>
<style lang="scss" scoped>
::v-deep {
  @import "~@/styles/components/el-pagination.scss";
}
@import "~@/styles/components/custom-select.scss";
.chartStyle {
  width: 50%;
  height: 400px;
}
.chartsIcon {
  box-sizing: border-box;

  padding-top: 1px;
  min-height: 600px;
  background: #fff;
  border-radius: 6px;
  padding: 22px;
}
</style>
