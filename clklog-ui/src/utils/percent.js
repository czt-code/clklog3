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

export function percentage(s) {
  if (s) {
    return (s * 100).toFixed(2) + "%";
  }
  return "--";
}

export function percent(s) {
  if (s) {
    return (s * 100).toFixed(2);
  }
  return "--";
}
//平均访问页数计算规则
// 小数点后四位数不是0000直接+1，是0000的，直接取整（即为向上取整）
export function averageRules(num) {
  if (num && num % 1 !== 0) {
    const numAfterDot = num.toString().split(".")[1];
    if (!numAfterDot || parseInt(numAfterDot.substr(0, 4)) !== 0) {
      // num = parseFloat((num + 0.0001).toFixed(4));
      num = parseInt(num + 1);
    } else {
      num = parseInt(num);
    }
  }
  return num;
}
