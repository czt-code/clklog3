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

import com.zcunsoft.clklog.sysmgmt.dto.*;
import com.zcunsoft.clklog.sysmgmt.models.request.*;
import com.zcunsoft.clklog.sysmgmt.models.response.ResponseBase;
import com.zcunsoft.clklog.sysmgmt.services.IMenuService;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 菜单管理.
 */
@RestController
@RequestMapping(path = "/menu")
@Tag(name = "菜单管理", description = "菜单管理")
public class MenuController {
    @Resource
    IMenuService menuService;

    @Operation(summary = "获取菜单信息")
    @ResponseBody
    @RequestMapping(path = "/get", method = RequestMethod.POST)
    public ResponseBase<MenuDTO> get(@RequestBody MenuGetModel menuGetModel) {
        return menuService.get(menuGetModel.getMenuId());
    }

    @Operation(summary = "添加菜单")
    @ResponseBody
    @RequestMapping(path = "/add", method = RequestMethod.POST)
    public ResponseBase<CommonIdDTO> add(@RequestBody MenuAddModel menuAddModel) {
        return menuService.add(menuAddModel);
    }

    @Operation(summary = "编辑菜单")
    @ResponseBody
    @RequestMapping(path = "/edit", method = RequestMethod.POST)
    public ResponseBase<Boolean> edit(@RequestBody MenuEditModel menuEditModel) {
        return menuService.edit(menuEditModel);
    }

    @Operation(summary = "删除菜单")
    @ResponseBody
    @RequestMapping(path = "/delete", method = RequestMethod.POST)
    public ResponseBase<Boolean> delete(@RequestBody MenuDeleteModel menuDeleteModel) {
        return menuService.delete(menuDeleteModel.getMenuId());
    }

    @Hidden
    @Operation(summary = "获取菜单列表")
    @RequestMapping(path = "/getlistpage", method = RequestMethod.POST)
    public ResponseBase<ListWithTotalCount<MenuDTO>> getList(@RequestBody MenuQueryDTO queryReq) {
        return menuService.getMenuPageList(queryReq);
    }

    @Operation(summary = "加载菜单")
    @RequestMapping(path = "/load", method = RequestMethod.POST)
    public ResponseBase<List<MenuTree>> load(@RequestBody MenuLoadModel menuLoadModel) {
        return menuService.load(menuLoadModel.getAppId());
    }
}
