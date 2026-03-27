<template>
  <div>
    <el-dialog
      ref="customDialog"
      :visible.sync="centerDialogVisible"
      width="70%"
      @close="closeEvent"
      top="1vh"
    >
      <div style="min-height: 900px">
        <div
          style="
            border-radius: 6px 6px 0px 0px;
            height: 44px;
            background: #fbfcfe;
          "
        >
          <div
            style="
              font-size: 16px;
              font-weight: bold;
              line-height: 44px;
              margin-left: 16px;
              color: #4d4d4d;
            "
          >
            {{ newProvince || regionalList.province }}
          </div>
        </div>

        <!-- body -->
        <div style="padding: 16px; box-sizing: border-box">
          <!-- 筛选头部 -->
          <div
            class="public-hoverItem"
            style="
              height: 100px;
              width: 100%;
              background-color: #fbfcfe;
              border-radius: 6px;
            "
          >
            <dialogBar
              ByArea
              ref="dialogBar"
              @setFilterBarParams="setFilterBarParams"
            ></dialogBar>
          </div>
          <!-- 流量概览 -->
          <div
            class="public-hoverItem"
            style="
              height: 151px;
              background-color: #fbfcfe;
              margin-top: 16px;
              border-radius: 6px;
            "
          >
            <div class="public-firstHead" style="padding: 15px">流量概览</div>
            <contrastFlow ref="originView" byAreaAnaly></contrastFlow>
          </div>
          <!--  城市区域图例 -->
          <div
            class="public-hoverItem"
            style="
              width: 100%;
              min-height: 450px;
              background-color: #fbfcfe;
              margin: 16px 0;
              padding: 16px;
              box-sizing: border-box;
              display: flex;
            "
          >
            <div style="width: 50%; height: 560px">
              <div class="public-firstHead">地域分布图</div>
              <div id="areaCityMap" style="width: 100%; height: 500px"></div>
            </div>
            <div class="mapTable">
              <div
                style="
                  width: 500px;
                  height: 410px;
                  margin-top: 30px;
                  overflow: hidden;
                  margin-bottom: 30px;
                "
              >
                <el-table
                  class="public-radius"
                  ref="singleTable"
                  :data="mapTableTop10"
                  highlight-current-row
                  border
                  :header-cell-style="{
                    textAlign: 'center',
                    background: '#f7fafe  ',
                  }"
                  :cell-style="{ textAlign: 'center' }"
                  style="width: 100%"
                >
                  <el-table-column type="index" width="80" label="序号">
                  </el-table-column>
                  <el-table-column
                    :show-overflow-tooltip="true"
                    property="city"
                    label="地级市"
                    width="200"
                  >
                  </el-table-column>
                  <el-table-column property="visitCount" label="访问次数">
                  </el-table-column>
                  <el-table-column label="占比">
                    <template slot-scope="{ row }">
                      {{ row.visitCountRate | toFixedPoint }}
                    </template>
                  </el-table-column>
                </el-table>
              </div>
            </div>
          </div>
          <!-- 复杂表格展示与隐藏事件 -->
          <div
            class="public-hoverItem"
            style="
              min-height: 488px;
              background-color: #fbfcfe;
              padding: 25px 16px;
              box-sizing: border-box;
            "
          >
            <div class="public-firstHead">地域分布图</div>
            <flowPoint ref="flowPointClear" @flowPoint="flowPoint"></flowPoint>
            <div>
              <el-table
                class="public-radius"
                :header-cell-style="{
                  textAlign: 'center',
                  background: '#f7fafe ',
                }"
                :cell-style="{ textAlign: 'center' }"
                :data="
                  flowTableList.slice(
                    (currentPage - 1) * pageSize,
                    currentPage * pageSize
                  )
                "
                @sort-change="sortChange($event)"
                border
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
                <el-table-column prop="city" label="地级市" />
                <el-table-column prop="date" label="流量基础指标" width="150">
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
                    <template slot-scope="scope">
                      {{ percentageFun(scope.row.pvRate) }}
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
                    <template slot-scope="scope">
                      {{ percentageFun(scope.row.newUvRate) }}
                    </template>
                  </el-table-column>

                  <el-table-column
                    v-if="ipCount"
                    prop="ipCount"
                    label="IP数"
                    sortable="custom"
                  />
                </el-table-column>
                <el-table-column prop="date" label="流量质量指标" width="150">
                  <el-table-column
                    v-if="bounceRate"
                    prop="bounceRate"
                    label="跳出率"
                    sortable="custom"
                  >
                    <template slot-scope="scope">
                      {{ percentageFun(scope.row.bounceRate) }}
                    </template>
                  </el-table-column>
                  <el-table-column
                    v-if="avgVisitTime"
                    label="平均访问时长"
                    sortable="custom"
                    prop="avgVisitTime"
                  >
                    <template slot-scope="scope">
                      {{ scope.row.avgVisitTime | formatTimeTable }}
                    </template>
                  </el-table-column>
                  <el-table-column
                    v-if="avgPv"
                    prop="avgPv"
                    label="平均访问页数"
                    sortable="custom"
                  >
                    <template slot-scope="scope">
                      {{ averageRulesEvent(scope.row.avgPv) }}
                    </template>
                  </el-table-column>
                </el-table-column>
              </el-table>
              <div class="block">
                <el-pagination
                  next-text="下一页"
                  :current-page="currentPage"
                  :page-sizes="[10, 20, 30, 40]"
                  :page-size="pageSize"
                  layout="total, sizes, prev, pager, next, jumper"
                  :total="total"
                  @size-change="handleSizeChange"
                  @current-change="handleCurrentChange"
                />
              </div>
            </div>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { percentage, averageRules } from "@/utils/percent";
import { formatTime } from "@/utils/format";
import flowPoint from "@/components/flowPoint/index";
import echarts from "echarts";
import { dialogBar } from "@/layout/components";
import { copyObj } from "@/utils/copy";
import contrastFlow from "@/components/contrastFlow/index";
import {
  getAreaDetailTotalApi,
  getAreaDetailCityListApi,
} from "@/api/trackingapi/area.js";
import { provinceCode } from "@/utils/dataV.json";

export default {
  components: { dialogBar, contrastFlow, flowPoint },
  data() {
    return {
      newProvince: "",
      flowTableList: [],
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
      total: 0,
      pageSize: 10,

      current: {
        sortName: "",
        sortOrder: "",
      },

      centerDialogVisible: false,
      regionalList: {},
      dateFlag: null,
      filterBarParams: {},
      mapTableTop10: [],
    };
  },
  mounted() {},
  computed: {
    projectName() {
      return this.$store.getters.projectName;
    },
    commonParams() {
      const { projectName } = this;
      return Object.assign({ projectName }, this.filterBarParams);
    },
  },
  watch: {
    commonParams(val) {
      if (val.province.length > 0) {
        this.newProvince = val.province[0];
      }
      this.totalApiEvent();
      this.flagApi = localStorage.getItem("timeFlag");
    },
  },
  methods: {
    // 弹框清空事件
    closeEvent() {
      this.newProvince = null;
      this.$refs.dialogBar.clearEvent();
    },
    getIndex($index) {
      return (this.currentPage - 1) * this.pageSize + $index + 1;
    },
    averageRulesEvent(num) {
      return averageRules(num);
    },
    percentageFun(val) {
      if (val == 0) {
        return 0;
      } else {
        return percentage(val);
      }
    },
    sortChange(e) {
      if (e.order && e.order == "ascending") {
        // 降序
        this.current.sortName = e.prop;
        this.current.sortOrder = "ascending";
      } else if (e.order && e.order == "descending") {
        // 升序
        this.current.sortName = e.prop;
        this.current.sortOrder = "descending";
      } else {
        this.current.sortName = null;
        this.current.sortOrder = null;
      }
      if (this.current.sortName == "statTime") {
      }
      this.ascDscEvent();
    },
    ascDscEvent() {
      let nameAttr = this.current.sortName;
      if (nameAttr && this.current.sortOrder === "ascending") {
        this.flowTableList = this.flowTableList.sort(function (a, b) {
          return a[nameAttr] - b[nameAttr];
        });
      } else if (nameAttr && this.current.sortOrder === "descending") {
        this.flowTableList = this.flowTableList.sort(function (a, b) {
          return b[nameAttr] - a[nameAttr];
        });
      }
    },
    handleSizeChange(val) {
      this.currentPage = 1;
      this.pageSize = val;
    },
    handleCurrentChange(val) {
      this.currentPage = val;
    },
    //复杂表格处理
    flowPoint(val) {
      if (val) {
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
    // 测试区域地图事件
    fetchDataVApi(rows, list) {
      let mapCode = "450000_full";
      provinceCode.map((item) => {
        if (item.name == rows.province || rows.province.includes(item.name)) {
          mapCode = item.adcode + "_full";
          return;
        }
      });
      let cityList = [];
      let maxList = [];
      list.map((item) => {
        let params = {
          name: item.city + "市",
          value: item.visitCount,
          visitCountRate: item.visitCountRate || 0,
        };
        cityList.push(params);
        maxList.push(item.visitCount);
      });
      let maxValue =
        maxList.sort(function (a, b) {
          return b - a;
        })[0] || 200;
      fetch(`https://geo.datav.aliyun.com/areas_v3/bound/${mapCode}.json`)
        .then((response) => response.json())
        .then((data) => {
          this.mapContainerEvent(data, cityList, maxValue);
        });
    },
    mapContainerEvent(data, cityList, maxValue) {
      echarts.registerMap("cityCode", data);
      var areaChartMap = echarts.init(document.getElementById("areaCityMap"));
      var option = {
        visualMap: {
          min: 0,
          max: maxValue,
          realtime: false,
          calculable: true,
          inRange: {
            // color: ["lightskyblue", "yellow", "orangered"],
            color: ["#fff", "#2c7be5"],
          },
        },
        grid: {
          top: 0,
          left: "0%",

          containLabel: true,
        },
        geo: {
          aspectScale: 0.75,
          zoom: 1.1,
        },
        tooltip: {
          formatter(params) {
            let visitCountRate = 0;
            if (params.data) {
              visitCountRate = params.data.visitCountRate;
            }
            let htmlStr = `
              <div style="padding:10px;">
                <div style='font-size:14px;'> ${params.name}</div>
                <p style='text-align:left;margin-top:10px;'>
                  访问次数：${params.value || 0}<br/>
                  访问占比：${visitCountRate || 0}<br/>
                </p>
              </div>
              `;
            return htmlStr;
          },
        },
        series: [
          {
            name: "地图",
            type: "map",
            map: "cityCode",
            label: {
              show: true,
              textStyle: {
                fontSize: 8,
                position: "insideTop",
              },
            },

            data: cityList,
            // data: [
            //   { name: "钦州市", value: 22001 },
            //   { name: "河池市", value: 17001 },
            //   { name: "北海市", value: 12001 },
            //   { name: "防城港市", value: 2001 },
            // ],
          },
        ],
      };
      areaChartMap.setOption(option);
      window.addEventListener("resize", () => {
        areaChartMap.resize();
      });
    },
    totalApiEvent() {
      let params = copyObj(this.commonParams);
      if (this.newProvince) {
        params.province = [this.newProvince];
      } else {
        params.province = [this.regionalList.province];
      }
      getAreaDetailTotalApi(params).then((res) => {
        if (res.code == 200) {
          this.$refs.originView.originEvent(res.data, this.dateFlag);
          this.getCityDetail();
        }
      });
    },
    getCityDetail() {
      let params = copyObj(this.commonParams);
      params.pageSize = 10;
      params.pageNum = 1;
      if (this.newProvince) {
        params.province = this.newProvince;
      } else {
        params.province = this.regionalList.province;
      }
      getAreaDetailCityListApi(params).then((res) => {
        if (res.code == 200) {
          this.mapTableTop10 = res.data.slice(0, 10);
          this.flowTableList = res.data;
          this.total = res.data.length;
          this.fetchDataVApi(params, res.data);
        }
      });
    },
    openingEvent(rows, commonParams) {
      this.centerDialogVisible = true;
      this.regionalList = rows;
      // if (this.commonParams.startTime)
      if (this.flagApi == localStorage.getItem("timeFlag")) {
        this.totalApiEvent();
      }
      this.$nextTick(() => {
        this.$refs.dialogBar.dialogbarEvent(commonParams);
      });
    },
    setFilterBarParams(val, dateFlag) {
      this.filterBarParams = copyObj(val);
      this.dateFlag = dateFlag;
    },
  },
};
</script>

<style lang="scss" scoped>
::v-deep {
  @import "~@/styles/components/el-checkbox.scss";
  @import "~@/styles/components/el-pagination.scss";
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
