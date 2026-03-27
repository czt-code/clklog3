<template>
  <div>
    <div class="documentation-container">
      <FilterBar
        ByArea
        ByData
        bySub
        ByContrast
        @setFilterBarParams="setFilterBarParams"
      />
    </div>
    <div class="public-block">
      <div class="Overview public-hoverItem" v-loading="loadingRefresh">
        <div class="trendAnalysis public-firstHead">流量概览</div>
        <contrastFlow ref="originView" byAreaAnaly></contrastFlow>
      </div>
      <trendChart v-loading="loadingSecond" ref="trendChart" />
      <trendTable
        v-loading="loadingSecond"
        @currentPage="currentPage"
        ref="trendTable"
      />
    </div>
  </div>
</template>

<script>
import originView from "@/components/origin-view";
import contrastFlow from "@/components/contrastFlow/index";
import { FilterBar } from "@/layout/components";
import trendChart from "./components/trendChart.vue";
import trendTable from "./components/trendTable.vue";
import {
  getFlowTotalApi,
  getFlowDetailApi,
  exportFlowTrendDetailApi,
  getFlowTrendDetailApi,
} from "@/api/trackingapi/flow";
import { copyObj } from "@/utils/copy";
import { percentage } from "@/utils/percent";
export default {
  name: "TrendAnalysis",

  components: {
    FilterBar,
    trendChart,
    trendTable,
    originView,
    contrastFlow,
  },
  data() {
    return {
      contrastValue: [], //对比日期
      filterBarParams: {},
      originData: null,
      flowTotalView: {},
      allFlowList: [],
      dateFlag: null,
      emptyObj: {
        pv: 0,
        visitCount: 0,
        uv: 0,
        ipCount: 0,
        avgPv: 0,
        avgVisitTime: 0,
        bounceRate: 0,
      },
      contrastEchartList: [],
      contrastTableList: [],
      loadingRefresh: false,
      loadingSecond: false,
    };
  },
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
      this.getFlowTotalView();
      this.getFlowTrendDetail(val);
    },
  },
  methods: {
    percentageFun(val) {
      return percentage(val);
    },
    // 流量概览对比头部新版 开发状态
    getFlowTotalView() {
      let params = copyObj(this.commonParams);
      this.contrastValue = this.commonParams.contrastValue;
      delete params.contrastValue;
      if (this.dateFlag == 1) {
        this.totalApiEvent(params);
      } else if (this.dateFlag == 2) {
        params.startTime = this.commonParams.contrastValue[0];
        params.endTime = this.commonParams.contrastValue[1];
        this.totalApiEvent(params, true);
      } else if (!this.dateFlag) {
        this.totalApiEvent(params);
      } else if (this.dateFlag == 3) {
        this.totalApiEvent(params);
        let secondParams = copyObj(params);
        setTimeout(() => {
          secondParams.startTime = this.commonParams.contrastValue[0];
          secondParams.endTime = this.commonParams.contrastValue[1];
          this.totalApiEvent(secondParams, true);
        }, 300);
      }
    },
    // 流量概览
    totalApiEvent(params, flag) {
      this.loadingRefresh = true;
      // if (params.province.length > 0) {
      //   params.country = ["中国"];
      // }else{
      //   params.country = [];
      // }
      getFlowTotalApi(params)
        .then((res) => {
          if (res.code == 200) {
            this.loadingRefresh = false;
            if (flag) {
              // 对比接口数据
              this.allFlowList = [];
              let secondDateList = res.data || this.emptyObj;
              secondDateList.dateTime =
                params.startTime + " ~ " + params.endTime;
              this.allFlowList.push(this.flowTotalView, secondDateList);
              this.$refs.originView.originEvent(
                this.allFlowList,
                this.dateFlag
              );
            } else {
              if (this.dateFlag == 1 || this.dateFlag == 3) {
                this.$nextTick(() => {
                  this.flowTotalView = res.data || this.emptyObj;
                  this.flowTotalView.dateTime =
                    params.startTime + " ~ " + params.endTime;
                  this.allFlowList[0] = this.flowTotalView;
                  this.$refs.originView.originEvent(
                    this.allFlowList,
                    this.dateFlag
                  );
                });
              } else if (this.dateFlag == null) {
                this.flowTotalView = res.data || this.emptyObj;
                this.flowTotalView.dateTime =
                  params.startTime + " ~ " + params.endTime;
                this.$nextTick(() => {
                  this.$refs.originView.originEvent(
                    this.flowTotalView,
                    this.dateFlag
                  );
                });
              }
            }
          }
        })
        .catch(() => {
          this.loadingRefresh = false;
        });
    },
    getFlowTrendDetail(rows) {
      let params = copyObj(this.commonParams);
      delete params.contrastValue;
      if (this.dateFlag == 1) {
        this.getTrendDetailList(params);
      } else if (this.dateFlag == 2) {
        this.getTrendDetailList(params, true);
      } else if (!this.dateFlag) {
        this.getTrendDetailList(params);
      } else if (this.dateFlag == 3) {
        this.getTrendDetailList(params, true);
      }
    },
    //第一级接口
    getTrendDetailList(rows, flag) {
      let params = copyObj(rows);
      this.loadingSecond = true;
      // if (params.province.length > 0) {
      //   params.country = ["中国"];
      // }else{
      //   params.country = [];
      // }

      getFlowDetailApi(params)
        .then((res) => {
          if (res.code == 200) {
            this.loadingSecond = false;
            if (flag) {
              //对比数据
              res.data.dateTime = rows.startTime + " ~ " + rows.endTime;
              this.contrastEchartList[0] = res.data || [];
              this.contrastTableList[0] = res.data || [];
              this.contrastTableList[0].map((item) => {
                item.dateTime = rows.startTime + " ~ " + rows.endTime;
              });
              this.secondDateApi(params); //对比日期接口
            } else {
              // 没有对比
              this.$refs.trendTable.apiDetailList(
                JSON.parse(JSON.stringify(res.data)),
                this.commonParams,
                this.dateFlag
              );
              this.$refs.trendChart.apiDetailList(
                res.data,
                this.dateFlag,
                this.commonParams
              );
            }
          }
        })
        .catch(() => {
          this.loadingSecond = false;
        });
    },
    // echarts 二次调用对比接口
    secondDateApi(rows, flag) {
      let params = copyObj(rows);
      params.startTime = this.contrastValue[0];
      params.endTime = this.contrastValue[1];
      // if (params.province.length > 0) {
      //   params.country = ["中国"];
      // }else{
      //   params.country = [];
      // }
      getFlowDetailApi(params).then((res) => {
        if (res.code == 200) {
          res.data.dateTime = params.startTime + " ~ " + params.endTime;
          this.contrastEchartList[1] = res.data || [];
          this.contrastTableList[1] = res.data || [];
          this.contrastTableList[1].map((item) => {
            item.dateTime = params.startTime + " ~ " + params.endTime;
          });
          this.$refs.trendTable.apiDetailList(
            this.contrastTableList,
            this.commonParams,
            this.dateFlag
          );
          this.$refs.trendChart.apiDetailList(
            this.contrastEchartList,
            this.dateFlag,
            this.commonParams
          );
        }
      });
    },
    setFilterBarParams(val, dateFlag) {
      this.dateFlag = dateFlag;
      this.filterBarParams = copyObj(val);
    },
    currentPage() {
      this.tablePageEvent();
    },
    tablePageEvent() {
      let params =copyObj(this.commonParams);
      // if (params.province.length > 0) {
      //   params.country = ["中国"];
      // }else{
      //   params.country = [];
      // }
      getFlowDetailApi(params).then((res) => {
        if (res.code == 200) {
          this.$refs.trendTable.apiDetailList(
            JSON.parse(JSON.stringify(res.data)),
            this.commonParams
          );
        }
      });
    },
  },
};
</script>
<style lang="scss" scoped>
.bid-list-page {
  display: flex;
  flex-direction: column;
  .bid-list-header {
    display: flex;
    img {
      width: 11.44px;
      height: 11.44px;
      margin-left: 12px;
      cursor: pointer;
    }
    .header-name {
      width: 14%;
      justify-content: center;
      height: 30px;
      display: flex;
      align-items: center;
      position: relative;
      .icon-question {
        width: 11.44px;
        height: 11.44px;
        margin-left: 12px;
        cursor: pointer;
        position: absolute;
        transform: translate(0, -50%);
      }
    }
    .w156 {
      font-size: 13px;
      color: #3f3e3e;
    }
  }
  .bid-list-record {
    display: flex;
    .bid-list-item {
      width: 14%;
      justify-content: center;
      height: 30px;
      display: flex;
      align-items: center;
    }
    .w157 {
      color: #252424;
      font-size: 14px;
      line-height: 14px;
    }
    .w158 {
      color: #3a98e6;
      font-size: 17px;
      line-height: 17px;
    }
  }
}
</style>
