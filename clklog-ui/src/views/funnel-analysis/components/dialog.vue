<template>
  <div>
    <el-dialog :visible.sync="prototypeVisible" :modal-append-to-body="false" :close-on-click-modal="false"
      :close-on-press-escape="false" width="1200px" center class="add_prototype" :title="title">
      <div style="
          background: #fff;
          padding: 20px 30px;
          min-height: 500px;
          border-radius: 4px;
        ">
        <el-form :model="ruleForm" :rules="rules" ref="ruleForm" label-width="100px" class="demo-ruleForm">
          <el-form-item label="漏斗名称" prop="name">
            <el-input v-model="ruleForm.name" :disabled="title != '新增漏斗'" style="font-size: 12px; width: 400px"
              placeholder="请输入漏斗名称"></el-input>
          </el-form-item>
          <div style="
              display: flex;
              justify-content: space-between;
              margin: 20px 0px;
            ">
            <div style="width: 100px; text-align: left; font-size: 15px">
              漏斗步骤
            </div>
            <div style="display: flex; align-items: center">
              设置关联属性
              <div class="parentPosition">
                <el-popover placement="bottom-start" width="200" trigger="hover" class="popImg">
                  <div v-html="$sharedText.relationProtoType" style="padding: 5px; font-size: 12px"></div>
                  <img slot="reference" class="icon-question riseImg" src="@/assets/images/question.png" alt="" />
                </el-popover>
              </div>
              <div style="margin-left: 30px">
                <el-switch v-model="modelObject.isOpenRelation"> </el-switch>
              </div>
            </div>
          </div>

          <div style="min-height: 200px; max-height: 600px; overflow: auto">
            <stepPointCard :modelObject="modelObject" :pointProtoList="pointProtoList" :pointTypeList="pointTypeList"
              :headType="'number'" ref="stepPointCard"></stepPointCard>
          </div>

          <el-form-item>
            <div style="display: flex; margin-left: -70px; margin-top: 40px">
              <el-button class="zc_btn" @click="saveForm">保存</el-button>
            </div>
          </el-form-item>
        </el-form>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { addsApi } from "@/api/sysmanage/funnelAnalysis";
import stepPointCard from "@/components/analysis-model/funnelStep.vue";
import { copyObj } from "@/utils/copy";
import { editApi } from "@/api/sysmanage/funnelAnalysis";
export default {
  components: {
    stepPointCard,
  },
  props: {
    pointProtoList: {
      type: Array,
      default: [],
    },
    pointTypeList: {
      type: Object,
      default: { userProtoList: [], eventProtoList: [] },
    },
    funnelListName: {
      type: Array,
      default: []
    }
  },
  mounted() { },
  data() {
    return {
      rowList: {},
      ruleForm: {
        name: "",
      },
      rules: {
        name: [
          { required: true, message: "漏斗名称不能为空", trigger: "blur" },
        ],
      },
      title: "新增漏斗",
      prototypeVisible: false,
      modelObj: {},
      pointerDefaultMeasureName: "",
      modelObject: {
        name: "",
        isOpenRelation: false, //开启关联性
        steps: [
          {
            customName: "",
            eventName: "",
            type: "normal",
            filter: { relation: "and", filters: [] },
            relevanceField: "",
            relevanceFieldType: "",
          },
        ],
      },
      modelParams: {}, // 父组件传递来的参数
    };
  },

  methods: {
    clearFromEvent() {
      this.$nextTick(() => {
        this.$refs.ruleForm.resetFields();
      });

      let modelObjectNew = {
        name: "",
        isOpenRelation: false, //开启关联性
        steps: [
          {
            customName: "",
            eventName: "",
            type: "normal",
            filter: { relation: "and", filters: [] },
            relevanceField: "",
            relevanceFieldType: "",
          },
        ],
      };
      this.modelObject = modelObjectNew;
    },
    openDialog(val, obj, model) {
      this.prototypeVisible = true;
      this.clearFromEvent();
      this.title = val;
      this.modelParams = copyObj(model);

      if (val == "编辑漏斗") {
        this.rowList = model;
        let modelObj = JSON.parse(model.queryParams);
        // 组件模型
        this.modelObject.name = model.name;
        this.modelObject.steps = modelObj.steps;
        this.modelObject.isOpenRelation = modelObj.isOpenRelation;
        this.$nextTick(() => {
          this.$set(this.ruleForm, "name", model.name);
        });
        return;
      } else {
        this.ruleForm.name = "";
      }
      // 初始steps默认值
      this.$nextTick(() => {
        this.pointProtoList.map((item, index) => {
          item.displayName = item.groupName;
          item.name = item.groupName;
          item.events.map((sub, sub_index) => {
            if (sub_index == 0 && index == 0) {
              this.modelObject.steps[0].eventName = sub.name;
            }
          });
        });
        this.modelObject.steps[0].customName =
          this.pointProtoList[0].events[0].displayName;
      });
    },
    saveForm() {
      // 新增：校验名称重复
      const isDuplicate = this.funnelListName.some(item => item.name === this.ruleForm.name);
      if (isDuplicate && this.title == '新增漏斗') {
        this.$message({
          message: "漏斗名称已存在",
          type: "error",
        });
        return;
      }
      this.modelObject.name = this.ruleForm.name;
      this.$refs["ruleForm"].validate((valid) => {
        if (valid) {
          if (this.title == "新增漏斗") {
            // 关联属性校验功能；
            let flag = this.relationProtoTypeSave();
            if (!flag) {
              return;
            }
            let params = {
              funnelId: "",
              projectName: this.modelParams.projectName,
              name: this.ruleForm.name,
              funnelWindow: "",
              queryParams: JSON.stringify(this.modelObject),
              remark: "",
              creator: "",
              createTime: "",
              updateTime: "",
            };


            addsApi(params).then((res) => {
              if (res && res.code == 200) {
                this.$emit("stepModel", this.modelObject);
                this.prototypeVisible = false;
                this.$emit("updateFunnelList", "新增");
                this.$message({
                  message: "保存成功",
                  type: "success",
                });
              }
            });
          } else {
            this.editForm();
          }
        }
      });
    },
    relationProtoTypeSave() {
      // 关联属性逻辑编写
      if (this.modelObject.isOpenRelation) {
        // 开启关联  大于2个 并且是同属性
        let count = this.modelObject.steps.reduce((acc, obj) => {
          if (obj.relevanceField !== "") {
            return acc + 1;
          } else {
            return acc;
          }
        }, 0);
        if (count < 2) {
          this.$message({
            message: "请至少关联两个属性",
            type: "error",
          });
          return false;
        }
        let filteredFields = this.modelObject.steps
          .filter((obj) => obj.relevanceFieldType !== "")
          .map((obj) => obj.relevanceFieldType);
        let isAllEqual =
          filteredFields.length > 0 &&
          filteredFields.every((value, index, arr) => value === arr[0]);

        // let isAllEqual = this.modelObject.steps.every(
        //   (obj) =>
        //     obj.relevanceFieldType ===
        //     this.modelObject.steps[0].relevanceFieldType
        // );
        if (!isAllEqual) {
          this.$message({
            message: "关联属性类型必须一致",
            type: "error",
          });
          return false;
        } else {
          return true;
        }
      } else {
        // 关闭关联属性  清空relevanceField
        this.modelObject.steps.map((item) => {
          item.relevanceField = "";
          item.relevanceFieldType = "";
        });
        return true;
      }
    },
    editForm() {
      let flag = this.relationProtoTypeSave();
      if (!flag) {
        return;
      }
      if (!this.rowList.owner) {
        return this.$message({
          message: "没有权限修改该漏斗",
          type: "error",
        });
      }
      let params = {
        funnelId: this.modelParams.funnelId,
        name: this.ruleForm.name,
        remark: this.modelParams.remark || "",
        queryParams: JSON.stringify(this.modelObject),
        funnelWindow: this.modelParams.funnelWindow || "",
      };
      editApi(params).then((res) => {
        if (res && res.code == 200) {
          // this.$emit("stepModel", this.modelObject);
          this.prototypeVisible = false;
          this.$emit("updateFunnelList", "编辑", params);
          this.$message({
            message: "编辑成功",
            type: "success",
          });
        }
      });
    },
  },
};
</script>

<style lang="scss" scoped>
::v-deep {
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
    padding: 20px;
    background-color: #eef4fd;
    border-radius: 6px;
  }

  .el-form-item__label {
    font-size: 13px;
    font-weight: 500;
    text-align: left;
    color: #4d4d4d;
  }
}

.parentPosition {
  position: relative;

  .popImg {
    position: absolute;
    left: 0;
    transform: translate(0, -50%); //左右上下
  }
}

.riseImg {
  cursor: pointer;
  width: 12px;
  height: 12px;
  margin-left: 7px;
  margin-top: 3px;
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
