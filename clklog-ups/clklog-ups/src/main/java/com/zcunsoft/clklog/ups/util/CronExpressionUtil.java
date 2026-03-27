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

public class CronExpressionUtil {

    public static String getCron(String frequency,String frequencyTime,String frequencyValue){
        Integer h = 0;
        Integer m = 0;
        Integer s = 0;
        if (StringUtils.isNotBlank(frequencyTime)) {
            String[] arr = StringUtils.split(frequencyTime, ":");
            if (arr.length == 2) {
                h = Integer.valueOf(arr[0]);
                m = Integer.valueOf(arr[1]);
            }
            if (arr.length == 3) {
                h = Integer.valueOf(arr[0]);
                m = Integer.valueOf(arr[1]);
                s = Integer.valueOf(arr[2]);
            }
        }
        String valueStr = "*";
        if(StringUtils.isNotBlank(frequencyValue)){
            valueStr = StringUtils.replace(frequencyValue, " ", "");
        }
        if("天".equals(frequency)){
            return String.format("%s %s %s * * ?", s, m, h);
        }else if("月".equals(frequency)){
            return String.format("%s %s %s %s * ?", s, m, h, valueStr);
        }else if("周".equals(frequency)){
            //0 0 18 ? * SUN,MON,TUE,WED,THU,FRI,SAT
            //0 0 18 ? * 1,2,3,4,5,6
            return String.format("%s %s %s ? * %s", s, m, h, valueStr);
        }
        return null;
    }

//    public static void main(String[] args) {
//        UserTag userTag=new UserTag();
//        userTag.setUpdateType(UpdateType.AUTO.getName());
//        userTag.setFrequency("天");
//        userTag.setFrequencyTime("15:20:30");
//        String cronExpression = getCron(userTag);
//        System.out.println(cronExpression);
//    }

}
