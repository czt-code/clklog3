<template>
  <div class="box-card">
    <div class="public-threeHead">标签数据类型</div>
    <div class="typeItems">
      <el-radio v-model="sqlType" label="STRING">字符串</el-radio>
      <el-radio v-model="sqlType" label="BOOLEAN">布尔</el-radio>
      <el-radio v-model="sqlType" label="NUMBER">数值</el-radio>
      <el-radio v-model="sqlType" label="DATETIME">时间</el-radio>
      <el-radio v-model="sqlType" label="ALL">集合</el-radio>
    </div>
    <div
      class="public-threeHead"
      style="font-size: 12px; color: rgb(175 175 175)"
    >
      SQL 语句中第三列返回值需是字符串类型
    </div>
    <div class="public-threeHead" style="margin: 15px 0">SQL 规则</div>
    <el-tree
      :data="data"
      :props="defaultProps"
      @node-click="handleNodeClick"
    ></el-tree>
  </div>
</template>
<script>
export default {
  data() {
    return {
      sqlType: "BOOLEAN",
      data: [
        {
          label: "一级 1",
          children: [
            {
              label: "二级 1-1",
              children: [
                {
                  label: "三级 1-1-1",
                },
              ],
            },
          ],
        },
        {
          label: "一级 2",
          children: [
            {
              label: "二级 2-1",
              children: [
                {
                  label: "三级 2-1-1",
                },
              ],
            },
            {
              label: "二级 2-2",
              children: [
                {
                  label: "三级 2-2-1",
                },
              ],
            },
          ],
        },
        {
          label: "一级 3",
          children: [
            {
              label: "二级 3-1",
              children: [
                {
                  label: "三级 3-1-1",
                },
              ],
            },
            {
              label: "二级 3-2",
              children: [
                {
                  label: "三级 3-2-1",
                },
              ],
            },
          ],
        },
      ],
      defaultProps: {
        children: "children",
        label: "label",
      },
    };
  },
  methods: {
    handleNodeClick(data) {
      console.log(data);
    },
  },
};
</script>
<style lang="scss" scoped>
.box-card {
  border: 1px solid #ede9e9;
  border-radius: 6px;
  padding: 15px;
  margin: 15px 0px;
  width: 100%;
  .public-threeHead {
    line-height: 20px;
  }
  .el-radio__label {
    font-size: 13px;
  }
  .typeItems {
    margin: 10px 0;
  }
}
</style>
