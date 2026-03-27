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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import com.zcunsoft.clklog.sql.builder.SelectBuilder;
import com.zcunsoft.clklog.sql.builder.models.DbCollection;
import com.zcunsoft.clklog.sql.enums.SqlConsts;
import com.zcunsoft.clklog.sql.utils.SqlFragments;
import com.zcunsoft.clklog.ups.models.rules.CustomTaggingLayer;

/**
 * 自定义标签sql构建者
 * 
 * @author cheng
 *
 */
public class CustomTaggingSqlBuilder implements TaggingSqlBuilder {

	/**
	 * 初始化builder
	 * 
	 * @param layers 用户分层模型
	 * @return builder实例
	 */
	public static CustomTaggingSqlBuilder from(List<CustomTaggingLayer> layers) {
		return new CustomTaggingSqlBuilder(layers);
	}
	private final Map<Integer, CustomTaggingLayer> layerMap = new HashMap<>();
	private final List<String> layerSqls = new ArrayList<>();
	private String tagName;

	private boolean exclusive = false;

	/**
	 * 构造器
	 * 
	 * @param layers 用户分层模型
	 */
	private CustomTaggingSqlBuilder(List<CustomTaggingLayer> layers) {
		AtomicInteger indexer = new AtomicInteger(0);
		layers.forEach(l -> layerMap.put(indexer.getAndIncrement(), l));
		for (Entry<Integer, CustomTaggingLayer> layer : layerMap.entrySet()) {
			String layerSql = CustomTaggingLayerSqlBuilder.from(layer.getValue(), layer.getKey()).build();
			if (StringUtils.hasLength(layerSql)) {
				layerSqls.add(layerSql);
			}
		}
	}

	/**
	 * 构造标签保存sql
	 * 
	 * @return 标签保存sql
	 */
	public String buildCollectionSql() {
		if (!StringUtils.hasText(tagName)) {
			throw new IllegalArgumentException("未设置标签名称");
		}
		String unionSelect = chainUnion(layerSqls);
		return SelectBuilder.from(new DbCollection(unionSelect, "c1")).select("'" + this.tagName + "'")
				.select(SqlConsts.COL_USER_ID).select("'String'").select(valToName()).select("now()").build();
	}

	/**
	 * 构建预估统计sql
	 * 
	 * @return 用户层预估统计sql
	 */
	public String buildSummerizeSql() {
		String unionSelect = chainUnion(layerSqls);
		String groupAlias = "g1";
		String toNameSql = SelectBuilder.from(new DbCollection(unionSelect, "c1")).select(SqlConsts.COL_USER_ID)
				.select(valToName(), "name").build();
		return SelectBuilder.from(new DbCollection(toNameSql, groupAlias)).groupBy("name", groupAlias).select("name")
				.select("count(1)", "total").build();
	}

	/**
	 * 串联union每个分层
	 * 
	 * @param groupingLayerSqls 单层分层sql
	 * @return 汇总用户选择sql
	 */
	private String chainUnion(List<String> groupingLayerSqls) {
		if (CollectionUtils.isEmpty(groupingLayerSqls)) {
			throw new IllegalArgumentException();
		}
		String unionAlias = "g0";
		SelectBuilder sb = SelectBuilder
				.from(new DbCollection(groupingLayerSqls.stream().collect(Collectors.joining(SqlFragments.UNION_ALL)),
						unionAlias))
				.groupBy(SqlConsts.COL_USER_ID, unionAlias).select(unionAlias + ".user_id");
		if (this.exclusive) {
			return sb.select("min(val)", "val").build();
		} else {
			return sb.groupBy("val", unionAlias).select("val").build();
		}
	}

	/**
	 * 排他的
	 * <p>
	 * 按层顺序，用户只会标首个匹配的标签
	 * 
	 * @return builder实例
	 */
	public CustomTaggingSqlBuilder exclusive() {
		this.exclusive = true;
		return this;
	}

	@Override
	public String getValueField() {
		return "value_string";
	}

	/**
	 * 设置写入表
	 * 
	 * @param tagName 标签名称
	 * @return this
	 */
	public CustomTaggingSqlBuilder markAs(String tagName) {
		this.tagName = tagName;
		return this;
	}

	/**
	 * 创建val转层名称的case字符串
	 * 
	 * @return
	 */
	private String valToName() {
		StringBuilder caseBuilder = new StringBuilder("CASE ");
		for (Entry<Integer, CustomTaggingLayer> layer : layerMap.entrySet()) {
			caseBuilder.append("WHEN val = ");
			caseBuilder.append(layer.getKey());
			caseBuilder.append(" THEN '" + layer.getValue().getName() + "' ");
		}
		caseBuilder.append(" ELSE null END");
		return caseBuilder.toString();
	}

}
