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

package com.zcunsoft.clklog.manage.services;


import com.zcunsoft.clklog.manage.models.conf.ConfProperty;
import com.zcunsoft.clklog.manage.models.conf.ConfUpdate;
import com.zcunsoft.clklog.manage.models.enums.ConfUpdateType;

import java.util.List;

public interface IConfUpdateService {

    void addConfUpdate(String projectName, ConfUpdateType updateType, List<ConfProperty> confPropertyList);

    void handleConfUpdate();

    String dropPropOfProject(ConfUpdate confUpdate);

    String addPropOfProject(ConfUpdate confUpdate);

    String dropTableOfProject(String projectName);

    String createTableOfProject(String projectName);
}
