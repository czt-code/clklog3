<template>
  <div class="leadIn">
    <div class="title">
      上传文件
      <p>(选填)</p>
    </div>
    <div class="leadContent">
      <p>用户属性</p>
      <div style="display: flex; align-items: center; margin-top: 5px">
        <el-select v-model="userProperty" style="width: 230px">
          <el-option
            v-for="x in propertyList.userProperties"
            :key="x.name"
            :label="x.displayName"
            :value="x.name"
          >
          </el-option>
        </el-select>
        <div
          style="
            height: 30px;
            line-height: 30px;
            margin-left: 10px;
            padding: 0 15px;
            border-radius: 4px;
            font-size: 13px;
            background-color: rgb(200 203 205);
          "
        >
          字符串类型
        </div>
      </div>
      <p style="margin-top: 20px">上传</p>
      <el-upload
        class="upload-demo"
        ref="upload"
        action="https://jsonplaceholder.typicode.com/posts/"
        :on-preview="handlePreview"
        :on-remove="handleRemove"
        :file-list="fileList"
        :auto-upload="false"
      >
        <el-button slot="trigger" class="zc_btn_default">选取文件</el-button>
        <div slot="tip" class="el-upload__tip" style="margin-top: 5px">
          上传 TXT、CSV 格式的文件与用户属性进行匹配，匹配结果保留为分群用户
        </div>
        <div style="margin-top: 10px; font-size: 12px; color: #2c7be5">
          下载 TXT 模板 下载 CSV 模板
        </div>
      </el-upload>
    </div>
    <div style="font-size: 13px; color: rgb(209 213 215)">
      可暂不上传文件，在分群创建成功后再补充上传
    </div>
  </div>
</template>

<script>
export default {
  props: {
    propertyList: {
      type: Object,
      default: {
        commonPropertySum: [], //共用事件属性
        userProperties: [], //共用用户属性
      },
    },
  },
  watch: {
    "propertyList.userProperties": {
      handler: function (newVal, oldVal) {
        this.userPropertyList = newVal;
        this.userProperty = this.userPropertyList[0].name;
      },
      deep: true,
    },
  },
  mounted() {
    if (this.userPropertyList && this.userPropertyList.length > 0) {
      this.userProperty = this.userPropertyList[0].name;
    }
  },
  data() {
    return {
      userProperty: "",
      userPropertyList: [],
      fileList: [],
    };
  },
  methods: {
    submitUpload() {
      this.$refs.upload.submit();
    },
    handleRemove(file, fileList) {
      console.log(file, fileList);
    },
    handlePreview(file) {
      console.log(file);
    },
  },
};
</script>

<style lang="scss" scoped>
// .el-input--medium .el-input__inner{
//   height: 40px !important;
//   line-height: 40px;
// }
.leadIn {
  .title {
    margin-top: 20px;
    display: flex;
    font-size: 13px;
    p:nth-child(1) {
      color: #a19f9f;
      margin-left: 5px;
    }
  }

  .leadContent {
    width: 100%;
    min-height: 200px;
    background: #efefef;
    border-radius: 6px;
    margin: 15px 0;
    padding: 20px;
    p {
      line-height: 25px;
      font-size: 13px;
    }
    .upload-demo {
      margin-top: 10px;
    }
  }
}
</style>
