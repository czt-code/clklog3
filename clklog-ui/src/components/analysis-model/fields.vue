<template>
  <div class="box-card">
    <div class="titleHead" style="
        margin-top: 15px;
        display: flex;
        align-items: flex-start;
        line-height: 30px;
        box-sizing: content-box;
        width: 100%;
      ">
      <div class="headTitle" style="width: 100px; box-sizing: border-box; white-space: nowrap">
        查看维度
      </div>
      <div style="display: flex; flex-wrap: wrap; box-sizing: border-box" v-if="modelObject.byFields.length >= 0">
        <div v-for="(dimenItem, index) in modelObject.byFields" :key="index" style="box-sizing: border-box">
          <div style="display: flex; justify-content: flex-start">
            <el-select class="custom_select" v-model="dimenItem.fieldFlag" filterable @visible-change="
              handleVisibleDimension(
                $event,
                dimenItem.fieldType,
                modelObject.byFields,
                index
              )
              " :no-data-text="''" style="height: 32px; position: relative; margin-bottom: 10px" placeholder="请选择">
              <div style="height: 40px; width: 300px; overflow: auto">
                <el-radio-group v-model="dimenItem.propertyName" class="custom_tabs" style="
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
                  <!-- 事件选项 -->
                  <template v-if="eventRadioButtons.length > 0">
                    <el-radio-button v-for="option in eventRadioButtons" :key="option.key" :label="option.label"
                      style="margin-right: 10px">
                      {{ option.text }}
                    </el-radio-button>
                  </template>
                  <!-- 用户属性选项 -->
                  <el-radio-button :label="userPropertyOption.label" :key="userPropertyOption.key">
                    {{ userPropertyOption.text }}
                  </el-radio-button>
                </el-radio-group>
              </div>
              <!-- 测试维度 -->
              <el-option style="min-width: 250px" v-for="(x, xIdx) in checkDimensionTest(dimenItem)"
                :key="x.name && x.name !== 'NaN' ? x.name + '_' + xIdx : xIdx"  :label="x.displayName" :value="x.name">
                <div @click="
                  checkDimensioFrom(
                    dimenItem.fieldType,
                    modelObject.byFields,
                    index,
                    x
                  )
                  ">
                  {{ x.displayName }}
                </div>
              </el-option>
              <template v-slot:empty>
                <div v-if="checkDimensionTest(dimenItem).length == 0">
                  <div class="empty-text" style="width: 300px; overflow: auto">
                    <el-radio-group v-model="dimenItem.propertyName" class="custom_tabs" style="display: flex">
                      <!-- 事件选项 -->
                      <template v-if="eventRadioButtons.length > 0">
                        <el-radio-button v-for="option in eventRadioButtons" :key="option.key" :label="option.label"
                          style="margin-right: 10px">
                          {{ option.text }}
                        </el-radio-button>
                      </template>
                      <!-- 用户属性选项 -->
                      <el-radio-button :label="userPropertyOption.label" :key="userPropertyOption.key">
                        {{ userPropertyOption.text }}
                      </el-radio-button>
                    </el-radio-group>
                  </div>
                  <div class="select_empty">暂无数据</div>
                </div>
              </template>
            </el-select>
            <i class="el-icon-close delete_btn" @click="modelObject.byFields.splice(index, 1)"></i>
          </div>
        </div>
        <div class="circle" :style="modelObject.byFields.length == 1 ? 'margin-left:20px;' : ''"
          @click="addDemisionObj()">
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  props: {
    // pointProtoList: {}, //所有指标
    // fieldTypeList: {
    //   //指标类型
    //   type: Array,
    // },
    // propertyList: {
    //   type: Object,
    //   default: {
    //     commonPropertySum: [], //共用事件属性
    //     userProperties: [], //共用用户属性
    //   },
    // },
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
        measures: [
          {
            propertyName: "",
            casList: ["general"],
            defaultMeasureName: "",
            name: "",
            type: "",
            filter: { relation: "and", filters: [] },
            aggregator: "",
          },
        ],
        startDate: "2024-06-17",
        endDate: "2024-06-17",
        dataType: "day",
        projectName: "hqq",
        timeFlag: "day",
      },
    },
  },
  data() {
    return {
      oldProperty: "",
      filterBarParams: {},
      // 移除不再使用的变量
      protoList: [], //事件指标名称
      default_prototype: "",
      userProtoList: [], //指标用户属性
      initSelectObj: {
        dataType: "",
        displayName: "",
        name: "",
        propertyId: "",
      },
    };
  },
  computed: {
    repeatEventList() {
      return this.repeatEvent(this.fieldTypeList) || [];
    },
    // 生成事件选项的radio-button
    eventRadioButtons() {
      return this.repeatEventList.map(item => ({
        label: item.eventName,
        key: item.eventName,
        text: item.customName
      }));
    },
    // 用户属性选项
    userPropertyOption() {
      return {
        label: 'user_property',
        key: 'user_property',
        text: '用户属性'
      };
    }
  },
  mounted() { },
  methods: {
    // 去除重复事件
    repeatEvent(fieldTypeList) {
      return this.filterObjects(fieldTypeList);
    },

    // 过滤重复对象
    filterObjects(arr) {
      if (!Array.isArray(arr)) return [];
      const seenEventNames = new Set();
      return arr.filter(obj => {
        if (!seenEventNames.has(obj.eventName)) {
          seenEventNames.add(obj.eventName);
          return true;
        }
        return false;
      });
    },

    // 维度处理来源
    addDemisionObj() {
      // 设置 维度 全局 板块初始选择
      const initSelectObj = this.propertyList.commonPropertySum.length > 0
        ? this.propertyList.commonPropertySum[0]
        : {
          dataType: "",
          displayName: "",
          name: "",
          propertyId: "",
        };

      // 设置初始默认值
      const demisionSing = {
        propertyName: this.repeatEventList.length > 0 ? this.repeatEventList[0].eventName : "",
        field: "",
        fieldFlag: "",
        dataType: "",
        fieldType: "event_property",
      };

      this.modelObject.byFields.push(demisionSing);
    },

    // 处理维度可见性变化
    handleVisibleDimension(event, type, byFields, index) {
      // 可以在这里添加维度可见性变化的处理逻辑
    },

    // 测试维度 用户回显
    checkDimensionTest(dimenItem) {
      if (dimenItem.propertyName === "user_property") {
        // 用户属性
        return this.propertyList.userProperties || [];
      } else {
        // 事件下的一些列子数据
        const newProtoList = [];
        this.pointProtoList.forEach(item => {
          item.events.forEach(subItem => {
            if (subItem.name === dimenItem.propertyName) {
              newProtoList.push(...(subItem.propertyList || []));
            }
          });
        });
        return newProtoList;
      }
    },

    // 维度属性展开与显示
    checkDimensioFrom(type, byFields, index, x) {
      this.$set(byFields[index], "fieldType", type);
      this.$set(byFields[index], "name", x.displayName);
      this.$set(byFields[index], "dataType", x.dataType);
      
      let fieldCon = "";
      if (x.name) {
        if (byFields[index].propertyName === "user_property") {
          fieldCon = x.name;
          this.$set(byFields[index], "fieldType", "user_property");
        } else {
          fieldCon = `${byFields[index].propertyName}.${x.name}`;
        }
      }

      this.$set(byFields[index], "field", fieldCon);
      this.oldProperty = type;
    },
  },
};
</script>
<style lang="scss" scoped>
// 基础样式
p {
  white-space: nowrap;
  padding: 0;
  margin: 0;
}

.titleHead {
  color: #6d6e70;
  font-size: 13px;
}

.headTitle {
  width: 80px;
  height: auto;
}

// 空状态样式
.empty-text {
  display: flex;
  text-align: center;
  color: #909399;
  padding: 10px 0;
  margin-bottom: 10px;
}

.select_empty {
  text-align: center;
  margin-bottom: 10px;
  font-size: 12px;
  color: #909399;
}

// 字母样式
.letter_lower {
  font-size: 14px;
  line-height: 30px;
}

.btn_line {
  width: 1px;
  height: 100%;
  border-right: 1px solid rgb(218, 217, 217);
}

// 深度选择器样式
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
  }

  .el-cascader .el-input .el-input__inner {
    font-size: 12px;
  }

  // 匹配不到样式隐藏
  .el-select-dropdown__empty {
    display: none !important;
  }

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

// 卡片容器样式
.box-card {

  // 指标间距
  .pointer_spacing {
    margin-left: 80px;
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
    margin-top: 5px;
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
    margin-top: 5px;
    color: #2c7be5;
    cursor: pointer;

    &::after {
      content: "+";
    }
  }
}
</style>
