<template>
  <div class="logCon">
    <div v-if="tableData.length > 0">
      <el-radio-group v-model="tabPosition" class="customTab" @change="checkTableEvent">
        <el-radio-button label="stratification">
          <i class="el-icon-s-fold">分层</i></el-radio-button>
        <el-radio-button label="Tile"><i class="el-icon-s-fold">平铺</i></el-radio-button>
      </el-radio-group>

      <!-- 平铺表格 -->
      <div v-if="tabPosition == 'Tile'">
        <el-table :header-cell-style="{
          textAlign: 'center',
          background: '#f7fafe ',
        }" :cell-style="{ textAlign: 'center' }" class="public-radius" border
          :data="tableData.slice((pageNum - 1) * pageSize, pageNum * pageSize)" :span-method="objectSpanMethod"
          style="width: 100%">
          <el-table-column fixed label="序号" type="index" width="50" align="center">
            <template slot-scope="scope">
              <span v-text="getIndex(scope.$index)"> </span>
            </template>
          </el-table-column>
          <el-table-column v-for="(item, index) in TileLabel" :key="index" :label="item" :prop="item"
            style="cursor: pointer" align="left" :show-overflow-tooltip="item == '指标' ? false : true" :fixed="index > filterLength(demisionLabel.length + 1) ? false : true

              " :width="item == '指标' || index < demisionLabel.length ? '190px' : ''
                ">
            <!-- :width="item == '指标' ? '180px' : '150px'" -->
            <!-- 维度大于零时展示 -->
            <template slot-scope="{ row }">
              <div v-if="demisionLabel.length > 0 && index < demisionLabel.length">
                <div v-if="row.byFields[index] == 'DATETIME'">
                  {{ processTimestampsAsync(row.byValues[index]) }}
                </div>
                <div v-else>{{ row.byValues[index] }}</div>
              </div>
              <div v-if="item == '指标'" style="text-align: left">
                <div v-for="(pointer, pointerIndex) in row.pointList" :key="pointerIndex" style="text-align: left">
                  <div :style="pointerIndex + 1 != row.pointList.length
                    ? 'border-bottom:1px solid rgb(215 225 229);padding:5px 0;'
                    : 'padding:5px 0;'
                    ">
                    <el-popover placement="top" trigger="hover">
                      <div>
                        {{ pointer }}
                      </div>
                      <div class="customItem" style="
                          overflow: hidden;
                          white-space: nowrap;
                          text-overflow: ellipsis;
                        " slot="reference">
                        {{ pointer }}
                      </div>
                    </el-popover>
                  </div>
                </div>
              </div>
              <!-- 计算合计值 -->
              <div v-if="item == '总计'" style="text-align: left">
                <div v-for="(pointer, pointerIndex) in row.pointList" :key="pointerIndex" style="text-align: center">
                  <div :style="pointerIndex + 1 != row.pointList.length
                    ? 'border-bottom:1px solid rgb(215 225 229);padding:5px 0;'
                    : 'padding:5px 0;'
                    ">
                    <div class="customItem">
                      {{ summaryList(row.values, pointerIndex) }}
                    </div>
                  </div>
                </div>
              </div>
              <div v-if="index > demisionLabel.length">
                <!-- +2的情况是存在于固定了两个label -->
                <div v-for="(value, valueIndex) in row.values[
                  index - (demisionLabel.length + 2)
                ]" :key="valueIndex" :style="valueIndex + 1 != row.pointList.length
                  ? 'border-bottom:1px solid rgb(215 225 229);padding:5px 0;'
                  : 'padding:5px 0;'
                  ">
                  <div v-if="filterRows(value) || filterRows(value) == 0">
                    <div class="customItem">{{ filterRows(value) }}</div>
                  </div>
                  <div v-else style="height: 25px"></div>
                </div>
              </div>
            </template>
          </el-table-column>
        </el-table>
        <div class="block">
          <el-pagination next-text="下一页" :current-page="pageNum" :page-sizes="[10, 20, 30, 40]" :page-size="pageSize"
            layout="total, sizes, prev, pager, next, jumper" :total="total" @size-change="handleSizeChange"
            @current-change="handleCurrentChange" />
        </div>
      </div>
      <!-- 分层表格 -->
      <div v-if="tabPosition == 'stratification'">
        <el-table :header-cell-style="{
          textAlign: 'center',
          background: '#f7fafe ',
        }" :cell-style="{ textAlign: 'center' }" class="public-radius" border
          :data="tableData.slice((pageNum - 1) * pageSize, pageNum * pageSize)" :span-method="objectSpanMethod"
          style="width: 100%">
          <el-table-column label="序号" fixed type="index" width="50" align="center">
            <template slot-scope="scope">
              <span v-text="getIndex(scope.$index)"> </span>
            </template>
          </el-table-column>
          <el-table-column v-for="(item, index) in stratificaLabel" :key="index" :label="item" :prop="item"
            style="cursor: pointer" :fixed="index > filterLength(demisionLabel.length + 1) ? false : true
              " :width="item == '日期' || index < demisionLabel.length ? '190px' : ''
                ">
            <template slot-scope="{ row }">
              <!-- 分层 维度 -->
              <div v-if="demisionLabel.length > 0 && index < demisionLabel.length">
                {{ row.byValues[index] }}
              </div>
              <!-- 日期 -->
              <div v-if="item == '日期'">
                <div style="
                    border-bottom: 1px solid rgb(215 225 229);
                    padding: 5px 0;
                  ">
                  <div class="customItem">总计</div>
                </div>
                <div v-for="(date, dateIndex) in row.series" :key="dateIndex" style="text-align: center">
                  <div :style="dateIndex + 1 != row.series.length
                    ? 'border-bottom:1px solid rgb(215 225 229);padding:5px 0;'
                    : 'padding:5px 0;'
                    ">
                    <div class="customItem">{{ date }}</div>
                  </div>
                </div>
              </div>
              <!-- 汇总 -->
              <div v-if="index > demisionLabel.length">
                <div style="
                    border-bottom: 1px solid rgb(215 225 229);
                    padding: 5px 0;
                  ">
                  <div class="customItem">
                    {{
                      summaryList(row.values, index - demisionLabel.length - 1)
                    }}
                  </div>
                </div>
                <div v-for="(value, valueIndex) in row.values" :key="valueIndex" :style="valueIndex + 1 != row.values.length
                  ? 'border-bottom:1px solid rgb(215 225 229);padding:5px 0;'
                  : 'padding:5px 0;'
                  ">
                  <div v-if="filterRows(value[index - demisionLabel.length - 1])">
                    <div class="customItem">
                      {{ filterRows(value[index - demisionLabel.length - 1]) }}
                    </div>
                  </div>
                  <div v-else style="height: 25px"></div>
                </div>
              </div>
            </template>
          </el-table-column>
        </el-table>
        <div class="block">
          <el-pagination next-text="下一页" :current-page="pageNum" :page-sizes="[10, 20, 30, 40]" :page-size="pageSize"
            layout="total, sizes, prev, pager, next, jumper" :total="total" @size-change="handleSizeChange"
            @current-change="handleCurrentChange" />
        </div>
      </div>
    </div>
    <div v-else style="font-size: 18px; line-height: 438px; text-align: center">
      暂无数据
    </div>
  </div>
</template>

<script>
import { copyObj } from "@/utils/copy";
export default {
  data() {
    return {
      tableDataTest: [],
      tabPosition: "Tile",
      // tabPosition: "stratification",
      dataChart: {
        echartList: [],
        seriesList: [],
      },
      series: [],
      tableData: [],
      pageNum: 1,
      pageSize: 10,
      total: 0,
      demisionLabel: [],
      TileLabel: [], //平铺
      stratificaLabel: [], //分层
    };
  },
  methods: {
    processTimestampsAsync(val) {
      return this.$options.filters.filterTimeFormatUnified(val)
    },
    initTableEvent(val, modelObject) {
      if (val.rows.length > 0) {
        // 表格 data
        let series = val.series;
        this.tableData = copyObj(val.rows);
        this.tableData.map((item) => (item.series = series));
        // 平铺 label
        this.TileLabel = copyObj(val.series);
        this.TileLabel.unshift("总计");
        this.TileLabel.unshift("指标");
        this.demisionLabel =
          modelObject.byFields.map((item) => item.name) || [];
        this.TileLabel = [...this.demisionLabel, ...this.TileLabel];
        // 分层 label
        let labelList = copyObj(this.tableData[0].pointList) || [];
        labelList.unshift("日期");
        this.stratificaLabel = [...this.demisionLabel, ...labelList];
      } else {
        this.TileLabel = [];
        this.tableData = [];
      }
      this.pageNum = 1;
      this.total = this.tableData.length;
    },

    filterLength(length) {
      if (length > 4) {
        return 4;
      }
      return length;
    },
    summaryList(data, index) {
      let sum = 0;
      for (let i = 0; i < data.length; i++) {
        let num = 0;
        if (data[i][index]) {
          if (data[i][index] && data[i][index] != "NAN") {
            if (Number.isInteger(data[i][index])) {
              num = data[i][index];
            } else {
              if (data[i][index] == "NaN") {
                num = 0;
              } else {
                num = data[i][index].toFixed(2);
              }
            }
          } else {
            num = 0;
          }
        }
        sum = parseFloat(sum) + parseFloat(num);
      }
      return sum;
    },
    filterRows(value) {
      if (value == "NaN") {
        return 0;
      }
      if (value) {
        if (Number.isInteger(value)) {
          return value;
        }
        return value.toFixed(2);
      } else if (value == 0) {
        return 0;
      } else {
        return "";
      }
    },
    getIndex($index) {
      return (this.pageNum - 1) * this.pageSize + $index + 1;
    },
    objectSpanMethod({ row, column, rowIndex, columnIndex }) { },
    handleSizeChange(val) {
      this.pageNum = 1;
      this.pageSize = val;
    },
    handleCurrentChange(val) {
      this.pageNum = val;
    },
    checkTableEvent(val) {
      this.pageSize = 10;
      this.pageNum = 1;
    },
  },
};
</script>

<style lang="scss" scoped>
::v-deep {
  .el-table__body-wrapper {
    z-index: 2;
  }

  .el-table__fixed-footer-wrapper tbody td.custom-cell {
    border-right: 1px solid #dbdfe5 !important;
  }

  @import "~@/styles/components/el-pagination.scss";

  .customTab {
    margin-bottom: 20px;

    .el-radio-button__inner {
      height: 30px;
      line-height: 12px;
      font-size: 12px;
    }

    .el-radio-button--medium .el-radio-button__inner {
      padding: 10px 7px;
    }
  }

  // 自定义table样式
  .el-table--medium td {
    padding: 0 0;
  }

  .el-table .cell {
    // padding: 0 0;
    padding-left: 0;
    padding-right: 0;
  }
}

.customItem {
  padding: 0 10px;
  height: 25px;
  line-height: 25px;
}

.logCon {
  width: 100%;
  min-height: 438px;
  background-color: #fff;
}
</style>
