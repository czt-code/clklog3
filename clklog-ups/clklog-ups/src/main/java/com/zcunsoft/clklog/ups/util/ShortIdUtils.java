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

import java.util.Random;

/**
 * 短Id工具类
 */

public final class ShortIdUtils {

    /**
     * 默认随机字母表，使用URL安全的Base64字符
     */
    private static final char[] DEFAULT_ALPHABET = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ".toCharArray();

    public static String genId() {
        return NanoId.randomNanoId((Random)null, DEFAULT_ALPHABET, 8);
    }

    private ShortIdUtils() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
//    public static void main(String[] args) {
//        Map<Object, Object> of = new HashMap<>();
//        for (int i = 0; i < 100000 ;i++) {
//            String s = genId();
//            Object put = of.put(s, "1");
//            if (null != put) {
//                System.out.println(s);
//            }
//        }
//        System.out.println(of.keySet().size());
//    }
}
