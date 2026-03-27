<template>
  <div>
    <el-dialog
      title="用户属性批量上传"
      :visible.sync="centerDialogVisible"
      :close-on-click-modal="false"
      width="800px"
      center
    >
      <div
        style="
          padding: 0 30px;
          background: #fff;
          padding: 20px 20px;
          border-radius: 6px;
        "
      >
        <el-form label-width="180px">
          <el-form-item label="用户属性采集模板下载：">
            <div class="zc_downTip" @click="downloadFile(file1)">
              {{ copyRight ? copyRight + " -" : "" }}{{ file1 }}
            </div>
          </el-form-item>
          <el-form-item label="" style="margin-top: -15px">
            <div class="zc_downTip" @click="downloadFile(file2)">
              {{ copyRight ? copyRight + " -" : "" }}{{ file2 }}
            </div>
          </el-form-item>

          <el-form-item label="用户属性采集模板上传：">
            <el-upload
              multiple
              :on-change="sliChange"
              class="upload-demo"
              action="#"
              :http-request="httpRequest"
              :before-upload="beforeUpload"
              :on-exceed="handleExceed"
              ref="upload"
            >
              <el-button class="zc_btn_default"
                >上传excel用户属性采集文件</el-button
              >
            </el-upload>
          </el-form-item>
          <el-form-item>
            <el-button
              size="small"
              style="margin-bottom: 20px"
              type="primary"
              @click="handleDemoEvent"
              class="zc_loading_upload"
              v-loading="loading"
              >确认上传</el-button
            >
          </el-form-item>
        </el-form>
        <div class="zc_explain_tip" style="margin-bottom: 20px">
          请先下载
          "用户（自定义）属性"和"用户（预置）属性"模板，然后根据项目在实际应用中的事件采集需求，按照模板要求分别对"用户（自定义）属性"和"用户（预置）属性"进行整理完毕并上传至"用户属性"库方可在前端或服务端按照神策事件埋点方法进行事件埋点。
        </div>
      </div>
    </el-dialog>
    <upload_dialog_tip
      ref="uploadDialogTip"
      @Secondary="Secondary"
    ></upload_dialog_tip>
  </div>
</template>

<script>
import axios from "axios";
import { copyObj } from "@/utils/copy";
import upload_dialog_tip from "@/views/meteData/components/upload_dialog_tip.vue";
import { importUserApi } from "@/api/sysmanage/manageEvent";
export default {
  components: {
    upload_dialog_tip,
  },
  data() {
    return {
      copyRight: window.globalConfig.copyRight || 'ClkLog',
      loading: false,
      file1: "事件分析 - 用户（自定义）属性 - 元数据模板.xlsx",
      file2: "事件分析 - 用户（预置）属性 - 元数据模板.xlsx",
      downloadTipTitle: "",
      centerDialogVisible: false,
      fileParams: "",
      fileList: [],
      typeFlag: "user",
      title: {
        tp1: "确认将所选用户属性采集数据模板上传至",
        tp2: "项目的用户属性元数据表？",
      },
    };
  },
  computed: {
    projectName() {
      return this.$store.getters.projectName;
    },
  },
  methods: {
    // 子父传参
    Secondary() {
      if (window.globalConfig.is_clklog_demo_environment) {
        return this.$bus.$emit("$demo_event");
      }
      this.confirmUpload();
    },
    // 验证项目名称是否正确
    handleDemoEvent() {
      if (this.loading) {
        return;
      }
      this.$refs.uploadDialogTip.projectDialogTip(this.title);
    },
    sliChange(raw, fileList) {
      if (fileList.length > 1) {
        fileList.splice(0, 1);
      }
    },
    httpRequest(raw) {
      this.fileList = [];
      this.fileList.push(raw);
    },
    confirmUpload() {
      if (this.fileList && this.fileList.length > 0) {
        this.fileParams = new FormData();
        this.fileList.forEach((x) => {
          this.fileParams.append("file", x.file);
          this.fileParams.append("projectName", this.projectName);
          this.fileParams.append("propertyType", "用户");
        });
        this.loading = true;
        importUserApi(this.fileParams)
          .then((res) => {
            if (res.code == 200) {
              this.$message.success("上传成功！");
              this.centerDialogVisible = false;
              this.$emit("refreshTableList");
              this.loading = false;
            }
          })
          .catch(() => {
            this.loading = false;
          });
      } else {
        this.$message.error("请上传文件");
      }
    },
    // 上传前
    beforeUpload(file) {
      let fileSize = file.size;
      const FIVE_M = 2 * 1024 * 1024;
      if (fileSize > FIVE_M) {
        this.$message.error("最大上传2M");
        return false;
      }
      const isExcel = /\.(xlsx|xls|xlsm)$/.test(file.name);
      if (!isExcel) {
        this.$message.error("只能上传.xlsx、.xls、.xlsm 文件!");
        return false;
      }
      return true;
    },
    // 文件数量提醒
    handleExceed() {
      this.$message({ type: "error", message: "最多支持1个附件上传" });
    },
    openDialogEvent(type) {
      this.typeFlag = type;
      this.centerDialogVisible = true;
      this.fileParams = "";
      this.fileList = [];
      this.$nextTick(() => {
        this.$refs.upload.clearFiles();
      });
    },
    async downloadFile(val) {
      try {
        let pathFile = "collectionFile/" + val;
        const response = await axios.get(pathFile, {
          responseType: "blob",
        });
        // 创建Blob对象
        const blob = new Blob([response.data], {
          type: "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
        });

        // 创建下载链接
        const url = window.URL.createObjectURL(blob);

        // 创建一个<a>标签并设置相应的属性
        const link = document.createElement("a");
        link.href = url;
        let x_head = this.copyRight ? this.copyRight + "-" : "";
        link.download = x_head + val;

        // 模拟点击下载链接
        link.click();

        // 释放资源
        window.URL.revokeObjectURL(url);
      } catch (error) {
        console.error("下载文件时出错:", error);
      }
    },
  },
};
</script>

<style lang="scss" scoped></style>
