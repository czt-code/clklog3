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
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;

import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import com.zcunsoft.clklog.sql.builder.models.DbCollection;
import com.zcunsoft.clklog.sql.builder.models.GroupByColumn;
import com.zcunsoft.clklog.sql.builder.models.Join;
import com.zcunsoft.clklog.sql.builder.models.JoinCondition;
import com.zcunsoft.clklog.sql.builder.models.LimitClause;
import com.zcunsoft.clklog.sql.builder.models.OrderByColumn;
import com.zcunsoft.clklog.sql.builder.models.SelectColumn;
import com.zcunsoft.clklog.sql.builder.models.Table;
import com.zcunsoft.clklog.sql.enums.SortType;
import com.zcunsoft.clklog.sql.models.BuildFilterSql;
import com.zcunsoft.clklog.sql.models.Filter;
import com.zcunsoft.clklog.sql.utils.SqlFragments;

/**
 * select语句构建器
 * 
 * @author cheng
 *
 */
public class SelectBuilder {

	/**
	 * 以表初始化
	 * 
	 * @param table
	 * @return 构建器实例
	 */
	public static SelectBuilder from(Table table) {
		return new SelectBuilder(table);
	}

	private final Table masterTable;
	private final List<SelectColumn> selects = new ArrayList<>();
	private final StringBuilder whereSb = new StringBuilder("");
	private final List<GroupByColumn> groupBy = new ArrayList<>();
	private final List<OrderByColumn> orderBy = new ArrayList<>();
	private final List<String> groupingSets = new ArrayList<>();
	private final List<Join> joins = new ArrayList<>();
	/**
	 * with查询，key为alias，value为具体查询语句
	 */
	private final Map<String, String> with = new LinkedHashMap<>();
	private LimitClause limit;

	/**
	 * 私有构造器
	 * 
	 * @param table
	 */
	private SelectBuilder(Table table) {
		this.masterTable = table;
	}

	/**
	 * and filter对象
	 * 
	 * @param filter filter过滤对象
	 * @return this
	 */
	public SelectBuilder and(Filter filter) {
		if (filter != null) {
			BuildFilterSql bfs = BaseFilterSqlBuilder.from(filter).build();
			if (!CollectionUtils.isEmpty(bfs.getRequireJoins())) {
				for (Table table : bfs.getRequireJoins()) {
					getJoins().add(JoinBuilder.from(masterTable).leftJoin(table)
							.on(JoinCondition.equals("user_id", "user_id")).build());
				}
			}
			return and(bfs.getSql());
		}
		return this;
	}

	/**
	 * and sql片段
	 * 
	 * @param filterSql 过滤sql片段
	 * @return this
	 */
	public SelectBuilder and(String filterSql) {
		if (StringUtils.hasText(filterSql)) {
			this.whereSb.append(" AND (" + filterSql + ") ");
		}
		return this;
	}

	/**
	 * 构建方法
	 * 
	 * @return 查询sql
	 */
	public String build() {
		if (selects.size() == 0) {
			return SqlFragments.EMPTY_STRING;
		}
		StringBuilder sqlBuilder = new StringBuilder();
		if (!with.isEmpty()) {
			// with部分
			sqlBuilder.append("WITH ");
			int idx = 0;
			for (Entry<String, String> kv : with.entrySet()) {
				if (idx > 0) {
					sqlBuilder.append(",");
				}
				sqlBuilder.append(kv.getKey());
				sqlBuilder.append(SqlFragments.AS);
				sqlBuilder.append("(");
				sqlBuilder.append(kv.getValue());
				sqlBuilder.append(")");
				idx++;
			}
		}
		// select部分
		sqlBuilder.append(SqlFragments.SELECT);
		List<String> selectColumns = selects.stream().map(c -> c.toSql()).collect(Collectors.toList());
		sqlBuilder.append(String.join(",", selectColumns));
		sqlBuilder.append(SqlFragments.FROM);
		sqlBuilder.append(masterTable.toSql());
		for (Join join : getJoins()) {
			sqlBuilder.append(join.toSql());
		}
		if (whereSb.length() > 0) {
			sqlBuilder.append(SqlFragments.WHERE);
			sqlBuilder.append(whereSb.toString().substring(4));
		}
		// GROUP BY 和 GROUP BY GROUPING SETS互斥，优先使用GROUPING SETS
		if (groupingSets.size() > 0) {
			sqlBuilder.append(SqlFragments.GROUP_BY_GROUPING_SETS);
			sqlBuilder.append("(");
			for (int i = 0; i < groupingSets.size(); i++) {
				if (i > 0)
					sqlBuilder.append(",");
				sqlBuilder.append("(");
				sqlBuilder.append(groupingSets.get(i));
				sqlBuilder.append(")");
			}
			sqlBuilder.append(")");
		} else if (groupBy.size() > 0) {
			sqlBuilder.append(SqlFragments.GROUP_BY);
			for (int i = 0; i < groupBy.size(); i++) {
				if (i > 0)
					sqlBuilder.append(",");
				sqlBuilder.append(groupBy.get(i).toSql());
			}
		}
		if (orderBy.size() > 0) {
			sqlBuilder.append(SqlFragments.ORDER_BY);
			for (int i = 0; i < orderBy.size(); i++) {
				if (i > 0)
					sqlBuilder.append(",");
				sqlBuilder.append(orderBy.get(i).toSql());
			}
		}
		if (limit != null && limit.isValid()) {
			sqlBuilder.append(limit.toSql());
		}
		return sqlBuilder.toString();
	}

	public List<Join> getJoins() {
		return joins;
	}

	/**
	 * 获取查询字段列表
	 * 
	 * @return
	 */
	public List<SelectColumn> getSelects() {
		return this.selects;
	}

	/**
	 * 聚合条件
	 * 
	 * @param expression 聚合表达式
	 * @return this
	 */
	public SelectBuilder groupBy(String expression) {
		if (!StringUtils.hasText(expression)) {
			throw new RuntimeException("分组字段不能为空");
		}
		this.groupBy.add(new GroupByColumn(expression));
		return this;
	}

	/**
	 * 聚合条件
	 * 
	 * @param expression 聚合表达式
	 * @param alias      别名
	 * @return this
	 */
	public SelectBuilder groupBy(String expression, String alias) {
		if (!StringUtils.hasText(expression)) {
			throw new RuntimeException("分组字段不能为空");
		}
		this.groupBy.add(new GroupByColumn(expression, alias));
		return this;
	}

	/**
	 * 
	 * 
	 * @param expression 聚合表达式
	 * @return this
	 */
	public SelectBuilder groupByGroupingSets(String... expressionSets) {
		if (expressionSets == null || expressionSets.length == 0) {
			throw new RuntimeException("分组字段不能为空");
		}
		this.groupingSets.add(String.join(",", expressionSets));
		return this;
	}

	/**
	 * 连接
	 * 
	 * @param join join对象
	 * @return this
	 */
	public SelectBuilder join(Join join) {
		getJoins().add(join);
		return this;
	}

	/**
	 * 限制行数
	 * 
	 * @param limit 行数
	 * @return
	 */
	public SelectBuilder limit(int limit) {
		if (limit > 0) {
			this.limit = new LimitClause(limit);
		}
		return this;
	}

	/**
	 * 限制行数
	 * 
	 * @param limit 行数
	 * @return
	 */
	public SelectBuilder limitBy(int limit, GroupByColumn... columns) {
		if (limit > 0) {
			this.limit = new LimitClause(limit, Arrays.asList(columns));
		}
		return this;
	}

	/**
	 * 排序
	 * 
	 * @param expression 排序表达式
	 * @return this
	 */
	public SelectBuilder orderBy(String expression) {
		if (!StringUtils.hasText(expression)) {
			throw new RuntimeException("排序字段不能为空");
		}
		this.orderBy.add(new OrderByColumn(expression, SortType.ASC));
		return this;
	}

	/**
	 * 排序
	 * 
	 * @param expression 排序表达式
	 * @param alias      别名
	 * @return this
	 */
	public SelectBuilder orderBy(String expression, String alias) {
		if (!StringUtils.hasText(expression)) {
			throw new RuntimeException("排序字段不能为空");
		}
		this.orderBy.add(new OrderByColumn(expression, alias, SortType.ASC));
		return this;
	}

	/**
	 * 排序
	 * 
	 * @param expression 排序表达式
	 * @return this
	 */
	public SelectBuilder orderByDesc(String expression) {
		if (!StringUtils.hasText(expression)) {
			throw new RuntimeException("排序字段不能为空");
		}
		this.orderBy.add(new OrderByColumn(expression, SortType.DESC));
		return this;
	}

	/**
	 * 排序
	 * 
	 * @param expression 排序表达式
	 * @param alias      别名
	 * @return this
	 */
	public SelectBuilder orderByDesc(String expression, String alias) {
		if (!StringUtils.hasText(expression)) {
			throw new RuntimeException("排序字段不能为空");
		}
		this.orderBy.add(new OrderByColumn(expression, alias, SortType.DESC));
		return this;
	}

	/**
	 * 选择多列
	 * 
	 * @param columns 列集合
	 * @return this
	 */
	public SelectBuilder select(Collection<SelectColumn> columns) {
		if (columns != null && columns.size() > 0) {
			for (SelectColumn column : columns) {
				this.selects.add(column);
			}
		}
		return this;
	}

	/**
	 * 选择多列
	 * 
	 * @param columns 列集合
	 * @return this
	 */
	public SelectBuilder select(SelectColumn... columns) {
		if (columns != null && columns.length > 0) {
			for (SelectColumn column : columns) {
				this.selects.add(column);
			}
		}
		return this;
	}

	/**
	 * 选择多列
	 * 
	 * @param columns 列集合
	 * @return this
	 */
	public SelectBuilder select(String... columns) {
		if (columns != null && columns.length > 0) {
			for (String column : columns) {
				this.selects.add(new SelectColumn(column));
			}
		}
		return this;
	}

	/**
	 * 选择列
	 * 
	 * @param expression 列表达式
	 * @return this
	 */
	public SelectBuilder select(String expression) {
		if (!StringUtils.hasText(expression)) {
			throw new RuntimeException("选取字段不能为空");
		}
		this.selects.add(new SelectColumn(expression));
		return this;
	}

	/**
	 * 选择列
	 * 
	 * @param expression 列表达式
	 * @param alias      列别名
	 * @return this
	 */
	public SelectBuilder select(String expression, String alias) {
		if (!StringUtils.hasText(expression)) {
			throw new RuntimeException("选取字段不能为空");
		}
		this.selects.add(new SelectColumn(expression, alias));
		return this;
	}

	/**
	 * with语句
	 * 
	 * @param expression 查询表达式
	 * @param alias      别名
	 * @return this
	 */
	public SelectBuilder with(String expression, String alias) {
		assert expression != null;
		this.with.put(alias, expression);
		return this;
	}

	/**
	 * 构建本查询，以此为基础构建新查询
	 * 
	 * @param alias 集合别名
	 * @return 外包一层的SelectBuilder
	 */
	public SelectBuilder wrap(String alias) {
		return SelectBuilder.from(new DbCollection(this.build(), alias));
	}

	/**
	 * 构建本查询，以此为基础构建新查询
	 * 
	 * @param alias   集合别名
	 * @param selects 新查询中选择的字段
	 * @return 外包一层的SelectBuilder
	 */
	public SelectBuilder wrap(String alias, SelectColumn... selects) {
		return wrap(alias).select(selects);
	}

	/**
	 * 构建本查询，以此为基础构建新查询
	 * 
	 * @param alias   集合别名
	 * @param selects 新查询中选择的字段
	 * @return 外包一层的SelectBuilder
	 */
	public SelectBuilder wrap(String alias, String... selects) {
		return wrap(alias).select(selects);
	}

	/**
	 * 构建本查询，以此为基础构建新查询，选择所有字段
	 * 
	 * @param alias 集合别名
	 * @return 外包一层的SelectBuilder
	 */
	public SelectBuilder wrapAll(String alias) {
		return SelectBuilder.from(new DbCollection(this.build(), alias))
				.select(this.selects.stream()
						.map(sc -> StringUtils.hasText(sc.getAlias()) ? sc.getAlias() : sc.getExpression())
						.toArray(String[]::new));
	}

	/**
	 * 构建本查询，以此为基础构建新查询，选择除指定字段外的字段
	 * 
	 * @param alias   集合别名
	 * @param excepts 除外的字段
	 * @return 外包一层的SelectBuilder
	 */
	public SelectBuilder wrapExcept(String alias, Collection<String> excepts) {
		return SelectBuilder.from(new DbCollection(this.build(), alias))
				.select(this.selects.stream()
						.filter(sc -> !excepts.contains(sc.getExpression()) && !excepts.contains(sc.getAlias()))
						.map(sc -> StringUtils.hasText(sc.getAlias()) ? sc.getAlias() : sc.getExpression())
						.toArray(String[]::new));
	}

}
