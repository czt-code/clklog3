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

package com.zcunsoft.clklog.processing.util;

import java.sql.Timestamp;
import java.util.Calendar;

/**
 * 时间处理工具.
 */
public class TimeUtils {
    /**
     * 获取指定时间所在周起始范围.
     *
     * @param timestamp 指定时间
     * @return 周起始范围的时间戳
     */
    public static long[] getCurrentWeekTimeFrame(Timestamp timestamp) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(timestamp);
        //start of the week
        if (calendar.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY) {
            calendar.add(Calendar.DAY_OF_YEAR, -1);
        }
        calendar.add(Calendar.DAY_OF_WEEK, -(calendar.get(Calendar.DAY_OF_WEEK) - 2));
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        long startTime = calendar.getTimeInMillis();

        //end of the week
        calendar.add(Calendar.DAY_OF_WEEK, 6);
        long endTime = calendar.getTimeInMillis();
        return new long[]{startTime, endTime};
    }

    public static long getCurrent() {
        return Calendar.getInstance().getTimeInMillis();
    }

    public static String getFirstDayOfMonth(String date) {
        return date.substring(0, 8) + "01";
    }
}
