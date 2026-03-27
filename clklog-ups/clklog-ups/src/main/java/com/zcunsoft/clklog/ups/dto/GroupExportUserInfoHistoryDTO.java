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

package com.zcunsoft.clklog.ups.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.zcunsoft.clklog.ups.util.TimestampGMT8ConvertToUTC;

import java.sql.Timestamp;

public class GroupExportUserInfoHistoryDTO {
    @ExcelProperty(value="分群更新时间", converter = TimestampGMT8ConvertToUTC.class)
    private Timestamp baseTime;
    @ExcelProperty("业务系统用户ID")
    private String loginId;
    @ExcelProperty("用户ID")
    private String userId;
    @ExcelProperty("分群名称")
    private String value;

    public String getLoginId() {
        return loginId;
    }

    public void setLoginId(String loginId) {
        this.loginId = loginId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public Timestamp getBaseTime() {
        return baseTime;
    }

    public void setBaseTime(Timestamp baseTime) {
        this.baseTime = baseTime;
    }
}
