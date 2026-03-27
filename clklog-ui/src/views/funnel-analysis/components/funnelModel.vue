<template>
  <div class="model-page">
    <div
      style="
        display: flex;
        justify-content: space-between;
        border-bottom: 1px solid gainsboro;
      "
    >
      <div class="public-tableHead" style="width: 60%; white-space: wrap">
        {{ tagLable }}
      </div>

      <div style="display: flex; margin-bottom: 20px">
        <el-button
          class="zc_btn_default"
          style="line-height: 30px; height: 30px; margin-left: 20px"
          @click="openFunnel('新增漏斗')"
          >新增漏斗</el-button
        >
        <el-button
          v-if="(tagObj || isUpdateFlag) && isFindBookId"
          class="zc_btn_default"
          style="line-height: 30px; height: 30px"
          @click="updateTag('更新书签')"
          >更新书签</el-button
        >
        <el-button
          v-if="(tagObj || isUpdateFlag) && isFindBookId"
          class="zc_btn_default"
          style="line-height: 30px; height: 30px"
          @click="addBookMark('存为新书签')"
          >存为新书签</el-button
        >

        <el-button
          v-if="(!isUpdateFlag && !tagObj) || !isFindBookId"
          class="zc_btn_default"
          style="line-height: 30px; height: 30px; margin-left: 20px"
          @click="addBookMark('保存书签')"
          >保存书签</el-button
        >
      </div>
    </div>
    <div style="margin: 10px 0; font-size: 14px">漏斗分析指标筛选</div>
    <div class="rules-group-container tree box" v-show="showFlagPage">
      <div class="containerItem">
        <div class="singItem">
          <div class="titleHead">选择漏斗</div>
          <el-select
            style="min-width: 100px; height: 32px; margin-right: 15px"
            v-model="funnelIdFlag"
            v-loadmore="loadmore"
            placeholder="请选择"
          >
            <el-option
              v-for="(x, index) in funnelListName"
              :key="index"
              :label="x.name"
              :value="x.funnelId"
            >
              <div
                style="
                  margin-right: 50px;
                  position: relative;
                  box-sizing: border-box;
                "
                @click="changeFunnel(x)"
              >
                {{ x.name }}
                <span
                  v-if="x.owner"
                  style="position: absolute; right: -45px"
                  class="span-style-delete"
                  @click.stop="deleteFunnelItem(x)"
                  ><i class="el-icon-delete"
                /></span>
                <span
                  style="position: absolute; right: -20px"
                  class="span-style"
                  @click.stop="editItem(x)"
                  ><i class="el-icon-edit-outline"
                /></span>
              </div>
            </el-option>
          </el-select>
        </div>
        <div class="singItem">
          <div class="titleHead">计算方式</div>
          <el-select
            style="min-width: 100px; height: 32px; margin-right: 15px"
            v-model="modelObject.measurement"
            placeholder="请选择"
          >
            <el-option
              v-for="x in calculation_method"
              :key="x.name"
              :label="x.displayName"
              :value="x.name"
            >
              {{ x.displayName }}
            </el-option>
          </el-select>
        </div>
        <div class="singItem">
          <div class="titleHead">
            转化周期
            <div class="parentPosition">
              <el-popover
                placement="bottom-start"
                width="200"
                trigger="hover"
                class="popImg"
              >
                <div
                  v-html="$sharedText.conversionCycle"
                  style="padding: 5px; font-size: 12px"
                ></div>
                <img
                  slot="reference"
                  class="icon-question riseImg"
                  src="@/assets/images/question.png"
                  alt=""
                />
              </el-popover>
            </div>
          </div>
          <el-select
            style="min-width: 100px; height: 32px; margin-right: 15px"
            v-model="concatenatedValue"
            placeholder="请选择"
          >
            <el-option
              v-for="x in conversion_cycle"
              :key="x.name"
              :label="x.displayName"
              :value="x.name"
            >
              {{ x.displayName }}
            </el-option>
          </el-select>
        </div>
        <!-- 查看维度 -->
        <div class="singItem">
          <fields
            :pointProtoList="pointProtoList"
            :fieldTypeList="fieldTypeList"
            :modelObject="modelObject"
            :propertyList="propertyList"
          ></fields>
        </div>

        <!-- 筛选条件 -->
        <div class="singItem" style="align-items: flex-start">
          <div class="titleHead" style="padding-top: 5px">筛选条件</div>
          <globalFilter
            :pointProtoList="pointProtoList"
            :fieldTypeList="fieldTypeList"
            :modelObject="modelObject"
            :propertyList="propertyList"
          ></globalFilter>
        </div>
      </div>
      <el-button
        class="zc_btn"
        style="margin: 30px 0 0 120px"
        @click="startAnalysis()"
        :disabled="isDisableBtn"
        v-loading="isLoading"
        >开始分析</el-button
      >
    </div>
    <div
      style="
        color: #2c7be5;
        font-size: 12px;
        display: flex;
        justify-content: center;
        cursor: pointer;
        margin-top: 30px;
      "
      @click="isOpenEvent()"
    >
      {{ showFlagPage ? "收起" : "展开"
      }}<i
        :class="showFlagPage ? 'el-icon-arrow-up' : 'el-icon-arrow-down'"
      ></i>
    </div>

    <dialogFunnel
      ref="dialogRef"
      :pointProtoList="pointProtoList"
      :pointTypeList="pointTypeList"
      @updateFunnelList="updateFunnelList"
      :funnelListName="funnelListName"
      @stepModel="stepModel"
    ></dialogFunnel>
    <bookmarkDialog ref="bookmarkDialog"></bookmarkDialog>
    <dialogMsgError ref="dialogMsgError"></dialogMsgError>
  </div>
</template>

<script>
import { MessageBox } from "element-ui";
import bookmarkDialog from "./bookmarkDialog.vue";
import dialogFunnel from "./dialog.vue";
import { copyObj } from "@/utils/copy";

import {
  calculation_method,
  conversion_cycle,
} from "@/utils/modelOptions/funnel";
import fields from "@/components/analysis-model/fields.vue";
import globalFilter from "@/components/analysis-model/globalFilter.vue";
import dialogMsgError from "./dialog-msgError.vue";
import {
  getGroupedPropertiesApi,
  getListNoGroupEventApi,
  getCommonPropertyListApi,
} from "@/api/sysmanage/manageEvent";
import {
  funnelAnalysisApi,
  taskRueryApi,
  taskFetchApi,
} from "@/api/sysmanage/customAnalysis";
import { getPageListApi, deleteApi } from "@/api/sysmanage/funnelAnalysis";
import { getApi } from "@/api/sysmanage/bookMark";
import { mergeCommonPropertiesToEvents } from "@/utils/mergeEventProperties";
export default {
  components: {
    fields,
    globalFilter,
    dialogFunnel,
    bookmarkDialog,
    dialogMsgError,
  },
  mounted() {
    this.initApiList(); // 初始及project变化触发事件
    this.updateTagsEvent(); //标签更新事件
    window.addEventListener("scroll", this.updateScrollPosition);
    if (this.$route.query.query && this.$route.query.query.trim() !== "") {
      try {
        this.modelObject = copyObj(JSON.parse(this.$route.query.query));
        this.$bus.$emit("$refreshRoute");
      } catch (e) {
        // 如果解析失败，使用默认的modelObject
        this.modelObject = {
          steps: [
            {
              customName: "",
              eventName: "",
              type: "normal",
              filter: { relation: "and", filters: [] },
            },
          ],
          window: {
            numeral: 7,
            unit: "day",
          },
        };
      }
    }
    // 判断书签来源
    if (this.$route.query.tagObj && this.$route.query.tagObj.trim() !== "") {
      try {
        let tagObj = JSON.parse(this.$route.query.tagObj);
        this.isFindBookIdEvent(tagObj);
      } catch (e) {
      }
    }
  },
  computed: {
    concatenatedValue: {
      get() {
        return this.modelObject.window.numeral + this.modelObject.window.unit; // 这里可以根据需要调整拼接方式
      },
      set(newValue) {
        const result = newValue.match(/[A-Za-z]+|\d+/g);
        this.modelObject.window.numeral = result[0];
        this.modelObject.window.unit = result[1];
      },
    },
    projectName() {
      return this.$store.getters.projectName;
    },
  },
  watch: {
    modelObject: {
      deep: true,
      handler(newVal, oldVal) {
        this.$nextTick(() => {
          this.$router.replace({
            path: "funnelAnalysis",
            query: {
              query: newVal && JSON.stringify(newVal),
              tagObj: this.tagObj ? JSON.stringify(this.tagObj) : "",
            },
          });
          // 滚动条跳转
          // this.scrollToPosition();

          // 设置触发默认值

          if (!this.funnelIdFlag) {
            if (this.funnelListName.length > 0) {
              this.funnelIdFlag = this.funnelListName[0].funnelId;
              let modelObj =
                this.funnelListName[0].queryParams &&
                JSON.parse(this.funnelListName[0].queryParams);
              this.modelObject.name = this.funnelListName[0].name;
              // 维度动态名称
              this.fieldTypeList = modelObj.steps;
              this.modelObject.steps = modelObj.steps;
            }
          }
        });
      },
    },
    async projectName(val) {
      // 切换漏斗清空图表内容
      this.$emit("modelDataList", "", this.modelObject);

      this.modelObject.projectName = val;
      this.commonParams.projectName = val;
      await this.initSelectList("");
      this.getPrototype(); //指标联级
      this.getListEventPrototype("用户"); //获取指标属性
      this.getListEventPrototype("事件"); //获取指标属性
      this.getCommonPropertyList(); //维度下的属性

      // 切换项目清空历史参数
      this.funnelIdFlag = "";
      this.modelObject.name = "";
      this.modelObject.byFields = [];
      this.modelObject.filter = { filters: [] };

      if (this.funnelListName.length > 0) {
        this.funnelIdFlag = this.funnelListName[0].funnelId;
        let modelObj = JSON.parse(this.funnelListName[0].queryParams);
        this.modelObject.name = this.funnelListName[0].name;
        // 维度动态名称
        this.fieldTypeList = modelObj.steps || [];
        this.modelObject.steps = modelObj.steps;
      }
    },
  },

  data() {
    return {
      seconds: 0,
      secondTimer: null,
      featchTimer: null,
      isDisableBtn: false,
      polling: null,
      pageNum: 1, // 页码
      pageSize: 300, // 条数
      total: 0,
      isFindBookId: true, //判断该账号是否拥有该书签
      // 模型参数 ------------
      scrollPosition: 0,
      showFlagPage: true,
      isLoading: false,
      funnelIdFlag: "",
      modelObject: {
        name: "",
        measurement: "UV", //计算方式
        window: {
          //转换周期
          // numeral: 0,
          // unit: "DAY",
          numeral: 24,
          unit: "HOUR",
        },
        steps: [
          {
            customName: "",
            eventName: "",
            // index: 1,
            type: "normal",
            filter: { relation: "and", filters: [] },
          },
        ], //漏斗添加步骤
        byFields: [], //维度
        filter: { filters: [] }, //全局过滤
        projectName: this.$store.getters.projectName,
        startDate: "",
        endDate: "",
        dataType: "day",
        timeFlag: "day",
      },
      tagLable: "漏斗转化分析",
      isUpdateFlag: false,
      tagObj: "",
      calculation_method: calculation_method,
      conversion_cycle: conversion_cycle,

      funnelListName: [],
      pointProtoList: [], //指标
      pointTypeList: {
        userProtoList: [],
        eventProtoList: [],
      }, //指标
      propertyList: {
        commonPropertySum: [], //共用事件属性
        userProperties: [], //共用用户属性
      },
      fieldTypeList: [],
      commonParams: {},
      enAbleAnalysis: false,
    };
  },
  methods: {
    loadmore() {
      if (this.funnelListName.length < this.total) {
        this.pageSize = this.pageSize + 10;
        this.initSelectList();
      }
    },
    isFindBookIdEvent(val) {
      getApi({ bookmarkId: val.bookmarkId })
        .then((res) => {
          if (res.code == 200) {
            this.isFindBookId = true;
          } else {
            this.isFindBookId = false;
            this.handleRefreshApi();
            console.log("当前用户未拥有该书签");
          }
        })
        .catch((error) => {
          this.isFindBookId = false;
        });
    },
    async useInitApiList(val) {
      this.modelObject.projectName = val;
      this.commonParams.projectName = val;
      this.getPrototype(); //指标联级
      this.getListEventPrototype("用户"); //获取指标属性
      this.getListEventPrototype("事件"); //获取指标属性
      this.getCommonPropertyList(); //维度下的属性
      await this.initSelectList("");
    },
    updateScrollPosition() {
      this.scrollPosition =
        window.scrollY || document.documentElement.scrollTop;
    },
    scrollToPosition() {
      this.$nextTick(() => {
        window.scrollTo(0, this.scrollPosition);
      });
    },

    isOpenEvent() {
      this.showFlagPage = !this.showFlagPage;
    },
    changeFunnel(val) {
      // 切换漏斗清空图表内容
      this.$emit("modelDataList", "", this.modelObject);
      if (val.queryParams) {
        let params = JSON.parse(val.queryParams);
        // 更新维度button;
        this.fieldTypeList = params.steps;
        this.modelObject.name = val.name;
        this.modelObject.steps = params.steps;
      }
      // 切换漏斗清空值
      this.modelObject.byFields = [];
      this.modelObject.filter = { filters: [] };
    },
    initApiList() {
      if (this.$route.query.query) {
        this.commonParams.projectName = JSON.parse(
          this.$route.query.query
        ).projectName;
        this.getPrototype(); //指标联级
        this.getListEventPrototype("用户"); //获取指标属性
        this.getListEventPrototype("事件"); //获取指标属性
        this.getCommonPropertyList(); //维度下的属性
        this.initSelectList();
      } else {
        this.commonParams.projectName = this.projectName;
        this.getPrototype(); //指标联级
        this.getListEventPrototype("用户"); //获取指标属性
        this.getListEventPrototype("事件"); //获取指标属性
        this.getCommonPropertyList(); //维度下的属性
        this.initSelectList();
      }
    },
    // 执行事件
    modelListEvent(params) {
      this.commonParams = copyObj(params);
      // 漏斗分析模型
      this.modelObject.startDate = params.startTime;
      this.modelObject.endDate = params.endTime;
      this.modelObject.dataType = params.timeType;
      this.modelObject.projectName = params.projectName;
      this.modelObject.timeFlag = params.timeFlag;
    },
    editItem(x) {
      this.$refs.dialogRef.openDialog("编辑漏斗", "", x);
    },
    deleteFunnelItem(x) {
      if (!x.owner) {
        return this.$message({
          message: "没有权限删除该漏斗",
          type: "error",
        });
      }
      MessageBox.confirm("确认删除 “" + x.name + " ” ？", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
      }).then((res) => {
        deleteApi({ funnelIds: x.funnelId }).then((res) => {
          if (res.code == 200) {
            this.$message({
              message: "删除成功",
              type: "success",
            });
            this.initSelectList();
          }
        });
      });
    },
    // 添加漏斗实时更新接口  1
    updateFunnelList(type, rules) {
      // 更新步骤清空历史数据
      if (type === "编辑") {
        this.initSelectList(type, rules);
      } else {
        this.$emit("modelDataList", "", this.modelObject);
        this.initSelectList(type);
      }
    },
    routeUrlInitAnalysis() {
      this.enAbleAnalysis = true;
    },
    handleRefreshApi() {
      this.$nextTick(() => {
        this.startAnalysis();
      });
    },
    // 回显漏斗帅选规则   初始调用
    initSelectList(type, rules) {
      let params = {
        pageNum: this.pageNum,
        pageSize: this.pageSize,
        projectName: this.commonParams.projectName,
        name: "",
      };
      getPageListApi(params).then((res) => {
        if (res.code == 200) {
          this.total = res.data.total;
          if (res.data.rows && res.data.rows.length > 0) {
            this.funnelListName = res.data.rows;

            let query = null;
            if (
              this.$route.query.query &&
              this.$route.query.query.trim() !== ""
            ) {
              try {
                query = JSON.parse(this.$route.query.query);
              } catch (e) {
                return;
              }
            } else {
              return;
            }
            // 刷新路由选择步骤
            if (type == "新增") {
              if (this.funnelListName.length > 0) {
                this.funnelIdFlag = this.funnelListName[0].funnelId;
                let modelObj = JSON.parse(this.funnelListName[0].queryParams);
                this.modelObject.name = this.funnelListName[0].name;
                // 维度动态名称
                this.fieldTypeList = modelObj.steps;
                this.modelObject.steps = modelObj.steps;
              } else {
                this.funnelIdFlag = "";
              }
            } else if (type == "编辑") {
              if (rules.funnelId === this.funnelIdFlag) {
                this.modelObject.steps = JSON.parse(rules.queryParams).steps;
                this.fieldTypeList = JSON.parse(rules.queryParams).steps;
                this.$emit("modelDataList", "", this.modelObject);
              }
            } else if (
              this.$route.query.query &&
              this.$route.query.query.trim() !== ""
            ) {
              if (!this.funnelIdFlag) {
                let query = null;
                try {
                  query = JSON.parse(this.$route.query.query);
                } catch (e) {
                  return;
                }
                if (this.funnelListName) {
                  this.funnelListName.map((item) => {
                    if (item.name == query.name) {
                      this.funnelIdFlag = item.funnelId;
                      let funnelSteps =
                        item.queryParams && JSON.parse(item.queryParams);
                      this.modelObject.steps = funnelSteps && funnelSteps.steps;
                      this.fieldTypeList = funnelSteps && funnelSteps.steps;
                    }
                  });
                }
              } else {
                if (this.funnelListName.length > 0) {
                  this.funnelIdFlag = this.funnelListName[0].funnelId;
                  let modelObj = JSON.parse(this.funnelListName[0].queryParams);
                  this.modelObject.name = this.funnelListName[0].name;
                  // 维度动态名称
                  this.fieldTypeList = modelObj.steps;
                  this.modelObject.steps = modelObj.steps;
                } else {
                  this.funnelIdFlag = "";
                  this.modelObject.steps = [
                    {
                      customName: "",
                      eventName: "",
                      type: "normal",
                      filter: { relation: "and", filters: [] },
                    },
                  ];
                }
              }
            }
            //从书签过来/页面刷新 - 需开始分析，但需和选择漏斗进行匹配（因为漏斗步骤有可能编辑或者删除后，规则不匹配的问题）
            if (this.enAbleAnalysis) {
              this.enAbleAnalysis = false;
              let query = null;
              if (this.$route.query.query) {
                try {
                  query = JSON.parse(this.$route.query.query);
                } catch (e) {           
                  return;
                }
              }

              if (!query || !query.name) {
                return;
              }

              const currentFunnelStep = this.funnelListName.find(
                (item) => item.name === query.name
              );

              if (!currentFunnelStep) {
                this.$confirm("原书签内的漏斗模型已被删除", "提示", {
                  confirmButtonText: "确定",
                  cancelButtonText: "取消",
                  cancelButtonClass: "custom-cancel-button",
                  type: "warning",
                })
                  .then(() => {})
                  .catch(() => {});
                return;
              }
              let querySteps = JSON.stringify(query.steps);
              let funnelSteps = JSON.stringify(this.modelObject.steps);
              if (querySteps === funnelSteps) {
                this.startAnalysis();
              } else {
                this.$confirm(
                  "原书签内的漏斗模型已改变，系统将按照最新的漏斗模型进行查询",
                  "提示",
                  {
                    confirmButtonText: "开始分析",
                    cancelButtonText: "取消分析",
                    cancelButtonClass: "custom-cancel-button",
                    type: "warning",
                  }
                )
                  .then(() => {
                    this.startAnalysis();
                  })
                  .catch(() => {});
              }
            }
          } else {
            // 切换projectName清空漏斗列表
            this.modelObject.name = "";
            this.modelObject.byFields = [];
            this.modelObject.filter = { filters: [] };
            this.funnelListName = [];
            this.fieldTypeList = [];
            this.funnelIdFlag = "";
            this.modelObject.steps = [
              {
                customName: "",
                eventName: "",
                type: "normal",
                filter: { relation: "and", filters: [] },
              },
            ];
          }
        }
      });
    },

    updateModelEvent() {
      if (this.$route.query.query && this.$route.query.query.trim() !== "") {
        try {
          let query = JSON.parse(this.$route.query.query);
          if (query) {
            this.modelObject = query;
          }
        } catch (e) {
        }
      }
    },

    updateTagsEvent() {
      this.$bus.$on("$tagIsUpdated", (res, obj, type) => {
        console.log(res, obj, type, "更新标签，执行了该监听");
        // 保存书签后用户拥有该书签
        if (type == "保存书签") {
          this.isFindBookId = true;
        }
        this.isUpdateFlag = res;

        // 使用 nextTick 确保路由跳转完成后再执行后续逻辑
        this.$nextTick(() => {
          this.$router.push({
            path: "funnelAnalysis",
            query: {
              query: obj.query,
              tagObj: obj.tagObj,
            },
          });
          // 路由跳转成功后更新当前状态
          if (obj.tagObj && obj.tagObj.trim() !== "") {
            try {
              this.tagObj = JSON.parse(obj.tagObj);
              if (this.tagObj.name) {
                this.tagLable = this.tagObj.name;
              }
            } catch (e) {
            }
          }
        });
      });
      // 书签名称自定义
      if (this.$route.query.tagObj && this.$route.query.tagObj.trim() !== "") {
        try {
          this.tagObj = JSON.parse(this.$route.query.tagObj);
          if (this.tagObj.name) {
            this.tagLable = this.tagObj.name;
          }
        } catch (e) {
        }
      }
      // 初始加载标签数据
      if (this.$route.query.query && this.$route.query.query.trim() !== "") {
        try {
          let query = JSON.parse(this.$route.query.query);
          this.modelObject = query;
        } catch (e) {
        }
      }
      //初始选择漏斗
    },
    stepModel(model) {},
    apiResCodeEvent(res) {
      if (res) {
        if (res.code === 504) {
          if (this.polling) {
            clearInterval(this.polling);
            this.polling = null;
          }
          if (this.featchTimer) {
            clearInterval(this.featchTimer);
            this.featchTimer = null;
          }
          this.$emit("updataPercent", -1);
          this.seconds = 0;
          this.$emit("modelDataList", "", this.modelObject);
          this.isLoading = false;
          this.$emit("lodingEvents", false);
          this.$bus.$emit("$isDisable", false);
          this.isDisableBtn = false;
          this.$refs.dialogMsgError.openErrorMsg(
            "由于您的请求数据量过大导致连接超时，请调整查询时间范围或数据查看维度后重新进行查询！"
          );
        } else {
          if (this.polling) {
            clearInterval(this.polling);
            this.polling = null;
          }
          if (this.featchTimer) {
            clearInterval(this.featchTimer);
            this.featchTimer = null;
          }
          this.$emit("updataPercent", -1);
          this.seconds = 0;
          this.$emit("modelDataList", "", this.modelObject);
          this.isLoading = false;
          this.$emit("lodingEvents", false);
          this.$bus.$emit("$isDisable", false);
          this.isDisableBtn = false;
          this.$refs.dialogMsgError.openErrorMsg(res.msg || "请求超时");
        }
      } else {
        if (this.polling) {
          clearInterval(this.polling);
          this.polling = null;
        }
        if (this.featchTimer) {
          clearInterval(this.featchTimer);
          this.featchTimer = null;
        }
        this.seconds = 0;
        this.$emit("modelDataList", "", this.modelObject);
        this.isLoading = false;
        this.$emit("lodingEvents", false);
        this.$bus.$emit("$isDisable", false);
        this.isDisableBtn = false;
        this.$refs.dialogMsgError.openErrorMsg("请求超时");
      }
    },
    startAnalysis() {
      if (!this.funnelIdFlag) return this.$message.error("请选择漏斗");
      this.$emit("updataPercent", this.seconds);
      if (this.secondTimer) {
        clearInterval(this.secondTimer);
        this.secondTimer = null;
        this.seconds = 0;
        this.secondTimer = setInterval(() => {
          this.seconds++;
          this.$emit("updataPercent", -1);
        }, 1000);
      } else {
        this.secondTimer = setInterval(() => {
          this.seconds++;
          this.$emit("updataPercent", this.seconds);
        }, 1000);
      }
      // end
      if (this.isLoading) {
        return;
      }
      // 判断是否有轮询机制
      if (this.polling) {
        clearInterval(this.polling);
        this.polling = null;
      }
      this.isLoading = true;
      this.$emit("lodingEvents", true);
      // 开启禁用按钮 防止多次点击操作
      this.isDisableBtn = true;
      this.$bus.$emit("$isDisable", true);
      // end
      this.funnelAnalysisInit();
    },
    // 漏斗异步轮询机制开始分析
    funnelAnalysisInit() {
      let params = copyObj(this.modelObject);
      // params.funnelId =  this.funnelIdFlag;
      //接口获取ID
      funnelAnalysisApi(params)
        .then((res) => {
          if (res.code == 200) {
            this.instanceIdFindEvent(res.data.instanceId);
          } else {
            this.apiResCodeEvent(res);
          }
        })
        .catch((error) => {
          console.log(error, "error");
          this.apiResCodeEvent();
        });
    },
    instanceIdFindEvent(instanceId) {
      // 设置循环时间过长取消请求操作
      // if (this.seconds > 20) {
      let timer = window.globalConfig.clklog_api_load_maxtime || 60;
      if (this.second > timer) {
        if (this.polling) {
          clearInterval(this.polling);
          this.polling = null;
        }
        if (this.secondTimer) {
          clearInterval(this.secondTimer);
          this.secondTimer = null;
        }
        this.$emit("updataPercent", -1);
        this.seconds = 0;
        this.$emit("modelDataList", "", this.modelObject);
        this.isLoading = false;
        this.$emit("lodingEvents", false);
        this.$bus.$emit("$isDisable", false);
        this.isDisableBtn = false;
        // 如果有报错则提示msg内容
        this.$refs.dialogMsgError.openErrorMsg(
          "您的查询时间范围过长或数据查看维度数据过多，请调整查询时间范围或数据查看维度后重新进行查询！"
        );
        return;
      }
      taskRueryApi({ instanceId: instanceId })
        .then((res) => {
          if (res.code == 200) {
            if (res.data.code == 200) {
              if (this.polling) {
                clearInterval(this.polling);
                this.polling = null;
              }
              if (!this.featchTimer) {
                this.featchTimer = setInterval(() => {
                  this.seconds = this.seconds + 1;
                  this.$emit("updataPercent", this.seconds);
                }, 1000);
              }
              // end
              taskFetchApi({ instanceId: instanceId })
                .then((res) => {
                  if (res.code == 200) {
                    this.seconds = 0;
                    this.isLoading = false;
                    // 秒
                    if (this.featchTimer) {
                      clearInterval(this.featchTimer);
                      this.featchTimer = null;
                    }
                    // end
                    this.$emit("updataPercent", -1);
                    if (res.data.result) {
                      this.$emit(
                        "modelDataList",
                        res.data.result,
                        this.modelObject
                      );
                      this.$emit("lodingEvents", false);
                      this.$bus.$emit("$isDisable", false);
                      this.isDisableBtn = false;
                      if (res.data.result.partial) {
                        this.$refs.dialogMsgError.openErrorMsg(
                          "您的查询时间范围过长或数据查看维度数据过多，为保证您的页面数据能够正常加载，系统仅返回部分数据进行展示。"
                        );
                      }
                    } else {
                      this.$emit("modelDataList", "", this.modelObject);
                      this.$emit("lodingEvents", false);
                      this.$bus.$emit("$isDisable", false);
                      this.isDisableBtn = false;
                      this.$refs.dialogMsgError.openErrorMsg(
                        "查询模型错误，请检查并修改查询模型后重新进行分析。"
                      );
                    }
                  } else {
                    this.apiResCodeEvent(res);
                    if (this.featchTimer) {
                      clearInterval(this.featchTimer);
                      this.featchTimer = null;
                    }
                    this.$emit("updataPercent", -1);
                  }
                })
                .catch((error) => {
                  this.apiResCodeEvent();

                  this.$emit("updataPercent", -1);
                });
            } else if (res.data.code == 102) {
              if (this.secondTimer) {
                clearInterval(this.secondTimer);
                this.secondTimer = null;
              }
              if (!this.polling) {
                this.polling = setInterval(() => {
                  this.seconds++;
                  function isMultipleOfTwo(number) {
                    return number % 2 === 0;
                  }
                  if (isMultipleOfTwo(this.seconds)) {
                    this.instanceIdFindEvent(instanceId);
                  }
                  this.$emit("updataPercent", this.seconds);
                }, 1000);
              }
            } else {
              this.apiResCodeEvent(res);
            }
          } else {
            this.apiResCodeEvent(res);
          }
        })
        .catch((error) => {
          this.apiResCodeEvent();
        });
    },

    updateTag(label) {
      this.tagObj.queryParams = JSON.stringify(this.modelObject);
      this.$refs.bookmarkDialog.openDialog(
        label,
        this.tagObj,
        this.modelObject
      );
    },
    addBookMark(label) {
      this.$refs.bookmarkDialog.openDialog(
        label,
        this.modelObject,
        "",
        "漏斗分析"
      );
    },
    openFunnel(name) {
      this.$refs.dialogRef.openDialog(name, "", this.modelObject);
    },

    // 通用属性
    getCommonPropertyList() {
      getCommonPropertyListApi({
        projectName: this.commonParams.projectName,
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
        projectName: this.commonParams.projectName,
      }).then((res) => {
        if (res.code == 200) {
          if (res.data) {
            const mergedData = mergeCommonPropertiesToEvents(res.data);
            this.pointProtoList = mergedData && mergedData.events;
          }
        }
      });
    },
    // 指标属性
    getListEventPrototype(type) {
      let params = {
        projectName: this.commonParams.projectName,
        type: type,
      };
      getListNoGroupEventApi(params).then((res) => {
        if (res.code == 200) {
          if (type == "用户") {
            this.pointTypeList.userProtoList = res.data;
          } else {
            this.pointTypeList.eventProtoList = res.data;
          }
        }
      });
    },
  },
  destroyed() {
    this.$bus.$off(["$refreshRoute", "$isDisable"]);
    // 清理所有定时器
    if (this.polling) {
      clearInterval(this.polling);
      this.polling = null;
    }
    if (this.secondTimer) {
      clearInterval(this.secondTimer);
      this.secondTimer = null;
    }
    if (this.featchTimer) {
      clearInterval(this.featchTimer);
      this.featchTimer = null;
    }
  },
};
</script>

<style lang="scss" scoped>
::v-deep {
  .el-loading-spinner .circular {
    height: 30px !important;
    margin-top: 5px;
  }

  .el-input--medium .el-input__inner {
    margin-top: 5px;
    height: 30px;
  }

  .el-select-dropdown__list {
    padding: 0 0 6px;
  }

  .el-input--medium .el-input__inner {
    font-size: 12px;
  }
}

.model-page {
  width: 100%;
  // min-height: 400px;
  background-color: #fff;
  position: relative;

  .riseImg {
    cursor: pointer;
    width: 12px;
    height: 12px;
    margin-left: 7px;
    margin-top: 3px;
  }

  .parentPosition {
    position: relative;

    .popImg {
      position: absolute;
      left: 0;
      transform: translate(0, -50%); //左右上下
    }
  }

  .containerItem {
    padding: 0 20px;
    margin-top: 30px;
    box-sizing: border-box;

    .singItem {
      display: flex;
      align-items: center;
      margin-bottom: 20px;

      .titleHead {
        display: flex;
        align-items: center;
        width: 100px;
        color: #6d6e70;
        font-size: 13px;
      }
    }
  }
}
</style>
