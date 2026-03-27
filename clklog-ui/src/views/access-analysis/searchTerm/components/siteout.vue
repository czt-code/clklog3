<template>
  <div v-loading="loadingRefresh">
    <div class="search_wrappy public-table-block public-hoverItem">
      <span class="public-firstHead">站外搜索词分析</span>
      <flowPoint
        ref="flowPoint"
        bySite
        @flowPoint="flowPoint"
        style="margin-top: 20px"
      ></flowPoint>
      <div
        style="
          display: flex;
          justify-content: flex-end;
          margin: 20px 0;
          height: 30px;
        "
      >
        <el-input
          placeholder="请输入搜索词"
          v-model="current.searchword"
          style="width: 250px"
          @keyup.enter.native="handleClick()"
        >
          <i
            slot="suffix"
            class="el-input__icon el-icon-search"
            @click="handleClick()"
          ></i>
        </el-input>
      </div>
      <div class="public-Table-minHeight">
        <el-table
          class="public-radius"
          :data="searchTableList"
          :header-cell-style="{ background: '#f7fafe ' }"
          :cell-style="{ 'text-align': 'center' }"
          border
          @sort-change="sortChange($event)"
          style="width: 100%; margin-top: 12px"
        >
          <el-table-column label="序号" type="index" width="80" align="center">
            <template slot-scope="scope">
              <span v-text="getIndex(scope.$index)"> </span>
            </template>
          </el-table-column>

          <el-table-column
            prop="searchword"
            align="center"
            :show-overflow-tooltip="true"
            label="搜索词"
            width="250"
          >
          </el-table-column>
          <el-table-column
            prop="pv"
            v-if="pv"
            align="center"
            label="搜索次数"
            sortable="custom"
          >
          </el-table-column>
          <el-table-column
            v-if="pvRate"
            align="center"
            label="搜索次数占比"
            sortable="custom"
            prop="pvRate"
          >
            <template slot-scope="{ row }">
              {{ row.pvRate | percenTable }}</template
            >
          </el-table-column>
          <el-table-column
            align="center"
            prop="visitCount"
            label="访问次数"
            sortable="custom"
            v-if="visitCount"
          >
          </el-table-column>
          <el-table-column
            align="center"
            prop="visitCountRate"
            label="访问次数占比"
            sortable="custom"
            v-if="visitCountRate"
          >
            <template slot-scope="scope">
              {{ scope.row.visitCountRate | percenTable }}
            </template>
          </el-table-column>
          <el-table-column
            align="center"
            prop="uv"
            label="访客数"
            sortable="custom"
            v-if="uv"
          >
          </el-table-column>
          <el-table-column
            align="center"
            prop="newUv"
            label="新访客数"
            sortable="custom"
            v-if="newUv"
          >
          </el-table-column>
          <el-table-column
            align="center"
            prop="ipCount"
            label="IP数"
            sortable="custom"
            v-if="ipCount"
          >
          </el-table-column>
          <el-table-column
            align="center"
            prop="ipCountRate"
            label="IP数占比"
            sortable="custom"
            v-if="ipCountRate"
          >
            <template slot-scope="scope">
              {{ scope.row.ipCountRate | percenTable }}
            </template>
          </el-table-column>
          <el-table-column
            prop="bounceRate"
            align="center"
            label="跳出率"
            sortable="custom"
            v-if="bounceRate"
          >
            <template slot-scope="scope">
              {{ scope.row.bounceRate | percenTable }}
            </template>
          </el-table-column>
          <el-table-column
            align="center"
            prop="avgVisitTime"
            label="平均访问时长"
            sortable="custom"
            v-if="avgVisitTime"
          >
            <template slot-scope="{ row }">
              {{ row.avgVisitTime | formatTime }}
            </template>
          </el-table-column>
          <el-table-column
            align="center"
            prop="avgPv"
            label="平均访问页数"
            sortable="custom"
            v-if="avgPv"
          >
            <template slot-scope="scope">
              {{ scope.row.avgPv | averageRulesTable }}
            </template>
          </el-table-column>
        </el-table>
      </div>
      <div class="block">
        <el-pagination
          :pager-count="5"
          prev-text
          next-text="下一页"
          :current-page="current.pageNum"
          :page-sizes="[10, 20, 30, 40]"
          :page-size="current.pageSize"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>
    <!-- </div> -->
  </div>
</template>

<script>
// 移除未使用的导入
import { getSearchWordDetailApi } from "@/api/trackingapi/searchword";
import flowPoint from "@/components/flowPoint/index";
import { copyObj } from "@/utils/copy";
export default {
  components: {
    flowPoint,
  },
  data() {
    return {
      commonParams: {},
      loadingRefresh: false,
      searchTableList: [],
      total: 0,
      current: {
        pageSize: 10,
        pageNum: 1,
        sortName: null,
        sortOrder: null,
        searchword: "",
      },
      pv: false,
      pvRate: false,
      visitCount: false,
      visitCountRate: false,
      uv: false,
      newUv: false,
      ipCount: false,
      ipCountRate: false,

      bounceRate: false,
      avgVisitTime: false,
      avgPv: false,
    };
  },
  created() {},
  methods: {
    initTableList(row) {
      this.commonParams = copyObj(row);
      this.loadingRefresh = true;
      const params = Object.assign(this.current, row);
      getSearchWordDetailApi(params)
        .then((res) => {
          this.loadingRefresh = false;
          if (res.code == 200) {
            this.searchTableList = res.data.rows;
            this.total = res.data.total;
          }
        })
        .catch(() => {
          this.loadingRefresh = false;
        });
    },
    handleClick() {
      this.current.pageNum = 1;
      this.initTableList(this.commonParams);
    },
    getIndex($index) {
      return (this.current.pageNum - 1) * this.current.pageSize + $index + 1;
    },
    sortChange(e) {
      if (e.order && e.order === "ascending") {
        this.current.sortName = e.prop;
        this.current.sortOrder = "asc";
      } else if (e.order && e.order === "descending") {
        this.current.sortName = e.prop;
        this.current.sortOrder = "desc";
      } else {
        this.current.sortName = null;
        this.current.sortOrder = null;
      }
      this.initTableList(this.commonParams);
    },
    flowPoint(val) {
      if (val.length > 0) {
        // 定义字段映射关系
        const fieldMapping = {
          pv: 'pv',
          pvRate: 'pvRate',
          visitCount: 'visitCount',
          visitCountRate: 'visitCountRate',
          newUv: 'newUv',
          uv: 'uv',
          ipCount: 'ipCount',
          ipCountRate: 'ipCountRate',
          avgPv: 'avgPv',
          avgVisitTime: 'avgVisitTime',
          bounceRate: 'bounceRate'
        };

        // 批量设置字段值
        Object.keys(fieldMapping).forEach(key => {
          this[fieldMapping[key]] = val.includes(key);
        });
      }
    },
    // 统一的分页更新方法
    updatePagination(pageNum, pageSize = null) {
      this.current.pageNum = pageNum;
      if (pageSize !== null) {
        this.current.pageSize = pageSize;
      }
      this.initTableList(this.commonParams);
    },
    handleSizeChange(val) {
      this.updatePagination(1, val);
    },
    handleCurrentChange(val) {
      this.updatePagination(val);
    },
  },
};
</script>
<style lang="scss" scoped>
::v-deep {
  @import "~@/styles/components/el-pagination.scss";
  .el-input--medium .el-input__inner {
    height: 30px;
    line-height: 30px;
  }
  .el-icon-search {
    cursor: pointer;
  }
}
.search_wrappy {
  position: relative;
}
.setTable {
  min-height: 410px;
}
</style>
