<template>
  <div>
    <FilterBar
      :ByDownLoad="false"
      ByArea
      @setFilterBarParams="setFilterBarParams"
    ></FilterBar>
    <!-- <div class="Overview public-hoverItem">
        <div class="public-firstHead">流量概览</div>
        <div class="bid-list-page">
          <originView ref="originView" byVisitedPage></originView>
        </div>
      </div> -->
    <portalpage @currentPage="currentPage" ref="portalpage"></portalpage>
  </div>
</template>
  
  <script>
import {
  getVisitUriTotalApi,
} from "@/api/trackingapi/visituri";
import { FilterBar } from "@/layout/components";
import originView from "@/components/origin-view";
import portalpage from "./components/portalpage-analysis.vue";
import { copyObj } from "@/utils/copy";
export default {
  components: {
    FilterBar,
    portalpage,
    originView,
  },
  data() {
    return {
      filterBarParams: {},
      originData: null,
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
      this.$refs.portalpage.pageNum = 1;
      this.getVisitUriPathTreeTotal();
    },
  },
  methods: {
    getVisitUriPathTreeTotal() {
      this.$refs.portalpage.portalpageEvent(this.commonParams);
    },
    getVisitUriTotal() {
      getVisitUriTotalApi(this.commonParams).then((res) => {
        if (res.code == 200) {
          this.$refs.originView.originEvent(res.data);
        }
      });
    },
    setFilterBarParams(val) {
      this.filterBarParams = copyObj(val);
    },
    currentPage(val) {},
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
  
<style lang="scss" scoped>
</style>