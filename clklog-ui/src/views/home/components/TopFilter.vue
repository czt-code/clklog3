<template>
  <div class="TopFilter">
    <div class="radio-com public_border_color">
      <span class="radio-com-label">时间：</span>
      <el-radio-group v-model="timeType" class="radio-com-el">
        <el-radio label="day">今日</el-radio>
        <el-radio label="week">本周</el-radio>
        <el-radio label="month">本月</el-radio>
      </el-radio-group>
    </div>

    <div
      class="radio-com public_border_color"
      v-if="allChaneList.length > 0"
      style="max-width: 1000px; overflow-x: auto; overflow-y: hidden"
    >
      <span class="radio-com-label">渠道：</span>
      <el-radio-group class="radio-com-el" v-model="channelValue">
        <el-radio
          v-for="item in allChaneList"
          :label="item.id"
          :key="item.id"
          >{{ item.displayName }}</el-radio
        >
      </el-radio-group>
    </div>
    <!-- <el-button
        icon="el-icon-refresh-right"
        class="zc_btn zc_refreshApi"
        v-loading="loadingApi"
        element-loading-spinner="el-icon-loading"
        element-loading-background="#fff"
        @click="refreshApiList"
        >刷新</el-button
      > -->
    <div class="tabBarBtn">
      <el-button
        icon="el-icon-refresh-right"
        class="zc_btn refresh"
        v-loading="loadingApi"
        element-loading-spinner="el-icon-loading"
        element-loading-background="#fff"
        @click="refreshApiList"
        >刷新</el-button
      >
      <el-button
        icon="el-icon-refresh"
        @click="resetApiList"
        class="zc_btn_default reset"
        >重置</el-button
      >
    </div>
  </div>
</template>

<script>
import { formatDate } from "@/utils/format";
export default {
  name: "TopFilter",
  data() {
    return {
      timeType: "day",
      channelValue: "",
      weekEnd: "",
      weekStart: "",
      loadingApi: false,
    };
  },
  computed: {
    allChaneList() {
      return this.$store.getters.channelList;
    },
    channel() {
      return [this.channelValue];
    },
    startTime() {
      switch (this.timeType) {
        case "day":
          return formatDate(new Date());
        case "week":
          this.getWeek();
          return this.weekStart;
        case "month":
          let monthStart = new Date();
          monthStart.setDate(1);
          monthStart = this.formData(monthStart);
          return monthStart;
        case "year":
          let today = formatDate(new Date());
          let yearData = this.getToYear(today.slice(0, 4)).split("/");
          return yearData[0];
      }
    },
    endTime() {
      switch (this.timeType) {
        case "day":
          return formatDate(new Date());
          break;
        case "week":
          this.getWeek();
          return this.weekEnd;
          break;
        case "month":
          let monthStart = new Date();
          monthStart.setDate(1);
          monthStart = this.formData(monthStart);
          let monthEnd = new Date(monthStart);
          monthEnd.setMonth(monthEnd.getMonth() + 1);
          monthEnd.setDate(0);
          monthEnd = this.formData(monthEnd);
          return monthEnd;
          break;
        case "year":
          let today = formatDate(new Date());
          let yearData = this.getToYear(today.slice(0, 4)).split("/");
          return yearData[1];
          break;
      }
    },
    implied() {
      const { startTime, endTime } = this;
      return { startTime, endTime };
    },
    filterParams() {
      const { timeType, channel } = this;
      return { timeType, channel };
    },
  },
  mounted() {
    this.setTopFilterParams(this.filterParams);
  },
  watch: {
    filterParams(val) {
      return this.setTopFilterParams(val);
    },
  },
  methods: {
    resetApiList() {
      this.timeType = "day";
      this.channelValue = "";
    },
    refreshApiList() {
      this.loadingApi = true;
      this.setTopFilterParams(this.filterParams);
      setTimeout(() => {
        this.loadingApi = false;
      }, 500);
    },
    getWeek() {
      let date = new Date();
      let day = date.getDate();
      let week = date.getDay();
      let month = date.getMonth();
      let year = date.getFullYear();
      this.weekStart = this.formData(new Date(year, month, day - week + 1));
      // this.weekEnd = this.formData(new Date(year, month, day - week + 7));
      this.weekEnd = this.formData(new Date(year, month, day));
    },
    setTopFilterParams(val) {
      let _val = Object.assign(val, this.implied);
      this.$emit("setTopFilterParams", _val);
      this.$emit("timeTypeCheck", this.timeType);
    },
    formData(val) {
      return (
        val.getFullYear() +
        "-" +
        (val.getMonth() + 1 < 10
          ? "0" + (val.getMonth() + 1)
          : val.getMonth() + 1) +
        "-" +
        (val.getDate() < 10 ? "0" + val.getDate() : val.getDate())
      );
    },
    getToYear(vars) {
      return vars + "-01-01/" + vars + "-12-31";
    },
  },
};
</script>

<style lang="scss" scoped>
@import "~@/styles/components/TopFilter.scss";
::v-deep {
  @import "~@/styles/components/custom-radio.scss";
}
</style>
