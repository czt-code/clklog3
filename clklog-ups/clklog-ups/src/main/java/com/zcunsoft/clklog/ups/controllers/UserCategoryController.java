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

package com.zcunsoft.clklog.ups.controllers;


import com.zcunsoft.clklog.ups.domains.UserCategory;
import com.zcunsoft.clklog.ups.dto.CategoryTreeNodeDTO;
import com.zcunsoft.clklog.ups.dto.CommonIdDTO;
import com.zcunsoft.clklog.ups.models.request.*;
import com.zcunsoft.clklog.ups.models.response.ResponseBase;
import com.zcunsoft.clklog.ups.services.IUserCategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(path = "/category")
@Tag(name = "标签分类", description = "标签分类")
public class UserCategoryController {

    @Autowired
    private IUserCategoryService categoryService;

    @Operation(summary = "新增标签分类")
    @PostMapping("/add")
    public ResponseBase<CommonIdDTO> add(@RequestBody @Validated UserCategoryAddModel addRequest) {
        return categoryService.addOperation(addRequest);
    }

    @Operation(summary = "删除标签分类")
    @PostMapping("/delete")
    public ResponseBase<Boolean> delete(@RequestBody @Validated BaseIdsModel deleteRequest) {
        return categoryService.deleteOperation(deleteRequest);
    }

    @Operation(summary = "修改标签分类")
    @PostMapping("/edit")
    public ResponseBase<Boolean> edit(@RequestBody @Validated UserCategoryEditModel editRequest) {
        return categoryService.editOperation(editRequest);
    }

    @Operation(summary = "标签分类排序")
    @PostMapping("/drag")
    public ResponseBase<Boolean> drag(@RequestBody @Validated UserCategoryDragModel dragRequest) {
        return categoryService.dragOperation(dragRequest);
    }

    @Operation(summary = "查询标签分类")
    @PostMapping("/get")
    public ResponseBase<UserCategory> get(@RequestBody @Validated BaseIdModel getRequest) {
        return categoryService.getOneOperation(getRequest);
    }

	@Operation(summary = "获取标签分类")
    @PostMapping("/getList")
	public ResponseBase<List<UserCategory>> getList(@RequestBody UserCategoryQueryModel getRequest) {
        return categoryService.listOperation(getRequest);
	}

    @Operation(summary = "获取标签分类树及分类下的标签")
    @PostMapping("/getTreeList")
    public ResponseBase<List<CategoryTreeNodeDTO>> getTreeList(@RequestBody UserCategoryQueryModel getRequest) {
        return categoryService.listTreeOperation(getRequest);
    }

}
