<template>
  <div class="container">
    <div class="rules-group-container tree box" v-show="showFlagPage">
      <div class="box-card" style="margin-top: 10px">
        <div style="padding: 10px; position: relative">
          <el-row>
            <div
              class="titleHead"
              style="position: absolute; top: 10px; z-index: 100"
            >
              事件指标：
            </div>
            <template>
              <div
                v-for="(item, index) in modelObject.measures"
                :key="'condition' + index"
              >
                <div
                  class="childRows"
                  style="
                    display: flex;
                    flex-direction: column;
                    margin-bottom: 5px;
                    position: relative;
                  "
                >
                  <!-- 一级条件样式 -->
                  <div
                    style="
                      margin-left: 58px;
                      display: flex;
                      align-items: center;
                    "
                  >
                    <div class="eg_letters" style="margin-right: 0">
                      {{ getLetterByIndex(index) }}
                    </div>
                    <el-input
                      ref="testInput"
                      :autofocus="true"
                      style="width: 200px"
                      class="custom_input"
                      v-if="item.editNameFlag"
                      v-model="item.name"
                      @blur="editCancle(item)"
                    >
                    </el-input>
                    <div
                      v-show="!item.editNameFlag"
                      class="custom_name"
                      style="
                        color: #656464;
                        font-size: 14px;
                        min-width: 100px;
                        max-width: 400px;
                        overflow: hidden;
                        text-overflow: ellipsis;
                        white-space: nowrap;
                        padding-right: 18px;
                        position: relative;
                      "
                    >
                      {{ item.name }}
                    </div>
                    <i
                      v-show="!item.editNameFlag"
                      class="el-icon-edit"
                      @click="editCustomName(item, index)"
                      style="
                        color: #2c7be5;
                        cursor: pointer;
                        position: relative;
                        left: 0;
                      "
                    ></i>
                  </div>

                  <div
                    class="pointer_spacing"
                    style="display: flex; align-items: center"
                  >
                    <!-- <div class="eg_letters">
                    {{ getLetterByIndex(index) }}
                  </div> -->
                    <el-cascader
                      :key="generateRandomKey()"
                      v-model="item.eventName"
                      :options="protoList"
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
                    <div
                      class="default_font"
                      style="margin: 0 5px; color: gray"
                    >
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
                        :ref="'setCascader' + index"
                        style="font-size: 13px"
                        filterable
                        @change="filterDataType(item, index, $event)"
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
                        left: 73px;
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
                        @change="changeRadio()"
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
                      v-for="(secondP_item, secondP_index) in item.filter
                        .filters"
                      :key="secondP_index"
                      style="position: relative"
                    >
                      <div v-if="secondP_item.conditions.length > 1">
                        <!-- /* left: 140px; */ -->
                        <div
                          class="letter_lower"
                          style="
                            position: absolute;
                            left: 110px;
                            display: flex;
                            align-items: center;
                            height: calc(100% + 15px);
                          "
                        >
                          {{ getLetterLowercase(secondP_index) }}
                        </div>
                        <!-- left: 150px; -->
                        <div
                          style="
                            color: gray;
                            font-size: 10px;
                            position: absolute;
                            left: 120px;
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
                        style="margin-left: 113px; position: relative"
                        v-for="(
                          second_item, second_index
                        ) in secondP_item.conditions"
                        :key="second_index"
                      >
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
                              :ref="
                                'conditionSelect' +
                                secondP_index +
                                '-' +
                                second_index
                              "
                              @visible-change="
                                handleVisibleChange(
                                  $event,
                                  secondP_item,
                                  second_index
                                )
                              "
                              @change="
                                handleConditionFieldTypeChange(
                                  secondP_item,
                                  second_index,
                                  secondP_index,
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
                              placeholder="请选择"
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
                                  @change="
                                    handleConditionFieldTypeRadioChange(
                                      secondP_index,
                                      second_index
                                    )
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
                                  <div
                                    class="empty-text"
                                    style="min-width: 250px"
                                  >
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
                                      <el-radio-button label="user_property"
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
                              placeholder="请选择"
                              @change="checkRelativeTime(second_item)"
                              style="width: 100px"
                            >
                              <el-option
                                v-for="x in checkJudgmentType(second_item)"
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
                                class="second_select"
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
                              :ref="
                                'conditionSelectSingle' +
                                secondP_index +
                                '-' +
                                second_index
                              "
                              @visible-change="
                                handleVisibleChange(
                                  $event,
                                  secondP_item,
                                  second_index
                                )
                              "
                              @change="
                                handleConditionFieldTypeChangeSingle(
                                  secondP_item,
                                  second_index,
                                  secondP_index,
                                  second_index
                                )
                              "
                              :no-data-text="''"
                              style="
                                min-width: 100px;
                                height: 32px;
                                position: relative;
                                margin-right: 15px;
                              "
                              placeholder="请选择"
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
                                  @change="
                                    handleConditionFieldTypeRadioChangeSingle(
                                      secondP_index,
                                      second_index
                                    )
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
                                  <div
                                    class="empty-text"
                                    style="min-width: 250px"
                                  >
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
                                      <el-radio-button label="user_property"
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
                              placeholder="请选择"
                              style="width: 140px"
                              @change="checkRelativeTime(second_item)"
                            >
                              <el-option
                                v-for="x in checkJudgmentType(second_item)"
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
                    v-if="protoList.length > 0"
                  >
                    <i
                      class="el-icon-plus pointer_spacing"
                      @click="firstLevelEvent(item.filter, item.eventName)"
                      >添加过滤条件</i
                    >
                  </div>
                </div>
              </div>
            </template>
            <div
              class="circle add_icon pointer_spacing"
              @click="circleAddEvent()"
            ></div>
          </el-row>
        </div>
        <!-- 维度模块内容 -->
        <div
          class="titleHead"
          style="
            padding: 0 10px;
            margin-top: 15px;
            display: flex;
            align-items: flex-start;
            line-height: 30px;
          "
        >
          <p class="headTitle">查看维度：</p>
          <div
            style="display: flex; flex-wrap: wrap"
            v-if="modelObject.byFields.length >= 0"
          >
            <div
              v-for="(dimenItem, index) in modelObject.byFields"
              :key="index"
            >
              <el-select
                class="custom_select"
                v-model="dimenItem.field"
                filterable
                :ref="'dimensionSelect' + index"
                @visible-change="
                  handleVisibleDimension(
                    $event,
                    dimenItem.fieldType,
                    modelObject.byFields,
                    index
                  )
                "
                @change="handleDimensionFieldTypeChange(dimenItem, index)"
                :no-data-text="''"
                style="
                  min-width: 100px;
                  height: 32px;
                  position: relative;
                  margin-bottom: 10px;
                "
                placeholder="请选择"
              >
                <div style="height: 40px; width: 100%">
                  <el-radio-group
                    v-model="dimenItem.fieldType"
                    class="custom_tabs"
                    style="
                      position: absolute;
                      width: calc(100% - 15px);
                      background-color: #fff;
                      top: 0;
                      z-index: 600;
                    "
                    @change="handleDimensionFieldTypeRadioChange(index)"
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
                <!-- 维度list -->
                <el-option
                  style="min-width: 250px"
                  v-for="x in checkDimensionTest(dimenItem)"
                  :key="x.name"
                  :label="x.displayName"
                  :value="x.name"
                >
                  <div
                    @click="
                      checkDimensioFrom(
                        dimenItem.fieldType,
                        modelObject.byFields,
                        index,
                        x
                      )
                    "
                  >
                    {{ x.displayName }}
                  </div>
                </el-option>
                <template v-slot:empty>
                  <div v-if="checkDimensionTest(dimenItem).length == 0">
                    <div class="empty-text" style="min-width: 250px">
                      <el-radio-group
                        v-model="dimenItem.fieldType"
                        class="custom_tabs"
                        style="display: flex"
                      >
                        <el-radio-button
                          label="event_property"
                          style="margin: 0 10px 0 10px"
                          >事件属性</el-radio-button
                        >
                        <el-radio-button label="user_property"
                          >用户属性</el-radio-button
                        >
                      </el-radio-group>
                    </div>
                    <div class="select_empty">暂无数据</div>
                  </div>
                </template>
              </el-select>
              <i
                class="el-icon-close delete_btn"
                @click="modelObject.byFields.splice(index, 1)"
              ></i>
            </div>
            <div
              class="circle"
              :style="
                modelObject.byFields.length == 1 ? 'margin-left:20px;' : ''
              "
              @click="addDemisionObj()"
            ></div>
          </div>
        </div>
        <!-- 全局筛选 -->
        <div
          class="titleHead"
          style="
            padding: 0 10px;
            margin-top: 25px;
            display: flex;
            align-items: flex-start;
            position: relative;
          "
        >
          <p class="headTitle">全局筛选：</p>
          <el-row>
            <div
              v-if="modelObject.filter.filters.length > 1"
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
              <div class="btn_line" />
              <el-radio-group
                v-model="modelObject.filter.relation"
                size="small"
                class="custom_btn"
                @change="changeRadio()"
              >
                <el-radio-button label="and" value="and">且</el-radio-button>
                <el-radio-button label="or" value="or">或</el-radio-button>
              </el-radio-group>
              <div class="btn_line" />
            </div>

            <div v-if="modelObject.filter.filters.length > 0">
              <div
                style="position: relative"
                v-for="(secondP_item, secondP_index) in modelObject.filter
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
                  v-for="(second_item, second_index) in secondP_item.conditions"
                  :key="second_index"
                  style="margin-left: 0px; display: flex; margin-bottom: 10px"
                  :style="
                    modelObject.filter.filters.length == 1 &&
                    modelObject.filter.filters[0].conditions.length < 2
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
                      <el-select
                        class="custom_select"
                        v-model="second_item.field"
                        filterable
                        :ref="
                          'globalSelect' + secondP_index + '-' + second_index
                        "
                        @visible-change="
                          handleVisibleChangeNew(
                            $event,
                            secondP_item,
                            second_index
                          )
                        "
                        @change="
                          handleGlobalFieldTypeChange(
                            secondP_item,
                            second_index,
                            secondP_index,
                            second_index
                          )
                        "
                        :no-data-text="''"
                        style="
                          min-width: 100px;
                          height: 32px;
                          position: relative;
                        "
                        placeholder="请选择"
                      >
                        <div style="height: 40px; width: 100%">
                          <!-- 全局筛选 用户回显 -->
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
                            @change="
                              handleGlobalFieldTypeRadioChange(
                                secondP_index,
                                second_index
                              )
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
                          v-for="x in checkDimensionTest(second_item)"
                          :key="x.name"
                          :label="x.displayName"
                          :value="x.name"
                        >
                          <div
                            @click="
                              checkprototypeFromNew(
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
                            v-if="checkDimensionTest(second_item).length == 0"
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
                                <el-radio-button label="user_property"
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
                        placeholder="请选择"
                        style="width: 100px; margin-left: 15px"
                        @change="handleFunctionChange(second_item)"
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
                      <div v-if="filterIstrue(second_item.function)">
                        <el-select
                          style="
                            margin-left: 10px;
                            min-height: 30px;
                            min-width: 350px;
                          "
                          class="second_select"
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
                          </el-option>
                        </el-select>
                      </div>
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
                            modelObject.filter.filters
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
                            modelObject.filter,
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
                      <el-select
                        class="custom_select"
                        v-model="second_item.field"
                        filterable
                        :ref="
                          'globalSelect' + secondP_index + '-' + second_index
                        "
                        @visible-change="
                          handleVisibleChangeNew(
                            $event,
                            secondP_item,
                            second_index
                          )
                        "
                        @change="
                          handleGlobalFieldTypeChange(
                            secondP_item,
                            second_index,
                            secondP_index,
                            second_index
                          )
                        "
                        :no-data-text="''"
                        style="
                          min-width: 100px;
                          height: 32px;
                          position: relative;
                        "
                        placeholder="请选择"
                      >
                        <div style="height: 40px; width: 100%">
                          <!-- 全局筛选 用户回显 -->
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
                            @change="
                              handleGlobalFieldTypeRadioChange(
                                secondP_index,
                                second_index
                              )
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
                          v-for="x in checkDimensionTest(second_item)"
                          :key="x.name"
                          :label="x.displayName"
                          :value="x.name"
                        >
                          <div
                            @click="
                              checkprototypeFromNew(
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
                            v-if="checkDimensionTest(second_item).length == 0"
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
                                <el-radio-button label="user_property"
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
                        placeholder="请选择"
                        style="width: 100px; margin-left: 15px"
                        @change="handleFunctionChange(second_item)"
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
                      <!-- 封装组件 -->
                      <condition-option
                        :condition="second_item"
                      ></condition-option>
                      <i
                        class="el-icon-close delete_btn"
                        @click="gloabDeleteEvent(secondP_index)"
                      ></i>
                    </div>
                    <div
                      style="display: flex"
                      v-if="modelObject.filter.filters.length > 1"
                    >
                      <i
                        class="el-icon-plus"
                        style="padding: 0px 0 0 13px"
                        @click="
                          secondLevelEvent(
                            secondP_index,
                            second_index,
                            modelObject.filter,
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
              v-if="modelObject.filter.filters.length == 0"
              class="circle"
              @click="gloabAddEvent()"
            ></div>
            <div style="display: flex" v-else>
              <div
                class="el-icon-plus"
                :style="
                  modelObject.filter.filters.length == 1 &&
                  modelObject.filter.filters[0].conditions.length < 2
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
      <el-button
        class="zc_btn"
        style="margin: 30px 105px"
        v-loading="startLoading"
        @click="startAnalysis()"
        >开始分析</el-button
      >
    </div>
    <div
      style="
        color: #2c7be5;
        font-size: 12px;
        display: flex;
        justify-content: center;
        cursor: pointer;
      "
      @click="isOpenEvent()"
    >
      {{ showFlagPage ? "收起" : "展开"
      }}<i
        :class="showFlagPage ? 'el-icon-arrow-up' : 'el-icon-arrow-down'"
      ></i>
    </div>
    <dialogMsgError ref="dialogMsgError"></dialogMsgError>
  </div>
</template>
<script>
import { copyObj } from "@/utils/copy";
import conditionOption from "./conditionOption";
import {
  getGroupedPropertiesApi,
  getListNoGroupEventApi,
  getCommonPropertyListApi,
} from "@/api/sysmanage/manageEvent";
import { customAnalysisApi } from "@/api/sysmanage/customAnalysis";
import { noNumber, Number, defaultType } from "@/utils/options";
import { getApi } from "@/api/sysmanage/bookMark";
import { getOptionsByType } from "@/utils/propertyOptions";
import { mergeCommonPropertiesToEvents } from "@/utils/mergeEventProperties";
import dialogMsgError from "@/views/funnel-analysis/components/dialog-msgError.vue";
export default {
  name: "CreateRule",
  components: {
    conditionOption,
    dialogMsgError,
  },
  mounted() {
    window.addEventListener("scroll", this.updateScrollPosition);
    if (this.$route.query.query) {
      this.modelObject = JSON.parse(this.$route.query.query);
      this.$bus.$emit("$CHECKPROJECT", this.modelObject.projectName);
      this.$nextTick(() => {
        this.$bus.$emit("$refreshRoute");
      });
    }
  },
  data() {
    return {
      activeName: "event_property",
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
      eventProtoList: [], //指标事件属性
      userProtoList: [], //指标用户属性
      eventType: "",
      second_option: [],
      default_options: defaultType,
      pointerDefaultOne: defaultType[0].name,
      pointerDefaultMeasureName: "",
      modelObject: {
        byFields: [],
        filter: {
          filters: [],
        },
        measures: [
          {
            eventName: "",
            casList: [],
            defaultMeasureName: "",
            name: "",
            type: "normal",
            filter: {
              filters: [],
              relation: "and",
            },
          },
        ],
        startDate: "",
        endDate: "",
        dataType: "day",
        projectName: "",
      },
      protoList: [], //事件指标名称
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
  computed: {
    projectName() {
      return this.$store.getters.projectName;
    },
  },
  watch: {
    projectName(val) {
      let modelObject_refresh = {
        byFields: [],
        filter: {
          filters: [],
        },
        measures: [
          {
            eventName: "",
            casList: [],
            defaultMeasureName: "",
            name: "",
            type: "normal",
            filter: {
              relation: "and",
              filters: [],
            },
          },
        ],
        startDate: "",
        endDate: "",
        dataType: "day",
        projectName: "",
      };
      if (this.$route.query.query) {
        let queryObj = JSON.parse(this.$route.query.query);
        let tagObj = {};
        if (this.$route.query.tagObj) {
          tagObj = JSON.parse(this.$route.query.tagObj);
        }
        if (val == queryObj.projectName) {
          this.modelObject = queryObj;
          if (tagObj.bookmarkId) {
            this.handleUpdate(tagObj);
          }
        } else {
          // 缓存路由项目
          this.modelObject = modelObject_refresh;
        }
        this.$emit("customLoading", "clearnData");
        this.modelObject.startDate = queryObj.startDate;
        this.modelObject.endDate = queryObj.endDate;
        this.modelObject.dataType = queryObj.dataType;
        this.modelObject.timeFlag = queryObj.timeFlag;
      } else {
        this.modelObject = modelObject_refresh;
        this.modelObject.timeFlag = this.commonParams.timeFlag;
      }
      this.commonParams.projectName = val;
      this.modelObject.projectName = val;
      this.getPrototype(); //获取联级指标
      this.getListEventPrototype("用户"); //获取指标属性
      this.getListEventPrototype("事件"); //获取指标属性
      this.getCommonPropertyList(); //维度、全局 属性可选择数据
    },
    modelObject: {
      handler(newVal, oldVal) {
        if (!this.$route.query.query && this.initSumApi > 2) {
          this.$router.replace({
            path: "customAnalysis",
            query: {
              query: JSON.stringify(copyObj(newVal || "")),
            },
          });
        }
        if (
          this.$route.query.query &&
          !this.$route.query.tagObj &&
          this.initSumApi > 2
        ) {
          this.$router.replace({
            path: "customAnalysis",
            query: {
              query: JSON.stringify(copyObj(newVal || "")),
            },
          });
        }
        // 存在query的情况
        if (
          this.$route.query.query &&
          this.$route.query.tagObj &&
          this.initSumApi > 2
        ) {
          this.$router.replace({
            path: "customAnalysis",
            query: {
              query: JSON.stringify(newVal),
              tagObj: this.$route.query.tagObj,
            },
          });
        }
        // 滚动条跳转
        this.scrollToPosition();
        this.initSumApi++;
      },
      deep: true, //深度监听
    },
  },
  methods: {
    editCancle(item) {
      this.$set(item, "editNameFlag", null);
    },
    editCustomName(item, index) {
      this.$set(item, "editNameFlag", true);
      this.$nextTick(() => {
        this.$refs.testInput[0].focus();
      });
    },
    updateScrollPosition() {
      this.scrollPosition =
        window.scrollY || document.documentElement.scrollTop;
    },
    scrollToPosition() {
      this.$nextTick(() => {
        window.scrollTo(0, this.scrollPosition);
      });
    },
    // 初始事件
    customInitEvent(params) {
      this.commonParams = copyObj(params);
      let modelObject_refresh = {
        byFields: [],
        filter: {
          filters: [],
        },
        measures: [
          {
            eventName: "",
            casList: [],
            defaultMeasureName: "",
            name: "",
            type: "normal",
            filter: {
              relation: "and",
              filters: [],
            },
          },
        ],
        startDate: "",
        endDate: "",
        dataType: "day",
        projectName: "",
        timeFlag: "day",
      };
      if (this.oldProject != params.projectName) {
        this.modelObject = modelObject_refresh;
      }
      this.oldProject = params.projectName;
      // 只执行一次
      let tagObj = {};
      if (this.$route.query.query) {
        if (this.$route.query.tagObj) {
          tagObj = JSON.parse(this.$route.query.tagObj);
        }
        let queryParams = JSON.parse(this.$route.query.query);

        // 判断用户是否拥有该项目权限
        let projectArray = this.$store.getters.projectArray || [];
        let isContains = projectArray.some(
          (item) => item.projectName === queryParams.projectName
        );
        if (isContains) {
          this.$store.dispatch("tracking/setProject", queryParams.projectName);
        } else {
          this.$message.error("没有该项目查看权限");
          this.modelObject = modelObject_refresh;
          this.funcCommonEvent();
          return;
        }
        if (queryParams.projectName != this.projectName) {
          this.$bus.$emit("$CHECKPROJECT", queryParams.projectName);
          return;
        } else {
          // 判断标签ID不存在
          if (tagObj.bookmarkId) {
            this.handleUpdate(tagObj);
          }
          this.modelObject = JSON.parse(this.$route.query.query);
        }
      }
      this.funcCommonEvent();
    },

    funcCommonEvent() {
      this.modelObject.projectName = this.commonParams.projectName;
      this.modelObject.startDate = this.commonParams.startTime;
      this.modelObject.endDate = this.commonParams.endTime;
      this.modelObject.dataType = this.commonParams.timeType;
      this.modelObject.timeFlag = this.commonParams.timeFlag;
      this.getPrototype();
      // this.initSumApi
      this.getListEventPrototype("用户"); //获取指标属性
      this.getListEventPrototype("事件"); //获取指标属性
      this.getCommonPropertyList(); //维度、全局 属性可选择数据
      this.initSumApi++;
    },

    handleUpdate(row) {
      this.bookmarkInitObj = {
        byFields: [],
        filter: {
          filters: [],
        },
        measures: [
          {
            eventName: this.eventType,
            casList: [this.pointerDefaultOne],
            aggregator: this.pointerDefaultOne,
            defaultMeasureName: this.pointerDefaultMeasureName,
            name: this.pointerDefaultMeasureName,
            type: "normal",
            filter: {
              relation: "and",
              filters: [],
            },
          },
        ],
        startDate: "",
        endDate: "",
        dataType: "day",
        projectName: "",
      };

      getApi({ bookmarkId: row.bookmarkId })
        .then((res) => {
          if (res.code == 500) {
            console.log("当前用户没有改书签");
            this.$nextTick(()=>{
              // 调用父组件的刷新方法，让父组件决定刷新策略
              this.$emit("bookmarkRefresh");
            })
          }
        })
        .catch((err) => {});
    },
    clearInitBook() {
      this.getPrototype(); //获取联级指标
      this.modelObject = this.bookmarkInitObj;
      this.modelObject.startDate = this.commonParams.startTime;
      this.modelObject.endDate = this.commonParams.endTime;
      this.modelObject.dataType = this.commonParams.timeType;
      this.modelObject.projectName = this.commonParams.projectName;
      this.modelObject.timeFlag = this.commonParams.timeFlag;
    },
    circleAddEvent() {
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
    //存储标签事件
    addTagEvent(val) {
      this.$emit("addTagStore", this.modelObject, val);
    },
    // 相对时间发生时间
    checkRelativeTime(condition) {
      if (condition.function == "relative_event_time") {
        condition.params[0] = "afterDay";
        condition.params[2] = "day";
      }
    },
    // 维度处理来源
    addDemisionObj() {
      let demisionSing = {
        name: this.initSelectObj.displayName,
        dataType: this.initSelectObj.dataType,
        field: this.initSelectObj.name,
        fieldType: "event_property",
      };
      this.modelObject.byFields.push(demisionSing);
    },

    generateRandomKey() {
      let randomNumber = "";
      randomNumber = this.$options.filters.createUniqueString();
      return randomNumber;
    },
    isOpenEvent() {
      this.showFlagPage = !this.showFlagPage;
      this.$bus.$emit("$isOpen", this.showFlagPage);
    },
    startAnalysis() {
      this.$emit("customLoading", true);
      this.startLoading = true;
      customAnalysisApi(this.modelObject)
        .then((res) => {
          if (res.code && res.code == 200) {
            this.startLoading = false;
            this.$emit("customLoading", false);
            let resultDetail = copyObj(res.data.resultDetail);

            let byValues = []; //维度类型
            let byFields = [];
            this.modelObject.byFields.map((item) => {
              byFields.push(item.dataType);
            });
            this.modelObject.measures.map((item) => {
              // byValues.push(item.defaultMeasureName);
              //自定义名称
              byValues.push(item.name);
            });
            if (resultDetail.rows.length > 0) {
              resultDetail.rows.map((item) => {
                item.pointList = byValues;
                item.byFields = byFields;
              });
            }
            resultDetail.rollupResult = res.data.rollupResult;
            // 处理后端空格的数据
            const formatDateRanges = (arr) => {
              return arr.map((item) => {
                // 检查字符串中是否含有空格
                if (item.includes(" ")) {
                  // 将空格替换为~
                  const [startDate, endDate] = item.split(" ");
                  return `${startDate}~${endDate}`;
                }
                return item;
              });
            };
            const formattedArray = formatDateRanges(resultDetail.series);
            resultDetail.series = formattedArray;
            // end
            this.$emit("customListEvent", resultDetail, this.modelObject);
          } else {
            this.startLoading = false;
            this.$refs.dialogMsgError.openErrorMsg(res.msg || "请求超时");
          }
        })
        .catch((error) => {
          this.startLoading = false;
          this.$emit("customLoading", false);
        });
    },
    formatDateHMS(timestamp) {
      const date = new Date(timestamp);
      const year = date.getFullYear();
      const month = String(date.getMonth() + 1).padStart(2, "0");
      const day = String(date.getDate()).padStart(2, "0");
      const hours = String(date.getHours()).padStart(2, "0");
      const minutes = String(date.getMinutes()).padStart(2, "0");
      const seconds = String(date.getSeconds()).padStart(2, "0");
      return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
    },
    // 通用属性
    getCommonPropertyList() {
      getCommonPropertyListApi({
        projectName: this.modelObject.projectName,
      }).then((res) => {
        if (res.code == 200) {
          this.commonPropertySum = [
            ...res.data.commonProperties,
            ...res.data.commonPresetProperties,
          ];
          this.userProperties = res.data.userProperties;
          // 设置 维度 全局 板块初始选择
          // if (this.commonPropertySum.length > 0) {
          //   this.initSelectObj = this.commonPropertySum[0];
          // } else {
          //   // 为空时清空历史值
          //   this.initSelectObj = "";
          // }
        }
      });
    },
    getClasses(second_index) {
      return `${second_index}addselect`;
    },
    // 时间区间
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
    // 切换事件name
    fileterCascader(item, index, $event) {
      this.$nextTick(() => {
        let cascader_one =
          this.$refs["cascader_one" + index][0].getCheckedNodes();
        let labelOne = cascader_one[0].pathLabels || [];
        // let nodesInfo = this.$refs["setCascader" + index ][index].getCheckedNodes();
        let nodesInfo = this.$refs["setCascader" + index][0].getCheckedNodes();
        let pathLabels = nodesInfo[0].pathLabels || [];
        if (pathLabels.length > 1) {
          // 判断修改自定义名称是否相等，相等则不是用户自定义修改
          if (item.defaultMeasureName === item.name) {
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
            // 只需留存，不用修改
            item.defaultMeasureName =
              labelOne[1] + "的" + pathLabels[0] + "的" + pathLabels[1];
          }
        } else {
          if (item.defaultMeasureName === item.name) {
            item.defaultMeasureName = labelOne[1] + "的" + pathLabels[0];
            item.name = labelOne[1] + "的" + pathLabels[0];
          } else {
            item.defaultMeasureName = labelOne[1] + "的" + pathLabels[0];
          }
        }
      });
    },
    filterDataType(item, index, $event) {
      let cascader_one =
        this.$refs["cascader_one" + index][0].getCheckedNodes();

      let labelOne = cascader_one[0].pathLabels || [];
      let nodesInfo = this.$refs["setCascader" + index][0].getCheckedNodes();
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
    checkprototype(val) {},
    // 切换
    checkJudgmentType(val) {
      let options = [];
      if (!val && !val.dataType) return options;
      options = getOptionsByType(val.dataType);
      // 用户数据筛选
      if (options.length == 0) {
        options = this.filterJudgmentType(this.userProtoList, val);
      }
      return options;
    },
    checkTypeArray(item) {
      return getOptionsByType(item.dataType);
    },
    // 处理函数切换时清空 second_item
    handleFunctionChange(second_item) {
      // 清空 second_item 的相关字段
      this.$set(second_item, "params", []);
    },
    filterGlobalSelect(item) {
      let options = [];
      if (item.fieldType == "event_property") {
        //全部数据源
        this.eventProtoList.map((x) => {
          if (x.name == item.field) {
            options = this.checkTypeArray(x);
          }
        });
      } else {
        //全部数据源
        this.userProtoList.map((x) => {
          if (x.name == item.field) {
            options = this.checkTypeArray(x);
          }
        });
      }
      return options;
    },
    filterPiPei(val) {
      val.params = [];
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
    // 切换纬度 / 全局筛选  调整为全部数据
    checkDimensionTest(dimenItem) {
      // 公共事件属性
      // if (dimenItem.fieldType == "event_property") {
      //   return this.commonPropertySum;
      // } else {
      //   return this.userProperties;
      // }

      // 调整为全部属性
      if (dimenItem.fieldType == "event_property") {
        return this.eventProtoList;
      } else {
        return this.userProtoList;
      }
    },
    // bug属性
    // select 数据过滤
    checkbtnPoint(fieldType, eventName) {
      let position = [];
      if (fieldType == "event_property") {
        this.protoList.map((a) => {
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
        position = this.userProtoList;
      }
      return position;
    },
    //过滤数据值联机选择器
    formateCascader(val) {
      let options = [];
      this.protoList.map((a) => {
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
    changeRadio(val) {},
    deleteFirstCondition(filter, secondP_index, index) {
      filter.filters.splice(secondP_index, index);
      if (filter.filters.length < 2) {
        delete filter.relation;
      }
    },
    // 增加默认值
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
    // 增加默认值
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
    // 严格检验字段模式
    strictMode(val, label) {
      if (val && val.length > 0) {
        return val[0][label];
      } else {
        return "";
      }
    },
    getListEventPrototype(type) {
      let params = {
        projectName: this.modelObject.projectName,
        type: type,
      };
      getListNoGroupEventApi(params).then((res) => {
        if (res.code == 200) {
          if (type == "用户") {
            this.userProtoList = res.data;
          } else {
            this.eventProtoList = res.data;
            if (this.eventProtoList && this.eventProtoList.length > 0) {
              this.initSelectObj = this.eventProtoList[0];
            } else {
              // 为空时清空历史值
              this.initSelectObj = "";
            }
          }
        }
      });
    },
    gloabDeleteEvent(secondP_index) {
      this.modelObject.filter.filters.splice(secondP_index, 1);
      if (this.modelObject.filter.filters.length < 2) {
        delete this.modelObject.filter.relation;
      }
    },
    gloabAddEvent() {
      this.modelObject.filter.filters.push({
        conditions: [
          {
            field: this.initSelectObj.name,
            dataType: this.initSelectObj.dataType,
            fieldType: "event_property",
            function: this.strictMode(
              this.filterCommonType(this.initSelectObj.dataType),
              "name"
            ),
            params: [],
          },
        ],
      });
      if (this.modelObject.filter.filters.length > 1) {
        this.$set(this.modelObject.filter, "relation", "and");
      }
    },

    // 新方式处理事件属性
    handleVisibleChangeNew(event, secondP_item, second_index) {
      // 处理测试不在当前值的大类中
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
    // 维度属性展开与显示
    checkDimensioFrom(type, byFields, index, x) {
      this.$set(byFields[index], "fieldType", type);
      this.$set(byFields[index], "name", x.displayName);
      this.$set(byFields[index], "dataType", x.dataType);
      this.oldProperty = type;
    },
    handleVisibleDimension(event, type, byFields, index) {
      if (event) {
        this.oldProperty = type;
      } else {
        this.$set(byFields[index], "fieldType", this.oldProperty);
      }
    },
    // end
    // 全局过滤属性展开与显示
    checkprototypeFromNew(item, type, secondP_item, second_index) {
      this.$set(secondP_item.conditions[second_index], "fieldType", type);
      secondP_item.conditions[second_index].dataType = item.dataType;
      let dataType = item.dataType || "";
      this.$set(
        secondP_item.conditions[second_index],
        "function",
        this.strictMode(this.filterCommonType(dataType), "name")
      );
      // 保存change时的位置
      this.oldProperty = type;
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
    filterCommonType(type) {
      if (!type) return "";
      return getOptionsByType(type);
    },
    threeDeleteEvent(secondP_index, second_index, three_list) {
      three_list[secondP_index].conditions.splice(second_index, 1);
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
    // 事件名称
    getPrototype() {
      getGroupedPropertiesApi({
        projectName: this.modelObject.projectName,
      }).then((res) => {
        if (res.code == 200) {
          if (res.data) {
            const mergedData = mergeCommonPropertiesToEvents(res.data);
            this.protoList = mergedData && mergedData.events;
            this.protoList.map((item, index) => {
              item.events.map((sub, sub_index) => {
                if (sub_index == 0 && index == 0) {
                  this.eventType = sub.name;
                }
              });
            });
            // 设置初始值
            this.pointerDefaultMeasureName =
              this.protoList[0].events[0].displayName +
              "的" +
              defaultType[0].displayName;
            // 设置默认初始值
            if (this.modelObject.measures.length < 2) {
              if (
                !this.modelObject.measures[0].eventName &&
                this.protoList.length > 0 &&
                this.protoList[0].events[0].name
              ) {
                this.modelObject.measures[0].eventName =
                  this.protoList[0].events[0].name;
                if (this.modelObject.measures[0].casList.length < 1) {
                  this.modelObject.measures[0].aggregator =
                    this.pointerDefaultOne;
                  this.modelObject.measures[0].casList = [
                    this.pointerDefaultOne,
                  ];
                }
                this.pointerDefaultMeasureName =
                  this.protoList[0].events[0].displayName +
                  "的" +
                  defaultType[0].displayName;
                this.modelObject.measures[0].name =
                  this.pointerDefaultMeasureName;
                this.modelObject.measures[0].defaultMeasureName =
                  this.pointerDefaultMeasureName;
              }
            }
          }
        }
      });
    },
    resetSelectDropdownScroll(refName) {
      this.$nextTick(() => {
        let selectRef = this.$refs[refName];
        if (Array.isArray(selectRef)) selectRef = selectRef[0];
        if (selectRef && selectRef.$refs && selectRef.$refs.scrollbar) {
          // 获取 el-scrollbar 组件
          const scrollbar = selectRef.$refs.scrollbar;
          // 获取原生 DOM
          if (scrollbar && scrollbar.$refs && scrollbar.$refs.wrap) {
            scrollbar.$refs.wrap.scrollTop = 0;
          }
        }
      });
    },
    handleDimensionFieldTypeChange(dimenItem, index) {
      this.resetSelectDropdownScroll("dimensionSelect" + index);
    },
    handleConditionFieldTypeChange(
      secondP_item,
      second_index,
      secondP_index,
      idx
    ) {
      this.resetSelectDropdownScroll(
        "conditionSelect" + secondP_index + "-" + idx
      );
    },
    handleConditionFieldTypeChangeSingle(
      secondP_item,
      second_index,
      secondP_index,
      idx
    ) {
      this.resetSelectDropdownScroll(
        "conditionSelectSingle" + secondP_index + "-" + idx
      );
    },
    handleGlobalFieldTypeChange(
      secondP_item,
      second_index,
      secondP_index,
      idx
    ) {
      this.resetSelectDropdownScroll(
        "globalSelect" + secondP_index + "-" + idx
      );
    },
    handleDimensionFieldTypeRadioChange(index) {
      this.resetSelectDropdownScroll("dimensionSelect" + index);
    },
    handleConditionFieldTypeRadioChange(secondP_index, second_index) {
      this.resetSelectDropdownScroll(
        "conditionSelect" + secondP_index + "-" + second_index
      );
    },
    handleConditionFieldTypeRadioChangeSingle(secondP_index, second_index) {
      this.resetSelectDropdownScroll(
        "conditionSelectSingle" + secondP_index + "-" + second_index
      );
    },
    handleGlobalFieldTypeRadioChange(secondP_index, second_index) {
      this.resetSelectDropdownScroll(
        "globalSelect" + secondP_index + "-" + second_index
      );
    },
  },
  beforeDestroy() {
    window.removeEventListener("scroll", this.updateScrollPosition);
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
// 单独设置编辑自定义名称事件
.custom_input .el-input--medium .el-input__inner {
  height: 27px;
}

.el-icon-edit {
  display: none;
}

.childRows:hover {
  background: #f4f4f4;
}

.childRows:hover .el-icon-edit {
  display: block;
}

// end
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
    // height: 38px !important;
    height: 30px !important;
    margin-top: 5px;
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
    margin-left: 80px;
  }

  .el-icon-plus {
    color: #2c7be5;
    font-size: 13px;
    margin-top: 3px;
    // padding-left: 37px;
    padding-left: 0px;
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
