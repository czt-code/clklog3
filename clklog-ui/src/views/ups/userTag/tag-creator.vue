<template>
  <div style="
      position: relative;
      min-height: calc(100vh - 45px);
      overflow: auto;
      user-select: none;
    ">
    <filterBar :byTagRules="true" @returnTagsPagess="returnTagsPagess"></filterBar>
    <div class="public-block" style="border-radius: 6px; box-sizing: border-box">
      <div class="block_online block-main public-hoverItem"
        style="min-height: 140px; margin-bottom: 20px; padding: 15px">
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
            <!-- {{
              !formula.creator
                ? "暂无权限修改"
                : "该标签正在计算中，暂时无法修改"
            }} -->
            "该标签正在计算中，暂时无法修改标签规则"
          </div>
          <el-form :model="ruleForm" :rules="rules" ref="ruleForm" label-width="100px" class="demo-ruleForm">
            <div style="display: flex; flex-wrap: wrap; margin-top: 0px">
              <div style="margin-right: 100px; margin-top: 10px">
                <el-form-item label="标签名称" prop="displayName">
                  <el-input style="width: 400px" v-model="ruleForm.displayName" placeholder="请输入标签名称"
                    :disabled="!formula.creator && !$route.query.createType"></el-input>
                </el-form-item>
                <el-form-item label="标签分类" prop="categoryId">
                  <Treeselect style="
                      font-size: 13px;
                      width: 400px;
                      color: #606266;
                      font-weight: 400px;
                    " :disabled="!formula.creator && !$route.query.createType" placeholder="请选择" :options="tagTree"
                    :disable-branch-nodes="true" v-model="ruleForm.categoryId" :normalizer="normalizer" />
                </el-form-item>
                <el-form-item label="备注" prop="description" style="margin-bottom: 0">
                  <el-input :disabled="!formula.creator && !$route.query.createType" type="textarea" maxlength="1000"
                    show-word-limit style="width: 400px" v-model="ruleForm.description" placeholder="请输入备注"
                    rows="3"></el-input>
                </el-form-item>
              </div>
              <div style="margin-top: 10px">
                <el-form-item label="标签标识" prop="name">
                  <el-input :disabled="filterDisabled()" style="width: 400px" v-model="ruleForm.name"
                    placeholder="请输入标签标识">
                    <template slot="prepend">user_tag_{{ projectName + "_" }}</template></el-input>
                </el-form-item>
                <el-form-item label="更新方式" prop="updateType">
                  <!-- :disabled="!formula.creator && !$route.query.createType" -->
                  <el-radio-group :disabled="filterDisabled()" v-model="ruleForm.updateType" size="small"
                    style="height: 30px">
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
              </div>
            </div>
          </el-form>
        </div>
      </div>
      <!-- 标签规则 -->
      <div style="
          min-height: 600px;
          margin-bottom: 105px;
          overflow: auto;
          padding: 15px;
        " class="block_online block-main public-hoverItem" v-loading="ruleSavingLoad" element-loading-text="加载中"
        element-loading-spinner="el-icon-loading">
        <div class="tags_rules">
          <div class="infoTitle" style="position: relative">
            <span class="public-firstHead">标签规则</span>
            <!-- 设置预估人数 -->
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
              <el-button class="zc_btn" :disabled="!formula.creator && !$route.query.createType"
                @click="estimateEvent">估算</el-button>
            </div>
            <!-- end -->
            <estimateDialog ref="estimateDialog"></estimateDialog>
          </div>
          <div style="
              display: flex;
              margin-top: 5px;
              padding: 0 5px;
              align-items: center;
            ">
            <div class="public-threeHead createTitle">创建方式:</div>
            <div v-if="!$route.query.id" class="customTitle" @click="rulesDialogEvent">
              {{ createMetFilter(createIndex) }}
            </div>
            <div v-else class="customTitle" style="color: #acaeaf; cursor: auto">
              {{ createMetFilter(createIndex) }}
            </div>
          </div>
          <!-- 规则是否可编辑 -->
          <div style="position: relative; padding: 0 5px">
            <!-- 自定义标签值 -->
            <customTagPage v-if="createIndex == 1" @reEstimate="reEstimate" @openLayerScroll="openLayerScroll"
              :formula="formula" :pointProtoList="pointProtoList" :pointTypeList="pointTypeList"
              :propertyList="propertyList" ref="customTagPage"></customTagPage>
            <!-- 基础指标值 -->
            <basicpointer v-if="createIndex == 2" :formula="formula" :pointProtoList="pointProtoList"
              :pointTypeList="pointTypeList" :propertyList="propertyList" ref="basicpointer"></basicpointer>
            <firstLastFeature v-if="createIndex == 3" :pointProtoList="pointProtoList" :propertyList="propertyList"
              :pointTypeList="pointTypeList" :formula="formula" ref="firstLastFeature"></firstLastFeature>
            <eventPreference v-if="createIndex == 4" :formula="formula" :pointProtoList="pointProtoList"
              :propertyList="propertyList" :pointTypeList="pointTypeList" ref="eventPreference"></eventPreference>
            <behavioralDistribResult v-if="createIndex == 5" :formula="formula" :pointProtoList="pointProtoList"
              :propertyList="propertyList" :pointTypeList="pointTypeList" ref="behavioralDistribResult">
            </behavioralDistribResult>
            <sqlRules v-show="createIndex == 6" ref="sqlRules"></sqlRules>
            <!-- end -->

            <div v-if="
              (!formula.creator ||
                formula.matchUserCount ||
                formula.matchUserCount == 0) &&
              !$route.query.createType
            " style="
                position: absolute;
                width: 100%;
                height: calc(100% - 10px);
                top: 5px;
                z-index: 888;
                cursor: not-allowed;
                background: #f5f7fa;
                opacity: 0.3;
              "></div>
          </div>
        </div>
      </div>
    </div>
    <!-- custom card layer  -->
    <el-card v-if="scollLayer.isOpenMore" class="box-card">
      <div slot="header" class="clearfix">
        <span>标签值</span>
        <i @click="scollLayer.isOpenMore = false" class="el-icon-close"></i>
      </div>
      <div style="max-height: 300px; overflow-y: scroll; overflow-x: hidden">
        <div @click="handleAbchorPoint(item, index, 'scroll')" :style="item.name == abchorPoint
          ? 'color : #2c7be5;background: #ecf5ff;'
          : ''
          " v-for="(item, index) in layerListData" :key="index" class="text_item">
          <div class="tab_custom" style="justify-content: flex-start">
            <div class="tab_icon scroll_icon" :style="item.name == abchorPoint
              ? 'color : #fff;background: #2c7be5!important;'
              : ''
              ">
              {{ index + 1 }}
            </div>
            {{ item.name }}
          </div>
        </div>
      </div>
    </el-card>
    <!-- 分层过多-tab切换 -->
    <div class="footer_con" style="
        background: #fff;
        width: calc(100% - 210px);
        position: fixed;
        bottom: 45px;
        left: -20;
        box-shadow: 0 1px 4px rgba(0, 21, 41, 0.15);
        z-index: 889;
      ">
      <div v-if="layerListData.length > 2" style="
          display: flex;
          align-items: center;
          justify-content: flex-end;
          background: rgb(218 232 248);
        ">
        <span style="
            color: #303133;
            font-size: 14px;
            font-weight: 600;
            margin-right: 20px;
          ">标签值：</span>
        <!-- d8e2ef  fbfcfe-->
        <el-tabs v-model="abchorPoint" @tab-click="handleAbchorPoint($event)" style="width: calc(50% - 80px)">
          <el-tab-pane v-for="(layer_item, layer_index) in layerListData" :key="layer_index" :name="layer_item.name"
            :label="layer_item.name">
            <div slot="label" class="tab_custom">
              <div class="tab_icon" :style="layer_item.name == abchorPoint
                ? 'color : #fff;background: #2c7be5!important;'
                : ''
                ">
                {{ layer_index + 1 }}
              </div>
              {{ layer_item.name }}
            </div>
          </el-tab-pane>
        </el-tabs>
        <div v-if="layerListData.length > 5" @click="handleMore()" style="
            font-size: 13px;
            display: flex;
            width: 80px;
            justify-content: center;
            color: #2c7be5;
            cursor: pointer;
            align-items: center;
            font-weight: 600;
            user-select: none;
          ">
          更多<i class="el-icon-arrow-right"></i>
        </div>
      </div>
    </div>
    <div class="footer_con" style="
        background: #fff;
        width: 100%;
        position: fixed;
        bottom: 0;
        left: -20;
        z-index: 991;
      ">
      <div style="
          display: flex;
          align-items: center;
          box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
        ">
        <div style="
            display: flex;
            align-items: center;
            height: 45px;
            margin-left: 60px;
          " v-if="formula.creator || $route.query.createType">
          <el-button class="zc_btn" @click="submitSaveForm">保存</el-button>
          <el-button class="zc_btn_default" style="margin-left: 40px" @click="cancleEvent">取消</el-button>
        </div>
        <div v-if="!$route.query.createType" style="
            display: flex;
            align-items: center;
            height: 45px;
            margin-left: 35px;
          ">
          <el-button class="zc_btn" style="margin-left: 0px" @click="copyRules">复制标签</el-button>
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
import Treeselect from "@riophae/vue-treeselect";
import "@riophae/vue-treeselect/dist/vue-treeselect.css";
import filterBar from "./components/filterBar.vue";
import rulesDialog from "./components/rulesDialog.vue";
import { add, edit, get, check, estimate } from "@/api/upsapi/tagmanage";
import {
  customTagPage,
  basicpointer,
  firstLastFeature,
  eventPreference,
  behavioralDistribResult,
  sqlRules,
} from "./components/index";
import estimateDialog from "@/views/ups/components/estimate-dialog.vue";
// 接口
import {
  getGroupedPropertiesApi,
  getListNoGroupEventApi,
  getCommonPropertyListApi,
} from "@/api/sysmanage/manageEvent";
import { copyObj } from "@/utils/copy";
import { estimateList, updateTimeList } from "@/utils/modelOptions/custom";
import { getlistpage } from "@/api/upsapi/usergroup";
import { getTreeList } from "@/api/upsapi/categorymanage";
import {
  verificaRules,
  isEmptyParams,
  weekOrMonthRangeList,
} from "@/utils/index";
import { mergeCommonPropertiesToEvents } from '@/utils/mergeEventProperties';
export default {
  components: {
    Treeselect,
    filterBar,
    rulesDialog,
    customTagPage,
    basicpointer,
    firstLastFeature,
    eventPreference,
    behavioralDistribResult,
    sqlRules,
    estimateDialog, //估算
  },
  computed: {
    projectName() {
      return this.$store.getters.projectName;
    },
    hourOptions() {
      let list = [];
      for (let i = 0; i < 24; i++) {
        const hour = String(i).padStart(2, "0"); // 确保两位数
        let params = {
          // value: hour || 0,
          value: `${hour}:00`,
          label: `${hour}:00`,
        };
        list.push(params);
      }
      return list;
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
        name: "userTag",
      });
    },
  },
  mounted() {
    // 2.切换项目 / 项目和标签模型不匹配则跳到list page
    this.validateProjectName(this.$route.query.projectName);
    let routeQuery = this.$route.query;
    this.fromPath = routeQuery.from; //来源页
    if (routeQuery.id) {
      // 编辑回显操作
      get({ id: routeQuery.id }).then((res) => {
        if (res.code == 200) {
          this.formula = res.data;
          this.layerListData = JSON.parse(this.formula.formula) || [];
          this.abchorPoint =
            this.layerListData.length > 0 && this.layerListData[0].name;
          this.$nextTick(() => {
            this.createIndex = routeQuery.createIndex;
          });
          // 编辑页基础信息回显操作
          this.initBaseInfo();
        }
      });
    } else {
      // 新增标签事件
      this.createIndex = routeQuery.createIndex || 1;
    }
    // 初始调用
    this.getPrototype();
    this.getCategoryApi();
  },
  data() {
    var validatePass = (rule, value, callback) => {
      function isValid(str) {
        return /^[a-zA-Z][a-zA-Z0-9_]*$/.test(str);
      }
      if (value === "") {
        callback(new Error("标签标识不能为空"));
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
      scollLayer: {
        isOpenMore: false,
        ruleList: [],
      },
      abchorPoint: "",
      layerListData: [],
      ruleSavingLoad: false, //规则加载中
      isDebug: window.globalConfig.isDebug,
      openVerificaStyle: false,
      allowSaving: false, //是否开启估算
      copyShowFlag: true,
      fromPath: "",
      openComFlag: false,
      tagTree: [],
      createIndex: {}, //标签类型
      formula: {}, //是否编辑模型
      updateTimeList: updateTimeList,
      estimate: "all",
      description: "",
      // 规则
      ruleForm: {
        displayName: "",
        categoryId: null,
        description: "",
        name: "",
        updateType: "例行",
        frequency: "天",
        frequencyValue: [1],
        frequencyTime: "00:00",
      },
      dateRangeList: [],
      typeLable: "",
      rules: {
        displayName: [
          { required: true, message: "标签名称不能为空", trigger: "blur" },
        ],
        categoryId: [
          { required: true, message: "标签分类不能为空", trigger: "blur" },
        ],
        name: [
          {
            required: true,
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
        userTagList: [], //用户标签
      },
      pointTypeList: {
        //全部属性
        //用户/事件
        userProtoList: [],
        eventProtoList: [],
      },
      isEstimate: {
        doneTitle: "为了保证标签的计算结果分布符合预期，请先预估人数。",
        doneBtn: "去估算",
        noDidTile: "没有符合该标签规则下的用户，确认保存吗？",
        noDidBtn: "保存",
      },
    };
  },
  methods: {
    openLayerScroll(ruleList) {
      this.scollLayer.ruleList = copyObj(ruleList);
      let layer_list = this.scollLayer.ruleList.map((item, index) => ({
        ...item,
        name: item.name || `第${index + 1}层`,
      }));
      this.layerListData = layer_list;
    },
    handleMore() {
      this.scollLayer.isOpenMore = !this.scollLayer.isOpenMore;
    },
    handleAbchorPoint(event, index, type) {
      let refName;
      if (type == "scroll") {
        this.abchorPoint = event.name;
        refName = event.name + index;
      } else {
        refName = event._props.label + event.index;
        this.abchorPoint = event._props.label;
      }
      this.$nextTick(() => {
        this.scrollToSection(refName);
      });
    },
    scrollToSection(refName) {
      this.$nextTick(() => {
        const element = this.$refs.customTagPage.$refs[refName];
        let elementPosition, offsetPosition;
        if (element[0]) {
          elementPosition =
            element[0].getBoundingClientRect().top + window.pageYOffset;
          offsetPosition = elementPosition - 95; // 减去固定头部的高度
        }
        window.scrollTo({
          top: offsetPosition,
          behavior: "smooth",
        });
      });
    },
    validateProjectName(eventName) {
      if (eventName && eventName != this.projectName)
        return this.$router.push({
          name: "userTag",
        });
    },
    initBaseInfo() {
      if (this.formula) {
        Object.keys(this.ruleForm).forEach((key) => {
          this.ruleForm[key] = this.formula[key];
        });
        // 初始调取周/月的列表
        this.filterDateRange(this.formula.frequency);
        if (this.formula.frequencyValue) {
          this.ruleForm.frequencyValue = this.formula.frequencyValue
            .split(",")
            .map(Number)
            .filter(Boolean);
        }
      }
    },
    filterDateRange(val) {
      if (val == "天") {
        this.ruleForm.frequencyValue = [];
      } else {
        if (this.ruleForm.frequencyValue.length == 0) {
          this.ruleForm.frequencyValue = [1];
        }
      }
      this.dateRangeList = weekOrMonthRangeList(val);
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
    copyRules() {
      this.$router.push({
        path: "/ups/userTag/create",
        query: {
          createIndex: this.createIndex,
          createType: "custom",
        },
      });
      this.copyNewNameEvent();
    },
    copyNewNameEvent() {
      let matchNum = this.checkAndPrint(this.formula.name);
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
    getCategoryApi() {
      getTreeList({ projectName: this.projectName }).then((response) => {
        if (response.data) {
          const transform = (arr) => {
            return arr.map((item) => {
              // 创建新对象，修改字段名
              let newItem = {
                name: item.tableName ? item.tableName : item.id, // 把 id 改为 name
                displayName: item.displayName,
                tableName: item.tableName,
                dataType: item.valueType,
              };
              // 递归处理 children，并且如果 children 是空数组则删除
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
          // this.getListEventPrototype("用户"); //获取指标属性
        }
      });
    },
    // 打印 console 结果
    handleConsole() {
      let obj, valueType;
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
      } else if (this.createIndex == 3) {
        obj = Object.assign(
          this.$refs.firstLastFeature.modelObject,
          this.ruleForm
        );
        obj.rules.measures[0].echoObj.cascaderList =
          this.$refs.firstLastFeature.cascaderList;
      } else if (this.createIndex == 4) {
        obj = Object.assign(
          this.$refs.eventPreference.modelObject,
          this.ruleForm
        );
        obj.rules.measures[0].echoObj.cascaderList =
          this.$refs.eventPreference.cascaderList;
      } else if (this.createIndex == 5) {
        obj = Object.assign(
          this.$refs.behavioralDistribResult.modelObject,
          this.ruleForm
        );

        obj.rules.measures[0].echoObj.cascaderList =
          this.$refs.behavioralDistribResult.cascaderList;
      } else {
        obj = Object.assign(this.$refs.sqlRules.modelObject, this.ruleForm);
      }
      if (this.createIndex == 1) {
        // console.log("SON模型--标签规则--->", JSON.stringify(obj.ruleList));
        // console.log("模型-对象---->", obj.ruleList[0].rules.sequence.sequences[0].measures);
      } else {
        // console.log("SON模型--标签规则---->", JSON.stringify(obj.rules));
      }
      console.log("JSON总模型---->", JSON.stringify(obj));
      console.log("规则对象模型", obj);

    },
    normalizer(node) {
      if (node.children && !node.children.length) {
        delete node.children;
      }
      return {
        id: node.id,
        code: node.id,
        label: node.name,
        children: node.children && node.children.length > 0 ? node.children : 0,
      };
    },
    generateRandomKey() {
      let randomNumber = "";
      randomNumber = this.$options.filters.createUniqueString();
      return randomNumber;
    },
    handleCascader(val) { },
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
        frequencyValue: [],
        frequencyTime: "",
        createType: "",
        formula: "",
        projectName: this.projectName,
        id: "",
      };
      let obj;

      if (this.formula && this.formula.id) {
        // console.log("情况一");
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
        // console.log("情况二")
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

      this.ruleSavingLoad = true;

      estimate(params)
        .then((res) => {
          if (res.code == 200) {
            this.ruleSavingLoad = false;
            this.$refs.estimateDialog.dialogEvent(res.data || [], {
              typeName: "用户分层",
            });
            if (res.data) {
              if (res.data.length > 1) {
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
          copyObj(this.$refs.customTagPage.tagModelList),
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
            this.$message.error(`分层${isPass + 1}:规则不合法`);
          }
        } else {
          this.allowSaving = true;
        }
        //校验二: 检查字段是否为空
      } else if (this.createIndex == 2) {
        obj = Object.assign(this.$refs.basicpointer.modelObject, this.ruleForm);
        obj.rules.measures[0].echoObj.cascaderList =
          this.$refs.basicpointer.cascaderList;
        // 校验规则
        this.allowSaving = true;
      } else if (this.createIndex == 3) {
        obj = Object.assign(
          this.$refs.firstLastFeature.modelObject,
          this.ruleForm
        );
        obj.rules.measures[0].echoObj.cascaderList =
          this.$refs.firstLastFeature.cascaderList;
        // 校验规则
        this.allowSaving = true;
      } else if (this.createIndex == 4) {
        obj = Object.assign(
          this.$refs.eventPreference.modelObject,
          this.ruleForm
        );
        obj.rules.measures[0].echoObj.cascaderList =
          this.$refs.eventPreference.cascaderList;
        // 校验规则
        this.allowSaving = true;
      } else if (this.createIndex == 5) {
        obj = Object.assign(
          this.$refs.behavioralDistribResult.modelObject,
          this.ruleForm
        );

        obj.rules.measures[0].echoObj.cascaderList =
          this.$refs.behavioralDistribResult.cascaderList;
        // 校验规则
        this.allowSaving = true;
      } else {
        obj = Object.assign(this.$refs.sqlRules.modelObject, this.ruleForm);
        this.allowSaving = true;
      }
      // 估算调用结果
      if (event == "估算") return isPass != null || isEmpty;
      this.$refs["ruleForm"].validate((valid) => {
        console.log(valid, "校验的提示");

        if (valid) {
          if (!this.allowSaving) return;
          //**** 处理组件模型 - 父子组件参数传递处理 -start    ****
          let params = copyObj(obj);
          params.frequencyValue = params.frequencyValue.join(",");
          if (this.createIndex == 1) {
            // 清空保存后校验标识
            obj.ruleList.map((item) => {
              delete item.rules.isValid;
            });
            params.formula = JSON.stringify(obj.ruleList);
            delete params.ruleList;
          } else {
            params.formula = JSON.stringify(obj.rules);
            delete params.rules;
          }
          // ****    end      ****
          params.projectName = this.projectName;
          let content, btnType;
          // 保存时校验-是否需要估算   ***新增标签 false:未曾校验；empty:估算数据为空，提示无意义内容；编辑标签：edit模型改变需要重新进行估算操作；
          if (this.createIndex == 1) {
            if (!this.formula.id) {
              if (!params.isEstimate || params.isEstimate == "edit") {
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
            customClass: "my-confirm", // 添加自定义样式类
            closeOnClickModal: false, // 点击遮罩不关闭
          }).then(() => {
            // 目前支持index=1自定义指标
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
        } else {
          if (!obj.displayName || !obj.name || !obj.categoryId) {
            window.scrollTo({
              top: 0,
              behavior: "smooth",
            });
          }
        }
      });
    },
    isExecute(params) {
      //3. delete isEstimate 字段标识
      this.ruleSavingLoad = true;
      delete params.isEstimate;
      // 编辑接口
      if (this.formula && this.formula.id) {
        params.createType = this.formula.createType;
        params.id = this.formula.id;
        edit(params)
          .then((res) => {
            this.ruleSavingLoad = false;
            if (res.code == 200) {
              this.$router.push({
                name: "userTag",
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
                name: "userTag",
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
        return "自定义标签值";
      } else if (index == 2) {
        return "基础指标值";
      } else if (index == 3) {
        return "首次末次特征";
      } else if (index == 4) {
        return "事件偏好属性";
      } else if (index == 5) {
        return "行为分布结果";
      } else if (index == 6) {
        return "SQL计算结果";
      }
    },
    filterLabel(label) {
      switch (label) {
        case "自定义标签值":
          return 1;
        case "基础指标值":
          return 2;
        case "首次末次特征":
          return 3;
        case "事件偏好属性":
          return 4;
        case "行为分布结果":
          return 5;
        case "SQL 计算结果":
          return 6;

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
        this.$router.push({
          name: "userTag",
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
          // 设置treeSelect 渲染数据源
          // let setDataList = [
          //   ...(this.pointTypeList
          //     ? this.pointTypeList.eventProtoList || []
          //     : []),
          //   ...this.propertyList.userGroupList,
          //   ...this.propertyList.userProperties,
          //   ...this.propertyList.userTagList,
          // ];
          let setDataList = {
            commonPropertySum: this.pointTypeList.eventProtoList || [],
            userGroupList: this.propertyList.userGroupList,
            userProperties: this.propertyList.userProperties,
            userTagList: this.propertyList.userTagList,
          };

          this.$store.dispatch("tracking/setPropertyList", setDataList);
          localStorage.setItem(
            "propertyList",
            JSON.stringify(setDataList) || []
          );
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
<style>
.el-message-box__message p {
  white-space: pre-wrap !important;
}

.el-message-box__content {
  font-size: 13px;
}
</style>

<style lang="scss" scoped>
.tab_custom {
  display: flex;
  justify-content: center;
  align-items: center;

  .tab_icon {
    width: 15px;
    height: 15px;
    // background: #2c7be5;
    background: #b8b9bb;
    line-height: 15px;
    text-align: center;
    border-radius: 50%;
    color: #fff;
    font-size: 11px;
    margin-right: 5px;
  }

  .scroll_icon {
    background: #b8b9bb !important;
  }
}

.box-card {
  position: fixed;
  bottom: 90px;
  right: 25px;
  z-index: 999;
  width: 300px;
  border: 1px solid #2c7be5;

  .clearfix {
    color: #303133;
    font-size: 14px;
    display: flex;
    justify-content: space-between;

    span {
      width: 350px;
      font-weight: 700;
    }

    .el-icon-close:hover {
      color: #2c7be5;
      cursor: pointer;
    }
  }

  .text_item {
    font-size: 13px;
    color: #303133;
    line-height: 30px;
    width: 100%;
    padding: 0 10px;
    cursor: pointer;
  }

  .text_item:hover {
    background: #ecf5ff;
  }

  ::v-deep {
    .el-card__body {
      padding: 0px;
    }

    .el-card__header {
      padding: 10px;
    }
  }
}

::v-deep {
  .el-form-item__error {
    top: 87%;
  }

  .el-form-item {
    margin-bottom: 15px;
  }

  .el-tabs__header {
    margin: 0;
  }

  .el-tabs__nav-wrap::after {
    background-color: #fff;
  }

  .el-loading-spinner {
    top: 30%;
  }

  .vue-treeselect--has-value .vue-treeselect__input {
    height: 32px;
  }

  .vue-treeselect__control {
    height: 32px;
    line-height: 32px;
  }

  .vue-treeselect__label {
    font-size: 14px;
    font-weight: 400 !important;
    color: #4d4d4d;
  }

  // 设置选中的字体颜色
  .vue-treeselect--single .vue-treeselect__option--selected .vue-treeselect__label {
    color: #2c7be5 !important;
  }

  .vue-treeselect--single .vue-treeselect__option--selected {
    background: #dcebfd !important;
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

  // 标签规则
  .tags_rules {
    overflow: auto;
    min-height: 400px;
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
