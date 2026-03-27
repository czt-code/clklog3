<template>
  <div class="box-card">
    <div>
      <!-- 全局筛选 -->
      <el-row>
        <div
          v-if="
            modelObject.attribute.filters &&
            modelObject.attribute.filters.length > 1
          "
          style="
            color: gray;
            font-size: 13px;
            position: absolute;
            left: 0px;
            height: calc(100% - 15px);
            display: flex;
            top: 0px;
            flex-direction: column;
            justify-content: center;
            align-items: center;
            z-index: 666;
          "
        >
          <div class="btn_line"></div>
          <el-radio-group
            v-model="modelObject.attribute.relation"
            size="small"
            class="custom_btn"
          >
            <el-radio-button label="and" value="and">且</el-radio-button>
            <el-radio-button label="or" value="or">或</el-radio-button>
          </el-radio-group>
          <div class="btn_line"></div>
        </div>

        <div v-if="modelObject.attribute.filters.length > 0">
          <div
            style="position: relative"
            v-for="(secondP_item, secondP_index) in modelObject.attribute
              .filters"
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
                  height: calc(100% - 15px);
                "
              >
                {{ getLetterByIndex(secondP_index) }}
              </div>
              <div
                style="
                  color: gray;
                  font-size: 13px;
                  position: absolute;
                  left: 50px;
                  display: flex;
                  height: calc(100% - 15px);
                  top: 0px;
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
                  <el-radio-button label="and" value="and">且</el-radio-button>
                  <el-radio-button label="or" value="or">或</el-radio-button>
                </el-radio-group>
                <div class="btn_line" />
              </div>
            </div>
            <div
              v-for="(second_item, second_index) in secondP_item.conditions"
              :key="second_index"
              style="margin-left: 0px; display: flex; margin-bottom: 10px"
              :style="
                modelObject.attribute.filters.length == 1 &&
                modelObject.attribute.filters[0].conditions.length < 2
                  ? 'margin-left: 0px;'
                  : 'margin-left: 40px;'
              "
            >
              <div v-if="secondP_item.conditions.length > 1">
                <div
                  style="
                    display: flex;
                    padding-top: 0px;
                    align-items: flex-start;
                    margin-left: 45px;
                  "
                >
                  <!-- ***  二级组件 *** -->
                  <treeSelect
                    ref="treeSelect"
                    :cloleAppendBody="true"
                    :radioOptions="radioOptions"
                    :second_item="second_item"
                    :propertyList="propertyList"
                    :second_index="second_index"
                  ></treeSelect>
                  <!-- *** end *** -->

                  <el-select
                    v-model="second_item.function"
                    placeholder="请选择"
                    style="width: 100px; margin-left: 15px"
                    @change="handelJudge(second_item)"
                  >
                    <el-option
                      v-for="x in filterGlobalSelect(second_item)"
                      :key="x.name"
                      :label="x.displayName"
                      :value="x.name"
                    >
                      <div>
                        {{ x.displayName }}
                      </div>
                    </el-option>
                  </el-select>
                  <!-- <div v-if="filterIstrue(second_item.function, second_item)">
                    <el-select
                      style="
                        margin-left: 10px;
                        min-height: 30px;
                        min-width: 350px;
                      "
                      class="second_select"
                      v-model="second_item.params"
                      :style="computedStyle(second_item.params)"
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
                      </el-option>
                    </el-select>
                  </div> -->
                  <!-- <conditionOption v-if="second_item" :condition="second_item"></conditionOption> -->

                  <!-- 条件非空字段校验--start  -->
                  <div class="conditonItem">
                    <div v-if="filterIstrue(second_item.function, second_item)">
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
                    <div
                      v-if="second_item.function == 'between'"
                      style="display: flex"
                    >
                      <el-input
                        type="number"
                        style="margin-left: 15px"
                        v-model="second_item.params[0]"
                        placeholder="请输入内容-区间"
                        :style="computedStyle(second_item.params[0])"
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
                        v-model="second_item.params[1]"
                        placeholder="请输入内容"
                        :style="computedStyle(second_item.params[1])"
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
                      v-if="
                        second_item.function == 'queal' ||
                        second_item.function == 'notQueal'
                      "
                    >
                      <el-input
                        style="padding: 0 15px; width: 350px"
                        v-model="second_item.params[0]"
                        placeholder="请输入内容"
                        :style="computedStyle(second_item.params[0])"
                      ></el-input>
                    </div>

                    <!-- 时间条件  -->
                    <div
                      class="conditonItem"
                      v-if="second_item.function == 'absolute_between'"
                    >
                      <!-- 绝对时间 -->
                      <span class="tipSpan" style="margin-left: 0">在</span>
                      <el-date-picker
                        v-model="second_item.params[0]"
                        type="datetime"
                        placeholder="选择日期时间"
                        align="right"
                        value-format="yyyy-MM-dd HH:mm:ss"
                        style="line-height: 30px; width: 180px"
                        :picker-options="pickerOptions"
                        :style="computedStyle(second_item.params[0])"
                      >
                      </el-date-picker>
                      <span class="tipSpan">到</span>
                      <el-date-picker
                        value-format="yyyy-MM-dd HH:mm:ss"
                        v-model="second_item.params[1]"
                        type="datetime"
                        placeholder="选择日期时间"
                        align="right"
                        style="line-height: 30px; width: 180px"
                        :picker-options="pickerOptions"
                        :style="computedStyle(second_item.params[1])"
                      >
                      </el-date-picker>
                      <span class="tipSpan">之间</span>
                    </div>
                    <div
                      class="conditonItem"
                      v-if="second_item.function == 'extract_between'"
                    >
                      <span class="tipSpan" style="margin-left: 0">在</span>
                      <el-input
                        type="number"
                        :min="1"
                        style="width: 100px"
                        v-model="second_item.params[0]"
                        placeholder=""
                        @change="timeLimitFunc($event, second_item, 0)"
                        :style="computedStyle(second_item.params[0])"
                      ></el-input>
                      <span class="tipSpan">:00到</span>
                      <el-input
                        type="number"
                        :min="1"
                        style="width: 100px"
                        v-model="second_item.params[1]"
                        @change="timeLimitFunc($event, second_item, 1)"
                        :style="computedStyle(second_item.params[1])"
                      ></el-input>
                      <span class="tipSpan">:59之间</span>
                    </div>
                    <div
                      class="conditonItem"
                      v-if="second_item.function == 'relative_within'"
                    >
                      <span class="tipSpan" style="margin-left: 0">在</span>

                      <el-input
                        type="number"
                        :min="1"
                        style="width: 100px"
                        v-model="second_item.params[0]"
                        :style="computedStyle(second_item.params[0])"
                        placeholder=""
                      ></el-input>

                      <el-select
                        v-model="second_item.params[1]"
                        :style="computedStyle(second_item.params[1])"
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
                    <div
                      class="conditonItem"
                      v-if="second_item.function == 'relative_between'"
                    >
                      <span class="tipSpan" style="margin-left: 0">在过去</span>
                      <el-input
                        type="number"
                        :min="1"
                        style="width: 100px"
                        v-model="second_item.params[0]"
                        :style="computedStyle(second_item.params[0])"
                        placeholder=""
                      ></el-input>
                      <span class="tipSpan">天到过去</span>
                      <el-input
                        type="number"
                        :min="1"
                        style="width: 100px"
                        v-model="second_item.params[1]"
                        :style="computedStyle(second_item.params[1])"
                        placeholder=""
                      ></el-input>
                      <span class="tipSpan">天之内</span>
                    </div>
                    <div
                      class="conditonItem"
                      style="display: flex"
                      v-if="second_item.function == 'relative_event_time'"
                    >
                      <!-- 相对时间发生时间 -->
                      <span class="tipSpan" style="margin-left: 0px">在</span>
                      <el-select
                        v-model="second_item.params[0]"
                        placeholder=""
                        style="width: 100px"
                        :style="computedStyle(second_item.params[0])"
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
                          second_item.params[0] == 'afterDay' ||
                          second_item.params[0] == 'beforeDay'
                        "
                      >
                        <el-input
                          type="number"
                          :min="1"
                          style="width: 100px; margin-left: 15px"
                          v-model="second_item.params[1]"
                          :style="computedStyle(second_item.params[1])"
                          placeholder=""
                        ></el-input>
                        <el-select
                          v-model="second_item.params[2]"
                          :style="computedStyle(second_item.params[2])"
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
                  <!-- end -->

                  <i
                    class="el-icon-close delete_btn"
                    style="line-height: 30px"
                    @click="
                      threeDeleteEvent(
                        secondP_index,
                        second_index,
                        modelObject.attribute.filters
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
                        modelObject.attribute,
                        'gloab'
                      )
                    "
                    >添加过滤条件</i
                  >
                </div>
              </div>
              <div v-else>
                <div
                  style="
                    display: flex;
                    padding-top: 0px;
                    align-items: flex-start;
                  "
                >
                  <div class="letter_lower" style="margin-right: 7px">
                    {{ getLetterByIndex(secondP_index) }}
                  </div>

                  <!-- *** 一级-按钮选择事件 *** -->
                  <treeSelect
                    ref="treeSelect"
                    :radioOptions="radioOptions"
                    :second_item="second_item"
                    :propertyList="propertyList"
                    :second_index="second_index"
                    :cloleAppendBody="true"
                  ></treeSelect>
                  <!-- *** end *** -->
                  <!-- 判等条件 -->
                  <el-select
                    @change="handelJudge(second_item)"
                    v-model="second_item.function"
                    placeholder="请选择"
                    style="width: 100px; margin-left: 15px"
                  >
                    <el-option
                      v-for="x in filterGlobalSelect(second_item)"
                      :key="x.name"
                      :label="x.displayName"
                      :value="x.name"
                    >
                      <div>
                        {{ x.displayName }}
                      </div>
                    </el-option>
                  </el-select>
                  <!-- <div v-if="filterIstrue(second_item.function, second_item)">
                    <el-select
                      style="margin-left: 15px; min-width: 350px"
                      v-model="second_item.params"
                      multiple
                      filterable
                      allow-create
                      default-first-option
                      placeholder=""
                      :style="
                        computedStyle(second_item.params, modelObject.attribute)
                      "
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
                  </div> -->
                  <!-- 封装组件 -->
                  <!-- <conditionOption
                    v-if="second_item"
                    :condition="second_item"
                  ></conditionOption> -->

                  <!-- 条件非空字段校验--start  -->
                  <div class="conditonItem">
                    <div v-if="filterIstrue(second_item.function, second_item)">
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
                    <div
                      v-if="second_item.function == 'between'"
                      style="display: flex"
                    >
                      <el-input
                        type="number"
                        style="margin-left: 15px"
                        v-model="second_item.params[0]"
                        placeholder="请输入内容-区间"
                        :style="computedStyle(second_item.params[0])"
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
                        v-model="second_item.params[1]"
                        placeholder="请输入内容"
                        :style="computedStyle(second_item.params[1])"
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
                      v-if="
                        second_item.function == 'queal' ||
                        second_item.function == 'notQueal'
                      "
                    >
                      <el-input
                        style="padding: 0 15px; width: 350px"
                        v-model="second_item.params[0]"
                        placeholder="请输入内容"
                        :style="computedStyle(second_item.params[0])"
                      ></el-input>
                    </div>

                    <!-- 时间条件  -->
                    <div
                      class="conditonItem"
                      v-if="second_item.function == 'absolute_between'"
                    >
                      <!-- 绝对时间 -->
                      <span class="tipSpan" style="margin-left: 0">在</span>
                      <el-date-picker
                        v-model="second_item.params[0]"
                        type="datetime"
                        placeholder="选择日期时间"
                        align="right"
                        value-format="yyyy-MM-dd HH:mm:ss"
                        style="line-height: 30px; width: 180px"
                        :picker-options="pickerOptions"
                        :style="computedStyle(second_item.params[0])"
                      >
                      </el-date-picker>
                      <span class="tipSpan">到</span>
                      <el-date-picker
                        value-format="yyyy-MM-dd HH:mm:ss"
                        v-model="second_item.params[1]"
                        type="datetime"
                        placeholder="选择日期时间"
                        align="right"
                        style="line-height: 30px; width: 180px"
                        :picker-options="pickerOptions"
                        :style="computedStyle(second_item.params[1])"
                      >
                      </el-date-picker>
                      <span class="tipSpan">之间</span>
                    </div>
                    <div
                      class="conditonItem"
                      v-if="second_item.function == 'extract_between'"
                    >
                      <span class="tipSpan" style="margin-left: 0">在</span>
                      <el-input
                        type="number"
                        :min="1"
                        style="width: 100px"
                        v-model="second_item.params[0]"
                        placeholder=""
                        @change="timeLimitFunc($event, second_item, 0)"
                        :style="computedStyle(second_item.params[0])"
                      ></el-input>
                      <span class="tipSpan">:00到</span>
                      <el-input
                        type="number"
                        :min="1"
                        style="width: 100px"
                        v-model="second_item.params[1]"
                        @change="timeLimitFunc($event, second_item, 1)"
                        :style="computedStyle(second_item.params[1])"
                      ></el-input>
                      <span class="tipSpan">:59之间</span>
                    </div>
                    <div
                      class="conditonItem"
                      v-if="second_item.function == 'relative_within'"
                    >
                      <span class="tipSpan" style="margin-left: 0">在</span>

                      <el-input
                        type="number"
                        :min="1"
                        style="width: 100px"
                        v-model="second_item.params[0]"
                        :style="computedStyle(second_item.params[0])"
                        placeholder=""
                      ></el-input>

                      <el-select
                        v-model="second_item.params[1]"
                        :style="computedStyle(second_item.params[1])"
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
                    <div
                      class="conditonItem"
                      v-if="second_item.function == 'relative_between'"
                    >
                      <span class="tipSpan" style="margin-left: 0">在过去</span>
                      <el-input
                        type="number"
                        :min="1"
                        style="width: 100px"
                        v-model="second_item.params[0]"
                        :style="computedStyle(second_item.params[0])"
                        placeholder=""
                      ></el-input>
                      <span class="tipSpan">天到过去</span>
                      <el-input
                        type="number"
                        :min="1"
                        style="width: 100px"
                        v-model="second_item.params[1]"
                        :style="computedStyle(second_item.params[1])"
                        placeholder=""
                      ></el-input>
                      <span class="tipSpan">天之内</span>
                    </div>
                    <div
                      class="conditonItem"
                      style="display: flex"
                      v-if="second_item.function == 'relative_event_time'"
                    >
                      <!-- 相对时间发生时间 -->
                      <span class="tipSpan" style="margin-left: 0px">在</span>
                      <el-select
                        v-model="second_item.params[0]"
                        placeholder=""
                        style="width: 100px"
                        :style="computedStyle(second_item.params[0])"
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
                          second_item.params[0] == 'afterDay' ||
                          second_item.params[0] == 'beforeDay'
                        "
                      >
                        <el-input
                          type="number"
                          :min="1"
                          style="width: 100px; margin-left: 15px"
                          v-model="second_item.params[1]"
                          :style="computedStyle(second_item.params[1])"
                          placeholder=""
                        ></el-input>
                        <el-select
                          v-model="second_item.params[2]"
                          :style="computedStyle(second_item.params[2])"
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
                  <!-- end -->

                  <i
                    class="el-icon-close delete_btn"
                    style="margin-top: 0px"
                    @click="gloabDeleteEvent(secondP_index)"
                  ></i>
                </div>
                <div
                  style="display: flex"
                  v-if="modelObject.attribute.filters.length > 1"
                >
                  <i
                    class="el-icon-plus"
                    style="padding: 0px 0 0 13px"
                    @click="
                      secondLevelEvent(
                        secondP_index,
                        second_index,
                        modelObject.attribute,
                        'gloab'
                      )
                    "
                    >添加过滤条件</i
                  >
                </div>
              </div>
            </div>
          </div>
        </div>
        <!-- 初始为空 -->
        <div
          v-if="modelObject.attribute.filters.length == 0"
          class="circle"
          @click="gloabAddEvent()"
        ></div>
        <div style="display: flex" v-else>
          <div
            class="el-icon-plus"
            :style="
              modelObject.attribute.filters.length == 1 &&
              modelObject.attribute.filters[0].conditions.length < 2
                ? 'padding-left:0'
                : ' '
            "
            @click="gloabAddEvent()"
          >
            添加过滤条件
          </div>
        </div>
      </el-row>
    </div>
  </div>
</template>

<script>
import { computedStyle } from "@/utils/index";
import treeSelect from "@/views/ups/components/tree-select.vue";
import conditionOption from "./conditionOption";
import {
  attr_string,
  attr_number,
  attr_boolean,
  attr_dateTime,
  groupValueType,
} from "@/utils/modelOptions/custom";
import {
  dayScope,
  relativeTime,
  dateTimeList,
} from "@/utils/modelOptions/custom";
import { getOptionsByType } from "@/utils/propertyOptions";
export default {
  components: {
    conditionOption,
    treeSelect,
  },
  props: {
    fieldTypeList: {
      type: Array,
    },
    propertyList: {
      type: Object,
      default: {
        commonPropertySum: [], //共用事件属性
        userProperties: [], //共用用户属性
        userGroupList: [], //用户分群
      },
    },
    pointProtoList: {
      type: Array,
      default: [],
    },
    modelObject: {
      type: Object,
    },
  },
  computed: {
    projectName() {
      return this.$store.getters.projectName;
    },
    treeOptions() {
      return JSON.stringify(localStorage.getItem("propertyList"));
    },
  },
  data() {
    return {
      dateTimeList: dateTimeList,
      dayScope: dayScope,
      relativeTime: relativeTime,
      radioOptions: [
        // { label: "事件属性", value: "event_property" },
        { label: "用户属性", value: "user_property" },
        { label: "用户分群", value: "user_group" },
        { label: "用户标签", value: "user_tag" },
      ],
      oldProperty: "",
      proto_init_value: {
        dataType: "",
        displayName: "",
        name: "",
        propertyId: "",
      }, //用户属性初始值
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
    localStorage.removeItem("openVerificaStyle");
  },
  methods: {
    timeLimitFunc(event, second_item, index) {
      if (event > 23) {
        this.$set(second_item.params, index, 23);
      }
    },
    // 设置校验样式
    computedStyle(value) {
      // console.log(model, "model===");
      // if (model.filters) {
      //   let obc = copyObj(model.filters);
      //   // this.$set(model, "filters", obc);
      // }
      // console.log(this.modelObject,"modelObject");

      return computedStyle(value, this.modelObject);
      // console.log(value, "是否等于----");
      // if (Array.isArray(value)) {
      //   if (value.length == 0) {
      //     return {
      //       border: "1px solid red",
      //       borderRadius: "4px",
      //     };
      //   }
      // } else {
      //   if (!value) {
      //     return {
      //       border: "1px solid red",
      //       borderRadius: "4px",
      //     };
      //   }
      // }
    },
    //设置radio 属性
    repeatEvent(fieldTypeList) {
      return [
        {
          customName: "用户分群",
          eventName: "user_group",
        },
      ];
    },
    filterObjects(arr) {
      // 用一个 Set 来记录已经出现过的 eventName
      let seenEventNames = new Set();
      let filteredArr = [];
      arr.forEach((obj) => {
        if (!seenEventNames.has(obj.eventName)) {
          seenEventNames.add(obj.eventName);
          filteredArr.push(obj);
        }
      });
      return filteredArr;
    },

    gloabDeleteEvent(secondP_index) {
      this.modelObject.attribute.filters.splice(secondP_index, 1);
      if (this.modelObject.attribute.filters.length < 2) {
        delete this.modelObject.attribute.relation;
      }
    },
    getLetterByIndex(index) {
      if (index < 0 || index >= 26) {
        return String.fromCharCode(65 + (index % 26));
      }
      return String.fromCharCode(65 + index); // 65 是大写字母 A 的 ASCII 编码
    },
    handleVisibleChangeNew(event, secondP_item, second_index) {
      // 绑定选中的radio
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
    filterGlobalSelect(item) {
      let options = [];
      if (item.fieldType == "user_group") {
        options = groupValueType;
      } else {
        options = this.checkTypeArray(item);
      }
      return options;
    },
    checkTypeArray(item) {
      return  getOptionsByType(item.dataType);
    },
    handelJudge(second_item) {
      if (second_item.params[0]) {
        // this.$set(second_item.params, 0, null);
        this.$set(second_item, "params", []);
      }
      if (second_item.params[1]) {
        this.$set(second_item, "params", []);
      }
    },
    // 时间区间
    filterIstrue(item, second_item) {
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
    threeDeleteEvent(secondP_index, second_index, three_list) {
      three_list[secondP_index].conditions.splice(second_index, 1);
    },

    refreshDefault() {
      if (!this.proto_init_value.displayName) {
        this.proto_init_value = this.propertyList.userProperties[0];
      }
    },
    equalityEvent(secondP_index, second_index, three_list, model) {
      // 设置默认值
      let initEventName = "user_property";
      this.refreshDefault();
      three_list.filters.map((item, index) => {
        if (index == secondP_index) {
          let threeObj = {
            field: this.proto_init_value.name,
            dataType: this.proto_init_value.dataType, //类型
            fieldType: initEventName, //设置类型标识
            // fieldFlag: this.proto_init_value.name, //回显option
            function: this.strictMode(
              this.filterCommonType(this.proto_init_value.dataType),
              "name"
            ),
            params: [],
          };
          // console.log(threeObj, "threeObj-----");

          this.$set(item.conditions, item.conditions.length, threeObj);
        }
      });
    },
    // 增加默认值
    secondLevelEvent(secondP_index, second_index, second_list, model) {
      // 设置默认值
      let initEventName = "user_property";
      this.refreshDefault();
      let addObj = {
        field: this.proto_init_value.name,
        dataType: this.proto_init_value.dataType, //类型
        fieldType: initEventName, //设置类型标识
        // fieldFlag: this.proto_init_value.name, //回显option
        function: this.strictMode(
          this.filterCommonType(this.proto_init_value.dataType),
          "name"
        ),
        params: [],
      };
      second_list.filters.map((item, index) => {
        if (secondP_index == index) {
          this.$set(item, "relation", "and");
          item.conditions.push(addObj);
        }
      });
    },
    gloabAddEvent() {
      let initEventName = "user_property";

      if (
        this.propertyList.userProperties &&
        this.propertyList.userProperties.length > 0
      ) {
        this.proto_init_value = this.propertyList.userProperties[0];
      } else {
        this.proto_init_value = {
          dataType: "",
          displayName: "",
          name: "",
          propertyId: "",
        };
      }
      // 设置初始默认值
      this.modelObject.attribute.filters &&
        this.modelObject.attribute.filters.push({
          conditions: [
            {
              field: this.proto_init_value.name,
              // fieldFlag: this.proto_init_value.name, //回显option
              dataType: this.proto_init_value.dataType, //类型
              fieldType: initEventName, //设置选择类型
              function: this.strictMode(
                this.filterCommonType(this.proto_init_value.dataType),
                "name"
              ),
              params: [],
            },
          ],
        });
      if (this.modelObject.attribute.filters.length > 1) {
        this.$set(this.modelObject.attribute, "relation", "and");
      }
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
// 校验字段
.conditonItem {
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
    margin-top: 0 !important;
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
  margin: 15px 48px;
  // 指标间距
  .pointer_spacing {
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
}
</style>
