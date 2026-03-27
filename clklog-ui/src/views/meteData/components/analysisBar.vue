<template>
  <div>
    <div class="documentation-container">
      <div class="headerFilter">
        <!-- 第一行 -->
        <div class="tabBar">
          <div style="display: flex; align-items: center; white-space: nowrap">
            <div class="check_item public_border_color" style="height: 30">
              <span>时间:</span>
              <!-- 多选事件对比 -->
              <!-- <el-checkbox-group
                v-model="dateList"
                class="checkBoxStyle"
                @change="handleChange"
              >
                <el-checkbox label="day">今日</el-checkbox>
                <el-checkbox label="previous">昨日</el-checkbox>
                <el-checkbox label="week">过去7天</el-checkbox>
                <el-checkbox label="month">过去30天</el-checkbox>
                <el-checkbox label="all">总计</el-checkbox>
              </el-checkbox-group> -->

              <!-- 单选事件 -->
              <el-radio-group
                v-model="dateList"
                class="checkBoxStyle"
                @change="handleChange"
              >
                <el-radio label="day">今日</el-radio>
                <el-radio label="previous">昨日</el-radio>
                <el-radio label="week">过去7天</el-radio>
                <el-radio label="month">过去30天</el-radio>
                <el-checkbox label="all">总计</el-checkbox>
              </el-radio-group>
            </div>
            <!-- 日期1 -->
            <!-- <div style="height: 30px; line-height: 30px; margin-left: 20px">
              自定义时间
            </div> -->
            <el-date-picker
              class="timnePickCSS"
              style="margin-left: 20px; width: 250px; height: 30px"
              v-model="currentTime"
              ref="tiemPick"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              value-format="yyyy-MM-dd"
              :picker-options="pickerBeginOption"
              @change="checkDateEvnet"
            >
            </el-date-picker>
            <div style="margin-left: 20px; line-height: 30px">
              <el-checkbox v-model="checked" @change="checkTimeSlot">{{
                checkLabel
              }}</el-checkbox>
            </div>

            <!-- refresh -->
            <div
              :style="
                device == 'desktop'
                  ? 'position: fixed; right: 50px'
                  : 'position:relative;margin-left:50px;margin-right:30px'
              "
            >
              <el-button class="custom_button">重新加载</el-button>
            </div>
          </div>

          <!-- 第二行 -->
          <div style="display: flex; margin-left: 20px; margin-top: 12px">
            <div class="warry_select">
              <div class="title">分组:</div>
              <el-select
                v-model="status"
                class="single_select"
                placeholder="请选择状态"
              >
                <el-option
                  v-for="item in statuList"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                >
                </el-option>
              </el-select>
            </div>
            <el-input
              class="custom_input"
              style="width: 250px; border-radius: 4px; height: 30px"
              placeholder="请输入事件名称、事件标识符搜索"
              v-model="eventValue"
              clearable
            >
              <i slot="prefix" class="el-input__icon el-icon-search"></i>
            </el-input>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { mapState } from "vuex";
export default {
  props: {
    ByEventGrop: {
      type: Boolean,
      default: false,
    },
    ByReceive: {
      type: Boolean,
      default: false,
    },
    ByGrop: {
      type: Boolean,
      default: false,
    },
    ByTag: {
      type: Boolean,
      default: false,
    },
  },

  data() {
    return {
      pickerBeginOption: {
        disabledDate(date) {
          const today = new Date();
          return date.getTime() > today.getTime();
        },
        shortcuts: [
          {
            text: "近一周",
            onClick(picker) {
              const end = new Date();
              const start = new Date();
              start.setTime(start.getTime() - 3600 * 1000 * 24 * 7);
              picker.$emit("pick", [start, end]);
            },
          },
          {
            text: "近一个月",
            onClick(picker) {
              const end = new Date();
              const start = new Date();
              start.setTime(start.getTime() - 3600 * 1000 * 24 * 30);
              picker.$emit("pick", [start, end]);
            },
          },
          {
            text: "近三个月",
            onClick(picker) {
              const end = new Date();
              const start = new Date();
              start.setTime(start.getTime() - 3600 * 1000 * 24 * 90);
              picker.$emit("pick", [start, end]);
            },
          },
          {
            text: "近六个月",
            onClick(picker) {
              const end = new Date();
              const start = new Date();
              start.setTime(start.getTime() - 3600 * 1000 * 24 * 180);
              picker.$emit("pick", [start, end]);
            },
          },
          {
            text: "近一年",
            onClick(picker) {
              const end = new Date();
              const start = new Date();
              start.setTime(start.getTime() - 3600 * 1000 * 24 * 365);
              picker.$emit("pick", [start, end]);
            },
          },
        ],
      },
      checked: false,
      contrastFlag: false,
      checkLabel: "对比时间段",
      contrastValue: "", //对比时间
      // dateList: ["day", "week"],
      dateList: "day",
      statuList: [
        {
          value: "",
          label: "全部",
        },
      ],
      currentTime: "",
      status: "",
      eventValue: "",
    };
  },
  computed: {
    defaultParams() {
      const { startTime, endTime } = this;
      return {
        startTime,
        endTime,
      };
    },
    commonParams() {
      let obj = {};
      obj = Object.assign(obj, this.defaultParams);
      return obj;
    },
  },
  watch: {
    commonParams: {
      deep: false,
      immediate: false,
      handler(newVal, oldVal) {
        if (JSON.stringify(newVal) !== JSON.stringify(oldVal)) {
          this.$nextTick(() => {
            if (this.ByActive) {
              newVal.timeType = this.activeValue;
            }
            this.setTopFilterParams(newVal);
            this.commonData = newVal;
          });
        }
      },
    },
  },
  methods: {
    setTopFilterParams(val) {
      this.$emit("setFilterBarParams", val);
    },
    handleChange(val) {
    },
    checkDateEvnet(val) {},
    checkTimeSlot(val) {
      switch (val) {
        case true:
          this.checkLabel = "对比";
          this.contrastValue = "";
          break;
        case false:
          this.checkLabel = "对比时间段";
          this.contrastValue = "";
          this.dateFlag = null;
          break;
      }
      this.contrastFlag = val;
    },
  },
  computed: {
    ...mapState({
      device: (state) => (state.app.device ? state.app.device : "desktop"),
    }),
  },
};
</script>

<style lang="scss" scoped>
@import "~@/styles/components/TopFilter.scss";
::v-deep {
  .el-radio-button--mini .el-radio-button__inner {
    padding: 9px 15px;
  }
  .el-checkbox__input.is-checked + .el-checkbox__label {
    color: #4d4d4d;
  }
  .el-checkbox__label {
    font-size: 13px;
  }
  @import "~@/styles/components/custom-radio.scss";

  // 日历样式start
  .el-range-editor--medium .el-range-input {
    font-size: 13px;
  }
  .el-date-editor .el-range__icon {
    font-size: 13px;
    line-height: 24px;
  }
  .el-range-editor--medium .el-range-separator {
    font-size: 13px;
    line-height: 24px;
  }
}

::v-deep {
  .custom_input {
    .el-input__inner {
      font-size: 11px;
    }
  }

  .custom_input .el-input--medium .el-input__inner {
    width: 250px !important;
  }
  .el-button--medium {
    padding: 0 20px;
  }
  .el-input--medium .el-input__inner {
    height: 30px;
    line-height: 30px;
  }

  .el-input--medium .el-input__icon {
    line-height: 30px;
  }
  .el-input__inner {
    font-size: 13px;
  }
  .single_select .el-input__inner {
    border-radius: 0px;
    border-top-width: 0px;
    border-left-width: 0px;
    border-right-width: 0px;
    border-bottom-width: 1px;
    border-bottom: 1px solid #acb2ba;
    background-color: transparent;
    font-size: 12px;
    height: 30px;
    line-height: 30px;
    border-bottom-width: 0;
    padding-left: 10px;
    width: 100px;
  }
}
.custom_button {
  height: 30px;
  color: #fff;
  font-size: 13px;
  background-color: #2c7be5;
}
.headerFilter {
  min-height: 105px;
  color: #194580;
  font-size: 13px;
  background: #fff;
  box-sizing: border-box;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: nowrap !important;
  overflow-x: auto;
  .tabBar {
    min-height: 105px;
    position: fixed;
    z-index: 999;
    background: #fff;
    display: flex;
    flex-direction: column;
    flex-wrap: nowrap !important;
    justify-content: center;
    overflow-x: auto;
    overflow-y: hidden;
    padding: 0 20px;
    width: 100%;
  }

  .check_item {
    background-color: #ffffff;
    margin-left: 20px;
    height: 30px;
    border-radius: 4px;
    display: flex;
    align-items: center;
    span {
      font-size: 13px;
      font-weight: 400;
      line-height: 13px;
      color: #4d4d4d;
      padding: 0 10px;
    }
    .checkBoxStyle {
      padding-right: 10px;
    }
  }
  .singleItem {
    display: flex;
    margin-right: 30px;
  }
  .setTitle {
    height: 30px;
    line-height: 30px;
  }
  .custom_select {
    width: 100px;
    margin-left: 10px;
    height: 30px;
    line-height: 30px;
  }
  .warry_select {
    display: flex;
    border: 1px solid #d5dfed;
    border-radius: 4px;
    align-items: center;
    height: 30px;
    margin-right: 20px;
    .title {
      font-size: 12px;
      color: #4d4d4d;
      padding-left: 6px;
      white-space: nowrap;
    }
  }
}
</style>
