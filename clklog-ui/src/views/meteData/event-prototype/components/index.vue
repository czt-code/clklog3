<template>
  <div>
    <el-dialog
      :visible.sync="DialogVisible"
      :modal-append-to-body="false"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      width="700px"
      title="新增属性"
      class="add_prototype"
    >
      <el-form
        :model="ruleForm"
        :rules="rules"
        ref="ruleForm"
        label-width="120px"
        class="demo-ruleForm"
      >
        <el-form-item label="属性显示名" prop="name">
          <el-input
            v-model="ruleForm.name"
            placeholder="请输入属性显示名"
            style="font-size: 12px"
          ></el-input>
        </el-form-item>
        <el-form-item label="属性英文名" prop="region">
          <el-input
            v-model="ruleForm.region"
            style="font-size: 12px"
            placeholder="只支持英文、数字、下划线且必须以英文字母开头，不可以_结尾"
          ></el-input>
        </el-form-item>
        <el-form-item label="属性事例或说明">
          <el-input
            v-model="ruleForm.illustrate"
            style="font-size: 12px"
            placeholder="属性事例或说明"
          ></el-input>
        </el-form-item>
        <el-form-item label="属性值类型">
          <div style="display: flex; justify-content: space-between">
            <el-radio-group v-model="ruleForm.radioType">
              <el-radio-button label="文本"></el-radio-button>
              <el-radio-button label="数值"></el-radio-button>
              <el-radio-button label="时间"></el-radio-button>
              <el-radio-button label="是非"></el-radio-button>
            </el-radio-group>
          </div>
        </el-form-item>
        <el-form-item label="单位">
          <div style="display: flex">
            <el-input
              v-model="ruleForm.unit"
              style="font-size: 12px;width: 100px;"
              placeholder="请填写单位"
            ></el-input>
            <div style="display: flex">
              <div class="gp-item-title" style="margin-right: 15px">精度</div>
              <el-select
                v-model="ruleForm.accuracy"
                placeholder="请选择"
                style="width: 90px"
              >
                <el-option
                  v-for="item in options"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                >
                </el-option>
              </el-select>
            </div>
          </div>
        </el-form-item>
        <el-form-item label="显示状态">
          <el-radio v-model="ruleForm.statu" label="1">显示</el-radio>
          <el-radio v-model="ruleForm.statu" label="2">隐藏</el-radio>
        </el-form-item>
        <el-form-item label="属性分组">
          <el-input
            v-model="ruleForm.grouping"
            style="font-size: 12px"
            placeholder="必填"
          ></el-input>
        </el-form-item>
        <div style="display: flex; justify-content: center; margin: 30px 0">
          <el-button class="custom_button" @click="saveForm">保存</el-button>
          <el-button
            class="custom_button"
            style="margin-left: 20px"
            @click="cancleForm"
            >取消</el-button
          >
        </div>
      </el-form>
    </el-dialog>
  </div>
</template>

<script>
const channelList = ["IOS", "Andriod", "服务器", "Javascript"];
export default {
  data() {
    return {
      text: "",
      textareaValue: "",
      tableList: [],
      pageNum: 1,
      pageSize: 5,
      total: 0,
      tagList: [
        {
          value: "HTML",
          label: "HTML",
        },
        {
          value: "CSS",
          label: "CSS",
        },
        {
          value: "JavaScript",
          label: "JavaScript",
        },
      ],
      ruleFormTags: {
        eventType: "",
      },
      eventTypeOptions: [
        {
          value: "1",
          label: "水污染",
        },
        {
          value: "2",
          label: "水污染1",
        },
      ],
      platformList: channelList,
      DialogVisible: false,
      ruleForm: {
        statu: "1",
        grouping: "",
        unit: "",
        accuracy: "",
        platform: ["服务器", "IOS"],
        timing: "",
        notes: "",
        name: "",
        region: "",
        receive: "3",
        tags: ["HTML", "CSS"],
      },
      options: [
        {
          value: "选项1",
          label: "黄金糕",
        },
        {
          value: "选项2",
          label: "双皮奶",
        },
        {
          value: "选项3",
          label: "蚵仔煎",
        },
      ],
      rules: {
        name: [
          { required: true, message: "属性显示名不能为空", trigger: "blur" },
        ],
        region: [
          { required: true, message: "标识符不能为空", trigger: "blur" },
        ],
        platform: [
          { required: true, message: "应用平台不能为空", trigger: "blur" },
        ],
        tags: [
          {
            required: true,
            message: "关联自定义属性不能为空",
            trigger: "blur",
          },
        ],
      },
    };
  },
  methods: {
    showShipTemplate() {
      this.$prompt(`请输入新的类型`, "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        inputValidator: (value) => {
          //非空验证
          if (!value) {
            return "请输入内容";
          }
        },
      })
        .then(({ value }) => {
          this.ruleForm.eventType = value;
          this.eventTypeOptions.push({
            value: value,
            label: value,
          });
        })
        .catch(() => {
          this.$message({
            type: "info",
            message: "取消输入",
          });
        });
    },
    visibleChange(visible, refName) {
      this.$nextTick(() => {
        if (visible) {
          const ref = this.$refs[refName];
          let popper = ref.$refs.popper;
          if (popper.$el) popper = popper.$el;
          if (
            !Array.from(popper.children).some(
              (v) => v.className === "el-template-menu__list"
            )
          ) {
            const el = document.createElement("ul");
            el.className = "el-template-menu__list";
            el.style =
              "border-bottom:2px solid rgb(219 225 241); padding:0; color:rgb(64 158 255);font-size: 13px;margin: 0px;text-align: center; ";
            el.innerHTML = `<li class="el-cascader-node text-center" style="height:36px;line-height: 36px;">
              <span class="el-cascader-node__label"><i class="font-blue el-icon-plus"></i>新增类型</span>
              </li>`;
            if (this.isUp) {
              popper.insertBefore(el, popper.children[0]);
            } else {
              popper.appendChild(el);
            }
            el.onclick = () => {
              this.showShipTemplate(null, false);
            };
          }
        }
      });
    },
    copy() {
      if (this.textareaValue) {
        let copyCon = document.getElementById("copyText");
        copyCon.select(); // 选中文本
        document.execCommand("copy"); // 执行浏览器复制命令
        this.$message.success("复制成功！");
      } else {
        this.$message.error("请输入内容");
      }
    },
    saveForm() {
      this.$refs["ruleForm"].validate((valid) => {
        if (valid) {
          this.DialogVisible = false;
        } else {
          // 空值
        }
      });
    },
    cancleForm() {
      this.DialogVisible = false;
    },
    openDialog() {
      this.DialogVisible = true;
    },
  },
};
</script>

<style lang="scss" scoped>
::v-deep {
  .el-dialog {
    border-radius: 6px;
  }
  .el-dialog__body {
    padding: 30px 50px;
  }
  .el-dialog__title {
    font-size: 15px;
    font-weight: 600;
    line-height: 25px;
    color: #4d4d4d;
  }
  .el-form-item__label {
    font-size: 15px;
    font-weight: 500;
    color: #4d4d4d;
  }
}
.ad-h1 {
  margin: 50px 0 30px 0;
  font-size: 15px;
  font-weight: 500;
  color: #4d4d4d;
}
.copy_button {
  height: 30px;
  color: #194580;
  font-size: 13px;
  background-color: #fff;
  margin-top: 20px;
  margin-bottom: 20px;
}
.add_prototype {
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
