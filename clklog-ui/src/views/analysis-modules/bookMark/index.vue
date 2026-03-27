<template>
  <div>
    <filterBar @setFilterBarParams="setFilterBarParams"></filterBar>
    <div class="public-block">
      <div class="block_online block-main public-hoverItem" style="margin-top: 20px; min-height: 600px">
        <div style="display: flex; justify-content: space-between">
          <div class="public-tableHead">我的书签</div>
        </div>
        <el-button class="zc_btn_default" style="margin-bottom: 20px" @click="batchDelete()">批量删除</el-button>
        <!-- table -->
        <el-table v-loading="loadingRefresh" @selection-change="handleSelectionChange" :header-cell-style="{
          textAlign: 'center',
          background: '#f7fafe ',
        }" border :cell-style="{ textAlign: 'center' }" class="public-radius" :data="tableData"
          style="width: 100%; min-height: 300px">
          <el-table-column type="selection" fixed width="40"> </el-table-column>
          <el-table-column type="index" label="序号" width="50px">
            <template slot-scope="scope">
              <div>
                <span v-text="getIndex(scope.$index)"></span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="name" label="书签名称" width="180">
            <template slot-scope="{ row }">
              <div style="cursor: pointer; color: #2c7be5" @click="toCustomModel(row)">
                {{ row.name }}
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="category" label="类型" width="180">
          </el-table-column>
          <el-table-column prop="timeSection" label="统计时间段">
          </el-table-column>
          <el-table-column prop="remark" label="备注"> </el-table-column>
          <el-table-column prop="createTime" label="创建时间">
          </el-table-column>
          <el-table-column prop="updateTime" label="修改时间">
          </el-table-column>
          <el-table-column prop="creator" label="创建人"> </el-table-column>
          <el-table-column fixed="right" label="操作" align="left" width="130">
            <template slot-scope="scope">
              <div style="display: flex; justify-content: center">
                <i class="el-icon-edit edit_btn" @click="handleUpdate(scope.row, '修改事件')"></i>
                <i class="el-icon-delete delete_btn" @click="handleDelete(scope.row)"></i>
              </div>
            </template>
          </el-table-column>
        </el-table>
        <div class="block">
          <el-pagination next-text="下一页" :current-page.sync="pageNum" :page-sizes="[10, 20, 30, 40]"
            :page-size="pageSize" layout="total, sizes, prev, pager, next, jumper" :total="total"
            @size-change="handleSizeChange" @current-change="handleCurrentChange" />
        </div>
      </div>
    </div>
    <bookmarkDialog @updatePageList="updatePageList" ref="bookmarkDialog"></bookmarkDialog>
  </div>
</template>

<script>
import { copyObj } from "@/utils/copy";
import filterBar from "./components/filterBar.vue";
import bookmarkDialog from "../custom-analysis/components/bookmarkDialog.vue";
import {
  getPageListApi,
  getApi,
  deleteApi,
} from "@/api/sysmanage/bookMark";
export default {
  components: {
    filterBar,
    bookmarkDialog,
  },
  data() {
    return {
      loadingRefresh: false,
      filterBarParams: "",
      pageNum: 1,
      pageSize: 10,
      total: 0,
      bookmarkIds: "",
      tableData: [],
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
  mounted() { },
  watch: {
    commonParams(val) {
      this.pageNum = 1;
      this.initLoadApi(val);
    },
  },
  methods: {
    batchDelete() {
      if (!this.bookmarkIds) {
        this.$message({ message: "请选择需要删除的内容", type: "error" });
        return;
      }
      this.deleteTableApi();
    },
    handleSelectionChange(val) {
      let metaEventIdArray = [];
      val.map((item) => {
        metaEventIdArray.push(item.bookmarkId);
      });
      this.bookmarkIds = metaEventIdArray.toString();
    },
    toCustomModel(row) {
      let params = {
        bookmarkId: row.bookmarkId,
        name: row.name,
        remark: row.remark,
        timeSection: row.timeSection,
      };
      if (row.category == "漏斗分析") {
        this.$router.push({
          path: "funnelAnalysis",
          query: { query: row.queryParams, tagObj: JSON.stringify(params), isBookMark: true },
        });
      } else {
        this.$router.push({
          path: "customAnalysis",
          query: { query: row.queryParams, tagObj: JSON.stringify(params), isBookMark: true },
        });
      }
    },
    updatePageList() {
      this.initLoadApi(this.commonParams);
    },
    setFilterBarParams(val) {
      this.filterBarParams = copyObj(val);
    },
    initLoadApi(val) {
      this.loadingRefresh = true;
      let params = {
        pageNum: this.pageNum,
        pageSize: this.pageSize,
        sortName: "createTime",
        sortOrder: "desc",
        projectName: val.projectName,
        catetory: val.catetory,
        name: val.name,
      };
      getPageListApi(params)
        .then((res) => {
          if (res.code == 200) {
            this.loadingRefresh = false;
            this.tableData = res.data.rows;
            this.total = res.data.total;
          }
        })
        .catch(() => {
          this.loadingRefresh = false;
        });
    },
    handleUpdate(row) {
      getApi({ bookmarkId: row.bookmarkId }).then((res) => {
        if (res.code == 200) {
          this.$refs.bookmarkDialog.openDialog("更新书签", res.data);
        }
      });
    },
    handleDelete(row) {
      this.bookmarkIds = row.bookmarkId;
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
          return deleteApi({ bookmarkIds: _that.bookmarkIds });
        })
        .then(() => {
          this.pageNum = 1;
          this.initLoadApi(this.commonParams);
          this.$message({ message: "删除成功", type: "success" });
        })
        .catch(() => { });
    },
    getIndex($index) {
      return (this.pageNum - 1) * this.pageSize + $index + 1;
    },
    setFilterBarParams(val) {
      this.filterBarParams = copyObj(val);
    },
    handleSizeChange(val) {
      this.pageSize = val;
      this.initLoadApi(this.commonParams);
    },
    handleCurrentChange(val) {
      this.pageNum = val;
      this.initLoadApi(this.commonParams);
    },
  },
};
</script>

<style lang="scss" scoped>
::v-deep {
  @import "~@/styles/components/el-pagination.scss";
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
</style>
