<template>
  <div class="model-page">
    <div style="
        height: 40px;
        border-bottom: 1px solid #f2f5fa;
        display: flex;
        align-items: flex-start;
        justify-content: center;
        position: relative;
        font-size: 13px;
      ">
      <div style="line-height: 40px">
        {{
          modelObject.name
            ? "“ " + modelObject.name + " ”" + "漏斗转化分析"
            : "漏斗转化分析"
        }}
      </div>

      <div style="position: absolute; right: 50px; display: flex">

        <div style=" display: flex;align-items: center;">
          <div class="searchLable">分组值:</div>
          <el-select v-model="groupValues" style="margin:0 20px;width: 300px;" multiple collapse-tags placeholder="请选择"
            filterable @change="handleGroupLimt">
            <el-option v-for="(item, index) in byValuesGroupList" :key="index" :label="item.label" :value="item.id">
            </el-option>
          </el-select>
        </div>

        <el-popover popper-class="zc_popover" placement="bottom" width="300" trigger="click"
          style="background: #fff !important">
          <div>
            <el-tabs v-model="tabValue" @tab-click="handleClick">
              <el-tab-pane label="显示指标" name="point">
                <el-radio-group v-model="pointItem" style="
                    display: flex;
                    flex-direction: column;
                    line-height: 50px;
                    max-height: 200px;
                    overflow: auto;
                  " @change="checkPointStep">
                  <el-radio v-for="item in tabOptions" :key="item.value" :value="item.value" :label="item.value">
                    {{ item.label }}
                  </el-radio>
                </el-radio-group>
              </el-tab-pane>
              <el-tab-pane label="显示辅助线" name="guide">
                <el-checkbox-group v-model="guideLine" @change="checkGuide">
                  <el-checkbox label="line">均值辅助线</el-checkbox>
                </el-checkbox-group>
              </el-tab-pane>
            </el-tabs>
          </div>
          <el-button slot="reference" class="zc_btn_default" style="margin-right: 15px">显示设置 <i
              class="el-icon-caret-bottom"></i></el-button>
        </el-popover>
      </div>
    </div>
    <div class="chart_container" id="screenshot-box">
      <div style="display: flex; flex-direction: column; width: 30%">
        <!-- 固定头部 -->
        <div class="triangle_container" style="">
          <div class="triangle-rectangle" style="height: 40px"></div>
          <div class="triangle" style="'height: 40px;"></div>
          <div class="remarkCon">
            <span style="margin-top: 5px"> 总转化率 </span>
            <span style="margin-top: 5px">
              {{ totalRateEvent() }}
            </span>
          </div>
        </div>
        <div class="col_left">
          <div v-for="(item, index) in customNameList" :key="index"
            style="display: flex; flex-direction: column; align-items: center">
            <div class="triangle_container" v-if="index != 0">
              <div class="triangle-rectangle" :style="index == 0 ? '' : 'background:#f2f5fa;color:red'"></div>
              <div v-if="index != 0" class="triangle" :style="index == 0 ? '' : 'border-bottom: 25px solid #f2f5fa;'">
              </div>

              <!-- 其余条数 v-if="index != 0" -->
              <div class="remarkCon" :style="index == 0 ? '' : 'color:#475669'">
                {{ filterAllPercent(index, "rate") }}
              </div>
            </div>

            <div class="sing_item">
              <!-- 固定 -->
              <div class="stepIndex">第{{ index + 1 }} 步</div>
              <div class="name">{{ item }}</div>
              <div class="num">
                {{ filterAllPercent(index, "value") }}
                <div v-if="measurementType == 'UV'">人</div>
                <div v-else>次</div>
              </div>
            </div>
          </div>

          <!-- 数据过长 设置总转化  -->
          <!-- <div v-if="customNameList && customNameList.length > 0">
          <div class="triangle_container">
            <div
              class="triangle-rectangle"
              style="background: #f2f5fa; color: red"
            ></div>
            <div
              class="triangle"
              style="border-bottom: 25px solid #f2f5fa"
            ></div>
            <div class="remarkCon" style="color: #475669">
              {{ allStepsSum.completionRate | toFixedPoint }}
            </div>
          </div>
        </div> -->
        </div>
      </div>
      <!-- echarts图表展示内容 -->
      <div class="col_right">
        <funnelEchart ref="funnelEchartRef"></funnelEchart>
      </div>
    </div>
    <el-table border :header-cell-style="{
      textAlign: 'center',
      background: '#f7fafe ',
    }" :cell-style="tableHeaderColor" class="public-radius"
      :data="tableData.slice((pageNum - 1) * pageSize, pageNum * pageSize)" style="width: 100%; margin-top: 30px">
      <el-table-column fixed="left" prop="dimDate" label="时间" width="150" align="left">
      </el-table-column>
      <el-table-column v-for="(item, index) in byFieldsNames"
        :key="'by-' + index + '-' + (item && item.name ? item.name : index)" :label="item.name" width="120" fixed="left"
        show-overflow-tooltip>
        <template slot-scope="scope">
          {{ formatDateUnified(scope.row.byValues[index], item) }}
        </template>
      </el-table-column>

      <el-table-column v-for="(col, index) in tableColumns" :key="index" :label="col.label">
        <el-table-column v-for="(subCol, subIndex) in col.children" :key="subIndex" :prop="subCol.prop"
          :label="subCol.label" :width="subCol.width">
          <template slot-scope="scope">
            <span>
              <template v-if="subCol.prop === 'total_converted_user'">
                {{ scope.row.convertedUser }}
              </template>
              <template v-else-if="subCol.prop === 'total_conversion_rate'">
                {{ (scope.row.conversionRate).toFixed(2) }}
              </template>
              <template v-else-if="scope.row.steps && scope.row.steps[index - 1]">
                <template v-if="subCol.label === '人数' || subCol.label === '次数'">
                  {{ scope.row.steps[index - 1].convertedUser }}
                </template>
                <template v-else-if="subCol.label === '转化率'">
                  {{ scope.row.steps[index - 1].conversionRate.toFixed(2) }}
                </template>
              </template>
              <template v-else>0</template>
              <span v-if="subCol.isRate">%</span>
            </span>
          </template>
        </el-table-column>
      </el-table-column>
    </el-table>
    <div class="block">
      <el-pagination next-text="下一页" :current-page="pageNum" :page-sizes="[10, 20, 30, 40]" :page-size="pageSize"
        layout="total, sizes, prev, pager, next, jumper" :total="tableData.length" @size-change="handleSizeChange"
        @current-change="handleCurrentChange" />
    </div>
  </div>
</template>

<script>
import html2canvas from "html2canvas";
import { copyObj } from "@/utils/copy";
import funnelEchart from "./funnelEchart.vue";
export default {
  components: {
    funnelEchart,
  },
  mounted() { },
  data() {
    return {
      measurementType: "UV",
      pointItem: 0,
      tabOptions: [
      ],
      guideLine: [],
      // 翻页功能
      total: 0,
      pageSize: 10,
      pageNum: 1,
      fetchData: [],
      groupValues: [],//分组值
      byValuesGroupList: [],//分组事件
      modelObject: {}, //模型构造
      allStepsSum: {}, //总体事件
      customNameList: [],
      tableData: [],
      allRateLine: {},//总转化率
      byFieldsNames: [],//平铺维度展示
      StepsLable: "",//选中转换步骤条件展示
      tableColumns: [],
      dataList: {},
      transformedData: [],
      pngLoading: false,
      tabValue: "point",

    };
  },
  methods: {
    formatDateUnified(val, item) {
      // return val;
      if (item.dataType === 'DATETIME') {
        return this.$options.filters.filterTimeFormatUnified(val)
      } else {
        return val;
      }
    },
    totalRateEvent() {
      if (this.allStepsSum && this.allStepsSum.conversionRate) {
        return this.allStepsSum.conversionRate.toFixed(2) + "%"
      } else {
        return 0;
      }
    },
    tableHeaderColor({ row, column, rowIndex, columnIndex }) {
      if (columnIndex === 0) {
        return "text-align:left";
      } else {
        return "text-align:center";
      }
    },

    filtersAllSum(list, subIndex, index, type) {
      let pageNum = this.pageNum;
      let pageSize = this.pageSize;
      if (list) {
        if (type == "rate") {
          if (list.overview.length > 0) {
            return list.overview[index + (pageNum - 1) * pageSize][
              list.overview[index + (pageNum - 1) * pageSize].length - 1
            ].completionRate;
          }
        } else {
          if (list.overview.length > 0) {
            return list.overview[index + (pageNum - 1) * pageSize][
              list.overview[index + (pageNum - 1) * pageSize].length - 1
            ].convertedUser;
          }
        }
      }
    },
    // 日期展开 分解步骤
    filterTetsEvent(list, subIndex, $index, type) {
      if (type == "firstStep") {
        if (list) {
          return list[0].convertedUser || 0;
        }
      } else {
        if (list) {
          let newList = list.slice(1);
          if (type == "rate") {
            return newList[subIndex].conversionRate || 0;
          } else {
            return newList[subIndex].convertedUser || 0;
          }
        }
      }
    },
    openTableEvent(row) {
      if (row.isOpenFlag) {
        this.$set(row, "isOpenFlag", false);
      } else {
        this.$set(row, "isOpenFlag", true);
      }
    },
    // table  转化step;
    filterTableLable(lable) {
      let stepsList = copyObj(lable);
      return stepsList.slice(1);
    },
    // 次数/人数
    filterAllPercent(index, type) {
      if (type == "rate") {
        if (this.allStepsSum.steps && this.allStepsSum.steps.length > 0) {
          return (
            this.allStepsSum.steps[index].conversionRate ? this.allStepsSum.steps[index].conversionRate.toFixed(2) + "%" : "0"
          );
        } else {
          return "0%";
        }
      } else {
        if (this.allStepsSum.steps && this.allStepsSum.steps.length > 0) {
          return this.allStepsSum.steps[index].convertedUser || 0;
        } else {
          return 0;
        }
      }
    },
    // 接收接口参数
    modelListEvent(res, modelObj) {
      this.measurementType = modelObj.measurement || 'UV';
      this.fetchData = res
      // 生成分组事件列表
      this.byValuesGroupList = res.byValuesList.map(item => {
        const label = item[0] === "$ALL" ? "总体" : item.flat().join(",");
        return {
          id: label == "总体" ? "$ALL" : label,
          label
        };
      });

      // 取前4项的 id 作为 groupValues
      this.groupValues = this.byValuesGroupList.slice(0, 10).map(item => item.id);
      // 处理 byFields 维度，提取 name 字段
      this.byFieldsNames = [];

      if (modelObj && Array.isArray(modelObj.byFields)) {
        // this.byFieldsNames = modelObj.byFields.map(f => f && typeof f.name !== 'undefined' ? f.name : '');
        this.byFieldsNames = modelObj.byFields;
      }
      // 一. table 平铺渲染格式，总转换率步骤展示
      if (res.rows) {
        // 拆分 $ALL 和其它数据
        const allData = res.rows.find(row => row.dimDate === '$ALL');
        const otherData = res.rows.filter(row => row.dimDate !== '$ALL');
        this.allStepsSum = allData || {};
        this.tableData = otherData;
      }
      // 维度展示名称过滤

      this.customNameList = modelObj.steps.map((item) => item.customName);
      const columns = [];
      let stepsCount = this.customNameList.length;
      if (stepsCount > 1) {
        columns.push({
          label: `第 1 步 → 第 ${stepsCount} 步 总值`,
          children: [
            { prop: "total_converted_user", label: modelObj.measurement == 'UV' ? "总转化人数" : "总转化次数", width: 120 },
            {
              prop: "total_conversion_rate",
              label: "总转化率",
              isRate: true,
              width: 120,
            },
          ],
        });
      }

      this.customNameList.forEach((name, i) => {
        if (i === 0) {
          columns.push({
            label: `第 1 步: ${name}`,
            children: [{ prop: `step_0_users`, label: modelObj.measurement == 'UV' ? "人数" : "次数" }],
          });
        } else {
          columns.push({
            label: `第 ${i} 步 → 第 ${i + 1} 步`,
            children: [
              {
                prop: `step_${i}_conv_rate`,
                label: "转化率",
                isRate: true,
              },
              { prop: `step_${i}_users`, label: modelObj.measurement == 'UV' ? "人数" : "次数" },
            ],
          });
        }
      });
      this.tabOptions = []
      this.tabOptions = this.customNameList.slice(0).map((name, index) => ({
        value: index,
        label: index == 0 ? "第1步" : "第" + index + "步转化",
      }));
      this.tabOptions.unshift({
        value: 'all',
        label: "总体转换",
      })
      this.tableColumns = columns;
      this.echartsInit(res)
    },
    // 指标步骤切换
    checkPointStep(val) {
      this.guideLine = []
      this.$refs.funnelEchartRef.echartResEvent(this.fetchData, this.pointItem, this.groupValues, this.measurementType);
    },
    handleGroupLimt() {
      this.$refs.funnelEchartRef.echartResEvent(this.fetchData, this.pointItem, this.groupValues, this.measurementType);
    },
    // 辅助线
    checkGuide(val) {
      this.$refs.funnelEchartRef.guideLineEvent(this.guideLine, this.pointItem, '', this.measurementType);
    },
    echartsInit(res) {
      this.$refs.funnelEchartRef.echartResEvent(
        res,
        this.pointItem,
        this.groupValues, 
        this.measurementType
      );
    },
    handleClick() { },
    handleSizeChange(val) {
      this.pageNum = 1;
      this.pageSize = val;
    },
    handleCurrentChange(val) {
      this.pageNum = val;
    },
    onSaveCanvas() {
      this.pngLoading = true;
      const canvas = document.querySelector("#screenshot-box");
      let that = this;
      html2canvas(canvas, { scale: 2, logging: false, useCORS: true }).then(
        function (canvas) {
          const type = "png";
          let imgData = canvas.toDataURL(type);
          // 图片格式处理
          let _fixType = function (type) {
            type = type.toLowerCase().replace(/jpg/i, "jpeg");
            let r = type.match(/png|jpeg|bmp|gif/)[0];
            return "image/" + r;
          };
          imgData = imgData.replace(_fixType(type), "image/octet-stream");
          let toTime = that.$options.filters.todateFunc();
          let filename = "漏斗分析-" + toTime + "." + type;
          // 保存为文件
          //  以bolb文件下载
          that.downFileToLocal(filename, that.convertBase64ToBlob(imgData));
        }
      );
    },
    convertBase64ToBlob(imageEditorBase64) {
      let base64Arr = imageEditorBase64.split(",");
      let imgtype = "";
      let base64String = "";
      if (base64Arr.length > 1) {
        //如果是图片base64，去掉头信息
        base64String = base64Arr[1];
        imgtype = base64Arr[0].substring(
          base64Arr[0].indexOf(":") + 1,
          base64Arr[0].indexOf(";")
        );
      }
      // 将base64解码
      let bytes = atob(base64String);
      //let bytes = base64;
      let bytesCode = new ArrayBuffer(bytes.length);
      // 转换为类型化数组
      let byteArray = new Uint8Array(bytesCode);

      // 将base64转换为ascii码
      for (let i = 0; i < bytes.length; i++) {
        byteArray[i] = bytes.charCodeAt(i);
      }
      // 生成Blob对象（文件对象）
      return new Blob([bytesCode], { type: imgtype });
    },
    downFileToLocal(fileName, blob) {
      // 创建用于下载文件的a标签
      const d = document.createElement("a");
      // 设置下载内容
      d.href = URL.createObjectURL(blob);
      // 设置下载文件的名字
      d.download = fileName;
      // 界面上隐藏该按钮
      d.style.display = "none";
      // 放到页面上
      document.body.appendChild(d);
      // 点击下载文件
      d.click();
      // 从页面移除掉
      document.body.removeChild(d);
      // 释放 URL.createObjectURL() 创建的 URL 对象
      window.URL.revokeObjectURL(d.href);
      this.pngLoading = false;
    },
    handleSize() {
      this.myChart.resize();
    },
  },
  beforeDestroy() {
    window.removeEventListener("resize", this.handleSize);
    if (this.myChart) {
      this.myChart.dispose();
      this.myChart = null;
    }
  },
};
</script>
<style>
.customItem {
  padding: 0 10px;
  height: 25px;
  line-height: 25px;
}

.completeRate {
  color: #2c7bed;
}

.zc_popover {
  background-color: #fff !important;
}
</style>
<style lang="scss" scoped>
::v-deep {
  @import "~@/styles/components/el-pagination.scss";

  // .el-select .el-input.is-focus .el-input__inner {
  //   height: 30px !important;
  // }

  .el-radio {
    line-height: 25px;
  }

}

.demo-table-expand {
  font-size: 0;
}

.demo-table-expand label {
  width: 90px;
  color: #99a9bf;
}

.demo-table-expand .el-form-item {
  margin-right: 0;
  margin-bottom: 0;
  width: 50%;
}

.el-loading-spinner .circular {
  width: 30px;
  height: 30px;
}

.triangle_container {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  min-height: 55px;
  justify-content: center;

  .triangle-rectangle {
    position: relative;
    width: 100px;
    height: 30px;
    background-color: #488bff;
    color: #fff;
  }

  .triangle {
    width: 0;
    height: 0;
    border-left: 50px solid transparent;
    border-right: 50px solid transparent;
    border-bottom: 25px solid #488bff;
    transform: rotate(-180deg);
    margin-bottom: 10px;
    color: #fff;
    margin-top: -1px;
  }

  .remarkCon {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    position: absolute;
    top: 25px;
    color: #fff;
    transform: translate(0, -50%);
  }
}

.model-page {
  width: 100%;
  min-height: 500px;
  background-color: #fff;

  .customEchart {
    width: 100%;
    height: 500px;
  }

  .chart_container {
    display: flex;

    .col_left {
      width: 100%;
      height: 450px;
      overflow: auto;
      padding: 0 20px;

      .sing_item {
        width: 100%;
        height: 50px;
        display: flex;
        align-items: center;
        background-color: #f2f5fa;
        margin-bottom: 10px;
        font-size: 13px;
        padding: 0 10px;
        border-radius: 6px;

        .stepIndex {
          width: 70px;
          height: 30px;
          background-color: #e5ebf2;
          text-align: left;
          margin-right: 10px;
          border-radius: 4px;
          line-height: 30px;
          text-align: center;
        }

        .name {
          width: calc(100% - 80px - 20%);
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
        }

        .num {
          display: flex;
          width: 20%;
          align-items: center;

          p {
            border-bottom: 1px solid #b5b5b6;
          }
        }
      }
    }

    .col_right {
      width: 70%;
      padding: 0 20px;
    }
  }
}
</style>
