<template>
  <div>
    <FilterBar ByContrast @setFilterBarParams="setFilterBarParams" />
    <div class="public-block">
      <div v-loading="loadingRefresh" class="Overview public-hoverItem">
        <div class="public-firstHead">流量概览</div>
        <contrastFlow ref="originView" byAreaAnaly></contrastFlow>
      </div>
      <regionalShow
        ref="regionalShow"
        @customEvent="handleCustomEvent"
      ></regionalShow>
      <regionalTable
        v-loading="loadingSecond"
        ref="regionalTable"
        @currentPage="currentPage"
      ></regionalTable>
    </div>
  </div>
</template>

<script>
import { copyObj } from "@/utils/copy";
import { FilterBar } from "@/layout/components";
import regionalShow from "./chart-component/regional-analysis-show";
import regionalTable from "./chart-component/regional-analysis-table";
import regionalView from "./chart-component/regional-view";
import contrastFlow from "@/components/contrastFlow/index";
import {
  getAreaDetailTotalApi,
  getAreaDetailListApi,
  getAreaCountryListApi,
  getAreaCountryCompareApi,
  getAreaProvinceCompareApi,
} from "@/api/trackingapi/area.js";
export default {
  name: "regionalAnalysis",
  components: {
    FilterBar,
    regionalView,
    regionalShow,
    regionalTable,
    contrastFlow,
  },
  data() {
    return {
      loadingSecond: false,
      loadingRefresh: false,
      contrastTableList: [],
      filterBarParams: {},
      comparePageSize: 10,
      comparePageNum: 1,
      pageNum: 1,
      pageSize: 10,
      sortName: null,
      sortOrder: null,
      contrastValue: [],
      flowTotalView: {},
      activeMap: "province",
      emptyObj: {
        pv: 0,
        visitCount: 0,
        uv: 0,
        ipCount: 0,
        avgPv: 0,
        avgVisitTime: 0,
        bounceRate: 0,
        newValue: {},
      },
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
      this.getAreaDetailTotal(val); //概览
      this.getFlowTrendDetail(); //对比
      this.getArea(); //echartys
    },
  },
  mounted() {},
  methods: {
    handleCustomEvent(data) {
      this.activeMap = data;
      if (!this.dateFlag || this.dateFlag == 1) {
        if (data == "province") {
          this.newValue.pageNum = 1;
          this.newValue.pageSize = 10;
          this.provinceTableApi(this.newValue);
        } else {
          this.newValue.pageNum = 1;
          this.newValue.pageSize = 10;
          this.countryApiEvent(this.newValue);
        }
      } else if (this.dateFlag == 2 || this.dateFlag == 3) {
        // 对比事件
        this.comparePageNum = 1;
        this.comparePageSize = 10;
        this.$refs.regionalTable.initCurrentPage();
        this.compareApiEvent(this.commonParams);
      }
    },
    // 流量概览事件
    getAreaDetailTotal(val) {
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
    // 流量概览头部
    totalApiEvent(params, flag) {
      this.loadingRefresh = true;
      getAreaDetailTotalApi(params)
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
              this.$nextTick(() => {
                this.$refs.originView.originEvent(
                  this.allFlowList,
                  this.dateFlag
                );
              });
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
                // 没有对比事件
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

    // 增加对比事件
    getFlowTrendDetail(rows) {
      let params = copyObj(this.commonParams);

      delete params.contrastValue;
      this.$refs.regionalTable.initParamsEvent(params);
      this.comparePageNum = 1;
      this.comparePageSize = 10;
      if (this.dateFlag == 1) {
        this.regionalApiEvent();
      } else if (!this.dateFlag) {
        // 不对比事件
        this.regionalApiEvent();
      } else if (this.dateFlag == 2) {
        // 对比事件
        this.compareApiEvent(params);
      } else if (this.dateFlag == 3) {
        // 对比事件
        this.compareApiEvent(params);
      }
    },
    compareApiEvent(params) {
      params.compareStartTime = this.contrastValue[0];
      params.compareEndTime = this.contrastValue[1];
      params.pageNum = this.comparePageNum;
      params.pageSize = this.comparePageSize;
      if (this.activeMap == "province") {
        getAreaProvinceCompareApi(params).then((res) => {
          if (res.code == 200) {
            let tableList = res.data;
            if (params.compareEndTime == params.compareStartTime) {
              tableList.rows.map((item) => {
                item.compareTiem = params.compareStartTime;
                item.startTime = params.startTime;
              });
            } else {
              tableList.rows.map((item) => {
                item.compareTiem =
                  params.compareStartTime + "~" + params.compareEndTime;
                item.startTime = params.startTime + "~" + params.endTime;
              });
            }
            this.$refs.regionalTable.getDetailList(
              tableList,
              this.dateFlag,
              this.activeMap
            );
          }
        });
      } else {
        // 按国家进行对比
        // this.loadingSecond = true;
        getAreaCountryCompareApi(params)
          .then((res) => {
            if (res.code == 200) {
              // this.loadingSecond = false;
              let tableList = res.data;
              if (params.compareEndTime == params.compareStartTime) {
                tableList.rows.map((item) => {
                  item.compareTiem = params.compareStartTime;
                  item.startTime = params.startTime;
                });
              } else {
                tableList.rows.map((item) => {
                  item.compareTiem =
                    params.compareStartTime + "~" + params.compareEndTime;
                  item.startTime = params.startTime + "~" + params.endTime;
                });
              }
              this.$refs.regionalTable.getDetailList(
                tableList,
                this.dateFlag,
                this.activeMap
              );
            }
          })
          .catch(() => {
            // this.loadingSecond = false;
          });
      }
    },

    // 父组件调整接口事件 没有对比事件
    regionalApiEvent(val, params, flag) {
      let newvalue = copyObj(this.commonParams);
      this.contrastValue = this.commonParams.contrastValue;
      delete newvalue.contrastValue;

      this.pageNum = 1;
      if (val) {
        // 跳转分页和排序重新调用事件
        newvalue.pageNum = val.page;
        newvalue.pageSize = val.size;
        newvalue.sortName = val.sortName;
        newvalue.sortOrder = val.sortOrder;
        this.sortName = val.sortName;
        this.sortOrder = val.sortOrder;
        this.pageNum = val.page;
        this.pageSize = val.size;
      } else {
        newvalue.sortName = this.sortName;
        newvalue.sortOrder = this.sortOrder;
        newvalue.pageNum = this.pageNum;
        newvalue.pageSize = this.pageSize;
        this.$refs.regionalTable.initCurrentPage();
      }
      this.newValue = newvalue;
      if (this.activeMap == "country") {
        this.countryApiEvent(newvalue);
      } else {
        this.provinceTableApi(newvalue);
      }
    },
    provinceTableApi(newvalue) {
      this.loadingSecond = true;
      getAreaDetailListApi(newvalue)
        .then((res) => {
          if (res.code == 200) {
            this.loadingSecond = false;
            this.$refs.regionalTable.getDetailList(
              res.data,
              this.dateFlag,
              this.activeMap
            );
          }
        })
        .catch(() => {
          this.loadingSecond = false;
        });
    },
    countryApiEvent(params) {
      this.loadingSecond = true;
      getAreaCountryListApi(params)
        .then((res) => {
          this.loadingSecond = false;
          if (res.code == 200) {
            this.$refs.regionalTable.getDetailList(
              res.data,
              this.dateFlag,
              this.activeMap
            );
          }
        })
        .catch(() => {
          this.loadingSecond = false;
        });
    },
    getAreaProvinceList(val) {
      let newvalue = copyObj(this.commonParams);
      this.pageNum = 1;
      if (val) {
        newvalue.pageNum = val.page;
        newvalue.pageSize = val.size;
        newvalue.sortName = val.sortName;
        newvalue.sortOrder = val.sortOrder;
        this.sortName = val.sortName;
        this.sortOrder = val.sortOrder;
        this.pageNum = val.page;
        this.pageSize = val.size;
      } else {
        newvalue.sortName = this.sortName;
        newvalue.sortOrder = this.sortOrder;
        newvalue.pageNum = this.pageNum;
        newvalue.pageSize = this.pageSize;
        this.$refs.regionalTable.initCurrentPage();
      }
      this.$refs.regionalTable.getDetailList(newvalue);
    },
    getArea() {
      this.$refs.regionalShow.getAreaProvince(this.commonParams);
    },
    setFilterBarParams(val, dateFlag) {
      this.filterBarParams = copyObj(val);
      this.dateFlag = dateFlag;
    },
    currentPage(val, compareFlag) {
      if (compareFlag) {
        this.comparePageNum = val.pageNum;
        this.comparePageSize = val.pageSize;
        this.compareApiEvent(this.commonParams);
      } else {
        this.regionalApiEvent(val);
      }
    },
  },
};
</script>

<style lang="scss" scoped>
.Overview {
  box-sizing: border-box;
  margin-bottom: 20px;
  min-height: 118px;
  background-color: #fff;
  img {
    width: 11.44px;
    height: 11.44px;
    margin-left: 12px;
    cursor: pointer;
  }
  .trafficHead {
    font-size: 16px;
    font-weight: 600;
    line-height: 16px;
    color: #4d4d4d;
    padding: 15px 30px 15px;
    padding-left: 0;
  }
}
</style>
