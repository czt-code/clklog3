<template>
  <div>
    <FilterBar @setFilterBarParams="setFilterBarParams" ByArea />
    <div v-loading="loadingRefresh" class="public-block">
      <searchAnalysis ref="searchAnalysis"></searchAnalysis>
    </div>
  </div>
</template>

<script>
import { FilterBar } from "@/layout/components";
import searchAnalysis from "./components/siteout.vue";
import { copyObj } from "@/utils/copy";
export default {
  components: {
    FilterBar,
    searchAnalysis,
  },
  data() {
    return {
      loadingRefresh: false,
      filterBarParams: "",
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
      this.$refs.searchAnalysis.updatePagination(1);
      this.$refs.searchAnalysis.initTableList(newval);
    },
  },
  methods: {
    setFilterBarParams(val) {
      this.filterBarParams = copyObj(val);
    },
  },
};
</script>

<style lang="scss" scoped></style>
