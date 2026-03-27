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

package com.zcunsoft.clklog.manage.controllers;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.enums.CellExtraTypeEnum;
import com.zcunsoft.clklog.common.model.LoginUser;
import com.zcunsoft.clklog.manage.cfg.CacheConfiguration;
import com.zcunsoft.clklog.manage.commons.PropertyType;
import com.zcunsoft.clklog.manage.models.R;
import com.zcunsoft.clklog.manage.models.normalproperty.*;
import com.zcunsoft.clklog.manage.services.INormalPropertyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.validation.ConstraintViolation;
import javax.validation.Valid;
import javax.validation.Validation;
import javax.validation.Validator;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 基本属性管理
 */
@RestController
@RequestMapping(path = "normal/property")
@Tag(name = "基本属性管理", description = "基本属性管理")
public class NormalPropertyController {

	@Resource
	INormalPropertyService normalPropertyService;

	@Operation(summary = "获取基本属性详情")
	@RequestMapping(path = "/get", method = RequestMethod.POST)
	public GetNormalPropertyResponse get(@RequestBody GetNormalPropertyRequest getNormalPropertyRequest) {
		return normalPropertyService.getNormalProperty(getNormalPropertyRequest);
	}

	@Operation(summary = "添加基本属性")
	@RequestMapping(path = "/add", method = RequestMethod.POST)
	@CacheEvict(cacheNames = { CacheConfiguration.EVENT_PROPERTIES }, allEntries = true)
	public AddNormalPropertyResponse add(@RequestBody @Valid AddNormalPropertyRequest addNormalPropertyRequest,
			HttpServletRequest request, Authentication authentication) {
		return normalPropertyService.addNormalProperty(((LoginUser) authentication.getPrincipal()).getUsername(),
				addNormalPropertyRequest);
	}

	@SuppressWarnings("rawtypes")
	@Operation(summary = "编辑基本属性")
	@RequestMapping(path = "/edit", method = RequestMethod.POST)
	@CacheEvict(cacheNames = { CacheConfiguration.EVENT_PROPERTIES }, allEntries = true)
	public EditNormalPropertyResponse edit(@RequestBody @Valid EditNormalPropertyRequest editNormalPropertyRequest,
										   Authentication authentication) {
		return normalPropertyService.editNormalProperty(((LoginUser) authentication.getPrincipal()).getUsername(),
				editNormalPropertyRequest);
	}

	@SuppressWarnings("rawtypes")
	@Operation(summary = "删除基本属性")
	@RequestMapping(path = "/delete", method = RequestMethod.POST)
	@CacheEvict(cacheNames = { CacheConfiguration.EVENT_PROPERTIES }, allEntries = true)
	public DeleteNormalPropertyResponse delete(@RequestBody DeleteNormalPropertyRequest delNormalPropertyRequest, Authentication authentication) {
		return normalPropertyService.deleteNormalProperty(((LoginUser) authentication.getPrincipal()).getUsername(),
				delNormalPropertyRequest);

	}

	@Operation(summary = "分页获取基本属性列表")
	@RequestMapping(path = "/getPageList", method = RequestMethod.POST)
	public R<QueryNormalPropertyResponseData> getPageList(
			@RequestBody QueryNormalPropertyRequest queryNormalPropertyRequest) {
		return R.ok(normalPropertyService.getNormalPropertyPageList(queryNormalPropertyRequest));
	}

	@Operation(summary = "获取通用属性列表")
	@RequestMapping(path = "/getCommonPropertyList", method = RequestMethod.POST)
	@Cacheable(value = CacheConfiguration.EVENT_PROPERTIES, key = "'common_properties_'.concat(#getNormalPropertyBaseRequest.projectName)")
	public R<CommonPropertyListResponse> getCommonPropertyList(
			@RequestBody GetNormalPropertyBaseRequest getNormalPropertyBaseRequest) {
		List<NormalPropertySim> userProperties = normalPropertyService
				.getPropertyList(
						QueryNormalPropertyRequest.builder().projectName(getNormalPropertyBaseRequest.getProjectName())
								.type(PropertyType.用户.name()).build())
				.stream().map(p -> NormalPropertySim.mapFrom(p)).collect(Collectors.toList());
		List<NormalPropertySim> commonProperties = normalPropertyService
				.getPropertyList(
						QueryNormalPropertyRequest.builder().projectName(getNormalPropertyBaseRequest.getProjectName())
								.type(PropertyType.事件.name()).isCommon(true).isPreset(false).build())
				.stream().map(p -> NormalPropertySim.mapFrom(p)).collect(Collectors.toList());
		List<NormalPropertySim> commonPresetProperties = normalPropertyService
				.getPropertyList(
						QueryNormalPropertyRequest.builder().projectName(getNormalPropertyBaseRequest.getProjectName())
								.type(PropertyType.事件.name()).isCommon(true).isPreset(true).build())
				.stream().map(p -> NormalPropertySim.mapFrom(p)).collect(Collectors.toList());

		CommonPropertyListResponse resp = new CommonPropertyListResponse();
		resp.setUserProperties(userProperties);
		resp.setCommonProperties(commonProperties);
		resp.setCommonPresetProperties(commonPresetProperties);
		return R.ok(resp);
	}

	@Operation(summary = "获取基本属性标签列表")
	@RequestMapping(path = "/getTagList", method = RequestMethod.POST)
	public GetNormalPropertyTagListResponse getTagList(
			@RequestBody GetNormalPropertyBaseRequest getNormalPropertyBaseRequest) {
		return normalPropertyService.getNormalPropertyTagList(getNormalPropertyBaseRequest);
	}

	@Operation(summary = "获取基本属性分组列表")
	@RequestMapping(path = "/getGroupNameList", method = RequestMethod.POST)
	public GetNormalPropertyGroupNameListResponse getGroupNameList(
			@RequestBody GetNormalPropertyBaseRequest getNormalPropertyBaseRequest) {
		return normalPropertyService.getNormalPropertyGroupNameList(getNormalPropertyBaseRequest);
	}

	@Operation(summary = "获取属性列表")
	@RequestMapping(path = "/getList", method = RequestMethod.POST)
	public R<List<NormalPropertyGroup>> getList(
			@RequestBody GetNormalPropertyListRequest getNormalPropertyListRequest) {
		return R.ok(normalPropertyService.getNormalPropertyList(getNormalPropertyListRequest));
	}

	@Operation(summary = "获取属性列表(不分组)")
	@RequestMapping(path = "/getListNoGroup", method = RequestMethod.POST)
	public GetNormalPropertyListNoGroupResponse getListNoGroup(
			@RequestBody GetNormalPropertyListRequest getNormalPropertyListRequest) {
		return normalPropertyService.getNormalPropertyListNoGroup(getNormalPropertyListRequest);
	}

	@Operation(summary = "导入属性")
	@RequestMapping(path = { "import" }, method = RequestMethod.POST)
	@CacheEvict(cacheNames = { CacheConfiguration.EVENT_PROPERTIES }, allEntries = true)
	public R<Integer> importProperty(@RequestPart(value = "file") MultipartFile file,
			@RequestPart(value = "projectName") String projectName,
			@Schema(description = "事件/用户") @RequestPart(value = "propertyType") String propertyType,
			Authentication authentication) {
		List<PropertyImportModel> toImport = parseImportFile(file);
		PropertyType type = null;
		try {
			type = Enum.valueOf(PropertyType.class, propertyType);
		} catch (IllegalArgumentException ilae) {
			return R.fail("属性类型错误");
		}
		String editor = ((LoginUser) authentication.getPrincipal()).getUsername();
		return R.ok(
				PropertyType.事件.equals(type) ? normalPropertyService.saveCommonProperties(editor, projectName, toImport)
						: normalPropertyService.saveUserProperties(editor, projectName, toImport));
	}

	private List<PropertyImportModel> parseImportFile(MultipartFile file) {
		final int headRowNum = 3;
		List<PropertyImportModel> ret = new ArrayList<>();
		try {
			ImportUserPropertyListener listener = new ImportUserPropertyListener(headRowNum);
			EasyExcel.read(file.getInputStream(), PropertyImportModel.class, listener)
					.extraRead(CellExtraTypeEnum.MERGE).sheet().headRowNumber(headRowNum).doRead();
			ret = listener.getList();
		} catch (IOException e) {
			e.printStackTrace();
			throw new IllegalArgumentException(e.getMessage());
		}
		Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
		if (ret.size() > 0) {
			int idx = headRowNum + 1;
			for (PropertyImportModel model : ret) {
				Set<ConstraintViolation<PropertyImportModel>> violations = validator.validate(model);
				if (!violations.isEmpty()) {
					String friendlyMsg = String.join(";", violations.stream().map(error -> error.getMessage())
							.distinct().collect(Collectors.toList()));
					throw new IllegalArgumentException("第" + idx + "行：" + friendlyMsg);
				}
				idx++;
			}
			List<String> uniqueNames = ret.stream().map(q -> q.getName()).distinct().collect(Collectors.toList());
			if (uniqueNames.size() != ret.size()) {
				throw new IllegalArgumentException("属性变量名不唯一");
			}
		}
		return ret;
	}

}
