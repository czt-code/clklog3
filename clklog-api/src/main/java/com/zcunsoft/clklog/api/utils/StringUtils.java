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

package com.zcunsoft.clklog.api.utils;

/**
 * 字符串处理工具
 */
public class StringUtils {

	/**
	 * 下划线转驼峰命名
	 *
	 * @param str 字符串
	 * @return 驼峰字符串
	 */
	public static String toUnderScoreCase(String str) {
	   if (str == null) {
	       return null;
	   }
	   StringBuilder sb = new StringBuilder();
	   // 前置字符是否大写
	   boolean preCharIsUpperCase = true;
	   // 当前字符是否大写
	   boolean curreCharIsUpperCase = true;
	   // 下一字符是否大写
	   boolean nexteCharIsUpperCase = true;
	   for (int i = 0; i < str.length(); i++) {
	       char c = str.charAt(i);
	       if (i > 0) {
	           preCharIsUpperCase = Character.isUpperCase(str.charAt(i - 1));
	       } else {
	           preCharIsUpperCase = false;
	       }

	       curreCharIsUpperCase = Character.isUpperCase(c);

	       if (i < (str.length() - 1)) {
	           nexteCharIsUpperCase = Character.isUpperCase(str.charAt(i + 1));
	       }

	       if (preCharIsUpperCase && curreCharIsUpperCase && !nexteCharIsUpperCase) {
	           sb.append("_");
	       } else if ((i != 0 && !preCharIsUpperCase) && curreCharIsUpperCase) {
	           sb.append("_");
	       }
	       sb.append(Character.toLowerCase(c));
	   }

	   return sb.toString();
	}

	public static String trimSpecificCharacter(String str, char[] characters) {
		int start = 0;
		int end = str.length();

		while (start < end && containsCharacter(str.charAt(start), characters)) {
			start++;
		}

		while (end > start && containsCharacter(str.charAt(end - 1), characters)) {
			end--;
		}

		return str.substring(start, end);
	}

	private static boolean containsCharacter(char ch, char[] characters) {
		for (char c : characters) {
			if (ch == c) {
				return true;
			}
		}
		return false;
	}

}
