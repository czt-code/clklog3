<template>
  <div>
    <div
      class="headerFilter"
      :style="byTagRules ? 'min-height: 45px' : ' min-height: 100px;'"
    >
      <div
        class="tabBar"
        :style="byTagRules ? 'min-height: 45px' : ' min-height: 100px;'"
      >
        <div v-if="byTagRules" class="tagRules">
          <div class="title">标签信息与规则</div>
          <el-button class="zc_btn_default" @click="returnTagList"
            >返回标签列表</el-button
          >
        </div>
        <div v-else>
          <div
            class="first_line"
            style="padding: 0 20px; display: flex; position: relative"
          >
            <div class="title" style="line-height: 30px; margin-right: 10px">
              标签分类:
            </div>
            <Treeselect
              style="
                font-size: 13px;
                margin-right: 25px;
                color: #606266;
                font-weight: 400px;
                z-index: 99999;
              "
              :disable-branch-nodes="true"
              :always-open="false"
              placeholder="请选择"
              :options="tagTree"
              v-model="tagType"
              :normalizer="normalizer"
              @select="handleCascader"
              @input="handleClear"
            />
            <div class="warry_select">
              <div class="title">数据类型:</div>
              <el-select
                v-model="valueType"
                class="single_select"
                placeholder="请选择状态"
                style="width: 150px"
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
              <div class="title">标签状态:</div>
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
          </div>
          <div class="second_line" style="margin: 10px 0 0 20px; display: flex">
            <el-input
              style="width: 230px"
              v-model="search"
              placeholder="请输入标签名称、标签标识搜索"
            ></el-input>
            <div style="display: flex; align-items: center; margin-left: 20px">
              <div class="title">最新版本计算时间:</div>
              <el-date-picker
                v-model="startMatchTime"
                @change="handlePicker"
                align="right"
                type="date"
                style="width: 200px; margin-left: 10px"
                placeholder="选择日期"
                :picker-options="pickerOptions"
                value-format="yyyy-MM-dd"
              >
              </el-date-picker>
            </div>
          </div>
        </div>
        <div style="position: absolute; right: 0; top: 15px">
          <div v-if="routePath != 'create'" style="display: flex">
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
import Treeselect from "@riophae/vue-treeselect";
import "@riophae/vue-treeselect/dist/vue-treeselect.css";
import { dataTypeList } from "@/utils/options";
import { datePickerDay } from "@/utils/format";
import { latestVersionCountTime } from "@/utils/modelOptions/custom";
import { handleTree } from "@/utils/index";
import { getListCategory } from "@/api/upsapi/categorymanage";
import moment from "moment";
export default {
  components: {
    Treeselect,
  },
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
        categoryId,
        valueType,
        updateType,
        status,
        startMatchTime,
        endMatchTime,
        createType,
        search,
      } = this;
      return {
        categoryId,
        valueType,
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
    dateTimeList() {
      return latestVersionCountTime(true);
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
      routePath: this.$route.name,
      loadingApi: false,
      pickerOptions: datePickerDay(),
      tagType: null, //标签分类
      tagTree: [],
      categoryId: "",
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
          value: "自定义标签值",
          label: "自定义标签值",
        },
        {
          value: "基础指标值",
          label: "基础指标值",
        },
        {
          value: "首次末次特征",
          label: "首次末次特征",
        },
        {
          value: "事件偏好属性",
          label: "事件偏好属性",
        },
        {
          value: "行为分布结果",
          label: "行为分布结果",
        },
        {
          value: "SQL计算结果",
          label: "SQL计算结果",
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
    handlePicker(val){
      if (!val) return (this.endMatchTime = "");
      this.endMatchTime = moment().format("YYYY-MM-DD");
    },
    refreshApiList() {
      this.loadingApi = true;
      this.$emit("setTopFilterParams", this.commonParams);
      setTimeout(() => {
        this.loadingApi = false;
      }, 500);
    },
    resetApiList() {
      this.tagType = null; //标签分类
      this.categoryId = "";
      this.valueType = ""; //数据类型
      this.updateType = ""; //更新方式
      this.status = "";
      this.startMatchTime = "";
      this.endMatchTime = "";
      this.createType = "";
      this.search = "";
    },
    normalizer(node) {
      return {
        id: node.name,
        code: node.id,
        label: node.name,
        children: node.children && node.children.length > 0 ? node.children : 0,
      };
    },
    handleCascader(val) {
      this.categoryId = val.id;
    },
    handleClear(val) {
      if (!val) {
        this.categoryId = "";
      }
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
          this.$bus.$emit("$categoryList", response.data);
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
            name: "userTag",
          });
        });
      });
    },
  },
};
</script>

<style lang="scss" scoped>
::v-deep {
  .vue-treeselect--has-value .vue-treeselect__input {
    height: 30px;
  }
  .vue-treeselect__control {
    height: 30px;
    line-height: 30px;
    width: 150px;
  }
  .vue-treeselect__label {
    font-size: 14px;
    font-weight: 400 !important;
    color: #4d4d4d;
  }
  // 设置选中的字体颜色
  .vue-treeselect--single
    .vue-treeselect__option--selected
    .vue-treeselect__label {
    color: #2c7be5 !important;
  }
  .vue-treeselect--single .vue-treeselect__option--selected {
    background: #dcebfd !important;
  }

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
    position: relative;
    width: 100%;
    position: fixed;
    z-index: 999;
    display: flex;
    flex-direction: column;
    flex-wrap: nowrap !important;
    justify-content: center;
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
