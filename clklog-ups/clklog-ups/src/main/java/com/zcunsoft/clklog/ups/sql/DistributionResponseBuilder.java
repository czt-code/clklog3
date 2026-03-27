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

package com.zcunsoft.clklog.ups.sql;

import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.domain.Sort.Order;

import com.zcunsoft.clklog.sql.enums.SqlConsts;
import com.zcunsoft.clklog.ups.dto.DistributionResult;
import com.zcunsoft.clklog.ups.dto.EstimateResult;
import com.zcunsoft.clklog.ups.models.enums.DistributionSort;

/**
 * 群画像分布返回模型构造器
 */
public class DistributionResponseBuilder {

	private static final String GROUP_NAME = "group_name";
	private final Map<String, Map<String, Long>> groupMap = new HashMap<>();
	private Long userTotal = 0l;
	private DistributionSort distributionSort = DistributionSort.COUNT;
	private Direction direction = Direction.DESC;

	/**
	 * 私有构造器
	 * 
	 * @param allReport sql查询返回列表
	 */
	private DistributionResponseBuilder(List<Map<String, Object>> allReport) {
		if (CollectionUtils.isEmpty(allReport)) {
			throw new IllegalArgumentException("无统计结果");
		}
		allReport.forEach(row -> {
			String groupName = (String) row.getOrDefault(GROUP_NAME, null);
			if (StringUtils.isBlank(groupName)) {
				return;
			}
			if (!groupMap.containsKey(groupName)) {
				groupMap.put(groupName, new HashMap<String, Long>());
			}
			Map<String, Long> byValuesMap = groupMap.get(groupName);
			byValuesMap.put((String) row.getOrDefault("d0", null), (Long) row.getOrDefault("total", 0l));
		});
	}

	/**
	 * 初始化builder
	 *
	 * @param funnelAnalysis 漏斗查询模型
	 * @return builder示例
	 */
	public static DistributionResponseBuilder from(List<Map<String, Object>> allReport) {
		return new DistributionResponseBuilder(allReport);
	}

	/**
	 * 设置总用户数
	 * 
	 * @param userTotal 总用户数
	 * @return
	 */
	public DistributionResponseBuilder setTotal(Long userTotal) {
		this.userTotal = userTotal;
		return this;
	}

	public DistributionResponseBuilder orderBy(Order order) {
		if (order != null) {
			distributionSort = DistributionSort.fromString(order.getProperty());
			direction = order.isAscending() ? Direction.ASC : Direction.DESC;
		}
		return this;
	}

	/**
	 * 构建方法
	 *
	 * @return 漏斗返回模型
	 */
	public List<DistributionResult> build() {
		return groupMap.entrySet().stream().map(es -> buildReport(es.getKey(), es.getValue()))
				.collect(Collectors.toList());
	}

	/**
	 * 构建单个组的分布统计结果
	 * 
	 * @param groupName   组名称
	 * @param byValuesMap 分布/值键值对
	 * @return 统计结果
	 */
	private DistributionResult buildReport(String groupName, Map<String, Long> byValuesMap) {
		DistributionResult groupResult = new DistributionResult();
		groupResult.setTotalUser(userTotal);
		groupResult.setName(groupName);
		final long totalTagged = byValuesMap.values().stream().mapToLong(l -> l.longValue()).sum();
		groupResult.setCount(totalTagged);
		groupResult.setTotalTagged(totalTagged);

		Stream<EstimateResult> stream = byValuesMap.entrySet().stream()
				.filter(c -> !SqlConsts.OTHER_MARK.equals(c.getKey())).map(c -> {
					EstimateResult er = new EstimateResult();
					er.setName(c.getKey());
					er.setCount(c.getValue());
					er.setTotalTagged(totalTagged);
					return er;
				});
		if (DistributionSort.COUNT.equals(distributionSort)) {
			stream = stream.sorted(Comparator.comparing(EstimateResult::getCount));
		} else {
			stream = stream.sorted(Comparator.comparing(EstimateResult::getName));
		}
		List<EstimateResult> distributions = stream.collect(Collectors.toList());
		if (Direction.DESC.equals(direction)) {
			Collections.reverse(distributions);
		}
		if (byValuesMap.containsKey(SqlConsts.OTHER_MARK)) {
			EstimateResult er = new EstimateResult();
			er.setName("其他");
			er.setCount(byValuesMap.get(SqlConsts.OTHER_MARK));
			er.setTotalTagged(totalTagged);
			distributions.add(er);
		}
		groupResult.setDistributions(distributions);
		return groupResult;
	}

}
