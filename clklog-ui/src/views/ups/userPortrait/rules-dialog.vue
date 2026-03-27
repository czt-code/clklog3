<template>
  <div>
    <el-dialog
      :visible.sync="dialogVisible"
      :close-on-click-modal="false"
      width="1200px"
      top="3vh"
      :title="handlePeopleType(updateType)"
    >
      <el-row style="min-height: 700px">
        <ruleCreator
          @groupPortrait="groupPortrait"
          @loadingEvent="loadingEvent"
          @resetEstimatingState="resetEstimatingState"
          :portraitInfo="portraitInfo"
          ref="ruleCreatorRef"
        ></ruleCreator>

        <div style="display: flex; justify-content: center; margin: 40px">
          <el-button
            v-if="!portraitInfo.lastExecuteEndTime"
            class="zc_btn"
            :disabled="isEstimating"
            @click="saveModelHandle"
            >{{ isEstimating ? '预估中' : '保存' }}</el-button
          >
          <el-button class="zc_btn_default" @click="cancleHandle"
            >取消</el-button
          >
          <el-button
            v-if="isDebug"
            class="zc_btn_default"
            style="margin-left: 40px"
            @click="handleConsole"
            >打印模型</el-button
          >
        </div>
      </el-row>
    </el-dialog>
  </div>
</template>

<script>
import ruleCreator from "./rule-creator";
export default {
  components: {
    ruleCreator,
  },

  data() {
    return {
      isDebug: window.globalConfig.isDebug,
      customColor: "#409eff",
      dialogVisible: false,
      getPortraitList: "", //目标人群接口返回的数据
      updateType: "", //更新类型
      currentIndex: 0,
      portraitInfo: {},
      isEstimating: false, // 预估接口加载状态
    };
  },
  computed: {
    projectName() {
      return this.$store.getters.projectName;
    },
  },
  methods: {
    handlePeopleType(updateType) {
      if (!updateType) {
        return "添加画像目标人群";
      } else if (updateType == "添加对比人群") {
        return "添加画像对比人群";
      } else if (updateType == "更新目标人群") {
        return "更新画像目标人群";
      } else if (updateType == "更新对比人群") {
        return "更新画像对比人群";
      }
    },
    groupPortrait(res, type) {
      this.dialogVisible = false;
      if (this.$route.query.id) {
        this.$emit("updatePortrait", type);
      } else {
        this.$router.push({
          path: "analyze",
          query: { product: "newly", id: res.id },
        });
      }
    },
    // 参数一：更新详情; 参数二：接口获取目标人群的数据;参数三：详情点击传递的目标人群数据
    openDialogEvent(type, index, res) {
      if (res) {
        this.portraitInfo = res;
      }
      this.currentIndex = index;
      this.dialogVisible = true;
      this.updateType = type;
      this.$nextTick(() => {
        if (type == "更新目标人群" || type == "更新对比人群") {
          this.$refs.ruleCreatorRef.updatePropTransfer(res, index);
        } else {
          this.$refs.ruleCreatorRef.updatePropTransfer("");
        }
      });
    },
    saveModelHandle() {
      this.estimateEvent("save");
    },
    estimateEvent(isSave) {
      this.$refs.ruleCreatorRef.consoModelEvent(
        this.updateType,
        this.currentIndex
      );
    },
    handleConsole() {
      this.$refs.ruleCreatorRef.consoModelEvent(
        this.updateType,
        this.currentIndex,
        "打印模型"
      );
    },
    cancleHandle() {
      this.dialogVisible = false;
    },
    loadingEvent() {
      this.isEstimating = true;
    },
    // 重置预估状态
    resetEstimatingState() {
      this.isEstimating = false;
    },
  },
};
</script>

<style lang="scss" scoped>
::v-deep {
  .my-confirm .el-dialog {
    top: 20px !important; /* 调整这个值来设置距离顶部的距离 */
    margin-top: 0 !important; /* 覆盖默认的 margin-top */
    transform: none !important; /* 覆盖可能的 transform 属性 */
  }
  .el-dialog__header {
    text-align: left;
  }
  .el-dialog {
    position: relative;
    border-radius: 6px;
  }
  .el-dialog__footer {
    margin-left: 0 !important;
    width: 100%;
    display: flex;
    justify-content: center;
  }
  
  // 禁用状态下的按钮样式
  .zc_btn.is-disabled {
    background-color: #c0c4cc !important;
    border-color: #c0c4cc !important;
    color: #ffffff !important;
    cursor: not-allowed !important;
  }
}
.public-secondHead {
  padding-bottom: 15px;
}
.rules_block {
  display: flex;
  margin: 20px 0px 20px 50px;
  p {
    width: 130px;
  }
}
</style>
