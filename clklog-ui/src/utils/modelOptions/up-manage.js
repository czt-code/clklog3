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

export function tagLabelIndex(label) {
  switch (label) {
    case "自定义标签值":
      return 1;
    case "基础指标值":
      return 2;
    case "首次末次特征":
      return 3;
    case "事件偏好属性":
      return 4;
    case "行为分布结果":
      return 5;
    case "SQL 计算结果":
      return 6;

    default:
      return 1;
  }
}
