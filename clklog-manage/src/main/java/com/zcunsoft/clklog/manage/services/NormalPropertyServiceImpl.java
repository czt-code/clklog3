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

package com.zcunsoft.clklog.manage.services;

import com.alibaba.excel.util.BooleanUtils;
import com.zcunsoft.clklog.common.exception.ServiceException;
import com.zcunsoft.clklog.manage.commons.Convert;
import com.zcunsoft.clklog.manage.commons.PropertyType;
import com.zcunsoft.clklog.manage.entity.mysql.TblNormalProperty;
import com.zcunsoft.clklog.manage.handlers.ConstsDataHolder;
import com.zcunsoft.clklog.manage.models.conf.ConfProperty;
import com.zcunsoft.clklog.manage.models.conf.ConfUpdate;
import com.zcunsoft.clklog.manage.models.enums.ConfUpdateType;
import com.zcunsoft.clklog.manage.models.normalproperty.*;
import com.zcunsoft.clklog.manage.repository.mysql.EventPropertyRepository;
import com.zcunsoft.clklog.manage.repository.mysql.NormalPropertyRepository;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.persistence.criteria.Predicate;
import java.sql.Timestamp;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * 基本属性管理服务
 */
@Transactional("mysqlTransactionManager")
@Service
public class NormalPropertyServiceImpl implements INormalPropertyService {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	private final NormalPropertyRepository normalPropertyRepository;

	private final EventPropertyRepository eventPropertyRepository;

	private final IConfUpdateService confUpdateService;

	public NormalPropertyServiceImpl(ConstsDataHolder constsDataHolder,
									 NormalPropertyRepository normalPropertyRepository, EventPropertyRepository eventPropertyRepository, IConfUpdateService confUpdateService) {
		this.normalPropertyRepository = normalPropertyRepository;
		this.eventPropertyRepository = eventPropertyRepository;
		this.confUpdateService = confUpdateService;
	}

	@Override
	public AddNormalPropertyResponse addNormalProperty(String editor,
			AddNormalPropertyRequest addNormalPropertyRequest) {
		AddNormalPropertyResponse response = new AddNormalPropertyResponse();
		AddNormalPropertyResponseData responseData = new AddNormalPropertyResponseData();
		try {
			String _name = addNormalPropertyRequest.getName();

			Optional<TblNormalProperty> normalPropertyList = normalPropertyRepository.findTopByProjectNameAndNameAndType(
					addNormalPropertyRequest.getProjectName(), _name, addNormalPropertyRequest.getType());

			boolean canSave = !normalPropertyList.isPresent();
			String err = "";
			if (!canSave) {
				err = _name + "属性已存在";
				responseData.setNormalPropertyId(normalPropertyList.get().getNormalPropertyId());
			}
			if (canSave) {
				TblNormalProperty normalProperty = new TblNormalProperty();
				normalProperty.setNormalPropertyId(UUID.randomUUID().toString());
				normalProperty.setProjectName(addNormalPropertyRequest.getProjectName());
				normalProperty.setName(addNormalPropertyRequest.getName());
				normalProperty.setDisplayName(addNormalPropertyRequest.getDisplayName());
				normalProperty.setStatus("启用");
				normalProperty.setType(addNormalPropertyRequest.getType());
				normalProperty.setDataType(addNormalPropertyRequest.getDataType());
				normalProperty.setUnit(addNormalPropertyRequest.getUnit());
				normalProperty.setTag(addNormalPropertyRequest.getTag().isEmpty() ? null
						: String.join(",", addNormalPropertyRequest.getTag()));
				normalProperty.setOrderNum(addNormalPropertyRequest.getOrderNum());
				normalProperty.setGroupName(addNormalPropertyRequest.getGroupName());
				normalProperty.setPrecisions(addNormalPropertyRequest.getPrecisions());
				normalProperty.setRemark(addNormalPropertyRequest.getRemark());
				normalProperty.setIsCommon(BooleanUtils.isTrue(addNormalPropertyRequest.getIsCommon()));
				normalProperty.setCreateTime(new Timestamp(System.currentTimeMillis()));
				normalProperty.setCreator(editor);
				normalPropertyRepository.save(normalProperty);
				responseData.setNormalPropertyId(normalProperty.getNormalPropertyId());

				// 创建相应表的字段
				ConfProperty confProperty = new ConfProperty();
				confProperty.setDataType(normalProperty.getDataType());
				confProperty.setName(normalProperty.getName());
				confProperty.setDisplayName(normalProperty.getDisplayName());

				ConfUpdate confUpdate = new ConfUpdate();
				confUpdate.setType(normalProperty.getType());
				confUpdate.setProjectName(addNormalPropertyRequest.getProjectName());
				confUpdate.setUpdateType(ConfUpdateType.AddProp.getName());
				confUpdate.setConfPropertyList(new ArrayList<>(Arrays.asList(confProperty)));

				String result = confUpdateService.addPropOfProject(confUpdate);
				if (!result.isEmpty()) {
					response.setCode(500);
					response.setMsg(result);
				}
			} else {
				response.setCode(500);
				response.setMsg(err);
			}
		} catch (Exception ex) {
			logger.error("add NormalProperty error,{}", ex.getMessage());
			response.setCode(500);
			response.setMsg("操作失败");
		}
		response.setData(responseData);
		return response;
	}

	@Override
	public DeleteNormalPropertyResponse deleteNormalProperty(String editor, DeleteNormalPropertyRequest delNormalPropertyRequest) {
		DeleteNormalPropertyResponse response = new DeleteNormalPropertyResponse();
		try {
			String[] ids = Convert.toStrArray(",", delNormalPropertyRequest.getNormalPropertyIds());

			HashMap<String, List<ConfProperty>> confPropertyMap = new HashMap<>();


			HashMap<String, List<TblNormalProperty>> validPropertyMap = new HashMap<>();

			for (String id : ids) {
				TblNormalProperty normalProperty = normalPropertyRepository.findById(id).orElse(null);
				if (normalProperty == null) {
					continue;
				} else {
					if (!validPropertyMap.containsKey(normalProperty.getProjectName())) {
						validPropertyMap.put(normalProperty.getProjectName(), new ArrayList<>());
					}
					validPropertyMap.get(normalProperty.getProjectName()).add(normalProperty);
				}

				// 删除相应表的字段
				ConfProperty confProperty = new ConfProperty();
				confProperty.setDataType(normalProperty.getDataType());
				confProperty.setName(normalProperty.getName());
				confProperty.setDisplayName(normalProperty.getDisplayName());
				String key = normalProperty.getType() + "," + normalProperty.getProjectName();
				if (!confPropertyMap.containsKey(key)) {
					confPropertyMap.put(key, new ArrayList<>());
				}
				confPropertyMap.get(key).add(confProperty);
			}
			String result = "";
			for (Map.Entry<String, List<ConfProperty>> confProperty : confPropertyMap.entrySet()) {
				String[] pair = confProperty.getKey().split(",");
				ConfUpdate confUpdate = new ConfUpdate();
				confUpdate.setProjectName(pair[1]);
				confUpdate.setUpdateType(ConfUpdateType.DropProp.getName());
				confUpdate.setType(pair[0]);
				confUpdate.setConfPropertyList(confProperty.getValue());

				result = confUpdateService.dropPropOfProject(confUpdate);
				if (result.isEmpty()) {
					for (TblNormalProperty normalProperty : validPropertyMap.get(pair[1])) {
						normalPropertyRepository.deleteById(normalProperty.getNormalPropertyId());
						eventPropertyRepository.deleteByPropertyId(normalProperty.getNormalPropertyId());
						logger.info("property {} deleted by {}.", normalProperty.getNormalPropertyId(), editor);
					}
				} else {
					break;
				}
			}
			if (!result.isEmpty()) {
				response.setCode(500);
				response.setMsg(result);
			}

		} catch (Exception ex) {
			logger.error("delete NormalProperty error,", ex.getMessage());
			response.setCode(500);
			response.setMsg("操作失败");
		}
		return response;
	}

	@Override
	public EditNormalPropertyResponse editNormalProperty(String editor, EditNormalPropertyRequest editNormalPropertyRequest) {
		EditNormalPropertyResponse response = new EditNormalPropertyResponse();
		EditNormalPropertyResponseData responseData = new EditNormalPropertyResponseData();
		try {
			TblNormalProperty normalProperty = normalPropertyRepository
					.findById(editNormalPropertyRequest.getNormalPropertyId())
					.orElseThrow(() -> new ServiceException("属性不存在", 500));

			normalProperty.setProjectName(editNormalPropertyRequest.getProjectName());
			// normalProperty.setName(addNormalPropertyRequest.getName());
			normalProperty.setDisplayName(editNormalPropertyRequest.getDisplayName());
			normalProperty.setIsPreset(BooleanUtils.isTrue(editNormalPropertyRequest.getIsPreset()));
			normalProperty.setStatus(editNormalPropertyRequest.getStatus());
			normalProperty.setType(editNormalPropertyRequest.getType());
			normalProperty.setUnit(editNormalPropertyRequest.getUnit());
			normalProperty.setTag(CollectionUtils.isEmpty(editNormalPropertyRequest.getTag()) ? null
					: String.join(",", editNormalPropertyRequest.getTag()));
			normalProperty.setOrderNum(editNormalPropertyRequest.getOrderNum());
			normalProperty.setGroupName(editNormalPropertyRequest.getGroupName());
			normalProperty.setPrecisions(editNormalPropertyRequest.getPrecisions());
			normalProperty.setRemark(editNormalPropertyRequest.getRemark());
			normalProperty.setIsCommon(BooleanUtils.isTrue(editNormalPropertyRequest.getIsCommon()));
			normalProperty.setUpdateTime(new Timestamp(System.currentTimeMillis()));
			normalProperty.setUpdater(editor);
			normalProperty.setDisplay(editNormalPropertyRequest.getDisplay());
			normalPropertyRepository.save(normalProperty);
			if (BooleanUtils.isTrue(editNormalPropertyRequest.getIsCommon())) {
				eventPropertyRepository.deleteByPropertyId(editNormalPropertyRequest.getNormalPropertyId());
			}
			responseData.setNormalPropertyId(normalProperty.getNormalPropertyId());
			response.setData(responseData);
			//创建相应表的字段

			ConfProperty confProperty = new ConfProperty();
			confProperty.setDataType(normalProperty.getDataType());
			confProperty.setName(normalProperty.getName());
			confProperty.setDisplayName(normalProperty.getDisplayName());
			ConfUpdate confUpdate = new ConfUpdate();
			confUpdate.setProjectName(editNormalPropertyRequest.getProjectName());
			confUpdate.setUpdateType(ConfUpdateType.AddProp.getName());
			confUpdate.setType(normalProperty.getType());
			confUpdate.setConfPropertyList(new ArrayList<>(Arrays.asList(confProperty)));
			String result = confUpdateService.addPropOfProject(confUpdate);
			if (!result.isEmpty()) {
				response.setCode(500);
				response.setMsg(result);
			}

		} catch (Exception ex) {
			logger.error("edit NormalProperty error,", ex.getMessage());
			response.setCode(500);
			response.setMsg("操作失败");
		}
		return response;
	}

	@Override
	public GetNormalPropertyResponse getNormalProperty(GetNormalPropertyRequest getNormalPropertyRequest) {
		GetNormalPropertyResponse response = new GetNormalPropertyResponse();
		try {
			TblNormalProperty tblNormalProperty = normalPropertyRepository
					.findById(getNormalPropertyRequest.getNormalPropertyId()).orElse(null);
			if (tblNormalProperty == null) {
				response.setCode(500);
				response.setMsg("属性不存在");
				return response;
			}
			NormalProperty normalProperty = new NormalProperty(tblNormalProperty);
			response.setData(normalProperty);
		} catch (Exception ex) {
			logger.error("get NormalProperty error", ex.getMessage());
			response.setCode(500);
			response.setMsg("操作失败");
		}
		return response;
	}

	@Override
	public GetNormalPropertyGroupNameListResponse getNormalPropertyGroupNameList(
			GetNormalPropertyBaseRequest getNormalPropertyBaseRequest) {
		GetNormalPropertyGroupNameListResponse response = new GetNormalPropertyGroupNameListResponse();
		if (StringUtils.isBlank(getNormalPropertyBaseRequest.getProjectName())) {
			response.setData(normalPropertyRepository.findAllNormalPropertyGroupNameGroupbyGroupName());
		} else {
			response.setData(normalPropertyRepository
					.findAllNormalPropertyGroupNameGroupbyGroupName(getNormalPropertyBaseRequest.getProjectName()));
		}
		return response;
	}

	@Override
	public List<NormalPropertyGroup> getNormalPropertyList(GetNormalPropertyListRequest getNormalPropertyListRequest) {
		if (StringUtils.isBlank(getNormalPropertyListRequest.getProjectName())) {
			return null;
		}
		Sort sort = Sort.by(Sort.Direction.ASC, "orderNum").and(Sort.by(Sort.Direction.ASC, "createTime"));
		List<TblNormalProperty> tblNormalPropertyList = normalPropertyRepository.findAllByProjectNameAndTypeAndIsCommon(
				getNormalPropertyListRequest.getProjectName(), getNormalPropertyListRequest.getType(), false, sort);
		List<NormalPropertyGroup> normalPropertyGroupList = new ArrayList<NormalPropertyGroup>();
		for (TblNormalProperty tblNormalProperty : tblNormalPropertyList) {
			if (StringUtils.isEmpty(tblNormalProperty.getGroupName())) {
				tblNormalProperty.setGroupName("默认");
			}
			NormalPropertyGroup normalPropertyGroupN = null;
			for (NormalPropertyGroup normalPropertyGroup : normalPropertyGroupList) {
				if (StringUtils.equalsIgnoreCase(normalPropertyGroup.getGroupName(),
						tblNormalProperty.getGroupName())) {
					normalPropertyGroupN = normalPropertyGroup;
					break;
				}
			}
			NormalProperty normalProperty = new NormalProperty(tblNormalProperty);
			if (normalPropertyGroupN != null) {
				normalPropertyGroupN.getPropertyList().add(normalProperty);
			} else {
				normalPropertyGroupN = new NormalPropertyGroup();
				normalPropertyGroupN.setGroupName(tblNormalProperty.getGroupName());
				List<NormalProperty> propertyList = new ArrayList<NormalProperty>();
				propertyList.add(normalProperty);
				normalPropertyGroupN.setPropertyList(propertyList);
				normalPropertyGroupList.add(normalPropertyGroupN);
			}
		}
		return normalPropertyGroupList;
	}

	@Override
	public GetNormalPropertyListNoGroupResponse getNormalPropertyListNoGroup(
			GetNormalPropertyListRequest getNormalPropertyListRequest) {
		GetNormalPropertyListNoGroupResponse response = new GetNormalPropertyListNoGroupResponse();
		if (StringUtils.isBlank(getNormalPropertyListRequest.getProjectName())) {
			return response;
		}
		Sort sort = Sort.by(Sort.Direction.ASC, "orderNum").and(Sort.by(Sort.Direction.ASC, "createTime"));
		List<TblNormalProperty> tblNormalPropertyList = null;
		if (StringUtils.isBlank(getNormalPropertyListRequest.getType())) {
			tblNormalPropertyList = normalPropertyRepository
					.findAllByProjectName(getNormalPropertyListRequest.getProjectName(), sort);
		} else {
			tblNormalPropertyList = normalPropertyRepository.findAllByProjectNameAndType(
					getNormalPropertyListRequest.getProjectName(), getNormalPropertyListRequest.getType(), sort);
		}
		List<NormalPropertySim> propertyList = new ArrayList<NormalPropertySim>();
		for (TblNormalProperty tblNormalProperty : tblNormalPropertyList) {
			NormalPropertySim normalPropertySim = new NormalPropertySim();
			normalPropertySim.setPropertyId(tblNormalProperty.getNormalPropertyId());
			normalPropertySim.setDisplayName(tblNormalProperty.getDisplayName());
			normalPropertySim.setName(tblNormalProperty.getName());
			normalPropertySim.setDataType(tblNormalProperty.getDataType());
			propertyList.add(normalPropertySim);
		}
		response.setData(propertyList);
		return response;
	}

	@Override
	public QueryNormalPropertyResponseData getNormalPropertyPageList(
			QueryNormalPropertyRequest queryNormalPropertyRequest) {
		try {
			Sort sort = SortUtils.getSort(queryNormalPropertyRequest.getSortName(),
					queryNormalPropertyRequest.getSortOrder());
			if (sort == null) {
				sort = Sort.by(Sort.Direction.ASC, "orderNum").and(Sort.by(Sort.Direction.ASC, "createTime"));
			}
			Pageable pageable = PageRequest.of(queryNormalPropertyRequest.getPageNum() - 1,
					queryNormalPropertyRequest.getPageSize(), sort);

			Specification<TblNormalProperty> spec = (root, query, cb) -> {
				List<Predicate> predicates = new ArrayList<Predicate>();
				if (StringUtils.isNotBlank(queryNormalPropertyRequest.getProjectName())) {
					predicates.add(cb.equal(root.get("projectName"), queryNormalPropertyRequest.getProjectName()));
				}
//				if (StringUtils.isNotBlank(queryNormalPropertyRequest.getStatus())) {
//					predicates.add(cb.equal(root.get("status"), queryNormalPropertyRequest.getStatus()));
//				}
				if (StringUtils.isNotBlank(queryNormalPropertyRequest.getTag())) {
					predicates.add(cb.equal(root.get("tag"), queryNormalPropertyRequest.getTag()));
				}
				if (StringUtils.isNotBlank(queryNormalPropertyRequest.getGroupName())) {
					predicates.add(cb.equal(root.get("groupName"), queryNormalPropertyRequest.getGroupName()));
				}
				if (StringUtils.isNotBlank(queryNormalPropertyRequest.getDataType())) {
					predicates.add(cb.equal(root.get("dataType"), queryNormalPropertyRequest.getDataType()));
				}
				if (StringUtils.isNotBlank(queryNormalPropertyRequest.getName())) {
					Predicate name = cb.like(root.get("name"), "%" + queryNormalPropertyRequest.getName() + "%");
					Predicate displayName = cb.like(root.get("displayName"),
							"%" + queryNormalPropertyRequest.getName() + "%");
					Predicate predicate = cb.or(new Predicate[] { name, displayName });
					predicates.add(predicate);
				}
				if (StringUtils.isNotBlank(queryNormalPropertyRequest.getType())) {
					predicates.add(cb.equal(root.get("type"), queryNormalPropertyRequest.getType()));
				}
				if (queryNormalPropertyRequest.getIsPreset() != null) {
					predicates.add(cb.equal(root.get("isPreset"), queryNormalPropertyRequest.getIsPreset()));
				}
				if (queryNormalPropertyRequest.getDisplay() != null) {
					predicates.add(cb.equal(root.get("display"), queryNormalPropertyRequest.getDisplay()));
				}
				// 仅显示公共属性
				if (BooleanUtils.isTrue(queryNormalPropertyRequest.getCommonOnly())) {
					predicates.add(cb.equal(root.get("isPreset"), false));
					predicates.add(cb.equal(root.get("isCommon"), true));
				}
				Predicate[] pre = new Predicate[predicates.size()];
				return cb.and(predicates.toArray(pre));
			};
			Page<TblNormalProperty> bormalPropertyPageList = normalPropertyRepository.findAll(spec, pageable);
			List<TblNormalProperty> tblNormalPropertyList = bormalPropertyPageList.getContent();

			QueryNormalPropertyResponseData responseData = new QueryNormalPropertyResponseData();
			responseData.setRows(
					tblNormalPropertyList.stream().map(p -> new NormalProperty(p)).collect(Collectors.toList()));
			responseData.setTotal(bormalPropertyPageList.getTotalElements());
			return responseData;
		} catch (Exception ex) {
			logger.error("getpagelist NormalProperty error," + ex.getMessage());
			throw ex;
		}
	}

	@Override
	public GetNormalPropertyTagListResponse getNormalPropertyTagList(
			GetNormalPropertyBaseRequest getNormalPropertyBaseRequest) {
		GetNormalPropertyTagListResponse response = new GetNormalPropertyTagListResponse();
		List<String> tagList = null;
		if (StringUtils.isBlank(getNormalPropertyBaseRequest.getProjectName())) {
			tagList = normalPropertyRepository.findAllNormalPropertyTagGroupbyTag();
		} else {
			tagList = normalPropertyRepository
					.findAllNormalPropertyTagGroupbyTag(getNormalPropertyBaseRequest.getProjectName());
		}
		List<String> dataList = new ArrayList<String>();
		for (String tag : tagList) {
			if (StringUtils.isEmpty(tag)) {
				continue;
			}
			String[] tagArr = tag.split(",");
			for (String t : tagArr) {
				if (!dataList.contains(t)) {
					dataList.add(t);
				}
			}
		}
		response.setData(dataList);
		return response;
	}

	@Override
	public List<TblNormalProperty> getPropertyList(QueryNormalPropertyRequest queryNormalPropertyRequest) {
		Sort sort = SortUtils.getSort(queryNormalPropertyRequest.getSortName(),
				queryNormalPropertyRequest.getSortOrder());
		if (sort == null) {
			sort = Sort.by(Sort.Direction.ASC, "groupName").and(Sort.by(Sort.Direction.ASC, "orderNum"));
		}
		Specification<TblNormalProperty> spec = (root, query, cb) -> {
			List<Predicate> predicates = new ArrayList<Predicate>();
			if (StringUtils.isNotBlank(queryNormalPropertyRequest.getProjectName())) {
				predicates.add(cb.equal(root.get("projectName"), queryNormalPropertyRequest.getProjectName()));
			}
			if (StringUtils.isNotBlank(queryNormalPropertyRequest.getType())) {
				predicates.add(cb.equal(root.get("type"), queryNormalPropertyRequest.getType()));
			}
			if (queryNormalPropertyRequest.getIsPreset() != null) {
				predicates.add(cb.equal(root.get("isPreset"), queryNormalPropertyRequest.getIsPreset()));
			}
			if (queryNormalPropertyRequest.getIsCommon() != null) {
				predicates.add(cb.equal(root.get("isCommon"), queryNormalPropertyRequest.getIsCommon()));
			}
			// TODO: 补其他条件
//			if (queryNormalPropertyRequest.getDisplay() != null) {
//				predicates.add(cb.equal(root.get("display"), queryNormalPropertyRequest.getDisplay()));
//			}
			Predicate[] pre = new Predicate[predicates.size()];
			return cb.and(predicates.toArray(pre));
		};
		return normalPropertyRepository.findAll(spec);
	}

	@Override
	public int saveCommonProperties(String editor, String projectName, Collection<PropertyImportModel> properties) {
		String propertyName = PropertyType.事件.name();
		final AtomicInteger order = new AtomicInteger(
				normalPropertyRepository.selectMaxOrder(projectName, propertyName, true).orElse(0));
		final Timestamp tNow = new Timestamp(System.currentTimeMillis());
		int saved = 0;

		List<ConfProperty> confPropertyList = new ArrayList<>();
		for (PropertyImportModel property : properties) {
			String _name = property.getName();
			TblNormalProperty domain = normalPropertyRepository
					.findTopByProjectNameAndNameAndType(projectName, _name, propertyName).orElseGet(() -> {
						TblNormalProperty t = property.asDomainModel(projectName, PropertyType.事件);
						t.setIsCommon(true);
						t.setCreator(editor);
						t.setCreateTime(tNow);
						return t;
					});
			if (StringUtils.isEmpty(domain.getNormalPropertyId())) {
				// 新记录
				domain.setNormalPropertyId(UUID.randomUUID().toString());
			} else {
				eventPropertyRepository.deleteByPropertyId(domain.getNormalPropertyId());
				domain.setIsCommon(true);
				domain.setDisplayName(property.getDisplayName());
				domain.setRemark(property.getRemark());
				domain.setUpdateTime(tNow);
				domain.setUpdater(editor);
				domain.setGroupName(property.getGroupName());
			}
			domain.setOrderNum(order.incrementAndGet());
			normalPropertyRepository.save(domain);
			saved++;

			ConfProperty confProperty = new ConfProperty();
			confProperty.setDataType(property.getDataType());
			confProperty.setName(property.getName());
			confProperty.setDisplayName(property.getDisplayName());
			confPropertyList.add(confProperty);
		}

		ConfUpdate confUpdate = new ConfUpdate();
		confUpdate.setProjectName(projectName);
		confUpdate.setUpdateType(ConfUpdateType.AddProp.getName());
		confUpdate.setType(propertyName);
		confUpdate.setConfPropertyList(confPropertyList);

		confUpdateService.addPropOfProject(confUpdate);
		return saved;
	}

	@Override
	public int saveUserProperties(String editor, String projectName, Collection<PropertyImportModel> properties) {
		String propertyName = PropertyType.用户.name();
		final AtomicInteger order = new AtomicInteger(
				normalPropertyRepository.selectMaxOrder(projectName, propertyName, null).orElse(0));
		final Timestamp tNow = new Timestamp(System.currentTimeMillis());
		int saved = 0;

		List<ConfProperty> confPropertyList = new ArrayList<>();
		for (PropertyImportModel property : properties) {
			String _name = property.getName();
			TblNormalProperty domain = normalPropertyRepository
					.findTopByProjectNameAndNameAndType(projectName, _name, propertyName).orElseGet(() -> {
						TblNormalProperty t = property.asDomainModel(projectName, PropertyType.用户);
						t.setCreator(editor);
						t.setCreateTime(tNow);
						return t;
					});
			if (StringUtils.isEmpty(domain.getNormalPropertyId())) {
				// 新记录
				domain.setNormalPropertyId(UUID.randomUUID().toString());
			} else {
				domain.setDisplayName(property.getDisplayName());
				domain.setRemark(property.getRemark());
				domain.setUpdateTime(tNow);
				domain.setUpdater(editor);
				domain.setGroupName(property.getGroupName());
			}
			domain.setOrderNum(order.incrementAndGet());
			normalPropertyRepository.save(domain);
			saved++;

			ConfProperty confProperty = new ConfProperty();
			confProperty.setDataType(property.getDataType());
			confProperty.setName(property.getName());
			confProperty.setDisplayName(property.getDisplayName());
			confPropertyList.add(confProperty);
		}

		ConfUpdate confUpdate = new ConfUpdate();
		confUpdate.setProjectName(projectName);
		confUpdate.setUpdateType(ConfUpdateType.AddProp.getName());
		confUpdate.setConfPropertyList(confPropertyList);
		confUpdate.setType(propertyName);
		confUpdateService.addPropOfProject(confUpdate);
		return saved;
	}

}
