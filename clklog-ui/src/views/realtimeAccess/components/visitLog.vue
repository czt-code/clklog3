<template>
  <div class="visitLog public-hoverItem block-main" v-loading="tableLoading">
    <div class="block-head">
      <div class="block-title" style="cursor: auto">
        实时访问
        <div class="innerFont">(近6小时)</div>
      </div>
      <div class="block-head-icon"></div>
    </div>
    <div style="width: 100%; min-height: 400px">
      <el-table
        style="width: 100%; min-height: 400px"
        :data="tableData"
        class="public-radius"
        :header-cell-style="{
          textAlign: 'center',
          background: '#f7fafe ',
        }"
        :cell-style="tableHeaderColor"
        border
      >
        <el-table-column type="index" label="序号" width="50px">
          <template slot-scope="scope">
            <div
              style="cursor: pointer"
              @click="handleCellClick(scope.row.distinctId)"
            >
              <span v-text="getIndex(scope.$index)"></span>
            </div>
          </template>
        </el-table-column>
        <el-table-column
          prop="province"
          min-width="28%"
          :show-overflow-tooltip="true"
          label="访问信息"
        >
          <template slot-scope="{ row }">
            <div
              style="cursor: pointer"
              @click="handleCellClick(row.distinctId)"
            >
              {{ row.logTime }}
              <!-- <div style="margin-top: 12px; display: flex">
                IP:{{ row.clientIp[0] || "--" }}
                <div style="margin-left: 12px">
                  {{ row.clientIp[1] }}
                </div>
              </div> -->
              <!-- 多条数据处理事件 -->
              <div
                style="margin-top: 12px"
                v-for="(item, index) in row.clientIp"
                :key="index"
              >
                <div style="display: flex">
                  IP:{{ item.ip || "--" }}
                  {{ item.city }}
                </div>
              </div>

              <div style="margin-top: 12px">{{ row.referrerHost }}</div>
            </div>
          </template>
        </el-table-column>
        <el-table-column
          prop="manufacturer"
          label="访问设备"
          min-width="25%"
          :show-overflow-tooltip="true"
        >
          <template slot-scope="{ row }">
            <div
              style="cursor: pointer"
              @click="handleCellClick(row.distinctId)"
            >
              {{ row.manufacturer || "--" }}
            </div>
          </template>
        </el-table-column>
        <el-table-column
          prop="uriCount"
          label="访问页面"
          width="300"
          align="center"
        >
          <template slot-scope="{ row }">
            <div
              style="cursor: pointer"
              @click="handleCellClick(row.distinctId)"
            >
              <div
                style="
                  display: flex;
                  justify-content: flex-start;
                  flex-wrap: wrap;
                "
              >
                <div
                  v-for="(item, index) in (row.uriCount || 1) > 40
                    ? 40
                    : row.uriCount"
                  :key="index"
                >
                  <i
                    class="el-icon-tickets"
                    style="padding: 2px 1px 2px 4px; color: #2c7be5"
                  ></i>
                </div>
                <div v-if="row.uriCount > 40">...</div>
              </div>
              <div
                style="margin: 5px 0 0 5px; font-size: 12px; text-align: left"
              >
                共{{ row.uriCount }}页
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column
          prop="latestReferrer"
          label="访问来源"
          :show-overflow-tooltip="true"
          min-width="20%"
        >
          <template slot-scope="{ row }">
            <div
              style="cursor: pointer"
              @click="handleCellClick(row.distinctId)"
            >
              {{ row.latestReferrer || "--" }}
            </div>
          </template>
        </el-table-column>
        <el-table-column
          prop="pvRate"
          label="访问详情"
          min-width="23%"
          :show-overflow-tooltip="false"
          align="center"
        >
          <template slot-scope="{ row }">
            <div
              style="display: flex; justify-content: center; cursor: pointer"
              @click="handleCellClick(row.distinctId)"
            >
              <i
                class="el-icon-view"
                style="margin-right: 8px; color: #2c7be5"
              ></i>
              查看
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>
    <div class="block">
      <el-pagination
        next-text="下一页"
        :current-page.sync="currentPage"
        :page-sizes="[10, 20, 30, 40]"
        :page-size.sync="pageSize"
        layout=" total,sizes, prev, pager, next, jumper"
        :total="total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
    <dialogs ref="child" />
  </div>
</template>

<script>
import {
  getLogAnalysisListApi,
  getLogByEventSessionIdApi,
} from "@/api/trackingapi/visitor";
import { copyObj } from "@/utils/copy";
import dialogs from "@/layout/components/dialog/index";

export default {
  components: {
    dialogs,
  },
  data() {
    return {
      total: 0,
      pageSize: 40,
      pageNum: 1,
      currentPage: 1,
      tableData: [],
      commonParams: [],
      tableLoading: false,
    };
  },
  methods: {
    getIndex($index) {
      return (this.currentPage - 1) * this.pageSize + $index + 1;
    },
    handleCellClick(val) {
      this.$refs.child.callMethod(val);
    },
    visitLogEvent(params, flag) {
      if (flag) {
        this.pageNum = 1;
        this.currentPage = 1;
      }
      this.commonParams = copyObj(params);
      this.commonParams.pageSize = this.pageSize;
      this.commonParams.pageNum = this.pageNum;
      this.commonParams.previousHour = 6;
      this.tableLoading = true;
      getLogByEventSessionIdApi(this.commonParams)
        .then((res) => {
          if (res.code == 200) {
            this.tableLoading = false;
            this.tableData = res.data.rows;
            this.tableData.map((item) => {
              const stringWithoutBrackets = item.clientIp.slice(1, -1);
              const arrayAfterSplit = stringWithoutBrackets.split(",");
              const finalArray = arrayAfterSplit.map((item) => item.trim());
              const outputArray = [];
              for (let i = 0; i < finalArray.length; i += 2) {
                const ip = finalArray[i];
                const city = finalArray[i + 1];
                outputArray.push({ ip, city });
              }
              item.clientIp = outputArray;
            });

            this.total = res.data.total;
          }
        })
        .catch(() => {
          this.tableLoading = false;
        });
    },
    handleSizeChange(val) {
      this.pageSize = val;
      this.currentPage = 1;
      this.visitLogEvent(this.commonParams);
    },
    handleCurrentChange(val) {
      this.pageNum = val;
      this.visitLogEvent(this.commonParams);
    },
    tableHeaderColor({ row, column, rowIndex, columnIndex }) {
      if (columnIndex === 1) {
        return "text-align:left";
      } else {
        return "text-align:center";
      }
    },
  },
};
</script>

<style lang="scss" scoped>
::v-deep {
  @import "~@/styles/components/el-pagination.scss";
}
.visitLog {
  min-height: 585px;
  background-color: #fff;
  border-radius: 6px;
}
.innerFont {
  font-size: 13px;
  font-weight: 400;
  color: #4d4d4d;
  margin-left: 8px;
}
</style>
