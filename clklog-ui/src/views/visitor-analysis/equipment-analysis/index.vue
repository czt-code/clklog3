<template>
  <div>
    <FilterBar ByArea @setFilterBarParams="setFilterBarParams"></FilterBar>
    <div class="userLoyalty public-hoverItem">
      <el-tabs @tab-click="handleClick" v-model="activeTab">
        <el-tab-pane label="网络设备类型" name="网络设备类型">
          <NetWorkType v-loading="loadingRefresh" ref="equipmentTable" @currentPage="currentPage"></NetWorkType>
        </el-tab-pane>
        <el-tab-pane label="操作系统" name="操作系统">
          <operaSystem ref="operaSystem"></operaSystem>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script>
import { FilterBar } from "@/layout/components";
import { getDeviceDetailApi } from "@/api/trackingapi/device";
import NetWorkType from "./components/netWorkType";
import operaSystem from "./components/operaSystem";
import { copyObj } from "@/utils/copy";
export default {
  components: {
    FilterBar,
    NetWorkType,
    operaSystem,
  },
  created() {
    this.$router.push({ path: "equipment", query: { deviceOption: 0 } });
  },
  data() {
    return {
      loadingRefresh: false,
      activeTab: "网络设备类型",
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
    commonParams(val) {
      this.pageNum = 1;
      console.log("监听了变化操作");

      // 根据当前激活的标签页重置对应组件的分页器到第1页
      if (this.activeTab === "网络设备类型" && this.$refs.equipmentTable) {
        this.$refs.equipmentTable.currentPage = 1;
        this.$refs.equipmentTable.initCurrentPage();
      }

      if (this.activeTab === "操作系统" && this.$refs.operaSystem) {
        this.$refs.operaSystem.currentPage = 1;
        this.$refs.operaSystem.initCurrentPage();
      }

      this.callAPiEvent(this.activeTab);
    },
  },
  methods: {
    handleClick(val) {
      this.$refs.equipmentTable.currentPage = 1;
      this.$router.push({
        path: "equipment",
        query: { deviceOption: val.index },
      });
      this.$bus.$emit("clearListEvent", "");
      this.callAPiEvent(val.label);
    },
    callAPiEvent(val) {
      switch (val) {
        case "网络设备类型":
          this.getDeviceDetail();
          break;
        case "操作系统":
          this.$refs.operaSystem.operaSystemEvent(this.commonParams);
          break;
      }
    },
    setFilterBarParams(val) {
      this.filterBarParams = copyObj(val);
    },
    getDeviceDetail(val) {
      this.pageNum = 1;
      let newvalue = copyObj(this.commonParams);
      this.loadingRefresh = true;
      if (val) {
        // 分页事件
        newvalue.pageNum = val.page;
        newvalue.pageSize = val.size;
        this.pageNum = val.page;
        this.pageSize = val.size;
        newvalue.sortName = val.sortName;
        newvalue.sortOrder = val.sortOrder;
        this.sortName = val.sortName;
        this.sortOrder = val.sortOrder;

        // if (newvalue.province.length > 0) {
        //   newvalue.country = ["中国"];
        // } else {
        //   newvalue.country = [];
        // }
        getDeviceDetailApi(newvalue)
          .then((res) => {
            if (res.code == 200) {
              this.loadingRefresh = false;
              this.$refs.equipmentTable.PagingEvent(res.data);
            }
          })
          .catch(() => {
            this.loadingRefresh = false;
          });
      } else {
        newvalue.sortName = this.sortName;
        newvalue.sortOrder = this.sortOrder;
        newvalue.pageNum = this.pageNum;
        newvalue.pageSize = this.pageSize;
        // if (newvalue.province.length > 0) {
        //   newvalue.country = ["中国"];
        // } else {
        //   newvalue.country = [];
        // }
        getDeviceDetailApi(newvalue)
          .then((res) => {
            if (res.code == 200) {
              this.loadingRefresh = false;
              this.$refs.equipmentTable.equipmentTableEvent(
                res.data,
                this.commonParams,
                newvalue.pageNum
              );
            }
          })
          .catch(() => {
            this.loadingRefresh = false;
          });
      }
    },
    currentPage(val) {
      this.getDeviceDetail(val);
    },
  },
};
</script>

<style lang="scss" scoped>
::v-deep {
  .el-tabs__header {
    background-color: #f9fafd;
    margin: 0 0;
    border-radius: 6px 6px 0 0;
  }

  .el-tabs__item.is-active {
    background-color: #fff;
    border-radius: 6px 0 0 0;
  }

  .el-tabs__nav-wrap::after {
    background-color: #fff;
  }

  .el-tabs__item {
    padding: 0 0;
    width: 130px;
    height: 65px;
    line-height: 65px;
    text-align: center;
    font-size: 15px;
    font-weight: bold;
    color: #4d4d4d;
  }
}

.userLoyalty {
  min-height: 1109px;
  margin: 20px;
  background: #fff;
  border-radius: 6px !important;
}
</style>
