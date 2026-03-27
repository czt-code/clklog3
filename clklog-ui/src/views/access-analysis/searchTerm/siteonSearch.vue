<template>
  <div>
    <FilterBar ByArea @setFilterBarParams="setFilterBarParams" />

    <div v-loading="loadingRefresh" class="userLoyalty public-hoverItem">
      <div class="public-block">
        <div class="chartsIcon" style="padding-top: 25px">
          <span class="public-firstHead" style="margin-bottom: 10px"
            >站内搜索词分析</span
          >
          <flowPoint ref="flowPoint" byNoQuality bySite @flowPoint="flowPoint"></flowPoint>

          <div
            style="
              display: flex;
              justify-content: flex-end;
              margin: 20px 0;
              height: 30px;
            "
          >
            <el-input
              placeholder="请输入搜索词"
              v-model="searchValue"
              style="width: 250px"
              @keyup.enter.native="handleClick()"
            >
              <i
                slot="suffix"
                class="el-input__icon el-icon-search"
                @click="handleClick()"
              ></i>
            </el-input>
          </div>

          <div>
            <div class="public-Table-minHeight">
              <el-table
                class="public-radius"
                :header-cell-style="{ background: '#f7fafe ' }"
                :cell-style="{ 'text-align': 'center' }"
                :data="siteOnTableList"
                border
                @sort-change="sortChange($event)"
                style="width: 100%; margin-top: 12px"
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

                <el-table-column
                  prop="searchword"
                  align="center"
                  :show-overflow-tooltip="true"
                  label="搜索词"
                  width="250"
                >
                </el-table-column>
                <el-table-column
                  prop="pv"
                  v-if="pv"
                  align="center"
                  label="搜索次数"
                  sortable="custom"
                >
                </el-table-column>
                <el-table-column
                  v-if="pvRate"
                  align="center"
                  label="搜索次数占比"
                  sortable="custom"
                  prop="pvRate"
                >
                  <template slot-scope="scope">
                    {{ scope.row.pvRate | percenTable }}</template
                  >
                </el-table-column>
                <el-table-column
                  align="center"
                  prop="visitCount"
                  label="访问次数"
                  sortable="custom"
                  v-if="visitCount"
                >
                </el-table-column>
                <el-table-column
                  align="center"
                  prop="visitCountRate"
                  label="访问次数占比"
                  sortable="custom"
                  v-if="visitCountRate"
                >
                  <template slot-scope="scope">
                    {{ scope.row.visitCountRate | percenTable }}
                  </template>
                </el-table-column>
                <el-table-column
                  align="center"
                  prop="uv"
                  label="访客数"
                  sortable="custom"
                  v-if="uv"
                >
                </el-table-column>
                <el-table-column
                  align="center"
                  prop="newUv"
                  label="新访客数"
                  sortable="custom"
                  v-if="newUv"
                >
                </el-table-column>
                <el-table-column
                  align="center"
                  prop="ipCount"
                  label="IP数"
                  sortable="custom"
                  v-if="ipCount"
                >
                </el-table-column>
                <el-table-column
                  align="center"
                  prop="ipCountRate"
                  label="IP数占比"
                  sortable="custom"
                  v-if="ipCountRate"
                >
                  <template slot-scope="scope">
                    {{ scope.row.ipCountRate | percenTable }}
                  </template>
                </el-table-column>
                <!-- <el-table-column
                  prop="bounceRate"
                  align="center"
                  label="跳出率"
                  sortable="custom"
                  v-if="bounceRate"
                >
                  <template slot-scope="scope">
                    {{ scope.row.bounceRate | percenTable }}
                  </template>
                </el-table-column>
                <el-table-column
                  align="center"
                  prop="avgVisitTime"
                  label="平均访问时长"
                  sortable="custom"
                  v-if="avgVisitTime"
                >
                  <template slot-scope="{ row }">
                    {{ row.avgVisitTime | formatTime }}
                  </template>
                </el-table-column>
                <el-table-column
                  align="center"
                  prop="avgPv"
                  label="平均访问页数"
                  sortable="custom"
                  v-if="avgPv"
                >
                  <template slot-scope="scope">
                    {{ scope.row.avgPv | averageRulesTable }}
                  </template>
                </el-table-column> -->
              </el-table>
            </div>
            <div class="block">
              <el-pagination
                next-text="下一页"
                :current-page.sync="pageNum"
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
    </div>
  </div>
</template>

<script>
import flowPoint from "@/components/flowPoint/index";
import { FilterBar } from "@/layout/components";
import { copyObj } from "@/utils/copy";
import { getInternalSearchWordDetailApi } from "@/api/trackingapi/searchword";
export default {
  components: {
    FilterBar,
    flowPoint,
  },
  data() {
    return {
      filterBarParams: "",
      searchValue: "",
      channelList: ["visitCount", "newUv", "uv", "ipCountRate"],
      flowQuality: ["avgPv"],
      operaSystemList: [],

      pv: false,
      pvRate: false,
      visitCount: false,
      visitCountRate: false,
      uv: false,
      newUv: false,
      ipCount: false,
      ipCountRate: false,

      bounceRate: false,
      avgVisitTime: false,
      avgPv: false,

      pageNum: 1,
      pageSize: 10,
      sortName: null,
      sortOrder: null,
      total: 0,
      siteOnTableList: [],
      loadingRefresh: false,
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
      this.updatePagination(1);
    },
  },
  methods: {
    handleClick() {
      this.pageNum = 1;
      this.getFlowTrendDetail();
    },
    getIndex($index) {
      return (this.pageNum - 1) * this.pageSize + $index + 1;
    },
    getFlowTrendDetail() {
      let newvalue = copyObj(this.commonParams);
      newvalue.sortName = this.sortName;
      newvalue.sortOrder = this.sortOrder;
      newvalue.pageNum = this.pageNum;
      newvalue.pageSize = this.pageSize;
      newvalue.searchword = this.searchValue;
      this.loadingRefresh = true;
      getInternalSearchWordDetailApi(newvalue)
        .then((res) => {
          if (res.code == 200) {
            this.loadingRefresh = false;
            this.siteOnTableList = res.data.rows;
            this.total = res.data.total;
          }
        })
        .catch(() => {
          this.loadingRefresh = false;
        });
    },
    flowPoint(val) {
      if (val.length > 0) {
        // 定义字段映射关系
        const fieldMapping = {
          pv: 'pv',
          pvRate: 'pvRate',
          visitCount: 'visitCount',
          visitCountRate: 'visitCountRate',
          newUv: 'newUv',
          uv: 'uv',
          ipCount: 'ipCount',
          ipCountRate: 'ipCountRate',
          avgPv: 'avgPv',
          avgVisitTime: 'avgVisitTime',
          bounceRate: 'bounceRate'
        };

        // 批量设置字段值
        Object.keys(fieldMapping).forEach(key => {
          this[fieldMapping[key]] = val.includes(key);
        });
      }
    },
    sortChange(e) {
      if (e.order && e.order === "ascending") {
        this.sortName = e.prop;
        this.sortOrder = "asc";
      } else if (e.order && e.order === "descending") {
        this.sortName = e.prop;
        this.sortOrder = "desc";
      } else {
        this.sortName = null;
        this.sortOrder = null;
      }
      this.getFlowTrendDetail();
    },
    // 统一的分页更新方法
    updatePagination(pageNum, pageSize = null) {
      this.pageNum = pageNum;
      if (pageSize !== null) {
        this.pageSize = pageSize;
      }
      this.getFlowTrendDetail();
    },
    handleSizeChange(val) {
      this.updatePagination(1, val);
    },
    handleCurrentChange(val) {
      this.updatePagination(val);
    },
    setFilterBarParams(val) {
      this.filterBarParams = copyObj(val);
    },
  },
};
</script>

<style lang="scss" scoped>
::v-deep {
  @import "~@/styles/components/el-pagination.scss";
  .el-input--medium .el-input__inner {
    height: 30px;
    line-height: 30px;
  }
  .el-icon-search {
    cursor: pointer;
  }
}
.userLoyalty {
  min-height: 700px;
  margin: 20px;
  background: #fff;
  border-radius: 6px !important;
}
</style>
