<template>
  <div
    style="
      display: flex;
      align-items: center;
      width: 100%;
      flex-wrap: wrap;
      box-sizing: border-box;
    "
  >
    <div v-for="(item, index) of modelObject.measures" :key="index">
      <div style="position: relative; margin-left: 20px; margin-bottom: 15px">
        <treeSelect
          ref="customTree"
          typePath="groupPortrait"
          :cloleAppendBody="true"
          :radioOptions="radioOptions"
          :second_item="item"
          :propertyList="propertyList"
          :second_index="index"
          :pointProtoList="pointProtoFilter()"
        ></treeSelect>
        <div
          @click="handleClear(index)"
          class="el-icon-close"
          style="position: absolute; right: 25px; top: 10px; cursor: pointer"
        ></div>
      </div>
    </div>
    <!-- 按钮 -->
    <div
      v-if="add_btn"
      class="circle"
      @click="circleAddEvent()"
      :style="
        isDisabled ? 'cursor:not-allowed;opacity: 0.5;' : 'cursor:pointer;'
      "
    ></div>
  </div>
</template>

<script>
import treeSelect from "@/views/ups/components/tree-select.vue";
import { getListCategory } from "@/api/upsapi/categorymanage";
import { handleTree } from "@/utils/index";
import { copyObj } from "@/utils/copy";
import _ from "lodash";
export default {
  name: "selectTree",
  components: { treeSelect },
  data() {
    return {
      radioOptions: [
        // { label: "事件属性", value: "event_property" },
        { label: "用户属性", value: "user_property" },
        // { label: "用户分群", value: "user_group" },
        { label: "用户标签", value: "user_tag" },
      ],
      // 标签属性模型规则
      modelObject: {
        measures: [],
        filters: {
          type: "bar",
          // count: 10,
          count: 10,
          sort: "count_desc",
        },
      },
      treeValue: null, //treeselect $city
      currentTree: "",
      currentKey: "",
      nodeKeyId: "name", //设置高亮的id名称
      valueId: "", //用户select 名称回显
      tagTreeList: [],
      eventProtoList: [],
      userProtoList: [],
      filterText: "",
      fieldType: "",
      checkedKeys: "",
      valueIds: [],
      setDataList: [],
      isTreeOpen: false,
      add_btn: true,
    };
  },
  props: {
    pointProtoList: {
      type: Array,
      default: [],
    },
    propertyList: {
      type: Object,
      default: {
        commonPropertySum: [], //共用事件属性
        userProperties: [], //共用用户属性
        userGroupList: [], //用户分群
      },
    },
    pointTypeList: {
      type: Object,
      default: { userProtoList: [], eventProtoList: [] },
    },
  },
  computed: {
    projectName() {
      return this.$store.getters.projectName;
    },
    isDisabled() {
      return this.modelObject.measures.length > 11;
    },
  },

  mounted() {
    this.modelObject.measures = [];
  },
  methods: {
    pointProtoFilter() {
      return this.propertyList.commonPropertySum;
    },
    normalizer(node) {
      return {
        id: node.id,
        label: node.name,
        children: node.children,
      };
    },
    editPortraitEvent(updateItem) {
      if (updateItem) {
        let formula = updateItem.formula;
        this.modelObject = formula;
        this.add_btn = false;
        this.refreshRadioList();
      } else {
        this.add_btn = true;
        this.modelObject.measures = [];
      }
    },
    refreshRadioList() {
      // 数组合并 - 解决删除类型别的参数无法识别的bug
      this.$nextTick(() => {
        let mergedArray = this.tagTreeList.concat(
          this.pointTypeList.userGroupList
        );
        this.setDataList = mergedArray.concat(this.pointTypeList.userProtoList);
      });
    },

    handleOpen(index, item) {
      // 关闭所有的弹框
      this.$refs.treeselect.map((item, allIdx) => {
        if (allIdx != index) this.$refs.treeselect[allIdx].closeMenu();
      });
      // 因为fieldType切换 ，需要改变 单选和树形结构 唯一标识符号
      if (item.fieldType == "user_group") {
        this.setDataList = this.pointTypeList.userGroupList;
      } else if (item.fieldType == "user_property") {
        this.setDataList = this.pointTypeList.userProtoList;
      } else {
        this.setDataList = this.tagTreeList;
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
      this.$refs.treeselect[index].closeMenu();
      this.$refs.treeselect[index].openMenu();

      if (item.fieldType == "user_group") {
        this.setDataList = this.pointTypeList.userGroupList;
      } else if (item.fieldType == "user_property") {
        this.setDataList = this.pointTypeList.userProtoList;
      } else {
        this.setDataList = this.tagTreeList;
      }
    },
    handleClear(index) {
      // 处理清除逻辑
      this.modelObject.measures.splice(index, 1);
      // 数组合并 - 解决删除类型别的参数无法识别的bug
      this.refreshRadioList();
    },
    circleAddEvent() {
      if (this.modelObject.measures && this.modelObject.measures.length > 11)
        return;
      //设置默认值
      let option_zero = this.propertyList.userProperties[0];
      this.modelObject.measures.push({
        fieldType: "user_property",
        dataType: option_zero.dataType,
        field: option_zero.name,
        displayName: option_zero.displayName,
      });
      // console.log(this.modelObject.measures, "this.modelObject.measures----");
    },
    handleTreechange(event, index, item) {
      this.fieldType = copyObj(item.fieldType);
      this.$set(item, "name", event.id);
      this.$set(item, "displayName", event.name);
    },

    getCategoryApi() {
      getListCategory({ projectName: this.projectName }).then((response) => {
        if (response.data) {
          this.tagTreeList = handleTree(response.data, "id", "parent");
          this.refreshRadioList();
        }
      });
    },
    handleHeaderClick() {},
  },
};
</script>
<!-- <style>
.vue-treeselect {
  position: relative;
}
.vue-treeselect-dropdown {
  z-index: 10000 !important; /* 确保下拉框在弹框之上 */
}
</style> -->
<style scoped lang="scss">
::v-deep {
  // .vue-treeselect .vue-treeselect__menu-container{
  //   z-index: 100001 !important; /* 确保下拉框在弹框之上 */
  // }
  // .vue-treeselect .vue-treeselect__list{
  //   z-index: 100001 !important; /* 确保下拉框在弹框之上 */
  // }
  // .vue-treeselect .vue-treeselect-dropdown {
  //   z-index: 10000 !important; /* 确保下拉框在弹框之上 */
  // }
  // .vue-treeselect--open-below .vue-treeselect__menu{
  //   z-index: 100001 !important; /* 确保下拉框在弹框之上 */
  // }
  .vue-treeselect--has-value .vue-treeselect__input {
    height: 32px;
  }
  .vue-treeselect__control {
    height: 32px;
    line-height: 32px;
  }
  .vue-treeselect__placeholder {
    font-size: 12px;
  }
  .vue-treeselect__menu {
    z-index: 100002 !important; /* 确保下拉框在弹框之上 */
    overflow-y: hidden !important;
    height: 360px;
  }
  // treeselect 设置公共字体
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
  .vue-treeselect__list:first-child {
    height: 250px !important;
    overflow-y: auto !important;
  }
  .vue-treeselect__list {
    z-index: 100002 !important; /* 确保下拉框在弹框之上 */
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
  margin-bottom: 15px;
  // margin-top: 5px;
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
