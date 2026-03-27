<template>
  <div style="position: relative; height: 100%; min-height: calc(100vh - 70px)">
    <!-- 列表页下载PDF -->
    <listPdfDownload ref="listPdfDownloadRef"></listPdfDownload>

    <filterBar
      @setTopFilterParams="setTopFilterParams"
      @returnTagsPagess="returnTagsPagess"
    ></filterBar>

    <div class="public-block table_contain" style="border-radius: 6px">
      <div
        class="block_online block-main public-hoverItem"
        style="min-height: 300px"
      >
        <div class="Head">
          <div class="public-firstHead">用户群画像管理</div>
          <el-button class="zc_btn" @click="addGroupPortrait"
            >新增群画像</el-button
          >
        </div>
        <!-- table -->
        <div style="min-height: 300px; overflow: hidden; margin: 30px 0">
          <el-table
            :header-cell-style="{
              textAlign: 'center',
              background: '#f7fafe  ',
            }"
            v-loading="refreshTagList"
            :cell-style="tableHeaderColor"
            class="public-radius"
            :data="tagPageList"
            :border="true"
          >
            <el-table-column prop="date" label="序号" fixed type="index" width="80">
              <template slot-scope="scope">
                <span v-text="getIndex(scope.$index)"> </span>
              </template>
            </el-table-column>
            <el-table-column fixed prop="name" width="450" label="群画像名称">
              <template slot-scope="{ row }">
                <div
                  @click="handleDetail(row)"
                  style="color: #2c7be5; cursor: pointer"
                >
                  {{ row.displayName }}
                </div>
              </template>
            </el-table-column>

            <el-table-column label="更新方式" width="240">
              <template slot-scope="{ row }">
                <div>
                  <div style="text-align: center">
                    {{ row.updateType || "手动" }}
                  </div>
                  <div
                    style="
                      display: flex;
                      padding-top: 5px;
                      justify-content: center;
                      color: #2c7be5;
                    "
                    v-if="row.updateType == '例行'"
                  >
                    每{{ filterUpdataDate(row) }} {{ row.frequencyTime }}
                  </div>
                </div>
              </template>
            </el-table-column>

         
            <el-table-column
              prop="lastExecuteStartTime"
              label="最新版本计算时间"
              width="170"
            >
              <template slot-scope="{ row }">{{
                row.lastExecuteStartTime | formatDateHMS
              }}</template>
            </el-table-column>

            <el-table-column
              prop="lastExecuteStartTime"
              label="创建时间"
              width="170"
              :show-overflow-tooltip="true"
            >
              <template slot-scope="{ row }">{{
                row.createTime | formatDateHMS
              }}</template>
            </el-table-column>
            <el-table-column
            width="170"
              prop="updateTime"
              label="更新时间"
              :show-overflow-tooltip="true"
            >
              <template slot-scope="{ row }">{{
                row.updateTime | formatDateHMS
              }}</template>
            </el-table-column>
            <el-table-column prop="createBy" label="创建人"> </el-table-column>
            <el-table-column fixed="right" prop="" width="250" label="操作">
              <template slot-scope="{ row }">
                <div v-if="row.creator" class="operate">
                  <i
                    class="el-icon-edit btn_common"
                    @click="handleDetail(row)"
                  ></i>
                  <el-popover
                    placement="top-start"
                    width="200"
                    trigger="hover"
                    content="更新规则设置"
                  >
                    <i
                      slot="reference"
                      class="el-icon-setting btn_common"
                      @click="editTagEvent(row)"
                    ></i>
                  </el-popover>
                  <i
                    class="el-icon-delete btn_common"
                    @click="deleteTagList(row)"
                  ></i>
                  <el-popover
                    placement="top-start"
                    width="200"
                    trigger="hover"
                    content="手动更新"
                  >
                    <i
                      @click="refreshTagApi(row)"
                      style="margin-right: 0"
                      slot="reference"
                      class="el-icon-video-play btn_common"
                    ></i>
                  </el-popover>
                </div>
                <div
                  v-else
                  class="operate"
                  style="display: flex; justify-content: flex-start"
                >
                  <i
                    class="el-icon-view btn_common"
                    style="margin-right: 0"
                    @click="handleDetail(row)"
                  ></i>
                </div>
                <!-- <div
                  style="
                    line-height: 20px;
                    color: #2c7be5;
                    margin-top: 7px;
                    font-size: 13px;
                    cursor: pointer;
                  "
                  @click="downloadPDF(row)"
                >
                  下载 PDF
                </div> -->
              </template>
            </el-table-column>
          </el-table>
        </div>
        <el-pagination
          next-text="下一页"
          :current-page="pageNum"
          :page-sizes="[10, 20, 30, 40]"
          :page-size="pageSize"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>

    <rulesDialog ref="rulesDialog"></rulesDialog>
    <edit-rule-dialog
      @updatePageList="updatePageList"
      ref="editRuleDialogRef"
    ></edit-rule-dialog>
  </div>
</template>

<script>
import editRuleDialog from "./components/edit-rule-dialog.vue";
import filterBar from "./components/filterBar.vue";
import listPdfDownload from "./components/list-pdf-download.vue";
import rulesDialog from "./rules-dialog.vue";

import { status } from "@/api/upsapi/usergroup";
import {
  getlistpage,
  portraitListDelete,
  portraitTagNow,
} from "@/api/upsapi/groupportrait";
import { copyObj } from "@/utils/copy";
export default {
  components: {
    filterBar,
    rulesDialog,
    editRuleDialog,
    listPdfDownload,
  },
  data() {
    return {
      refreshTagList: false,
      topFilterParams: {},
      pageSize: 10,
      pageNum: 1,
      tagPageList: [],
      total: 0,
      pdfDownloading: false,
      notifyInstance: null,
    };
  },
  computed: {
    returnStatus(row) {
      if (row.status == "启用") {
        return true;
      } else {
        return false;
      }
    },
    projectName() {
      return this.$store.getters.projectName;
    },
    commonParams() {
      const { projectName } = this;
      return Object.assign({ projectName }, this.topFilterParams);
    },
  },
  watch: {
    commonParams(val) {
      this.pageNum = 1;
      this.getpagelistApi(val);
    },
  },
  mounted() {},
  methods: {
    filterUpdataDate(row) {
      if (row.updateType == "例行") {
        if (row.frequencyValue) {
          let days = row.frequencyValue.split(",").map(Number);
          let dayNames = [
            "周日",
            "周一",
            "周二",
            "周三",
            "周四",
            "周五",
            "周六",
          ];

          let result = [];
          if (row.frequency === "周") {
            days.forEach((day) => {
              result.push(dayNames[day - 1]);
            });
          } else if (row.frequency === "月") {
            days.forEach((day) => {
              result.push(day + "号");
            });
          }
          return row.frequency === "月"
            ? "月" + result.join(",")
            : result.join(",");
        } else {
          return row.frequency;
        }
      }
    },
    downloadPDF(row) {
      if (!this.pdfDownloading) {
        this.notifyInstance = this.$notify({
          message: "下载中，请勿离开此页面",
          duration: 0,
        });
      }
      this.pdfDownloading = true;
      this.lodashDownload(row);
    },
    // pdf-html是否渲染完成
    allowDownPdf() {
      this.lodashDownload();
    },
    someEventFunction() {
      if (this.notifyInstance) {
        this.notifyInstance.close();
      }
    },
    lodashDownload(row) {
      this.$htmlToPdf(
        "contentToConvert",
        row.displayName || "用户群画像下载报告"
      )
        .then((result) => {
          if (result) {
            this.someEventFunction();

            this.pdfDownloading = false;
            setTimeout(() => {
              this.$message.success("PDF文件下载成功");
            }, 500);
          } else {
            this.pdfDownloading = false;
            this.someEventFunction();
            setTimeout(() => {
              this.$message.error("下载失败");
            }, 500);
          }
        })
        .catch((error) => {
          this.pdfDownloading = false;
          this.someEventFunction();
          this.$message.error("下载失败");
        });
    },
    // 更新编辑状态
    updatePageList() {
      this.getpagelistApi(this.commonParams);
    },
    handleDetail(row) {
      this.$router.push({
        path: "analyze",
        query: {
          id: row.id,
          projectName: row.projectName,
        },
      });
    },
    showText(row) {
      this.$set(row, "showTextVisible", true);
    },
    hideText(row) {
      this.$set(row, "showTextVisible", false);
    },
    switchEvent(row) {
      let params = {
        id: row.id,
        status: row.status == "启用" ? "暂停" : "启用",
      };

      status(params).then((res) => {
        if (res.code == 200) {
          // 参数2  用于关闭loading
          this.getpagelistApi(this.commonParams, true);
        }
      });
      // row.isOpen = !
    },
    editTagEvent(row) {
      // 参数1 分群类型
      // 参数2 模型规则
      // this.$bus.$emit("$createMethod", this.filterLabel(row.createType), row);
      this.$refs.editRuleDialogRef.openDialogEvent(row);
    },
    filterLabel(label) {
      switch (label) {
        case "规则创建":
          return 1;
        case "导入创建":
          return 2;
        default:
          return 1;
      }
    },
    refreshTagApi(row) {
      this.$confirm("是否手动更新？", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        cancelButtonClass: "custom-cancel-button",
        type: "warning",
      }).then(() => {
        let params = {
          name: "",
          displayName: "",
          description: "",
          frequency: "",
          frequencyValue: "",
          frequencyTime: "",
          updateType: "",
          createType: "",
          formula: "",
          projectName: "",
          id: "",
        };
        for (let key in row) {
          if (key in params) {
            params[key] = row[key]; // 如果存在，则赋值
          }
        }
        portraitTagNow(params).then(() => {
          this.$message.success("更新成功");
        });
      });
    },
    // 删除事件
    deleteTagList(row) {
      this.$confirm("是否确认删除？", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        cancelButtonClass: "custom-cancel-button",
        type: "warning",
      }).then(() => {
        return portraitListDelete({ id: row.id }).then((res) => {
          this.$message({
            message: "删除成功",
            type: "success",
          });
          // 重新调用
          this.getpagelistApi(this.commonParams);
        });
      });
    },
    returnTagsPagess(list) {
      // this.$emit("openDialogRules", true);
      // this.tagTree = list || [];
      // console.log(list, "12323-----");
    },
    setTopFilterParams(val) {
      this.topFilterParams = copyObj(val);
    },
    getpagelistApi(newval, loadClose) {
      if (!loadClose) {
        this.refreshTagList = true;
      }

      const pageIndex = this.pageNum;
      const { pageSize } = this;
      let params = Object.assign({ pageSize, pageIndex }, newval);
      getlistpage(params)
        .then((res) => {
          this.refreshTagList = false;
          this.tagPageList = res.data.rows || [];
          this.tagPageList.map((item) => {
            if (item.status && item.status == "启用") {
              item.isOpen = true;
            } else {
              item.isOpen = false;
            }
          });
          this.total = res.data.total;
        })
        .catch((err) => {
          this.refreshTagList = false;
        });
    },
    getIndex($index) {
      return (this.pageNum - 1) * this.pageSize + $index + 1;
    },
    tableHeaderColor({ row, column, rowIndex, columnIndex }) {
      if (columnIndex === 1) {
        return "text-align:left";
      } else {
        return "text-align:center";
      }
    },
    addGroupPortrait() {
      this.$refs.rulesDialog.openDialogEvent();
    },
    handleSizeChange(val) {
      this.pageNum = 1;
      this.pageSize = val;
      this.getpagelistApi(this.commonParams);
    },
    handleCurrentChange(val) {
      this.pageNum = val;
      this.getpagelistApi(this.commonParams);
    },
  },
};
</script>

<style lang="scss" scoped>
.switch-text {
  position: absolute;
  right: 0;
  transform: translate(-0%, -90%); //左右上下
  padding: 4px 8px;
  background-color: #fff;
  color: #2c7be5;
  border-radius: 4px;
  border: 1px solid #f4f4f4;
}
::v-deep {
  @import "~@/styles/components/el-pagination.scss";
  // .el-table--border .is-scrolling-right + .el-table__fixed-right {
  //   padding-left: 1px;
  // }
  // // 固定右列时，左边的右边框消失得bug
  // .el-table__row td:not(.is-hidden):last-child {
  //   right: -1px;
  // }
  // .el-table__header th:not(.is-hidden):last-child {
  //   border-left: 1px solid #ebeef5;
  // }
}
.table_contain {
  .Head {
    display: flex;
    justify-content: space-between;
  }
  .operate {
    display: flex;
    justify-content: flex-start;
    .btn_common {
      width: 20px;
      height: 20px;
      line-height: 20px;
      border-radius: 2px;
      margin-right: 15px;
      cursor: pointer;
    }
    .el-icon-edit {
      background: #dde4ed;
      color: #2c7be5;
    }
    .el-icon-setting {
      background: #c1e2df;
      color: #4da1ba;
    }
    .el-icon-delete {
      background: #f3e2d0;
      color: #de6210;
    }
    .el-icon-video-play {
      background: #dbf3d4;
      color: #5ae568;
    }
    .el-icon-view {
      background: #dde4ed;
      color: #2c7be5;
    }
  }
}
</style>
