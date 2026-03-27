<template>
  <div class="container">
    <div v-if="condition.function == 'between'" style="display: flex">
      <el-input
        type="number"
        style="margin-left: 15px"
        v-model="condition.params[0]"
        placeholder="请输入内容"
        :style="computedStyle(condition.params[0])"
      ></el-input>
      <span
        style="
          margin: 0 15px;
          font-size: 13px;
          color: #606266;
          line-height: 30px;
        "
        >与</span
      >
      <el-input
        type="number"
        v-model="condition.params[1]"
        placeholder="请输入内容"
        :style="computedStyle(condition.params[1])"
      ></el-input>
      <div
        style="
          margin: 0 15px;
          font-size: 13px;
          color: #606266;
          line-height: 30px;
          width: 70px;
        "
      >
        之间
      </div>
    </div>
    <div
      v-if="condition.function == 'queal' || condition.function == 'notQueal'"
    >
      <el-input
        style="padding: 0 15px; width: 350px"
        v-model="condition.params[0]"
        placeholder="请输入内容"
        :style="computedStyle(condition.params[0])"
      ></el-input>
    </div>

    <!-- 时间条件  -->
    <div class="conditonItem" v-if="condition.function == 'absolute_between'">
      <!-- 绝对时间 -->
      <span class="tipSpan" style="margin-left: 0">在</span>
      <el-date-picker
        v-model="condition.params[0]"
        type="datetime"
        placeholder="选择日期时间"
        align="right"
        value-format="yyyy-MM-dd HH:mm:ss"
        style="line-height: 30px; width: 180px"
        :picker-options="pickerOptions"
        :style="computedStyle(condition.params[0])"
      >
      </el-date-picker>
      <span class="tipSpan">到</span>
      <el-date-picker
        value-format="yyyy-MM-dd HH:mm:ss"
        v-model="condition.params[1]"
        type="datetime"
        placeholder="选择日期时间"
        align="right"
        style="line-height: 30px; width: 180px"
        :picker-options="pickerOptions"
        :style="computedStyle(condition.params[1])"
      >
      </el-date-picker>
      <span class="tipSpan">之间</span>
    </div>
    <div class="conditonItem" v-if="condition.function == 'extract_between'">
      <span class="tipSpan" style="margin-left: 0">在</span>
      <el-input
        type="number"
        :min="1"
        style="width: 100px"
        v-model="condition.params[0]"
        placeholder=""
        @change="timeLimitFunc($event, condition, 0)"
        :style="computedStyle(condition.params[0])"
      ></el-input>
      <span class="tipSpan">:00到</span>
      <el-input
        type="number"
        :min="1"
        style="width: 100px"
        v-model="condition.params[1]"
        @change="timeLimitFunc($event, condition, 1)"
        :style="computedStyle(condition.params[1])"
      ></el-input>
      <span class="tipSpan">:59之间</span>
    </div>
    <div class="conditonItem" v-if="condition.function == 'relative_within'">
      <span class="tipSpan" style="margin-left: 0">在</span>

      <el-input
        type="number"
        :min="1"
        style="width: 100px"
        v-model="condition.params[0]"
        :style="computedStyle(condition.params[0])"
        placeholder=""
      ></el-input>

      <el-select
        v-model="condition.params[1]"
        :style="computedStyle(condition.params[1])"
        placeholder=""
        style="width: 100px; margin-left: 15px"
      >
        <el-option
          v-for="x in dateTimeList"
          :key="x.name"
          :label="x.displayName"
          :value="x.name"
        >
          <div>
            {{ x.displayName }}
          </div>
        </el-option>
      </el-select>
      <span class="tipSpan">之内</span>
    </div>
    <div class="conditonItem" v-if="condition.function == 'relative_between'">
      <span class="tipSpan" style="margin-left: 0">在过去</span>
      <el-input
        type="number"
        :min="1"
        style="width: 100px"
        v-model="condition.params[0]"
        :style="computedStyle(condition.params[0])"
        placeholder=""
      ></el-input>
      <span class="tipSpan">天到过去</span>
      <el-input
        type="number"
        :min="1"
        style="width: 100px"
        v-model="condition.params[1]"
        :style="computedStyle(condition.params[1])"
        placeholder=""
      ></el-input>
      <span class="tipSpan">天之内</span>
    </div>
    <div
      class="conditonItem"
      style="display: flex"
      v-if="condition.function == 'relative_event_time'"
    >
      <!-- 相对时间发生时间 -->
      <span class="tipSpan" style="margin-left: 0px">在</span>
      <el-select
        v-model="condition.params[0]"
        placeholder=""
        style="width: 100px"
        :style="computedStyle(condition.params[0])"
      >
        <el-option
          v-for="x in relativeTime"
          :key="x.name"
          :label="x.displayName"
          :value="x.name"
        >
          <div>
            {{ x.displayName }}
          </div>
        </el-option>
      </el-select>
      <div
        style="display: flex"
        v-if="
          condition.params[0] == 'afterDay' ||
          condition.params[0] == 'beforeDay'
        "
      >
        <el-input
          type="number"
          :min="1"
          style="width: 100px; margin-left: 15px"
          v-model="condition.params[1]"
          :style="computedStyle(condition.params[1])"
          placeholder=""
        ></el-input>
        <el-select
          v-model="condition.params[2]"
          :style="computedStyle(condition.params[2])"
          placeholder=""
          style="width: 100px; margin-left: 15px"
        >
          <el-option
            v-for="x in dateTimeList"
            :key="x.name"
            :label="x.displayName"
            :value="x.name"
          >
            <div>
              {{ x.displayName }}
            </div>
          </el-option>
        </el-select>
        <span class="tipSpan">之内</span>
      </div>
    </div>
  </div>
</template>

<script>
import { computedStyle } from "@/utils/index";
import {
  dayScope,
  relativeTime,
  dateTimeList,
} from "@/utils/modelOptions/custom";

export default {
  // props: ["condition"],
  props: {
    modelObject: {
      type: Object,
      default: {},
    },
    condition: {},
  },
  data() {
    return {
      dateTimeList: dateTimeList,
      dayScope: dayScope,
      relativeTime: relativeTime,
      pickerOptions: {
        shortcuts: [
          {
            text: "今天",
            onClick(picker) {
              picker.$emit("pick", new Date());
            },
          },
          {
            text: "昨天",
            onClick(picker) {
              const date = new Date();
              date.setTime(date.getTime() - 3600 * 1000 * 24);
              picker.$emit("pick", date);
            },
          },
          {
            text: "一周前",
            onClick(picker) {
              const date = new Date();
              date.setTime(date.getTime() - 3600 * 1000 * 24 * 7);
              picker.$emit("pick", date);
            },
          },
        ],
      },
    };
  },
  mounted() {
    // console.log(this.modelObject, "组件判等-执行了---");
  },
  methods: {
    computedStyle(value) {
      return computedStyle(value, this.modelObject);
    },

    timeLimitFunc(event, second_item, index) {
      if (event > 23) {
        this.$set(second_item.params, index, 23);
      }
    },
  },
};
</script>

<style lang="scss" scoped>
::v-deep {
  .el-input__inner::placeholder {
    font-size: 11px;
  }
}
.container {
  .border-error {
    border-color: red;
  }
  .conditonItem {
    min-width: 500px;
    line-height: 30px;
    font-size: 13px;
    color: gray;
    margin-left: 20px;
  }
  .tipSpan {
    margin: 0 15px;
    font-size: 13px;
    color: #606266;
    line-height: 30px;
  }
}
</style>
