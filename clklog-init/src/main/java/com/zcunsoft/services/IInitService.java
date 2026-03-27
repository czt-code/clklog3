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

package com.zcunsoft.services;


/**
 * 初始化服务.
 */
public interface IInitService {

    /**
     * 初始化数据库.
     *
     * @return true:成功,false:失败
     */
    boolean initDb();

    /**
     * 统计指定日期范围的历史数据.
     *
     * @return true:成功,false:失败
     */
    boolean calcHistory();

    /**
     * 依次执行一遍统计脚本,
     */
    void runOnceRound();
}
