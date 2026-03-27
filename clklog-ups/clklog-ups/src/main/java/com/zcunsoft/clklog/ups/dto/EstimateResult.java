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

package com.zcunsoft.clklog.ups.dto;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.util.CollectionUtils;

import com.zcunsoft.clklog.ups.models.enums.TagRuleType.TagGroup;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 估算结果
 * 
 * @author cheng
 *
 */
@Schema(description = "估算结果")
@Data
public class EstimateResult {

	@Schema(description = "标签值")
	String name;

	@Schema(description = "计数")
	long count = 0l;

	@Schema(description = "总用户数")
	Long totalUser;

	@Schema(description = "总标记数")
	Long totalTagged;

	public static EstimateResult total() {
		EstimateResult ret = new EstimateResult();
		ret.setName("全部");
		return ret;
	}

	public static List<EstimateResult> map(List<Map<String, Object>> resultSet, TagGroup tagGroup) {
		List<EstimateResult> ret = new ArrayList<>();
		long total = 0l;
		if (!CollectionUtils.isEmpty(resultSet)) {
			for (Map<String, Object> line : resultSet) {
				Object oName = line.get("name");
				Object oCount = line.get("total");
				if (oName != null && oCount != null) {
					long c = (long) oCount;
					total += c;
					EstimateResult er = new EstimateResult();
					er.setName(oName.toString());
					er.setCount(c);
					er.setTotalTagged(c);
					ret.add(er);
				}
			}
		}
		if (TagGroup.标签.equals(tagGroup)) {
			EstimateResult erTotal = EstimateResult.total();
			erTotal.setCount(total);
			ret.add(0, erTotal);
			for (EstimateResult er : ret) {
				er.setTotalTagged(total);
			}
		}
		return ret;
	}

}
