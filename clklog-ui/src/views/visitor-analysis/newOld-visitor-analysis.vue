<template>
  <div>
    <FilterBar ByContrast :ByVisitor="false" @setFilterBarParams="setFilterBarParams"></FilterBar>
    <newOldAnalysis ref="newOldAnalysis"></newOldAnalysis>
    <div class="public-block">
      <div class="visitorAll">
        <div v-loading="loadingRefresh" class="newVisitor public-hoverItem block-main">
          <div class="block-head">
            <div class="block-title">新访客</div>
            <div class="block-head-icon"></div>
          </div>
          <div class="public-secondHead">访问来源网站 TOP 5</div>
          <div style="width: 100%;"
            :style="{ minHeight: sourceWebNewList.length > 0 || sourceWebOldList.length > 0 ? '220px' : 'auto' }">
            <el-table :data="sourceWebNewList" class="public-radius" :header-cell-style="{
              textAlign: 'center',
              background: '#f7fafe ',
            }" :cell-style="tableHeaderColor" style="width: 100%" border min-height="220px">
              <el-table-column type="index" label="排名" min-width="20%" :show-overflow-tooltip="true" />
              <el-table-column prop="sourcesite" min-width="50%" :show-overflow-tooltip="true" label="来源网站">
                <template slot-scope="scope">
                  {{ scope.row.sourcesite }}
                </template>
              </el-table-column>
              <el-table-column prop="pv" label="浏览量" min-width="30%" :show-overflow-tooltip="true" />
            </el-table>
          </div>
          <div class="public-secondHead" style="margin-top: 25px">
            访问入口页 TOP 5
          </div>
          <div style="width: 100%;height: 220px;">
            <el-table :data="formPageNewList" class="public-radius" :header-cell-style="{
              textAlign: 'center',
              background: '#f7fafe ',
            }" :cell-style="tableHeaderColor" style="width: 100%" border>
              <el-table-column type="index" label="排名" min-width="20%" :show-overflow-tooltip="true" />
              <el-table-column prop="uri" min-width="50%" :show-overflow-tooltip="true" label="页面URL">
                <template slot-scope="scope">
                  <div v-if="scope.row.title" class="text-ellipsis">{{ scope.row.title }}</div>
                  <div class="text-ellipsis">{{ scope.row.uri }}</div>
                </template>
              </el-table-column>
              <el-table-column prop="pv" label="浏览量" min-width="30%" :show-overflow-tooltip="true" />
            </el-table>
          </div>
        </div>

        <div v-loading="loadingSecond" class="oldVisitor public-hoverItem block-main">
          <div class="block-head">
            <div class="block-title">老访客</div>
            <div class="block-head-icon"></div>
          </div>
          <div class="public-secondHead">访问来源网站 TOP 5</div>
          <div style="width: 100%;"
             :style="{ minHeight: sourceWebNewList.length > 0 || sourceWebOldList.length > 0 ? '220px' : 'auto' }">
            <el-table :data="sourceWebOldList" class="public-radius" :header-cell-style="{
              textAlign: 'center',
              background: '#f7fafe ',
            }" :cell-style="tableHeaderColor" style="width: 100%" border>
              <el-table-column type="index" label="排名" min-width="20%" :show-overflow-tooltip="true" />
              <el-table-column prop="sourcesite" min-width="50%" :show-overflow-tooltip="true" label="来源网站">
                <template slot-scope="scope">
                  {{ scope.row.sourcesite }}
                </template>
              </el-table-column>
              <el-table-column prop="pv" label="浏览量" min-width="30%" :show-overflow-tooltip="true" />
            </el-table>
          </div>
          <div class="public-secondHead" style="margin-top: 25px">
            访问入口页 TOP 5
          </div>
          <div style="width: 100%;min-height: 220px;">
            <el-table :data="formPageOldList" class="public-radius" :header-cell-style="{
              textAlign: 'center',
              background: '#f7fafe ',
            }" :cell-style="tableHeaderColor" style="width: 100%" border>
              <el-table-column type="index" label="排名" min-width="20%" :show-overflow-tooltip="true" />
              <el-table-column prop="uri" min-width="50%" :show-overflow-tooltip="true" label="页面URL">
                <template slot-scope="scope">
                  <div v-if="scope.row.title" class="text-ellipsis">{{ scope.row.title }}</div>
                  <div class="text-ellipsis">{{ scope.row.uri }}</div>
                </template>
              </el-table-column>
              <el-table-column prop="pv" label="浏览量" min-width="30%" :show-overflow-tooltip="true" />
            </el-table>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import {
  getSourceWebsiteApi,
} from "@/api/trackingapi/sourcewebsite";
import { getVisitUriDetailApi } from "@/api/trackingapi/visituri";

import contrastFlow from "@/components/contrastFlow/index";
import { FilterBar } from "@/layout/components";
import newOldAnalysis from "./chart-component/newOld-visitor-analysisTable";
import { copyObj } from "@/utils/copy";
import {
  getVisitorTotalApi,
  getVisitorDetailApi,
} from "@/api/trackingapi/visitor";
export default {
  components: {
    FilterBar,
    newOldAnalysis,
    contrastFlow,
  },
  data() {
    return {
      filterBarParams: null,
      pageNum: 1,
      pageSize: 10,
      visitorTotal: null,
      // 对比 流量概览
      allFlowList: [],
      dateFlag: null, //日期标志

      sourceWebNewList: [],
      sourceWebOldList: [],
      formPageNewList: [],
      formPageOldList: [],
      loadingRefresh: false,
      loadingSecond: false,
    };
  },
  mounted() { },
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
      this.getVisitorDetail();
      this.tableVisitApiEvent();
    },
  },

  methods: {
    tableHeaderColor({ row, column, rowIndex, columnIndex }) {
      if (
        columnIndex == 1
      ) {
        return "text-align:left";
      } else {
        return "text-align:center";
      }
    },
    setFilterBarParams(val, dateFlag) {
      this.dateFlag = dateFlag;
      this.filterBarParams = copyObj(val);
    },
    //新老访客
    getVisitorDetail() {
      this.$nextTick(() => {
        this.$refs.newOldAnalysis.getVisitorDetail(
          this.commonParams,
          this.dateFlag
        );
      });
    },

    getVisitorTotal() {
      let params = copyObj(this.commonParams);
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

    totalApiEvent(params, flag) {
      getVisitorTotalApi(params).then((res) => {
        if (res.code == 200) {
          if (flag) {
            // 对比接口数据
            this.allFlowList = [];
            this.allFlowList.push(this.visitorTotal);
            this.allFlowList.push(res.data);
            this.$refs.originView.originEvent(this.allFlowList, true);
          } else {
            if (this.dateFlag == 1 || this.dateFlag == 3) {
              this.$nextTick(() => {
                this.visitorTotal = res.data;
                this.allFlowList[0] = res.data;
                this.$refs.originView.originEvent(this.allFlowList);
              });
            } else if (this.dateFlag == null) {
              this.visitorTotal = res.data;
              this.$nextTick(() => {
                this.$refs.originView.originEvent(res.data);
              });
            }
          }
        }
      });
    },
    tableVisitApiEvent() {
      let params = copyObj(this.commonParams);
      delete params.contrastValue;
      if (!this.dateFlag) {
        this.newVisitorEvent(params);
        this.oldVisitorEvent(params);
      }
    },
    newVisitorEvent(rows) {
      let params = copyObj(rows);
      params.pageNum = 1;
      params.pageSize = 5;
      params.visitorType = "新访客";
      this.loadingRefresh = true;
      this.loadingSecond = true;

      getSourceWebsiteApi(params).then((res) => {
        if (res.code == 200) {
          this.sourceWebNewList = res.data && res.data.slice(0, 5);
        }
      });
      getVisitUriDetailApi(params)
        .then((res) => {
          if (res.code == 200) {
            this.loadingRefresh = false;
            this.loadingSecond = false;
            this.formPageNewList = res.data && res.data.rows.slice(0, 5);
          }
        })
        .catch(() => {
          this.loadingRefresh = false;
          this.loadingSecond = false;
        });
    },
    oldVisitorEvent(rows) {
      let params = copyObj(rows);
      params.pageNum = 1;
      params.pageSize = 5;
      params.visitorType = "老访客";
      getSourceWebsiteApi(params).then((res) => {
        if (res.code == 200) {
          this.sourceWebOldList = res.data && res.data.slice(0, 5);
        }
      });
      getVisitUriDetailApi(params).then((res) => {
        if (res.code == 200) {
          this.formPageOldList = res.data && res.data.rows.slice(0, 5);
        }
      });
    },
  },
};
</script>

<style lang="scss" scoped>
.public-secondHead {
  margin-bottom: 15px;
}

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
    font-size: 16px;
    font-weight: 600;
    line-height: 16px;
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

.visitLog {
  min-height: 311px;
  background-color: #fff;
  border-radius: 6px;
  padding: 60px;
  box-sizing: border-box;
  display: flex;

  .contrast {
    text-align: center;
    font-size: 18px;
    font-weight: bold;
    line-height: 33px;
    color: #6ba3ed;
  }

  .pointItem {
    display: flex;
    margin-left: 54px;

    .pointTh {
      width: 150px;
      text-align: right;
      margin-right: 10px;
    }

    .pointFornt {
      font-size: 13px;
      font-weight: 400;
      line-height: 33px;
      color: #4d4d4d;
    }
  }

  .visitLeft {
    width: 50%;
    display: flex;
  }

  .visitRight {
    width: 50%;
    display: flex;
  }
}

.visitorAll {
  display: flex;
  min-height: 654px;
  justify-content: space-between;

  .newVisitor {
    width: calc(50% - 10px);
    background-color: #fff;
  }

  .oldVisitor {
    width: calc(50% - 10px);
    background-color: #fff;
  }
}

.text-ellipsis {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 100%;
  line-height: 1.4;
  margin-bottom: 2px;
}
</style>
