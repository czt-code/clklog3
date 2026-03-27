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

package com.zcunsoft.clklog.api.sql;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;

import com.zcunsoft.clklog.api.sql.model.ClassifiedFilter;
import com.zcunsoft.clklog.sql.enums.RelationType;
import com.zcunsoft.clklog.sql.models.BaseFilter;
import com.zcunsoft.clklog.sql.models.Condition;
import com.zcunsoft.clklog.sql.models.Filter;

/**
 * 漏斗过滤条件简化
 * 
 * @author cheng
 *
 */
public class FunnelExpressionVisitor {

	private static final int BRANCH_LIMIT = 1;

	/**
	 * 分类全局过滤条件
	 * 
	 * @param filter
	 * @return
	 */
	public static ClassifiedFilter classifyGlobalFilter(Filter filter) {
		if (RelationType.AND.name().equalsIgnoreCase(filter.getRelation())) {
			return handleAnd(filter);
		} else {
			return handleOr(filter);
		}
	}

	/**
	 * 处理首层or的场景
	 * 
	 * @param filter
	 * @return
	 */
	private static ClassifiedFilter handleOr(Filter filter) {
		ClassifiedFilter ret = new ClassifiedFilter();
		List<BaseFilter> orList = new ArrayList<>();
		for (BaseFilter bf : filter.getFilters()) {
			Map<String, List<Condition>> conByEvents = bf.simplify();
			if (RelationType.AND.name().equalsIgnoreCase(bf.getRelation()) || conByEvents.size() == 1) {
				orList.add(bf);
			} else {
				conByEvents.values().forEach(cs -> {
					BaseFilter nf = BaseFilter.or();
					nf.setConditions(cs);
					orList.add(nf);
				});
			}
		}
		if (orList.size() == 1) {
			// 选择了or关系但只有单条子筛选的场景
			Map<String, List<BaseFilter>> andMap = new HashMap<>();
			for (Entry<String, List<Condition>> kv : orList.get(0).simplify().entrySet()) {
				BaseFilter nf = new BaseFilter();
				nf.setRelation(orList.get(0).getRelation());
				nf.setConditions(kv.getValue());
				andMap.put(kv.getKey(), Arrays.asList(nf));
			}
			ret.setAndMap(andMap);
			return ret;
		} else if (orList.size() > BRANCH_LIMIT) {
			throw new IllegalArgumentException("全局条件暂不支持跨时间or关系");
		}
		ret.setBranchList(orList);
		return ret;
	}

	/**
	 * 处理首层and的场景
	 * 
	 * @param filter
	 * @return
	 */
	private static ClassifiedFilter handleAnd(Filter filter) {
		ClassifiedFilter ret = new ClassifiedFilter();
		Map<String, List<BaseFilter>> andMap = new HashMap<>();
		Collection<BaseFilter> orList = new ArrayList<>();
		for (BaseFilter bf : filter.getFilters()) {
			Map<String, List<Condition>> conByEvents = bf.simplify();
			if (RelationType.AND.name().equalsIgnoreCase(bf.getRelation()) || conByEvents.size() == 1) {
				// 二级条件如果也是and关系，合并至and群组，如果所有子筛选在同一个事件/用户属性上，也属于and群组
				match(andMap, conByEvents);
			} else {
				orList = cartesianProduct(orList, bf.getConditions());
			}
		}
		if (orList.size() > BRANCH_LIMIT) {
			throw new IllegalArgumentException("全局条件暂不支持跨时间or关系");
		}
		ret.setAndMap(andMap);
		ret.setBranchList(orList);
		return ret;
	}

	/**
	 * 合并and条件
	 * 
	 * @param collector 总过滤条件
	 * @param subGroups
	 */
	private static void match(Map<String, List<BaseFilter>> collector, Map<String, List<Condition>> subGroups) {
		for (Entry<String, List<Condition>> group : subGroups.entrySet()) {
			if (!collector.containsKey(group.getKey()))
				collector.put(group.getKey(), new ArrayList<>());
			BaseFilter bf = BaseFilter.and();
			bf.setConditions(group.getValue());
			collector.get(group.getKey()).add(bf);
		}
	}

	/**
	 * 计算or条件的笛卡尔积
	 * 
	 * @param collector
	 * @param subGroups
	 * @return
	 */
	private static Collection<BaseFilter> cartesianProduct(Collection<BaseFilter> collector,
			List<Condition> subGroups) {
		if (collector.isEmpty()) {
			BaseFilter nf = BaseFilter.and();
			nf.setConditions(subGroups);
			return Arrays.asList(nf);
		}
		return collector.stream().map(bf -> subGroups.stream().map(c -> {
			BaseFilter nf = BaseFilter.and();
			nf.setConditions(bf.getConditions());
			nf.getConditions().add(c);
			return nf;
		})).flatMap(na -> na).collect(Collectors.toList());
	}

	/**
	 * 计算or条件的笛卡尔积
	 * 
	 * @param collector
	 * @param subGroups
	 * @return
	 */
	@SuppressWarnings("unused")
	private static Collection<List<Condition>> cartesianProduct(Collection<List<Condition>> collector,
			Collection<List<Condition>> subGroups) {
		if (collector.isEmpty())
			return subGroups;
		return collector.stream().map(left -> subGroups.stream().map(right -> {
			List<Condition> newArr = new ArrayList<>(left);
			newArr.addAll(right);
			return newArr;
		})).flatMap(na -> na).collect(Collectors.toList());
	}

}
