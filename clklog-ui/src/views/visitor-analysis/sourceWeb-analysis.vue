<template>
  <div>
    <FilterBar @setFilterBarParams="setFilterBarParams" ByArea></FilterBar>
    <div class="Overview public-hoverItem" v-loading="loadingRefresh">
      <div class="public-firstHead">流量概览</div>
      <originView ref="originView" byAreaAnaly></originView>
    </div>
    <sourceWebChart
      v-loading="loadingSecond"
      ref="sourceWebChart"
      @sortChange="handleSortChange"
    ></sourceWebChart>
    <sourceWebTable
      ref="sourceWebTable"
      v-loading="loadingThird"
      @currentPage="currentPage"
    ></sourceWebTable>
  </div>
</template>

<script>
import originView from "@/components/origin-view";
import { FilterBar } from "@/layout/components";
import sourceWebChart from "./chart-component/sourceWeb-analysis-chart";
import sourceWebTable from "./chart-component/sourceWeb-analysis-table";
import {
  getSourceWebSiteTotalApi,
  getSourceWebsiteApi,
  getSourceSiteDetailApi,
} from "@/api/trackingapi/sourcewebsite";
import { copyObj } from "@/utils/copy";
export default {
  components: {
    FilterBar,
    sourceWebChart,
    sourceWebTable,
    originView,
  },
  mounted() {},
  data() {
    return {
      loadingRefresh: false,
      loadingSecond: false,
      loadingThird: false,
      filterBarParams: {},
      originData: null,
      pageNum: 1,
      pageSize: 10,
      sortName: "uv",
      sortOrder: "desc",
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
      this.getSourceSiteDetail();
      this.getSourceWebSiteChartData();
      this.getSourceWebSiteTotal();
    },
  },
  methods: {
    currentPage(val) {
      this.getSourceSiteDetail(val);
    },
    setFilterBarParams(val) {
      this.filterBarParams = copyObj(val);
    },
    getSourceWebSiteTotal() {
      this.loadingRefresh = true;
      let params =copyObj(this.commonParams);
      // if (params.province.length > 0) {
      //   params.country = ["中国"];
      // }else{
      //   params.country = [];
      // }
      getSourceWebSiteTotalApi(params)
        .then((res) => {
          if (res.code == 200) {
            this.loadingRefresh = false;
            this.$refs.originView.originEvent(res.data);
          }
        })
        .catch(() => {
          this.loadingRefresh = false;
        });
    },
    getSourceSiteDetail(val) {
      this.loadingThird = true;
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
        this.$refs.sourceWebTable.initCurrentPage();
      }
      // if (newvalue.province.length > 0) {
      //   newvalue.country = ["中国"];
      // }else{
      //   newvalue.country = [];
      // }
      getSourceSiteDetailApi(newvalue)
        .then((res) => {
          if (res.code == 200) {
            this.loadingThird = false;
            this.$refs.sourceWebTable.getSourceSite(res.data);
          }
        })
        .catch(() => {
          this.loadingThird = false;
        });
    },
    getSourceWebSiteTop10() {
      this.loadingSecond = true;
      let params =copyObj(this.commonParams);
      // if (params.province.length > 0) {
      //   params.country = ["中国"];
      // }else{
      //   params.country = [];
      // }
      
      getSourceWebsiteApi(params)
        .then((res) => {
          if (res.code == 200) {
            this.loadingSecond = false;
            this.$refs.sourceWebChart.getSourceChart(res.data);
          }
        })
        .catch(() => {
          this.loadingSecond = false;
        });
    },
    getSourceWebSiteChartData() {
      this.loadingSecond = true;
      let params = copyObj(this.commonParams);
      // if (params.province.length > 0) {
      //   params.country = ["中国"];
      // } else {
      //   params.country = [];
      // }
      
      // 设置分页参数，只获取前10条数据
      params.pageNum = 1;
      params.pageSize = 10;
      
      // 添加排序参数（确保总是有默认值）
      params.sortName = this.sortName || "uv";
      params.sortOrder = this.sortOrder || "desc";
      
      getSourceSiteDetailApi(params)
        .then((res) => {
          if (res.code == 200) {
            this.loadingSecond = false;
            // 传递分页接口返回的数据给图表组件
            this.$refs.sourceWebChart.getSourceChart(res.data.rows);
          }
        })
        .catch(() => {
          this.loadingSecond = false;
        });
    },
    handleSortChange(sortParams) {
      // 更新排序参数
      this.sortName = sortParams.sortName;
      this.sortOrder = sortParams.sortOrder;
      
      // 调用分页接口获取排序后的数据
      this.getSourceWebSiteChartData();
    },
  },
};
</script>

<style lang="scss" scoped>
.Overview {
  margin: 20px;
  min-height: 118px;
  background-color: #fff;
  img {
    width: 11.44px;
    height: 11.44px;
    margin-left: 12px;
    cursor: pointer;
  }
  .trafficHead {
    font-size: 14px;
    font-weight: 500;
    line-height: 14px;
    color: #4d4d4d;
    padding: 15px 30px 15px;
    padding-left: 0;
  }
  .bid-list-page {
    width: clas(100% -20px);
    display: flex;
    flex-direction: column;
    .bid-list-header {
      display: flex;
      .header-name {
        width: 14%;
        justify-content: center;
        height: 30px;
        display: flex;
        align-items: center;
      }
      .w156 {
        font-size: 13px;
        font-weight: 400;
        line-height: 14px;
        color: #4d4d4d;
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
        font-size: 12px;
        font-weight: 400;
        line-height: 14px;
        color: #4d4d4d;
      }
      .w158 {
        font-size: 16px;
        font-weight: bold;
        color: #2c7be5;
        line-height: 17px;
      }
    }
  }
}
</style>
