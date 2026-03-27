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

import com.fasterxml.jackson.core.JsonProcessingException;
import com.zcunsoft.clklog.common.exception.ServiceException;
import com.zcunsoft.clklog.common.utils.DateUtils;
import com.zcunsoft.clklog.common.utils.SecurityUtils;
import com.zcunsoft.clklog.ups.domains.UserExportJob;
import com.zcunsoft.clklog.ups.dto.*;
import com.zcunsoft.clklog.ups.models.enums.ErrorCode;
import com.zcunsoft.clklog.ups.models.enums.TagRunStatus;
import com.zcunsoft.clklog.ups.models.enums.UserExportJobConstant;
import com.zcunsoft.clklog.ups.models.request.*;
import com.zcunsoft.clklog.ups.models.response.ResponseBase;
import com.zcunsoft.clklog.ups.services.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.sql.Timestamp;
import java.util.Calendar;
import java.util.Collection;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(path = "/group")
@Tag(name = "用户分群", description = "用户分群")
public class UserGroupController {
	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Resource
	ICodeService codeService;
	@Resource
	IUserGroupService userGroupService;
	@Resource
	IClickhouseService clickhouseService;
	@Resource
	TagRunner tagRunner;
	@Resource
	ExportRunner exportRunner;
	@Resource
	IUserExportJobService userExportJobService;

	@Operation(summary = "获取分群信息")
	@ResponseBody
	@RequestMapping(path = "/get", method = RequestMethod.POST)
	public ResponseBase<UserGroupDTO> get(@RequestBody BaseIdModel model) {
		return userGroupService.get(model.getId(), SecurityUtils.getUsername());
	}

	@Operation(summary = "添加分群")
	@ResponseBody
	@RequestMapping(path = "/add", method = RequestMethod.POST)
	public ResponseBase<CommonIdDTO> add(@RequestBody UserGroupAddModel model) {
		return userGroupService.add(model);
	}

	@Operation(summary = "编辑分群")
	@ResponseBody
	@RequestMapping(path = "/edit", method = RequestMethod.POST)
	public ResponseBase<Boolean> edit(@RequestBody UserGroupEditModel model) {
		return userGroupService.edit(model);
	}

	@Operation(summary = "运行分群")
	@ResponseBody
	@RequestMapping(path = "/tagNow", method = RequestMethod.POST)
	public ResponseBase<Long> doTaggingNow(@RequestBody UserGroupEditModel model) throws JsonProcessingException {
		ResponseBase<UserGroupDTO> retWrapper = userGroupService.get(model.getId(), SecurityUtils.getUsername());
		if (retWrapper.getData() == null) {
			throw new ServiceException("未找到标签记录");
		}
		UserGroupDTO userGroup = retWrapper.getData();
		try {
			userGroupService.tagRunStatus(new UserTagRunStatusModel(model.getId(),
					new Timestamp(System.currentTimeMillis()), null, TagRunStatus.计算中.name(), null));
			Long saved = tagRunner.tagBy(userGroup.getProjectName(), userGroup.getFormula(), userGroup.getCreateType(),
					userGroup.getName(), userGroup.getTableName());
			userGroupService.tagRunStatus(new UserTagRunStatusModel(model.getId(), null,
					new Timestamp(System.currentTimeMillis()), TagRunStatus.计算成功.name(), saved));
			return new ResponseBase<Long>(ErrorCode.Success, null, saved);
		} catch (Exception e) {
			logger.error("打标签执行失败,groupId：{}，msg:{},", model.getId(), e.getMessage(), e);
			userGroupService.tagRunStatus(new UserTagRunStatusModel(model.getId(), null,
					new Timestamp(System.currentTimeMillis()), TagRunStatus.计算失败.name(), null));
		}
		return new ResponseBase<Long>(ErrorCode.Failed, "打标签执行失败", 0L);
	}

	@Operation(summary = "预估结果")
	@ResponseBody
	@RequestMapping(path = "/estimate", method = RequestMethod.POST)
	public ResponseBase<List<EstimateResult>> estimate(@RequestBody SummerizeRequest model)
			throws JsonProcessingException {
		List<EstimateResult> ret = tagRunner.summerize(model.getProjectName(), model.getFormula(),
				model.getCreateType());
		final Long totalUser = clickhouseService.countUser(model.getProjectName()).getValue();
		ret.forEach(er -> er.setTotalUser(totalUser));
		return new ResponseBase<List<EstimateResult>>(ErrorCode.Success, null, ret);
	}

	@Operation(summary = "验证用户标签标识符是否存在", description = "true存在,false不存在")
	@ResponseBody
	@RequestMapping(path = "/check", method = RequestMethod.POST)
	public ResponseBase<Boolean> check(@RequestBody UserTagCheckModel model) {
		return userGroupService.checkNameExist(model);
	}

	@Operation(summary = "编辑用户分群状态")
	@ResponseBody
	@RequestMapping(path = "/status", method = RequestMethod.POST)
	public ResponseBase<Boolean> status(@RequestBody UserTagStatusModel model) {
		return userGroupService.status(model);
	}

	@Operation(summary = "删除分群")
	@ResponseBody
	@RequestMapping(path = "/delete", method = RequestMethod.POST)
	public ResponseBase<Boolean> delete(@RequestBody BaseIdModel model) {
		return userGroupService.delete(model.getId());
	}

	@Operation(summary = "分页获取分群列表")
	@RequestMapping(path = "/getPageList", method = RequestMethod.POST)
	public ResponseBase<ListWithTotalCount<UserGroupDTO>> getList(@RequestBody UserGroupQueryModel model) {
		return userGroupService.getPageList(model);
	}

	@Operation(summary = "分页获取分群历史详情")
	@ResponseBody
	@RequestMapping(path = "/getHistoryDataPageList", method = RequestMethod.POST)
	public ResponseBase<ListWithTotalCount<UserInfoHistoryDTO>> getHistoryDataPageList(
			@RequestBody UserTagHistoryQueryPageModel model) {
		ResponseBase<UserGroupDTO> userTagDTO = userGroupService.get(model.getId(), SecurityUtils.getUsername());
		if (userTagDTO.getCode() == ErrorCode.Success) {
			ListWithTotalCount<UserInfoHistoryDTO> list = clickhouseService
					.getHistoryDataPageList(userTagDTO.getData().getTableName(), model);
			ErrorCode code = ErrorCode.Success;
			ResponseBase<ListWithTotalCount<UserInfoHistoryDTO>> resp = new ResponseBase<ListWithTotalCount<UserInfoHistoryDTO>>(
					code, codeService.getMessage(code), list);
			return resp;
		}
		ResponseBase<ListWithTotalCount<UserInfoHistoryDTO>> resp = new ResponseBase<ListWithTotalCount<UserInfoHistoryDTO>>(
				userTagDTO.getCode(), userTagDTO.getMsg(), null);
		return resp;
	}

	@Operation(summary = "按天获取分群历史统计数据")
	@ResponseBody
	@RequestMapping(path = "/getHistoryDataByDay", method = RequestMethod.POST)
	public ResponseBase<Collection<Map<String, Object>>> getHistoryDataByDay(
			@RequestBody UserTagHistoryQueryModel model) {
		ResponseBase<UserGroupDTO> userTagDTO = userGroupService.get(model.getId(), SecurityUtils.getUsername());
		if (userTagDTO.getCode() == ErrorCode.Success) {
			if (model.getEndTime() == null) {
				model.setEndTime(new Timestamp(System.currentTimeMillis()));
			}
			if (model.getStartTime() == null) {
				Calendar instance = Calendar.getInstance();
				instance.add(Calendar.DAY_OF_YEAR, -5);
				model.setStartTime(new Timestamp(instance.getTimeInMillis()));
			}
			List<Map<String, Object>> list = clickhouseService.getHistoryDataByDay(userTagDTO.getData().getTableName(),
					model);
			ErrorCode code = ErrorCode.Success;
			ResponseBase<Collection<Map<String, Object>>> resp = new ResponseBase<Collection<Map<String, Object>>>(code,
					codeService.getMessage(code), list);
			return resp;
		}
		ResponseBase<Collection<Map<String, Object>>> resp = new ResponseBase<Collection<Map<String, Object>>>(
				userTagDTO.getCode(), userTagDTO.getMsg(), null);
		return resp;
	}

	@Operation(summary = "分页获取用户分群下的用户信息")
	@ResponseBody
	@RequestMapping(path = "/getUserPageList", method = RequestMethod.POST)
	public ResponseBase<ListWithTotalCount<UserInfoHistoryDTO>> getUserPageList(
			@RequestBody UserInfoPageQueryModel model) {
		ErrorCode code = ErrorCode.Success;
		try {
			UserTagCommonDTO dataDto = null;
			ResponseBase<UserGroupDTO> userTagDTO = userGroupService.get(model.getId(), SecurityUtils.getUsername());
			if (userTagDTO.getCode() != ErrorCode.Success) {
				ResponseBase<ListWithTotalCount<UserInfoHistoryDTO>> resp = new ResponseBase<ListWithTotalCount<UserInfoHistoryDTO>>(
						userTagDTO.getCode(), userTagDTO.getMsg(), null);
				return resp;
			}
			dataDto = userTagDTO.getData();
			ListWithTotalCount<UserInfoHistoryDTO> list = clickhouseService.getUserPageList(dataDto.getTableName(),
					dataDto.getValueType(), model);

			ResponseBase<ListWithTotalCount<UserInfoHistoryDTO>> resp = new ResponseBase<ListWithTotalCount<UserInfoHistoryDTO>>(
					code, codeService.getMessage(code), list);
			return resp;
		} catch (Exception e) {
			logger.error("", e);
		}
		ResponseBase<ListWithTotalCount<UserInfoHistoryDTO>> resp = new ResponseBase<ListWithTotalCount<UserInfoHistoryDTO>>(
				ErrorCode.Failed, codeService.getMessage(ErrorCode.Failed), null);
		return resp;
	}

	@Operation(summary = "获取分群下的用户分布统计数据")
	@ResponseBody
	@RequestMapping(path = "/getUserDistributeStats", method = RequestMethod.POST)
	public ResponseBase<List<UserDistributeStatsDTO>> getUserDistributeStats(
			@RequestBody UserDistributeStatsQueryModel model) {
		ErrorCode code = ErrorCode.Failed;
		try {
			UserTagCommonDTO dataDto = null;
			ResponseBase<UserGroupDTO> userTagDTO = userGroupService.get(model.getId(), SecurityUtils.getUsername());
			if (userTagDTO.getCode() != ErrorCode.Success) {
				ResponseBase<List<UserDistributeStatsDTO>> resp = new ResponseBase<List<UserDistributeStatsDTO>>(
						userTagDTO.getCode(), userTagDTO.getMsg(), null);
				return resp;
			}
			dataDto = userTagDTO.getData();
			List<UserDistributeStatsDTO> tagOssList = clickhouseService.getUserDistributeStats(dataDto.getTableName(),
					dataDto.getValueType());
			code = ErrorCode.Success;
			ResponseBase<List<UserDistributeStatsDTO>> resp = new ResponseBase<List<UserDistributeStatsDTO>>(code,
					codeService.getMessage(code), tagOssList);
			return resp;
		} catch (Exception e) {
			logger.error("", e);
		}
		ResponseBase<List<UserDistributeStatsDTO>> resp = new ResponseBase<List<UserDistributeStatsDTO>>(code,
				codeService.getMessage(code), null);
		return resp;
	}

	@Operation(summary = "导出分群下的用户分布数据")
	@ResponseBody
	@RequestMapping(path = "/export/userDistributeData", method = RequestMethod.POST)
	public ResponseBase<Boolean> exportUserDistributeData(@RequestBody UserDistributeExportModel model) {
		ResponseBase<UserGroupDTO> userTagDTO = userGroupService.get(model.getId(), null);
		UserTagCommonDTO dataDto = userTagDTO.getData();
		String name = String.format(UserExportJobConstant.NAME_GROUP_USER_DISTRIBUTE, dataDto.getDisplayName());
		UserExportJob job = new UserExportJob(model.getProjectName(), UserExportJobConstant.TYPE_GROUP_USER_DISTRIBUTE,
				name, SecurityUtils.getUsername());
		job = userExportJobService.addExportJob(job);
		exportRunner.asyncExportGroupUserDistributeData(job.getId(), model, dataDto);
		ErrorCode code = ErrorCode.Success;
		return new ResponseBase<Boolean>(code, codeService.getMessage(code), true);
	}

	@Operation(summary = "导出分群标签历史详情数据")
	@ResponseBody
	@RequestMapping(path = "/export/userHistoryData", method = RequestMethod.POST)
	public ResponseBase<Boolean> exportUserHistoryData(@RequestBody UserHistoryExportModel model) {
		if (model.getEndTime() == null) {
			model.setEndTime(new Timestamp(System.currentTimeMillis()));
		}
		if (model.getStartTime() == null) {
			Calendar instance = Calendar.getInstance();
			instance.add(Calendar.DAY_OF_YEAR, -1);
			model.setStartTime(new Timestamp(instance.getTimeInMillis()));
		}
		ResponseBase<UserGroupDTO> userTagDTO = userGroupService.get(model.getId(), null);
		UserTagCommonDTO dataDto = userTagDTO.getData();
		String name = String.format(UserExportJobConstant.NAME_GROUP_USER_HISTORY, dataDto.getDisplayName(),
				DateUtils.dateTime(model.getStartTime()), DateUtils.dateTime(model.getEndTime()));
		UserExportJob job = new UserExportJob(model.getProjectName(), UserExportJobConstant.TYPE_GROUP_USER_HISTORY,
				name, SecurityUtils.getUsername());
		job = userExportJobService.addExportJob(job);
		exportRunner.asyncExportGroupUserHistoryData(job.getId(), model, dataDto);
		ErrorCode code = ErrorCode.Success;
		return new ResponseBase<Boolean>(code, codeService.getMessage(code), true);
	}
}
