<template>
  <div class="condition_rules">
    <el-row class="zc_userMannage">
      <!-- 一级且或条件 -->
      <div class="andOrNot">
        <div class="btn_line"></div>
        <el-radio-group
          v-model="modelObject.relation"
          size="small"
          class="custom_btn"
        >
          <el-radio-button label="and" value="and">且</el-radio-button>
          <el-radio-button label="or" value="or">或</el-radio-button>
        </el-radio-group>
        <div class="btn_line"></div>
      </div>
      <!-- 满足条件类型 -->
      <div class="singItem">
        <div class="type_event">
          <div class="public-threeHead">用户属性满足</div>
          <attributeRules
            style="height: auto"
            ref="attributeRules"
            :pointProtoList="pointProtoList"
            :fieldTypeList="fieldTypeList"
            :modelObject="modelObject.rules"
            :propertyList="propertyList"
          ></attributeRules>
        </div>
        <div class="type_event">
          <div class="public-threeHead">用户行为满足</div>
          <behaviorRules
            ref="behaviorRules"
            :pointProtoList="pointProtoList"
            :modelObject="modelObject.rules"
            :cascaderList="cascaderList"
            :propertyList="propertyList"
            :pointTypeList="pointTypeList"
          ></behaviorRules>
        </div>
        <div class="type_event">
          <div class="public-threeHead">行为序列</div>
          <!-- :sequenceObj="modelObject.rules.sequence." -->
          <sequenceRules
            ref="sequenceRules"
            :sequenceObj="modelObject.rules"
            :cascaderList="cascaderList"
            :pointProtoList="pointProtoList"
            :propertyList="propertyList"
          ></sequenceRules>
          <!-- :pointTypeList="pointTypeList" -->
        </div>
      </div>
    </el-row>
  </div>
</template>

<script>
import attributeRules from "./typeRules/attributeRules.vue";
import behaviorRules from "./typeRules/behaviorRules.vue";
import sequenceRules from "./typeRules/sequenceRules.vue";
export default {
  components: {
    attributeRules,
    behaviorRules,
    sequenceRules,
  },
  props: {
    modelObject: {
      type: Object,
      default: {},
    },
    // (事件 / 用户)  全局
    pointProtoList: {
      type: Array,
      default: [],
    },
    cascaderList: {
      type: Array,
      default: [],
    },
    pointTypeList: {
      type: Object,
      default: { userProtoList: [], eventProtoList: [] },
    },
    // 公共 (事件 / 用户) 局部
    propertyList: {
      type: Object,
      default: {
        commonPropertySum: [], //共用事件属性
        userProperties: [], //共用用户属性
      },
    },
  },
  mounted() {},
  computed: {
    projectName() {
      return this.$store.getters.projectName;
    },
  },
  data() {
    return {
      fieldTypeList: [], //几个按钮类型
    };
  },
  methods: {
    saveEvent() {
      // console.log(this.modelObject, "模型定义");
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

.condition_rules {
  width: 60%;
  // margin: 30px 0 20px;
  min-height: 180px;
  border-radius: 6px;
  .zc_userMannage {
    display: flex;
    // 且或
    .andOrNot {
      // min-height: 200px;
      color: gray;
      font-size: 13px;
      position: absolute;
      left: 0px;
      height: calc(100% - 0px);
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
    // 满足模块条件
    .singItem {
      margin-left: 30px;
      .type_event {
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
