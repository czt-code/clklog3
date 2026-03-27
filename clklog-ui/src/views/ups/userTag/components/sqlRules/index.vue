<template>
    <div class="condition_rules">
      <el-row class="zc_userMannage">
        <div class="singItem">
          <div class="type_event">
            <div class="public-threeHead createTitle">创建规则:</div>
            <basicRules
              ref="basicRules"
            ></basicRules>
          </div>
        </div>
      </el-row>
    </div>
  </template>
  
  <script>
  import basicRules from "./basicRules.vue";
  export default {
    components: {
      basicRules,
    },
    props: {
    },
    mounted() {
    },
    computed: {
      projectName() {
        return this.$store.getters.projectName;
      },
    },
    data() {
      return {
        modelObject: {
          rules: {
            measures: [],
          },
        },
      };
    },
    methods: {
      saveEvent() {
        // console.log(this.modelObject, "模型定义");
        // console.log(JSON.stringify(this.modelObject), "模型定义");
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
  