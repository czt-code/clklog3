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

package com.zcunsoft.clklog.sql.utils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.util.StringUtils;

import com.zcunsoft.clklog.sql.enums.SqlConsts;

/**
 * json类型事件存储
 * 
 * @author cheng
 *
 */
public class JsonEventStorage implements EventStorage {

	private static final String PROPERTY_REGEX = "\\$\\{([a-zA-Z0-9_]+\\.)?(ep|up)_([$a-zA-Z][a-zA-Z0-9_]+)(:[a-zA-Z0-9_\\(\\)]+)?\\}";

	@Override
	public String bind(String sql, String projectName) {
		return replaceJsonPropery(sql.replace(PLACEHOLDER_LOG_EVENT, SqlConsts.TB_LOG_EVENT)
				.replace(PLACEHOLDER_LOG_USER, SqlConsts.TB_LOG_USER));
	}

	@Override
	public String type() {
		return "json";
	}

	/**
	 * 替换自定义属性占位符为json.属性名方式
	 * 
	 * @param input
	 * @return
	 */
	private String replaceJsonPropery(String input) {
		Pattern pattern = Pattern.compile(PROPERTY_REGEX);
		Matcher matcher = pattern.matcher(input);

		StringBuffer result = new StringBuffer();
		while (matcher.find()) {
			String column = "ep".equals(matcher.group(2)) ? "event_prop" : "user_prop";
			String collectionAlias = StringUtils.hasText(matcher.group(1)) ? matcher.group(1) : "";
			if (matcher.group(4) == null) {
				matcher.appendReplacement(result, Matcher
						.quoteReplacement(String.format("%s%s.`%s`", collectionAlias, column, matcher.group(3))));
			} else {
				String castType = matcher.group(4).substring(1);
				if (SAFE_DATETIME.equals(castType)) {
					matcher.appendReplacement(result,
							Matcher.quoteReplacement(
									String.format("toDateTime64OrZero(CAST(%s%s.`%s` AS  Nullable(String)))",
											collectionAlias, column, matcher.group(3))));
				} else {
					matcher.appendReplacement(result, Matcher.quoteReplacement(String.format("CAST(%s%s.`%s` AS %s)",
							collectionAlias, column, matcher.group(3), matcher.group(4).substring(1))));
				}
			}
		}
		matcher.appendTail(result); // 添加剩余部分
		return result.toString();
	}

}
