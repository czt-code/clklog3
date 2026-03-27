<template>
  <div class="condition_rules">
    <el-row class="zc_userMannage">
      <div class="singItem">
        <div class="type_event">
          <div class="public-threeHead createTitle">创建规则:</div>
          <basicRules
            ref="basicRules"
            :pointProtoList="pointProtoList"
            :modelObject="modelObject.rules"
            :cascaderList="cascaderList"
            :pointTypeList="pointTypeList"
            :propertyList="propertyList"
          ></basicRules>
        </div>
      </div>
    </el-row>
  </div>
</template>

<script>
import basicRules from "./basicRules.vue";
import { cascaderList } from "@/utils/modelOptions/custom";
export default {
  components: {
    basicRules,
  },
  props: {
    formula: {},
    propertyList: {
      type: Object,
    },
    pointProtoList: {
      type: Array,
      default: [],
    },
    pointTypeList: {
      type: Object,
      default: { userProtoList: [], eventProtoList: [] },
    },
  },
  mounted() {
    // 规则模型数据回显
    this.$nextTick(() => {
      if (this.formula.formula) {
        //编辑状态 -- 回显模型
        let modelRules = JSON.parse(this.formula.formula);
        this.modelObject.rules.measures = modelRules.measures;
        if (modelRules.measures[0].echoObj.cascaderList) {
          this.cascaderList = modelRules.measures[0].echoObj.cascaderList;
        }
      } else {
        // 新增标签状态 -- 初始模型规则
        setTimeout(() => {
          this.$refs.basicRules.circleAddEvent();
        }, 500);
      }
    });
  },
  computed: {
    projectName() {
      return this.$store.getters.projectName;
    },
  },
  data() {
    return {
      cascaderList:cascaderList,
      modelObject: {
        valueType: "LIST", //模型类型
        rules: {
          measures: [],
        },
      },
      //日历
      // cascaderList: [
      //   {
      //     value: "absolute_time",
      //     label: "绝对时间",
      //     children: [
      //       {
      //         value: "time_scope",
      //         label: "选择范围",
      //       },
      //     ],
      //   },
      //   {
      //     value: "relative_time",
      //     label: "相对时间",
      //     children: [
      //       {
      //         value: "currentDay",
      //         label: "当天",
      //       },
      //       {
      //         value: "before1Day",
      //         label: "前1天",
      //       },
      //       {
      //         value: "before3Day",
      //         label: "前3天",
      //       },
      //       {
      //         value: "before7Day",
      //         label: "前7天",
      //       },
      //       {
      //         value: "before14Day",
      //         label: "前14天",
      //       },
      //       {
      //         value: "before30Day",
      //         label: "前30天",
      //       },
      //       {
      //         value: "custom",
      //         label: "自定义",
      //       },
      //     ],
      //   },
      // ],
    };
  },
  methods: {
    saveEvent() {
      console.log(this.modelObject, "模型定义");
    },
  },
};
</script>

<style lang="scss" scoped>
::v-deep {
  // el-radio 自定义样式
  .custom_btn {
    padding: 1px 0;
    box-sizing: border-box;
    display: flex;
    flex-direction: column;
    .el-radio-button:first-child .el-radio-button__inner {
      border-left: 0px;
      font-size: 10px;
    }
    .el-radio-button__orig-radio:checked + .el-radio-button__inner {
      font-size: 10px;
    }
    .el-radio-button:last-child .el-radio-button__inner {
      font-size: 10px;
    }
    .el-radio-button:first-child .el-radio-button__inner {
      border-radius: 4px 4px 0 0;
    }
    .el-radio-button:last-child .el-radio-button__inner {
      border-radius: 0 0 4px 4px;
    }
    .el-radio-button--small .el-radio-button__inner {
      padding: 5px;
    }
    .el-radio-button__orig-radio:checked + .el-radio-button__inner {
      color: #ffffff;
      background-color: #619ff3;
      border-color: #619ff3;
      -webkit-box-shadow: -1px 0 0 0 #619ff3;
      box-shadow: -1px 0 0 0 #619ff3;
    }
  }
}
.createTitle {
  margin: 15px 0;
  white-space: nowrap;
  line-height: 30px;
  margin-right: 30px;
}
.condition_rules {
  min-height: 180px;
  border-radius: 6px;
  .zc_userMannage {
    // 满足模块条件
    .singItem {
      .type_event {
        display: flex;
        .el-icon-remove-outline {
          color: #2c7be5;
          margin-right: 7px;
          cursor: pointer;
        }
      }
    }
  }
}
</style>
