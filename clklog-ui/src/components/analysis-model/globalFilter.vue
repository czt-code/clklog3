<template>
  <div class="box-card">
    <div>
      <!-- 全局筛选 -->
      <el-row>
        <div v-if="modelObject.filter.filters.length > 1" style="
            color: gray;
            font-size: 13px;
            position: absolute;
            left: 0px;
            height: calc(100% - 15px);
            display: flex;
            top: 0px;
            flex-direction: column;
            justify-content: center;
            align-items: center;
            z-index: 666;
          ">
          <div class="btn_line"></div>
          <el-radio-group v-model="modelObject.filter.relation" size="small" class="custom_btn">
            <el-radio-button label="and" value="and">且</el-radio-button>
            <!-- <el-radio-button label="or" value="or">或</el-radio-button> -->
          </el-radio-group>
          <div class="btn_line"></div>
        </div>

        <div v-if="modelObject.filter.filters.length > 0">
          <div style="position: relative" v-for="(secondP_item, secondP_index) in modelObject.filter.filters"
            :key="secondP_index">
            <div v-if="secondP_item.conditions.length > 1">
              <div class="letter_lower" style="
                  position: absolute;
                  left: 40px;
                  display: flex;
                  align-items: center;
                  height: calc(100% - 15px);
                ">
                {{ getLetterByIndex(secondP_index) }}
              </div>
              <div style="
                  color: gray;
                  font-size: 13px;
                  position: absolute;
                  left: 50px;
                  display: flex;
                  height: calc(100% - 15px);
                  top: 0px;
                  flex-direction: column;
                  justify-content: center;
                  align-items: center;
                  z-index: 666;
                ">
                <div class="btn_line" />
                <el-radio-group v-model="secondP_item.relation" size="small" class="custom_btn">
                  <el-radio-button label="and" value="and">且</el-radio-button>
                  <el-radio-button label="or" value="or">或</el-radio-button>
                </el-radio-group>
                <div class="btn_line" />
              </div>
            </div>
            <div v-for="(second_item, second_index) in secondP_item.conditions" :key="second_index"
              style="margin-left: 0px; display: flex; margin-bottom: 10px" :style="modelObject.filter.filters.length == 1 &&
                modelObject.filter.filters[0].conditions.length < 2
                ? 'margin-left: 0px;'
                : 'margin-left: 40px;'
                ">
              <div v-if="secondP_item.conditions.length > 1">
                <div style="
                    display: flex;
                    padding-top: 0px;
                    align-items: flex-start;
                    margin-left: 45px;
                  ">
                  <el-select class="custom_select" v-model="second_item.fieldFlag" filterable @visible-change="
                    handleVisibleChangeNew($event, secondP_item, second_index)
                    " :no-data-text="''" style="min-width: 100px; height: 32px; position: relative" placeholder="请选择">
                    <div style="height: 40px; width: 100%">
                      <el-radio-group v-model="second_item.propertyName" class="custom_tabs" style="
                          position: absolute;
                          width: calc(100% - 15px);
                          white-space: nowrap;
                          overflow: auto;
                          overflow-y: hidden;
                          height: 44.5px;
                          line-height: 44.5px;
                          background-color: #fff;
                          top: 0;
                          z-index: 600;
                        ">
                        <el-radio-button v-for="(item, idx) in repeatEvent(fieldTypeList)" :label="item.eventName"
                          :key="item.eventName + '_' + idx" style="margin-right: 10px">{{ item.customName
                          }}</el-radio-button>
                        <el-radio-button v-show="propertyList.userProperties.length > 0" label="user_property">用户属性</el-radio-button>
                      </el-radio-group>
                    </div>
                    <el-option v-for="(x, xIdx) in checkDimensionTest(second_item, second_item.propertyName)"
                      :key="x.name + '_' + xIdx" :label="x.displayName" :value="x.name">
                      <!-- 用户属性绑定问题解决方案 -->
                      <div @click="
                        checkprototypeFromNew(
                          x,
                          second_item.propertyName,
                          secondP_item,
                          second_index
                        )
                        ">
                        {{ x.displayName }}
                      </div>
                    </el-option>
                    <template v-slot:empty>
                      <div v-if="
                        checkDimensionTest(second_item, second_item.propertyName)
                          .length == 0
                      ">
                        <div class="empty-text" style="width: 300px; overflow: auto">
                          <el-radio-group v-model="second_item.propertyName" class="custom_tabs" style="display: flex">
                            <el-radio-button v-for="(item, idx) in repeatEvent(fieldTypeList)" :label="item.eventName"
                              :key="item.eventName + '_' + idx" style="margin-right: 10px">{{ item.customName
                              }}</el-radio-button>
                            <el-radio-button v-show="propertyList.userProperties.length > 0" label="user_property">用户属性1</el-radio-button>
                          </el-radio-group>
                        </div>
                        <div class="select_empty">暂无数据</div>
                      </div>
                    </template>
                  </el-select>
                  <el-select v-model="second_item.function" placeholder="请选择" style="width: 100px; margin-left: 15px" @change="handleFunctionChange(second_item)">
                    <el-option v-for="x in filterGlobalSelect(second_item)" :key="x.name" :label="x.displayName"
                      :value="x.name">
                      <div>
                        {{ x.displayName }}
                      </div>
                    </el-option>
                  </el-select>
                  <div v-if="filterIstrue(second_item.function)">
                    <el-select style="
                        margin-left: 10px;
                        min-height: 30px;
                        min-width: 350px;
                      " class="second_select" v-model="second_item.params" multiple filterable allow-create
                      default-first-option placeholder="">
                      <el-option v-for="x in second_item.params" :key="x" :label="x" :value="x">
                      </el-option>
                    </el-select>
                  </div>
                  <condition-option :condition="second_item"></condition-option>
                  <i class="el-icon-close delete_btn" style="line-height: 30px; margin-top: 5px" @click="
                    threeDeleteEvent(
                      secondP_index,
                      second_index,
                      modelObject.filter.filters
                    )
                    "></i>
                </div>
                <div style="display: flex; margin-left: 45px" v-if="secondP_item.conditions.length == second_index + 1">
                  <i class="el-icon-plus" style="padding: 0px 0 0 0" @click="
                    equalityEvent(
                      secondP_index,
                      second_index,
                      modelObject.filter,
                      'gloab'
                    )
                    ">添加过滤条件</i>
                </div>
              </div>
              <div v-else>
                <div style="
                    display: flex;
                    padding-top: 0px;
                    align-items: flex-start;
                  ">
                  <div class="letter_lower" style="margin-right: 7px">
                    {{ getLetterByIndex(secondP_index) }}
                  </div>
                  <el-select class="custom_select" v-model="second_item.fieldFlag" filterable @visible-change="
                    handleVisibleChangeNew($event, secondP_item, second_index)
                    " :no-data-text="''" style="min-width: 100px; height: 32px; position: relative" placeholder="请选择">
                    <div style="height: 40px; width: 100%">
                      <!-- 全局筛选 用户回显 -->
                      <el-radio-group v-model="second_item.propertyName" class="custom_tabs" style="
                          position: absolute;
                          width: calc(100% - 15px);
                          white-space: nowrap;
                          overflow: auto;
                          overflow-y: hidden;
                          height: 44.5px;
                          line-height: 44.5px;
                          background-color: #fff;
                          top: 0;
                          z-index: 600;
                        ">
                        <el-radio-button v-for="(item, idx) in repeatEvent(fieldTypeList)" :label="item.eventName"
                          :key="item.eventName + '_' + idx" style="margin-right: 10px">{{ item.customName
                          }}</el-radio-button>
                        <el-radio-button v-show="propertyList.userProperties.length > 0" label="user_property">用户属性</el-radio-button>
                      </el-radio-group>
                    </div>
                    <el-option v-for="(x, xIdx) in checkDimensionTest(second_item, second_item.propertyName)"
                      :key="x.name + '_' + xIdx" :label="x.displayName" :value="x.name">
                      <div @click="
                        checkprototypeFromNewTest(
                          x,
                          second_item.propertyName,
                          secondP_item,
                          second_index,
                          second_item.fieldFlag
                        )
                        ">
                        {{ x.displayName }}
                      </div>
                    </el-option>
                    <template v-slot:empty>
                      <div v-if="
                        checkDimensionTest(second_item, second_item.propertyName)
                          .length == 0
                      ">
                        <div class="empty-text" style="width: 300px; overflow: auto">
                          <el-radio-group v-model="second_item.propertyName" class="custom_tabs" style="display: flex">
                            <el-radio-button v-for="(item, idx) in repeatEvent(fieldTypeList)" :label="item.eventName"
                              :key="item.eventName + '_' + idx" style="margin-right: 10px">{{ item.customName
                              }}</el-radio-button>
                            <el-radio-button v-show="propertyList.userProperties.length > 0" label="user_property">用户属性</el-radio-button>
                          </el-radio-group>
                        </div>
                        <div class="select_empty">暂无数据</div>
                      </div>
                    </template>
                  </el-select>

                  <el-select v-model="second_item.function" placeholder="请选择" style="width: 100px; margin-left: 15px" @change="handleFunctionChange(second_item)">
                    <el-option v-for="x in filterGlobalSelect(second_item)" :key="x.name" :label="x.displayName"
                      :value="x.name">
                      <div>
                        {{ x.displayName }}
                      </div>
                    </el-option>
                  </el-select>
                  <div v-if="filterIstrue(second_item.function)">
                    <el-select style="margin-left: 15px; min-width: 350px" v-model="second_item.params" multiple
                      filterable allow-create default-first-option placeholder="">
                      <el-option v-for="x in second_item.params" :key="x" :label="x" :value="x">
                        {{ x }}
                      </el-option>
                    </el-select>
                  </div>
                  <!-- 封装组件 -->
                  <condition-option :condition="second_item"></condition-option>
                  <i class="el-icon-close delete_btn" style="margin-top: 5px"
                    @click="gloabDeleteEvent(secondP_index)"></i>
                </div>
                <div style="display: flex" v-if="modelObject.filter.filters.length > 1">
                  <i class="el-icon-plus" style="padding: 0px 0 0 13px" @click="
                    secondLevelEvent(
                      secondP_index,
                      second_index,
                      modelObject.filter,
                      'gloab'
                    )
                    ">添加过滤条件</i>
                </div>
              </div>
            </div>
          </div>
        </div>
        <!-- 初始为空 -->
        <div v-if="modelObject.filter.filters.length == 0" class="circle" @click="gloabAddEvent()"></div>
        <div style="display: flex" v-else>
          <div class="el-icon-plus" :style="modelObject.filter.filters.length == 1 &&
            modelObject.filter.filters[0].conditions.length < 2
            ? 'padding-left:0'
            : ' '
            " @click="gloabAddEvent()">
            添加过滤条件
          </div>
        </div>
      </el-row>
    </div>
  </div>
</template>

<script>
import { copyObj } from "@/utils/copy";
import conditionOption from "./conditionOption";
import {
  defaultType,
} from "@/utils/modelOptions/custom";
import { getOptionsByType } from "@/utils/propertyOptions";
export default {
  components: {
    conditionOption,
  },
  props: {
    fieldTypeList: {
      type: Array,
    },
    propertyList: {
      type: Object,
      default: {
        commonPropertySum: [], //共用事件属性
        userProperties: [], //共用用户属性
      },
    },
    pointProtoList: {
      type: Array,
      default: [],
    },
    modelObject: {
      type: Object,
      default: {
        byFields: [],
        filter: { filters: [] },
        measures: [],
        startDate: "2024-06-17",
        endDate: "2024-06-17",
        dataType: "day",
        projectName: "hqq",
        timeFlag: "day",
      },
    },
  },
  computed: {
    projectName() {
      return this.$store.getters.projectName;
    },
  },
  data() {
    return {
      scrollPosition: 0,
      startLoading: false,
      oldProject: "",
      oldProperty: "",
      showFlagPage: true,
      prototype_option: [], //维度
      global_option: [], //全局
      commonParams: {},
      tabs: ["事件属性", "用户属性"],
      proto_dataTyle: "",
      eventProtoList: [], //指标事件属性
      userProtoList: [], //指标用户属性
      eventType: "",
      second_option: [],
      default_options: defaultType,
      pointerDefaultOne: defaultType[0].name,
      pointerDefaultMeasureName: "",
      protoList: [], //事件指标名称
      filterBarParams: {},
      default_prototype: "",
      //   commonPropertySum: [], //共用事件属性
      //   userProperties: [], //共用用户属性
      initSelectObj: {
        dataType: "",
        displayName: "",
        name: "",
        propertyId: "",
      },
      fieldTypeValue: 'event_property',
      initSumApi: 1,
      bookmarkInitObj: {},
    };
  },
  mounted() { },
  methods: {
    // 处理函数切换时清空 second_item
    handleFunctionChange(second_item) {
      // 清空 second_item 的相关字段
      this.$set(second_item, 'params', []);
      // this.$set(second_item, 'field', '');
      // this.$set(second_item, 'fieldFlag', '');
    },
    // 去除重复事件
    repeatEvent(fieldTypeList) {
      let filedListData = copyObj(fieldTypeList);
      return this.filterObjects(fieldTypeList);
    },
    filterObjects(arr) {
      // 用一个 Set 来记录已经出现过的名称
      let seenEventNames = new Set();
      let filteredArr = [];
      arr.forEach((obj) => {
        if (!seenEventNames.has(obj.eventName)) {
          seenEventNames.add(obj.eventName);
          filteredArr.push(obj);
        }
      });
      return filteredArr;
    },

    gloabDeleteEvent(secondP_index) {
      this.modelObject.filter.filters.splice(secondP_index, 1);
      if (this.modelObject.filter.filters.length < 2) {
        delete this.modelObject.filter.relation;
      }
    },
    getLetterByIndex(index) {
      if (index < 0 || index >= 26) {
        return String.fromCharCode(65 + (index % 26));
      }
      return String.fromCharCode(65 + index); // 65 是大写字母 A 的 ASCII 编码
    },
    handleVisibleChangeNew(event, secondP_item, second_index) {
      const condition = secondP_item.conditions[second_index];
      if (event) {
        this.oldProperty = condition.propertyName;
      } else {
        this.$set(condition, "propertyName", this.oldProperty);
      }
      this.$set(condition, "fieldType", this.showGloabTabType(condition.propertyName));
    },
    filterGlobalSelect(item) {
      let options = [];
      if (item.propertyName == "user_property") {
        options = this.checkTypeArray(item);
      } else {
        options = this.checkTypeArray(item);
      }

      return options;
    },
    checkTypeArray(item) {
      return getOptionsByType(item.dataType);
    },
    // 时间区间
    filterIstrue(item) {
      let flag = true;
      if (
        item == "isTrue" ||
        item == "isFalse" ||
        item == "isSet" ||
        item == "notSet" ||
        item == "isEmpty" ||
        item == "isNotEmpty" ||
        // 正则匹配
        item == "between" ||
        item == "queal" ||
        item == "notQueal" ||
        // 相对时间
        item == "absolute_between" ||
        item == "extract_between" ||
        item == "relative_within" ||
        item == "relative_between" ||
        item == "relative_event_time"
      ) {
        flag = false;
      }
      return flag;
    },
    threeDeleteEvent(secondP_index, second_index, three_list) {
      three_list[secondP_index].conditions.splice(second_index, 1);
    },

    // 测试维度 用户回显
    checkDimensionTest(dimenItem, propertyName) {
      if (dimenItem.propertyName == "user_property") {
        return this.propertyList.userProperties;
      } else {
        let newProtoList = [];
        this.pointProtoList.map((item) => {
          item.events.map((subItem) => {
            if (subItem.name == propertyName) {
              newProtoList = subItem.propertyList || [];
            }
          });
        });
        return newProtoList;
      }
    },
    // 全局过滤属性展开与显示
    checkprototypeFromNew(item, type, secondP_item, second_index) {
      this.$set(secondP_item.conditions[second_index], "propertyName", type);
      secondP_item.conditions[second_index].dataType = item.dataType;
      let dataType = item.dataType || "";
      this.$set(
        secondP_item.conditions[second_index],
        "function",
        this.strictMode(this.filterCommonType(dataType), "name")
      );
      // 设置steps.prototype拼接后端用于筛选
      // this.$set(
      //   secondP_item.conditions[second_index],
      //   "field",
      //   secondP_item.conditions[second_index].propertyName + "." + item.name
      // );
      if (type != "user_property") {
        this.$set(
          secondP_item.conditions[second_index],
          "field",
          secondP_item.conditions[second_index].propertyName + "." + item.name
        );
      } else {
        this.$set(secondP_item.conditions[second_index], "field", item.name);
      }
      // 保存change时的位置
      this.oldProperty = type;
    },
    checkprototypeFromNewTest(item, type, secondP_item, second_index, value) {
      this.$set(secondP_item.conditions[second_index], "propertyName", type);
      secondP_item.conditions[second_index].dataType = item.dataType;
      let dataType = item.dataType || "";
      // this.$set(
      //   secondP_item.conditions[second_index],
      //   "field",
      //   secondP_item.conditions[second_index].propertyName + "." + item.name
      // );
      if (type != "user_property") {
        this.$set(
          secondP_item.conditions[second_index],
          "field",
          secondP_item.conditions[second_index].propertyName + "." + item.name
        );
      } else {
        this.$set(secondP_item.conditions[second_index], "field", item.name);
      }

      this.$set(
        secondP_item.conditions[second_index],
        "function",
        this.strictMode(this.filterCommonType(dataType), "name")
      );
      this.$set(secondP_item.conditions[second_index], "fieldFlag", item.name);

      // 保存change时的位置
      this.oldProperty = type;
    },
    equalityEvent(secondP_index, second_index, three_list, model) {
      // 设置默认值
      let initEventName = "",
        newProtoList = [];
      if (this.repeatEvent(this.fieldTypeList).length > 0) {
        initEventName = this.repeatEvent(this.fieldTypeList)[0].eventName;
        // 二级事件
        this.pointProtoList.map((item) => {
          item.events.map((subItem) => {
            if (subItem.name == initEventName) {
              newProtoList = subItem.propertyList || [];
            }
          });
        });
      } else {
        initEventName = "";
      }

      three_list.filters.map((item, index) => {
        if (index == secondP_index) {
          let threeObj = {
            field: " ",
            dataType: "", //类型
            propertyName: initEventName, //设置类型标识
            fieldType: this.showGloabTabType(initEventName),
            fieldFlag: "", //回显option
            function: this.strictMode(this.filterCommonType(""), "name"),
            params: [],
          };
          this.$set(item.conditions, item.conditions.length, threeObj);
        }
      });
    },
    // 增加默认值
    secondLevelEvent(secondP_index, second_index, second_list, model) {
      // 设置默认值
      let initEventName = "",
        newProtoList = [];
      if (this.repeatEvent(this.fieldTypeList).length > 0) {
        initEventName = this.repeatEvent(this.fieldTypeList)[0].eventName;
        // 二级事件
        this.pointProtoList.map((item) => {
          item.events.map((subItem) => {
            if (subItem.name == initEventName) {
              newProtoList = subItem.propertyList || [];
            }
          });
        });
      } else {
        initEventName = "";
      }
      // end------

      let addObj = {
        field: " ",
        dataType: "", //类型
        propertyName: initEventName, //设置类型标识
        fieldType: this.showGloabTabType(initEventName),
        fieldFlag: "", //回显option
        function: this.strictMode(this.filterCommonType(""), "name"),
        params: [],
      };
      second_list.filters.map((item, index) => {
        if (secondP_index == index) {
          this.$set(item, "relation", "and");
          item.conditions.push(addObj);
        }
      });
    },
    gloabAddEvent() {
      let initEventName = "", newProtoList = '';
      if (this.repeatEvent(this.fieldTypeList).length > 0) {
        initEventName = this.repeatEvent(this.fieldTypeList)[0].eventName;
        // 二级事件
        this.pointProtoList.map((item) => {
          item.events.map((subItem) => {
            if (subItem.name == initEventName) {
              newProtoList = subItem.propertyList || [];
            }
          });
        });
      } else {
        initEventName = "";
      }

      // 设置初始默认值
      this.modelObject.filter.filters.push({
        conditions: [
          {
            field: " ",
            dataType: "", //类型
            propertyName: initEventName, //设置类型标识
            fieldType: this.showGloabTabType(initEventName),
            fieldFlag: "", //回显option
            function: this.strictMode(this.filterCommonType(""), "name"),
            params: [],
          },
        ],
      });
      if (this.modelObject.filter.filters.length > 1) {
        this.$set(this.modelObject.filter, "relation", "and");
      }
    },
    showGloabTabType(tabFrom) {
      // 判断this.fieldTypeList数组对象中是否有对象的eventName等于tabFrom
      if (Array.isArray(this.fieldTypeList)) {
        const found = this.fieldTypeList.some(item => item.eventName === tabFrom);
        return found ? 'event_property' : 'user_property';
      }
      return 'user_property';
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
.headTitle {
  width: 80px;
  line-height: 30px;
}

// 匹配不到样式隐藏
.el-select-dropdown__empty {
  display: none !important;
}
</style>
<style lang="scss" scoped>
p {
  white-space: nowrap;
  padding: 0;
  margin: 0;
}

.titleHead {
  color: #6d6e70;
  font-size: 13px;
}

::v-deep {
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

  .custom_btn .el-radio-button__orig-radio:checked+.el-radio-button__inner {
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

  .el-select-dropdown__list {
    padding: 0 0 6px;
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
    margin-top: 0 !important;
  }

  .el-cascader .el-input .el-input__inner {
    font-size: 12px;
  }

  // }
  .custom_btn {
    padding: 1px 0;
    box-sizing: border-box;
    display: flex;
    flex-direction: column;

    .el-radio-button:first-child .el-radio-button__inner {
      border-radius: 4px 4px 0 0;
    }

    .el-radio-button:last-child .el-radio-button__inner {
      border-radius: 0 0 4px 4px;
    }

    .el-radio-button--small .el-radio-button__inner {
      padding: 5px;
    }

    .el-radio-button__orig-radio:checked+.el-radio-button__inner {
      color: #ffffff;
      background-color: #619ff3;
      border-color: #619ff3;
      -webkit-box-shadow: -1px 0 0 0 #619ff3;
      box-shadow: -1px 0 0 0 #619ff3;
    }
  }
}

.letter_lower {
  font-size: 14px;
  line-height: 30px;
}

.btn_line {
  width: 1px;
  height: 100%;
  border-right: 1px solid rgb(218, 217, 217);
}

.empty-text {
  display: flex;
  text-align: center;
  color: #909399;
  padding: 10px 0;
  margin-bottom: 10px;
}

.select_empty {
  text-align: center;
  margin-bottom: 60px;
  margin-top: 40px;
  font-size: 12px;
  color: #909399;
}

.box-card {

  // 指标间距
  .pointer_spacing {
    // margin-left: 80px;
  }

  .el-icon-plus {
    color: #2c7be5;
    font-size: 13px;
    margin-top: 3px;
    padding-left: 37px;
    box-sizing: border-box;
    cursor: pointer;
  }

  .eg_letters {
    color: rgb(101, 100, 100);
    width: 30px;
    height: 30px;
    font-size: 14px;
    display: flex;
    justify-content: center;
    align-items: center;
    font-weight: 400;
    margin-right: 10px;
  }

  .default_font {
    color: #fff;
    font-size: 14px;
  }

  .el-icon-close:hover {
    color: #2c7be5;
  }

  .add_icon {
    cursor: pointer;
    font-size: 30px;
    font-weight: 400;
    margin-top: 15px;
    color: rgb(225, 225, 225);
  }

  .delete_btn {
    cursor: pointer;
    font-size: 16px;
    margin: 0 8px;
    line-height: 30px;
    color: rgb(188, 188, 188);
  }

  .circle {
    width: 30px;
    height: 30px;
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
}
</style>
