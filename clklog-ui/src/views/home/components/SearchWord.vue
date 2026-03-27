<template>
  <div
    v-loading="loadingRefresh"
    class="SearchWord block-main public-hoverItem"
  >
    <div
      class="block-head"
      @click="$router.push('/access/searchTerm/siteonSearch')"
    >
      <!-- <div class="block-title">Top10搜索词</div> -->
      <div class="block-title">Top10站内搜索词</div>
      <div class="block-head-icon">
        <img src="@/assets/images/icon.png" alt="" width="10px" />
      </div>
    </div>
    <div class="block-index-form">
      <el-table
        class="public-radius"
        :data="searchWordList"
        :cell-style="tableHeaderColor"
        style="width: 100%"
      >
        <el-table-column
          prop="word"
          label="搜索词"
          style="text-align: center"
          align="left"
          :show-overflow-tooltip="true"
        >
          <template slot-scope="scope">
            {{ scope.row.searchword }}
          </template>
        </el-table-column>
        <el-table-column
          prop="pv"
          label="搜索次数"
          align="center"
        />
        <el-table-column label="搜索次数占比"  align="center">
          <template slot-scope="scope">
            {{ percentageFun(scope.row.pvRate) }}
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script>
import {
  getSearchWordApi,
  getInternalSearchWordDetailApi,
} from "@/api/trackingapi/searchword";
import { copyObj } from "@/utils/copy";
import { percentage } from "@/utils/percent";
export default {
  name: "SearchWord",
  props: {
    commonParams: {},
  },
  data() {
    return {
      loadingRefresh: false,
      searchWordList: [],
    };
  },
  computed: {
    params() {
      return Object.assign({}, this.commonParams);
    },
  },
  watch: {},
  methods: {
    tableHeaderColor({ row, column, rowIndex, columnIndex }) {
      if (columnIndex === 0) {
        return "text-align:left";
      } else {
        return "text-align:center";
      }
    },
    headerStyle(row, column, rowIndex, columnIndex) {
      if (columnIndex === 0) {
        return "text-align:left";
      } else {
        return "text-align:center";
      }
    },
    // 关键词搜索
    getSearchWord() {
      this.loadingRefresh = true;
      let onSiteParams = copyObj(this.params);
      onSiteParams.pageSize = 10;
      onSiteParams.pageNum = 1;
      getInternalSearchWordDetailApi(onSiteParams)
        .then((res) => {
          if (res.code == 200) {
            this.loadingRefresh = false;
            this.searchWordList = res.data.rows;
          }
        })
        .catch(() => {
          this.loadingRefresh = false;
        });
    },
    percentageFun(val) {
      return percentage(val);
    },
  },
};
</script>

<style lang="scss" scoped></style>
