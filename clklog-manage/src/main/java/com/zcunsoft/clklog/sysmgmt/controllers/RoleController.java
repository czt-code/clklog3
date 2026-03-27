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

import com.zcunsoft.clklog.sysmgmt.dto.CommonIdDTO;
import com.zcunsoft.clklog.sysmgmt.dto.ListWithTotalCount;
import com.zcunsoft.clklog.sysmgmt.dto.RoleDTO;
import com.zcunsoft.clklog.sysmgmt.dto.RoleQueryDTO;
import com.zcunsoft.clklog.sysmgmt.models.request.*;
import com.zcunsoft.clklog.sysmgmt.models.response.ResponseBase;
import com.zcunsoft.clklog.sysmgmt.services.IRoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 角色管理.
 */
@RestController
@RequestMapping(path = "/role")
@Tag(name = "角色管理", description = "角色管理")
public class RoleController {
    @Resource
    IRoleService roleService;

    @Operation(summary = "获取角色信息")
    @ResponseBody
    @RequestMapping(path = "/get", method = RequestMethod.POST)
    public ResponseBase<RoleDTO> get(@RequestBody RoleGetModel roleGetModel) {
        return roleService.get(roleGetModel.getRoleId());
    }

    @Operation(summary = "添加角色")
    @ResponseBody
    @RequestMapping(path = "/add", method = RequestMethod.POST)
    public ResponseBase<CommonIdDTO> add(@RequestBody RoleAddModel roleAddModel) {
        return roleService.add(roleAddModel);
    }

    @Operation(summary = "编辑角色")
    @ResponseBody
    @RequestMapping(path = "/edit", method = RequestMethod.POST)
    public ResponseBase<Boolean> edit(@RequestBody RoleEditModel roleEditModel) {
        return roleService.edit(roleEditModel);
    }

    @Operation(summary = "删除角色")
    @ResponseBody
    @RequestMapping(path = "/delete", method = RequestMethod.POST)
    public ResponseBase<Boolean> delete(@RequestBody RoleDeleteModel roleDeleteModel) {
        return roleService.delete(roleDeleteModel.getRoleId());
    }

    @Operation(summary = "获取角色列表（分页）")
    @RequestMapping(path = "/getlistpage", method = RequestMethod.POST)
    public ResponseBase<ListWithTotalCount<RoleDTO>> getListPage(@RequestBody RoleQueryDTO queryReq) {
        return roleService.getRolePageList(queryReq);
    }

    @Operation(summary = "获取所有角色供选择（不分页）")
    @RequestMapping(path = "/getlist", method = RequestMethod.POST)
    public ResponseBase<List<RoleDTO>> getList(@RequestBody RoleGetListModel roleGetListModel) {
        return roleService.getRoleList(roleGetListModel);
    }
}
