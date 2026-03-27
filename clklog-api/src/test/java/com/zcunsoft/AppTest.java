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

package com.zcunsoft;

import com.zcunsoft.clklog.api.utils.TimeUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.DynamicTest.dynamicTest;

/**
 * Unit test for simple App.
 */
public class AppTest {
    @TestFactory
    Collection<DynamicTest> dynamicTestsFromCollection() {

        List<DynamicTest> dynamicTestList = new ArrayList<>();


        //test week
        long[] weekFrame = TimeUtils.getCurrentWeekTimeFrame(Timestamp.valueOf("2023-06-20 00:00:00"));
        long[] targetWeekArr = new long[]{getTimestamp("2023-06-19"), getTimestamp("2023-06-25")};
        long[] resultWeekArr = new long[]{weekFrame[0], weekFrame[1]};
        dynamicTestList.add(dynamicTest("test week frame", () -> Assertions.assertArrayEquals(targetWeekArr, resultWeekArr, "ok")));

        //test month
        long[] monthFrame = TimeUtils.getCurrentMonthTimeFrame(Timestamp.valueOf("2023-06-20 00:00:00"));
        long[] targetMonthArr = new long[]{getTimestamp("2023-06-01"), getTimestamp("2023-06-30")};
        long[] resultMonthArr = new long[]{monthFrame[0], monthFrame[1]};
        dynamicTestList.add(dynamicTest("test month frame", () -> Assertions.assertArrayEquals(targetMonthArr, resultMonthArr, "ok")));

        //test year
        long[] yearFrame = TimeUtils.getCurrentYearTimeFrame(Timestamp.valueOf("2023-06-20 00:00:00"));
        long[] targetYearArr = new long[]{getTimestamp("2023-01-01"), getTimestamp("2023-12-31")};
        long[] resultYearArr = new long[]{yearFrame[0], yearFrame[1]};
        dynamicTestList.add(dynamicTest("test year frame", () -> Assertions.assertArrayEquals(targetYearArr, resultYearArr, "ok")));

        return dynamicTestList;
    }

    private long getTimestamp(String time) {
        return Timestamp.valueOf(time + " 00:00:00").getTime();
    }
}
