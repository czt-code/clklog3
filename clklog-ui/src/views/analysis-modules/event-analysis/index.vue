<template>
  <div>
    <analysisBar BySearchCustom ByGrop ByRefresh @setFilterBarParams="setFilterBarParams"></analysisBar>
    <div class="public-block">
      <div v-loading="loadingRefresh" class="block_online block-main public-hoverItem">
        <div style="display: flex; justify-content: space-between">
          <div class="public-tableHead">事件数据统计</div>
        </div>
        <el-table :data="tableList" class="public-radius" :header-cell-style="{
          textAlign: 'center',
          background: '#f7fafe ',
        }" :cell-style="tableHeaderColor" style="width: 100%; min-height: 500px" @sort-change="sortChange($event)"
          border>
          <el-table-column type="index" label="序号" width="50px">
            <template slot-scope="scope">
              <div>
                <span v-text="getIndex(scope.$index)"></span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="eventDisplayName" label="事件显示名" :show-overflow-tooltip="true" />
          <el-table-column prop="eventName" label="事件英文名" :show-overflow-tooltip="true">
            <template slot-scope="{ row }">
              <div style="
                  display: flex;
                  justify-content: center;
                  position: relative;
                ">
                <div style="text-align: center">{{ row.eventName }}</div>

                <img src="@/assets/images/showFlag.png" style="
                    width: 13px;
                    height: 13px;
                    position: absolute;
                    right: 0;
                    cursor: pointer;
                  " @click="handleRowClick(row)" />
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="eventGroupName || '--'" :show-overflow-tooltip="true" label="事件分组">
            <template slot-scope="{ row }">
              {{ row.eventGroupName || "--" }}
            </template>
          </el-table-column>
          <el-table-column prop="uv" sortable="custom" label="用户数" :show-overflow-tooltip="true" />
          <el-table-column prop="pv" sortable="custom" label="触发次数" :show-overflow-tooltip="true" />

          <el-table-column prop="avgPv" label="人均次数" :show-overflow-tooltip="true">
            <template slot-scope="{ row }">
              {{ filterFixed(row.avgPv) }}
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

    <event_dialog ref="eventDialog"></event_dialog>
  </div>
</template>

<script>
import analysisBar from "../components/analysisBar.vue";
import { copyObj } from "@/utils/copy";
import { getEventListApi } from "@/api/sysmanage/eventAnalysis";
import event_dialog from "./components/event_dialog";
export default {
  components: {
    analysisBar,
    event_dialog,
  },
  data() {
    return {
      loadingRefresh: false,
      ruleForm: {
        statu: "1",
        grouping: "",
        unit: "",
        accuracy: "",
        radioType: "数值",
        illustrate: "",
        name: "",
        region: "",
      },
      current: {
        sortName: null,
        sortOrder: null,
      },
      rules: {
        name: [
          { required: true, message: "属性名称不能为空", trigger: "blur" },
        ],
        region: [
          { required: true, message: "标识符不能为空", trigger: "blur" },
        ],
      },
      tableList: [],
      pageNum: 1,
      pageSize: 10,
      total: 0,
      DialogVisible: false,
      filterBarParams: {},
      debounceTimer: null,
    };
  },
  computed: {
    projectName() {
      return this.$store.getters.projectName;
    },
    commonParams() {
      const { projectName } = this;
      return Object.assign({ projectName }, this.filterBarParams);
      // return this.filterBarParams;
    },
  },
  watch: {
    commonParams: {
      deep: false,
      immediate: false,
      handler(newVal, oldVal) {
       
        if (JSON.stringify(newVal) !== JSON.stringify(oldVal)) {
          clearTimeout(this.debounceTimer);
          this.debounceTimer = setTimeout(() => {
            this.pageNum = 1;
            this.protoTypeApiEvent();
          }, 300);
        }
      },
    },
  },
  methods: {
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
    handleRowClick(row) {
      this.$refs.eventDialog.openDialogEvent(row, this.commonParams);
    },
    filterFixed(val) {
      return val.toFixed(1);
    },
    setFilterBarParams(val) {
      // this.commonParams = copyObj(val);
      this.filterBarParams = copyObj(val);
    },
    saveForm() {
      this.$refs["ruleForm"].validate((valid) => {
        if (valid) {
          this.DialogVisible = false;
        } else {
        }
      });
    },
    cancleForm() {
      this.DialogVisible = false;
    },
    handleAddPrototype() {
      this.DialogVisible = true;
    },
    handleUpdate(val) { },
    handleDelete(val) { },
    getIndex($index) {
      return (this.pageNum - 1) * this.pageSize + $index + 1;
    },
    tableHeaderColor({ row, column, rowIndex, columnIndex }) {
      if (columnIndex === 1) {
        return "text-align:center";
      } else {
        return "text-align:center";
      }
    },
    protoTypeApiEvent() {
      this.loadingRefresh = true;
      let params = {
        pageNum: this.pageNum,
        pageSize: this.pageSize,
        projectName: this.commonParams.projectName,
        eventName: this.commonParams.name == 'all' ? '' : this.commonParams.name,
        groupName: this.commonParams.groupName,
        startTime: this.commonParams.startTime,
        endTime: this.commonParams.endTime,
        sortName: this.current.sortName,
        sortOrder: this.current.sortOrder,
      };
      getEventListApi(params)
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
  // .el-table--enable-row-transition .el-table__body td {
  //   cursor: pointer !important;
  // }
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
