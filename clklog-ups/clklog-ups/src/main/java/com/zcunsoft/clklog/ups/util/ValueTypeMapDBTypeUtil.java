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

package com.zcunsoft.clklog.ups.util;

import com.zcunsoft.clklog.common.utils.StringUtils;

public class ValueTypeMapDBTypeUtil {
    public static String PORTRAIT_MATCH_JSON="{\"value\":\"%s\"}";
    public static String USER_TAG="user_tag_";
    public static String USER_GROUP="user_group_";
    public static String USER_PORTRAIT="user_portrait_";

    public static String getMapType(String inputType) {
        if (StringUtils.isEmpty(inputType)) {
            return "String";
        }
        if ("String".equalsIgnoreCase(inputType)) {
            return "String";
        }
        return "String";
    }

    public static boolean isString(String inputType) {
        if ("String".equalsIgnoreCase(inputType)) {
            return true;
        }
        return false;
    }

    public static boolean isDateTime(String inputType) {
        if ("Datetime".equalsIgnoreCase(inputType)) {
            return true;
        }
        return false;
    }

    public static boolean isNumber(String inputType) {
        if ("Number".equalsIgnoreCase(inputType)) {
            return true;
        }
        return false;
    }

    public static boolean isBoolean(String inputType) {
        if ("Boolean".equalsIgnoreCase(inputType)||"bool".equalsIgnoreCase(inputType)) {
            return true;
        }
        return false;
    }

    public static String portraitMatchJson(Long saved) {
        return String.format(PORTRAIT_MATCH_JSON, saved);
    }

//    public static void main(String[] args) {
//        String string = portraitMatchJson(5678l);
//        System.out.println(string);
//    }
}
