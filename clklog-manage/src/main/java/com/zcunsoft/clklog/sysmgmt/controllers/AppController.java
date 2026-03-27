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

package com.zcunsoft.clklog.sysmgmt.controllers;

import com.zcunsoft.clklog.sysmgmt.dto.AppDTO;
import com.zcunsoft.clklog.sysmgmt.dto.AppQueryDTO;
import com.zcunsoft.clklog.sysmgmt.dto.CommonIdDTO;
import com.zcunsoft.clklog.sysmgmt.dto.ListWithTotalCount;
import com.zcunsoft.clklog.sysmgmt.models.request.AppAddModel;
import com.zcunsoft.clklog.sysmgmt.models.request.AppDeleteModel;
import com.zcunsoft.clklog.sysmgmt.models.request.AppEditModel;
import com.zcunsoft.clklog.sysmgmt.models.request.AppGetModel;
import com.zcunsoft.clklog.sysmgmt.models.response.ResponseBase;
import com.zcunsoft.clklog.sysmgmt.services.IAppService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 应用管理.
 */
@RestController
@RequestMapping(path = "/app")
@Tag(name = "应用管理", description = "应用管理")
public class AppController {
    @Resource
    IAppService appService;

    @Operation(summary = "获取应用信息")
    @ResponseBody
    @RequestMapping(path = "/get", method = RequestMethod.POST)
    public ResponseBase<AppDTO> get(@RequestBody AppGetModel appGetModel) {
        return appService.get(appGetModel.getAppId());
    }

    @Operation(summary = "添加应用")
    @ResponseBody
    @RequestMapping(path = "/add", method = RequestMethod.POST)
    public ResponseBase<CommonIdDTO> add(@RequestBody AppAddModel appAddModel) {
        return appService.add(appAddModel);
    }

    @Operation(summary = "编辑应用")
    @ResponseBody
    @RequestMapping(path = "/edit", method = RequestMethod.POST)
    public ResponseBase<Boolean> edit(@RequestBody AppEditModel appEditModel) {
        return appService.edit(appEditModel);
    }

    @Operation(summary = "删除应用")
    @ResponseBody
    @RequestMapping(path = "/delete", method = RequestMethod.POST)
    public ResponseBase<Boolean> delete(@RequestBody AppDeleteModel appDeleteModel) {
        return appService.delete(appDeleteModel.getAppId());
    }

    @Operation(summary = "获取应用列表")
    @RequestMapping(path = "/getlistpage", method = RequestMethod.POST)
    public ResponseBase<ListWithTotalCount<AppDTO>> getList(@RequestBody AppQueryDTO queryReq) {
        return appService.getAppPageList(queryReq);
    }
}
