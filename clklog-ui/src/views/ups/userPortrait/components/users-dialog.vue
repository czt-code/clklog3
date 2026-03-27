<template>
  <div>
    <el-dialog :visible.sync="dialogVisible" width="800px" center>
      <div>
        <div class="public-secondHead">{{ userObject.name }}</div>
        <el-table
          class="public-radius"
          :header-cell-style="{
            textAlign: 'center',
            background: '#f7fafe  ',
          }"
          :cell-style="{ textAlign: 'center' }"
          :data="tableData"
          style="width: 100%"
        >
          <el-table-column label="序号" type="index" width="80" align="center">
            <!-- <template slot-scope="scope">
              <span v-text="getIndex(scope.$index)"> </span>
            </template> -->
          </el-table-column>
          <el-table-column label="访客id"></el-table-column>
          <el-table-column label="用户名"></el-table-column>
          <el-table-column label="首次访问时间"></el-table-column>
        </el-table>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  data() {
    return {
      customColor: "#409eff",
      dialogVisible: false,
      tableData: [
        {
          name: "全部",
          rate: 100,
          num: 60,
        },
        {
          name: "分层1",
          rate: 25,
          num: 20,
        },
        {
          name: "分层2",
          rate: 75,
          num: 40,
        },
      ],
      userObject: {},
    };
  },
  methods: {
    openDialog(obj) {
      this.userObject = obj;
      this.dialogVisible = true;
    },
  },
};
</script>

<style lang="scss" scoped>
::v-deep {
  .el-dialog {
    border-radius: 6px;
  }
  .el-dialog__footer {
    margin-left: 0 !important;
    width: 100%;
    display: flex;
    justify-content: center;
  }
}
.public-secondHead {
  border-bottom: 1px solid #e7e7e7;
  padding-bottom: 15px;
  margin-bottom: 15px;
}
</style>
