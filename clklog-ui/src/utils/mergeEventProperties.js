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

// 合并公共属性到每个事件的属性列表
// data: { events: [...], commonProperties: [...] }
// 支持属性重命名（如有需要可扩展）

/**
 * 合并 commonProperties 到每个 group 的 events 里的 propertyList，并将 groupName 改为 displayName
 * @param {Object} data - 接口返回的数据对象，包含 events 和 commonProperties
 * @returns {Object} - 合并后的数据对象
 */
export function mergeCommonPropertiesToEvents(data) {
  if (!data || !Array.isArray(data.events) || !Array.isArray(data.commonProperties)) {
    return data;
  }
  // 属性名直接取 property.name
  const getPropertyName = (property) => property.name;

  data.events.forEach(group => {
    // groupName => displayName
    if (group.groupName) {
      group.displayName = group.groupName;
      group.name = group.displayName;
      // delete group.groupName;
    }
    if (Array.isArray(group.events)) {
      group.events.forEach(event => {
        if (!Array.isArray(event.propertyList)) {
          event.propertyList = [];
        }
        // 现有属性名集合
        const existNames = new Set(event.propertyList.map(p => getPropertyName(p)));
        // 需要合并的属性
        const toAdd = data.commonProperties.filter(cp => !existNames.has(getPropertyName(cp)));
        // 合并
        event.propertyList = event.propertyList.concat(toAdd);
      });
    }
  });
  return data || [];
} 