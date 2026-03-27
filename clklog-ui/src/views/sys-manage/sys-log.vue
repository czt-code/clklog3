<template>
  <div>
    <filterBar @setFilterBarParams="setFilterBarParams"></filterBar>
    <div class="public-block">
      <div
        v-loading="loadingRefresh"
        class="Overview public-hoverItem"
        style="padding: 25px"
      >
        <div class="public-firstHead">全部日志汇总</div>
        <div style="width: 100%; margin-top: 15px">
          <el-table
            border
            :data="statList"
            :header-cell-style="{ textAlign: 'left', background: '#f7fafe ' }"
            class="public-radius"
            :cell-style="{ textAlign: 'left' }"
          >
            <el-table-column label="receiver日志" align="left">
              <template slot-scope="scope">
                <div style="flex-direction: column; align-items: flex-start">
                  <div style="width: 180px">
                    <el-tooltip placement="top">
                      <div slot="content">
                        {{ scope.row.logRecordCount || "--" }}
                      </div>
                      <div class="sumTip">
                        记录总数：{{ scope.row.logRecordCount | formatNumber }}
                      </div>
                    </el-tooltip>
                  </div>
                  <p>占用空间量：&nbsp;{{ scope.row.logSpaceSize | conver }}</p>
                  <p>
                    最后更新时间：&nbsp;{{ scope.row.logLatestTime || "--" }}
                  </p>
                  <!-- <p>采集天数：&nbsp;{{ scope.row.logDays || "--" }}</p> -->
                </div>
              </template>
            </el-table-column>
            <el-table-column label="clickhouse原始日志" align="left">
              <template slot-scope="scope">
                <div style="flex-direction: column; align-items: flex-start">
                  <!-- <p>
                  记录总数：&nbsp;{{ scope.row.dbRecordCount | formatNumber }}
                </p> -->
                  <div style="width: 180px">
                    <el-tooltip placement="top">
                      <div slot="content">
                        {{ scope.row.dbRecordCount }}
                      </div>
                      <div class="sumTip">
                        记录总数：&nbsp;{{
                          scope.row.dbRecordCount | formatNumber
                        }}
                      </div>
                    </el-tooltip>
                  </div>
                  <p>占用空间量：&nbsp;{{ scope.row.dbSpaceSize | conver }}</p>
                  <p>首次入库时间：&nbsp;{{ scope.row.dbFirstTime || "--" }}</p>
                  <p>
                    最后更新时间：&nbsp;{{ scope.row.dbLatestTime || "--" }}
                  </p>
                </div>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>

      <div
        v-loading="loadingSecond"
        class="Overview public-hoverItem"
        style="padding: 25px; margin-top: 20px"
      >
        <div class="public-firstHead">各应用日志汇总</div>
        <br />
        <el-table
          border
          :data="appList"
          :header-cell-style="headerCellStyle"
          class="public-radius"
          :cell-style="tableHeaderColor"
          style="min-height: 500px"
        >
          <el-table-column label="序号" type="index" width="50" align="center">
            <template slot-scope="scope">
              <span v-text="getIndex(scope.$index)"> </span>
            </template>
          </el-table-column>
          <el-table-column
            label="应用名称"
            align="left"
            prop="projectDisplayName"
          >
          </el-table-column>
          <el-table-column label="receiver日志" align="left">
            <template slot-scope="scope">
              <div
                class="app-table"
                style="flex-direction: column; align-items: flex-start"
              >
                <!-- <p>
                记录总数：&nbsp;{{
                  scope.row.stat.logRecordCount | formatNumber
                }}
              </p> -->
                <div style="width: 180px">
                  <el-tooltip placement="top">
                    <div slot="content">
                      {{ scope.row.stat.logRecordCount || "--" }}
                    </div>
                    <div class="sumTip">
                      记录总数：&nbsp;{{
                        scope.row.stat.logRecordCount | formatNumber
                      }}
                    </div>
                  </el-tooltip>
                </div>

                <p>
                  占用空间量：&nbsp;{{ scope.row.stat.logSpaceSize | conver }}
                </p>
                <p>
                  最后更新时间：&nbsp;{{ scope.row.stat.logLatestTime || "--" }}
                </p>
                <p>采集天数：&nbsp;{{ scope.row.stat.logDays || "--" }}</p>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="clickhouse原始日志" align="left">
            <template slot-scope="scope">
              <div
                class="app-table"
                style="flex-direction: column; align-items: flex-start"
              >
                <!-- <p>
                记录总数：&nbsp;{{
                  scope.row.stat.dbRecordCount | formatNumber
                }}
              </p> -->
                <div style="width: 180px">
                  <el-tooltip placement="top">
                    <div slot="content">
                      {{ scope.row.stat.dbRecordCount || "--" }}
                    </div>
                    <div class="sumTip">
                      记录总数：&nbsp;{{
                        scope.row.stat.dbRecordCount | formatNumber
                      }}
                    </div>
                  </el-tooltip>
                </div>
                <p>
                  首次入库时间：&nbsp;{{ scope.row.stat.dbFirstTime || "--" }}
                </p>
                <p>
                  最后更新时间：&nbsp;{{ scope.row.stat.dbLatestTime || "--" }}
                </p>
                <!-- <p>占用空间量：&nbsp;{{ scope.row.stat.dbSpaceSize || "--" }}</p> -->
              </div>
            </template>
          </el-table-column>
        </el-table>
        <div class="block">
          <el-pagination
            :current-page.sync="queryParams.pageNum"
            :page-sizes="[10, 20, 30, 40]"
            :page-size="queryParams.pageSize"
            layout="total,sizes, prev, pager, next, jumper"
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
import {
  addApp,
  getApp,
  editApp,
  deleteApp,
  getAppList,
} from "@/api/sysmanage/appmanage";
import dialogPage from "@/views/sys-manage/component/dialog";
import { getStat } from "@/api/sysmanage/globalsetting";
import filterBar from "./component/filterBar.vue";
export default {
  name: "globalSetting",
  components: { dialogPage, filterBar },
  data() {
    return {
      loadingRefresh: false,
      loadingSecond: false,
      form: {
        id: "",
        projectDisplayName: "",
        projectName: "",
        excludedIp: "",
        excludedUa: "",
        excludedUrlParams: "",
        searchwordKey: "",
        searchwordCategoryKey: "",
      },
      queryParams: {
        pageNum: 1,
        pageSize: 10,
      },
      rules: {
        projectDisplayName: [
          { required: true, message: "应用名称不能为空", trigger: "blur" },
        ],
        projectName: [
          { required: true, message: "应用编码不能为空", trigger: "blur" },
        ],
      },
      centerDialogVisible: false,
      operationalVisible: false,
      appList: [],
      total: 0,
      title: "",
      //   statList: {},
      statList: [],
      commonParams: {},
    };
  },
  computed: {
    projectName() {
      return this.$store.getters.projectName;
    },
  },
  mounted() {},
  methods: {
    setFilterBarParams(val) {
      this.queryParams.pageNum = 1;
      this.commonParams = val;
      this.getList();
      this.loadStat();
    },
    loadStat: function () {
      this.loadingRefresh = true;
      let params = {
        endDate: this.commonParams.endTime,
        startDate: this.commonParams.startTime,
      };
      getStat(params)
        .then((response) => {
          this.loadingRefresh = false;
          this.statList = [response.data];
        })
        .catch(() => {
          this.loadingRefresh = false;
        });
    },
    tableHeaderColor({ row, column, rowIndex, columnIndex }) {
      if (columnIndex == 0 || columnIndex == 1) {
        return "text-align:center";
      } else {
        return "text-align:left";
      }
    },
    openDialogEvent() {
      this.$refs.dialogPage.dialogEvent();
    },
    headerCellStyle({ column, columnIndex }) {
      // 判断是否是第一个表头单元格
      if (columnIndex == 0 || columnIndex == 1) {
        return {
          "background-color": "#f7fafe",
          "text-align": "center",
        };
      } else {
        return {
          "background-color": "#f7fafe",
          "text-align": "left",
        };
      }
    },
    getIndex($index) {
      return (
        (this.queryParams.pageNum - 1) * this.queryParams.pageSize + $index + 1
      );
    },
    getList: function (flag) {
      this.loadingSecond = true;
      this.queryParams.endDate = this.commonParams.endTime;
      this.queryParams.startDate = this.commonParams.startTime;

      getAppList(this.queryParams)
        .then((response) => {
          this.loadingSecond = false;
          if (response.data) {
            this.appList = response.data.rows;
            this.total = response.data.total;
            if (flag) {
              this.$store.dispatch(
                "tracking/setProjectArray",
                response.data.rows
              );
            }
          }
        })
        .catch(() => {
          this.loadingRefresh = false;
        });
    },
    handleSizeChange(val) {
      this.queryParams.pageSize = val;
      this.getList();
    },
    handleCurrentChange(val) {
      this.queryParams.pageNum = val;
      this.getList();
    },
  },
};
</script>

<style lang="scss" scoped>
.sumTip {
  cursor: pointer;
}
.customTable table td {
  text-align: left;
  padding-left: 15px;
}
.sumItem {
  width: 50%;
  padding-left: 20px;
  box-sizing: border-box;
  .summary-title {
    letter-spacing: 1px;
    margin-bottom: 5px;
  }
  .summary {
    display: flex;
    font-size: 14px;
    color: #606266;
    line-height: 25px;
    padding: 3px 0;
  }
}

.edit_btn {
  width: 20px;
  height: 20px;
  line-height: 20px;
  border-radius: 2px;
  background: #dde4ed;
  color: #2c7be5;
  cursor: pointer;
}
.delete_btn {
  width: 20px;
  height: 20px;
  line-height: 20px;
  border-radius: 2px;
  background: #f3e2d0;
  color: #de6210;
  margin-left: 20px;
  cursor: pointer;
}
.addProject.el-button {
  color: #2c7be5;
  border: 1px solid #2c7be5;
  margin-bottom: 25px;
}

::v-deep {
  .el-form-item.is-error .el-input__inner,
  .el-form-item.is-error .el-input__inner:focus,
  .el-form-item.is-error .el-textarea__inner,
  .el-form-item.is-error .el-textarea__inner:focus {
    // border-color: #fff;
    // border: 1px solid #ff4949;
  }
  .el-form-item__label {
    font-weight: 400;
  }

  @import "~@/styles/components/el-pagination.scss";
  .el-dialog {
    border-radius: 6px;
  }

  .el-dialog__footer {
    text-align: left;
    margin-left: 30px;
  }
  .el-textarea__inner {
    border: 1px solid #fff;
    border-bottom: 1px solid #dcdfe6;
  }
  .el-textarea__inner {
    resize: none;
  }
  .el-input__inner {
    border-bottom: 1px solid #dcdfe6;
  }
}

.gm {
  width: 100%;
}
.gm li {
  float: left;
  width: 100%;
}
.gm-left-header {
  width: 100%;
  padding-left: 20px;
  font-weight: 400px !important;
}
.gm-right {
  width: 100%;
  margin-left: 20px;
}
.gm-h1 {
  font-size: 14px;
  color: #606266;
}
.gm-h2 {
  font-size: 13px;
  color: #888;
  padding-left: 5px;
}
.gm-right-prompt {
  font-size: 13px;
  background-color: #f7f9fe;
  padding: 10px;
  color: #808080;
  margin-right: 20px;
  position: absolute;
  bottom: 10px;
  line-height: 28px;
}
.gm-input-01 {
  border: none !important;
  border-bottom: 1px solid #aaa;
}
.gp-item-01 {
  font-weight: 400px !important;
  width: 100%;
}
.gp-item-01 .el-form-item__content {
  width: 100%;
}
.gm-input-01 textarea {
  border: none !important;
}
.el-form-item__label {
  font-size: 20px;
}
.app-table {
  display: flex;
  justify-content: space-between;
  align-items: center;
  // padding: 0 50px;
  width: 100%;
  border: none;
  color: #888;
  p {
    padding: 3px 0;
    margin: 0;
  }
}
.app-table tr td {
  border: none;
  padding: 5px 5px;
}

.app-table .app-table-left {
  width: 45%;
}
.app-table-left span {
  display: inline-block;
}
.app-table-left label {
  color: #888;
  width: 70px !important;
  display: inline-block;
}
</style>
