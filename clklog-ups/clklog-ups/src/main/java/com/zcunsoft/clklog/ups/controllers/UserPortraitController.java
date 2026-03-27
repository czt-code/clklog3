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

import com.zcunsoft.clklog.common.utils.StringUtils;
import com.zcunsoft.clklog.ups.domains.UserGroup;
import com.zcunsoft.clklog.ups.domains.UserTag;
import com.zcunsoft.clklog.ups.dto.UserPortraitTagAndValueDTO;
import com.zcunsoft.clklog.ups.dto.UserPortraitTagItemWithValueDTO;
import com.zcunsoft.clklog.ups.models.enums.ErrorCode;
import com.zcunsoft.clklog.ups.models.request.UserTagAndValueQueryModel;
import com.zcunsoft.clklog.ups.models.response.ResponseBase;
import com.zcunsoft.clklog.ups.services.IClickhouseService;
import com.zcunsoft.clklog.ups.services.ICodeService;
import com.zcunsoft.clklog.ups.services.IUserGroupService;
import com.zcunsoft.clklog.ups.services.IUserTagService;
import com.zcunsoft.clklog.ups.util.ValueTypeMapDBTypeUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping(path = "/userPortrait")
@Tag(name = "个人用户画像", description = "个人用户画像")
public class UserPortraitController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Resource
    IClickhouseService clickhouseService;
    @Resource
    ICodeService codeService;
    @Resource
    IUserGroupService userGroupService;
    @Resource
    IUserTagService userTagService;

    @Operation(summary = "获取用户的全部标签或分群信息")
    @ResponseBody
    @RequestMapping(path = "/getTagValueList", method = RequestMethod.POST)
    public ResponseBase<Collection<UserPortraitTagItemWithValueDTO>> getUserPortraitTagValueList(
            @RequestBody UserTagAndValueQueryModel model) {
        ErrorCode code = ErrorCode.Failed;
        try {
            List<UserPortraitTagAndValueDTO> detailList = clickhouseService.getUserPortraitTagAndValue(model);
            Map<String, UserPortraitTagItemWithValueDTO> valueList = new HashMap<>();
            for (UserPortraitTagAndValueDTO item : detailList) {
                if (valueList.get(item.getTagName()) == null) {
                    //tableName
                    valueList.put(item.getTagName(), new UserPortraitTagItemWithValueDTO(item.getTagName()));
                }
                valueList.get(item.getTagName()).getTagValues().add(item);
            }
            Set<String> tableNames = valueList.keySet();
            List<UserPortraitTagItemWithValueDTO> dataResult = new ArrayList<>();
            if (tableNames != null && !tableNames.isEmpty()) {
                Set<String> tagSet = tableNames.stream().filter(s -> StringUtils.startsWith(s, ValueTypeMapDBTypeUtil.USER_TAG)).collect(Collectors.toSet());
                if (!tagSet.isEmpty()) {
                    List<UserTag> tagList = userTagService.getTagListByTableNameSet(tableNames, model.getProjectName());
                    for (UserTag userTag : tagList) {
                        if (valueList.get(userTag.getTableName()) != null) {
                            valueList.get(userTag.getTableName()).setDisplayName(userTag.getDisplayName());
                            dataResult.add(valueList.get(userTag.getTableName()));
                        }
                    }
                }
                Set<String> groupSet = tableNames.stream().filter(s -> StringUtils.startsWith(s, ValueTypeMapDBTypeUtil.USER_GROUP)).collect(Collectors.toSet());
                if (!groupSet.isEmpty()) {
                    List<UserGroup> groupList = userGroupService.getGroupListByTableNameSet(tableNames, model.getProjectName());
                    for (UserGroup group : groupList) {
                        if (valueList.get(group.getTableName()) != null) {
                            valueList.get(group.getTableName()).setDisplayName(group.getDisplayName());
                            dataResult.add(valueList.get(group.getTableName()));
                        }
                    }
                }
            }
            code = ErrorCode.Success;
            ResponseBase<Collection<UserPortraitTagItemWithValueDTO>> resp = new ResponseBase<Collection<UserPortraitTagItemWithValueDTO>>(
                    code, codeService.getMessage(code), dataResult);
            return resp;
        } catch (Exception e) {
            logger.error("", e);
        }
        ResponseBase<Collection<UserPortraitTagItemWithValueDTO>> resp = new ResponseBase<Collection<UserPortraitTagItemWithValueDTO>>(
                code, codeService.getMessage(code), null);
        return resp;
    }

}
