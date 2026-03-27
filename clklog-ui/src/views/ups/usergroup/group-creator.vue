<template>
  <div style="position: relative;min-height: calc(100vh - 50px);">
    <filterBar :byTagRules="true" @returnTagsPagess="returnTagsPagess"></filterBar>
    <div class="public-block" style="
        border-radius: 6px;
        position: relative;
       
      ">
      <div class="block_online block-main public-hoverItem"
        style="min-height: 140px; margin-bottom: 20px; position: relative">
        <div class="base_info">
          <div class="infoTitle">
            <span class="public-firstHead">基础信息</span>
          </div>
          <div v-if="
            formula.creator &&
            (formula.matchUserCount || formula.matchUserCount == 0) &&
            !$route.query.createType
          " style="
              width: 100%;
              height: 30px;
              background: #2c7be5;
              color: #fff;
              line-height: 30px;
              font-size: 13px;
              margin-top: 15px;
              padding: 0 15px;
              border-radius: 3px;
            ">
            "该分群正在计算中，暂时无法修改分群规则"
          </div>
          <el-form style="margin-top: 20px" :model="ruleForm" :rules="rules" ref="ruleForm" label-width="100px"
            class="demo-ruleForm">
            <div style="display: flex; flex-wrap: wrap; margin-top: -5px">
              <div style="min-width: 600px">
                <el-form-item label="分群名称" prop="displayName">
                  <el-input :disabled="!formula.creator && !$route.query.createType" style="width: 400px"
                    v-model="ruleForm.displayName" placeholder="请输入分群名称"></el-input>
                </el-form-item>
                <el-form-item label="更新方式" prop="updateType">
                  <!-- :disabled="!formula.creator && !$route.query.createType" -->
                  <!-- v-removeAriaHidden -->
                  <el-radio-group :disabled="filterDisabled()" v-model="ruleForm.updateType" @change="handleMethod"
                    size="small" style="height: 30px">
                    <el-radio label="例行" border>例行</el-radio>
                    <el-radio label="手动" border>手动</el-radio>
                  </el-radio-group>
                </el-form-item>
                <el-form-item v-if="ruleForm.updateType == '例行'" label="更新时间">
                  <div style="display: flex; font-size: 13px">
                    <span>每</span>
                    <el-select :disabled="!formula.creator && !$route.query.createType" v-model="ruleForm.frequency"
                      @change="filterDateRange" style="width: 90px; height: 30px; margin: 0 15px">
                      <el-option v-for="item in updateTimeList" :key="item.value" :label="item.label"
                        :value="item.value">
                      </el-option>
                    </el-select>
                    <el-select v-if="ruleForm.frequency != '天'" v-model="ruleForm.frequencyValue" multiple collapse-tags
                      style="margin-right: 15px; width: 180px" placeholder="请选择">
                      <el-option v-for="item in dateRangeList" :key="item.value" :label="item.label"
                        :value="item.value">
                      </el-option>
                    </el-select>
                    <el-select :disabled="!formula.creator && !$route.query.createType" v-model="ruleForm.frequencyTime"
                      style="width: 90px; height: 30px; margin-right: 15px">
                      <el-option v-for="item in hourOptions" :key="item.value" :label="item.label" :value="item.value">
                      </el-option>
                    </el-select>
                    <span>开始计算</span>
                  </div>
                </el-form-item>
                <el-form-item v-else label="人数限制">
                  <el-checkbox :disabled="!formula.creator && !$route.query.createType" v-model="checked"
                    @change="handleCheckBox">限制人群返回数量</el-checkbox>
                  <div v-if="checked" style="display: flex; font-size: 13px">
                    <span>按</span>
                    <el-select :disabled="!formula.creator && !$route.query.createType"
                      v-model="ruleForm.returnUserLimitSetting.source_type"
                      style="width: 90px; height: 30px; margin-left: 15px" @change="handleProperty">
                      <el-option v-for="item in propertyTypeList" :key="item.value" :label="item.label"
                        :value="item.value">
                      </el-option>
                    </el-select>
                    <el-select v-if="
                      ruleForm.returnUserLimitSetting.source_type == '属性'
                    " :disabled="!formula.creator && !$route.query.createType"
                      v-model="ruleForm.returnUserLimitSetting.sort_profile"
                      style="width: 140px; height: 30px; margin-left: 15px">
                      <el-option v-for="item in propertyList.userProperties" :key="item.name" :label="item.displayName"
                        :value="item.name">
                      </el-option>
                    </el-select>
                    <el-select v-if="
                      ruleForm.returnUserLimitSetting.source_type == '属性'
                    " :disabled="!formula.creator && !$route.query.createType"
                      v-model="ruleForm.returnUserLimitSetting.sort_asc"
                      style="width: 130px; height: 30px; margin-left: 15px">
                      <el-option v-for="item in sortList" :key="item.value" :label="item.label" :value="item.value">
                      </el-option>
                    </el-select>
                    <span style="margin-left: 15px; white-space: nowrap">返回</span>
                    <el-input :disabled="!formula.creator && !$route.query.createType" type="number" min="1"
                      v-model="ruleForm.returnUserLimitSetting.limit" @input="handleInput"
                      style="width: 80px; height: 30px; margin: 0 15px"></el-input>
                    <div>人</div>
                  </div>
                </el-form-item>
              </div>
              <!-- 第二行 -->
              <div>
                <el-form-item label="分群标识" prop="name">
                  <el-input style="width: 400px" v-model="ruleForm.name" placeholder="请输入分群标识"
                    :disabled="filterDisabled()">
                    <template slot="prepend">user_group_{{ projectName + "_" }}</template></el-input>
                </el-form-item>
                <el-form-item label="备注" prop="description" style="margin-bottom: 0">
                  <el-input :disabled="!formula.creator && !$route.query.createType" type="textarea" maxlength="1000"
                    show-word-limit style="width: 400px" v-model="ruleForm.description" placeholder="请输入备注"
                    rows="3"></el-input>
                </el-form-item>
              </div>
            </div>
          </el-form>
        </div>
      </div>

      <div style="min-height: 700px; margin-bottom: 120px; overflow: auto"
        class="block_online block-main public-hoverItem" v-loading="ruleSavingLoad" element-loading-text="加载中"
        element-loading-spinner="el-icon-loading">
        <!-- 分群-规则创建 -->
        <div class="tags_rules">
          <div class="infoTitle" style="position: relative">
            <span class="public-firstHead">分群规则</span>
            <div style="
                position: absolute;
                right: 20px;
                display: flex;
                align-items: center;
                font-size: 16px;
              ">
              <div class="public-threeHead" style="margin-top: 0px; line-height: 30px">
                预估人数
              </div>
              <el-select v-model="estimate" :disabled="!formula.creator && !$route.query.createType"
                style="width: 150px; height: 30px; margin: 0 15px">
                <el-option v-for="item in estimateList" :key="item.value" :label="item.label" :value="item.value">
                </el-option>
              </el-select>
              <el-button :style="formula.creator ? 'z-index:889' : ''" class="zc_btn" @click="estimateEvent"
                :disabled="!formula.creator && !$route.query.createType">估算</el-button>
            </div>
            <estimateDialog ref="estimateDialog"></estimateDialog>
          </div>
          <div style="display: flex; margin-top: 50px; align-items: center">
            <div class="public-threeHead createTitle">创建方式:</div>
            <div v-if="!$route.query.id" class="customTitle" @click="rulesDialogEvent">
              {{ createMetFilter(createIndex) }}
            </div>
            <div v-else class="customTitle" style="color: #acaeaf; cursor: auto">
              {{ createMetFilter(createIndex) }}
            </div>
          </div>

          <!-- 自定义分群值 -->
          <div v-if="apiLoading" style="position: relative">
            <customTagPage v-show="createIndex == 1" @reEstimate="reEstimate" :formula="formula"
              :pointProtoList="pointProtoList" :propertyList="propertyList" ref="customTagPage"></customTagPage>
            <leadingCreate v-show="createIndex == 2" :propertyList="propertyList" ref="leadingCreateRef">
            </leadingCreate>
            <div v-if="
              (!formula.creator ||
                formula.matchUserCount ||
                formula.matchUserCount == 0) &&
              !$route.query.createType
            " style="
                position: absolute;
                width: 100%;
                height: calc(100% - 15px);
                top: 15px;
                z-index: 888;
                cursor: not-allowed;
                background: rgb(200 202 203);
                opacity: 0.1;
              "></div>
          </div>

          <!-- end -->
        </div>
      </div>
    </div>

    <div class="footer_con" style="
        background: #fff;
        height: 60px;
        width: 100%;
        position: fixed;
        bottom: 0;
        left: -20;
        z-index: 999;
        box-shadow: 0 1px 4px rgba(0, 21, 41, 0.15);
      ">
      <div style="display: flex; align-items: center">
        <div style="
            display: flex;
            align-items: center;
            height: 60px;
            margin-left: 60px;
          " v-if="formula.creator || $route.query.createType">
          <el-button :disabled="isSaveClose" class="zc_btn" @click="submitSaveForm" :style="isSaveClose ? 'background : rgb(230 230 230) !important' : ''
            ">保存</el-button>
          <el-button class="zc_btn_default" style="margin-left: 40px" @click="cancleEvent">取消</el-button>
        </div>
        <div v-if="!$route.query.createType" style="
            display: flex;
            align-items: center;
            height: 60px;
            margin-left: 35px;
          ">
          <el-button class="zc_btn" style="margin-left: 0px" @click="copyRules">复制分群</el-button>
        </div>
        <el-button v-if="isDebug" class="zc_btn_default" style="margin-left: 35px"
          @click="handleConsole">打印模型</el-button>
      </div>
    </div>
    <!-- end -->
    <rulesDialog ref="rulesDialog"></rulesDialog>
  </div>
</template>

<script>
import {
  propertyTypeList,
  conditionList,
  sortList,
} from "@/utils/modelOptions/group-limit";
import {
  estimateList,
  updateTimeList,
  latestVersionCountTime,
} from "@/utils/modelOptions/custom";
import filterBar from "./components/filterBar.vue";
import rulesDialog from "./components/rulesDialog.vue";
import estimateDialog from "@/views/ups/components/estimate-dialog.vue";
import { add, edit, get, getlistpage, check } from "@/api/upsapi/usergroup";
import { groupEstimate } from "@/api/upsapi/usergroup"; // 分群-预估接口-暂用
import { getTreeList } from "@/api/upsapi/categorymanage";
import { customTagPage, leadingCreate } from "./components/index";
import { mergeCommonPropertiesToEvents } from '@/utils/mergeEventProperties';
// 接口
import {
  getGroupedPropertiesApi,
  getListNoGroupEventApi,
  getCommonPropertyListApi,
} from "@/api/sysmanage/manageEvent";
import { copyObj } from "@/utils/copy";
import {
  verificaRules,
  weekOrMonthRangeList,
  isEmptyParams,
} from "@/utils/index";
export default {
  components: {
    filterBar,
    rulesDialog,
    customTagPage,
    estimateDialog,
    leadingCreate,
  },
  computed: {
    hourOptions() {
      return latestVersionCountTime();
    },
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
  watch: {
    $route(to, from) {
      if (!to.query.id) {
        this.createIndex = to.query.createIndex;
      }
      this.formula.id = to.query.id;
    },
    // 1.切换项目 / 项目和标签模型不匹配则跳到list page
    projectName(new_value, old_value) {
      return this.$router.push({
        name: "userGroup",
      });
    },
  },
  mounted() {
    // 2.切换项目 / 项目和标签模型不匹配则跳到list page
    this.validateProjectName(this.$route.query.projectName);
    // 初始调用
    this.getCategoryApi();
    this.getPrototype();
    this.parseEvent();
  },
  data() {
    var validatePass = (rule, value, callback) => {
      function isValid(str) {
        return /^[a-zA-Z][a-zA-Z0-9_]*$/.test(str);
      }
      if (value === "") {
        callback(new Error("分群标识不能为空"));
      } else if (!isValid(value)) {
        callback(new Error("以字母开头, 可包含数字和下划线"));
      } else {
        // 标识校验唯一性
        if (this.formula.id) {
          callback();
        } else {
          check({
            name: value,
            projectName: this.projectName,
          })
            .then((res) => {
              if (res.data == false) {
                callback();
              } else {
                callback(new Error("分群标识重复,请修改后在保存"));
              }
            })
            .catch((err) => {
              callback();
            });
        }
      }
    };
    return {
      isDebug: window.globalConfig.isDebug,
      ruleSavingLoad: false, //规则加载中
      isSaveClose: false,
      fromPath: "",
      allowSaving: false,
      checked: false,
      tagTree: [],
      createIndex: {}, //分群类型
      formula: {}, //是否编辑模型
      updateTimeList: updateTimeList,
      estimate: "all",
      description: "",
      dateRangeList: [],
      // 规则
      ruleForm: {
        displayName: "",
        description: "",
        name: "",
        updateType: "例行",
        frequency: "天",
        frequencyValue: [1],
        frequencyTime: "00:00",
        returnUserLimitSetting: {
          source_type: "随机",
          sort_profile: "",
          sort_asc: "",
          limit: "",
        },
      },
      typeLable: "",
      rules: {
        displayName: [
          { required: true, message: "分群名称不能为空", trigger: "blur" },
        ],
        name: [
          {
            validator: validatePass,
            trigger: "blur",
          },
        ],
      },
      // 初始data
      pointProtoList: [], //全部指标
      propertyList: {
        //公用属性
        commonPropertySum: [], //共用事件属性
        userProperties: [], //共用用户属性
        userGroupList: [], //用户分群
        userTagList: [], //用户分群
      },
      pointTypeList: {
        //全部属性
        //用户/事件
        userProtoList: [],
        eventProtoList: [],
      },
      apiLoading: false,
      isEstimate: {
        doneTitle: "为了保证分群的计算结果分布符合预期，请先预估人数。",
        doneBtn: "去估算",
        noDidTile: "没有符合该分群规则下的用户，确认保存吗？",
        noDidBtn: "保存",
      },
    };
  },
  methods: {
    validateProjectName(eventName) {
      if (eventName && eventName != this.projectName)
        return this.$router.push({
          name: "userGroup",
        });
    },
    // 是否重新预估
    reEstimate() {
      this.ruleForm.isEstimate = "edit";
    },
    filterDisabled() {
      if (
        (!this.formula.creator && !this.$route.query.createType) ||
        this.formula.id
      ) {
        return true;
      }
    },
    parseEvent() {
      let query = this.$route.query;
      this.fromPath = query.from;
      this.createIndex = query.createIndex;
      if (query.id) {
        // 编辑模式
        get({ id: query.id }).then((res) => {
          if (res.code == 200) {
            this.apiLoading = true;
            this.formula = res.data;
            Object.keys(this.ruleForm).forEach((key) => {
              this.ruleForm[key] = this.formula[key];
            });
            // 转化周月多选格式
            this.filterDateRange(this.formula.frequency);
            if (this.formula.frequencyValue) {
              this.ruleForm.frequencyValue = this.formula.frequencyValue
                .split(",")
                .map(Number)
                .filter(Boolean);
            }

            if (this.ruleForm.updateType == "手动") {
              this.checked = true;
              this.ruleForm.returnUserLimitSetting = JSON.parse(
                this.ruleForm.returnUserLimitSetting
              );
            }

            // 复制清空id进行创建新模型
            if (query.name == "creator") {
              this.formula.id = "";
            }
          }
        });
      } else {
        // 新增
        this.apiLoading = true;
      }
    },
    filterDateRange(val) {
      this.dateRangeList = weekOrMonthRangeList(val);
      if (val == "天") {
        this.ruleForm.frequencyValue = [];
      } else {
        if (this.ruleForm.frequencyValue.length == 0) {
          this.ruleForm.frequencyValue = [1];
        }
      }
    },
    handleCheckBox(val) {
      if (val) {
        if (!this.ruleForm.returnUserLimitSetting.limit) {
          this.isSaveClose = true;
        }
      } else {
        this.isSaveClose = false;
      }
    },
    // 临时调试分群接口
    getCategoryApi() {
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
    // 复制规则
    copyRules() {
      this.$router.push({
        path: "creator",
        query: {
          createIndex: this.createIndex,
          createType: "custom",
        },
      });
      this.copyNewNameEvent();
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
    copyNewNameEvent() {
      let matchNum = this.checkAndPrint(this.formula.name);
      if (!this.ruleForm.returnUserLimitSetting.source_type) {
        this.ruleForm.returnUserLimitSetting = {
          source_type: "随机",
          sort_profile: "",
          sort_asc: "",
          limit: "",
        };
      }
      if (!matchNum) {
        this.ruleForm.name = this.formula.name + "_101";
        this.ruleForm.name = this.formula.name + "_101";
        this.ruleForm.displayName = this.formula.displayName + "_101";
      } else {
        this.ruleForm.name = this.formula.name + "_" + (Number(matchNum) + 1);
        this.ruleForm.name = this.formula.name + "_" + (Number(matchNum) + 1);
        this.ruleForm.displayName =
          this.formula.displayName + "_" + (Number(matchNum) + 1);
      }
    },

    handleMethod(val) {
      this.checked = false;
      if (val == "例行") {
        this.ruleForm.frequency = "day";
        this.ruleForm.frequencyTime = "00:00";
        this.isSaveClose = false;
        this.ruleForm.returnUserLimitSetting.sort_asc = "";
        this.ruleForm.returnUserLimitSetting.sort_profile = "";
        this.ruleForm.returnUserLimitSetting.source_type = "";
        this.ruleForm.returnUserLimitSetting.limit = "";
      } else {
        this.ruleForm.returnUserLimitSetting.source_type = "随机";
      }
    },
    handleProperty(val) {
      if (val == "随机") {
        this.ruleForm.returnUserLimitSetting.sort_asc = ""; //数值排序
        this.ruleForm.returnUserLimitSetting.sort_profile = "";
      } else {
        this.ruleForm.returnUserLimitSetting.sort_asc = "数值从小到大"; //数值排序
        this.ruleForm.returnUserLimitSetting.sort_profile =
          this.propertyList.userProperties &&
          this.propertyList.userProperties[0].name;
      }
    },
    handleInput(val) {
      // 确保输入的值不低于1
      if (
        this.ruleForm.returnUserLimitSetting.limit &&
        this.ruleForm.returnUserLimitSetting.limit < 1
      ) {
        this.ruleForm.returnUserLimitSetting.limit = 1;
      }
      if (val) {
        this.isSaveClose = false;
      } else {
        this.isSaveClose = true;
      }
    },
    generateRandomKey() {
      let randomNumber = "";
      randomNumber = this.$options.filters.createUniqueString();
      return randomNumber;
    },
    estimateEvent(noValid) {
      if (noValid) {
        let isEmpty = this.submitSaveForm("估算");
        if (isEmpty) return;
      }
      let params = {
        name: "",
        displayName: "",
        categoryId: "",
        description: "",
        valueType: "",
        tagValue: "",
        updateType: "",
        frequency: "",
        frequencyTime: "",
        createType: "",
        formula: "",
        projectName: "",
        id: "",
      },
        obj;

      if (this.formula && this.formula.id) {
        // for (let key in this.formula) {
        //   if (key in params) {
        //     params[key] = this.formula[key]; // 如果存在，则赋值
        //   }
        // }
        if (this.createIndex == 1) {
          obj = Object.assign(
            this.$refs.customTagPage.tagModelList,
            this.ruleForm
          );
          obj.formula = JSON.stringify(obj.ruleList);
        }

        for (let key in obj) {
          if (key in params) {
            params[key] = obj[key]; // 如果存在，则赋值
          }
        }
        params.createType = this.createMetFilter(this.createIndex);
      } else {
        if (this.createIndex == 1) {
          obj = Object.assign(
            this.$refs.customTagPage.tagModelList,
            this.ruleForm
          );
          obj.formula = JSON.stringify(obj.ruleList);
        }
        for (let key in obj) {
          if (key in params) {
            params[key] = obj[key]; // 如果存在，则赋值
          }
        }
        params.createType = this.createMetFilter(this.createIndex);
      }
      params.projectName = this.projectName;

      this.ruleSavingLoad = true;

      groupEstimate(params)
        .then((res) => {
          if (res.code == 200) {
            this.ruleSavingLoad = false;
            this.$refs.estimateDialog.dialogEvent(res.data || [], {
              typeName: "用户分群",
            });
            if (res.data) {
              if (res.data.length > 0) {
                this.$set(this.ruleForm, "isEstimate", true);
              } else {
                this.$set(this.ruleForm, "isEstimate", "empty");
              }
            }
          }
        })
        .catch(() => {
          this.ruleSavingLoad = false;
        });
    },
    handleConsole() {
      let obj;
      if (this.createIndex == 1) {
        obj = Object.assign(
          this.$refs.customTagPage.tagModelList,
          this.ruleForm
        );
        let rules = obj.ruleList[0].rules;
        if (rules.behavior.measures.length > 0) {
          rules.behavior.measures[0].echoObj.cascaderList =
            this.$refs.customTagPage.cascaderList;
        } else if (rules.sequence.sequences.length > 0) {
          rules.sequence.sequences[0].echoObj.cascaderList =
            this.$refs.customTagPage.cascaderList;
        }
      } else if (this.createIndex == 2) {
        obj = Object.assign(this.$refs.basicpointer.modelObject, this.ruleForm);
        obj.rules.measures[0].echoObj.cascaderList =
          this.$refs.basicpointer.cascaderList;
      }
      console.log("模型-对象---->", obj);
      console.log("JSON总模型---->", JSON.stringify(obj));
    },
    // 保存
    submitSaveForm(event) {
      let obj;
      let isEmpty = false;
      let isPass = null;
      if (this.createIndex == 1) {
        this.$refs.customTagPage.tagModelList.ruleList.map((item, index) => {
          this.$set(item.rules, "isValid", true);
        });

        obj = Object.assign(
          this.$refs.customTagPage.tagModelList,
          this.ruleForm
        );
        let rules = obj.ruleList[0].rules;
        if (rules.behavior.measures.length > 0) {
          rules.behavior.measures[0].echoObj.cascaderList =
            this.$refs.customTagPage.cascaderList;
        } else if (rules.sequence.sequences.length > 0) {
          rules.sequence.sequences[0].echoObj.cascaderList =
            this.$refs.customTagPage.cascaderList;
        }

        //校验一: 检验分层数据是否为空
        for (let i = 0; i < obj.ruleList.length; i++) {
          let item = obj.ruleList[i];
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
            // 遍历 filters 数组
            for (let j = 0; j < itemJ.length; j++) {
              // 遍历 conditions 数组
              for (let k = 0; k < itemJ[j].conditions.length; k++) {
                let singCondition = itemJ[j].conditions[k];
                let paramsLength = verificaRules(singCondition.function);
                // 提前判断 params 是否为空或长度不匹配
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
        } else {
          this.allowSaving = true;
        }
      } else if (this.createIndex == 2) {
        obj = this.ruleForm;
      }

      if (event == "估算") return isPass != null || isEmpty;
      this.$refs["ruleForm"].validate((valid) => {
        if (valid) {
          if (!this.allowSaving && this.createIndex == 1) return;
          let params = copyObj(obj);
          params.frequencyValue = params.frequencyValue.join(",");
          // 更新方式 切换值清空
          if (params.updateType == "例行") {
            obj.returnUserLimitSetting = {};
          } else {
            params.frequencyTime = "";
            params.frequency = "";
          }
          // 转义成JSON
          params.returnUserLimitSetting = JSON.stringify(
            obj.returnUserLimitSetting
          );
          if (this.createIndex == 1) {
            // 清空保存后校验标识
            obj.ruleList.map((item) => {
              delete item.rules.isValid;
            });
            params.formula = JSON.stringify(obj.ruleList);
            delete params.ruleList;
          }
          params.projectName = this.projectName;

          // 设置提示内容
          let content, btnType;
          // 保存时校验-是否需要估算   ***新增分群 false:未曾校验；empty:估算数据为空，提示无意义内容；编辑分群：edit模型改变需要重新进行估算操作；
          if (this.createIndex == 1) {
            if (!this.formula.id) {
              if (!params.isEstimate) {
                content = this.isEstimate.doneTitle;
                btnType = this.isEstimate.doneBtn;
              } else if (params.isEstimate == "empty") {
                content = this.isEstimate.noDidTile;
                btnType = this.isEstimate.noDidBtn;
              } else {
                content = "确定保存?";
                btnType = "保存";
              }
            } else {
              // 如果编辑条件下模型变化了-需重新进行估算
              if (params.isEstimate && params.isEstimate == "edit") {
                content = this.isEstimate.doneTitle;
                btnType = this.isEstimate.doneBtn;
              } else {
                content = "确定保存?";
                btnType = "保存";
              }
            }
          } else {
            content = "确定保存?";
            btnType = "保存";
          }

          this.$confirm(content, "提示", {
            confirmButtonText: btnType,
            cancelButtonText: "取消",
            cancelButtonClass: "custom-cancel-button",
            type: "warning",
            customClass: "my-confirm",
            closeOnClickModal: false,
          }).then(() => {
            if (this.createIndex === 1) {
              const shouldEstimate =
                (!this.formula.id && !params.isEstimate) ||
                (this.formula.id && params.isEstimate === "edit");
              if (shouldEstimate) {
                return this.estimateEvent(true);
              } else {
                this.isExecute(params);
              }
            }
          });
        }
      });
    },
    isExecute(params) {
      delete params.isEstimate;
      this.ruleSavingLoad = true;
      if (this.formula && this.formula.id) {
        params.createType = this.formula.createType;
        params.id = this.formula.id;
        edit(params)
          .then((res) => {
            this.ruleSavingLoad = false;
            if (res.code == 200) {
              this.$router.push({
                name: "userGroup",
              });
              this.$message.success("修改成功");
            }
          })
          .catch(() => {
            this.ruleSavingLoad = false;
          });
      } else {
        // 新增接口
        params.createType = this.createMetFilter(this.createIndex);
        add(params)
          .then((res) => {
            this.ruleSavingLoad = false;
            if (res.code == 200) {
              this.$message.success("新增成功");
              this.$router.push({
                name: "userGroup",
              });
            }
          })
          .catch(() => {
            this.ruleSavingLoad = false;
          });
      }
    },
    createMetFilter(index) {
      if (index == 1) {
        // return "规则创建";
        return "自定义规则";
      } else if (index == 2) {
        return "导入创建";
      }
    },
    filterLabel(label) {
      switch (label) {
        case "规则创建" || "自定义规则":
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
    rulesDialogEvent() {
      this.$refs.rulesDialog.openEvent("切换");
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
            console.log(mergedData, "mergedData");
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
  .el-dialog__header {
    text-align: left;
  }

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
