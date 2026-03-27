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

package com.zcunsoft.clklog.sysmgmt.models.response;

import com.zcunsoft.clklog.sysmgmt.models.enums.ErrorCode;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 响应基类
 */
@Schema(description = "响应基类")
public class ResponseBase<T> {
    /**
     * 结果编码
     */
    @Schema(description = "结果编码", required = true, example = "0")
    private ErrorCode code;
    /**
     * 结果信息
     */
    @Schema(description = "结果信息", required = true, example = "成功")
    private String msg;

    /**
     * 结果数据
     */
    @Schema(description = "结果数据", required = true)
    private T data;

    public ResponseBase(ErrorCode code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    public ErrorCode getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }

    public T getData() {
        return data;
    }
}
