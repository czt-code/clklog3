<template>
  <div style="height: calc(100vh - 50px);overflow-y: auto;">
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
          <div class="public-firstHead">分群管理</div>
          <el-button class="zc_btn" @click="newAddTags">新建分群</el-button>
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
            <el-table-column
              fixed
              prop="date"
              label="序号"
              type="index"
              width="80"
            >
              <template slot-scope="scope">
                <span v-text="getIndex(scope.$index)"> </span>
              </template>
            </el-table-column>
            <el-table-column
              fixed
              prop="displayName"
              width="255"
              label="分群名称"
            >
              <template slot-scope="{ row }">
                <div @click="handleDetail(row)" style="cursor: pointer">
                  <div style="margin-bottom: 7px; color: #2c7be5">
                    {{ row.name }}
                  </div>
                  <div>{{ row.displayName }}</div>
                </div>
              </template>
            </el-table-column>
            <!-- <el-table-column prop="name" width="220" label="分群标识">
              <template slot-scope="{ row }">
                <div
                  @click="handleDetail(row)"
                  style="color: #2c7be5; cursor: pointer"
                >
                  {{ row.name }}
                </div>
              </template>
            </el-table-column> -->

            <el-table-column prop="status" label="分群状态" width="140">
              <template slot-scope="{ row }">
                <el-switch
                  v-model="row.isOpen"
                  @change="switchEvent(row)"
                  @mouseenter.native="showText(row)"
                  @mouseleave.native="hideText(row)"
                >
                </el-switch>
                <div v-if="row.showTextVisible" class="switch-text">
                  {{ row.isOpen ? "启用" : "暂停" }}
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="createType" width="160" label="创建方式">
            </el-table-column>
            <el-table-column label="更新方式" width="240">
              <template slot-scope="{ row }">
                <div>
                  <div style="text-align: center">{{ row.updateType }}</div>
                  <div
                    style="
                      display: flex;
                      padding-top: 5px;
                      justify-content: center;
                      color: #2c7be5;
                    "
                    v-if="row.updateType == '例行'"
                  >
                    <!-- <p style="white-space: nowrap;">每{{ filterUpdataDate(row) }}</p> <div style="white-space: nowrap;margin-left: 5px;">{{ row.frequencyTime }}</div> -->
                    每{{ filterUpdataDate(row) }} {{ row.frequencyTime }}
                  </div>
                </div>
              </template>
            </el-table-column>
            <!-- <el-table-column prop="" label="限制人数返回数量">
              <template slot-scope="{ row }">
                {{
                  row.returnUserLimitSetting
                    ? JSON.parse(row.returnUserLimitSetting).limit
                    : 0
                }}</template
              >
            </el-table-column> -->

            <el-table-column prop="matchUserCount" label="分群覆盖人数">
              <template slot-scope="{ row }">
                <div
                  @click="handleDetail(row)"
                  style="color: #2c7be5; cursor: pointer"
                >
                  {{ row.matchUserCount }}
                </div>
              </template>
            </el-table-column>
            <el-table-column
              prop="lastExecuteStatus"
              width="120"
              show-overflow-tooltip
              align="center"
              label="最新版本计算状态"
            >
            </el-table-column>

            <el-table-column
              width="155"
              show-overflow-tooltip
              prop="lastExecuteEndTime"
              label="最新版本计算时间"
            >
              <template slot-scope="{ row }">{{
                row.lastExecuteEndTime | formatDateHMS
              }}</template>
            </el-table-column>

            <el-table-column prop="createBy" label="创建人" width="120">
            </el-table-column>
            <el-table-column
              prop="createTime"
              sortable="custom"
              width="155"
              show-overflow-tooltip
              label="创建时间"
            >
              <template slot-scope="{ row }">{{
                row.createTime | formatDateHMS
              }}</template>
            </el-table-column>
            <el-table-column
              prop="updateTime"
              width="155"
              show-overflow-tooltip
              label="修改时间"
            >
              <template slot-scope="{ row }">{{
                row.updateTime | formatDateHMS
              }}</template>
            </el-table-column>
            <el-table-column fixed="right" prop="" width="150" label="操作">
              <template slot-scope="{ row }">
                <div class="operate">
                  <i
                    v-if="row.creator"
                    class="el-icon-edit edit_btn"
                    @click="editTagEvent(row)"
                  ></i>
                  <i
                    v-if="row.creator"
                    class="el-icon-delete delete_btn"
                    @click="deleteTagList(row)"
                  ></i>
                  <el-popover
                    placement="top-start"
                    width="200"
                    trigger="hover"
                    content="手动更新"
                  >
                    <!-- v-if="row.updateType != '例行'" -->
                    <i
                      v-if="row.creator"
                      @click="refreshTagApi(row)"
                      style="margin-right: 0"
                      slot="reference"
                      class="el-icon-video-play"
                    ></i>
                  </el-popover>
                  <i
                    v-if="!row.creator"
                    @click="viewHandle(row)"
                    class="el-icon-view edit_btn"
                  ></i>
                </div>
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
    <groupDetailDialog ref="groupDetailDialogRef"></groupDetailDialog>
  </div>
</template>

<script>
import filterBar from "./components/filterBar.vue";
import rulesDialog from "./components/rulesDialog.vue";
import {
  getlistpage,
  status,
  deleteApi,
  groupTagNow,
} from "@/api/upsapi/usergroup";
import groupDetailDialog from "./components/group-detail-dialog.vue";
import { copyObj } from "@/utils/copy";
export default {
  components: {
    filterBar,
    rulesDialog,
    groupDetailDialog,
  },
  data() {
    return {
      refreshTagList: false,
      topFilterParams: {},
      pageSize: 10,
      pageNum: 1,
      tagPageList: [],
      total: 0,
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
    viewHandle(row) {
      this.$bus.$emit("$createMethod", this.filterLabel(row.createType), row);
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
          type: "",
          description: "",
          valueType: "",
          tagValue: "",
          updateType: "",
          frequency: "",
          frequencyTime: "",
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
        params.projectName = this.projectName;
        groupTagNow(params).then(() => {
          this.getpagelistApi(this.commonParams);
          this.$message.success("更新成功");
        });
      });
    },
    handleDetail(row) {
      // this.$refs.groupDetailDialogRef.dialogEvent(row);
      this.$refs.groupDetailDialogRef.openDialogEvent(row);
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
      this.$bus.$emit("$createMethod", this.filterLabel(row.createType), row);
    },
    filterLabel(label) {
      switch (label) {
        // case "规则创建":
        case "自定义规则":
          return 1;
        case "导入创建":
          return 2;
        default:
          return 1;
      }
    },

    // 删除事件
    deleteTagList(row) {
      this.$confirm("是否确认删除？", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        cancelButtonClass: "custom-cancel-button",
        type: "warning",
      }).then(() => {
        return deleteApi({ id: row.id }).then((res) => {
          this.$message({
            message: "删除成功",
            type: "success",
          });
          // 重新调用
          this.getpagelistApi(this.commonParams);
        });
      });
    },
    returnTagsPagess(list) {},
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
          this.tagPageList = res.data.rows;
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
    newAddTags() {
      this.$refs.rulesDialog.openEvent();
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
  .el-table--border .is-scrolling-right + .el-table__fixed-right {
    padding-left: 1px;
  }
  // 固定右列时，左边的右边框消失得bug
  .el-table__row td:not(.is-hidden):last-child {
    right: -1px;
  }
  .el-table__header th:not(.is-hidden):last-child {
    border-left: 1px solid #ebeef5;
  }
}
.table_contain {
  .Head {
    display: flex;
    justify-content: space-between;
  }
  .operate {
    display: flex;
    justify-content: center;
    .edit_btn {
      width: 20px;
      height: 20px;
      line-height: 20px;
      border-radius: 2px;
      margin: 0 5px;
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
      margin: 0 5px;
      cursor: pointer;
    }
    .el-icon-video-play {
      width: 20px;
      height: 20px;
      line-height: 20px;
      border-radius: 2px;
      background: #dbf3d4;
      color: #5ae568;
      margin: 0 5px;
      box-sizing: border-box;
      cursor: pointer;
    }
    .refresh_btn {
      width: 20px;
      height: 20px;
      line-height: 20px;
      border-radius: 2px;
      background: #dbf3d4;
      color: #5ae568;
      margin: 0 5px;
      cursor: pointer;
    }
  }
}
</style>
