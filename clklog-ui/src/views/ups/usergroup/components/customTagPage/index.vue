<template>
  <div>
    <!-- max-height: calc(100vh - 670px); -->
    <div style="overflow: auto">
      <div
        class="modelOptions"
        v-for="(item, index) in tagModelList.ruleList"
        :key="index"
      >
        <div class="rules_zc_th">
          <!-- <div style="display: flex">
            <div class="eg_letters number_letters">{{ index + 1 }}</div>
            <div class="rules_zc_lable">第{{ index + 1 }}层</div>
            <el-input
              style="width: 400px"
              v-model="item.name"
              placeholder="请输入分层名称"
            ></el-input>
          </div> -->
          <!-- 删除按钮 -->
          <div style="display: flex">
            <i
              v-if="tagModelList.ruleList.length > 1"
              class="custom_icon el-icon-close"
              @click="tagModelList.ruleList.splice(index, 1)"
            ></i>
            <!-- 点击展开 -->
            <i
              v-show="item.isCollapse"
              style="margin-left: 15px"
              @click="isCollapseEvent(item, false)"
              class="custom_icon el-icon-arrow-down"
            ></i>
          </div>
        </div>
        <!-- 主内容 -->
        <div v-show="!item.isCollapse" style="display: flex; padding-top: 10px">
          <div class="public-threeHead createTitle">创建规则:</div>
          <tagRules
            ref="tagRules"
            :modelObject="item"
            :cascaderList="cascaderList"
            :pointProtoList="pointProtoList"
            :propertyList="propertyList"
          ></tagRules>
        </div>
        <!-- 点击折叠 -->
        <!-- <i
          v-show="!item.isCollapse"
          @click="isCollapseEvent(item, true)"
          class="custom_icon el-icon-arrow-up"
        ></i> -->
      </div>
    </div>
    <!-- <div class="addLamination" @click="addLevelEvent">
      <i class="el-icon-plus"></i>
      新建分层
    </div> -->
  </div>
</template>

<script>
import tagRules from "./tagRules.vue";
export default {
  components: {
    tagRules,
  },
  watch: {
    // 用于监听模型变化-实现重新预估操作
    tagModelList: {
      handler(newVal, oldVal) {
        this.$nextTick(() => {
          if (JSON.stringify(newVal.ruleList) != this.formula.formula) {
            if (this.$route.query.id) {
              this.$emit("reEstimate");
            }
          }
        });
      },
      deep: true,
    },
  },
  props: {
    formula: {},
    // 公共 (事件 / 用户) 局部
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
  },
  mounted() {
    // 规则模型数据回显
    this.$nextTick(() => {
      if (this.formula) {
        if (
          this.formula.createType == "规则创建" ||
          this.formula.createType == "自定义规则"
        ) {
          let modelRules = JSON.parse(this.formula.formula);
          this.tagModelList.ruleList = modelRules;
          // 日历自定义列表
          let rules = modelRules[0].rules;
          if (
            rules.behavior.measures.length > 0 &&
            rules.behavior.measures[0].echoObj.cascaderList
          ) {
            this.cascaderList = rules.behavior.measures[0].echoObj.cascaderList;
          } else if (
            rules.sequence.sequences.length > 0 &&
            rules.sequence.measures[0].echoObj.cascaderList
          ) {
            this.cascaderList =
              rules.sequence.sequences[0].echoObj.cascaderList;
          }
        }
      }
    });
  },
  data() {
    return {
      tagModelList: {
        valueType: "STRING", //模型类型
        ruleList: [
          {
            rules: {
              attribute: { filters: [] },
              behavior: {
                relation: "and",
                measures: [],
              },
              sequence: {
                sequences: [],
                relation: "and",
              },
            },
            relation: "and",
            name: true,
          },
        ],
      },
      //日历
      cascaderList: [
        {
          value: "absolute_time",
          label: "绝对时间",
          children: [
            {
              value: "time_scope",
              label: "选择范围",
            },
          ],
        },
        {
          value: "relative_time",
          label: "相对时间",
          children: [
            {
              value: "0day",
              label: "当天",
            },
            {
              value: "-1day",
              label: "前1天",
            },
            {
              value: "-3day",
              label: "前3天",
            },
            {
              value: "-7day",
              label: "前7天",
            },
            {
              value: "-14day",
              label: "前14天",
            },
            {
              value: "-30day",
              label: "前30天",
            },
            {
              value: "custom",
              label: "自定义",
            },
          ],
        },
      ],
    };
  },

  methods: {
    getLetterByIndex(index) {
      if (index < 0 || index >= 26) {
        return String.fromCharCode(65 + (index % 26));
      }
      return String.fromCharCode(65 + index); // 65 是大写字母 A 的 ASCII 编码
    },

    isCollapseEvent(item, flag) {
      this.$set(item, "isCollapse", flag);
    },
    addLevelEvent() {
      let params = {
        rules: {
          attribute: { measures: [] },
          behavior: {
            relation: "and",
            measures: [],
          },
          sequence: {
            sequences: [],
            relation: "and",
          },
        },
        relation: "and",
        name: "",
      };
      this.tagModelList.ruleList.push(params);
    },
  },
};
</script>

<style lang="scss" scoped>
::v-deep {
  .el-form-item {
    margin-bottom: 20px;
  }
  .el-form-item__label {
    font-size: 13px;
    font-weight: 500;
    text-align: right;
    color: #4d4d4d;
    padding-right: 30px;
  }
  .el-textarea__inner {
    font-size: 13px;
  }
  .el-input--medium .el-input__inner {
    font-size: 13px;
    height: 30px;
    line-height: 30px;
  }
  .el-select .el-input.is-disabled .el-input__inner {
    height: 30px;
  }
  .el-radio {
    margin-right: 10px;
  }
}
.custom_icon:hover {
  color: #2c7be5;
}

.createTitle {
  line-height: 30px;
  margin-right: 30px;
}
.customTitle {
  color: #2c7be5;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
}
.modelOptions {
  margin: 15px 0;
  // padding: 15px;
  border-radius: 6px;
  box-sizing: border-box;
  overflow-y: auto;
  // border: 1px solid #ede9e9;
  .custom_icon {
    font-size: 25px;
    font-weight: 500;
    cursor: pointer;
    display: flex;
    justify-content: flex-end;
  }

  .rules_zc_th {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin: 10px 0;
    margin-bottom: 10px;
    line-height: 30px;
    .rules_zc_lable {
      color: #2c7be5;
      font-size: 15px;
      font-weight: 600;
      padding: 0 50px 0 15px;
    }
    .number_letters {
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
      margin-top: 2px;
      width: 25px;
      height: 25px;
      font-size: 14px;
      display: flex;
      justify-content: center;
      align-items: center;
      font-weight: 400;
    }
  }
}
// 新建分层
.addLamination {
  cursor: pointer;
  display: flex;
  font-size: 16px;
  font-weight: 600;
  color: #2c7be5;
  width: 100px;
  margin: 30px 0;
  .el-icon-plus {
    font-weight: 600;
    margin-right: 10px;
  }
}
</style>
