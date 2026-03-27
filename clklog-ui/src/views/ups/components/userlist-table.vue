<template>
  <div style="padding-bottom: 50px">
    <p class="public-firstHead" style="margin: 20px 0">用户列表</p>
    <el-table
      class="public-radius"
      :header-cell-style="{
        textAlign: 'center',
        background: '#f7fafe  ',
      }"
      :cell-style="{ textAlign: 'center' }"
      :data="userListData"
      style="width: 100%"
      border
    >
      <el-table-column type="index" width="80" label="序号"> </el-table-column>
      <el-table-column
        prop="userId"
        :show-overflow-tooltip="true"
        label="用户ID"
      >
      </el-table-column>
      <el-table-column prop="baseTime" width="200" label="标签更新时间">
        <template slot-scope="{ row }">
          {{ row.baseTime | formatDateHMS }}
        </template>
      </el-table-column>
      <el-table-column prop="value" label="标签值"> </el-table-column>
    </el-table>
    <div class="block">
      <el-pagination
        next-text="下一页"
        :pager-count="5"
        :current-page="pageNum"
        :page-size="pageSize"
        :total="total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
  </div>
</template>

<script>
export default {
  data() {
    return {
      userListData: [],
      pageSize: 10,
      pageNum: 1,
      total: 0,
    };
  },
  methods: {
    handleSizeChange(val) {
      this.pageNum = 1;
      this.pageSize = val;
    },
    handleCurrentChange(val) {
      this.pageNum = val;
    },
  },
};
</script>

<style></style>
