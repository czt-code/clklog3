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

package com.zcunsoft.clklog.ups.rpc.common;

public class JobRpcResult {
    private JobRpcStatus status;
    private String msg;

    public JobRpcResult() {
    }

    public static JobRpcResult error(String msg){
        JobRpcResult r = new JobRpcResult();
        r.setStatus(JobRpcStatus.Error);
        r.setMsg(msg);
        return r;
    }

    public static JobRpcResult success(){
        JobRpcResult r = new JobRpcResult();
        r.setStatus(JobRpcStatus.Finish);
        r.setMsg("完成");
        return r;
    }

    public JobRpcStatus getStatus() {
        return status;
    }

    public void setStatus(JobRpcStatus status) {
        this.status = status;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }
}
