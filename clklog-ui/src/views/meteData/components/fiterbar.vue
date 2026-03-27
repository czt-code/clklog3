<template>
  <div>
    <div class="documentation-container">
      <div class="headerFilter">
        <div class="tabBar">
          <!-- <div class="warry_select" v-if="ByEventGrop">
            <div class="title">事件分组:</div>
            <el-select
              v-model="isAccept"
              class="single_select"
              placeholder="请选择状态"
            >
              <el-option
                v-for="item in isAcceptList"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              >
              </el-option>
            </el-select>
          </div> -->
          <div class="warry_select" v-if="ByGrop || ByEventGrop">
            <div class="title">{{ groupTitle }}:</div>
            <el-select
              v-model="groupName"
              class="single_select"
              placeholder="请选择状态"
            >
              <el-option
                v-for="item in groupList"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              >
              </el-option>
            </el-select>
          </div>

          <div class="warry_select" v-if="ByReceive">
            <div class="title">是否接收:</div>
            <el-select
              v-model="isAccept"
              class="single_select"
              placeholder="请选择状态"
            >
              <el-option
                v-for="item in isAcceptList"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              >
              </el-option>
            </el-select>
          </div>

          <div class="warry_select">
            <div class="title">显示状态:</div>
            <el-select
              v-model="display"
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
          <div class="warry_select" v-if="ByDataType">
            <div class="title">数据类型:</div>
            <el-select
              v-model="dataType"
              class="single_select"
              placeholder="请选择状态"
            >
              <el-option
                v-for="item in dataTypeList"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              >
              </el-option>
            </el-select>
          </div>
          <div class="warry_select">
            <div class="title">是否预置:</div>
            <el-select
              v-model="isPreset"
              class="single_select"
              placeholder="请选择状态"
            >
              <el-option
                v-for="item in isPresetList"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              >
              </el-option>
            </el-select>
          </div>
          <div class="warry_select" v-if="ByCommon">
            <div class="title">是否公共:</div>
            <el-select
              v-model="commonOnly"
              class="single_select"
              placeholder="请选择状态"
            >
              <el-option
                v-for="item in isCommonList"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              >
              </el-option>
            </el-select>
          </div>

          <div class="warry_select" v-if="ByPlatform">
            <div class="title">应埋点平台:</div>
            <el-select
              v-model="channel"
              class="single_select platform_select"
              collapse-tags
              style="width: 100px"
              placeholder="请选择状态"
              @change="channelEvent"
            >
              <el-option
                v-for="item in channelList"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              >
              </el-option>
            </el-select>
          </div>
          <!-- <div class="warry_select" v-if="ByTag || ByEventTag">
            <div class="title">标签</div>
            <el-select
              v-model="tag"
              class="single_select"
              placeholder="请选择状态"
            >
              <el-option
                v-for="item in tagList"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              >
              </el-option>
            </el-select>
          </div> -->

          <el-input
            v-if="BySearchWord"
            class="custom_input"
            style="width: 250px; border-radius: 4px; height: 30px"
            placeholder="请输入事件名称、事件标识符搜索"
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
          <div
            :style="
              device == 'desktop'
                ? 'position: fixed; right: 0'
                : 'position:relative;margin-left:100px;'
            "
          ></div>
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
</template>

<script>
const channelArray = [
  {
    value: "",
    label: "全部",
  },
  {
    value: "IOS",
    label: "IOS",
  },
  {
    value: "ANDROID",
    label: "Android",
  },
  {
    value: "WEB",
    label: "Web",
  },
  {
    value: "MINI_APP",
    label: "小程序",
  },
  {
    value: "SERVER",
    label: "服务端",
  },
  {
    value: "OTHER",
    label: "Other",
  },
];
import { mapState } from "vuex";
import {
  getGroupNameListApi,
  getTagListApi,
} from "@/api/sysmanage/manageAttribute";
import {
  getTagListEventApi,
  getGroupNameListEventApi,
} from "@/api/sysmanage/manageEvent";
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
    ByEventTag: {
      type: Boolean,
      default: false,
    },
    ByDataType: {
      type: Boolean,
      default: false,
    },
    BySearchWord: {
      type: Boolean,
      default: false,
    },
    ByPlatform: {
      type: Boolean,
      default: false,
    },
    ByCommon: {
      type: Boolean,
      default: false,
    },
  },
  data() {
    return {
      loadingApi: false,
      all: {
        label: "全部",
        value: "",
      },
      isAccept: "",
      channel: "",
      isPreset: "",
      commonOnly: "", //是否共用
      display: "",
      name: "",
      searchWord: "",
      groupName: "",
      dataType: "",

      isAcceptList: [
        {
          value: "",
          label: "全部",
        },
        {
          value: true,
          label: "是",
        },
        {
          value: false,
          label: "否",
        },
      ],

      channelList: channelArray,
      groupTitle: "属性分组",

      statuList: [
        {
          value: "",
          label: "全部",
        },
        {
          value: true,
          label: "显示",
        },
        {
          value: false,
          label: "隐藏",
        },
      ],

      isCommonList: [
        {
          value: "",
          label: "全部",
        },
        {
          value: true,
          label: "是",
        },
      ],
      isPresetList: [
        {
          value: "",
          label: "全部",
        },
        {
          value: true,
          label: "是",
        },
        {
          value: false,
          label: "否",
        },
      ],

      groupList: [],

      tagList: [],
      tag: "",
      dataTypeList: [
        {
          value: "",
          label: "全部",
        },
        {
          value: "STRING",
          label: "文本",
        },
        {
          value: "NUMBER",
          label: "数值",
        },
        {
          value: "DATETIME",
          label: "时间",
        },
        {
          value: "BOOL",
          label: "是非",
        },
        {
          value: "LIST",
          label: "LIST",
        },
      ],
    };
  },
  mounted() {
    this.getPageList();
    if (this.ByGrop) {
      this.groupTitle = "属性分组";
    } else {
      this.groupTitle = "事件分组";
    }
  },
  computed: {
    ...mapState({
      device: (state) => (state.app.device ? state.app.device : "desktop"),
    }),
    projectName() {
      return this.$store.getters.projectName;
    },
    defaultParams() {
      const { display, isPreset, commonOnly } = this;
      return {
        display,
        isPreset,
        commonOnly,
      };
    },
    commonParams() {
      let obj = {};
      obj = Object.assign(obj, this.defaultParams);
      const { groupName, dataType, tag, name, channel, isAccept } = this;
      if (this.ByGrop || this.ByEventGrop) {
        obj = Object.assign(obj, { groupName });
      }
      if (this.ByDataType) {
        obj = Object.assign(obj, { dataType });
      }
      if (this.ByTag || this.ByEventTag) {
        obj = Object.assign(obj, { tag });
      }
      if (this.BySearchWord) {
        obj = Object.assign(obj, { name });
      }
      if (this.ByPlatform) {
        obj = Object.assign(obj, { channel });
      }
      if (this.ByReceive) {
        obj = Object.assign(obj, { isAccept });
      }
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
            this.setTopFilterParams(newVal, [this.groupList, this.tagList]);
          });
        }
      },
    },
  },
  methods: {
    resetApiList() {
      this.isAccept = "";
      this.channel = "";
      this.isPreset = "";
      this.commonOnly = ""; //是否共用
      this.display = "";
      this.name = "";
      this.searchWord = "";
      this.groupName = "";
      this.dataType = "";
    },
    async refreshApiList() {
      if (this.name != this.searchWord) {
        return (this.name = this.searchWord);
      }
      this.name = this.searchWord;
      // return
      this.loadingApi = true;

      this.setTopFilterParams(this.commonData, [this.groupList, this.tagList]);
      setTimeout(() => {
        this.loadingApi = false;
      }, 500);
    },
    channelEvent() {},
    searchEvent() {
      this.name = this.searchWord;
    },
    setTopFilterParams(val) {
      this.$emit("setFilterBarParams", val, [this.groupList, this.tagList]);
    },
    getPageList() {
      let params = {
        projectName: this.projectName,
      };
      if (this.ByEventGrop) {
        getGroupNameListEventApi(params).then((res) => {
          if (res.code == 200) {
            this.groupList = res.data.filter((item) => {
              if (typeof item === "string") {
                return item.trim() !== "";
              }
              return true;
            });
            this.groupList = this.groupList.map((item) => {
              return { ["label"]: item, ["value"]: item };
            });
            this.groupList.unshift(this.all);
          }
          this.getTagList();
        });
      } else if (this.ByGrop) {
        getGroupNameListApi(params).then((res) => {
          if (res.code == 200) {
            this.groupList = res.data.filter((item) => {
              if (typeof item === "string") {
                return item.trim() !== "";
              }
              return true;
            });
            // this.groupList = Array.from(new Set(this.groupList))
            this.groupList = this.groupList.map((item) => {
              return { ["label"]: item, ["value"]: item };
            });
            this.groupList.unshift(this.all);
          }
          this.getTagList();
        });
      }
    },
    getTagList() {
      let params = {
        projectName: this.projectName,
      };
      this.setTopFilterParams(this.commonParams);
      // if (this.ByEventTag) {
      //   getTagListEventApi(params).then((res) => {
      //     if (res.code == 200) {
      //       this.tagList = res.data.filter((item) => {
      //         if (typeof item === "string") {
      //           return item.trim() !== "";
      //         }
      //         return true;
      //       });
      //       this.tagList = this.tagList.map((item) => {
      //         return { ["label"]: item, ["value"]: item };
      //       });
      //       this.tagList.unshift(this.all);
      //     }
      //     this.setTopFilterParams(this.commonParams);
      //   });
      // } else if (this.ByTag) {
      //   getTagListApi(params).then((res) => {
      //     if (res.code == 200) {
      //       this.tagList = res.data.filter((item) => {
      //         if (typeof item === "string") {
      //           return item.trim() !== "";
      //         }
      //         return true;
      //       });
      //       this.tagList = this.tagList.map((item) => {
      //         return { ["label"]: item, ["value"]: item };
      //       });
      //       this.tagList.unshift(this.all);
      //     }
      //     this.setTopFilterParams(this.commonParams);
      //   });
      // }
    },
  },
};
</script>

<style lang="scss" scoped>
@import "~@/styles/components/TopFilter.scss";

::v-deep {
  .el-select .el-tag {
    margin: 0 !important;
    margin-left: 2px !important;
  }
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
    cursor: pointer;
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
.headerFilter {
  height: 60px;
  color: #194580;
  font-size: 13px;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: nowrap !important;
  overflow-x: auto;
  .tabBar {
    padding: 0 20px;
    background: #fff;
    position: fixed;
    z-index: 999;
    height: 60px;
    background: #fff;
    display: flex;
    align-items: center;
    flex-wrap: nowrap !important;
    overflow-x: auto;
    overflow-y: hidden;
    width: 100%;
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
    min-height: 30px;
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
