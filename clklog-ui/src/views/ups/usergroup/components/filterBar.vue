<template>
  <div>
    <div
      class="headerFilter"
      :style="byTagRules ? 'min-height: 60px' : ' min-height: 60px;'"
    >
      <div
        class="tabBar"
        :style="byTagRules ? 'min-height: 60px' : ' min-height: 60px;'"
      >
        <div v-if="byTagRules" class="tagRules">
          <div class="title">分群信息与规则</div>
          <el-button class="zc_btn_default" @click="returnTagList"
            >返回分群列表</el-button
          >
        </div>
        <!-- 表格列表查询条件-->
        <div v-else>
          <div class="first_line" style="padding: 0 20px; display: flex">
            <div class="warry_select">
              <div class="title">更新方式:</div>
              <el-select
                v-model="updateType"
                class="single_select"
                placeholder="请选择状态"
                style="width: 150px"
              >
                <el-option
                  v-for="item in updateTypeList"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                >
                </el-option>
              </el-select>
            </div>
            <div class="warry_select">
              <div class="title">分群状态:</div>
              <el-select
                v-model="status"
                class="single_select"
                placeholder="请选择状态"
                style="width: 150px"
              >
                <el-option
                  v-for="item in tagStatusList"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                >
                </el-option>
              </el-select>
            </div>
            <div style="display: flex; align-items: center; margin-right: 20px">
              <div class="title">最新版本计算时间:</div>
              <el-date-picker
                @change="handlePicker"
                v-model="startMatchTime"
                align="right"
                type="date"
                style="width: 200px; margin-left: 10px"
                placeholder="选择日期"
                :picker-options="pickerOptions"
                value-format="yyyy-MM-dd"
              >
              </el-date-picker>
            </div>

            <div class="warry_select">
              <div class="title">创建方式:</div>
              <el-select
                v-model="createType"
                class="single_select"
                placeholder="请选择创建方式"
                style="width: 150px"
              >
                <el-option
                  v-for="item in createMethod"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                >
                </el-option>
              </el-select>
            </div>
            <el-input
              style="width: 230px"
              v-model="search"
              placeholder="请输入分群名称、分群标识搜索"
            ></el-input>
          </div>
        </div>
        <div style="position: absolute; right: 0; top: 15px">
          <div
            v-if="routePath != 'create' && routePath != 'creator'"
            style="display: flex"
          >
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
import { dataTypeList } from "@/utils/options";
import { handleTree } from "@/utils/index";
import { getListCategory } from "@/api/upsapi/categorymanage";
import { datePickerDay } from "@/utils/format";
import moment from "moment";
export default {
  props: {
    byTagRules: {
      type: Boolean,
    },
  },
  computed: {
    dataTypeList() {
      return dataTypeList;
    },
    projectName() {
      return this.$store.getters.projectName;
    },
    defaultParams() {
      const {
        updateType,
        status,
        startMatchTime,
        endMatchTime,
        createType,
        search,
      } = this;
      return {
        updateType,
        status,
        startMatchTime,
        endMatchTime,
        createType,
        search,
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
      handler(newVal, oldVal) {
        this.$nextTick(() => {
          this.$emit("setTopFilterParams", newVal);
        });
      },
    },
    projectName: {
      handler(newVal, oldVal) {
        this.getList(newVal);
      },
    },
  },
  data() {
    return {
      loadingApi: false,
      routePath: this.$route.name,
      pickerOptions: datePickerDay(),
      tagType: "", //分群分类
      tagTree: [],
      type: "",
      valueType: "", //数据类型
      updateType: "", //更新方式
      status: "",
      startMatchTime: "",
      endMatchTime: "",
      createType: "",
      search: "",

      booktypeList: [
        {
          value: "",
          label: "全部",
        },
        {
          value: "用户属性",
          label: "用户属性",
        },
      ],
      tagStatusList: [
        {
          value: "",
          label: "全部",
        },
        {
          value: "启用",
          label: "启用",
        },
        {
          value: "暂停",
          label: "暂停",
        },
      ],
      updateTypeList: [
        {
          value: "",
          label: "全部",
        },
        {
          value: "例行",
          label: "例行",
        },
        {
          value: "手动",
          label: "手动",
        },
      ],
      createMethod: [
        {
          value: "",
          label: "全部",
        },
        {
          value: "自定义规则",
          label: "规则创建",
        },
        {
          value: "导入创建",
          label: "导入创建",
        },
      ],
      dateTimeList: [
        {
          value: "",
          label: "全部",
        },
      ],
    };
  },
  mounted() {
    // 初次调用列表接口
    this.$emit("setTopFilterParams", this.commonParams);
    this.getList(this.projectName);
  },
  methods: {
    handlePicker(val) {
      // this.endMatchTime = moment().format("YYYY-MM-DD");
      if (!val) return (this.endMatchTime = "");
      this.endMatchTime = moment().format("YYYY-MM-DD");
    },
    resetApiList() {
      this.tagType = null; //标签分类
      this.categoryId = "";
      this.valueType = ""; //数据类型
      this.updateType = ""; //更新方式
      this.status = "";
      this.endMatchTime = "";
      this.startMatchTime = "";
      this.createType = "";
      this.search = "";
    },
    refreshApiList() {
      this.loadingApi = true;
      this.$emit("setTopFilterParams", this.commonParams);
      setTimeout(() => {
        this.loadingApi = false;
      }, 500);
    },
    handleCascader(val) {
      this.type = val;
    },
    generateRandomKey() {
      let randomNumber = "";
      randomNumber = this.$options.filters.createUniqueString();
      return randomNumber;
    },
    getList(code) {
      getListCategory({ projectName: code }).then((response) => {
        if (response.data) {
          this.tagTree = handleTree(response.data, "id", "parent");
          this.$emit("returnTagsPagess", this.tagTree);
        }
      });
    },
    rulesDialogEvent() {
      this.$refs.rulesDialog.openEvent();
    },
    returnTagList() {
      this.$nextTick(() => {
        this.$confirm("离开将丢失已编辑的内容，是否离开？", "确认离开?", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          cancelButtonClass: "custom-cancel-button",
          type: "warning",
        }).then(() => {
          this.$router.push({
            name: "userGroup",
          });
        });
      });
    },
  },
};
</script>

<style lang="scss" scoped>
::v-deep {
  .el-cascader--medium {
    line-height: 30px;
    margin-right: 20px;
  }
  .el-cascader .el-input {
    width: 150px;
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
  font-size: 13px;
  box-sizing: border-box;
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: nowrap !important;
  overflow-x: auto;

  .tabBar {
    background: #fff;
    // width: calc(100% - 210px);
    width: 100%;
    position: fixed;
    z-index: 1000;
    display: flex;
    flex-direction: column;
    flex-wrap: nowrap !important;
    justify-content: center;
    overflow-x: auto;
    overflow-y: hidden;
    .tagRules {
      display: flex;
      justify-content: space-between;
      position: relative;
      .title {
        margin-left: 50px;
        font-size: 16px;
        font-weight: 600;
        line-height: 30px;
      }
      .zc_btn_default {
        position: fixed;
        right: 40px;
        height: 30px;
        font-size: 13px;
        .el-button--medium {
          padding: 10px;
        }
      }
    }
  }
  // 过滤条件
  .title {
    font-size: 12px;
    color: #4d4d4d;
    padding-left: 6px;
    white-space: nowrap;
  }
  .warry_select {
    display: flex;
    width: 160px;
    border: 1px solid #dde8f4;
    border-radius: 4px;
    align-items: center;
    height: 30px;
    margin-right: 20px;
  }
}
</style>
