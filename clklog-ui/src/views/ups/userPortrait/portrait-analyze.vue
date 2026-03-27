<template>
  <div style="position: relative; height: 100%; min-height: calc(100vh - 70px)">
    <!--******** PDF下载页HTML *********-->
    <div
      style="position: absolute; top: 100%; width: 100%"
      id="contentToConvert"
    >
      <pdf-echart ref="pdfEchartRef" @allowDownPdf="allowDownPdf"></pdf-echart>
    </div>
    <!--********** html *********-->
    <div>
      <div
        class="block_online block-main public-hoverItem"
        style="min-height: 300px; margin: 20px"
      >
        <div
          style="
            display: flex;
            justify-content: space-between;
            margin-bottom: 20px;
          "
        >
          <p class="public-firstHead">用户群画像分析</p>
          <div style="display: flex; align-items: center">
            <el-button
              style="float: right"
              class="zc_btn"
              v-if="targetCrowd.creator"
              @click="handleComputeEvent"
              v-loading="compute_loading"
              >{{
                !targetCrowd.lastExecuteStatus ? "开始计算" : "重新计算"
              }}</el-button
            >
            <el-button class="zc_btn_default" @click="refreshApi">
              刷新
            </el-button>
            <el-button
              v-if="!$route.query.product"
              @click="copyGroupPortrait"
              class="zc_btn_default"
              >复制
            </el-button>
            <div
              style="position: relative; margin: 0 10px"
              v-if="targetCrowd.lastExecuteStatus"
            >
              <el-button
                v-loading="pdfDownloading"
                class="zc_btn_default"
                @click="downloadPDF"
                >下载 PDF
              </el-button>
            </div>

            <el-button class="zc_btn_default" @click="toBackPath"
              >返回</el-button
            >
          </div>
        </div>

        <p class="public-secondHead" style="margin-top: 35px; width: 100px">
          <!-- 画像人群 -->
          {{ targetCrowd.displayName }}
        </p>
        <!-- 目标对象 -->
        <div class="portrait_block">
          <div class="targer_corwd">
            <div class="inner">
              <div class="targetPerson">目标人群</div>
              <div class="portraitName">目标人群</div>
              <div style="display: flex">
                <p class="portraitNum">
                  {{
                    compute_status === "计算成功"
                      ? (comparisonList.targetUser.count || 0) + "人"
                      : compute_status
                  }}
                </p>
              </div>
              <div style="display: flex; margin-left: 30px">
                <p>占用全部用户：</p>
                {{ allRateFormate(comparisonList.targetUser) }}%
              </div>

              <div
                style="
                  position: absolute;
                  color: #2c7be5;
                  right: 20px;
                  cursor: pointer;
                "
                @click="handleDetail('更新目标人群', 0)"
              >
                详情
              </div>
            </div>
          </div>
          <el-button
            class="zc_btn"
            v-if="
              contrastCrowdList.length < 1 &&
              targetCrowd.creator &&
              !targetCrowd.lastExecuteStartTime
            "
            @click="handleDetail('添加对比人群', 1)"
            >添加对比人群</el-button
          >
        </div>
        <!--  对比人群-->
        <div
          class="portrait_block"
          v-for="(item, index) in contrastCrowdList"
          :key="index"
        >
          <div class="targer_corwd">
            <div class="inner">
              <div class="contrastPerson">对比人群</div>
              <div class="portraitName">{{ item.name }}</div>
              <div style="display: flex">
                <p class="portraitNum">
                  {{
                    compute_status === "计算成功"
                      ? ((comparisonList.contrastUser[index] &&
                          comparisonList.contrastUser[index].count) ||
                          0) + "人"
                      : compute_status
                  }}
                </p>
              </div>
              <div style="display: flex; margin-left: 30px">
                <p>占用全部用户：</p>
                {{ allRateFormate(comparisonList.contrastUser[index]) }}%
              </div>
              <div
                style="
                  position: absolute;
                  color: #2c7be5;
                  right: 20px;
                  cursor: pointer;
                  display: flex;
                "
              >
                <div @click="handleDetail('更新对比人群', index)">详情</div>
                <div
                  v-if="
                    targetCrowd.creator && !targetCrowd.lastExecuteStartTime
                  "
                  style="margin-left: 10px"
                  @click="handleDelete(item, index)"
                >
                  删除
                </div>
              </div>
            </div>
          </div>
          <!-- contrastCrowdList.length < 5   限制对比条数5条 -->
          <el-button
            class="zc_btn"
            v-if="
              index == 0 &&
              targetCrowd.creator &&
              !targetCrowd.lastExecuteStartTime &&
              contrastCrowdList.length < 5
            "
            @click="handleDetail('添加对比人群')"
            >添加对比人群</el-button
          >
        </div>
      </div>
      <!-- 画像信息 -->
      <div
        class="block_online block-main public-hoverItem"
        style="min-height: 400px; margin: 20px"
      >
        <p class="public-firstHead">画像信息</p>
        <div
          style="
            width: 100%;
            display: flex;
            justify-content: right;
            align-items: center;
          "
        >
          <el-checkbox
            v-if="
              portraitInfoList.length > 0 &&
              isMergeBtnloadFnish &&
              targetCrowd.lastExecuteStatus
            "
            v-model="isMergeViews"
            style="margin-right: 15px; font-size: 13px"
            @change="handleMerge"
            >合并视图</el-checkbox
          >
          <el-button
            v-if="targetCrowd.creator"
            @click="addPortraitInfo"
            class="zc_btn"
            >添加画像信息</el-button
          >
        </div>
        <!-- echarts表格内容 -->
        <div v-show="portraitInfoList.length > 0">
          <portrait-echart
            v-show="!mergeOpen"
            ref="portraitEchartRef"
            @editPortraitInfo="editPortraitInfo"
            @handleComputeStatus="handleComputeStatus"
            @clearPortraitInfo="portraitInfoList = []"
            @openMergeEcharts="openMergeEcharts"
          ></portrait-echart>
          <merge-echart v-show="mergeOpen" ref="mergeEchartRef"></merge-echart>
        </div>
        <div
          v-if="loadingContrast && portraitInfoList.length == 0"
          v-loading="loadingContrast"
          element-loading-text="加载中"
          element-loading-spinner="el-icon-loading"
          style="
            display: flex;
            justify-content: center;
            align-items: center;
            min-height: 300px;
          "
        ></div>
        <div
          v-if="portraitInfoList.length == 0 && !loadingContrast"
          style="
            display: flex;
            justify-content: center;
            align-items: center;
            min-height: 300px;
          "
        >
          <div class="info">
            <p>暂无画像信息</p>
            <p>请添加画像信息</p>
          </div>
        </div>
      </div>
      <portraitinfo-dialog
        ref="portraitinfoDialogRef"
        @updatePortraitInfoAPi="updatePortraitInfoAPi"
      ></portraitinfo-dialog>
      <rules-dialog
        @updatePortrait="updatePortrait"
        ref="rulesDialog"
      ></rules-dialog>
    </div>
  </div>
</template>

<script>
import rulesDialog from "./rules-dialog.vue";
import portraitinfoDialog from "./components/portraitinfo-dialog.vue";
import portraitEchart from "./portrait-echart.vue";
import mergeEchart from "./merge-echart.vue";
import pdfEchart from "./pdf-echart.vue";
import {
  get,
  update,
  getlistportrait, //获取画像信息列表
  getComparison,
  portraitTagNow,
  groupPortraitCopy,
} from "@/api/upsapi/groupportrait";
import { copyObj } from "@/utils/copy";
export default {
  components: {
    portraitinfoDialog,
    rulesDialog,
    portraitEchart,
    mergeEchart,
    pdfEchart,
  },
  computed: {
    projectName() {
      return this.$store.getters.projectName;
    },
  },
  mounted() {
    // 画像信息-图表接口
    this.portraitInfoListApi();
  },
  data() {
    return {
      isMergeBtnloadFnish: false,
      compute_loading: false,
      compute_status: "待计算",
      comparisonList: {
        targetUser: {},
        contrastUser: [],
      },
      targetCrowd: {},
      mergeOpen: false,
      isMergeViews: false,
      contrastCrowdList: [], //对比人群
      portraitInfoList: [],
      rotateFlag: false,
      loadingContrast: false, //用于加载是否存在对比图表
      contrastFinish: false,
      pdfDownloading: false,
      notifyInstance: [],
      gropPortraitInfo: [],
      polling: null,
    };
  },
  methods: {
    openMergeEcharts(val) {
      this.isMergeBtnloadFnish = true;
    },
    copyGroupPortrait() {
      this.$prompt("添加报告名称", "复制", {
        cancelButtonText: "取消",
        confirmButtonText: "确定",
        inputPattern: /^.+$/,
        inputErrorMessage: "报告名称不能为空",
      })
        .then(({ value }) => {
          groupPortraitCopy({
            id: this.targetCrowd.id,
            name: value,
          }).then((res) => {
            this.compute_status = "待计算";
            this.$router.replace({
              path: "analyze",
              query: {
                product: "newlys",
                id: res.data || "",
                projectName: this.projectName,
              },
            });
            this.mergeOpen = false;
            this.isMergeViews = false;
            this.$refs.portraitEchartRef.copyPortraitList();
            this.portraitInfoListApi();
          });
        })
        .catch(() => {
          this.$message({
            type: "info",
            message: "取消输入",
          });
        });
    },
    handleComputeEvent() {
      if (!this.compute_loading) {
        this.portraitTagNowExecute();
      }
    },
    portraitTagNowExecute() {
      let title;
      if (this.targetCrowd.lastExecuteStatus) {
        title = "是否重新计算？";
      } else {
        title =
          "“开始计算”后，将无法修改目标人群和对比人群的规则也无法新增更多对比人群，确认要“开始计算”吗？";
      }
      this.$confirm(title, {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        cancelButtonClass: "custom-cancel-button",
        type: "warning",
      }).then(() => {
        this.isMergeBtnloadFnish = false; //接口加载完成才可以合并视图
        this.$refs.portraitEchartRef.loadingEvent(true);
        this.compute_status = "计算中";
        this.$refs.portraitEchartRef.updateComputeStatus("", "计算中");
        this.compute_loading = true;
        let params = {
          name: "",
          displayName: "",
          description: "",
          frequency: "",
          frequencyValue: "",
          frequencyTime: "",
          updateType: "",
          createType: "",
          formula: "",
          projectName: "",
          id: "",
        };
        for (let key in this.targetCrowd) {
          if (key in params) {
            params[key] = this.targetCrowd[key]; // 如果存在，则赋值
          }
        }
        setTimeout(() => {
          portraitTagNow(params)
            .then(() => {
              this.$message.success("计算成功");
              this.compute_loading = false;
            })
            .catch(() => {
              this.compute_loading = false;
            });
        }, 1000);

        this.polling = setInterval(() => {
          get({ id: this.$route.query.id })
            .then((res) => {
              if (res.code == 200 && res.data) {
                this.targetCrowd = res.data;
                this.compute_status = this.targetCrowd.lastExecuteStatus;
                // if (this.portraitInfoList.length > 0 && !this.isMergeViews) {
                if (!this.isMergeViews) {
                  if (this.targetCrowd.lastExecuteStatus == "计算成功") {
                    if (this.polling) {
                      clearInterval(this.polling);
                      this.polling = null;
                      this.$refs.portraitEchartRef.updateComputeStatus(
                        res.data,
                        "计算成功",
                        this.portraitInfoList
                      );
                    }
                  }
                } else {
                  if (this.targetCrowd.lastExecuteStatus == "计算成功") {
                    if (this.polling) {
                      clearInterval(this.polling);
                      this.polling = null;
                      this.$refs.mergeEchartRef.updateComputeStatus(
                        res.data,
                        "计算成功",
                        this.portraitInfoList
                      );
                    }
                  }
                }
              }
            })
            .catch((error) => {
              console.error("请求出错:", error); // 添加错误捕获
              clearInterval(this.polling); // 请求出错时停止轮询
              this.polling = null;
            });
        }, 3000);
      });
    },
    handleComputeStatus(status) {
      if (status == "计算成功") {
        this.compute_status = status;
        getComparison({ id: this.$route.query.id }).then((res) => {
          if (res.data) {
            this.comparisonList.contrastUser = [];
            let originList = this.getOriginList();
            // ******** 参数1：原始数据，参数2：对比数据 *******
            let dataList = this.processList(originList, res.data);
            dataList.forEach((item) => {
              if (item.name == this.getTargetName()) {
                this.comparisonList.targetUser = item;
              } else {
                this.comparisonList.contrastUser.push(item);
              }
            });
          }
        });
      }
    },
    getTargetName(index) {
      let portraitInfoList =
        JSON.parse(localStorage.getItem("gropPortraitInfo")) || {};
      if (portraitInfoList.formula && portraitInfoList.formula.length > 0) {
        return portraitInfoList.formula[index ? index : 0]?.name || "";
      } else {
        return "";
      }
    },
    getOriginList() {
      let portraitInfoList = JSON.parse(
        localStorage.getItem("gropPortraitInfo")
      );
      return (portraitInfoList && portraitInfoList.formula) || [];
    },
    processList(originList, compareList) {
      let result = [];
      originList.forEach((compareItem) => {
        let originItem = compareList.find(
          (item) => item.name === compareItem.name
        );
        if (originItem) {
          result.push(originItem);
        } else {
          result.push({
            name: compareItem.name,
            count: 0,
            timestamp: "",
            totalUser: 0,
            totalTagged: 0,
            distributions: [],
          });
        }
      });
      return result;
    },
    editPortraitInfo(item, status) {
      this.$refs.portraitinfoDialogRef.openDialog(item);
    },
    // 刷新接口事件
    updatePortraitInfoAPi(object) {
      getlistportrait({ id: this.$route.query.id }).then((res) => {
        if (res.data) {
          this.portraitInfoList = res.data;
          if (this.portraitInfoList.length > 0) {
            this.$nextTick(() => {
              this.$refs.portraitEchartRef.update_portrait_list(
                object,
                res.data,
                this.contrastCrowdList,
                this.targetCrowd
              );
            });
          }
        }
      });
    },
    useCopareEvent() {
      if (
        this.portraitInfoList.length == 0 &&
        this.targetCrowd.lastExecuteStatus == "计算成功"
      ) {
        this.handleComputeStatus(this.targetCrowd.lastExecuteStatus);
        this.compute_status = this.targetCrowd.lastExecuteStatus;
      }
    },
    getPortraitApi() {
      let query = this.$route.query;
      get({ id: query.id })
        .then((res) => {
          localStorage.setItem(
            "gropPortraitInfo",
            JSON.stringify({
              id: res.data.id,
              displayName: res.data.displayName,
              formula: JSON.parse(res.data.formula),
            })
          );
          if (res.code == 200 && res.data) {
            this.targetCrowd = res.data;
            this.useCopareEvent();
            let portraitDataList = JSON.parse(res.data.formula);
            if (portraitDataList.length > 1) {
              this.contrastCrowdList = portraitDataList.slice(1);
            } else {
              this.contrastCrowdList = [];
            }
            if (!this.isMergeViews) {
              if (this.portraitInfoList.length > 0) {
                this.$refs.portraitEchartRef.initApiList(
                  this.portraitInfoList,
                  this.contrastCrowdList,
                  this.targetCrowd
                );
              }
            }
            this.loadingContrast = false;
          }
        })
        .catch(() => {
          this.loadingContrast = false;
        });
    },
    allRateFormate(item) {
      if (!this.targetCrowd.lastExecuteStartTime) return 0;

      if (item && item.count) {
        if (item.totalUser === 0) {
          return 0;
        }
        return ((item.count / item.totalUser) * 100).toFixed(2);
      } else {
        return 0;
      }
    },
    btnPermission(creator) {
      return this.$route.query.product;
    },
    handleMerge(type) {
      let infoList = this.$refs.portraitEchartRef._data.portraitInfoList;
      this.mergeOpen = this.isMergeViews;
      if (type && this.portraitInfoList.length > 0) {
        this.$refs.mergeEchartRef.initApiList(
          infoList,
          this.contrastCrowdList,
          this.targetCrowd
        );
      } else {
        this.$refs.portraitEchartRef.updateEcharts();
      }
    },
    // 编辑源代码用于刷新页面操作
    refreshApi() {
      this.portraitInfoListApi();
    },
    downloadPDF() {
      if (!this.isMergeBtnloadFnish) {
        return this.$message.error("请计算完成后再下载");
      }
      // 当前方案二
      let infoList = copyObj(
        this.$refs.portraitEchartRef._data.portraitInfoList
      );
      if (!this.pdfDownloading) {
        this.$refs.pdfEchartRef.initApiList(
          infoList,
          this.contrastCrowdList,
          this.targetCrowd,
          this.comparisonList
        );
        this.notifyInstance = this.$notify({
          message: "下载中，请勿离开此页面",
          duration: 0,
          customClass: "notify_custom",
        });
      }
      this.pdfDownloading = true;
    },
    // pdf-html是否渲染完成
    allowDownPdf() {
      this.lodashDownload();
    },
    someEventFunction() {
      if (this.notifyInstance) {
        this.notifyInstance.close();
      }
    },
    lodashDownload() {
      this.$htmlToPdf(
        "contentToConvert",
        this.targetCrowd.displayName || "用户群画像下载报告"
      )
        .then((result) => {
          if (result) {
            this.someEventFunction();

            this.pdfDownloading = false;
            setTimeout(() => {
              this.$message.success("PDF文件下载成功");
            }, 500);
          } else {
            this.pdfDownloading = false;
            this.someEventFunction();
            setTimeout(() => {
              this.$message.error("下载失败");
            }, 500);
          }
        })
        .catch((error) => {
          this.pdfDownloading = false;
          this.someEventFunction();
          this.$message.error("下载失败");
        });
    },
    portraitInfoListApi() {
      this.loadingContrast = true;
      let query = this.$route.query;
      getlistportrait({ id: query.id }).then((res) => {
        if (res.code == 200) {
          if (res.data) {
            this.portraitInfoList = res.data;
          }
          this.getPortraitApi();
        }
      });
    },

    handleRefresh() {
      this.rotateFlag = true;
      setTimeout(() => {
        this.rotateFlag = false;
      }, 1000);
    },

    toBackPath(flag) {
      let title = "离开将丢失已编辑的内容，是否离开？";
      let tip1 = "确认离开？";
      if (flag == "保存") {
        title = "确认保存";
        tip1 = "";
      }
      this.$confirm(title, tip1, {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        cancelButtonClass: "custom-cancel-button",
        type: "warning",
      }).then(() => {
        this.$router.push({ path: "list" });
      });
    },
    // 详情操作
    // item   对比人群的数据
    handleDetail(type, index, item) {
      // 参数一：更新详情; 参数二：接口获取目标人群的数据
      if (type == "更新目标人群") {
        this.$refs.rulesDialog.openDialogEvent(type, index, this.targetCrowd);
      } else if (type == "更新对比人群") {
        this.$refs.rulesDialog.openDialogEvent(
          type,
          index + 1,
          this.targetCrowd
        );
      } else {
        this.$refs.rulesDialog.openDialogEvent(type, "", this.targetCrowd);
      }
    },
    removeElementAtIndex(array, index) {
      if (index >= 0 && index < array.length) {
        return array.splice(index, 1);
      }
    },

    async handleDelete(item, index) {
      let formula = copyObj(JSON.parse(this.targetCrowd.formula));
      let newArry = formula.filter((item, idx) => idx != index + 1);
      update({
        id: this.targetCrowd.id,
        displayName: this.targetCrowd.displayName,
        formula: JSON.stringify(newArry),
        createType: "群画像规则",
      }).then((res) => {
        if (res.code === 200) {
          this.portraitInfoListApi();
        }
      });
    },

    addPortraitInfo() {
      this.$refs.portraitinfoDialogRef.openDialog("", this.portraitInfoList);
    },
    updatePortrait(type) {
      if (type == "更新对比人群") {
        this.getPortraitApi();
      } else {
        this.getPortraitApi();
      }
    },
  },
};
</script>
<style lang="scss" scoped>
/* 动态旋转图标 */
@keyframes spin {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

.rotating {
  animation: spin 1s linear infinite;
  font-size: 24px;
}
::v-deep {
  .el-message-box__header {
    font-size: 13px !important;
  }
  .el-checkbox__label {
    font-size: 12px;
  }
  .el-loading-spinner .circular {
    height: 20px;
    margin-top: 12px;
  }
}

@keyframes rotate {
  0% {
    -webkit-transform: rotate(0deg);
  }
  25% {
    -webkit-transform: rotate(90deg);
  }
  50% {
    -webkit-transform: rotate(180deg);
  }
  75% {
    -webkit-transform: rotate(270deg);
  }
  100% {
    -webkit-transform: rotate(360deg);
  }
}
.el-icon-refresh-right:active {
  // transform: rotate(360deg); /* 点击时旋转到360度 */
  animation: rotate 0.1s linear infinite;
}
.el-icon-refresh-right:hover {
  color: #2c7be5;
}
.portrait_block {
  display: flex;
  align-items: center;
  margin-top: 20px;
  .targer_corwd {
    width: 80%;
    min-height: 40px;
    border: 1px solid #e8e8e9;

    border-radius: 2px;
    box-sizing: border-box;
    display: flex;
    align-items: center;
    .inner {
      position: relative;
      display: flex;
      padding: 0 10px;
      height: 25px;
      line-height: 25px;
      color: #4d4d4d;
      font-size: 12px;
      width: 100%;
      .targetPerson {
        height: 25px;
        padding: 0 3px;
        color: #2c7be5;
        border-radius: 2px;
        background: #a6c9f7;
      }
      .contrastPerson {
        height: 25px;
        padding: 0 3px;
        color: #168126;
        border-radius: 2px;
        background: #d2f8d8;
      }

      .portraitName {
        margin: 0 10px;
        width: 200px;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }
      .portraitNum {
        padding: 0 2px;
        border-bottom: 1px solid #2c7be5;
        cursor: pointer;
      }
      .portraitNum:hover {
        color: #2c7be5;
      }
    }
  }
  .zc_btn {
    margin-left: 20px;
  }
}
// <!-- 画像信息 -->
.info {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  margin-top: 40px;
  width: 400px;
  min-height: 150px;
  border-radius: 6px;
  background: #eaf2fc;
  p {
    height: 100%;
    font-size: 16px;
    color: #4d4d4d;
    font-weight: 600;
    line-height: 40px;
  }
}
</style>
