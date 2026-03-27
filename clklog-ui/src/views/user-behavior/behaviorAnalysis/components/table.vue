<template>
  <div>
    <div class="search_wrappy public-hoverItem">
      <div class="search_table">
        <span class="public-firstHead">用户列表</span>
        <div style="text-align: right">
          <el-input
            placeholder="请输入用户ID"
            v-model="searchId"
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

        <!-- 搜索词 -->
        <div class="setTable">
          <el-table
            border
            v-loading="loadingUserList"
            :data="userListData"
            :header-cell-style="{
              textAlign: 'center',
              background: '#f7fafe  ',
            }"
            class="public-radius"
            :cell-style="{ textAlign: 'center' }"
            style="width: 100%; margin-top: 12px; height: 98%"
            @sort-change="sortChange($event)"
          >
            <el-table-column
              :show-overflow-tooltip="true"
              style="cursor: pointer !important"
              label="用户ID"
              width="450"
              prop="userId"
            >
              <template slot-scope="scope">
                <div
                  style="
                    display: flex;
                    align-items: center;
                    justify-content: space-between;
                    cursor: pointer;
                  "
                >
                  <div
                    @click="handleCellClick(scope.row.userId)"
                    style="overflow: hidden; text-overflow: ellipsis"
                  >
                    {{ scope.row.userId }}
                  </div>
                  <div
                    v-if="scope.row.userId"
                    @click="copyRowId(scope.row.userId)"
                    class="el-icon-document-copy"
                    style="color: #2c7be5; margin-left: 5px"
                  ></div>
                </div>
              </template>
            </el-table-column>
            <el-table-column
              prop="visitorType"
              label="访客类型"
              sortable="custom"
            >
              <template slot-scope="scope">
                <div
                  @click="handleCellClick(scope.row.userId)"
                  style="
                    cursor: pointer;
                    overflow: hidden;
                    text-overflow: ellipsis;
                  "
                >
                  {{ scope.row.visitorType }}
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="pv" label="浏览量" sortable="custom">
              <template slot-scope="scope">
                <div
                  @click="handleCellClick(scope.row.userId)"
                  style="
                    cursor: pointer;
                    overflow: hidden;
                    text-overflow: ellipsis;
                  "
                >
                  {{ scope.row.pv }}
                </div>
              </template>
            </el-table-column>

            <el-table-column
              prop="visitCount"
              label="访问次数"
              sortable="custom"
            >
              <template slot-scope="scope">
                <div
                  @click="handleCellClick(scope.row.userId)"
                  style="
                    cursor: pointer;
                    overflow: hidden;
                    text-overflow: ellipsis;
                  "
                >
                  {{ scope.row.visitCount }}
                </div>
              </template>
            </el-table-column>

            <el-table-column
              prop="avgPv"
              label="平均访问页数"
              sortable="custom"
            >
              <template slot-scope="scope">
                <div
                  @click="handleCellClick(scope.row.userId)"
                  style="
                    cursor: pointer;
                    overflow: hidden;
                    text-overflow: ellipsis;
                  "
                >
                  {{ averageRulesEvent(scope.row.avgPv) }}
                </div>
              </template>
            </el-table-column>
            <el-table-column
              prop="visitTime"
              label="停留时长"
              sortable="custom"
            >
              <template slot-scope="scope">
                <div
                  @click="handleCellClick(scope.row.userId)"
                  style="
                    cursor: pointer;
                    overflow: hidden;
                    text-overflow: ellipsis;
                  "
                >
                  {{ scope.row.visitTime }}
                </div>
              </template>
            </el-table-column>

            <el-table-column
              prop="latestTime"
              label="上次访问时间"
              sortable="custom"
              width="200"
            >
              <template slot-scope="scope">
                <div
                  @click="handleCellClick(scope.row.userId)"
                  style="
                    cursor: pointer;
                    overflow: hidden;
                    text-overflow: ellipsis;
                  "
                >
                  {{ scope.row.latestTime }}
                </div>
              </template>
            </el-table-column>
            <el-table-column
              prop="pvRate"
              label="访问详情"
              width="130"
              :show-overflow-tooltip="false"
              align="center"
            >
              <template slot-scope="{ row }">
                <div
                  style="
                    display: flex;
                    justify-content: center;
                    cursor: pointer;
                  "
                  @click="handleCellClick(row.userId)"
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
      </div>
      <div class="block">
        <el-pagination
          next-text="下一页"
          :current-page.sync="current.page"
          :page-sizes="[10, 20, 30, 40]"
          :page-size="current.size"
          layout=" total,sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>

    <dialogs ref="child" />
  </div>
</template>

<script>
import dialogs from "@/layout/components/dialog/index";
import { averageRules } from "@/utils/percent";
import { formatTime } from "@/utils/format";
import { getVisitorListApi } from "@/api/trackingapi/visitor.js";
import { copyObj } from "@/utils/copy";
export default {
  components: {
    dialogs,
  },
  data() {
    return {
      loadingUserList: false,
      searchId: "",
      pointValue: ["访客数", "访问次数"],
      chart: null,
      emptyList: "",
      options: [
        {
          value: "浏览量",
          label: "浏览量",
        },
        {
          value: "访客数",
          label: "访客数",
        },
        {
          value: "访问次数",
          label: "访问次数",
        },
        {
          value: "IP数",
          label: "IP数",
        },
        {
          value: "跳出率",
          label: "跳出率",
        },
      ],
      xData: [],
      yData: [],
      myChartStyle: { float: "left", width: "100%", height: "400px" }, //图表样式
      pv: [],
      uv: [],
      visitCount: [],
      ipCount: [],
      bounceRate: [],
      time: [],
      headLege: [],
      pointValue: ["浏览量", "访客数", "IP数"],
      disabledSelect: [],
      seriesdata: [],
      userListData: [],
      current: {
        size: 20,
        page: 1,
        sortName: null,
        sortOrder: null,
      },
      total: 0,
      cologStyle: this.$store.state.settings.cologStyle,
      // 新增：用于存储从父组件传入的参数
      filterParams: null,
      userId: "",
    };
  },
  computed: {
    projectName() {
      return this.$store.getters.projectName;
    },
  },
  mounted() {
    this.initChartValue(); //是否初始开启三个禁用
  },
  beforeDestroy() {
    if (!this.chart) {
      return;
    }
    this.chart.dispose();
    this.chart = null;
  },
  methods: {
    copyRowId(id) {
      const textarea = document.createElement("textarea");
      textarea.value = id;
      document.body.appendChild(textarea);
      textarea.select();
      document.execCommand("copy");
      document.body.removeChild(textarea);
      this.$message.success("复制成功！");
    },
    handleClick() {
      this.userId = this.searchId;
      this.current.page = 1;
      this.getVisitorList();
    },
    averageRulesEvent(num) {
      return averageRules(num);
    },
    sortChange(e) {
      if (e.order && e.order == "ascending") {
        // 升序
        this.current.sortName = e.prop;
        this.current.sortOrder = "asc";
      } else if (e.order && e.order == "descending") {
        // 降序
        this.current.sortName = e.prop;
        this.current.sortOrder = "desc";
      } else {
        this.current.sortName = null;
        this.current.sortOrder = null;
      }
      this.getVisitorList();
    },
    initCurrentPage() {
      this.current.page = 1;
    },

    // 通过ref调用的方法，用于从父组件接收参数并触发接口更新
    updateVisitorList(params) {
      if (params) {
        this.filterParams = copyObj(params.filterParams);
        this.userId = this.searchId;
      }
      this.getVisitorList();
    },

    // 接口调用方法
    async getVisitorList() {
      this.loadingUserList = true;
      // 构建请求参数
      const requestParams = copyObj(this.filterParams || {});
      requestParams.projectName = this.projectName;
      requestParams.userId = this.userId;
      requestParams.pageNum = this.current.page;
      requestParams.pageSize = this.current.size;
      requestParams.sortName = this.current.sortName;
      requestParams.sortOrder = this.current.sortOrder || "desc"; // 默认降序

      try {
        // 发送请求并处理响应
        const res = await getVisitorListApi(requestParams);
        this.loadingUserList = false;
        if (res.code === 200) {
          this.handleVisitorListData(res.data);
        } else {
          this.$message.error(res.msg || "获取访客列表失败");
        }
      } catch (error) {
        this.loadingUserList = false;
        console.error("获取访客列表出错:", error);
        this.$message.error("获取访客列表时发生错误");
      }
    },

    // 处理返回的数据
    handleVisitorListData(val) {
      this.userListData = val.rows;
      val.rows.map((item) => {
        if (item.visitTime || item.visitTime == 0) {
          item.visitTime = formatTime(Math.floor(item.visitTime));
        }
      });
      this.total = val.total;
    },
    handleCellClick(val) {
      this.$refs.child.callMethod(val, "个人画像");
    },

    initChartValue() {
      let result = [];
      for (let i = 0; i < this.options.length; i++) {
        result.push(this.options[i].label);
        if (this.pointValue.length > 2) {
          this.disabledSelect = result.filter((item) => {
            return this.pointValue.indexOf(item) == -1;
          });
        } else {
          this.disabledSelect = [];
        }
      }
    },

    handleSizeChange(val) {
      this.current.page = 1;
      this.current.size = val;
      this.getVisitorList();
    },
    handleCurrentChange(val) {
      this.current.page = val;
      this.getVisitorList();
    },
  },
};
</script>
<style lang="scss" scoped>
@import "~@/styles/components/custom-select.scss";

::v-deep {
  @import "~@/styles/components/el-pagination.scss";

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
.el-icon-search {
  cursor: pointer;
}
.trafficHead {
  font-size: 16px;
  font-weight: 600;
  color: #4d4d4d;
  padding: 0px 30px 20px;
}

img {
  width: 11.44px;
  height: 11.44px;
  margin-left: 12px;
  cursor: pointer;
}

.trendHead {
  display: flex;
  align-items: center;
  font-size: 14px;
  font-weight: 500;
  line-height: 33px;
  color: #4d4d4d;

  .iconFlag {
    position: absolute;
    right: 13px;
    top: 19px;
    color: #acaaaa;
    font-size: 16px;
    cursor: pointer;
  }
}

.chartsIcon {
  margin: 20px;
  // width: calc(100% -20px);
  min-height: 300px;
  display: flex;
  justify-content: space-between;

  .chartLeft {
    border-radius: 6px;
    background-color: #fff;
    padding: 15px;
    width: 100%;
    min-height: 400px;

    .point {
      padding-right: 10px;
    }
  }
}

// table表格
.search_wrappy {
  border-radius: 6px;
  position: relative;
  margin: 20px;
  background-color: #fff;
  min-height: 530px;
  padding: 22px;
}

.search_table {
  height: 100%;
  // padding: 18px 22px;
}
</style>
