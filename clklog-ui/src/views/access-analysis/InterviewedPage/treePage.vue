<template>
  <div>
    <FilterBar :ByDownLoad="false" ByArea @setFilterBarParams="setFilterBarParams"></FilterBar>
    <div class="Overview public-hoverItem">
      <div class="public-firstHead">流量概览</div>
      <div class="bid-list-page">
        <originView v-loading="loadingRefresh" ref="originView" byVisitedPage isUpdateDuration></originView>
      </div>
    </div>
    <treePage v-loading="loadingSecond" @currentPage="currentPage" ref="treePage"></treePage>
  </div>
</template>

<script>
import {
  getVisitUriDetailApi,
  getVisitUriTotalApi,
  getVisitUriPathTreeTotalApi,
} from "@/api/trackingapi/visituri";
import { FilterBar } from "@/layout/components";
import originView from "@/components/origin-view";
import treePage from "./components/treepage-analysis.vue";
import { copyObj } from "@/utils/copy";
export default {
  components: {
    FilterBar,
    treePage,
    originView,
  },
  data() {
    return {
      loadingRefresh: false,
      loadingSecond: false,
      filterBarParams: {},
      originData: null,
      pageNum: 1,
      pageSize: 10,
      sortName: null,
      sortOrder: null,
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
    commonParams() {
      this.getVisitUriTotal();
      this.getVisitUriPathTreeTotal();
    },
  },
  methods: {
    // 树状结构
    getVisitUriPathTreeTotal() {
      this.loadingSecond = true;
      getVisitUriPathTreeTotalApi(this.commonParams)
        .then((res) => {
          if (res.code == 200) {
            this.loadingSecond = false;
            this.$refs.treePage.treeListEvent(res.data, this.commonParams);
          } else {
            this.loadingSecond = false;
          }
        })
        .catch(() => {
          this.loadingSecond = false;
        });
    },
    getVisitUriTotal() {
      this.loadingRefresh = true;
      getVisitUriTotalApi(this.commonParams)
        .then((res) => {
          if (res.code == 200) {
            this.loadingRefresh = false;
            this.$refs.originView.originEvent(res.data);
          } else {
            this.loadingRefresh = false;
          }
        })
        .catch(() => {
          this.loadingRefresh = false;
        });
    },
    setFilterBarParams(val) {
      this.filterBarParams = copyObj(val);
    },
    currentPage(val) { },
  },
};
</script>

<style lang="scss" scoped>
.Overview {
  margin: 20px;
  min-height: 118px;
  background-color: #fff;

  img {
    width: 11.44px;
    height: 11.44px;
    margin-left: 12px;
    cursor: pointer;
  }

  .trafficHead {
    font-size: 16px;
    font-weight: 600;
    line-height: 16px;
    color: #4d4d4d;
    padding: 15px 30px 15px;
    padding-left: 0;
  }

  .bid-list-page {
    width: clas(100% -20px);
    display: flex;
    flex-direction: column;
  }
}
</style>