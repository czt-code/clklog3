<template>
  <div>
    <el-dialog :visible.sync="dialogVisible" width="600px" center>
      <div>
        <div class="public-secondHead">预估人数</div>
        <el-table
          class="public-radius"
          :header-cell-style="{
            textAlign: 'center',
            background: '#f7fafe  ',
          }"
          :cell-style="{ textAlign: 'center' }"
          :data="tableData"
          style="width: 600px"
        >
          <el-table-column prop="name" label="用户分层"> </el-table-column>
          <el-table-column prop="rate" label="预估人数/占比">
            <template slot-scope="{ row }">
              <div
                style="display: flex; justify-content: center; padding: 5px 0"
              >
                <div>{{ row.num }}</div>
                <div style="color:rgb(166 161 164);">（{{ row.rate }}%）</div>
              </div>
              <el-progress
                :show-text="false"
                :percentage="row.rate"
                :color="customColor"
              ></el-progress>
            </template>
          </el-table-column>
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
          num:60,
        },
        {
          name: "分层1",
          rate: 25,
          num:20,
        },
        {
          name: "分层2",
          rate: 75,
          num:40,
        },
      ],
    };
  },
  methods: {
    dialogEvent() {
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
