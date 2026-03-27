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

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;

import javax.annotation.Resource;

import com.zcunsoft.clklog.ups.util.ValueTypeMapDBTypeUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Sort.Order;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zcunsoft.clklog.common.exception.ServiceException;
import com.zcunsoft.clklog.common.utils.SecurityUtils;
import com.zcunsoft.clklog.ups.assemblers.GroupPortraitInfoAssembler;
import com.zcunsoft.clklog.ups.cfg.CacheConfiguration;
import com.zcunsoft.clklog.ups.domains.UserGroupPortraitInfo;
import com.zcunsoft.clklog.ups.dto.CommonIdDTO;
import com.zcunsoft.clklog.ups.dto.DistributionResult;
import com.zcunsoft.clklog.ups.dto.EstimateResult;
import com.zcunsoft.clklog.ups.dto.GroupPortraitDTO;
import com.zcunsoft.clklog.ups.dto.GroupPortraitFormula;
import com.zcunsoft.clklog.ups.dto.GroupPortraitInfoDTO;
import com.zcunsoft.clklog.ups.dto.ListWithTotalCount;
import com.zcunsoft.clklog.ups.models.enums.ErrorCode;
import com.zcunsoft.clklog.ups.models.enums.TagRunStatus;
import com.zcunsoft.clklog.ups.models.request.BaseIdModel;
import com.zcunsoft.clklog.ups.models.request.GroupPortraitDistributionQuery;
import com.zcunsoft.clklog.ups.models.request.SummerizeRequest;
import com.zcunsoft.clklog.ups.models.request.UserGroupEditModel;
import com.zcunsoft.clklog.ups.models.request.UserGroupPortraitAddModel;
import com.zcunsoft.clklog.ups.models.request.UserGroupPortraitCopyModel;
import com.zcunsoft.clklog.ups.models.request.UserGroupPortraitEditModel;
import com.zcunsoft.clklog.ups.models.request.UserGroupPortraitInfoAddModel;
import com.zcunsoft.clklog.ups.models.request.UserGroupPortraitInfoEditModel;
import com.zcunsoft.clklog.ups.models.request.UserGroupPortraitQueryModel;
import com.zcunsoft.clklog.ups.models.request.UserGroupPortraitUpdateModel;
import com.zcunsoft.clklog.ups.models.request.UserTagRunStatusModel;
import com.zcunsoft.clklog.ups.models.response.ResponseBase;
import com.zcunsoft.clklog.ups.services.IClickhouseService;
import com.zcunsoft.clklog.ups.services.ICodeService;
import com.zcunsoft.clklog.ups.services.IUserGroupPortraitService;
import com.zcunsoft.clklog.ups.services.TagRunner;
import com.zcunsoft.clklog.ups.sql.DistributionResponseBuilder;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping(path = "/groupPortrait")
@Tag(name = "用户群画像", description = "用户群画像")
public class UserGroupPortraitController {
	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Resource
	IUserGroupPortraitService groupPortraitService;
	@Resource
	IClickhouseService clickhouseService;
	@Resource
	TagRunner tagRunner;
	@Resource
	ICodeService codeService;

	@Operation(summary = "复制群画像")
	@ResponseBody
	@RequestMapping(path = "/copy", method = RequestMethod.POST)
	public ResponseBase<String> copy(@RequestBody UserGroupPortraitCopyModel model) {
		return groupPortraitService.copy(model.getId(), model.getName());
	}

	@Operation(summary = "添加群画像")
	@ResponseBody
	@RequestMapping(path = "/add", method = RequestMethod.POST)
	public ResponseBase<CommonIdDTO> add(@RequestBody UserGroupPortraitAddModel model) {
		return groupPortraitService.add(model);
	}

	@Operation(summary = "更新群画像")
	@ResponseBody
	@RequestMapping(path = "/update", method = RequestMethod.POST)
	public ResponseBase<Boolean> update(@RequestBody UserGroupPortraitUpdateModel model) {
		return groupPortraitService.update(model);
	}

	@Operation(summary = "编辑群画像更新方式")
	@ResponseBody
	@RequestMapping(path = "/edit", method = RequestMethod.POST)
	public ResponseBase<Boolean> edit(@RequestBody UserGroupPortraitEditModel model) {
		return groupPortraitService.editUpdateType(model);
	}

	@Operation(summary = "执行画像")
	@ResponseBody
	@RequestMapping(path = "/tagNow", method = RequestMethod.POST)
	public ResponseBase<Long> doTaggingNow(@RequestBody UserGroupEditModel model) throws JsonProcessingException {
		ResponseBase<GroupPortraitDTO> retWrapper = groupPortraitService.get(model.getId(),
				SecurityUtils.getUsername());
		if (retWrapper.getData() == null) {
			throw new ServiceException("未找到标签记录");
		}
		GroupPortraitDTO userGroup = retWrapper.getData();
		try {
			groupPortraitService.tagRunStatus(new UserTagRunStatusModel(model.getId(),
					new Timestamp(System.currentTimeMillis()), null, TagRunStatus.计算中.name(), null));
			Long saved = tagRunner.tagBy(userGroup.getProjectName(), userGroup.getFormula(), userGroup.getCreateType(),
					userGroup.getName(), userGroup.getTableName());
			groupPortraitService.tagRunStatus(
					new UserTagRunStatusModel(model.getId(), null, new Timestamp(System.currentTimeMillis()),
							TagRunStatus.计算成功.name(), null, ValueTypeMapDBTypeUtil.portraitMatchJson(saved)));
			return new ResponseBase<Long>(ErrorCode.Success, null, saved);
		} catch (Exception e) {
			logger.error("打标签执行失败,groupId：{}，msg:{},", model.getId(), e.getMessage(), e);
			groupPortraitService.tagRunStatus(new UserTagRunStatusModel(model.getId(), null,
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

	@Operation(summary = "删除群画像")
	@ResponseBody
	@RequestMapping(path = "/delete", method = RequestMethod.POST)
	public ResponseBase<Boolean> delete(@RequestBody BaseIdModel model) {
		return groupPortraitService.delete(model.getId());
	}

	@Operation(summary = "获取群画像")
	@ResponseBody
	@RequestMapping(path = "/get", method = RequestMethod.POST)
	public ResponseBase<GroupPortraitDTO> get(@RequestBody BaseIdModel model) {
		return groupPortraitService.get(model.getId(), SecurityUtils.getUsername());
	}

	@Operation(summary = "获取群画像对比数据")
	@ResponseBody
	@RequestMapping(path = "/getComparison", method = RequestMethod.POST)
	public ResponseBase<List<EstimateResult>> getComparison(@RequestBody BaseIdModel model) {
		GroupPortraitDTO gp = groupPortraitService.get(model.getId(), SecurityUtils.getUsername()).getData();
		List<EstimateResult> ret = clickhouseService.queryUserGroupPortraitComparison(gp.getTableName());
		final Long totalUser = clickhouseService.countUser(gp.getProjectName()).getValue();
		ret.forEach(er -> er.setTotalUser(totalUser));
		return new ResponseBase<List<EstimateResult>>(ErrorCode.Success, null, ret);
	}

	@Operation(summary = "分页获取群画像列表")
	@RequestMapping(path = "/getPageList", method = RequestMethod.POST)
	public ResponseBase<ListWithTotalCount<GroupPortraitDTO>> getList(@RequestBody UserGroupPortraitQueryModel model) {
		return groupPortraitService.getPageList(model);
	}

	@Operation(summary = "添加画像信息")
	@ResponseBody
	@RequestMapping(path = "/portrait/add", method = RequestMethod.POST)
	public ResponseBase<CommonIdDTO> addPortrait(@RequestBody UserGroupPortraitInfoAddModel model) {
		return groupPortraitService.addInfo(model);
	}

	@Operation(summary = "删除画像信息")
	@ResponseBody
	@RequestMapping(path = "/portrait/delete", method = RequestMethod.POST)
	public ResponseBase<Boolean> deletePortrait(@RequestBody BaseIdModel model) {
		return groupPortraitService.deleteInfo(model.getId());
	}

	@Operation(summary = "编辑画像信息")
	@ResponseBody
	@RequestMapping(path = "/portrait/edit", method = RequestMethod.POST)
	public ResponseBase<Boolean> editPortrait(@RequestBody UserGroupPortraitInfoEditModel model) {
		return groupPortraitService.editInfo(model);
	}

	@Operation(summary = "获取画像信息")
	@ResponseBody
	@RequestMapping(path = "/portrait/get", method = RequestMethod.POST)
	public ResponseBase<GroupPortraitInfoDTO> getPortrait(@RequestBody BaseIdModel model) {
		UserGroupPortraitInfo gpi = groupPortraitService.getInfo(model.getId());
		if (gpi == null) {
			return ResponseBase.fail(ErrorCode.Failed, codeService.getMessage(ErrorCode.Failed));
		} else {
			return ResponseBase.ok(new GroupPortraitInfoAssembler().toDTO(gpi));
		}
	}

	@Operation(summary = "获取画像信息列表")
	@RequestMapping(path = "/portrait/getList", method = RequestMethod.POST)
	public ResponseBase<List<GroupPortraitInfoDTO>> getListPortrait(@RequestBody BaseIdModel model) {
		return groupPortraitService.listInfo(model.getId());
	}

	@Autowired
	ObjectMapper mapper;

	/**
	 * 群画像分布查询
	 * <p>
	 * 缓存查询结果
	 * 
	 * @param model
	 * @return
	 * @throws JsonProcessingException
	 */
	@Operation(summary = "获取群画像分布")
	@ResponseBody
	@RequestMapping(path = "/portrait/getDistribution", method = RequestMethod.POST)
	@Cacheable(value = CacheConfiguration.DEFAULT_CACHE, key = "{ #root.methodName, #model.id, #model.takes, #model.sort }")
	public ResponseBase<List<DistributionResult>> getGroupDistribution(
			@RequestBody GroupPortraitDistributionQuery model) throws JsonProcessingException {
		UserGroupPortraitInfo gpi = groupPortraitService.getInfo(model.getId());
		if (gpi == null) {
			return ResponseBase.fail(ErrorCode.Failed, codeService.getMessage(ErrorCode.Failed));
		} else {
			GroupPortraitFormula gpFormula = mapper.readValue(gpi.getFormula(),
					new TypeReference<GroupPortraitFormula>() {
					});
			gpFormula.setTakes(model.getTakes());
			Order so = CollectionUtils.isEmpty(model.getSort()) ? null : model.getSort().get(0).asOrder();
			if (so != null) {
				gpFormula.getSort().add(so);
			}
			List<Map<String, Object>> report = tagRunner.queryDistribution(gpi.getGroupPortrait().getProjectName(),
					gpi.getGroupPortrait().getTableName(), gpFormula);
			final Long totalUser = clickhouseService.countUser(gpi.getGroupPortrait().getProjectName()).getValue();
			return ResponseBase.ok(DistributionResponseBuilder.from(report).setTotal(totalUser).orderBy(so).build());
		}
	}

}
