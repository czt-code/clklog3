<template>
  <div>
    <el-select
      v-model="selValue"
      placeholder="请选择"
      filterable
      multiple
      collapse-tags
      style="width: 240px; height: 30px"
      @visible-change="visibleEvent"
      ref="refElSelect"
    >
      <el-option
        v-for="item in options"
        :key="item.value"
        :label="item.label"
        :value="item.value"
      >
      </el-option>
      <div class="selec_footer">
        <el-button size="small" @click="checkAll">全选</el-button>
        <el-button size="small" @click="cancel">取消</el-button>
        <el-button size="small" @click="determine">确定</el-button>
      </div>
    </el-select>
  </div>
</template>

<script>
export default {
  name: "",
  components: {},
  props: {},
  data() {
    return {
      selValue: [],
      lastSelValue: [],
      options: [],
    };
  },
  mounted() {},
  methods: {
    initOptions(list, spliceLength) {
      if (list) {
        this.selValue = [];
        this.options = list.map((item, index) => {
          if (index < spliceLength) {
            this.selValue.push(item);
          }
          return {
            label: item,
            value: item,
          };
        });
      }
    },
    visibleEvent(val) {
      if (val == true) {
        this.lastSelValue = this.selValue;
      } else {
        this.$emit("echartLazy", this.selValue);
      }
    },
    // 鼠标滑入 自动展示下拉框
    mouseOver() {
      this.$refs.refElSelect.handleFocus();
    },

    // 全选
    checkAll() {
      if (this.selValue.length < this.options.length) {
        // 全选
        let valueList = this.options.map((x) => x.value);
        this.selValue = valueList;
      } else if (this.selValue.length === this.options.length) {
        // 全不选
        this.selValue = [];
      }
    },

    // 关闭下拉框
    cancel() {
      this.selValue = this.lastSelValue;
      this.$refs.refElSelect.handleClose();
    },

    // 请求数据并关闭下拉框
    determine() {
      this.$refs.refElSelect.handleClose();
    },
  },
};
</script>

<style scoped lang="scss">
::v-deep {
  .el-button--small {
    padding: 6px 11px;
    margin: 10px;
    .selec_footer {
      /* padding: 4px; */
      display: flex;
      justify-content: center;
    }
  }
}
</style>
