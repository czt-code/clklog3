<template>
  <div>
    <el-dialog
      :visible.sync="DialogVisible"
      :modal-append-to-body="false"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      top="2vh"
      width="800px"
      style="min-height: 90vh"
      class="custom_warry"
    >
      <div class="custom-header">
        <div
          class="letter_h1"
          style="text-align: center; line-height: 40px; margin-bottom: 20px"
        >
          感谢对{{copyRight}}的关注与支持！
        </div>
        <div style="letter-spacing: 5px">
          为了给您提供更好的服务与支持，请填写以下表单。
        </div>
      </div>

      <div class="setSpace" style="min-height: 700px">
        <div>
          <div class="letter_h1">是否接收{{copyRight}}后续更新提醒：</div>
          <div style="margin-top: 20px">
            <el-radio v-model="ruleForm.isAccept" :label="true">接收</el-radio>
            <el-radio v-model="ruleForm.isAccept" :label="false"
              >不接收</el-radio
            >
          </div>
        </div>
        <!-- info -->
        <div class="letter_h1 setSpace">联系人信息：</div>
        <el-form
          :model="ruleForm"
          :rules="rules"
          ref="ruleForm"
          label-width="140px"
          class="demo-ruleForm"
        >
          <el-form-item label="公司名称：" prop="displayName">
            <el-input v-model="ruleForm.displayName" placeholder=""></el-input>
          </el-form-item>
          <el-form-item label="联系人：" prop="name">
            <el-input v-model="ruleForm.name" placeholder=""></el-input>
          </el-form-item>
          <el-form-item label="联系邮箱：" prop="email">
            <el-input v-model="ruleForm.email" placeholder=""></el-input>
          </el-form-item>
          <el-form-item label="联系电话：" prop="iphone">
            <el-input v-model="ruleForm.iphone" placeholder=""></el-input>
          </el-form-item>
          <!-- 说明 -->
          <div>
            <span class="letter_h1 setSpace">
              {{copyRight}}在您的项目中的使用场景：
            </span>
            <div class="letter_h2 indent">
              以下信息仅用于我们了解{{copyRight}}在您的项目中的使用场景，
              在后续产品迭代升级时考虑相关行业的特殊性，以提供更好的服务。
            </div>
          </div>

          <el-form-item label="埋点项目类型：" style="margin-top: 20px">
            <el-select
              class="appli_select"
              v-model="ruleForm.type"
              placeholder="请选择指标"
              style="width: 100%; height: 36px"
            >
              <el-option
                v-for="(item, index) in typeList"
                :key="index"
                :label="item"
                :value="item"
              >
              </el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="埋点项目说明：">
            <el-input
              type="textarea"
              maxlength="1000"
              show-word-limit
              v-model="ruleForm.explain"
              placeholder=""
              rows="7"
            ></el-input>
          </el-form-item>
        </el-form>

        <div
          style="
            display: flex;
            justify-content: flex-start;
            height: 50px;
            margin: 50px 0;
          "
        >
          <el-button class="zc_btn" @click="confirm">确认</el-button>
          <el-button
            class="zc_btn_default"
            @click="skipBtn"
            style="margin-left: 180px"
            >跳过</el-button
          >
        </div>
      </div>
      <!-- 确认事件 -->
    </el-dialog>
  </div>
</template>

<script>
const typedata = [
  "电商",
  "社交电商",
  "游戏",
  "泛互联网",
  "品牌零售",
  "互联网金融",
  "证券",
  "银行",
  "企业服务",
  "房产行业",
  "汽车",
  "保险",
  "融合媒体",
  "医疗服务",
  "教育行业",
  "文娱",
  "其他",
];
export default {
  data() {
    return {
      copyRight: window.globalConfig.copyRight || 'ClkLog',
      DialogVisible: false,
      typeList: typedata,
      ruleForm: {
        isAccept: true,
        displayName: "",
        name: "",
        email: "",
        iphone: "",
        type: "",
        explain: "",
      },
      rules: {
        displayName: [
          { required: true, message: "公司名称不能为空", trigger: "blur" },
        ],
        name: [{ required: true, message: "联系人不能为空", trigger: "blur" }],
        email: [
          { required: true, message: "联系邮箱不能为空", trigger: "blur" },
        ],
        iphone: [
          {
            required: true,
            message: "联系电话不能为空",
            trigger: "blur",
          },
        ],
      },
    };
  },
  mounted() {
    this.$nextTick(() => {
      this.$bus.$on("$letter", () => {
        this.DialogVisible = true;
      });
    });
  },
  methods: {
    openLetter() {
      this.DialogVisible = true;
    },
    handleClose() {
      this.DialogVisible = false;
    },
    confirm() {
      this.DialogVisible = false;
    },
    skipBtn() {
      this.DialogVisible = false;
    },
  },
  beforeDestroy(){
    this.$bus.$off("$letter");
  }
};
</script>

<style lang="scss" scoped>
::v-deep {
  .el-dialog__body {
    padding: 0 120px 10px 120px;
  }
  .el-dialog__title {
    font-size: 20px;
  }
  .el-radio__label {
    font-size: 15px;
  }
  .el-form-item__label {
    font-size: 15px;
    font-weight: 400;
    line-height: 36px;
    color: #4d4d4d;
  }
  .el-form-item {
    margin: 20px 0;
  }
}
.custom_warry {
  .letter_h1 {
    font-size: 16px;
    font-weight: 600;
    line-height: 25px;
    color: #4d4d4d;
    letter-spacing: 2px;
  }
  .letter_h2 {
    font-size: 14px;
    font-weight: 400;
    line-height: 30px;
    color: #4d4d4d;
    letter-spacing: 2px;
  }
  .skip {
    cursor: pointer;
  }
  .skip:hover {
    color: #a9c4f9;
  }
  .indent {
    text-indent: 2em;
    margin-top: 10px;
    letter-spacing: 1px;
  }
  .setSpace {
    margin-top: 20px;
  }
  .custom-header {
    font-size: 15px;
  }
}
</style>
