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

package com.zcunsoft.util;


import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.TimeZone;

/**
 * 时间处理工具.
 */
public class TimeUtils {

    private static ThreadLocal<DateFormat> yMdFORMAT = ThreadLocal.withInitial(() -> new SimpleDateFormat("yyyy-MM-dd"));

    /**
     * 获取指定时间戳所在周起始范围的时间戳
     *
     * @param timestamp 时间戳
     * @return 周起始范围的时间戳
     */
    public static long[] getCurrentWeekTimeFrame(Timestamp timestamp) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(timestamp);
        // start of the week
        if (calendar.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY) {
            calendar.add(Calendar.DAY_OF_YEAR, -1);
        }
        calendar.add(Calendar.DAY_OF_WEEK, -(calendar.get(Calendar.DAY_OF_WEEK) - 2));
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        long startTime = calendar.getTimeInMillis();

        // end of the week
        calendar.add(Calendar.DAY_OF_WEEK, 6);
        long endTime = calendar.getTimeInMillis();
		return new long[] { startTime, endTime };
    }

    /**
     * 获取指定时间戳所在月起始范围的时间戳
     *
     * @param timestamp 时间戳
     * @return 月起始范围的时间戳
     */
    public static long[] getCurrentMonthTimeFrame(Timestamp timestamp) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(timestamp);
        // start of the month
        calendar.set(Calendar.DATE, 1);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        long startTime = calendar.getTimeInMillis();

        // end of the month
        calendar.add(Calendar.MONTH, 1);
        calendar.add(Calendar.DATE, -1);
        long endTime = calendar.getTimeInMillis();

		return new long[] { startTime, endTime };
    }

    public static long[] getCurrentTimeUtils(String timeType, Timestamp time, Timestamp systemStartDate) {
        // 获取当前日期和时间
        Calendar calendar = Calendar.getInstance(TimeZone.getDefault());
        if (time != null) {
            calendar.setTimeInMillis(time.getTime());
        }
        // 设置周一是一周的开始
        calendar.setFirstDayOfWeek(Calendar.MONDAY);
        long startTime = calendar.getTimeInMillis();
        long endTime = calendar.getTimeInMillis();
        if ("currentWeek".equals(timeType)) {
            // 获取当前周的周一时间
            calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
            startTime = calendar.getTimeInMillis();
            // 获取当前周的周日时间
            calendar.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY);
            endTime = calendar.getTimeInMillis();
        } else if ("previousWeek".equals(timeType)) {
            // 获取上周的周一日期和时间
            calendar.add(Calendar.WEEK_OF_YEAR, -1); // 减去1周
            calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
            startTime = calendar.getTimeInMillis();
            // 获取上周的周日日期和时间
            calendar.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY);
            endTime = calendar.getTimeInMillis();
        } else if ("currentMonth".equals(timeType)) {
            // 获取当前月的第一天日期和时间
            calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMinimum(Calendar.DAY_OF_MONTH));
            startTime = calendar.getTimeInMillis();

            // 获取当前月的最后一天日期和时间
            calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH));
            endTime = calendar.getTimeInMillis();
        } else if ("previousMonth".equals(timeType)) {
            calendar.add(Calendar.MONTH, -1); // 减去1个月

            // 获取上月的第一天日期和时间
            calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMinimum(Calendar.DAY_OF_MONTH));
            startTime = calendar.getTimeInMillis();

            // 获取上月的最后一天日期和时间
            calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH));
            endTime = calendar.getTimeInMillis();
        } else if ("currentYear".equals(timeType)) {
            // 获取当前年的第一天日期和时间
            calendar.set(Calendar.DAY_OF_YEAR, calendar.getActualMinimum(Calendar.DAY_OF_YEAR));
            startTime = calendar.getTimeInMillis();

            // 获取当前年的最后一天日期和时间
            calendar.set(Calendar.DAY_OF_YEAR, calendar.getActualMaximum(Calendar.DAY_OF_YEAR));
            endTime = calendar.getTimeInMillis();
        } else if ("previousYear".equals(timeType)) {
            calendar.add(Calendar.YEAR, -1); // 减去1年

            // 获取上年的第一天日期和时间
            calendar.set(Calendar.DAY_OF_YEAR, calendar.getActualMinimum(Calendar.DAY_OF_YEAR));
            startTime = calendar.getTimeInMillis();

            // 获取上年的最后一天日期和时间
            calendar.set(Calendar.DAY_OF_YEAR, calendar.getActualMaximum(Calendar.DAY_OF_YEAR));
            endTime = calendar.getTimeInMillis();
        } else if ("all".equals(timeType)) {
            // 获取当前日期和时间
            startTime = systemStartDate.getTime();
            endTime = calendar.getTimeInMillis();
        }
		return new long[] { startTime, endTime };
    }


    public static long getNow(int statInterval) {
        long now = System.currentTimeMillis();
        long before5min = now - statInterval;
        String dateOfBefore5min = yMdFORMAT.get().format(new Timestamp(before5min));
        String today = yMdFORMAT.get().format(new Timestamp(now));
        /* stat_interval毫秒前的日期与当前日期不同时，计算stat_interval毫秒前的日期情况，以此解决跨天时前一天的最后stat_interval分钟数据的统计缺失问题 */
        if (!dateOfBefore5min.equalsIgnoreCase(today)) {
            now = before5min;
        }
        return now;
    }

    /**
     * @return long
     */
    public static long getEndTimeTs(int statInterval, List<String> calcDateScope) {
        long endTimeTs;
        if (calcDateScope.get(1).equalsIgnoreCase("-")) {
            endTimeTs = getNow(statInterval);
        } else {
            endTimeTs = Timestamp.valueOf(calcDateScope.get(1) + " 00:00:00").getTime();
        }
        return endTimeTs;
    }

}
