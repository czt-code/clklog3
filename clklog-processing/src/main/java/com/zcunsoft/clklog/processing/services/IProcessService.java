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

package com.zcunsoft.clklog.processing.services;

import com.zcunsoft.clklog.processing.model.LogBean;
import com.zcunsoft.clklog.processing.model.RawMessage;
import com.zcunsoft.clklog.processing.model.Region;
import com.zcunsoft.clklog.processing.model.User;

import java.util.List;

/**
 * 接收服务接口.
 */
public interface IProcessService {

    /**
     * 分析客户端IP所属的地域信息.
     *
     * @param clientIp 客户端IP
     * @return 地域信息
     */
    Region analysisRegionFromIp(String clientIp);

    /**
     * 基于IP2Location分析客户端IP所属的地域信息.
     *
     * @param clientIp 客户端IP
     * @return 地域信息
     */
    Region analysisRegionFromIpBaseOnIp2Loc(String clientIp);

    /**
     * 分析日志.
     *
     * @param rawMessage 请求数据模型
     * @return 日志列表
     */
    List<LogBean> analysisData(RawMessage rawMessage);

    /**
     * 保存数据到Clickhouse
     *
     * @param rawMessageList 请求数据模型列表
     */
    void saveToClickHouse(List<RawMessage> rawMessageList);

    /**
     * 保存用户数据
     *
     * @param userList 用户列表
     */
    void saveUser(List<User> userList);

    /**
     * 加载城市信息.
     */
    void loadCity();

    /**
     * 加载用户属性信息.
     */
    void loadUserPropertySetting();

    /**
     * 加载项目配置信息.
     */
    void loadProjectSetting();

    /**
     * 加载事件信息
     */
    void loadEventSetting();

    /**
     * 加载手机型号品牌信息
     */
    void loadPhoneModelBrand();

    void processRawMessage(List<String> rawMessageList);
}
