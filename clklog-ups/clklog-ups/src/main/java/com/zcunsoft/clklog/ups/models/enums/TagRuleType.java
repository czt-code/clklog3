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

package com.zcunsoft.clklog.ups.models.enums;

/**
 * 标签规则
 * 
 * @author cheng
 *
 */
public enum TagRuleType {

	自定义标签值(TagGroup.标签), 基础指标值(TagGroup.标签), 首次末次特征(TagGroup.标签), 事件偏好属性(TagGroup.标签), 行为分布结果(TagGroup.标签),
	SQL计算结果(TagGroup.标签), 自定义规则(TagGroup.分群), 群画像规则(TagGroup.群画像);

	private TagGroup group;

	TagRuleType(TagGroup group) {
		this.group = group;
	}

	public TagGroup getGroup() {
		return group;
	}

	public boolean isInGroup(TagGroup group) {
		return this.group == group;
	}

	/**
	 * 规则组
	 * 
	 * @author cheng
	 *
	 */
	public enum TagGroup {
		标签, 分群, 群画像;
	}

}
