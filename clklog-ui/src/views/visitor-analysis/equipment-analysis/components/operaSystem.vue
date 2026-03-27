<template>
  <div v-loading="loadingRefresh">
    <div class="chartsIcon">
      <div class="block">
        <el-select
          class="custom_select"
          v-model="checkLable"
          multiple
          placeholder="请选择"
          style="min-width: 280px"
          @change="changeChartLabel"
        >
          <el-option
            v-for="item in options"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          >
            <div style="display: flex; align-items: center">
              <span class="checkbox__inner"><div class="inner-box"></div></span>
              <span style="">{{ item.label }}</span>
            </div>
          </el-option>
        </el-select>
      </div>
      <div id="systemEchart" style="width: 80vw; height: 400px"></div>
      <flowPoint
        ref="flowPoint"
        @flowPoint="flowPoint"
        style="margin-top: 50px"
      ></flowPoint>

      <div>
        <div class="public-Table-minHeight">
          <el-table
            :data="operaSystemList"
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
            <el-table-column prop="os" label="设备类型" width="150" />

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
        <!-- 当前接口不支持分页 -->
        <!-- <div class="block">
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
        </div> -->
      </div>
    </div>
  </div>
</template>

<script>
import echarts from "echarts";
import { getOperaSystemApi } from "@/api/trackingapi/device";
import flowPoint from "@/components/flowPoint/system.vue";
import { averageRules } from "@/utils/percent";
import { formatTime } from "@/utils/format";
export default {
  components: { flowPoint },
  data() {
    return {
      loadingRefresh: false,
      cologStyle: this.$store.state.settings.cologStyle,
      checkLable: ["访客数", "访问次数", "IP数"],
      options: [
        {
          value: "浏览量",
          label: "浏览量",
        },
        {
          value: "访客数",
          label: "访客数",
        },
        {
          value: "访问次数",
          label: "访问次数",
        },
        {
          value: "IP数",
          label: "IP数",
        },
        {
          value: "跳出率",
          label: "跳出率",
        },
      ],
      channelList: ["pv", "visitCount", "newUvRate", "pvRate"],
      flowQuality: ["avgPv"],
      operaSystemList: [],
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
      currentPage: 1,
      pageSize: 10,
      total: 0,
      commonParams: {},
      // 单选操作
      chekLabelList: {
        statTime: [],
        pv: [],
        uv: [],
        visitCount: [],
        ipCount: [],
        bounceRate: [],
      },
    };
  },
  methods: {
    operaSystemEvent(commonParams) {
      this.loadingRefresh = true;
      this.commonParams = commonParams;
      // if (this.commonParams.province.length > 0) {
      //   this.commonParams.country = ["中国"];
      // } else {
      //   this.commonParams.country = [];
      // }
      // this.commonParams.pageNum = this.currentPage;
      // this.commonParams.pageSize = this.pageSize;
      getOperaSystemApi(this.commonParams)
        .then((res) => {
          if (res.code == 200) {
            this.loadingRefresh = false;
            this.operaSystemList = res.data;
            this.total = res.data.length;
            this.deviceEchartEvent();
          }
        })
        .catch(() => {
          this.loadingRefresh = false;
        });
    },
    // 切换lable
    changeChartLabel(e) {
      this.deviceEchartEvent();
    },
    averageRulesEvent(num) {
      return averageRules(num);
    },
    getIndex($index) {
      return (this.currentPage - 1) * this.pageSize + $index + 1;
    },

    // 处理设备图表功能
    deviceEchartEvent() {
      this.chekLabelList.pv = [];
      this.chekLabelList.uv = [];
      this.chekLabelList.visitCount = [];
      this.chekLabelList.ipCount = [];
      this.chekLabelList.bounceRate = [];
      this.chekLabelList.statTime = [];
      for (let i = 0; i < this.operaSystemList.length; i++) {
        for (let j = 0; j < this.checkLable.length; j++) {
          if (this.checkLable[j] == "访问次数") {
            this.chekLabelList.visitCount.push(
              this.operaSystemList[i].visitCount
            );
          }
          if (this.checkLable[j] == "浏览量") {
            this.chekLabelList.pv.push(this.operaSystemList[i].pv);
          }
          if (this.checkLable[j] == "访客数") {
            this.chekLabelList.uv.push(this.operaSystemList[i].uv);
          }
          if (this.checkLable[j] == "IP数") {
            this.chekLabelList.ipCount.push(this.operaSystemList[i].ipCount);
          }
          if (this.checkLable[j] == "跳出率") {
            this.chekLabelList.bounceRate.push(
              (this.operaSystemList[i].bounceRate * 100).toFixed(2)
            );
          }
        }
        this.chekLabelList.statTime.push(this.operaSystemList[i].os);
      }

      let seriesdata = [
        {
          type: "bar",
          data: this.chekLabelList.pv,
          barWidth: 20,
          barGap: "100%",
          name: "浏览量",
          label: {
            show: true,
            position: "top",
          },
          itemStyle: {
            color: this.cologStyle.$pv,
          },
        },
        {
          type: "bar",
          data: this.chekLabelList.uv,
          barWidth: 20,
          name: "访客数",
          label: {
            show: true,
            position: "top",
          },
          itemStyle: {
            color: this.cologStyle.$uv,
          },
        },
        {
          type: "bar",
          data: this.chekLabelList.visitCount,
          barWidth: 20,
          name: "访问次数",
          label: {
            show: true,
            position: "top",
          },
          itemStyle: {
            color: this.cologStyle.$visitCount,
          },
        },
        {
          type: "bar",
          data: this.chekLabelList.ipCount,
          barWidth: 20,
          name: "IP数",
          label: {
            show: true,
            position: "top",
          },
          itemStyle: {
            color: this.cologStyle.$ipCount,
          },
        },
        {
          type: "bar",
          data: this.chekLabelList.bounceRate,
          barWidth: 20,
          name: "跳出率",
          label: {
            show: true,
            position: "top",
            formatter: function (params) {
              //标签内容
              return params.value + "%";
            },
          },
          itemStyle: {
            color: "red",
          },
        },
      ];
      for (let i = 0; i < seriesdata.length; i++) {
        if (!this.checkLable.includes(seriesdata[i].name)) {
          seriesdata.splice(i--, 1);
        }
      }
      this.initEcharts(seriesdata);
    },
    initEcharts(seriesdata) {
      const sourceChart = {
        tooltip: {
          trigger: "axis",
          showContent: true,
          formatter: function (params) {
            let value = 0;
            var res = "<div><p>" + params[0].name + "</p></div>";
            for (var i = 0; i < params.length; i++) {
              if (params[i].seriesName == "跳出率") {
                value = params[i].value + "%";
              } else {
                value = params[i].value;
              }
              res += "<p>" + params[i].seriesName + ":" + value + "</p>";
            }
            return res;
          },
        },
        xAxis: {
          type: "category",
          boundaryGap: true,
          data: this.chekLabelList.statTime,
          axisLabel: {
            interval: 0,
            rotate: "30",
          },
          axisLine: {
            onZero: false,
          },
          axisTick: {
            show: false,
            alignWithLabel: true,
          },
        },
        grid: {
          bottom: "15%",
        },
        dataZoom: [
          {
            type: "inside",
            startValue: 0,
            endValue: 4,
            zoomOnMouseWheel: false,
            moveOnMouseWheel: false,
            moveOnMouseMove: false,
          },
        ],
        yAxis: {
          onZero: false,
        },
        series: seriesdata,
      };
      const systemEchart = echarts.init(
        document.getElementById("systemEchart")
      );
      systemEchart.setOption(sourceChart, true);
      window.addEventListener("resize", () => {
        systemEchart.resize();
      });
    },
    sortChange(e) {
      let commonParams = { ...this.commonParams };
      if (e.order && e.order == "ascending") {
        // 降序
        commonParams.sortName = e.prop;
        commonParams.sortOrder = "asc";
        this.operaSystemEvent(commonParams);
      } else if (e.order && e.order == "descending") {
        // 升序
        commonParams.sortName = e.prop;
        commonParams.sortOrder = "desc";
        this.operaSystemEvent(commonParams);
      } else {
        commonParams.sortName = null;
        commonParams.sortOrder = null;
        this.operaSystemEvent(commonParams);
      }
    },
    handleSizeChange(val) {
      this.pageSize = val;
      // 切换每页数量时回到第一页
      this.currentPage = 1;
      this.operaSystemEvent(this.commonParams);
    },
    handleCurrentChange(val) {
      this.currentPage = val;
      this.operaSystemEvent(this.commonParams);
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
.chartsIcon {
  box-sizing: border-box;

  padding-top: 1px;
  min-height: 600px;
  background: #fff;
  border-radius: 6px;
  padding: 22px;
}
</style>
