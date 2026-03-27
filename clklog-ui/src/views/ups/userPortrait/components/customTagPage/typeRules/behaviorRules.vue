<template>
  <div class="box-card">
    <div>
      <el-row>
        <div style="display: flex">
          <!-- 一级且或 -->
          <div
            class="andOrNot"
            v-show="modelObject.behavior.measures.length > 1"
          >
            <div class="btn_line"></div>
            <el-radio-group
              v-model="modelObject.behavior.relation"
              size="small"
              class="custom_btn"
            >
              <el-radio-button label="and" value="and">且</el-radio-button>
              <el-radio-button label="or" value="or">或</el-radio-button>
            </el-radio-group>
            <div class="btn_line"></div>
          </div>
          <div
            :style="
              modelObject.behavior.measures.length > 1
                ? 'margin-left: 40px'
                : ''
            "
          >
            <div
              v-for="(item, index) in modelObject.behavior.measures"
              :key="index"
            >
              <el-row
                style="
                  display: flex;
                  flex-direction: column;
                  margin-bottom: 5px;
                "
                class="child"
              >
                <!-- 一级条件样式 -->
                <div
                  class="pointer_spacing"
                  style="display: flex; align-items: center"
                >
                  <div class="eg_letters">
                    {{ getLetterByIndex(index) }}
                  </div>
                  <!-- 绝对时间/相对时间 --》选择 -->
                  <!-- {{ item.echoObj.timeScope }} -->
                  <div style="position: relative">
                    <el-cascader
                      v-if="showCascadwe"
                      :show-all-levels="true"
                      style="width: 250px; z-index: 100"
                      v-model="item.echoObj.timeScope"
                      :options="cascaderList"
                      @visible-change="handleVisible($event, item)"
                      @change="clickCascader($event, index, item)"
                      :active-item-change="true"
                      filterable
                    ></el-cascader>
                    <div style="position: absolute; top: 3px; height: 30px">
                      <el-date-picker
                        ref="datePickerShow"
                        v-model="item.echoObj.datePicker"
                        type="daterange"
                        range-separator="至"
                        start-placeholder="开始日期"
                        end-placeholder="结束日期"
                        value-format="yyyy-MM-dd"
                        :picker-options="pickerOptions"
                        @change="checkDateEvent($event, item)"
                        @blur="dateBlur($event, item)"
                      >
                      </el-date-picker>
                    </div>
                    <!-- popver 自定义逻辑 -->
                    <div style="position: absolute; top: 3px; height: 30px">
                      <el-popover
                        ref="customPover"
                        placement="bottom"
                        title="相对时间/时间范围"
                        width="300"
                        style="background: #fff !important"
                        trigger="click"
                        @hide="handleHide(item)"
                      >
                        <div
                          slot="reference"
                          style="height: 30px; width: 250px; background: #fff"
                        ></div>
                        <div>
                          <div class="pover_inner">请输入1-365范围内的整数</div>
                          <div
                            class="pover_inner"
                            style="display: flex; margin-top: 5px"
                          >
                            开始时间: 前
                            <el-input-number
                              class="customNum"
                              v-model="item.echoObj.startNum"
                              :min="1"
                              :max="365"
                              label="请输入天数"
                            ></el-input-number>
                          </div>
                          <div class="pover_inner" style="margin: 15px 0">
                            结束时间: 前
                            <el-input-number
                              class="customNum"
                              v-model="item.echoObj.endNum"
                              :min="1"
                              :max="365"
                              label="请输入天数"
                            ></el-input-number>
                          </div>
                          <div class="pover_inner">
                            <el-button
                              class="zc_btn_default"
                              @click="closePover(index)"
                              >取消</el-button
                            >
                            <el-button
                              class="zc_btn"
                              @click="closePover(index, true, item)"
                              >确定</el-button
                            >
                          </div>
                        </div>
                      </el-popover>
                    </div>
                  </div>
                  <div class="customSpace">做过</div>
                  <!-- end -->

                  <el-cascader
                    :key="generateRandomKey()"
                    v-model="item.eventName"
                    :options="pointProtoList"
                    :show-all-levels="false"
                    style="font-size: 13px"
                    :ref="'cascader_one' + index"
                    class="custom_cascader"
                    filterable
                    :props="{
                      value: 'name',
                      label: 'displayName',
                      children: 'events',
                      multiple: false,
                      emitPath: false,
                    }"
                    @change="fileterCascader(item, index, $event)"
                  ></el-cascader>
                  <div class="default_font customSpace">的</div>
                  <div style="position: relative">
                    <el-cascader
                      :append-to-body="false"
                      :key="generateRandomKey()"
                      v-model="item.casList"
                      :options="formateCascader(item.eventName)"
                      :props="{
                        value: 'name',
                        label: 'displayName',
                        children: 'events',
                        multiple: false,
                      }"
                      separator="的"
                      ref="setCascader"
                      style="font-size: 13px"
                      filterable
                      @change="filterDataType(item, index)"
                      class="cascader_border"
                    ></el-cascader>
                  </div>
                  <!-- 判断 -->
                  <el-select
                    style="width: 130px; margin-left: 15px"
                    v-model="item.function"
                    @change="item.params = []"
                  >
                    <el-option
                      v-for="sub in intervalList"
                      :key="sub.name"
                      :label="sub.displayName"
                      :value="sub.name"
                    >
                    </el-option>
                  </el-select>
                  <!-- 校验次数 / 条数 -->
                  <div
                    v-if="item.function == 'between'"
                    style="white-space: nowrap"
                  >
                    <el-input
                      type="number"
                      :min="1"
                      style="width: 100px; margin-left: 15px"
                      v-model="item.params[0]"
                      :style="computedStyle(item.params[0])"
                    ></el-input>
                    <span class="tipSpan">到</span>
                    <el-input
                      type="number"
                      :min="1"
                      style="width: 100px"
                      v-model="item.params[1]"
                      :style="computedStyle(item.params[1])"
                    ></el-input>
                  </div>
                  <el-input
                    v-else
                    type="number"
                    :min="1"
                    style="width: 125px; margin-left: 15px"
                    v-model="item.params[0]"
                    :style="computedStyle(item.params[0])"
                    placeholder=""
                  ></el-input>
                  <!-- 单位 -->
                  <div v-if="item.aggregator == 'general'" class="customSpace">
                    次
                  </div>
                  <div
                    v-if="item.aggregator == 'distribution'"
                    class="customSpace"
                  >
                    天
                  </div>

                  <!-- end -->

                  <i
                    class="el-icon-close delete_btn"
                    @click="modelObject.behavior.measures.splice(index, 1)"
                  ></i>
                </div>
                <div
                  v-if="item.filter.filters.length > 0"
                  style="
                    position: relative;
                    display: flex;
                    flex-direction: column;
                    justify-content: center;
                    height: 100%;
                  "
                >
                  <div
                    v-if="item.filter.filters.length > 1"
                    style="
                      color: gray;
                      font-size: 13px;
                      position: absolute;
                      left: 0px;
                      height: calc(100% - 15px);
                      display: flex;
                      top: 15px;
                      flex-direction: column;
                      justify-content: center;
                      align-items: center;
                      z-index: 666;
                    "
                  >
                    <div class="btn_line" />
                    <el-radio-group
                      v-model="item.filter.relation"
                      size="small"
                      class="custom_btn"
                    >
                      <el-radio-button label="and" value="and"
                        >且</el-radio-button
                      >
                      <el-radio-button label="or" value="or"
                        >或</el-radio-button
                      >
                    </el-radio-group>
                    <div class="btn_line" />
                  </div>

                  <div
                    style="position: relative"
                    v-for="(secondP_item, secondP_index) in item.filter.filters"
                    :key="secondP_index"
                  >
                    <div v-if="secondP_item.conditions.length > 1">
                      <div
                        class="letter_lower"
                        style="
                          position: absolute;
                          left: 40px;
                          display: flex;
                          align-items: center;
                          height: calc(100% + 15px);
                        "
                      >
                        {{ getLetterLowercase(secondP_index) }}
                      </div>
                      <div
                        style="
                          color: gray;
                          font-size: 10px;
                          position: absolute;
                          left: 50px;
                          display: flex;
                          height: calc(100% - 15px);
                          top: 15px;
                          flex-direction: column;
                          justify-content: center;
                          align-items: center;
                          z-index: 666;
                        "
                      >
                        <div class="btn_line" />
                        <el-radio-group
                          v-model="secondP_item.relation"
                          size="small"
                          class="custom_btn"
                        >
                          <el-radio-button label="and" value="and"
                            >且</el-radio-button
                          >
                          <el-radio-button label="or" value="or"
                            >或</el-radio-button
                          >
                        </el-radio-group>
                        <div class="btn_line" />
                      </div>
                    </div>
                    <div
                      class="pointer_spacing"
                      style="margin-left: 43px; position: relative"
                      v-for="(
                        second_item, second_index
                      ) in secondP_item.conditions"
                      :key="second_index"
                    >
                      <!-- 指标二级筛选事件 -->
                      <div v-if="secondP_item.conditions.length > 1">
                        <div
                          style="
                            display: flex;
                            padding-top: 10px;
                            align-items: flex-start;
                            margin-left: 45px;
                          "
                        >
                          <!-- *** 一级select *** -->

                          <treeSelect
                            ref="customTree"
                            :radioOptions="radioOptions"
                            :second_item="second_item"
                            :propertyList="propertyList"
                            :second_index="second_index"
                            :pointProtoList="pointProtoFilter(item.eventName)"
                            :cloleAppendBody="true"
                          ></treeSelect>
                          <!-- *** end *** -->
                          <el-select
                            v-model="second_item.function"
                            placeholder=""
                            @change="checkRelativeTime(second_item)"
                            style="width: 100px; margin-left: 15px"
                          >
                            <el-option
                              v-for="x in checkJudgmentType(
                                second_item.field,
                                second_item
                              )"
                              :key="x.name"
                              :label="x.displayName"
                              :value="x.name"
                            >
                              {{ x.displayName }}
                            </el-option>
                          </el-select>
                          <div v-if="filterIstrue(second_item.function)">
                            <el-select
                              style="
                                margin-left: 10px;
                                min-height: 30px;
                                min-width: 350px;
                              "
                              :class="'second_select' + second_index"
                              v-model="second_item.params"
                              multiple
                              filterable
                              allow-create
                              default-first-option
                              :style="computedStyle(second_item.params)"
                            >
                              <el-option
                                v-for="(x, x_index) in testArray(
                                  second_item.params
                                )"
                                :key="x_index"
                                :label="x"
                                :value="x"
                              >
                                <!-- <div >{{ x }} </div> -->
                              </el-option>
                            </el-select>
                          </div>

                          <!-- 封装组件 -->
                          <conditionOption
                            :condition="second_item"
                            :modelObject="modelObject"
                          ></conditionOption>

                          <i
                            class="el-icon-close delete_btn"
                            style="line-height: 30px"
                            @click="
                              threeDeleteEvent(
                                secondP_index,
                                second_index,
                                item.filter.filters
                              )
                            "
                          ></i>
                        </div>
                        <div
                          style="display: flex; margin-left: 45px"
                          v-if="
                            secondP_item.conditions.length == second_index + 1
                          "
                        >
                          <i
                            class="el-icon-plus"
                            style="padding: 0px 0 0 0"
                            @click="
                              equalityEvent(
                                secondP_index,
                                second_index,
                                item.filter
                              )
                            "
                            >添加过滤条件</i
                          >
                        </div>
                      </div>
                      <!-- 事件指标  一级筛选层条件 -->
                      <div v-else>
                        <div
                          style="
                            display: flex;
                            padding-top: 10px;
                            align-items: flex-start;
                          "
                        >
                          <div class="letter_lower" style="margin-right: 7px">
                            {{ getLetterLowercase(secondP_index) }}
                          </div>
                          <!-- *** 一级select *** -->
                          <treeSelect
                            ref="customTree"
                            :radioOptions="radioOptions"
                            :second_item="second_item"
                            :propertyList="propertyList"
                            :second_index="second_index"
                            :pointProtoList="pointProtoFilter(item.eventName)"
                            :cloleAppendBody="true"
                          ></treeSelect>
                          <!-- *** end *** -->
                          <el-select
                            v-model="second_item.function"
                            style="width: 140px; margin-left: 15px"
                            @change="checkRelativeTime(second_item)"
                          >
                            <el-option
                              v-for="x in checkJudgmentType(
                                second_item.field,
                                second_item
                              )"
                              :key="x.name"
                              :label="x.displayName"
                              :value="x.name"
                            >
                              <div @click="filterPiPei(second_item)">
                                {{ x.displayName }}
                              </div>
                            </el-option>
                          </el-select>

                          <!-- 区间 正则 匹配规则 -->
                          <conditionOption
                            :condition="second_item"
                            :modelObject="modelObject"
                          ></conditionOption>
                          <div v-if="filterIstrue(second_item.function)">
                            <el-select
                              style="margin-left: 15px; min-width: 350px"
                              v-model="second_item.params"
                              multiple
                              filterable
                              allow-create
                              default-first-option
                              :style="computedStyle(second_item.params)"
                            >
                              <el-option
                                v-for="x in second_item.params"
                                :key="x"
                                :label="typeof x === 'object' ? x.displayName || x.name || JSON.stringify(x) : x"
                                :value="x"
                              >
                                {{ typeof x === 'object' ? x.displayName || x.name || JSON.stringify(x) : x }}
                              </el-option>
                            </el-select>
                          </div>

                          <i
                            class="el-icon-close delete_btn"
                            @click="
                              deleteFirstCondition(
                                item.filter,
                                secondP_index,
                                1
                              )
                            "
                          ></i>
                        </div>
                        <div
                          style="display: flex"
                          v-if="item.filter.filters.length > 1"
                        >
                          <!-- 增加默认值 -->
                          <i
                            class="el-icon-plus"
                            style="padding: 0px 0 0 13px"
                            @click="
                              secondLevelEvent(
                                secondP_index,
                                second_index,
                                item.filter
                              )
                            "
                            >添加过滤条件</i
                          >
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
                <!-- 一级 增加默认值 -->
                <div
                  style="display: flex; margin-top: 5px; margin-bottom: 8px"
                  v-if="pointProtoList.length > 0"
                >
                  <i
                    class="el-icon-plus pointer_spacing"
                    @click="firstLevelEvent(item.filter, item.eventName)"
                    >添加过滤条件</i
                  >
                </div>
              </el-row>
            </div>
          </div>
        </div>
        <!-- 增加按钮 -->
        <div
          :style="
            modelObject.behavior.measures.length > 1 ? 'margin-left: 40px' : ''
          "
          class="circle add_icon pointer_spacing"
          @click="circleAddEvent()"
        ></div>
      </el-row>
    </div>
  </div>
</template>

<script>
import conditionOption from "./conditionOption";
import {
  noNumber,
  Number,
  attr_string,
  attr_number,
  attr_boolean,
  attr_dateTime,
  defaultUserType,
  intervalList,
  groupValueType,
} from "@/utils/modelOptions/custom";
import treeSelect from "@/views/ups/components/tree-select.vue";
import { computedStyle } from "@/utils/index";
import { getOptionsByType } from "@/utils/propertyOptions";
export default {
  components: {
    conditionOption,
    treeSelect,
  },
  props: {
    pointProtoList: {
      type: Array,
      default: [],
    },
    propertyList: {
      type: Object,
      default: {
        commonPropertySum: [], //共用事件属性
        userProperties: [], //共用用户属性
        userGroupList: [], //用户分群
      },
    },
    modelObject: {
      type: Object,
    },
    cascaderList: {
      type: Array,
      default: [],
    },
  },
  computed: {
    projectName() {
      return this.$store.getters.projectName;
    },
    intervalList() {
      return intervalList;
    },
    defaultUserType() {
      return defaultUserType;
    },
  },
  data() {
    return {
      radioOptions: [
        { label: "事件属性", value: "event_property" },
        { label: "用户属性", value: "user_property" },
        { label: "用户分群", value: "user_group" },
        { label: "用户标签", value: "user_tag" },
      ],
      showCascadwe: true,
      oldProperty: "",
      showFlagPage: true,
      commonParams: {},
      eventType: "",
      second_option: [],
      default_options: defaultUserType,
      pointerDefaultOne: defaultUserType[0].name,
      pointerDefaultMeasureName: "",
      default_prototype: "",
      initSelectObj: {
        dataType: "",
        displayName: "",
        name: "",
        propertyId: "",
      },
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
    };
  },
  mounted() {},
  methods: {
    computedStyle(value) {
      return computedStyle(value, this.modelObject);
    },
    circleAddEvent() {
      this.pointProtoList.map((item, index) => {
        item.displayName = item.groupName;
        item.name = item.groupName;
        item.events.map((sub, sub_index) => {
          if (sub_index == 0 && index == 0) {
            this.eventType = sub.name;
          }
        });
      });
      let object = {
        eventName: "",
        casList: [],
        aggregator: "",
        name: "",
        // 用于自定义回显数据存放
        echoObj: {
          lastRelativeTime: ["relative_time", "-1day"],
          // 步骤一
          timeScope: ["relative_time", "-1day"],
          lastAbsoluteTime: [],
          datePicker: [], //日期
          startNum: null,
          endNum: null,
        },
        function: "equal",
        params: [1],
        earlistTime: "-1day",
        latestTime: "now",
        filter: {
          relation: "and",
          filters: [],
        },
      };
      this.modelObject.behavior.measures.push(object);

      this.$nextTick(() => {
        let indexNum = this.modelObject.behavior.measures.length - 1;
        this.$set(
          this.modelObject.behavior.measures[indexNum],
          "eventName",
          this.eventType
        );
        this.$set(this.modelObject.behavior.measures[indexNum], "casList", [
          this.pointerDefaultOne,
        ]);
        this.$set(
          this.modelObject.behavior.measures[indexNum],
          "aggregator",
          this.pointerDefaultOne
        );
        // 设置name 名称拼接
        this.pointerDefaultMeasureName =
          this.pointProtoList[0].events[0].displayName +
          "的" +
          defaultUserType[0].displayName;
        this.modelObject.behavior.measures[indexNum].name =
          this.pointerDefaultMeasureName;
      });

      // end
    },

    datePickerOptions(item) {
      let obj = {
        label:
          "前" +
          item.echoObj.startNum +
          "天" +
          "到前" +
          item.echoObj.endNum +
          "天",
        // value: item.echoObj.startNum + "-" + item.echoObj.endNum,
        value:
          `${"-"}${item.echoObj.startNum}${"day"}` +
          "~" +
          `${"-"}${item.echoObj.endNum}${"day"}`,
        custom: true,
      };

      // 方式一 覆盖上次自定义数据
      // this.cascaderList[2].children = this.cascaderList[2].children.filter(
      //   (obj) => !obj.custom || obj.custom !== true
      // );
      // this.cascaderList[2].children.push(obj);
      // 方式二   去重
      this.cascaderList[1].children.push(obj);
      this.cascaderList[1].children = this.cascaderList[1].children.filter(
        (object, index, self) =>
          index === self.findIndex((t) => t.label === object.label)
      );

      // 进行赋值
      let newlevel = item.echoObj.timeScope;
      // newlevel[1] = item.echoObj.startNum + "-" + item.echoObj.endNum;
      // 步骤二
      newlevel[1] =
        `${"-"}${item.echoObj.startNum}${"day"}` +
        "~" +
        `${"-"}${item.echoObj.endNum}${"day"}`;
      this.$set(item.echoObj, "timeScope", newlevel);

      // 后端字段进行赋值 earlist和latest字段
      item.earlistTime = `${"-"}${item.echoObj.startNum}${"day"}`;
      item.latestTime = `${"-"}${item.echoObj.endNum}${"day"}`;

      //缓存相对时间非自定义上次数据
      item.echoObj.lastRelativeTime = newlevel;
    },
    // 日期事件
    checkDateEvent(val, item) {
      let obj = {
        label: val[0] + "~" + val[1],
        value: val[0] + "~" + val[1],
      };
      this.cascaderList[0].children.push(obj);
      this.cascaderList[0].children = this.cascaderList[0].children.filter(
        (object, index, self) =>
          index === self.findIndex((t) => t.label === object.label)
      );

      // 进行赋值
      let newlevel = item.echoObj.timeScope;
      newlevel[1] = val[0] + "~" + val[1];
      this.$set(item.echoObj, "timeScope", newlevel);

      // 后端字段进行赋值 earlist和latest字段
      // item.earlistTime = val[1];
      // item.latestTime = val[0];
      item.earlistTime = Math.floor(new Date(val[0]).getTime() / 1000);
      item.latestTime = Math.floor(new Date(val[1]).getTime() / 1000);
      //缓存绝对时间 非自定义上次数据
      item.echoObj.lastAbsoluteTime = newlevel;
    },
    //日历控件关闭后的操作
    dateBlur(val, item) {
      if (item.echoObj.lastAbsoluteTime.length > 0) {
        this.$set(item.echoObj, "timeScope", item.echoObj.lastAbsoluteTime);
      } else {
        this.$set(item.echoObj, "timeScope", item.echoObj.lastRelativeTime);
      }
    },
    isValidDateStr(str) {
      // 允许YYYY-M-D或YYYY-MM-DD，分隔符为-或/
      const reg = /^\d{4}[-/]\d{1,2}[-/]\d{1,2}$/;
      if (!reg.test(str)) return false;
      const d = new Date(str.replace(/-/g, '/')); // 兼容Safari
      return !isNaN(d.getTime());
    },
    clickCascader(val, index, item) {
      // 自定义事件
      if (val.length > 1) {
        if (val[1] == "custom") {
          // pover 自定义天数
          this.$refs.customPover[index].showPopper = true;
        } else if (val[1] == "time_scope") {
          // 自定义日期范围
          this.$refs.datePickerShow[index].focus();
        } else {
          let dateTime = this.splitDateRange(val[1]);
          if (dateTime) {
            if (
              dateTime[0] && dateTime[1] &&
              this.isValidDateStr(dateTime[0]) &&
              this.isValidDateStr(dateTime[1])
            ) {
              console.log("符合规则")
              // 转换为时间戳（秒）
              item.earlistTime = Math.floor(new Date(dateTime[0]).getTime() / 1000);
              item.latestTime = Math.floor(new Date(dateTime[1]).getTime() / 1000);
            }
          } else {
            // 直接选择联级相对时间段
            item.earlistTime = val[1];
            item.latestTime = "now";
          }
        }
      }
    },
    splitDateRange(dateRange) {
      if (dateRange.includes("~")) {
        return dateRange.split("~");
      }
      return null; // 如果没有 '~'，返回 null 或其他你想返回的值
    },
    closePover(index, isTrue, item) {
      // 相对时间自定义天数   新增类
      if (isTrue) {
        item.echoObj.lastAbsoluteTime = [];
        if (item.echoObj.startNum < item.echoObj.endNum) {
          return this.$message.error("开始时间必须早于结束时间");
        }
        this.datePickerOptions(item);
      }
      this.$refs.customPover[index].doClose();
    },
    handleHide(item, index) {
      if (item.echoObj.lastAbsoluteTime.length > 0) {
        this.$set(item.echoObj, "timeScope", item.echoObj.lastAbsoluteTime);
      } else {
        this.$set(item.echoObj, "timeScope", item.echoObj.lastRelativeTime);
      }
    },
    handleVisible(event, item) {},
    //临时增加区间判断参数
    clearVal2(item) {
      item.params = [];
    },
    testArray(val) {
      return val;
    },
    formateCascader(val) {
      let options = [];
      this.pointProtoList.map((a) => {
        a.events.map((b) => {
          if (b.name == val) {
            options = b.propertyList;
          }
        });
      });
      let mergedArray = [...this.default_options, ...options];
      mergedArray.map((item) => {
        if (item.dataType) {
          switch (item.dataType) {
            case "STRING":
              item.events = noNumber;
              break;
            case "NUMBER":
              item.events = Number;
              break;
            default:
              item.events = noNumber;
              break;
          }
        }
      });
      return mergedArray;
    },
    getLetterByIndex(index) {
      if (index < 0 || index >= 26) {
        return String.fromCharCode(65 + (index % 26));
      }
      return String.fromCharCode(65 + index); // 65 是大写字母 A 的 ASCII 编码
    },
    getLetterLowercase(index) {
      if (index < 0 || index >= 26) {
        return String.fromCharCode(97 + (index % 26));
      }
      return String.fromCharCode(97 + index);
    },
    generateRandomKey() {
      let randomNumber = "";
      randomNumber = this.$options.filters.createUniqueString();
      return randomNumber;
    },
    // 切换事件name
    fileterCascader(item, index, $event) {
      this.$nextTick(() => {
        let cascader_one =
          this.$refs["cascader_one" + index][0].getCheckedNodes();
        let labelOne = cascader_one[0].pathLabels || [];
        let nodesInfo = this.$refs["setCascader"][index].getCheckedNodes();
        let pathLabels = nodesInfo[0].pathLabels || [];
        if (pathLabels.length > 1) {
          // item.defaultMeasureName =
          //   labelOne[1] + "的" + pathLabels[0] + "的" + pathLabels[1];
          item.name = (
            labelOne[1] +
            "的" +
            pathLabels[0] +
            "的" +
            pathLabels[1]
          ).trim();
        } else {
          item.name = labelOne[1] + "的" + pathLabels[0];
        }

        // *** 切换cascader更改默认值 ***
        let options =
          this.pointProtoFilter(item.eventName).length > 0
            ? this.pointProtoFilter(item.eventName)[0]
            : [];
        let measures = item.filter.filters;
        measures.map((item) => {
          item.conditions.map((subItem) => {
            if (subItem.fieldType == "event_property") {
              subItem.field = options.name;
            }
          });
        });
        // 更新组件中的源数据-回显操作
        if (this.$refs.customTree) {
          this.$refs.customTree.map((item) => {
            item.refreshTreeList();
          });
        }
        // *** end ***
      });
    },
    filterDataType(item, index) {
      let cascader_one =
        this.$refs["cascader_one" + index][0].getCheckedNodes();
      let labelOne = cascader_one[0].pathLabels || [];

      let nodesInfo = this.$refs["setCascader"][index].getCheckedNodes();
      let pathLabels = nodesInfo[0].pathLabels || [];
      if (pathLabels.length > 1) {
        item.name = (
          labelOne[1] +
          "的" +
          pathLabels[0] +
          "的" +
          pathLabels[1]
        ).trim();
      } else {
        item.name = (labelOne[1] + "的" + pathLabels[0]).trim();
      }
      if (item.casList.length > 1) {
        this.$set(item, "aggregator", item.casList[1]);
        this.$set(item, "field", item.casList[0]);
        item.fieldType = "event_property";
      } else {
        this.$set(item, "aggregator", item.casList[0]);
        delete item.field;
        delete item.fieldType;
      }
    },
    // 指标新处理方案
    handleVisibleChange(event, secondP_item, second_index) {
      if (event) {
        this.oldProperty = secondP_item.conditions[second_index].fieldType;
      } else {
        this.$set(
          secondP_item.conditions[second_index],
          "fieldType",
          this.oldProperty
        );
      }
    },
    // 联级事件进行过滤出-事件属性
    pointProtoFilter(eventName) {
      let position = [];
      this.pointProtoList.map((a) => {
        a.events.map((b) => {
          if (b.name == eventName) {
            return (position = b.propertyList);
          }
        });
      });
      return position;
    },
    // select 数据过滤
    checkbtnPoint(fieldType, eventName) {
      let position = [];
      if (fieldType == "event_property") {
        this.pointProtoList.map((a) => {
          a.events.map((b) => {
            if (b.name == eventName) {
              return (position = b.propertyList);
            }
          });
        });
        if (fieldType == "event_property" && position.length > 0) {
          this.default_prototype = position[0];
        }
      } else if (fieldType == "user_group") {
        position = this.propertyList.userGroupList;
      } else {
        position = this.propertyList.userProperties;
      }
      return position;
    },
    // 相对时间发生时间
    checkRelativeTime(condition) {
      if (condition.function == "relative_event_time") {
        condition.params[0] = "afterDay";
        condition.params[2] = "day";
      }
    },
    // 切换
    checkJudgmentType(val, second_item) {
      let options = [];
      if (!val) return options;
      if (second_item.fieldType == "user_group") {
        options = groupValueType;
      } else {
        options = getOptionsByType(second_item.dataType);
      }
      return options;
    },
    filterJudgmentType(list, val) {
      let options = [];
      list.map((item) => {
        if (item.name == val) {
          options = getOptionsByType(item.dataType);
        }
      });
      return options;
    },
    filterPiPei(val) {
      val.params = [];
    },
    filterIstrue(item) {
      let flag = true;
      if (
        item == "isTrue" ||
        item == "isFalse" ||
        item == "isSet" ||
        item == "notSet" ||
        item == "isEmpty" ||
        item == "isNotEmpty" ||
        // 正则匹配
        item == "between" ||
        item == "queal" ||
        item == "notQueal" ||
        // 相对时间
        item == "absolute_between" ||
        item == "extract_between" ||
        item == "relative_within" ||
        item == "relative_between" ||
        item == "relative_event_time"
      ) {
        flag = false;
      }
      return flag;
    },
    deleteFirstCondition(filter, secondP_index, index) {
      filter.filters.splice(secondP_index, index);
      if (filter.filters.length < 2) {
        delete filter.relation;
      }
    },
    // 增加默认值  一级事件
    firstLevelEvent(secondLevel, eventName) {
      let dataType =
        this.checkbtnPoint("event_property", eventName)[0].dataType || "";
      // 没有初始值则设置初始值
      if (!secondLevel.relation) {
        this.$set(secondLevel, "relation", "and");
      }
      secondLevel.filters.push({
        conditions: [
          {
            field: this.strictMode(
              this.checkbtnPoint("event_property", eventName),
              "name"
            ),
            dataType: dataType,
            function: this.strictMode(
              this.filterCommonType(this.default_prototype.dataType),
              "name"
            ),
            fieldType: "event_property",
            params: [],
          },
        ],
      });
    },
    // 编辑时默认值未显示的重新调用方法
    refreshDefault() {
      if (!this.default_prototype) {
        let eventName = this.modelObject.behavior.measures[0].eventName;
        let position = [];
        this.pointProtoList.map((a) => {
          a.events.map((b) => {
            if (b.name == eventName) {
              return (position = b.propertyList);
            }
          });
        });
        if (position.length > 0) {
          this.default_prototype = position[0];
        }
      }
    },
    // 增加默认值  二级事件
    secondLevelEvent(secondP_index, second_index, second_list, model) {
      let field = "",
        dataType = "";
      this.refreshDefault();
      if (model == "gloab") {
        field = this.initSelectObj.name;
        dataType = this.initSelectObj.dataType;
      } else {
        field = this.default_prototype.name || "";
        dataType = this.default_prototype.dataType || "";
      }
      let addObj = {
        field: field,
        dataType: dataType,
        function: this.strictMode(this.filterCommonType(dataType), "name"),
        fieldType: "event_property",
        params: [],
      };
      // second_list.measures.map((item, index) => {
      second_list.filters.map((item, index) => {
        if (secondP_index == index) {
          this.$set(item, "relation", "and");
          item.conditions.push(addObj);
          this.$set(item.conditions, "params", []);
        }
      });
    },
    // 平级事件
    equalityEvent(secondP_index, second_index, three_list, model) {
      let field = "",
        dataType = "";
      this.refreshDefault();
      if (model == "gloab") {
        field = this.initSelectObj.name;
        dataType = this.initSelectObj.dataType;
      } else {
        field = this.default_prototype.name || "";
        dataType = this.default_prototype.dataType || "";
      }
      three_list.filters.map((item, index) => {
        if (index == secondP_index) {
          let threeObj = {
            field: field,
            // fieldFlag: field,
            dataType: dataType,
            function: this.strictMode(this.filterCommonType(dataType), "name"),
            fieldType: "event_property",
            params: [],
          };
          this.$set(item.conditions, item.conditions.length, threeObj);
        }
      });
    },
    getClasses(second_index) {
      return `${second_index}addselect`;
    },
    threeDeleteEvent(secondP_index, second_index, three_list) {
      three_list[secondP_index].conditions.splice(second_index, 1);
    },

    // 严格检验字段模式
    strictMode(val, label) {
      if (val && val.length > 0) {
        return val[0][label];
      } else {
        return "";
      }
    },
    filterCommonType(type) {
      if (!type) return "";
      let options = [];
      options = getOptionsByType(type);
      return options;
    },

    // 指标属性操作事件
    checkpointProtoFrom(item, type, secondP_item, second_index) {
      let dataType = item.dataType || "";
      this.$set(secondP_item.conditions[second_index], "fieldType", type);
      this.$set(secondP_item.conditions[second_index], "dataType", dataType);
      if (secondP_item.conditions[second_index].fieldType == "user_group") {
        this.$set(secondP_item.conditions[second_index], "function", true);
      } else {
        this.$set(
          secondP_item.conditions[second_index],
          "function",
          this.strictMode(this.filterCommonType(dataType), "name")
        );
      }

      // 保存change时的位置
      this.oldProperty = type;
    },
  },
};
</script>
<style lang="scss">
.customSpace {
  font-size: 13px;
  color: #514f4f !important;
  padding: 0 10px;
  white-space: nowrap;
}
.headTitle {
  width: 80px;
  line-height: 30px;
}
// 匹配不到样式隐藏
.el-select-dropdown__empty {
  display: none !important;
}
</style>
<style lang="scss" scoped>
// 且或
.andOrNot {
  // min-height: 200px;
  color: gray;
  font-size: 13px;
  position: absolute;
  left: 0px;
  height: calc(100% - 0px);
  display: flex;
  top: 0px;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  .btn_line {
    width: 1px;
    height: 100%;
    border-right: 1px solid rgb(218, 217, 217);
  }
}
p {
  white-space: nowrap;
  padding: 0;
  margin: 0;
}
//pover
.pover_inner {
  display: flex;
  font-size: 14px;
  line-height: 35px;
  background: #fff;
}
.titleHead {
  color: #6d6e70;
  font-size: 13px;
}
::v-deep {
  // 天数el-input-number 自定义
  .el-input-number--medium {
    width: 160px !important;
  }
  .customNum {
    margin-left: 5px;
    .el-input--medium .el-input__inner {
      height: 36px;
    }
  }
  .el-button--medium {
    height: 30px;
  }
  //日期
  .el-range-editor--medium.el-input__inner {
    height: 30px;
    width: 250px;
  }
  .el-popover {
    background: #fff;
  }

  // end
  .el-loading-spinner .circular {
    height: 38px !important;
  }
  .el-input__inner::placeholder {
    font-size: 11px;
  }
  .el-input-number.is-controls-right[class*="medium"] [class*="increase"],
  .el-input-number.is-controls-right[class*="medium"] [class*="decrease"] {
    line-height: 12px;
    margin-top: 3px;
  }
  .custom_btn .el-radio-button__orig-radio:checked + .el-radio-button__inner {
    font-size: 10px;
  }
  .custom_btn .el-radio-button:last-child .el-radio-button__inner {
    font-size: 10px;
  }
  .el-radio-button:first-child .el-radio-button__inner {
    font-size: 10px;
  }
  .el-radio-button--medium .el-radio-button__inner {
    font-size: 10px !important;
  }
  .el-select .el-input .el-select__caret {
    line-height: 30px;
  }
  .el-select-dropdown__list {
    padding: 0 0 6px;
  }
  .el-radio-group {
    margin: 0 5px;
  }
  .el-radio-button__inner {
    border-left: 1px solid #dcdfe6;
    border-radius: 4px;
  }
  .el-radio-button:last-child .el-radio-button__inner {
    border-radius: 4px;
  }
  .el-radio-button:first-child .el-radio-button__inner {
    border-radius: 4px;
  }
  .el-radio-button {
    height: 20px;
    font-size: 12px;
  }
  .el-radio-button--medium .el-radio-button__inner {
    padding: 6px;
    font-size: 13px;
  }
  .el-input--medium .el-input__inner {
    height: 30px;
    line-height: 30px;
    font-size: 12px;
  }
  .el-cascader .el-input .el-input__inner {
    font-size: 12px;
  }
  // }
  .custom_btn {
    padding: 1px 0;
    box-sizing: border-box;
    display: flex;
    flex-direction: column;
    .el-radio-button:first-child .el-radio-button__inner {
      border-radius: 4px 4px 0 0;
    }
    .el-radio-button:last-child .el-radio-button__inner {
      border-radius: 0 0 4px 4px;
    }
    .el-radio-button--small .el-radio-button__inner {
      padding: 5px;
    }
    .el-radio-button__orig-radio:checked + .el-radio-button__inner {
      color: #ffffff;
      background-color: #619ff3;
      border-color: #619ff3;
      -webkit-box-shadow: -1px 0 0 0 #619ff3;
      box-shadow: -1px 0 0 0 #619ff3;
    }
  }
}
.letter_lower {
  font-size: 14px;
  line-height: 30px;
}
.btn_line {
  width: 1px;
  height: 100%;
  border-right: 1px solid rgb(218, 217, 217);
}
.empty-text {
  display: flex;
  text-align: center;
  color: #909399;
  padding: 10px 0;
  margin-bottom: 10px;
}
.select_empty {
  text-align: center;
  margin-bottom: 10px;
  font-size: 12px;
  color: #909399;
}
.box-card {
  // 指标间距
  margin: 15px 48px;
  .el-icon-plus {
    color: #2c7be5;
    font-size: 13px;
    margin-top: 3px;
    padding-left: 37px;
    box-sizing: border-box;
    cursor: pointer;
  }
  .eg_letters {
    color: rgb(101, 100, 100);
    width: 30px;
    height: 30px;
    font-size: 14px;
    display: flex;
    justify-content: center;
    align-items: center;
    font-weight: 400;
    margin-right: 10px;
  }
  .default_font {
    color: #fff;
    font-size: 14px;
  }
  .el-icon-close:hover {
    color: #2c7be5;
  }
  .add_icon {
    cursor: pointer;
    font-size: 30px;
    font-weight: 400;
    // margin-top: 15px;
    color: rgb(225, 225, 225);
  }
  .delete_btn {
    cursor: pointer;
    font-size: 16px;
    margin: 0 8px;
    line-height: 30px;
    color: rgb(188, 188, 188);
  }
  .circle {
    width: 25px;
    height: 25px;
    border-radius: 50%;
    background-color: #fff;
    display: flex;
    justify-content: center;
    align-items: center;
    font-size: 20px;
    font-weight: 400;
    border: 1px solid #2c7be5;
    color: #2c7be5;
    cursor: pointer;
  }

  .circle::after {
    content: "+";
  }
  .tipSpan {
    margin: 0 15px;
    font-size: 13px;
    color: #606266;
    line-height: 30px;
  }
}
</style>
