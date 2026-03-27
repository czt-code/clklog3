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

package com.zcunsoft.clklog.common.model;


/**
 * 基本响应
 */
public class ResponseBaseSlim {
    /**
     * 结果错误代码.
     */
    private int code = 200;

    /**
     * 描述.
     */
    private String msg = "操作成功";


    /**
     * 初始化.
     */
    public ResponseBaseSlim() {

    }

    /**
     * 初始化.
     *
     * @param code 错误代码
     * @param msg  错误信息
     */
    public ResponseBaseSlim(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    /**
     * 获取 错误代码.
     *
     * @return 错误代码
     */
    public int getCode() {
        return code;
    }

    /**
     * 设置 错误代码.
     *
     * @param code 错误代码
     */
    public void setCode(int code) {
        this.code = code;
    }

    /**
     * 获取 错误信息.
     *
     * @return 错误信息
     */
    public String getMsg() {
        return msg;
    }

    /**
     * 设置 错误信息.
     *
     * @param msg 错误信息
     */
    public void setMsg(String msg) {
        this.msg = msg;
    }

}
