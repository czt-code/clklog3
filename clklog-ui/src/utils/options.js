// Copyright (c) [2023~2025] [ClkLog/上海至存网络科技有限公司]. All rights reserved.
// 
// This program is made available under the terms of the [ClkLog] License
// which accompanies this distribution, can be obtained from the root directory of this project.
//  
// 产品名称：ClkLog
// 产品型号：CDP企业版2.0
// 授权方：上海至存网络科技有限公司
// 受权方：福建省亿力信息技术有限公司
// 授权ID：CLKLOG-CDP2.0-C5675A2F
// 版本号：V2.2.2
// 发布时间：2025-12-30

// 初始默认类型
export const defaultType = [
  {
    displayName: "总次数",
    name: "general",
  },
  {
    displayName: "用户数",
    name: "unique",
  },
  {
    displayName: "人均次数",
    name: "average",
  },
];
// NUMBER 数值类
export const Number = [
  { displayName: "总和", name: "SUM" },
  { displayName: "均值", name: "AVG" },
  { displayName: "最大值", name: "MAX" },
  { displayName: "最小值", name: "MIN" },
  { displayName: "去重数", name: "uniqCount" },
];
// STRING 非数值类
export const noNumber = [{ displayName: "去重数", name: "uniqCount" }];

// STRING
export const attr_string = [
  { displayName: "等于", name: "equal" },
  { displayName: "不等于", name: "notEqual" },
  { displayName: "包含", name: "contains" },
  { displayName: "不包含", name: "noContains" },
  { displayName: "有值", name: "isSet" },
  { displayName: "没值", name: "notSet" },
  { displayName: "为空", name: "isEmpty" },
  { displayName: "不为空", name: "isNotEmpty" },
  { displayName: "正则匹配", name: "match" },
  { displayName: "正则不匹配", name: "notMatch" },
];
// LIST
export const attr_list = [
  { displayName: "包含", name: "contains" },
  { displayName: "不包含", name: "noContains" },
  { displayName: "有值", name: "isSet" },
  { displayName: "没值", name: "notSet" },
  { displayName: "为空", name: "isEmpty" },
  { displayName: "不为空", name: "isNotEmpty" },
];
// NUMBER
export const attr_number = [
  { displayName: "等于", name: "equal" },
  { displayName: "不等于", name: "notEqual" },
  { displayName: "大于", name: "greater" },
  { displayName: "小于", name: "less" },
  { displayName: "有值", name: "isSet" },
  { displayName: "没值", name: "notSet" },
  { displayName: "区间", name: "between" },
];
// BOOL
export const attr_boolean = [
  { displayName: "为真", name: "isTrue" },
  { displayName: "为假", name: "isFalse" },
  { displayName: "有值", name: "isSet" },
  { displayName: "没值", name: "notSet" },
];

// DATETIME
export const attr_dateTime = [
  { displayName: "绝对时间", name: "absolute_between" },
  { displayName: "时段区间", name: "extract_between" },
  { displayName: "相对当前时间点", name: "relative_within" },
  { displayName: "相对当前时间区间", name: "relative_between" },
  // { displayName: "相对事件发生时间", name: "relative_event_time" },
  { displayName: "有值", name: "isSet" },
  { displayName: "没值", name: "notSet" },
];

// DATETIME  下的选择条件
export const dayScope = [
  { displayName: "之内", name: "inDay" },
  { displayName: "之前", name: "beforeDay" },
];

export const relativeTime = [
  { displayName: "之后", name: "afterDay" },
  { displayName: "之前", name: "beforeDay" },
  { displayName: "当天", name: "currentDay" },
  { displayName: "当周", name: "currentWeek" },
  { displayName: "当月", name: "currentMonth" },
];
export const dateTimeList = [
  { displayName: "秒", name: "second" },
  { displayName: "分", name: "minute" },
  { displayName: "小时", name: "hour" },
  { displayName: "天", name: "day" },
];
// 用户标签
export const dataTypeList = [
  {
    value: "",
    label: "全部",
  },
  {
    value: "STRING",
    label: "文本",
  },
  {
    value: "NUMBER",
    label: "数值",
  },
  {
    value: "DATETIME",
    label: "时间",
  },
  {
    value: "BOOL",
    label: "是非",
  },
  {
    value: "LIST",
    label: "LIST",
  },
];

