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

package com.zcunsoft.clklog.sql.builder;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import com.zcunsoft.clklog.sql.builder.models.Join;
import com.zcunsoft.clklog.sql.builder.models.JoinCondition;
import com.zcunsoft.clklog.sql.builder.models.JoinType;
import com.zcunsoft.clklog.sql.builder.models.Table;

/**
 * The type Join sql builder.
 */
public class JoinBuilder {
	/**
	 * 以别名初始化
	 * 
	 * @param alias
	 * @return
	 */
	public static JoinBuilder from(String alias) {
		return new JoinBuilder(new Table(alias));
	}

	/**
	 * From join sql builder.
	 * 
	 * @param table
	 * @return
	 */
	public static JoinBuilder from(Table table) {
		return new JoinBuilder(table);
	}

	private final Table left;
	private Table right;

	private JoinType joinType;

	private List<JoinCondition> conditions = new ArrayList<>();

	/**
	 * 私有构造器
	 * 
	 * @param table
	 */
	private JoinBuilder(Table table) {
		this.left = table;
	}

	/**
	 * Build object.
	 *
	 * @return join对象
	 */
	public Join build() {
		Join join = new Join();
		join.setLeft(left);
		join.setRight(right);
		join.setJoinType(joinType);
		join.setConditions(conditions);
		return join;
	}

	/**
	 * 全连接
	 * 
	 * @param table 右侧表
	 * @return this
	 */
	public JoinBuilder crossJoin(String alias) {
		return crossJoin(new Table(alias));
	}

	/**
	 * 全连接
	 * 
	 * @param table 右侧表
	 * @return this
	 */
	public JoinBuilder crossJoin(Table table) {
		this.right = table;
		this.joinType = JoinType.CARTESIAN;
		return this;
	}

	/**
	 * 内连接
	 * 
	 * @param table 右侧表
	 * @return this
	 */
	public JoinBuilder innerJoin(String alias) {
		return innerJoin(new Table(alias));
	}

	/**
	 * 内连接
	 * 
	 * @param table 右侧表
	 * @return this
	 */
	public JoinBuilder innerJoin(Table table) {
		this.right = table;
		this.joinType = JoinType.INNER;
		return this;
	}

	/**
	 * 左连接
	 * 
	 * @param table 右侧表
	 * @return this
	 */
	public JoinBuilder leftJoin(String alias) {
		return leftJoin(new Table(alias));
	}

	/**
	 * 左连接
	 * 
	 * @param table 右侧表
	 * @return this
	 */
	public JoinBuilder leftJoin(Table table) {
		this.right = table;
		this.joinType = JoinType.LEFT;
		return this;
	}

	/**
	 * On join sql builder.
	 *
	 * @param conditions the conditions
	 * @return the join sql builder
	 */
	public JoinBuilder on(JoinCondition condition) {
		if (Objects.isNull(conditions)) {
			throw new IllegalArgumentException("右集合不能为空");
		}
		if (conditions != null) {
			this.conditions.add(condition);
		}
		return this;
	}

	/**
	 * 右连接
	 * 
	 * @param table 右侧表
	 * @return this
	 */
	public JoinBuilder rightJoin(String alias) {
		return rightJoin(new Table(alias));
	}

	/**
	 * 右连接
	 * 
	 * @param table 右侧表
	 * @return this
	 */
	public JoinBuilder rightJoin(Table table) {
		this.right = table;
		this.joinType = JoinType.RIGHT;
		return this;
	}

}
