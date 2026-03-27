<template>
  <div>
    <analysisBar
      ByRefresh
      BySearchWord
      @setFilterBarParams="setFilterBarParams"
    ></analysisBar>
    <div class="public-block">
      <div
        v-loading="loadingRefresh"
        class="block_online block-main public-hoverItem"
      >
        <div style="display: flex; justify-content: space-between">
          <div class="public-tableHead">日志列表</div>
        </div>
        <el-table
          :data="logTableList"
          class="public-radius"
          :header-cell-style="{
            textAlign: 'center',
            background: '#f7fafe ',
          }"
          :cell-style="tableHeaderColor"
          @sort-change="sortChange($event)"
          style="width: 100%; min-height: 500px"
          border
        >
          <el-table-column type="expand">
            <template slot-scope="{ row }">
              <div style="display: flex">
                <div style="width: 50%">
                  <div
                    style="
                      font-size: 16px;
                      font-weight: 600;
                      margin-bottom: 15px;
                    "
                  >
                    事件属性
                  </div>
                  <div
                    v-for="(item, key, index) of row.newprops"
                    :key="index"
                    style="display: flex"
                  >
                    <div
                      style="
                        font-size: 16px;
                        width: 100%;
                        padding-right: 5px;
                        overflow: hidden;
                        text-overflow: ellipsis;
                      "
                    >
                      {{ key }}：{{ filterTimeStep(key, item) }}
                    </div>
                  </div>
                </div>
                <div style="width: 50%">
                  <div
                    style="
                      font-size: 16px;
                      font-weight: 600;
                      margin-bottom: 15px;
                    "
                  >
                    用户属性
                  </div>
                  <div v-if="row.userProp && !showProp(row.userProp)">
                    <div
                      v-for="(item, key, index) of row.userProp"
                      :key="index"
                    >
                      <div
                        style="
                          font-size: 16px;
                          width: 100%;
                          padding-right: 5px;
                          overflow: hidden;
                          text-overflow: ellipsis;
                        "
                      >
                        {{ key }}：{{ filterTimeStep(key, item) }}
                      </div>
                    </div>
                  </div>
                  <div v-else>暂无数据</div>
                </div>
              </div>
            </template>
          </el-table-column>

          <!-- end -->
          <el-table-column type="index" label="序号" width="50px">
            <template slot-scope="scope">
              <div>
                <span v-text="getIndex(scope.$index)"></span>
              </div>
            </template>
          </el-table-column>
          <el-table-column
            prop="logTime"
            label="时间"
            :show-overflow-tooltip="true"
          />
          <el-table-column
            prop="userId"
            label="用户ID"
            width="300"
            :show-overflow-tooltip="true"
          />
          <el-table-column
            prop="eventDisplayName"
            :show-overflow-tooltip="true"
            label="事件显示名"
          >
            <template slot-scope="{ row }">
              {{ row.eventDisplayName }}
            </template>
          </el-table-column>
          <el-table-column
            prop="eventName"
            :show-overflow-tooltip="true"
            label="事件英文名"
          >
            <template slot-scope="{ row }">
              {{ row.eventName }}
            </template>
          </el-table-column>
          <el-table-column
            prop="eventProp"
            label="事件属性"
            :show-overflow-tooltip="true"
            width="400"
          >
            <template slot-scope="{ row }">
              {{ showProp(row.eventProp) ? "--" : row.eventProp }}
            </template>
          </el-table-column>

          <el-table-column
            prop="userProp"
            :show-overflow-tooltip="true"
            label="用户属性"
          >
            <template slot-scope="{ row }">
              {{ showProp(row.userProp) ? "--" : row.userProp }}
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
  </div>
</template>

<script>
import analysisBar from "../components/analysisBar.vue";
import { copyObj } from "@/utils/copy";
import { getLogByEventSessionIdApi } from "@/api/trackingapi/visitor";
import {
  getEventListApi,
  getLogEventlListApi,
} from "@/api/sysmanage/eventAnalysis";
export default {
  components: {
    analysisBar,
  },
  data() {
    return {
      filterBarParams: {},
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
      pageNum: 1,
      pageSize: 20,
      total: 0,
      logTableList: [],
      DialogVisible: false,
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
      this.pageNum = 1;
      this.protoTypeApiEvent();
    },
  },
  methods: {
    filterTimeStep(key, item) {
      if (key == "lastloginTime" || key == "registerTime") {
        return this.$options.filters.formatDateHMS(item);
      } else {
        return item;
      }
    },
    showProp(val) {
      if (Object.keys(val).length == 0) {
        return true;
      }
      return false;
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
    setFilterBarParams(val) {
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
    handleUpdate(val) {},
    handleDelete(val) {},
    getIndex($index) {
      return (this.pageNum - 1) * this.pageSize + $index + 1;
    },
    tableHeaderColor({ row, column, rowIndex, columnIndex }) {
      if (columnIndex === 3) {
        return "text-align:left";
      } else {
        return "text-align:center";
      }
    },
    protoTypeApiEvent() {
      this.loadingRefresh = true;
      let params = {
        pageNum: this.pageNum,
        pageSize: this.pageSize,
        startTime: this.commonParams.startTime,
        endTime: this.commonParams.endTime,
        projectName: this.commonParams.projectName,
        propertyValue: "",
        eventName: this.commonParams.name,
        sortName: this.current.sortName,
        sortOrder: this.current.sortOrder,
      };
      getLogEventlListApi(params)
        .then((res) => {
          if (res.code == 200) {
            this.loadingRefresh = false;
            this.logTableList = res.data.rows;
            this.total = res.data.total;
            this.logTableList.map((item) => {
              if (item.eventProp) {
                // item.newprops = this.parsedObject(item.eventProp);
                item.newprops = item.eventProp;
              }
            });
          }
        })
        .catch(() => {
          this.loadingRefresh = false;
        });
    },
    parsedObject(props) {
      const parsedObject = JSON.parse(props, (key, value) => {
        // 如果值是字符串，并且看起来像数组字符串，则解析为数组
        if (
          typeof value === "string" &&
          value.startsWith("[") &&
          value.endsWith("]")
        ) {
          return JSON.parse(value);
        }
        // 否则返回原始值
        return value;
      });
      return parsedObject;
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
  .el-dialog {
    border-radius: 6px;
  }
  .el-dialog__body {
    padding: 30px 50px;
  }
  .el-dialog__title {
    font-size: 15px;
    font-weight: 600;
    line-height: 25px;
    color: #4d4d4d;
  }
  .el-form-item__label {
    font-size: 15px;
    font-weight: 500;
    color: #4d4d4d;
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
