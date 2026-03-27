<template>
  <div
    style="
      display: flex;
      align-items: center;
      flex-wrap: wrap;
      box-sizing: border-box;
      overflow: unset;
    "
  >
    <div
      class="tree_custom"
      style="position: relative; margin-left: 0px; overflow: visible"
    >
      <!-- :popper-append-to-body="false" -->
      <!-- :value=" second_item.fieldType == 'user_tag' ? second_item.field" -->
      <treeselect
        :value="second_item.field"
        style="width: 250px; margin-bottom: 0px"
        :append-to-body="cloleAppendBody ? false : true"
        :popper-append-to-body="false"
        :options="setDataList"
        :searchable="true"
        :ref="'treeselect'"
        :default-expand-level="0"
        :normalizer="normalizer"
        :always-open="false"
        placeholder="请选择"
        :close-on-click-outside="true"
        :disable-branch-nodes="true"
        @select="handleTreechange($event, second_index, second_item)"
        @open="handleOpen(second_index, second_item)"
        @close="handleClose(second_index, second_item)"
        :clearable="false"
        :dropdown-style="{ position: 'absolute', zIndex: 9999 }"
        :dropdown-append-to-body="true"
      >
        <el-row slot="before-list" @click.stop>
          <div class="custom-header" style="z-index: 9000">
            <div style="height: 40px; width: 100%; z-index: 9000">
              <el-radio-group
                v-model="second_item.fieldType"
                class="custom_tabs setRadio"
                style="
                  position: absolute;
                  width: calc(100% - 15px);
                  display: flex;
                  overflow: auto;
                  background-color: #fff;
                  top: 0px;
                  z-index: 6000;
                "
                @change.native="
                  handleRandioType($event, second_index, second_item)
                "
              >
                <el-radio-button
                  v-for="(option, index) in radioOptions"
                  :key="index"
                  :label="option.value"
                  native
                  style="margin: 6px"
                >
                  {{ option.label }}
                </el-radio-button>
              </el-radio-group>
            </div>
          </div>
        </el-row>
        <!-- body -->
        <label
          slot="option-label"
          slot-scope="{
            node,

            labelClassName,
          }"
          :class="labelClassName"
        >
          {{ node.label }}
        </label>
      </treeselect>
    </div>
  </div>
</template>

<script>
import Treeselect from "@riophae/vue-treeselect";
import "@riophae/vue-treeselect/dist/vue-treeselect.css";
import { copyObj } from "@/utils/copy";
import _ from "lodash";
import { getOptionsByType } from "@/utils/propertyOptions";
export default {
  name: "selectTree",
  components: { Treeselect },
  data() {
    return {
      setDataList: [],
    };
  },
  props: {
    typePath: { type: String },
    optionsList: {
      type: Array,
    },
    second_index: {},
    second_item: {},
    radioOptions: { type: Array },
    pointProtoList: {
      type: Array,
    }, //联级事件进行过滤出-事件属性
    propertyList: {
      type: Object,
      default: {
        commonPropertySum: [], //共用事件属性
        userProperties: [], //共用用户属性
        userGroupList: [], //用户分群
      },
    },
    cloleAppendBody: {
      type: Boolean,
      default: false,
    },
  },
  computed: {
    projectName() {
      return this.$store.getters.projectName;
    },
    propertyFeedBack() {
      return this.$store.getters.propertyList || [];
    },
  },
  watch: {
    propertyFeedBack(newval, oldval) {
      console.log("监听到了");
      this.$nextTick(() => {
        this.timeRefreshStep();
      });
    },
  },
  mounted() {
    this.$nextTick(() => {
      this.timeRefreshStep();
    });
  },
  methods: {
    timeRefreshStep() {
      switch (this.second_item.fieldType) {
        case "event_property":
          this.setDataList = this.propertyFeedBack.commonPropertySum;
          break;
        case "user_property":
          this.setDataList = this.propertyFeedBack.userProperties;
          break;
        case "user_group":
          this.setDataList = this.propertyFeedBack.userGroupList;
          break;
        case "user_tag":
          this.setDataList = this.propertyFeedBack.userTagList;
          break;
      }
    },
    refreshTreeList() {
      this.setDataList = this.propertyFeedBack;
    },
    normalizer(node) {
      return {
        id: node.name,
        label: node.displayName,
        children: node.children,
      };
    },

    refreshRadioList() {
    },
    handleOpen(index, item) {
      // 关闭所有的弹框
      if (item.fieldType == "event_property") {
        this.setDataList = this.pointProtoList;
      } else if (item.fieldType == "user_property") {
        this.setDataList = this.propertyList.userProperties;
      } else if (item.fieldType == "user_group") {
        this.setDataList = this.propertyList.userGroupList;
      } else {
        this.setDataList = this.propertyList.userTagList;
      }
    },
    handleClose(index, item) {
      if (this.fieldType && this.fieldType != item.fieldType) {
        this.$set(item, "fieldType", this.fieldType);
      }
      this.fieldType = "";
    },
    handleRandioType(event, index, item) {
      this.fieldType = copyObj(item.fieldType); //用于类型切换
      item.fieldType = event.target.value; //属性类型切换
      this.$refs.treeselect.openMenu();
      this.handleOpen(index, item);
    },

    handleTreechange(event, index, item) {
      //群画像需要用到displayName 作为名称
      if (this.typePath) {
        item.displayName = event.displayName;
      }
      this.fieldType = copyObj(item.fieldType);
      if (item.fieldType == "user_tag") {
        this.$set(item, "field", event.tableName);
      } else {
        this.$set(item, "field", event.name);
      }
      if (item.fieldType == "user_group") {
        this.$set(item, "dataType", "STRING");
        this.$set(item, "function", "isSet");
      } else {
        this.$set(item, "dataType", event.dataType);
        this.$set(
          item,
          "function",
          this.strictMode(this.filterCommonType(item.dataType), "name")
        );
      }
    },
    // 严格检验字段模式
    strictMode(val, label) {
      if (val && val.length > 0) {
        return val[0][label];
      } else {
        return "";
      }
    },
    filterCommonType(type) {
      if (!type) return "";
      let options = [];
      options = getOptionsByType(type);
      return options;
    },
  },
};
</script>
<style lang="scss">
.vue-treeselect {
  position: relative;
}

.vue-treeselect-dropdown {
  z-index: 100000 !important; /* 确保下拉框在弹框之上 */
}
// *** overflow 属性存在 treelist展示不全的处理方法 - body为true ***
.vue-treeselect__menu {
  height: 360px;
  overflow-x: visible !important;
  overflow-y: visible !important;
}

.vue-treeselect__list:first-child {
  height: 250px !important;
  overflow-y: auto !important;
}
.vue-treeselect__list {
  height: auto !important;
  max-height: 250px;
  overflow-y: auto !important;
}
.vue-treeselect__label {
  font-size: 14px;
  font-weight: 400 !important;
  color: #4d4d4d;
}
.vue-treeselect__single-value {
  font-size: 12px;
}
.vue-treeselect--single
  .vue-treeselect__option--selected
  .vue-treeselect__label {
  color: #2c7be5 !important;
}
.vue-treeselect--single .vue-treeselect__option--selected {
  background: #dcebfd !important;
}
//*** end ***
</style>
<style scoped lang="scss">
::v-deep {
  .vue-treeselect--has-value .vue-treeselect__input {
    height: 30px;
  }
  .vue-treeselect__control {
    height: 30px !important;
    line-height: 30px !important;
  }
  .vue-treeselect__placeholder {
    font-size: 12px;
  }
  .vue-treeselect__menu {
    // overflow-y: hidden !important;
    height: 360px;
  }
  // treeselect 设置公共字体
  .vue-treeselect__label {
    font-size: 12px;
    font-weight: 400 !important;
    color: #4d4d4d;
  }
  // 设置选中的字体颜色
  .vue-treeselect__single-value {
    font-size: 12px;
  }
  .vue-treeselect--single
    .vue-treeselect__option--selected
    .vue-treeselect__label {
    color: #2c7be5 !important;
  }
  .vue-treeselect--single .vue-treeselect__option--selected {
    background: #dcebfd !important;
  }
  .vue-treeselect__list:first-child {
    height: 250px !important;
    overflow-y: auto !important;
  }
  .vue-treeselect__list {
    height: auto !important;
    max-height: 240px;
    overflow-y: auto !important;
  }

  .custom-select-width .el-select-dropdown {
    width: 500px; /* 设置你想要的宽度 */
  }
  .el-loading-spinner .circular {
    height: 38px !important;
  }
  .el-input__inner::placeholder {
    font-size: 11px;
  }
  .el-input-number.is-controls-right[class*="medium"] [class*="increase"],
  .el-input-number.is-controls-right[class*="medium"] [class*="decrease"] {
    line-height: 12px;
    margin-top: 3px;
  }
  .custom_btn .el-radio-button__orig-radio:checked + .el-radio-button__inner {
    font-size: 10px;
  }
  .custom_btn .el-radio-button:last-child .el-radio-button__inner {
    font-size: 10px;
  }
  .el-radio-button:first-child .el-radio-button__inner {
    font-size: 10px;
  }
  .el-radio-button--medium .el-radio-button__inner {
    font-size: 10px !important;
  }
  .el-select .el-input .el-select__caret {
    line-height: 30px;
  }

  .el-input__suffix {
    display: flex;
    align-items: center;
  }

  .el-radio-group {
    margin: 0 5px;
  }
  .el-radio-button__inner {
    border-left: 1px solid #dcdfe6;
    border-radius: 4px;
  }
  .el-radio-button:last-child .el-radio-button__inner {
    border-radius: 4px;
  }
  .el-radio-button:first-child .el-radio-button__inner {
    border-radius: 4px;
  }
  .el-radio-button {
    height: 20px;
    font-size: 12px;
  }
  .el-radio-button--medium .el-radio-button__inner {
    padding: 6px;
    font-size: 13px;
  }
  .el-input--medium .el-input__inner {
    height: 30px;
    line-height: 30px;
    font-size: 12px;
  }
  .el-cascader .el-input .el-input__inner {
    font-size: 12px;
  }
  .search_btn {
    .el-input__inner {
      border: 0px;
      border-radius: 0px;
      border-bottom: 1px solid #2c7be5;
    }
  }
}
.el-icon-close:hover {
  color: #2c7be5;
}
.disabled {
  // opacity: 0.5; /* 可以通过修改样式让禁用状态显得更直观 */
  cursor: not-allowed;
}
.circle {
  margin-left: 21px;
  margin-bottom: 20px;
  margin-top: 5px;
  width: 25px;
  height: 25px;
  border-radius: 50%;
  background-color: #fff;
  display: flex;
  justify-content: center;
  align-items: center;
  font-size: 20px;
  font-weight: 400;
  border: 1px solid #2c7be5;
  color: #2c7be5;
  cursor: pointer;
}

.circle::after {
  content: "+";
}

.use-select-tree {
  width: 300px;
  margin: 100px auto;
}
.el-select-dropdown__item {
  padding: 0;
  height: auto;
}
.el-tree {
  height: 190px;
  overflow: scroll;
}
</style>
