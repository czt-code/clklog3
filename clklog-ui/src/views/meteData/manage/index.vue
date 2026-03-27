<template>
  <div>
    <fiterbar
      ByEventGrop
      ByReceive
      BySearchWord
      ByEventTag
      ByPlatform
      @setFilterBarParams="setFilterBarParams"
    ></fiterbar>
    <div class="public-block">
      <div
        v-loading="loadingRefresh"
        class="block_online block-main public-hoverItem"
      >
        <div class="public-tableHead">元事件</div>
        <div
          style="
            display: flex;
            margin-bottom: 20px;
            justify-content: space-between;
          "
        >
          <el-button class="zc_btn_default" @click="batchDelete()"
            >批量删除</el-button
          >
          <div style="display: flex">
            <el-button
              class="custom_button zc_btn_default"
              @click="handleAddEvent('新增事件')"
              icon="el-icon-plus"
              >新增事件</el-button
            >
            <el-button
              class="custom_button zc_btn_default"
              icon="el-icon-plus"
              @click="uploadDialog"
              >事件批量上传</el-button
            >
          </div>
        </div>
        <el-table
          :data="tableList"
          class="public-radius"
          :header-cell-style="{
            textAlign: 'center',
            background: '#f7fafe ',
          }"
          :cell-style="tableHeaderColor"
          style="width: 100%; min-height: 400px"
          @selection-change="handleSelectionChange"
          @sort-change="sortChange($event)"
          border
        >
          <!--  @row-click="handleRowClick" -->
          <el-table-column fixed type="selection" width="40"> </el-table-column>
          <el-table-column fixed type="index" label="序号" width="50px">
            <template slot-scope="scope">
              <div style="cursor: pointer" @click="openProtoType(scope.row)">
                <span v-text="getIndex(scope.$index)"></span>
              </div>
            </template>
          </el-table-column>
          <el-table-column
            prop="displayName"
            label="事件显示名"
            width="200"
            fixed
            sortable="custom"
          >
            <template slot-scope="{ row }">
              {{ row.displayName }}
            </template>
          </el-table-column>
          <el-table-column
            prop="name"
            width="200"
            fixed
            label="事件英文名"
            sortable="custom"
          />
          <el-table-column label="事件属性" width="120">
            <template slot-scope="{ row }">
              <div
                style="
                  display: flex;
                  align-items: center;
                  justify-content: space-between;
                  cursor: pointer;
                "
                @click="handleRowClick(row)"
              >
                <div style="width: 120px">属性查看</div>
                <div class="el-icon-view" style="color: #2c7be5"></div>
              </div>
            </template>
          </el-table-column>
          <el-table-column
            prop="groupName"
            label="事件分组"
            sortable="custom"
            :show-overflow-tooltip="true"
          />
          <el-table-column
            prop="isAccept"
            label="是否接收"
            sortable="custom"
            :show-overflow-tooltip="true"
          >
            <template slot-scope="{ row }">
              {{ row.isAccept | isNoFilter }}
            </template>
          </el-table-column>
          <el-table-column
            prop="display"
            label="显示状态"
            sortable="custom"
            :show-overflow-tooltip="true"
          >
            <template slot-scope="{ row }">
              {{ row.display | isNoFilterShow }}
            </template>
          </el-table-column>
          <el-table-column
            prop="isPreset"
            label="预置属性"
            sortable="custom"
            :show-overflow-tooltip="true"
          >
            <template slot-scope="{ row }">
              {{ row.isPreset | isNoFilter }}
            </template>
          </el-table-column>

          <el-table-column
            prop="channel"
            sortable="custom"
            label="应埋点平台"
            width="180px"
            :show-overflow-tooltip="true"
          />
          <el-table-column
            prop="triggerOpportunity"
            label="触发时机"
            sortable="custom"
            :show-overflow-tooltip="true"
          />
          <!-- <el-table-column
            prop="tag"
            label="标签"
            :show-overflow-tooltip="true"
          >
            <template slot-scope="{ row }">{{
              row.tag ? row.tag.toString() : ""
            }}</template>
          </el-table-column> -->
          <el-table-column
            prop="remark"
            label="备注"
            sortable="custom"
            :show-overflow-tooltip="true"
          />
          <el-table-column
            prop="orderNum"
            sortable="custom"
            label="排序号"
            width="100px"
          >
            <template slot-scope="{ row }">
              {{ row.orderNum || "0" }}
            </template>
          </el-table-column>
          <el-table-column
            sortable="custom"
            :show-overflow-tooltip="true"
            prop="createTime"
            label="创建时间"
          ></el-table-column>
          <el-table-column
            prop="updateTime"
            label="修改时间"
            sortable="custom"
            :show-overflow-tooltip="true"
          >
            <template slot-scope="row">{{ row.updateTime || "--" }}</template>
          </el-table-column>

          <el-table-column
            prop="creator"
            label="创建人"
            sortable="custom"
            :show-overflow-tooltip="true"
          />
          <el-table-column
            prop="pv"
            fixed="right"
            label="操作"
            align="left"
            width="130"
          >
            <template slot-scope="scope">
              <div style="display: flex; justify-content: center">
                <i
                  class="el-icon-edit edit_btn"
                  @click="handleUpdate(scope.row, '修改事件')"
                ></i>
                <i
                  class="el-icon-delete delete_btn"
                  @click="handleDelete(scope.row)"
                ></i>
              </div>
            </template>
          </el-table-column>
        </el-table>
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
    <upload-dialog
      ref="uploadDialog"
      @refreshTableList="refreshTableList"
    ></upload-dialog>
    <addEventDialog
      ref="addEventDialog"
      @refreshTableList="refreshTableList"
    ></addEventDialog>

    <!-- 属性弹框 -->
    <el-dialog
      :visible.sync="prototypeVisible"
      :modal-append-to-body="false"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      width="70%"
      style="min-height: 600px"
      class="prototype_dialog"
      :title="propTitleEvent"
    >
      <div style="background: #fff; padding: 20px 20px; border-radius: 6px">
        <el-tabs v-model="activePrototype" @tab-click="handleTabClick">
          <el-tab-pane label="事件属性" name="event"></el-tab-pane>
          <el-tab-pane label="公共属性" name="public"></el-tab-pane>
          <el-tab-pane label="通用预置属性" name="common"></el-tab-pane>
        </el-tabs>

        <el-table
          border
          class="public-radius"
          :header-cell-style="{
            textAlign: 'center',
            background: '#f7fafe ',
          }"
          :data="
            ExtendList.slice(
              (x_pageNum - 1) * x_pageSize,
              x_pageNum * x_pageSize
            )
          "
          style="width: 100%; min-height: 400px"
        >
          <el-table-column type="index" label="序号">
            <template slot-scope="scope">
              <div style="cursor: pointer">
                <span v-text="getProtoIndex(scope.$index)"></span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="displayName" label="属性显示名">
            <template slot-scope="{ row }">
              <div>{{ row.displayName }}</div>
            </template>
          </el-table-column>
          <el-table-column prop="name" label="属性标识"> </el-table-column>
          <el-table-column prop="dataType" label="属性类型"> </el-table-column>
        </el-table>
        <div class="block">
          <el-pagination
            next-text="下一页"
            :current-page.sync="x_pageNum"
            :page-sizes="[10, 20, 30]"
            :page-size="x_pageSize"
            layout="total, sizes, prev, pager, next, jumper"
            :total="x_total"
            @size-change="XhandleSizeChange"
            @current-change="XhandleCurrentChange"
          />
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import fiterbar from "../components/fiterbar.vue";
import addEventDialog from "./components/addEvent-dialog.vue";
import uploadDialog from "./components/uploadDialog";
import { copyObj } from "@/utils/copy";
import {
  getPageListEventApi,
  deleteEventApi,
  getEventApi,
  getListEventApi,
} from "@/api/sysmanage/manageEvent";
export default {
  components: {
    fiterbar,
    addEventDialog,
    uploadDialog,
  },
  data() {
    return {
      loadingRefresh: false,
      activePrototype: "event", //切换属性
      prototypeVisible: false,
      filterBarParams: {},
      tableList: [],
      pageNum: 1,
      pageSize: 10,
      total: 0,
      filerList: [],
      propertyList: [],
      ExtendList: [],
      x_pageNum: 1,
      x_pageSize: 10,
      x_total: 0,
      metaEventIds: "",
      propTitleEvent: "",
      protoList: [],
      current: {
        sortName: null,
        sortOrder: null,
      },
      commonPresetProperyList: [],
      commonProperyList: [],
      eventPropertyExtendList: [],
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
      this.pageNum = 1;
      this.protoTypeApiEvent();
    },
    projectName() {
      this.getPrototype();
    },
  },
  mounted() {
    this.getPrototype();
  },
  methods: {
    handleTabClick(val) {
      switch (val.name) {
        case "event":
          this.ExtendList = this.eventPropertyExtendList;
          this.x_total = this.ExtendList.length;
          break;
        case "public":
          this.ExtendList = this.commonProperyList;
          this.x_total = this.ExtendList.length;
          break;
        case "common":
          this.ExtendList = this.commonPresetProperyList;
          this.x_total = this.ExtendList.length;
          break;
      }
    },
    handleDemoEvent() {
      this.$bus.$emit("$demo_event");
    },
    tableHeaderColor({ row, column, rowIndex, columnIndex }) {
      if (
        columnIndex == 2 ||
        columnIndex == 3 ||
        columnIndex == 9 ||
        columnIndex == 13
      ) {
        return "text-align:left";
      } else {
        return "text-align:center";
      }
    },
    sortChange(e) {
      if (e.order && e.order == "ascending") {
        this.current.sortName = e.prop;
        this.current.sortOrder = "asc";
      } else if (e.order && e.order == "descending") {
        this.current.sortName = e.prop;
        this.current.sortOrder = "desc";
      } else {
        this.current.sortName = null;
        this.current.sortOrder = null;
      }
      this.protoTypeApiEvent(this.commonParams);
    },
    protoListEvent() {},
    uploadDialog() {
      this.$refs.uploadDialog.openDialogEvent();
    },
    handleSelectionChange(val) {
      let metaEventIdArray = [];
      val.map((item) => {
        metaEventIdArray.push(item.metaEventId);
      });
      this.metaEventIds = metaEventIdArray.toString();
    },
    batchDelete() {
      if (window.globalConfig.is_clklog_demo_environment) {
        return this.handleDemoEvent();
      }
      if (!this.metaEventIds) {
        this.$message({ message: "请选择需要删除的内容", type: "error" });
        return;
      }
      this.deleteTableApi();
    },
    handleDelete(val) {
      if (window.globalConfig.is_clklog_demo_environment) {
        return this.handleDemoEvent();
      }
      this.metaEventIds = val.metaEventId;
      this.deleteTableApi();
    },
    deleteTableApi() {
      let _that = this;
      this.$confirm("是否确认删除？", "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        cancelButtonClass: "custom-cancel-button",
        type: "warning",
      })
        .then(function () {
          return deleteEventApi({ metaEventIds: _that.metaEventIds });
        })
        .then(() => {
          this.pageNum = 1;
          this.protoTypeApiEvent();
          this.metaEventIds = "";
          this.$message({ message: "删除成功", type: "success" });
        })
        .catch(() => {});
    },
    handleRowClick(row, key) {
      // if (key.label && key.label != "操作") {
      //   this.openProtoType(row);
      // }
      this.openProtoType(row);
    },
    openProtoType(row) {
      this.x_pageNum = 1;
      this.prototypeVisible = true;
      this.propTitleEvent = "事件名称：" + row.displayName;
      getEventApi({ metaEventId: row.metaEventId }).then((res) => {
        if (res.data && res.code == 200) {
          this.activePrototype = "event";
          this.eventPropertyExtendList = res.data.eventPropertyExtendList || []; //事件
          this.commonProperyList = res.data.commonProperyList || []; //公共
          this.commonPresetProperyList = res.data.commonPresetProperyList || []; //通用
          // 设置初始tab
          this.ExtendList = this.eventPropertyExtendList;
          this.x_total = this.ExtendList.length;
        }
      });
    },
    getProtoIndex($index) {
      return (this.x_pageNum - 1) * this.x_pageSize + $index + 1;
    },
    XhandleSizeChange(val) {
      this.x_pageSize = val;
    },
    XhandleCurrentChange(val) {
      this.x_pageNum = val;
    },

    getPrototype() {
      let params = {
        projectName: this.commonParams.projectName,
        type: "事件",
      };
      getListEventApi(params).then((res) => {
        if (res.code == 200) {
          if (res.data && res.data.length) {
            res.data.map((item) => {
              item.displayName = item.groupName;
              item.normalPropertyId = item.groupName;
              item.propertyList.map((child) => {
                child.displayName =
                  child.displayName + "（" + child.name + "）";
              });
            });
            this.protoList = res.data;
            this.$refs.addEventDialog.protoTypeEvent(res.data);
          }
          // this.protoTypeApiEvent();
        }
      });
    },
    refreshTableList(val) {
      if (val == "deleteProto") {
        this.getPrototype();
        return;
      }
      this.pageNum = 1;
      this.protoTypeApiEvent();
    },
    setFilterBarParams(val, filerList) {
      this.filerList = filerList;
      this.filterBarParams = copyObj(val);
    },
    handleAddEvent(title) {
      this.$refs.addEventDialog.openDialog(title, this.filerList);
    },
    handleUpdate(data, title) {
      this.$refs.addEventDialog.openDialog(title, this.filerList, data);
    },

    getIndex($index) {
      return (this.pageNum - 1) * this.pageSize + $index + 1;
    },
    protoTypeApiEvent() {
      this.loadingRefresh = true;
      let params = copyObj(this.commonParams);
      params.pageNum = this.pageNum;
      params.pageSize = this.pageSize;
      params.sortName = this.current.sortName;
      params.sortOrder = this.current.sortOrder;
      getPageListEventApi(params)
        .then((res) => {
          if (res.code == 200) {
            this.loadingRefresh = false;
            this.tableList = res.data.rows;
            this.total = res.data.total;
          }
        })
        .catch(() => {
          this.loadingRefresh = false;
        });
    },
    handleSizeChange(val) {
      this.pageSize = val;
      this.protoTypeApiEvent();
    },
    handleCurrentChange(val) {
      this.pageNum = val;
      this.protoTypeApiEvent();
    },
  },
};
</script>

<style lang="scss" scoped>
::v-deep {
  @import "~@/styles/components/el-pagination.scss";
  .custom_button.el-button--medium {
    padding: 0 20px;
  }
  .prototype_dialog .el-dialog__body {
    min-height: 500px;
    padding-top: 20px;
  }
  .el-dialog {
    border-radius: 6px;
  }
  .el-dialog__headerbtn {
    top: 15px;
  }
  .el-dialog__header {
    padding: 0 !important;
    border-radius: 6px;
    height: 44px;
    line-height: 44px;
    background: #fbfcfe;
  }
  .el-dialog__title {
    margin-left: 16px;
    font-size: 15px;
    color: #4d4d4d;
    font-weight: bold;
  }
  .el-dialog__body {
    padding: 20px;
    background-color: #eef4fd;
    border-radius: 6px;
  }
}
//dialog
.add_prototype {
  .custom_button {
    height: 30px;
    color: #fff;
    font-size: 13px;
    background-color: #2c7be5;
  }
  .gp-item-title {
    font-size: 15px;
    font-weight: 500;
    color: #4d4d4d;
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
.public-block {
  .block_online {
    width: 100%;
    justify-content: space-between;
    min-height: 700px;
  }
}
</style>
