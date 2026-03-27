<template>
  <div style="position: relative">
    <customTagPage
      :pointProtoList="pointProtoList"
      :propertyList="propertyList"
      ref="customTagPage"
      byPortrait
    ></customTagPage>
    <div
      v-if="portraitInfo.lastExecuteEndTime"
      style="
        position: absolute;
        width: calc(100% - 50px);
        height: calc(100% - 5px);
        top: 0px;
        z-index: 888;
        cursor: not-allowed;
        background: rgb(200, 202, 203);
        border-radius: 6px;
        opacity: 0.2;
      "
    ></div>
  </div>
</template>

<script>
import { add, update } from "@/api/upsapi/groupportrait";
import { getlistpage } from "@/api/upsapi/usergroup";
import { getTreeList } from "@/api/upsapi/categorymanage";
import { estimate } from "@/api/upsapi/groupportrait";
import {
  propertyTypeList,
  conditionList,
  sortList,
} from "@/utils/modelOptions/group-limit";
import filterBar from "./components/filterBar.vue";
import estimateDialog from "./components/estimate-dialog.vue";
import { customTagPage } from "./components/index";
// 接口
import {
  getGroupedPropertiesApi,
  getListNoGroupEventApi,
  getCommonPropertyListApi,
} from "@/api/sysmanage/manageEvent";
import { copyObj } from "@/utils/copy";
import { estimateList } from "@/utils/modelOptions/custom";
import { verificaRules, isEmptyParams } from "@/utils/index";
import { mergeCommonPropertiesToEvents } from '@/utils/mergeEventProperties';
export default {
  components: {
    filterBar,
    customTagPage,
    estimateDialog,
  },
  computed: {
    projectName() {
      return this.$store.getters.projectName;
    },
    sortList() {
      return sortList;
    },
    conditionList() {
      return conditionList;
    },
    propertyTypeList() {
      return propertyTypeList;
    },
    estimateList() {
      return estimateList;
    },
  },
  props: {
    portraitInfo: {},
  },
  watch: {
    $route(to, from) {},
  },
  mounted() {
    this.getPrototype();
    this.getTreeListApi();
  },
  data() {
    return {
      getPortraitList: {},
      fromPath: "",
      checked: false,
      tagTree: [],
      createIndex: {}, //分群类型
      formula: {}, //是否编辑模型
      hourOptions: [],
      updateTimeList: [
        {
          value: "day",
          label: "天",
        },
      ],

      estimate: "all",
      description: "",
      // 规则
      ruleForm: {
        displayName: "",
        description: "",
        key: "",
        updateType: "例行",
        frequency: "天",
        frequencyTime: "00:00",
        returnUserLimitSetting: {
          source_type: "随机",
          sort_profile: "",
          sort_asc: "",
          limit: "",
        },
      },
      typeLable: "",
      // 初始data
      pointProtoList: [], //全部指标
      propertyList: {
        //公用属性
        commonPropertySum: [], //共用事件属性
        userProperties: [], //共用用户属性
        userGroupList: [], //用户分群
        userTagList: [], //用户标签
      },
      //属性的全部list
      pointTypeList: {
        //用户属性-事件属性
        userProtoList: [],
        eventProtoList: [],
      },
      finishFlag: false,
      copyShowFlag: true,
      allowSaving: false,
    };
  },
  methods: {
    // 临时调试标签接口
    getTreeListApi() {
      getTreeList({ projectName: this.projectName }).then((response) => {
        if (response.data) {
          const transform = (arr) => {
            return arr.map((item) => {
              let newItem = {
                name: item.tableName ? item.tableName : item.id, // 把 id 改为 name
                displayName: item.displayName,
                tableName: item.tableName,
                dataType: item.valueType,
              };
              if (!item.tag && item.children) {
                newItem.children = transform(item.children);
              }
              return newItem;
            });
          };
          // 转换结果
          let result = transform(response.data);
          this.propertyList.userTagList = result;

          this.userGroupInit();
        }
      });
    },
    userGroupInit() {
      let params = {
        pageSize: 100,
        pageIndex: 1,
        projectName: this.projectName,
        updateType: "",
        status: "",
        endMatchTime: "",
        createType: "",
        search: "",
      };
      getlistpage(params).then((res) => {
        if (res.code == 200) {
          this.propertyList.userGroupList = res.data.rows;
          // 设置渲染名
          this.propertyList.userGroupList.map((item) => {
            item.name = item.tableName;
          });
          this.getCommonPropertyList();
          this.getListEventPrototype("事件"); //获取指标属性
        }
      });
    },
    //更新详情和添加对比事件触发
    updatePropTransfer(res, index) {
      this.getPortraitList = res;
      this.parseEvent(index);
    },
    parseEvent(index) {
      this.formula = this.getPortraitList;
      this.$refs.customTagPage.updateModelTransfer(this.formula, index);
    },

    consoModelEvent(type, index, flag) {
      let gropPortraitInfo = JSON.parse(
        localStorage.getItem("gropPortraitInfo")
      );
      let portraitNameList = [];
      if (gropPortraitInfo && gropPortraitInfo.formula) {
        portraitNameList = gropPortraitInfo.formula.map((item) => item.name);
      }
      if (flag == "打印模型") {
        let ruleList = copyObj(this.$refs.customTagPage.tagModelList.ruleList);
        console.log("打印模型-->", JSON.stringify(ruleList[0]));
        return;
      } else {
        let ruleList = copyObj(this.$refs.customTagPage.tagModelList.ruleList);

        // 数据源设置cascaderList;
        if (ruleList[0].rules.behavior.measures.length > 0) {
          ruleList[0].rules.behavior.measures[0].echoObj.cascaderList =
            this.$refs.customTagPage.cascaderList;
        } else if (ruleList[0].rules.sequence.sequences.length > 0) {
          ruleList[0].rules.sequence.sequences[0].echoObj.cascaderList =
            this.$refs.customTagPage.cascaderList;
        }

        // ***** 设置校验规则 *****
        this.$refs.customTagPage.tagModelList.ruleList.map((item, index) => {
          this.$set(item.rules, "isValid", true);
        });
        let isEmpty = false;
        let isPass = null;
        let isName = false;
        for (let i = 0; i < ruleList.length; i++) {
          let item = ruleList[i];
          // if (!item.displayName) {
          if (!item.name) {
            isName = false;
            break;
          } else {
            isName = true;
          }
          // 判断条件合并到一个表达式中，避免重复代码
          const isItemInvalid =
            item.rules.attribute.filters.length === 0 &&
            item.rules.behavior.measures.length === 0 &&
            item.rules.sequence.sequences.length === 0;
          if (isItemInvalid) {
            isPass = i;
            break; // 找到第一个无效项时跳出循环
          }
          // 属性判断
          if (item.rules.attribute.filters.length > 0) {
            let itemJ = item.rules.attribute.filters;
            for (let j = 0; j < itemJ.length; j++) {
              for (let k = 0; k < itemJ[j].conditions.length; k++) {
                let singCondition = itemJ[j].conditions[k];
                let paramsLength = verificaRules(singCondition.function);
                if (paramsLength > 0) {
                  // 判断时间区间-多个选择事件是否为空
                  if (
                    paramsLength > 1 &&
                    singCondition.params.length !== paramsLength
                  ) {
                    isEmpty = true;
                    break;
                  }
                  // 判断条件是否为空值
                  if (isEmptyParams(singCondition.params)) {
                    isEmpty = true;
                    break;
                  }
                }
              }
              // 如果 isEmpty 已经被设置为 true，可以跳出外层循环
              if (isEmpty) {
                break;
              }
            }
          }
          // 行为判断
          if (!isEmpty && item.rules.behavior.measures.length > 0) {
            let itemM = item.rules.behavior.measures;
            for (let m = 0; m < itemM.length; m++) {
              let params = itemM[m].params;
              let paramsLength = verificaRules(itemM[m].function);
              // 提前判断 params 是否为空或长度不匹配
              if (paramsLength > 0) {
                if (paramsLength > 1 && params.length !== paramsLength) {
                  isEmpty = true;
                  break;
                }
                // 判断条件是否为空值
                if (isEmptyParams(params)) {
                  isEmpty = true;
                  break;
                }
              }
              if (!isEmpty) {
                let itemN = itemM[m].filter.filters;
                for (let n = 0; n < itemN.length; n++) {
                  if (itemN[n].conditions) {
                    for (let o = 0; o < itemN[n].conditions.length; o++) {
                      let itemO = itemN[n].conditions[o];
                      let paramsLength = verificaRules(itemO.function);
                      let params = itemO.params;
                      // 校验空值
                      if (paramsLength > 0) {
                        if (
                          paramsLength > 1 &&
                          params.length !== paramsLength
                        ) {
                          isEmpty = true;
                          break;
                        }
                        if (isEmptyParams(params)) {
                          isEmpty = true;
                          break;
                        }
                      }
                    }
                  }
                  if (isEmpty) {
                    break;
                  }
                }
              }
            }
          }
          // 行为序列
          if (!isEmpty && item.rules.sequence.sequences.length > 0) {
            let itemM = item.rules.sequence.sequences;
            for (let m = 0; m < itemM.length; m++) {
              let stepsM = itemM[m].steps;
              for (let n = 0; n < stepsM.length; n++) {
                if (stepsM[n].filter.filters.length > 0) {
                  let itemN = stepsM[n].filter.filters;
                  for (let o = 0; o < itemN.length; o++) {
                    for (let p = 0; p < itemN[o].conditions.length; p++) {
                      let itemP = itemN[o].conditions[p];

                      let paramsLength = verificaRules(itemP.function);
                      let params = itemP.params;
                      // 提前判断 params 是否为空或长度不匹配
                      if (paramsLength > 0) {
                        if (
                          paramsLength > 1 &&
                          params.length !== paramsLength
                        ) {
                          isEmpty = true;
                          break;
                        }
                        if (isEmptyParams(params)) {
                          isEmpty = true;
                          break;
                        }
                      }
                    }
                  }
                }
              }
              if (isEmpty) {
                break;
              }
            }
          }
        }
        // 输出结果，若无符合条件的项则是 null
        if (isPass != null || isEmpty) {
          this.allowSaving = false;
          if (isEmpty) {
            this.$message.error(`规则条件不能为空`);
          } else {
            this.$message.error(`规则不合法`);
          }
        } else if (!isName) {
          this.allowSaving = false;
          this.$message.error(`画像人群名称不能为空1`);
        } else {
          this.allowSaving = true;
        }
        // 不满足条件终止
        if (!this.allowSaving) return;
        // 增加预估loading事件
        this.$emit('loadingEvent');

        if (type == "添加对比人群" || type == "添加目标人群") {
          if (portraitNameList.includes(ruleList[0].name)) {
            return this.$message.error(
              "画像人群名称不能重复，请修改后在进行保存"
            );
          } else {
            this.estimateApiEvent(type, index, ruleList, gropPortraitInfo);
          }
        } else {
          if (portraitNameList[index] == ruleList[0].name) {
            this.estimateApiEvent(type, index, ruleList, gropPortraitInfo);
          } else {
            if (portraitNameList.includes(ruleList[0].name)) {
              return this.$message.error(
                "画像人群名称不能重复，请修改后在进行保存"
              );
            } else {
              this.estimateApiEvent(type, index, ruleList, gropPortraitInfo);
            }
          }
        }
      }
    },
    estimateApiEvent(type, index, ruleList, gropPortraitInfo) {
      estimate({
        projectName: this.projectName,
        formula: JSON.stringify(ruleList),
        createType: "群画像规则",
      }).then((res) => {
        // 重置父组件的预估状态
        this.$emit('resetEstimatingState');
        
        let isEmpty = (res.data[0] && res.data[0].count) || "";
        if (!isEmpty) {
          return this.$confirm(
            "该规则下的用户人群数量为0，请调整规则后再保存！",
            "提示",
            {
              confirmButtonText: "确认",
              cancelButtonText: "取消",
              cancelButtonClass: "custom-cancel-button",
              type: "warning",
              customClass: "my-confirm",
              closeOnClickModal: false,
            }
          ).then(() => {
            this.savePortraitCompare(type, index, ruleList, gropPortraitInfo);
          });
        } else {
          this.savePortraitCompare(type, index, ruleList, gropPortraitInfo);
        }
      }).catch((error) => {
        // 接口请求失败时也要重置状态
        this.$emit('resetEstimatingState');
        console.error('预估接口请求失败:', error);
      });
    },
    savePortraitCompare(type, index, ruleList, gropPortraitInfo) {
      if (this.$route.query.id) {
        if (type == "更新目标人群") {
          gropPortraitInfo.formula[index] = ruleList[0];
          let params = {
            createType: "群画像规则",
            id: gropPortraitInfo.id,
            displayName: ruleList[0].name,
            formula: JSON.stringify(gropPortraitInfo.formula),
          };
          update(params).then((res) => {
            if (res.code == 200) {
              this.$emit("groupPortrait", res.data, type);
              this.$message.success("更新成功");
            }
            // 确保保存完成后重置状态
            this.$emit('resetEstimatingState');
          });
        } else if (type == "更新对比人群") {
          gropPortraitInfo.formula[index] = ruleList[0];
          let params = {
            id: gropPortraitInfo.id,
            displayName: gropPortraitInfo.displayName,
            formula: JSON.stringify(gropPortraitInfo.formula),
            createType: "群画像规则",
          };
          update(params).then((res) => {
            if (res.code == 200) {
              this.$emit("groupPortrait", res.data, type);
              this.$message.success("更新成功");
            }
            // 确保保存完成后重置状态
            this.$emit('resetEstimatingState');
          });
        } else if (type == "添加对比人群") {
          gropPortraitInfo.formula.push(ruleList[0]);
          let params = {
            id: gropPortraitInfo.id,
            displayName: gropPortraitInfo.displayName,
            formula: JSON.stringify(gropPortraitInfo.formula),
            createType: "群画像规则",
          };
          update(params).then((res) => {
            if (res.code == 200) {
              this.$emit("groupPortrait", res.data, type);
              this.$message.success("添加成功");
            }
            // 确保保存完成后重置状态
            this.$emit('resetEstimatingState');
          });
        }
      } else {
        // 默认添加目标人群
        let params = {
          projectName: this.projectName,
          displayName: ruleList[0].name,
          formula: JSON.stringify(ruleList),
          createType: "群画像规则",
        };
        add(params).then((res) => {
          if (res.code == 200) {
            this.$emit("groupPortrait", res.data);
            this.$message.success("添加成功");
          }
          // 确保保存完成后重置状态
          this.$parent.resetEstimatingState();
        });
      }
    },

    checkAndPrint(str) {
      if (!str) {
        return "";
      }
      const regex = /_10[0-9]/g; // 正则表达式匹配以 _10 开头的数字

      const matches = str.match(regex);
      if (matches) {
        const lastMatch = matches[matches.length - 1];
        return lastMatch.match(/_(\d+)/)[1];
      } else {
      }
    },

    handleMethod(val) {
      if (val == "手动" && !this.ruleForm.returnUserLimitSetting.source_type) {
        // this.ruleForm.returnUserLimitSetting.source_type = "随机";
      }
    },
    handleInput() {
      // 确保输入的值不低于1
      if (
        this.ruleForm.returnUserLimitSetting.limit &&
        this.ruleForm.returnUserLimitSetting.limit < 1
      ) {
        this.ruleForm.returnUserLimitSetting.limit = 1;
      }
    },
    generateRandomKey() {
      let randomNumber = "";
      randomNumber = this.$options.filters.createUniqueString();
      return randomNumber;
    },
    estimateEvent() {
      this.$refs.estimateDialog.dialogEvent();
    },

    createMetFilter(index) {
      if (index == 1) {
        return "规则创建";
      } else if (index == 2) {
        return "导入创建";
      }
    },
    filterLabel(label) {
      switch (label) {
        case "规则创建":
          return 1;
        case "导入创建":
          return 2;
        default:
          return 1;
      }
    },
    cancleEvent() {
      this.$confirm("离开将丢失已编辑的内容，是否离开？", "确认离开?", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        cancelButtonClass: "custom-cancel-button",
        type: "warning",
      }).then(() => {
        // return this.$emit("openDialogRules", true);
        this.$router.push({
          name: "userGroup",
        });
      });
    },
    returnTagsPagess(list) {
      this.tagTree = list || [];
    },
    getLetterByIndex(index) {
      if (index < 0 || index >= 26) {
        return String.fromCharCode(65 + (index % 26));
      }
      return String.fromCharCode(65 + index); // 65 是大写字母 A 的 ASCII 编码
    },

    isCollapseEvent(item, flag) {
      this.$set(item, "isCollapse", flag);
    },

    // 接口值
    //事件属性
    getListEventPrototype(type) {
      let params = {
        projectName: this.projectName,
        type: type,
      };
      getListNoGroupEventApi(params).then((res) => {
        if (res.code == 200) {
          if (type == "用户") {
            this.pointTypeList.userProtoList = res.data;
          } else {
            this.pointTypeList.eventProtoList = res.data;
          }
          let setDataList = {
            commonPropertySum: this.pointTypeList.eventProtoList || [],
            userGroupList: this.propertyList.userGroupList,
            userProperties: this.propertyList.userProperties,
            userTagList: this.propertyList.userTagList,
          };
          this.$store.dispatch("tracking/setPropertyList", setDataList);
          localStorage.setItem("propertyList", JSON.stringify(setDataList));
        }
      });
    },
    // 通用属性
    getCommonPropertyList() {
      getCommonPropertyListApi({
        projectName: this.projectName,
      }).then((res) => {
        if (res.code == 200) {
          this.propertyList.commonPropertySum = [
            ...res.data.commonProperties,
            ...res.data.commonPresetProperties,
          ];
          this.propertyList.userProperties = res.data.userProperties;
        }
      });
    },
    // 指标联级事件
    getPrototype() {
      getGroupedPropertiesApi({
        projectName: this.projectName,
      }).then((res) => {
        if (res.code == 200) {
          if (res.data) {
            // res.data.map((item, index) => {
            //   item.displayName = item.groupName;
            //   item.name = item.groupName;
            //   item.events.map((sub, sub_index) => {
            //     if (sub_index == 0 && index == 0) {
            //       this.eventType = sub.name;
            //     }
            //   });
            // });
            // this.pointProtoList = res.data;
            const mergedData = mergeCommonPropertiesToEvents(res.data);
            this.pointProtoList = mergedData && mergedData.events;
          }
        }
      });
    },
  },
  beforeDestroy() {
    localStorage.removeItem("propertyList");
  },
};
</script>

<style lang="scss" scoped>
p {
  margin: 0;
}
.text_box {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  .title {
    font-size: 11px;
  }
  .text {
    font-size: 11px;
  }
}
::v-deep {
  .el-checkbox__label {
    font-size: 12px;
  }
  .el-input-group__append,
  .el-input-group__prepend {
    padding: 0 10px;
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
.block_online {
  border-radius: 6px;

  // 基础信息
  .infoTitle {
    display: flex;
    .infoIcon {
      width: 5px;
      height: 20px;
      background: #2c7be5;
      margin-right: 10px;
    }
  }

  // 分群规则
  .tags_rules {
    .updataFunction {
      display: flex;
      margin-top: 20px;
      align-items: center;
      color: rgb(145, 146, 147);
      span {
        font-size: 13px;
      }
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
  }
}
</style>
