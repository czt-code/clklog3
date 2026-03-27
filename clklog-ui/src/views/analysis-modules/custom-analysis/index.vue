<template>
  <div>
    <customBar
      ByRefresh
      ByDayOrHour
      @setFilterBarParams="setFilterBarParams"
      @startAnalysiApi="startAnalysiApi"
    >
    </customBar>
    <div class="public-block">
      <div
        class="block_online block-main public-hoverItem"
        style="margin-top: 20px"
      >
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
          <div style="display: flex">
            <el-button
              v-if="!isNoBookMark && (tagObj || isUpdateFlag)"
              class="zc_btn_default"
              style="line-height: 30px; height: 30px"
              @click="updateTag"
              >更新书签</el-button
            >
            <el-button
              v-if="!isNoBookMark && (tagObj || isUpdateFlag)"
              class="zc_btn_default"
              style="line-height: 30px; height: 30px"
              @click="addBookMark('存为新书签')"
              >存为新书签</el-button
            >
            <el-button
              v-if="isNoBookMark || (!isUpdateFlag && !tagObj)"
              class="zc_btn_default"
              style="line-height: 30px; height: 30px; margin-left: 20px"
              @click="addBookMark('保存书签')"
              >保存书签</el-button
            >
          </div>
        </div>
        <div style="margin: 10px 0; font-size: 14px">事件分析指标筛选</div>
        <div class="new-rule-form" style="margin-top: 30px">
          <create-rule
            ref="CreateRule"
            @customListEvent="customListEvent"
            @customLoading="customLoading"
            @addTagStore="addTagStore"
            @bookmarkRefresh="bookmarkRefresh"
          ></create-rule>
        </div>
      </div>
    </div>
    <!-- 数据变化趋势图 -->
    <div class="public-block" v-if="resultList" ref="chartContent">
      <div
        class="block_online block-main public-hoverItem"
        style="margin-top: 20px"
      >
        <div class="public-tableHead">趋势图</div>
        <customEchart
          @startAnalysiApi="startAnalysiApi"
          ref="customEchart"
          v-loading="loading"
        ></customEchart>
      </div>
    </div>
    <!-- 分析结果 -->
    <div class="public-block" v-if="resultList">
      <div
        class="block_online block-main public-hoverItem"
        style="margin-top: 20px"
      >
        <div
          class="public-tableHead"
          style="display: flex; justify-content: space-between"
        >
          分析结果
          <!-- <el-button class="zc_btn"
            >下载</el-button
          > -->
        </div>
        <customTable ref="customTable" v-loading="loading"></customTable>
      </div>
    </div>
    <bookmarkDialog ref="bookmarkDialog"></bookmarkDialog>
  </div>
</template>

<script>
import { copyObj } from "@/utils/copy";
import customBar from "./components/customBar.vue";
import CreateRule from "./components/index.vue";
import customEchart from "./components/customEchart.vue";
import customTable from "./components/customTable.vue";
import bookmarkDialog from "./components/bookmarkDialog.vue";
export default {
  name: "NewRuleForm",
  components: {
    CreateRule,
    customBar,
    customEchart,
    customTable,
    bookmarkDialog,
  },
  data() {
    return {
      tagLable: "事件分析",
      isUpdateFlag: false,
      filterBarParams: "",
      loading: false,
      tagObj: "",
      resultList: "",
      isNoBookMark: false,//用户是否有书签  true:无书签 false:有书签
    };
  },
  computed: {
    projectName() {
      return this.$store.getters.projectName;
    },
    commonParams() {
      const { projectName } = this;
      return Object.assign({ projectName }, this.filterBarParams);
    },
  },
  mounted() {
    // 更新之后修改标签名
    this.$bus.$on("$tagIsUpdate", (res, obj) => {
      this.isUpdateFlag = res;
      this.isNoBookMark = false;
      this.$router.push({
        path: "customAnalysis",
        query: {
          query: obj.query,
          tagObj: obj.tagObj,
        },
      });
      if (this.$route.query.tagObj) {
        this.tagObj = JSON.parse(this.$route.query.tagObj);
        if (this.tagObj.name) {
          this.tagLable = this.tagObj.name;
        }
      }
    });
    // 初始加載标签名
    if (this.$route.query.tagObj) {
      this.tagObj = JSON.parse(this.$route.query.tagObj);
      if (this.tagObj.name) {
        this.tagLable = this.tagObj.name;
      }
    }
  },
  watch: {
    commonParams(val) {},
  },
  methods: {
    // 当前用户未拥有该书签，可进行分享查看调用操作
    bookmarkRefresh() {
      this.isNoBookMark = true;
      this.startAnalysiApi("refresh");
    },
    // 添加新书签立即存储模式
    addBookMark(label) {
      this.$refs.CreateRule.addTagEvent(label);
    },
    addTagStore(model, flag) {
      if (flag == "更新书签") {
        if (this.$route.query.tagObj) {
          this.tagObj = JSON.parse(this.$route.query.tagObj);
        }
        this.$refs.bookmarkDialog.openDialog(flag, this.tagObj, model);
      } else {
        this.$refs.bookmarkDialog.openDialog(flag, model);
      }
    },
    updateTag() {
      this.$refs.CreateRule.addTagEvent("更新书签");
    },
    customListEvent(val, modelObject) {
      this.resultList = val;
      this.$nextTick(() => {
        if (this.resultList) {
          this.$refs.customEchart.initEchartEvent(val);
          this.$refs.customTable.initTableEvent(val, modelObject);
          // 分析后的跳转事件
          setTimeout(() => {
            const divTop = this.$refs.chartContent;
            const offsetTop =
              divTop.getBoundingClientRect().top + window.scrollY;
            // window.scrollTo(0, offsetTop - 255);
            window.scrollTo(0, offsetTop - 245);
          }, 500);
        }
      });
    },
    customLoading(flag) {
      if (flag == "clearnData") {
        this.resultList = "";
      }
      this.loading = flag;
    },
    startAnalysiApi(isRefresh) {
      let isBookMark = this.$route.query.isBookMark;
      if (isBookMark) {
        this.$refs.CreateRule.startAnalysis();
      } else if (isRefresh == "refresh") {
        this.$refs.CreateRule.startAnalysis();
      }
    },
    setFilterBarParams(val) {
      this.filterBarParams = copyObj(val);
      this.filterBarParams.projectName = this.projectName;
      this.$refs.CreateRule.customInitEvent(this.filterBarParams);
    },
  },
};
</script>
<style scoped lang="scss"></style>
