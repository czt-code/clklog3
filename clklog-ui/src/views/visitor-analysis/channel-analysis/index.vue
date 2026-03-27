<template>
  <div>
    <FilterBar
      ByArea
      byChnnel
      @setFilterBarParams="setFilterBarParams"
    ></FilterBar>
    <channelTable ref="channelTable" @currentPage="currentPage"></channelTable>
  </div>
</template>

<script>
import { FilterBar } from "@/layout/components";
import { getChannelDetailApi } from "@/api/trackingapi/channel";
import channelTable from "./components/channelTable";
import { copyObj } from "@/utils/copy";
export default {
  components: {
    FilterBar,
    channelTable,
  },
  data() {
    return {
      filterBarParams: {},
      originData: null,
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
    commonParams() {
      this.getChannelDetail();
    },
  },
  methods: {
    getChannelDetail() {
      this.$refs.channelTable.refreshEvent(true);
      let params = copyObj(this.commonParams);
      // if (params.province.length > 0) {
      //   params.country = ["中国"];
      // } else {
      //   params.country = [];
      // }
      getChannelDetailApi(params)
        .then((res) => {
          if (res.code == 200) {
            this.loadingRefresh = false;
            this.$refs.channelTable.getChannelList(res.data);
            this.$refs.channelTable.refreshEvent(false);
          }
        })
        .catch(() => {
          this.loadingRefresh = false;
          this.$refs.channelTable.refreshEvent(false);
        });
    },
    setFilterBarParams(val) {
      this.filterBarParams = copyObj(val);
    },
    currentPage() {
      this.getChannelDetail();
    },
  },
};
</script>

<style lang="scss" scoped></style>
