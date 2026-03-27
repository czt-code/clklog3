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

import com.zcunsoft.clklog.common.utils.StringUtils;
import com.zcunsoft.clklog.ups.util.ValueTypeMapDBTypeUtil;

import java.util.ArrayList;
import java.util.List;

public class UserPortraitTagItemWithValueDTO {
    private String tableName;
    private String displayName;

    private List<UserPortraitTagAndValueDTO> tagValues = new ArrayList<>();

//    private String type;

    public String getType() {
        if(StringUtils.startsWith(tableName, ValueTypeMapDBTypeUtil.USER_TAG)){
            return "tag";
        }
        if(StringUtils.startsWith(tableName, ValueTypeMapDBTypeUtil.USER_GROUP)){
            return "group";
        }
        return null;
    }

    public UserPortraitTagItemWithValueDTO() {
    }

    public UserPortraitTagItemWithValueDTO(String tableName) {
        this.tableName = tableName;
    }

    public String getTableName() {
        return tableName;
    }

    public void setTableName(String tableName) {
        this.tableName = tableName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public List<UserPortraitTagAndValueDTO> getTagValues() {
        return tagValues;
    }

    public void setTagValues(List<UserPortraitTagAndValueDTO> tagValues) {
        this.tagValues = tagValues;
    }
}
