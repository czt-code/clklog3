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

package com.zcunsoft.clklog.ups.schedule;


import com.zcunsoft.clklog.common.utils.SpringUtils;
import com.zcunsoft.clklog.common.utils.StringUtils;
import com.zcunsoft.clklog.ups.cfg.UpsSetting;
import com.zcunsoft.clklog.ups.domains.UserGroup;
import com.zcunsoft.clklog.ups.domains.UserGroupPortrait;
import com.zcunsoft.clklog.ups.domains.UserTag;
import com.zcunsoft.clklog.ups.listener.vo.JobRpcEventType;
import com.zcunsoft.clklog.ups.listener.vo.JobRpcEventVo;
import com.zcunsoft.clklog.ups.rpc.common.JobRpcConstants;
import com.zcunsoft.clklog.ups.services.IUserExportJobService;
import com.zcunsoft.clklog.ups.services.IUserGroupPortraitService;
import com.zcunsoft.clklog.ups.services.IUserGroupService;
import com.zcunsoft.clklog.ups.services.IUserTagService;
import com.zcunsoft.clklog.ups.util.CronExpressionUtil;
import com.zcunsoft.clklog.ups.util.ValueTypeMapDBTypeUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class UpsSchedule {

	@Autowired
	private UpsSetting upsSetting;
	@Autowired
	private IUserGroupService userGroupService;
	@Autowired
	private IUserTagService userTagService;
	@Autowired
	private IUserGroupPortraitService groupPortraitService;
	@Autowired
	private IUserExportJobService userExportJobService;

	@Scheduled(cron = "0 0/10 * * * ?")
	public void scheduledRefreshRpcJobStatusOrDeleteJob() {
		List<UserTag> userTags = userTagService.loadRpcJobAddData();
		if (userTags != null) {
			for (UserTag add : userTags) {
				String cron = CronExpressionUtil.getCron(add.getFrequency(), add.getFrequencyTime(), add.getFrequencyValue());
				if (StringUtils.isNotBlank(cron)) {
					SpringUtils.publishEvent(new JobRpcEventVo(this, ValueTypeMapDBTypeUtil.USER_TAG + add.getId(), add.getTableName(), JobRpcConstants.JOB_UPS_QUEUE, cron, JobRpcEventType.Add));
				}
			}
		}
		List<UserGroup> userGroups = userGroupService.loadRpcJobAddData();
		if (userGroups != null) {
			for (UserGroup add : userGroups) {
				String cron = CronExpressionUtil.getCron(add.getFrequency(), add.getFrequencyTime(), add.getFrequencyValue());
				if (StringUtils.isNotBlank(cron)) {
					SpringUtils.publishEvent(new JobRpcEventVo(this, ValueTypeMapDBTypeUtil.USER_GROUP + add.getId(), add.getTableName(), JobRpcConstants.JOB_UPS_QUEUE, cron, JobRpcEventType.Add));
				}
			}
		}
		List<UserGroupPortrait> groupPortraits = groupPortraitService.loadRpcJobAddData();
		if (groupPortraits != null) {
			for (UserGroupPortrait add : groupPortraits) {
				String cron = CronExpressionUtil.getCron(add.getFrequency(), add.getFrequencyTime(), add.getFrequencyValue());
				if (StringUtils.isNotBlank(cron)) {
					SpringUtils.publishEvent(new JobRpcEventVo(this, ValueTypeMapDBTypeUtil.USER_PORTRAIT + add.getId(), add.getTableName(), JobRpcConstants.JOB_UPS_QUEUE, cron, JobRpcEventType.Add));
				}
			}
		}
		List<UserTag> userTagsDel = userTagService.loadRpcJobDeleteData();
		if (userTagsDel != null) {
			for (UserTag add : userTagsDel) {
				SpringUtils.publishEvent(new JobRpcEventVo(this, ValueTypeMapDBTypeUtil.USER_TAG + add.getId(), add.getTableName(), JobRpcConstants.JOB_UPS_QUEUE, null, JobRpcEventType.Delete));
			}
		}
		List<UserGroup> userGroupsDel = userGroupService.loadRpcJobDeleteData();
		if (userGroupsDel != null) {
			for (UserGroup add : userGroupsDel) {
				SpringUtils.publishEvent(new JobRpcEventVo(this, ValueTypeMapDBTypeUtil.USER_GROUP + add.getId(), add.getTableName(), JobRpcConstants.JOB_UPS_QUEUE, null, JobRpcEventType.Delete));
			}
		}
		List<UserGroupPortrait> groupPortraitDel = groupPortraitService.loadRpcJobDeleteData();
		if (groupPortraitDel != null) {
			for (UserGroupPortrait add : groupPortraitDel) {
				SpringUtils.publishEvent(new JobRpcEventVo(this, ValueTypeMapDBTypeUtil.USER_PORTRAIT + add.getId(), add.getTableName(), JobRpcConstants.JOB_UPS_QUEUE, null, JobRpcEventType.Delete));
			}
		}
	}

	/**
	 * 每天1点 删除之前导出的文件
	 */
	@Scheduled(cron = "0 0 1 * * ?")
	public void scheduledUpdateExportJobStatusAfterDeleteExportFile() {
		userExportJobService.deleteExportFileWhenExpired(upsSetting.getExportFileExpired(),upsSetting.getExportFilePath());
	}

}
