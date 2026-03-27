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

package com.zcunsoft.clklog.ups.services;

import com.zcunsoft.clklog.common.utils.StringUtils;
import com.zcunsoft.clklog.ups.dto.GroupPortraitDTO;
import com.zcunsoft.clklog.ups.dto.UserGroupDTO;
import com.zcunsoft.clklog.ups.dto.UserTagCommonDTO;
import com.zcunsoft.clklog.ups.dto.UserTagDTO;
import com.zcunsoft.clklog.ups.models.enums.TagRunStatus;
import com.zcunsoft.clklog.ups.models.enums.TagRuleType;
import com.zcunsoft.clklog.ups.models.request.UserTagRunStatusModel;
import com.zcunsoft.clklog.ups.models.response.ResponseBase;
import com.zcunsoft.clklog.ups.rpc.common.JobRpcResult;
import com.zcunsoft.clklog.ups.util.ValueTypeMapDBTypeUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;

@Slf4j
@Service
public class JobRunner {

	private final TagRunner tagRunner;
	private final IUserTagService userTagService;
	private final IUserGroupService userGroupService;
	private final IUserGroupPortraitService groupPortraitService;

	public JobRunner(TagRunner tagRunner, IUserTagService userTagService, IUserGroupService userGroupService,IUserGroupPortraitService groupPortraitService) {
		this.tagRunner = tagRunner;
		this.userTagService = userTagService;
		this.userGroupService = userGroupService;
		this.groupPortraitService = groupPortraitService;
	}

	public JobRpcResult invokeJob(String jobId) {
		log.info("invokeJob,jobId:{}", jobId);
		if(StringUtils.startsWith(jobId, ValueTypeMapDBTypeUtil.USER_TAG)){
			String id = StringUtils.remove(jobId, ValueTypeMapDBTypeUtil.USER_TAG);
			ResponseBase<UserTagDTO> retWrapper = userTagService.get(id,null);
			if (retWrapper.getData() == null) {
				log.info("未找到标签记录,jobId:{}", jobId);
				return JobRpcResult.error("无效参数");
			}
			UserTagCommonDTO userTag = retWrapper.getData();
			try {
				userTagService.tagRunStatus(new UserTagRunStatusModel(id,new Timestamp(System.currentTimeMillis()),null, TagRunStatus.计算中.name(),null));
				Long count = tagRunner.tagBy(userTag.getProjectName(), userTag.getFormula(), userTag.getCreateType(), userTag.getName(),userTag.getTableName());
				userTagService.tagRunStatus(new UserTagRunStatusModel(id, null,new Timestamp(System.currentTimeMillis()), TagRunStatus.计算成功.name(),count));
				return JobRpcResult.success();
			} catch (Exception e) {
				log.error("打标签执行失败,jobId：{}，msg:{},",jobId, e.getMessage(), e);
				userTagService.tagRunStatus(new UserTagRunStatusModel(id, null,new Timestamp(System.currentTimeMillis()), TagRunStatus.计算失败.name(),null));
				return JobRpcResult.error(e.getMessage());
			}
		}else if(StringUtils.startsWith(jobId, ValueTypeMapDBTypeUtil.USER_GROUP)){
			String id = StringUtils.remove(jobId, ValueTypeMapDBTypeUtil.USER_GROUP);
			ResponseBase<UserGroupDTO> retWrapper = userGroupService.get(id,null);
			if (retWrapper.getData() == null) {
				log.info("未找到标签记录,jobId:{}", jobId);
				return JobRpcResult.error("无效参数");
			}
			UserTagCommonDTO userTag = retWrapper.getData();
			try {
				userGroupService.tagRunStatus(new UserTagRunStatusModel(id,new Timestamp(System.currentTimeMillis()),null, TagRunStatus.计算中.name(),null));
				Long count = tagRunner.tagBy(userTag.getProjectName(), userTag.getFormula(), userTag.getCreateType(), userTag.getName(),userTag.getTableName());
				userGroupService.tagRunStatus(new UserTagRunStatusModel(id, null,new Timestamp(System.currentTimeMillis()), TagRunStatus.计算成功.name(),count));
				return JobRpcResult.success();
			} catch (Exception e) {
				log.error("打标签执行失败,jobId：{}，msg:{},",jobId, e.getMessage(), e);
				userGroupService.tagRunStatus(new UserTagRunStatusModel(id, null,new Timestamp(System.currentTimeMillis()), TagRunStatus.计算失败.name(),null));
				return JobRpcResult.error(e.getMessage());
			}
		}else if(StringUtils.startsWith(jobId, ValueTypeMapDBTypeUtil.USER_PORTRAIT)){
			String id = StringUtils.remove(jobId, ValueTypeMapDBTypeUtil.USER_PORTRAIT);
			ResponseBase<GroupPortraitDTO> retWrapper = groupPortraitService.get(id,null);
			if (retWrapper.getData() == null) {
				log.info("未找到标签记录,jobId:{}", jobId);
				return JobRpcResult.error("无效参数");
			}
			GroupPortraitDTO portrait = retWrapper.getData();
			try {
				groupPortraitService.tagRunStatus(new UserTagRunStatusModel(id,new Timestamp(System.currentTimeMillis()),null, TagRunStatus.计算中.name(),null,null));
				Long count = tagRunner.tagBy(portrait.getProjectName(), portrait.getFormula(), portrait.getCreateType(), portrait.getName(),portrait.getTableName());
				groupPortraitService.tagRunStatus(new UserTagRunStatusModel(id, null,new Timestamp(System.currentTimeMillis()), TagRunStatus.计算成功.name(),null, ValueTypeMapDBTypeUtil.portraitMatchJson(count)));
				return JobRpcResult.success();
			} catch (Exception e) {
				log.error("打标签执行失败,jobId：{}，msg:{},",jobId, e.getMessage(), e);
				groupPortraitService.tagRunStatus(new UserTagRunStatusModel(id, null,new Timestamp(System.currentTimeMillis()), TagRunStatus.计算失败.name(),null,null));
				return JobRpcResult.error(e.getMessage());
			}
		}else{
			log.warn("无效参数,jobId:{}", jobId);
			return JobRpcResult.error("无效参数");
		}
	}

}
