<template>
  <div>
    <el-dialog
      :show-close="true"
      :visible.sync="dialogVisibleTask"
      :modal-append-to-body="false"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      width="1000px"
      top="7vh"
      title="下载任务"
      :before-close="handleClose"
    >
    
      <div
        class="public-hoverItem"
        style="padding: 25px; font-size: 20px; background-color: #fff;position: relative;"
      >
        <div style="position: absolute;right: 0px;top: -56px;right: 25px;">
          <el-button
            icon="el-icon-refresh-right"
            style="margin-right: 20px; width: 72px"
            class="zc_btn"
            @click="exportGetListInit(500)"
            >刷新</el-button
          >
        </div>
        <el-table
          :data="tableData"
          v-loading="taskListLoading"
          border
          height="600px"
          style="width: 100%;"
          class="public-radius"
          ref="singleTable"
          highlight-current-row
          :header-cell-style="{
            textAlign: 'center',
            background: '#f7fafe  ',
          }"
          :cell-style="{ textAlign: 'center' }"
        >
          <el-table-column type="index" label="序号" width="80">
          </el-table-column>
          <el-table-column prop="fileName" label="报表名称" width="180">
          </el-table-column>
          <el-table-column prop="taskStatus" label="状态"> </el-table-column>
          <el-table-column prop="downloadNum" label="下载次数" width="80">
          </el-table-column>
          <el-table-column prop="startTime" label="提交时间">
            <template slot-scope="{ row }">
              <div>{{ row.startTime | formatDateHMS }}</div>
            </template>
          </el-table-column>
          <el-table-column prop="updateTime" label="更新时间">
            <template slot-scope="{ row }">
              <div>{{ row.updateTime | formatDateHMS }}</div>
            </template>
          </el-table-column>

          <el-table-column prop="" label="操作" align="center" width="150">
            <template slot-scope="{ row }">
              <div style="display: flex">
                <div
                  v-if="row.taskStatus == '已完成'"
                  @click="downLoadJob(row)"
                  class="btnEvent"
                  style="margin-right: 10px"
                >
                  <i
                    class="el-icon-download"
                    style="padding-right: 3px; font-size: 14px"
                  ></i
                  >下载
                </div>
                <div class="btnEvent" @click="deleteJob(row)">
                  <i
                    class="el-icon-delete"
                    style="padding-right: 3px; font-size: 14px"
                  ></i
                  >删除
                </div>
              </div>
            </template>
          </el-table-column>
        </el-table>

        <div
          slot="footer"
          class="dialog-footer"
          style="margin-top: 20px; display: flex; justify-content: flex-end"
        >
          <el-button class="zc_btn_default" @click="dialogVisibleTask = false"
            >取 消</el-button
          >
          <el-button class="zc_btn" @click="dialogVisibleTask = false"
            >确 定</el-button
          >
        </div>
      </div>
    
    </el-dialog>
  </div>
</template>

<script>
import { exportJobGetList, exportJobDelete } from "@/api/upsapi/tagmanage";
import { exportJobDownload } from "@/api/trackingapi/download";
import { blobDownloads } from "@/utils/localDownloadUtil.js";
export default {
  data() {
    return {
      dialogVisibleTask: false,
      tableData: [],
      taskListLoading: false,
    };
  },
  computed: {
    projectName() {
      return this.$store.getters.projectName;
    },
  },
  methods: {
    deleteJob(row) {
      exportJobDelete({ id: row.id }).then((res) => {
        if (res.code == 200) {
          this.$message.success("删除成功");
          this.exportGetListInit();
        }
      });
    },
    downLoadJob(row) {
      console.log(row, "输出事件");
      exportJobDownload({
        id: row.id,
        projectName: this.projectName,
      })
        .then((res) => {
          //   this.downLoading = false;
          let name = this.sliceTypeFile(res);
          blobDownloads(res.data, name);
        })
        .catch(() => {
          //   this.downLoading = false;
        });
    },
    sliceTypeFile(res) {
      let fileName = res.headers["content-disposition"] || "";
      const regex = /filename\*=utf-8''(.*)/;
      const match = fileName.match(regex);
      if (match && match[1]) {
        // URL解码匹配到的编码字符串
        const encodedFileName = match[1];
        const decodedFileName = decodeURIComponent(encodedFileName);
        return decodedFileName;
      } else {
        return null;
      }
    },
    openDialogTask() {
      this.dialogVisibleTask = true;
      this.exportGetListInit(0);
    },
    exportGetListInit(time) {
      this.taskListLoading = true;
      setTimeout(() => {
        exportJobGetList({ projectName: this.projectName })
          .then((res) => {
            if (res.data) {
              this.taskListLoading = false;
              this.tableData = res.data;
            }
          })
          .catch(() => {
            this.taskListLoading = false;
          });
      }, time);
    },
    handleClose(done) {
      this.dialogVisibleTask = false;
    },
  },
};
</script>

<style lang="scss" scoped>
::v-deep {
  @import "~@/styles/components/el-checkbox.scss";
  @import "~@/styles/components/el-pagination.scss";
  .el-form-item__label {
    text-align: left;
  }
  .el-dialog {
    border-radius: 6px;
  }
  .el-dialog__headerbtn {
    top: 15px;
  }
  .el-dialog__header {
    padding: 0 !important;
    border-radius: 6px;
    height: 44px;
    line-height: 44px;
    background: #fbfcfe;
  }
  .el-dialog__title {
    margin-left: 16px;
    font-size: 15px;
    color: #4d4d4d;
    font-weight: bold;
  }
  .el-dialog__body {
    padding: 20px !important;
    background-color: #eef4fd;
    border-radius: 6px;
  }
}
.btnEvent {
  cursor: pointer;
  width: 65px;
  height: 28px;
  color: #194580;
  font-weight: 600px;
  border: 1px solid #d8e2ef;
  border-radius: 4px;
  font-size: 12px;
  line-height: 28px;
  text-align: center;
}
.closeIcon {
  cursor: pointer;
  font-size: 20px;
}
.closeIcon:hover {
  color: #2c7be5;
}
</style>
