<template>
  <div>
    <el-dialog
      :visible.sync="dialogVisible"
      :modal-append-to-body="false"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      width="700px"
      class="prototype_dialog"
      title="设置更新规则"
    >
      <div>
        <div class="public-secondHead">更新方式</div>
        <!-- v-removeAriaHidden -->
        <el-radio-group
          v-model="updateType"
          size="small"
          style="height: 30px"
          @change="handleRadio"
        >
          <el-radio label="例行" border>例行</el-radio>
          <el-radio label="手动" border>手动</el-radio>
        </el-radio-group>
        <div style="min-height: 100px">
          <div v-if="updateType == '例行'" class="lixing">
            <p>每</p>
            <!-- <el-date-picker
              style="margin-right: 10px"
              v-model="dateList"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              value-format="yyyy-MM-dd"
              :picker-options="pickerOptions"
            >
            </el-date-picker>
            <p>内</p> -->
            <el-select
              v-model="frequency"
              style="width: 100px; margin-right: 10px"
              @change="filterDateRange"
            >
              <el-option
                v-for="x in updateTimeList"
                :key="x.value"
                :label="x.label"
                :value="x.value"
              >
                <div>
                  {{ x.label }}
                </div>
              </el-option>
            </el-select>
            <el-select
              v-if="frequency != '天'"
              v-model="frequencyValue"
              multiple
              collapse-tags
              style="margin-right: 15px; width: 180px"
              placeholder="请选择"
            >
              <el-option
                v-for="item in dateRangeList"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              >
              </el-option>
            </el-select>

            <el-select
              v-model="frequencyTime"
              placeholder=""
              style="width: 100px; margin-right: 10px"
            >
              <el-option
                v-for="x in hourList"
                :key="x.value"
                :label="x.label"
                :value="x.value"
              >
                <div>
                  {{ x.label }}
                </div>
              </el-option>
            </el-select>
            <p>开始计算</p>
          </div>
          <!-- <div v-if="updateType == '例行'" class="public-threeHead">
            下次计算时间：--
          </div> -->
        </div>
        <div
          style="
            display: flex;
            justify-content: flex-end;
            border-top: 1px solid #e7e7e7;
            padding-top: 25px;
          "
        >
          <el-button class="zc_btn" @click="saveHandle">保存</el-button>
          <el-button class="zc_btn_default" @click="dialogVisible = false"
            >取消</el-button
          >
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { editUpdateMet } from "@/api/upsapi/groupportrait";
import {
  latestVersionCountTime,
  updateTimeList,
} from "@/utils/modelOptions/custom";
import { weekOrMonthRangeList } from "@/utils/index";
export default {
  data() {
    return {
      rowObj: {},
      dialogVisible: false,
      updateType: "手动",
      dateList: [],
      frequency: "",
      frequencyValue: [1],
      frequencyTime: "",
      pickerOptions: {
        shortcuts: [
          {
            text: "最近一周",
            onClick(picker) {
              const end = new Date();
              const start = new Date();
              start.setTime(start.getTime() - 3600 * 1000 * 24 * 7);
              picker.$emit("pick", [start, end]);
            },
          },
          {
            text: "最近一个月",
            onClick(picker) {
              const end = new Date();
              const start = new Date();
              start.setTime(start.getTime() - 3600 * 1000 * 24 * 30);
              picker.$emit("pick", [start, end]);
            },
          },
          {
            text: "最近三个月",
            onClick(picker) {
              const end = new Date();
              const start = new Date();
              start.setTime(start.getTime() - 3600 * 1000 * 24 * 90);
              picker.$emit("pick", [start, end]);
            },
          },
        ],
      },
      updateTimeList: updateTimeList,
      dateRangeList: [],
    };
  },
  computed: {
    hourList() {
      return latestVersionCountTime();
    },
  },
  methods: {
    openDialogEvent(row) {
      this.dialogVisible = true;
      this.rowObj = row;
      if (row.updateType) {
        this.updateType = row.updateType;
        this.frequency = row.frequency;
        this.frequencyTime = row.frequencyTime;
      } else {
        this.updateType = "手动";
        this.frequency = "";
        this.frequencyTime = "";
      }
      this.filterDateRange(row.frequency);
      if (row.frequencyValue) {
        this.frequencyValue = row.frequencyValue
          .split(",")
          .map(Number)
          .filter(Boolean);
      }
    },
    filterDateRange(val) {
      if (val == "天") {
        this.frequencyValue = [];
      }
      this.dateRangeList = weekOrMonthRangeList(val);
    },
    handleRadio(val) {
      if (val == "手动") {
        this.frequency = "";
        this.frequencyTime = "";
      } else {
        this.frequency = "天";
        this.frequencyTime = "00:00";
      }
    },
    saveHandle() {
      this.dialogVisible = false;
      let params = {
        id: this.rowObj.id,
        updateType: this.updateType,
        frequency: this.frequency,
        frequencyValue: this.frequencyValue.join(","),
        frequencyTime: this.frequencyTime,
        returnUserLimitSetting: "",
      };
      editUpdateMet(params).then((res) => {
        this.$message.success("编辑成功");
        this.$emit("updatePageList");
      });
    },
  },
};
</script>

<style lang="scss" scoped>
::v-deep {
  .el-range-editor--medium.el-input__inner {
    height: 30px;
    width: 250px;
  }
  .el-range-editor--medium .el-range-input {
    font-size: 13px;
  }
  .el-input--medium .el-input__inner {
    height: 30px;
    line-height: 30px;
  }
  .el-input__inner {
    font-size: 13px;
  }

  .el-radio {
    margin-right: 10px;
  }
  .el-dialog {
    border-radius: 6px;
  }
  .el-dialog__header {
    border-bottom: 1px solid #e7e7e7;
  }
  .el-dialog__footer {
    margin-left: 0 !important;
    width: 100%;
    display: flex;
    justify-content: center;
  }
  .el-dialog__body {
    font-size: 13px;
    padding: 20px;
  }
}
.public-secondHead {
  margin: 15px 0;
}
.lixing {
  display: flex;
  margin: 20px 0;
  align-items: center;
  p {
    margin-right: 15px;
    font-size: 13px;
    color: #4d4d4d;
  }
}
</style>
