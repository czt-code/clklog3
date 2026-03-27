<template>
  <div>
    <el-dialog
      :visible.sync="prototypeVisible"
      :modal-append-to-body="false"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      width="800px"
      class="add_prototype"
      :title="title"
    >
      <div
        style="
          background: #fff;
          padding: 20px 20px;
          min-height: 500px;
          border-radius: 4px;
        "
      >
        <el-form
          :model="ruleForm"
          :rules="rules"
          ref="ruleForm"
          label-width="100px"
          class="demo-ruleForm"
          style="margin-top: 20px"
        >
          <el-form-item label="书签名称" prop="bookName">
            <el-input
              v-model="ruleForm.bookName"
              style="font-size: 12px; width: 400px"
              placeholder="请输入书签名称"
            ></el-input>
          </el-form-item>
          <el-form-item label="书签备注">
            <el-input
              rows="4"
              type="textarea"
              v-model="ruleForm.remark"
              style="font-size: 12px; width: 400px"
              placeholder=""
            ></el-input>
          </el-form-item>
          <el-form-item>
            <div style="display: flex; margin-left: -70px; margin-top: 40px">
              <el-button class="zc_btn" @click="saveForm">保存</el-button>
              <!-- <el-button
              class="zc_btn_default"
              style="margin-left: 20px"
              @click="prototypeVisible = false"
              >取消</el-button
            > -->
            </div>
          </el-form-item>
        </el-form>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { addApi, editApi } from "@/api/sysmanage/bookMark";
import { copyObj } from "@/utils/copy";
export default {
  data() {
    return {
      ruleForm: {
        bookName: "",
        remark: "",
        bookmarkId: "",
      },
      rules: {
        bookName: [
          { required: true, message: "书签名称不能为空", trigger: "blur" },
        ],
        // remark: [{ required: true, message: "标识符不能为空", trigger: "blur" }],
      },
      title: "",
      prototypeVisible: false,
      modelObj: {},
      eventType: "事件分析",
    };
  },
  methods: {
    openDialog(val, obj, model, type) {
      this.eventType = type ? type : "事件分析";
      this.title = val;
      this.modelObj = model; //更新进度
      let item = copyObj(obj);
      if (val == "更新书签") {
        this.ruleForm.bookName = item.name;
        this.ruleForm.remark = item.remark;
        this.ruleForm.bookmarkId = item.bookmarkId;
        this.ruleForm.queryParams = item.queryParams;
        this.ruleForm.timeSection = item.timeSection;
      } else {
        this.ruleForm.bookName = "";
        this.ruleForm.remark = "";
        this.modelObj = item;
      }
      this.prototypeVisible = true;
    },
    saveForm() {
      this.$refs["ruleForm"].validate((valid) => {
        if (valid) {
          if (this.title == "更新书签") {
            let params = {
              bookmarkId: this.ruleForm.bookmarkId,
              name: this.ruleForm.bookName,
              remark: this.ruleForm.remark,
              queryParams: this.ruleForm.queryParams,
              timeSection: this.ruleForm.timeSection,
            };
            if (this.$route.query.tagObj) {
              params.queryParams = JSON.stringify(this.modelObj);
            }
            // 增加时间区间
            if (params.queryParams) {
              let queryObj = JSON.parse(params.queryParams);
              let timeFlag = queryObj.timeFlag;
              if (timeFlag) {
                if (timeFlag == "day") {
                  params.timeSection = "今日";
                } else if (timeFlag == "previous") {
                  params.timeSection = "昨日";
                } else if (timeFlag == "week") {
                  params.timeSection = "过去7天";
                } else if (timeFlag == "month") {
                  params.timeSection = "过去30天";
                }
              } else {
                params.timeSection =
                  queryObj.startDate + " 至 " + queryObj.endDate;
              }
            }
            editApi(params).then((res) => {
              if (res.code == 200) {
                this.prototypeVisible = false;
                this.$message.success("更新成功");
                if (this.$route.query.tagObj) {
                  this.$router.push({
                    path: "funnelAnalysis",
                    query: {
                      query: this.$route.query.query,
                      tagObj: JSON.stringify(params),
                    },
                  });
                  this.$bus.$emit("$tagIsUpdated", true, {
                    query: this.$route.query.query,
                    tagObj: JSON.stringify(params),
                  });
                }
                // this.$emit("updatePageList");
              }
            });
          } else {
            this.addTagList();
          }
        }
      });
    },
    addTagList() {
      let params = {
        name: this.ruleForm.bookName,
        remark: this.ruleForm.remark,
        bookmarkId: "",
        projectName: this.modelObj.projectName,
        // category: "事件分析",
        category: this.eventType,
        timeSection: this.modelObj.startDate + " 至 " + this.modelObj.endDate,
        queryParams: JSON.stringify(this.modelObj),
        creator: "",
        createTime: "",
        updateTime: "",
      };

      if (params.queryParams) {
        let queryObj = JSON.parse(params.queryParams);
        let timeFlag = queryObj.timeFlag;
        if (timeFlag == "day") {
          params.timeSection = "今日";
        } else if (timeFlag == "previous") {
          params.timeSection = "昨日";
        } else if (timeFlag == "week") {
          params.timeSection = "过去7天";
        } else if (timeFlag == "month") {
          params.timeSection = "过去30天";
        }
      } else {
        params.timeSection = queryObj.startDate + " 至 " + queryObj.endDate;
      }
      addApi(params).then((res) => {
        if (res.code == 200) {
          let obj = {
            // tabObj: {
            tagObj: {
              bookmarkId: res.data.bookmarkId,
              name: params.name,
              remark: params.remark,
              timeSection: params.timeSection,
            },
            query: params.queryParams,
          };
          obj.tagObj = JSON.stringify(obj.tagObj);
          // 新增测试内容
          this.$bus.$emit("$tagIsUpdated", true, obj,'保存书签');
          this.$message.success("添加成功");
          this.prototypeVisible = false;
        }
      });
    },
  },
};
</script>

<style lang="scss" scoped>
::v-deep {
  // .prototype_dialog .el-dialog__body {
  //   min-height: 500px;
  //   // background-color: #fff;
  //   padding-top: 10px;
  // }
  .el-dialog {
    border-radius: 6px;
  }
  .el-dialog__headerbtn .el-dialog__close {
    font-size: 21px;
  }
  .el-dialog__title {
    margin-left: 16px;
    font-size: 15px;
    color: #4d4d4d;
    font-weight: bold;
  }
  .el-dialog__body {
    // min-height: 500px;
    padding: 20px;
    background-color: #eef4fd;
    border-radius: 6px;
  }
  .el-form-item__label {
    font-size: 15px;
    font-weight: 500;
    color: #4d4d4d;
  }
}
.add_prototype {
  min-height: 500px;
  .custom_button {
    height: 30px;
    color: #fff;
    font-size: 13px;
    background-color: #2c7be5;
  }
  .gp-item-title {
    font-size: 15px;
    font-weight: 500;
    color: #4d4d4d;
  }
}
</style>
