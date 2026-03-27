<template>
  <div v-loading="loadingRefresh" class="chartsIcon public-hoverItem">
    <div
      class="public-firstHead"
      style="display: flex; justify-content: space-between"
    >
      退出页分析
    </div>

    <div class="flow-indicator public_indicator">
      <div class="flow-item">
        <div class="flow-title">流量基础指标</div>
        <el-checkbox-group
          v-model="channelList"
          class="checkBoxStyle"
          @change="handelChannelList"
        >
          <el-checkbox label="pv">浏览量</el-checkbox>
          <el-checkbox label="uv">访客数</el-checkbox>
          <el-checkbox label="ipCount" style="margin-right: 0"
            >IP数</el-checkbox
          >
        </el-checkbox-group>
      </div>
      <div class="flow-item setSpace">
        <div class="flow-title">流量质量指标</div>
        <el-checkbox-group
          v-model="flowQuality"
          class="checkBoxStyle"
          @change="handelFlowQuality"
        >
          <el-checkbox label="entryCount">入口页次数</el-checkbox>
          <el-checkbox label="downPvCount">贡献下游浏览量</el-checkbox>
          <el-checkbox label="exitCount">退出页次数</el-checkbox>
          <el-checkbox label="avgVisitTime">页面平均浏览时长</el-checkbox>
          <el-checkbox label="exitRate">退出率</el-checkbox>
        </el-checkbox-group>
      </div>
    </div>
    <div
      style="
        display: flex;
        justify-content: flex-end;
        margin: 20px 0;
        height: 30px;
      "
    >
      <el-input
        placeholder="请输入页面标题或页面URL"
        v-model="searchValue"
        style="width: 300px"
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
      <div>
        <div class="public-Table-minHeight">
          <el-table
            :data="entrylist"
            border
            class="public-radius"
            style="width: 100%"
            :header-cell-style="{ textAlign: 'center', background: '#f7fafe ' }"
            :cell-style="tableHeaderColor"
            @sort-change="sortChange($event)"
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
              label="页面URL"
              :show-overflow-tooltip="true"
              width="400"
              align="center"
            >
              <template slot-scope="scope">
                <div>
                  <div
                    style="
                      display: flex;
                      justify-content: start;
                      position: relative;
                      
                    "
                  >
                    <div>{{ scope.row.title }}</div>
                    <img
                      src="@/assets/images/showFlag.png"
                      style="
                        width: 13px;
                        height: 13px;
                        position: absolute;
                        right: 0;
                        cursor: pointer;
                      "
                      @click="checkDialogEvent(scope.row)"
                    />
                  </div>
                  <div
                    style="
                    
                      overflow: hidden;
                      white-space: nowrap;
                      text-overflow: ellipsis;
                    "
                  >
                    <a
                      v-if="filterUrl(scope.row.uri)"
                      :href="scope.row.uri"
                      style="color: #2c7be5"
                      target="_blank"
                      >{{ scope.row.uri }}</a
                    >
                    <a v-else>{{ scope.row.uri }}</a>
                  </div>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="流量基础指标">
              <el-table-column
                v-if="pv"
                prop="pv"
                label="浏览量"
                sortable="custom"
                align="center"
              />
              <el-table-column
                v-if="uv"
                prop="uv"
                label="访客数"
                sortable="custom"
              />
              <el-table-column
                v-if="ipCount"
                prop="ipCount"
                label="IP数"
                sortable="custom"
              />
            </el-table-column>
            <el-table-column prop="date" label="流量质量指标">
              <el-table-column
                v-if="entryCount"
                prop="entryCount"
                label="入口页次数"
                sortable="custom"
              />
              <el-table-column
                v-if="downPvCount"
                prop="downPvCount"
                label="贡献下游浏览量"
                sortable="custom"
              />
              <el-table-column
                v-if="exitCount"
                prop="exitCount"
                label="退出页次数"
                sortable="custom"
              >
              </el-table-column>
              <el-table-column
                v-if="avgVisitTime"
                prop="avgVisitTime"
                label="页面平均浏览时长"
                sortable="custom"
              >
                <template slot-scope="{ row }">
                  {{ row.avgVisitTime | formatTime }}
                </template>
              </el-table-column>
              <el-table-column
                v-if="exitRate"
                prop="exitRate"
                label="退出率"
                sortable="custom"
              >
                <template slot-scope="{ row }">
                  {{ row.exitRate | percenTable }}
                </template>
              </el-table-column>
            </el-table-column>
          </el-table>
        </div>
        <div class="block">
          <el-pagination
            next-text="下一页"
            :current-page.sync="pageNum"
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
    <visitPageDialog ref="visitPageDialog"></visitPageDialog>
  </div>
</template>
  
  <script>
import { blobDownloads } from "@/utils/localDownloadUtil.js";
import { exportVisitUriDetailApi } from "@/api/trackingapi/download";
import visitPageDialog from "../../custom-dialog/visited.vue";
import { getVisitUriDetailApi } from "@/api/trackingapi/visituri";
import flowPoint from "@/components/flowPoint/index";
import { copyObj } from "@/utils/copy";
export default {
  components: {
    flowPoint,
    visitPageDialog,
  },
  data() {
    return {
      loadingRefresh: false,
      searchValue: "",
      initNum: 1,
      channelList: ["index", "uri", "uv", "ipCount", "pv", "title"],
      flowQuality: ["entryCount", "avgVisitTime"],
      current: {
        sortName: null,
        sortOrder: null,
      },
      mergedArr: [],
      uri: false,
      uv: false,
      pv: false,
      ipCount: false,
      exitCount: false,
      avgVisitTime: false,
      exitRate: false,
      entryCount: false,
      downPvCount: false,

      vistedTableData: [],

      total: 0,
      pageSize: 10,
      pageNum: 1,
      entrylist: [],

      commonParams: {},
      uriListEnd: [],

      listLoading: false,
      tableExpands: [],
      list: [],
      maps: new Map(),
    };
  },
  mounted() {
    this.$bus.$on("publicEventDown", (val) => {
      this.publicEventDown(val);
    });
  },
  computed: {},
  methods: {
    filterUrl(uri) {
      return this.$options.filters.filterUrl(uri);
    },
    handleClick() {
      this.pageNum = 1;
      this.exitpageEvent(this.commonParams);
    },
    checkDialogEvent(row) {
      this.$refs.visitPageDialog.openingEvent(row, this.commonParams);
    },
    tableHeaderColor({ row, column, rowIndex, columnIndex }) {
      if (column && column.label === "页面URL") {
        return { textAlign: "left" };
      }
      return { textAlign: "center" };
    },
    // 分页
    getIndex($index) {
      return (this.pageNum - 1) * this.pageSize + $index + 1;
    },
    sortChange(e) {
      if (e.order && e.order == "ascending") {
        // 降序
        this.current.sortName = e.prop;
        this.current.sortOrder = "asc";
      } else if (e.order && e.order == "descending") {
        // 升序
        this.current.sortName = e.prop;
        this.current.sortOrder = "desc";
      } else {
        this.current.sortName = null;
        this.current.sortOrder = null;
      }
      this.exitpageEvent(this.commonParams);
    },
    publicEventDown(val) {
      let params = val;
      params.projectName = this.$store.getters.projectName;
      params.cols = [...this.channelList, ...this.flowQuality];
      exportVisitUriDetailApi(params).then((res) => {
        let name = this.sliceTypeFile(res);
        blobDownloads(res.data, name);
      });
    },
    sliceTypeFile(res) {
      let fileName = res.headers["content-disposition"] || "";
      let index1 = fileName.indexOf("filename=");
      let result = fileName.substring(index1);
      result = decodeURIComponent(decodeURI(result.slice(9)));
      return result;
    },
    exitpageEvent(commonParams) {
      this.loadingRefresh = true;
      this.commonParams = commonParams;
      let params = copyObj(commonParams);
      params.selectOption = "Exit";
      params.needFuzzySearchUriPath = false;
      params.pageSize = this.pageSize;
      params.pageNum = this.pageNum;
      params.searchParam = this.searchValue;
      params.sortName = this.current.sortName;
      params.sortOrder = this.current.sortOrder;
      getVisitUriDetailApi(params)
        .then((res) => {
          if (res.code == 200) {
            this.loadingRefresh = false;
            this.entrylist = res.data.rows;
            this.total = res.data.total;
          }
        })
        .catch(() => {
          this.loadingRefresh = false;
        });
      this.initShowTable();
    },
    initShowTable() {
      this.mergedArr = [];
      this.mergedArr = [...this.channelList, ...this.flowQuality];
      this.flowPoint(this.mergedArr);
    },
    // 分页器
    handleSizeChange(val) {
      this.pageNum = 1;
      this.pageSize = val;
      this.exitpageEvent(this.commonParams);
    },
    handleCurrentChange(val) {
      this.pageNum = val;
      this.exitpageEvent(this.commonParams);
    },
    handelChannelList() {
      this.initShowTable();
    },
    handelFlowQuality() {
      this.initShowTable();
    },
    initpageNum() {
      this.pageNum = 1;
    },

    flowPoint(val) {
      if (val.length > 0) {
        if (val.includes("pv")) {
          this.pv = true;
        } else {
          this.pv = false;
        }
        if (val.includes("uri")) {
          this.uri = true;
        } else {
          this.uri = false;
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
        if (val.includes("exitCount")) {
          this.exitCount = true;
        } else {
          this.exitCount = false;
        }

        if (val.includes("avgVisitTime")) {
          this.avgVisitTime = true;
        } else {
          this.avgVisitTime = false;
        }
        if (val.includes("avgVisitTime")) {
          this.avgVisitTime = true;
        } else {
          this.avgVisitTime = false;
        }
        if (val.includes("exitRate")) {
          this.exitRate = true;
        } else {
          this.exitRate = false;
        }
        if (val.includes("downPvCount")) {
          this.downPvCount = true;
        } else {
          this.downPvCount = false;
        }
        if (val.includes("entryCount")) {
          this.entryCount = true;
        } else {
          this.entryCount = false;
        }
      }
    },
  },
  beforeDestroy() {
    this.$bus.$off(["publicEventDown"]); // 同时关闭多个用数组形式放进去
  },
};
</script>
  
  <style lang="scss" scoped>
::v-deep {
  .el-input--medium .el-input__inner {
    height: 30px;
    line-height: 30px;
  }
  .el-icon-search {
    cursor: pointer;
  }
  .el-table__expand-icon--expanded {
    transform: rotate(0deg);
  }
  .el-icon-arrow-right:before {
    position: relative !important;
    background: url("../../../../assets/images/add.png") no-repeat 0 3px;
    content: "";
    display: block;
    width: 16px;
    height: 16px;
    font-size: 16px;
    background-size: 13px;
  }
  //有子节点 且已展开
  .el-table__expand-icon--expanded {
    position: relative !important;
    .el-icon-arrow-right:before {
      background: url("../../../../assets/images/reduce.png") no-repeat 0 3px;
      content: "";
      display: block;
      width: 16px;
      height: 16px;
      font-size: 16px;
      background-size: 13px;
    }
  }
  // 没有字节
  .el-table__placeholder::before {
    background: "";
    content: "";
    display: block;
    width: 15px;
    height: 15px;
    font-size: 15px;
    background-size: 15px;
  }

  @import "~@/styles/components/el-checkbox.scss";
  @import "~@/styles/components/el-pagination.scss";
  //.el-table .cell {
  //  display: flex;
  // }
  .el-table__header {
    // 使表格兼容safari，不错位,表头宽度较小
    width: 100%;
    table-layout: fixed !important;
  }
  .el-table__body {
    width: 100%;
    // 使表格兼容safari，不错位
    table-layout: fixed !important;
  }
}
.tableName {
  position: absolute;
}
.treeStyle {
  margin-left: 15px;
}
.chartsIcon {
  box-sizing: border-box;
  margin: 20px;
  padding-top: 1px;
  min-height: 461px;
  background: #fff;
  border-radius: 6px;
  padding: 22px;
  .flow-indicator {
    min-height: 58px;
    border: 1px solid #f0f0f5;
    border-radius: 6px;
    box-sizing: border-box;
    margin-top: 10px;
    .setSpace {
      margin-bottom: 12px;
    }
    .flow-item {
      display: flex;
      margin-top: 12px;
      margin-left: 10px;
      .flow-title {
        margin-right: 21px;
        font-size: 13px;
        font-weight: 400;
        line-height: 32px;
        color: #4d4d4d;
      }
    }
    .check_item {
      background-color: #ffffff;
      margin-left: 20px;
      height: 40px;
      border-radius: 4px;
      border: 1px solid #eee;
      display: flex;
      align-items: center;
      span {
        font-size: 14px;
        padding: 0 10px;
      }
      .checkBoxStyle {
        padding-right: 10px;
      }
    }
  }
}
</style>
  