<template>
  <div>
    <FilterBar ByArea @setFilterBarParams="setFilterBarParams"></FilterBar>
    <div class="Overview public-hoverItem">
      <div class="public-firstHead">流量概览</div>
      <div class="bid-list-page">
        <originView
          v-loading="loadingRefresh"
          ref="originView"
          byVisitedPage
          isUpdateDuration
        ></originView>
      </div>
    </div>
    <visitedAnalysis
      v-loading="loadingSecond"
      ref="visitedAnalysis"
    ></visitedAnalysis>
  </div>
</template>
  
  <script>
import { getVisitUriTotalApi } from "@/api/trackingapi/visituri";
import { FilterBar } from "@/layout/components";
import originView from "@/components/origin-view";
import visitedAnalysis from "./components/visited-page-analysis.vue";
import { copyObj } from "@/utils/copy";
export default {
  components: {
    FilterBar,
    visitedAnalysis,
    originView,
  },
  data() {
    return {
      loadingRefresh: false,
      loadingSecond: false,
      filterBarParams: {},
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
    commonParams(newval) {
      this.getVisitUriTotal();
      this.$refs.visitedAnalysis.current.pageNum = 1;
      // table表格
      this.$refs.visitedAnalysis.initTableList(newval);
    },
  },
  methods: {
    getVisitUriTotal() {
      this.loadingRefresh = true;
      getVisitUriTotalApi(this.commonParams)
        .then((res) => {
          this.loadingRefresh = false;
          if (res.code == 200) {
            this.$refs.originView.originEvent(res.data);
          }
        })
        .catch(() => {
          this.loadingRefresh = false;
        });
    },
    setFilterBarParams(val) {
      this.filterBarParams = copyObj(val);
    },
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

