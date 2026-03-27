<template>
  <div class="container_box">
    <el-row style="display: flex; position: relative">
      <!-- 且或 -->
      <div class="andOrNot" v-show="sequenceObj.sequence.sequences.length > 1">
        <div class="btn_line"></div>
        <el-radio-group v-model="sequenceObj.sequence.relation" size="small" class="custom_btn">
          <el-radio-button label="and" value="and">且</el-radio-button>
          <el-radio-button label="or" value="or">或</el-radio-button>
        </el-radio-group>
        <div class="btn_line"></div>
      </div>
      <!-- end -->
      <div>
        <div style="margin-left: 0px; margin-top: 15px" v-for="(item, index) in sequenceObj.sequence.sequences"
          :key="index">
          <!-- 增加绝对日期选择 -->
          <div style="display: flex">
            <div v-if="headType == 'number'" class="eg_letters number_letters">
              {{ index + 1 }}
            </div>
            <div v-else class="eg_letters number_letters" style="margin-left: 15px">
              {{ getLetterByIndex(index) }}
            </div>
            <div style="position: relative; margin-bottom: 5px">
              <el-cascader :show-all-levels="true" style="width: 250px; z-index: 100" v-model="item.echoObj.timeScope"
                :options="cascaderList" @change="clickCascader($event, index, item)" :active-item-change="true"
                filterable></el-cascader>
              <div style="position: absolute; top: 3px; height: 30px">
                <el-date-picker ref="datePickerShow" v-model="item.echoObj.datePicker" type="daterange"
                  range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" value-format="yyyy-MM-dd"
                  :picker-options="pickerOptions" @change="checkDateEvent($event, item)" @blur="dateBlur($event, item)">
                </el-date-picker>
              </div>
              <div style="position: absolute; top: 3px; height: 30px">
                <el-popover ref="customPover" placement="bottom" title="相对时间/时间范围" width="300"
                  style="background: #fff !important" trigger="click" @hide="handleHide(item)">
                  <div slot="reference" style="height: 30px; width: 250px; background: #fff"></div>
                  <div>
                    <div class="pover_inner">请输入1-365范围内的整数</div>
                    <div class="pover_inner" style="display: flex; margin-top: 5px">
                      开始时间: 前
                      <el-input-number class="customNum" v-model="item.echoObj.startNum" :min="1" :max="365"
                        label="请输入天数"></el-input-number>
                    </div>
                    <div class="pover_inner" style="margin: 15px 0">
                      结束时间: 前
                      <el-input-number class="customNum" v-model="item.echoObj.endNum" :min="1" :max="365"
                        label="请输入天数"></el-input-number>
                    </div>
                    <div class="pover_inner">
                      <el-button class="zc_btn_default" @click="closePover(index)">取消</el-button>
                      <el-button class="zc_btn" @click="closePover(index, true, item)">确定</el-button>
                    </div>
                  </div>
                </el-popover>
              </div>
            </div>
            <p class="customSpace" style="line-height: 32px">依次做过</p>
            <i class="el-icon-close delete_btn" @click="sequenceObj.sequence.sequences.splice(index, 1)"></i>
          </div>

          <!-- end -->
          <!-- :pointTypeList="pointTypeList" -->
          <sequenceCard ref="sequenceCardRef" :sequenceObject="item" :modelObject="sequenceObj"
            :pointProtoList="pointProtoList" :propertyList="propertyList" :letters="index"></sequenceCard>
        </div>
      </div>
    </el-row>
    <div :style="sequenceObj.sequence.sequences.length == 1
      ? 'margin-left: 40px'
      : 'margin-left: 40px'
      " v-if="sequenceObj.sequence.sequences.length == 0" class="circle add_icon pointer_spacing"
      @click="circleAddEvent()"></div>
    <div v-else style="
        font-size: 14px;
        color: #2c7be5;
        position: relative;

        cursor: pointer;
        display: flex;
      " :style="sequenceObj.sequence.sequences.length == 1 ? 'left: 10px;' : 'left: 55px;'" @click="circleAddEvent()">
      <i class="el-icon-plus"></i>添加事件
    </div>
  </div>
</template>

<script>
import { copyObj } from "@/utils/copy";
import sequenceCard from "./sequenceCard.vue";
export default {
  components: {
    sequenceCard,
  },
  props: {
    sequenceObj: {}, //模型数据
    pointProtoList: {},
    headType: "",
    cascaderList: {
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
  },
  computed: {
    projectName() {
      return this.$store.getters.projectName;
    },
  },
  data() {
    return {
      // 日历测试
      pickerOptions: {
        shortcuts: [
          {
            text: "最近一周",
            onClick(picker) {
              const end = new Date();
              const start = new Date();
              start.setTime(start.getTime() - 3600 * 1000 * 24 * 7);
              picker.$emit("pick", [start, end]);
            },
          },
          {
            text: "最近一个月",
            onClick(picker) {
              const end = new Date();
              const start = new Date();
              start.setTime(start.getTime() - 3600 * 1000 * 24 * 30);
              picker.$emit("pick", [start, end]);
            },
          },
          {
            text: "最近三个月",
            onClick(picker) {
              const end = new Date();
              const start = new Date();
              start.setTime(start.getTime() - 3600 * 1000 * 24 * 90);
              picker.$emit("pick", [start, end]);
            },
          },
        ],
      },
      eventType: null,
      event_displayName: "",
    };
  },
  mounted() { },
  methods: {
    getLetterByIndex(index) {
      if (index < 0 || index >= 26) {
        return String.fromCharCode(65 + (index % 26));
      }
      return String.fromCharCode(65 + index); // 65 是大写字母 A 的 ASCII 编码
    },
    circleAddEvent() {
      // 设置初始值
      this.pointProtoList.map((item, index) => {
        item.displayName = item.groupName;
        item.name = item.groupName;
        item.events.map((sub, sub_index) => {
          if (sub_index == 0 && index == 0) {
            this.eventType = sub.name;
            this.event_displayName = sub.displayName;
          }
        });
      });
      // end

      let params = {
        eventName: this.eventType,
        name: this.event_displayName,
        // aggregator: "",
        // field:"",
        // fieldType:'',
        filter: {
          relation: "and",
          filters: [],
        },
      };
      let measures = [];
      // 依次默认增加两个事件
      measures.push(params);
      measures.push(copyObj(params));

      this.sequenceObj.sequence.sequences.push({
        // measures: measures,
        steps: measures,
        earlistTime: "-1day",
        latestTime: "now",
        echoObj: {
          lastRelativeTime: ["relative_time", "-1day"],
          timeScope: ["relative_time", "-1day"],
          lastAbsoluteTime: [],
          datePicker: [], //日期
          startNum: null,
          endNum: null,
        },
      });
      //  console.log(this.sequenceObj, "this.sequenceObj---");
    },
    //日历控件关闭后的操作
    checkDateEvent(val, item) {
      console.log(item, "item---");
      let obj = {
        label: val[0] + "~" + val[1],
        value: val[0] + "~" + val[1],
      };
      this.cascaderList[0].children.push(obj);
      this.cascaderList[0].children = this.cascaderList[0].children.filter(
        (object, index, self) =>
          index === self.findIndex((t) => t.label === object.label)
      );

      // 进行赋值
      let newlevel = item.echoObj.timeScope;
      newlevel[1] = val[0] + "~" + val[1];
      this.$set(item.echoObj, "timeScope", newlevel);
      // 后端字段进行赋值 earlist和latest字段
      // item.earlistTime = val[1];
      // item.latestTime = val[0];
      item.earlistTime = Math.floor(new Date(val[0]).getTime() / 1000)
      item.latestTime = Math.floor(new Date(val[1]).getTime() / 1000);
      //缓存绝对时间 非自定义上次数据
      item.echoObj.lastAbsoluteTime = newlevel;
    },

    dateBlur(val, item) {
      if (item.echoObj.lastAbsoluteTime.length > 0) {
        this.$set(item.echoObj, "timeScope", item.echoObj.lastAbsoluteTime);
      } else {
        this.$set(item.echoObj, "timeScope", item.echoObj.lastRelativeTime);
      }
    },
    clickCascader(val, index, item) {
      // 自定义事件
      if (val.length > 1) {
        if (val[1] == "custom") {
          // pover 自定义天数
          this.$refs.customPover[index].showPopper = true;
        } else if (val[1] == "time_scope") {
          // 自定义日期范围
          this.$refs.datePickerShow[index].focus();
        } else {

          // 设置后端字段进行赋值 earlist和latest字段
          let dateTime = this.splitDateRange(val[1]);
          if (dateTime) {
            if (
              dateTime[0] && dateTime[1] &&
              this.isValidDateStr(dateTime[0]) &&
              this.isValidDateStr(dateTime[1])
            ) {
              console.log("符合规则")
              // 转换为时间戳（秒）
              item.earlistTime = Math.floor(new Date(dateTime[0]).getTime() / 1000);
              item.latestTime = Math.floor(new Date(dateTime[1]).getTime() / 1000);
            }
          } else {
            // 直接选择联级相对时间段
            item.earlistTime = val[1];
            item.latestTime = "now";
          }
        }
      }
    },
    isValidDateStr(str) {
      // 允许YYYY-M-D或YYYY-MM-DD，分隔符为-或/
      const reg = /^\d{4}[-/]\d{1,2}[-/]\d{1,2}$/;
      if (!reg.test(str)) return false;
      const d = new Date(str.replace(/-/g, '/')); // 兼容Safari
      return !isNaN(d.getTime());
    },
    splitDateRange(dateRange) {
      if (dateRange.includes("~")) {
        return dateRange.split("~");
      }
      return null; // 如果没有 '~'，返回 null 或其他你想返回的值
    },
    closePover(index, isTrue, item) {
      // 相对时间自定义天数   新增类
      if (isTrue) {
        item.echoObj.lastAbsoluteTime = [];
        if (item.echoObj.startNum < item.echoObj.endNum) {
          return this.$message.error("开始时间必须早于结束时间");
        }
        this.datePickerOptions(item);
      }
      this.$refs.customPover[index].doClose();
    },
    datePickerOptions(item) {
      let obj = {
        label:
          "前" +
          item.echoObj.startNum +
          "天" +
          "到前" +
          item.echoObj.endNum +
          "天",
        // value: item.echoObj.startNum + "-" + item.echoObj.endNum,
        value:
          `${"-"}${item.echoObj.startNum}${"day"}` +
          "~" +
          `${"-"}${item.echoObj.endNum}${"day"}`,
        custom: true,
      };

      // 方式二   去重
      this.cascaderList[1].children.push(obj);
      this.cascaderList[1].children = this.cascaderList[1].children.filter(
        (object, index, self) =>
          index === self.findIndex((t) => t.label === object.label)
      );

      // 进行赋值
      let newlevel = item.echoObj.timeScope;
      // newlevel[1] = item.echoObj.startNum + "-" + item.echoObj.endNum;
      newlevel[1] =
        `${"-"}${item.echoObj.startNum}${"day"}` +
        "~" +
        `${"-"}${item.echoObj.endNum}${"day"}`;
      this.$set(item.echoObj, "timeScope", newlevel);

      // 后端字段进行赋值 earlist和latest字段
      item.earlistTime = `${"-"}${item.echoObj.startNum}${"day"}`;
      item.latestTime = `${"-"}${item.echoObj.endNum}${"day"}`;
      //缓存相对时间非自定义上次数据
      item.echoObj.lastRelativeTime = newlevel;
    },
    handleHide(item, index) {
      if (item.echoObj.lastAbsoluteTime.length > 0) {
        this.$set(item.echoObj, "timeScope", item.echoObj.lastAbsoluteTime);
      } else {
        this.$set(item.echoObj, "timeScope", item.echoObj.lastRelativeTime);
      }
    },
    // end
  },
};
</script>
<style lang="scss" scoped>
.delete_btn {
  cursor: pointer;
  font-size: 16px;
  margin: 0 8px;
  line-height: 37px;
  color: rgb(188, 188, 188);
}

// 自定义组件

.pover_inner {
  display: flex;
  font-size: 14px;
  line-height: 35px;
  background: #fff;
}

.customSpace {
  font-size: 13px;
  color: #514f4f !important;
  // padding: 0 10px;
  white-space: nowrap;
  line-height: 10px;
}

.number_letters {
  // margin-left: 40px;
  width: 25px;
  height: 25px;
  border-radius: 50%;
  background-color: #2c7be5;
  color: #fff !important;
  display: flex;
  justify-content: center;
  align-items: center;
  line-height: 30px;
  font-size: 15px;
  font-weight: 400;
}

.eg_letters {
  color: rgb(101, 100, 100);
  width: 25px;
  height: 25px;
  font-size: 14px;
  margin-top: 5px;
  display: flex;
  justify-content: center;
  align-items: center;
  font-weight: 400;
  margin-right: 10px;
}

::v-deep {

  // 天数el-input-number 自定义
  .el-input-number--medium {
    width: 160px !important;
  }

  .customNum {
    margin-left: 5px;

    .el-input--medium .el-input__inner {
      height: 30px;
    }
  }

  .el-button--medium {
    height: 30px;
  }

  //日期
  .el-range-editor--medium.el-input__inner {
    height: 30px;
    width: 250px;
  }

  .el-popover {
    background: #fff;
  }

  // end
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

.container_box {
  margin: 10px;

  // 且或
  .andOrNot {
    margin: 0 20px;
    color: gray;
    font-size: 13px;
    position: relative;
    left: 20px;
    // height: calc(100% - 0px);
    display: flex;
    top: 0px;
    flex-direction: column;
    justify-content: center;
    align-items: center;

    .btn_line {
      width: 1px;
      height: 100%;
      border-right: 1px solid rgb(218, 217, 217);
    }
  }

  .circle {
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
}
</style>
