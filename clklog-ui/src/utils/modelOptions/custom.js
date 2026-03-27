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

// *****用户标签模块下新增类型*****
export const latestVersionCountTime = (isAll) => {
  let hourOptions = [];
  for (let i = 0; i < 24; i++) {
    const hour = String(i).padStart(2, "0"); // 确保两位数
    let params = {
      value: `${hour}:00`,
      label: `${hour}:00`,
    };
    hourOptions.push(params);
  }
  if (isAll) {
    hourOptions.unshift({
      value: "",
      label: `全部`,
    });
  }
  return hourOptions;
};
// 全量估算选择项
export const estimateList = [
  {
    value: "all",
    label: "按全量估算",
  },
  // {
  //   value: "1/2",
  //   label: "按1/2抽样计算",
  // },
  // {
  //   value: "1/8",
  //   label: "按1/8抽样计算",
  // },
  // {
  //   value: "1/16",
  //   label: "按1/16抽样计算",
  // },
  // {
  //   value: "1/32",
  //   label: "按1/32抽样计算",
  // },
  // {
  //   value: "1/64",
  //   label: "按1/64抽样计算",
  // },
];

export const firstLastDefaultType = [
  {
    displayName: "具体时间点",
    name: "具体时间点",
    dataType: "DATETIME",
  },
  {
    displayName: "距离当前日期天数",
    name: "距离当前日期天数",
    dataType: "NUMBER",
  },
];
export const eventPreferenceList = [
  {
    displayName: "出现次数最多",
    name: "general",
    dataType: "LIST",
  },
  {
    displayName: "数值最大",
    name: "rank_desc",
    dataType: "LIST",
  },
];

export const defaultUserType = [
  {
    displayName: "总次数",
    name: "general",
  },
  {
    displayName: "分布天数",
    name: "distribution",
  },
];
export const intervalList = [
  // { displayName: ">", name: ">" },
  // { displayName: "<", name: "<" },
  // { displayName: "=", name: "=" },
  // { displayName: "≥", name: ">=" },
  // { displayName: "≤", name: "<=" },
  // { displayName: "≠", name: "!=" },
  { displayName: "等于", name: "equal" },
  { displayName: "不等于", name: "notEqual" },
  { displayName: "大于", name: "greater" },
  { displayName: "小于", name: "less" },
  { displayName: "区间", name: "between" },
];
//日历
export const cascaderList = [
  {
    value: "absolute_time",
    label: "绝对时间",
    children: [
      {
        value: "time_scope",
        label: "选择范围",
      },
    ],
  },
  {
    value: "relative_time",
    label: "相对时间",
    children: [
      {
        value: "0day",
        label: "当天",
      },
      {
        value: "-1day",
        label: "前1天",
      },
      {
        value: "-3day",
        label: "前3天",
      },
      {
        value: "-7day",
        label: "前7天",
      },
      {
        value: "-14day",
        label: "前14天",
      },
      {
        value: "-30day",
        label: "前30天",
      },
      {
        value: "custom",
        label: "自定义",
      },
    ],
  },
];

export const isDoneList = [
  // { displayName: "做过", name: true },
  // { displayName: "未做过", name: false },
];

export const divideList = [
  {
    displayName: "百分比区间划分",
    name: "百分比区间划分",
  },
  {
    displayName: "数值区间划分",
    name: "数值区间划分",
  },
  // {
  //   displayName: "离散数值划分",
  //   name: "离散数值划分",
  // },
];
export const firstOrLastList = [
  {
    displayName: "首次发生",
    name: "首次发生",
  },
  {
    displayName: "末次发生",
    name: "末次发生",
  },
];
export const distributList = [
  {
    displayName: "天数",
    name: true,
  },
  {
    displayName: "小时数",
    name: false,
  },
];

// ******** end ********
// 用户分群-值类型
export const groupValueType = [
  {
    displayName: "存在",
    name: "isSet",
  },
  // {
  //   displayName: "不存在",
  //   name: "notSet",
  // },
];
export const updateTimeList = [
  {
    value: "天",
    label: "天",
  },
  {
    value: "周",
    label: "周",
  },
  {
    value: "月",
    label: "月",
  },
];
export function getOptionsByType(type) {
  // 类型与options的映射
  // const typeOptionsMap = {
  //   STRING: attr_string,
  //   NUMBER: attr_number,
  //   DATETIME: attr_dateTime,
  //   BOOL: attr_boolean,
  //   LIST: attr_list,
  // };
  if (!type) return [];
  return typeOptionsMap[type] || [];
} 