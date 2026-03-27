<template>
  <div>
    <div class="documentation-container">
      <div class="headerFilter">
        <!-- 第一行 -->
        <div class="tabBar">
          <div style="display: flex">
            <div class="warry_select">
              <div class="title">书签类型:</div>
              <el-select
                v-model="catetory"
                class="single_select"
                placeholder="请选择状态"
                style="width: 150px"
              >
                <el-option
                  v-for="item in booktypeList"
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
              placeholder="请输入书签名称"
              v-model="searchWord"
              @keyup.enter.native="searchEvent()"
              clearable
            >
              <i
                slot="prefix"
                @click="searchEvent"
                class="el-input__icon el-icon-search"
              ></i>
            </el-input>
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
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  data() {
    return {
      loadingApi: false,
      commonData: "",
      searchWord: "",
      catetory: "",
      name: "",
      booktypeList: [
        {
          value: "",
          label: "全部",
        },
        {
          value: "事件分析",
          label: "事件分析",
        },
        {
          value: "漏斗分析",
          label: "漏斗分析",
        },
      ],
    };
  },
  mounted() {
    this.setTopFilterParams(this.commonParams);
  },
  computed: {
    projectName() {
      return this.$store.getters.projectName;
    },
    defaultParams() {
      const { catetory, name } = this;
      return {
        catetory,
        name,
      };
    },
    commonParams() {
      const {} = this;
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
          this.commonData = newVal;
          this.$nextTick(() => {
            this.setTopFilterParams(newVal);
          });
        }
      },
    },
  },
  methods: {
    resetApiList() {
      this.searchWord = "";
      this.catetory = "";
      this.name = "";
    },
    refreshApiList() {
      // this.loadingApi = true;
      if (this.name != this.searchWord) {
        this.name = this.searchWord;
        return (this.loadingApi = false);
      }
      if (!this.commonData) {
        this.commonData = this.commonParams;
      }
      this.setTopFilterParams(this.commonData);
      this.loadingApi = false;
    },
    setTopFilterParams(val) {
      this.$emit("setFilterBarParams", val);
    },
    searchEvent() {
      this.name = this.searchWord;
    },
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
  min-height: 60px;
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
    min-height: 60px;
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
    border: 1px solid #dde8f4;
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
