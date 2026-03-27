<template>
  <div class="box-card">
    <div>
      <el-row>
        <template v-for="(item, index) in modelObject.measures">
          <el-row
            style="display: flex; flex-direction: column; margin-bottom: 5px"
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
              <div class="default_font" style="margin: 0 5px; color: gray">
                的
              </div>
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
              <i
                v-show="modelObject.measures.length > 1"
                class="el-icon-close delete_btn"
                @click="modelObject.measures.splice(index, 1)"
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
                  <el-radio-button label="and" value="and">且</el-radio-button>
                  <el-radio-button label="or" value="or">或</el-radio-button>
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
                  v-for="(second_item, second_index) in secondP_item.conditions"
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
                      <el-select
                        class="custom_select"
                        :class="getClasses(second_index)"
                        filterable
                        v-model="second_item.field"
                        @visible-change="
                          handleVisibleChange(
                            $event,
                            secondP_item,
                            second_index
                          )
                        "
                        :no-data-text="''"
                        style="
                          min-width: 100px;
                          height: 32px;
                          margin-right: 15px;
                          position: relative;
                        "
                        placeholder=""
                      >
                        <div style="height: 40px; width: 100%">
                          <el-radio-group
                            v-model="second_item.fieldType"
                            class="custom_tabs setRadio"
                            style="
                              position: absolute;
                              width: calc(100% - 15px);
                              background-color: #fff;
                              top: 0;
                              z-index: 600;
                            "
                          >
                            <el-radio-button
                              label="event_property"
                              style="margin: 6px 10px 15px 10px"
                              >事件属性</el-radio-button
                            >
                            <el-radio-button label="user_property"
                              >用户属性</el-radio-button
                            >
                          </el-radio-group>
                        </div>
                        <el-option
                          style="min-width: 250px"
                          v-for="x in checkbtnPoint(
                            second_item.fieldType,
                            item.eventName
                          )"
                          :key="x.name"
                          :label="x.displayName"
                          :value="x.name"
                        >
                          <div
                            @click="
                              checkpointProtoFrom(
                                x,
                                second_item.fieldType,
                                secondP_item,
                                second_index
                              )
                            "
                          >
                            {{ x.displayName }}
                          </div>
                        </el-option>
                        <template v-slot:empty>
                          <div
                            v-if="
                              checkbtnPoint(
                                second_item.fieldType,
                                item.eventName
                              ).length == 0
                            "
                          >
                            <div class="empty-text" style="min-width: 250px">
                              <el-radio-group
                                v-model="second_item.fieldType"
                                class="custom_tabs"
                                style="display: flex"
                              >
                                <el-radio-button
                                  label="event_property"
                                  style="margin: 0 10px 0 10px"
                                  >事件属性1</el-radio-button
                                >
                                <el-radio-button label="user_property"
                                  >用户属性1</el-radio-button
                                >
                              </el-radio-group>
                            </div>
                            <div class="select_empty">暂无数据</div>
                          </div>
                        </template>
                      </el-select>
                      <el-select
                        v-model="second_item.function"
                        placeholder=""
                        @change="checkRelativeTime(second_item)"
                        style="width: 100px"
                      >
                        <el-option
                          v-for="x in checkJudgmentType(second_item.field)"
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
                          placeholder=""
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
                      <condition-option
                        :condition="second_item"
                      ></condition-option>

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
                      v-if="secondP_item.conditions.length == second_index + 1"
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
                      <el-select
                        class="custom_select"
                        filterable
                        v-model="second_item.field"
                        @visible-change="
                          handleVisibleChange(
                            $event,
                            secondP_item,
                            second_index
                          )
                        "
                        :no-data-text="''"
                        style="
                          min-width: 100px;
                          height: 32px;
                          margin-right: 15px;
                          position: relative;
                        "
                        placeholder=""
                      >
                        <div style="height: 40px; width: 100%">
                          <el-radio-group
                            v-model="second_item.fieldType"
                            class="custom_tabs"
                            style="
                              position: absolute;
                              width: calc(100% - 15px);
                              background-color: #fff;
                              top: 0;
                              z-index: 600;
                            "
                          >
                            <el-radio-button
                              label="event_property"
                              style="margin: 6px 10px 15px 10px"
                              >事件属性</el-radio-button
                            >
                            <el-radio-button label="user_property"
                              >用户属性</el-radio-button
                            >
                          </el-radio-group>
                        </div>
                        <!-- bug属性 -->
                        <el-option
                          style="min-width: 250px"
                          v-for="x in checkbtnPoint(
                            second_item.fieldType,
                            item.eventName
                          )"
                          :key="x.propertyId"
                          :label="x.displayName"
                          :value="x.name"
                        >
                          <div
                            @click="
                              checkpointProtoFrom(
                                x,
                                second_item.fieldType,
                                secondP_item,
                                second_index
                              )
                            "
                          >
                            {{ x.displayName }}
                          </div>
                        </el-option>
                        <template v-slot:empty>
                          <div
                            v-if="
                              checkbtnPoint(
                                second_item.fieldType,
                                item.eventName
                              ).length == 0
                            "
                          >
                            <div class="empty-text" style="min-width: 250px">
                              <el-radio-group
                                v-model="second_item.fieldType"
                                class="custom_tabs"
                                style="display: flex"
                              >
                                <el-radio-button
                                  label="event_property"
                                  style="margin: 0 10px 0 10px"
                                  >事件属性</el-radio-button
                                >
                                <el-radio-button
                                  label="user_property"
                                  style="margin: 0 10px 0 10px"
                                  >用户属性</el-radio-button
                                >
                              </el-radio-group>
                            </div>
                            <div class="select_empty">暂无数据</div>
                          </div>
                        </template>
                      </el-select>

                      <el-select
                        v-model="second_item.function"
                        placeholder=""
                        style="width: 140px"
                        @change="checkRelativeTime(second_item)"
                      >
                        <el-option
                          v-for="x in checkJudgmentType(second_item.field)"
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
                      <condition-option
                        :condition="second_item"
                      ></condition-option>
                      <div v-if="filterIstrue(second_item.function)">
                        <el-select
                          style="margin-left: 15px; min-width: 350px"
                          v-model="second_item.params"
                          multiple
                          filterable
                          allow-create
                          default-first-option
                          placeholder=""
                        >
                          <el-option
                            v-for="x in second_item.params"
                            :key="x"
                            :label="x"
                            :value="x"
                          >
                            {{ x }}
                          </el-option>
                        </el-select>
                      </div>

                      <i
                        class="el-icon-close delete_btn"
                        @click="
                          deleteFirstCondition(item.filter, secondP_index, 1)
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
        </template>
        <div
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
  defaultType,
} from "@/utils/modelOptions/custom";
import { getOptionsByType } from "@/utils/propertyOptions";
export default {
  components: {
    conditionOption,
  },
  props: {
    pointProtoList: {
      type: Array,
      default: [],
    },
    pointTypeList: {
      type: Object,
      default: { userProtoList: [], eventProtoList: [] },
    },
    modelObject: {
      type: Object,
      default: {
        byFields: [],
        filter: { filters: [] },
        measures: [
          {
            eventName: "",
            casList: ["general"],
            defaultMeasureName: "",
            name: "",
            type: "",
            filter: { relation: "and", filters: [] },
            aggregator: "",
          },
        ],
        startDate: "2024-06-17",
        endDate: "2024-06-17",
        dataType: "day",
        projectName: "hqq",
        timeFlag: "day",
      },
    },
  },
  computed: {
    projectName() {
      return this.$store.getters.projectName;
    },
  },
  data() {
    return {
      scrollPosition: 0,
      startLoading: false,
      oldProject: "",
      oldProperty: "",
      showFlagPage: true,
      prototype_option: [], //维度
      global_option: [], //全局
      commonParams: {},
      tabs: ["事件属性", "用户属性"],
      proto_dataTyle: "",
      activeName: "event_property",
      // eventProtoList: [], //指标事件属性
      // userProtoList: [], //指标用户属性
      eventType: "",
      second_option: [],
      default_options: defaultType,
      pointerDefaultOne: defaultType[0].name,
      pointerDefaultMeasureName: "",
      // pointProtoList: [], //事件指标名称
      filterBarParams: {},
      default_prototype: "",
      commonPropertySum: [], //共用事件属性
      userProperties: [], //共用用户属性
      initSelectObj: {
        dataType: "",
        displayName: "",
        name: "",
        propertyId: "",
      },
      initSumApi: 1,
      bookmarkInitObj: {},
    };
  },
  mounted() {},
  methods: {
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
          item.defaultMeasureName =
            labelOne[1] + "的" + pathLabels[0] + "的" + pathLabels[1];
          item.name = (
            labelOne[1] +
            "的" +
            pathLabels[0] +
            "的" +
            pathLabels[1]
          ).trim();
        } else {
          item.defaultMeasureName = labelOne[1] + "的" + pathLabels[0];
          item.name = labelOne[1] + "的" + pathLabels[0];
        }
      });
    },
    filterDataType(item, index) {
      let cascader_one =
        this.$refs["cascader_one" + index][0].getCheckedNodes();
      let labelOne = cascader_one[0].pathLabels || [];

      let nodesInfo = this.$refs["setCascader"][index].getCheckedNodes();
      let pathLabels = nodesInfo[0].pathLabels || [];
      if (pathLabels.length > 1) {
        item.defaultMeasureName =
          labelOne[1] + "的" + pathLabels[0] + "的" + pathLabels[1];
        item.name = (
          labelOne[1] +
          "的" +
          pathLabels[0] +
          "的" +
          pathLabels[1]
        ).trim();
      } else {
        item.defaultMeasureName = labelOne[1] + "的" + pathLabels[0];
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
      } else {
        // position = this.userProtoList;
        position = this.pointTypeList.userProtoList;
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
    checkJudgmentType(val) {
      let options = [];
      if (!val) return options;
      this.pointTypeList.eventProtoList.map((item) => {
        if (item.name == val) {
          options = getOptionsByType(item.dataType);
        }
      });
      // 用户数据筛选
      if (options.length == 0) {
        options = this.filterJudgmentType(
          this.pointTypeList.userProtoList,
          val
        );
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
    checkTypeArray(item) {
      return getOptionsByType(item.dataType);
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
    // 增加默认值  二级事件
    secondLevelEvent(secondP_index, second_index, second_list, model) {
      let field = "",
        dataType = "";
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

    circleAddEvent() {
      // 设置初始值
      this.pointProtoList.map((item, index) => {
        item.displayName = item.groupName;
        item.name = item.groupName;
        item.events.map((sub, sub_index) => {
          if (sub_index == 0 && index == 0) {
            this.eventType = sub.name;
          }
        });
      });
      this.pointerDefaultMeasureName =
        this.pointProtoList[0].events[0].displayName +
        "的" +
        defaultType[0].displayName;
      // 设置默认初始值;
      if (this.modelObject.measures.length < 2) {
        if (
          !this.modelObject.measures[0].eventName &&
          this.pointProtoList.length > 0 &&
          this.pointProtoList[0].events[0].name
        ) {
          this.modelObject.measures[0].eventName =
            this.pointProtoList[0].events[0].name;
          if (this.modelObject.measures[0].casList.length < 1) {
            this.modelObject.measures[0].aggregator = this.pointerDefaultOne;
            this.modelObject.measures[0].casList = [this.pointerDefaultOne];
          }
          this.pointerDefaultMeasureName =
            this.pointProtoList[0].events[0].displayName +
            "的" +
            defaultType[0].displayName;
          this.modelObject.measures[0].name = this.pointerDefaultMeasureName;
          this.modelObject.measures[0].defaultMeasureName =
            this.pointerDefaultMeasureName;
        }
      }
      // end

      this.modelObject.measures.push({
        eventName: this.eventType,
        casList: [this.pointerDefaultOne],
        aggregator: this.pointerDefaultOne,
        defaultMeasureName: this.pointerDefaultMeasureName,
        name: this.pointerDefaultMeasureName,
        id: "",
        type: "normal",
        filter: {
          relation: "and",
          filters: [],
        },
      });
    },
    // 指标属性操作事件
    checkpointProtoFrom(item, type, secondP_item, second_index) {
      let dataType = item.dataType || "";
      this.$set(secondP_item.conditions[second_index], "fieldType", type);
      this.$set(secondP_item.conditions[second_index], "dataType", dataType);
      this.$set(
        secondP_item.conditions[second_index],
        "function",
        this.strictMode(this.filterCommonType(dataType), "name")
      );
      // 保存change时的位置
      this.oldProperty = type;
    },
  },
};
</script>
<style lang="scss">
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
p {
  white-space: nowrap;
  padding: 0;
  margin: 0;
}
.titleHead {
  color: #6d6e70;
  font-size: 13px;
}
::v-deep {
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
  .pointer_spacing {
    // margin-left: 80px;
  }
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
    margin-top: 15px;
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
    width: 30px;
    height: 30px;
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
}
</style>
