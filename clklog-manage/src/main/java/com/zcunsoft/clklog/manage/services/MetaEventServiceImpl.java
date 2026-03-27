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
import com.zcunsoft.clklog.manage.cfg.CacheConfiguration;
import com.zcunsoft.clklog.manage.commons.PropertyType;
import com.zcunsoft.clklog.manage.entity.mysql.TblEventProperty;
import com.zcunsoft.clklog.manage.entity.mysql.TblMetaEvent;
import com.zcunsoft.clklog.manage.entity.mysql.TblNormalProperty;
import com.zcunsoft.clklog.manage.handlers.ConstsDataHolder;
import com.zcunsoft.clklog.manage.models.conf.ConfProperty;
import com.zcunsoft.clklog.manage.models.conf.ConfUpdate;
import com.zcunsoft.clklog.manage.models.enums.ConfUpdateType;
import com.zcunsoft.clklog.manage.models.eventproperty.*;
import com.zcunsoft.clklog.manage.models.metaevent.*;
import com.zcunsoft.clklog.manage.models.normalproperty.AddNormalPropertyRequest;
import com.zcunsoft.clklog.manage.models.normalproperty.AddNormalPropertyResponse;
import com.zcunsoft.clklog.manage.models.normalproperty.NormalPropertySim;
import com.zcunsoft.clklog.manage.repository.mysql.EventPropertyRepository;
import com.zcunsoft.clklog.manage.repository.mysql.MetaEventRepository;
import com.zcunsoft.clklog.manage.repository.mysql.NormalPropertyRepository;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.persistence.criteria.Predicate;
import java.sql.Timestamp;
import java.util.*;
import java.util.stream.Collectors;

import static java.util.Comparator.comparingInt;

/**
 * 元事件管理服务
 */
@Transactional("mysqlTransactionManager")
@Service
public class MetaEventServiceImpl implements IMetaEventService {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	private final MetaEventRepository metaEventRepository;

	private final EventPropertyRepository eventPropertyRepository;

	@Resource
	private NormalPropertyRepository normalPropertyRepository;

	private final INormalPropertyService normalPropertyService;

	private final IConfUpdateService confUpdateService;

	public MetaEventServiceImpl(ConstsDataHolder constsDataHolder, MetaEventRepository metaEventRepository,
								EventPropertyRepository eventPropertyRepository, INormalPropertyService normalPropertyService, IConfUpdateService confUpdateService) {
		this.metaEventRepository = metaEventRepository;
		this.eventPropertyRepository = eventPropertyRepository;
		this.normalPropertyService = normalPropertyService;
		this.confUpdateService = confUpdateService;
	}

	@Override
	public MetaEventDetail getMetaEvent(String eventId) {
		TblMetaEvent tblMetaEvent = metaEventRepository.findById(eventId)
				.orElseThrow(() -> new ServiceException("事件不存在"));
		final MetaEventDetail metaEventDetail = MetaEventDetail.mapFrom(tblMetaEvent);
		Sort sort = Sort.by(Sort.Direction.ASC, "orderNum").and(Sort.by(Sort.Direction.ASC, "createTime"));
		List<TblNormalProperty> commomProperties = normalPropertyRepository.findAllByProjectNameAndTypeAndIsCommon(
				tblMetaEvent.getProjectName(), PropertyType.事件.name(), true, sort);
		Map<String, String> commonPropertyKeyMap = new HashMap<>();
		commomProperties.stream().forEach(cp -> {
			if (BooleanUtils.isTrue(cp.getIsPreset())) {
				metaEventDetail.getCommonPresetProperyList().add(EventPropertyExtend.mapFrom(cp));
			} else {
				metaEventDetail.getCommonProperyList().add(EventPropertyExtend.mapFrom(cp));
			}
			commonPropertyKeyMap.put(cp.getName(), cp.getName());
		});

		metaEventDetail
				.setEventPropertyExtendList(eventPropertyRepository.findAllByMetaEventIdOrderByCrtTimeAsc(eventId)
						.stream().filter(ep -> !commonPropertyKeyMap.containsKey(ep.getName()))
						.map(ep -> EventPropertyExtend.mapFrom(ep)).collect(Collectors.toList()));
		return metaEventDetail;
	}

	@Override
	public List<MetaEventSim> getMetaEventList(String projectName) {
		final List<MetaEventSim> eventSimList = new ArrayList<MetaEventSim>();
		if (StringUtils.isBlank(projectName)) {
			return eventSimList;
		}
		Sort sort = Sort.by(Sort.Direction.ASC, "orderNum").and(Sort.by(Sort.Direction.ASC, "createTime"));
		List<NormalPropertySim> commonProps = normalPropertyRepository
				.findAllByProjectNameAndTypeAndIsCommon(projectName, PropertyType.事件.name(), true, sort).stream()
				.map(p -> NormalPropertySim.mapFrom(p)).collect(Collectors.toList());
		eventPropertyRepository.findAllByProjectNameOrderByCrtTimeAsc(projectName).stream()
				.collect(Collectors.groupingBy(EventPropertyExtendInterface::getEventName)).forEach((k, v) -> {
					MetaEventSim eventSimN = new MetaEventSim();
					eventSimN.setName(k);
					eventSimN.setPropertyList(
							v.stream().map(p -> NormalPropertySim.mapFrom(p)).collect(Collectors.toList()));
					if (commonProps.size() > 0) {
						eventSimN.getPropertyList().addAll(commonProps);
					}
					eventSimList.add(eventSimN);
				});
		return eventSimList;
	}

	@Override
	public String addMetaEvent(String editor, AddMetaEventRequest addMetaEventRequest) {
		if (metaEventRepository.findTopByProjectNameAndNameIgnoreCase(addMetaEventRequest.getProjectName(),
				addMetaEventRequest.getName()).isPresent())
			throw new ServiceException(addMetaEventRequest.getName() + "事件已存在");

		Timestamp currentTime = new Timestamp(System.currentTimeMillis());
		TblMetaEvent metaEvent = new TblMetaEvent();
		metaEvent.setMetaEventId(UUID.randomUUID().toString());
		metaEvent.setProjectName(addMetaEventRequest.getProjectName());
		metaEvent.setName(addMetaEventRequest.getName());
		metaEvent.setDisplayName(addMetaEventRequest.getDisplayName());
		metaEvent.setChannel(addMetaEventRequest.getChannel());
		metaEvent.setTriggerOpportunity(addMetaEventRequest.getTriggerOpportunity());
		metaEvent.setSnapshots(addMetaEventRequest.getSnapshots());
		metaEvent
				.setTag(addMetaEventRequest.getTag().isEmpty() ? null : String.join(",", addMetaEventRequest.getTag()));
		metaEvent.setRemark(addMetaEventRequest.getRemark());
		metaEvent.setGroupName(addMetaEventRequest.getGroupName());
		metaEvent.setIsAccept(addMetaEventRequest.getIsAccept());
		metaEvent.setOrderNum(addMetaEventRequest.getOrderNum());
		metaEvent.setCreator(editor);
		metaEvent.setCreateTime(currentTime);
		metaEventRepository.save(metaEvent);
		savePropertyRelations(editor, metaEvent.getMetaEventId(), addMetaEventRequest.getPropertyIds());
		return metaEvent.getMetaEventId();
	}

	@Override
	public void editMetaEvent(String editor, EditMetaEventRequest editMetaEventRequest) {
		TblMetaEvent metaEvent = metaEventRepository.findById(editMetaEventRequest.getMetaEventId())
				.orElseThrow(() -> new ServiceException("事件不存在"));

		Timestamp currentTime = new Timestamp(System.currentTimeMillis());
		metaEvent.setProjectName(editMetaEventRequest.getProjectName());
		// metaEvent.setName(addMetaEventRequest.getName());
		metaEvent.setDisplayName(editMetaEventRequest.getDisplayName());
		metaEvent.setChannel(editMetaEventRequest.getChannel());
		metaEvent.setTriggerOpportunity(editMetaEventRequest.getTriggerOpportunity());
		metaEvent.setSnapshots(editMetaEventRequest.getSnapshots());
		metaEvent.setTag(
				editMetaEventRequest.getTag().isEmpty() ? null : String.join(",", editMetaEventRequest.getTag()));
		metaEvent.setRemark(editMetaEventRequest.getRemark());
		metaEvent.setGroupName(editMetaEventRequest.getGroupName());
		metaEvent.setIsAccept(editMetaEventRequest.getIsAccept());
		metaEvent.setOrderNum(editMetaEventRequest.getOrderNum());
		metaEvent.setUpdater(editor);
		metaEvent.setUpdateTime(currentTime);
		metaEvent.setDisplay(editMetaEventRequest.getDisplay());
		metaEventRepository.save(metaEvent);
		List<TblEventProperty> havTblEventPropertyList = eventPropertyRepository
				.findAllByMetaEventId(metaEvent.getMetaEventId());
		if (!havTblEventPropertyList.isEmpty()) {
			eventPropertyRepository.deleteAll(havTblEventPropertyList);
		}
		savePropertyRelations(editor, metaEvent.getMetaEventId(), editMetaEventRequest.getPropertyIds());
		logger.info("event {} updated by {}.", metaEvent.getMetaEventId(), editor);
	}

	@Override
	public int deleteMetaEvent(String editor, String... ids) {
		int deleted = 0;
		for (String id : ids) {
			TblMetaEvent metaEvent = metaEventRepository.findById(id).orElse(null);
			if (metaEvent == null) {
				continue;
			}
			metaEventRepository.delete(metaEvent);
			logger.info("event {} deleted by {}.", id, editor);
			deleted++;
		}
		return deleted;
	}

	@Override
	public QueryMetaEventResponseData getMetaEventPageList(QueryMetaEventRequest queryMetaEventRequest) {
		QueryMetaEventResponseData responseData = new QueryMetaEventResponseData();
		try {
			Sort sort = SortUtils.getSort(queryMetaEventRequest.getSortName(), queryMetaEventRequest.getSortOrder());
			if (sort == null) {
//				sort = Sort.by(Sort.Direction.ASC, "orderNum").and(Sort.by(Sort.Direction.ASC, "createTime"));
				sort = Sort.by(Sort.Direction.ASC, "orderNum").and(Sort.by(Sort.Direction.ASC, "name"));
			}
			Pageable pageable = PageRequest.of(queryMetaEventRequest.getPageNum() - 1,
					queryMetaEventRequest.getPageSize(), sort);

			Specification<TblMetaEvent> spec = (root, query, cb) -> {
				List<Predicate> predicates = new ArrayList<Predicate>();
				if (StringUtils.isNotBlank(queryMetaEventRequest.getProjectName())) {
					predicates.add(cb.equal(root.get("projectName"), queryMetaEventRequest.getProjectName()));
				}
				if (StringUtils.isNotBlank(queryMetaEventRequest.getStatus())) {
					predicates.add(cb.equal(root.get("status"), queryMetaEventRequest.getStatus()));
				}
				if (StringUtils.isNotBlank(queryMetaEventRequest.getTag())) {
					predicates.add(cb.equal(root.get("tag"), queryMetaEventRequest.getTag()));
				}
				if (StringUtils.isNotBlank(queryMetaEventRequest.getGroupName())) {
					predicates.add(cb.equal(root.get("groupName"), queryMetaEventRequest.getGroupName()));
				}
				if (StringUtils.isNotBlank(queryMetaEventRequest.getChannel())) {
//					predicates.add(cb.equal(root.get("channel"), queryMetaEventRequest.getChannel()));
					predicates.add(cb.like(root.get("channel"), "%" + queryMetaEventRequest.getChannel() + "%"));
				}
				if (queryMetaEventRequest.getIsAccept() != null) {
					predicates.add(cb.equal(root.get("isAccept"), queryMetaEventRequest.getIsAccept()));
				}
				if (StringUtils.isNotBlank(queryMetaEventRequest.getName())) {
					Predicate name = cb.like(root.get("name"), "%" + queryMetaEventRequest.getName() + "%");
					Predicate displayName = cb.like(root.get("displayName"),
							"%" + queryMetaEventRequest.getName() + "%");
					Predicate predicate = cb.or(new Predicate[] { name, displayName });
					predicates.add(predicate);
				}
				if (queryMetaEventRequest.getIsPreset() != null) {
					predicates.add(cb.equal(root.get("isPreset"), queryMetaEventRequest.getIsPreset()));
				}
				if (queryMetaEventRequest.getDisplay() != null) {
					predicates.add(cb.equal(root.get("display"), queryMetaEventRequest.getDisplay()));
				}
				Predicate[] pre = new Predicate[predicates.size()];
				return cb.and(predicates.toArray(pre));
			};
			Page<TblMetaEvent> metaEventPageList = metaEventRepository.findAll(spec, pageable);
			List<TblMetaEvent> tblMetaEventList = metaEventPageList.getContent();

			List<MetaEvent> MetaEventList = new ArrayList<MetaEvent>();

			for (TblMetaEvent tblMetaEvent : tblMetaEventList) {
				MetaEvent metaEvent = new MetaEvent();
				metaEvent.setMetaEventId(tblMetaEvent.getMetaEventId());
				metaEvent.setProjectName(tblMetaEvent.getProjectName());
				metaEvent.setName(tblMetaEvent.getName());
				metaEvent.setDisplayName(tblMetaEvent.getDisplayName());
				metaEvent.setStatus(tblMetaEvent.getStatus());
				metaEvent.setChannel(tblMetaEvent.getChannel());
				metaEvent.setTriggerOpportunity(tblMetaEvent.getTriggerOpportunity());
				metaEvent.setSnapshots(tblMetaEvent.getSnapshots());
				metaEvent.setTag(StringUtils.isEmpty(tblMetaEvent.getTag()) ? null
						: Arrays.asList(tblMetaEvent.getTag().split(",")));
				metaEvent.setRemark(tblMetaEvent.getRemark());
				metaEvent.setGroupName(tblMetaEvent.getGroupName());
				metaEvent.setIsAccept(tblMetaEvent.getIsAccept());
				metaEvent.setOrderNum(tblMetaEvent.getOrderNum());
				metaEvent.setUpdater(tblMetaEvent.getUpdater());
				metaEvent.setUpdateTime(tblMetaEvent.getUpdateTime());
				metaEvent.setCreator(tblMetaEvent.getCreator());
				metaEvent.setCreateTime(tblMetaEvent.getCreateTime());
				metaEvent.setIsPreset(tblMetaEvent.getIsPreset());
				metaEvent.setDisplay(tblMetaEvent.getDisplay());
				MetaEventList.add(metaEvent);
			}
			responseData.setRows(MetaEventList);
			responseData.setTotal(metaEventPageList.getTotalElements());
		} catch (Exception ex) {
			logger.error("getpagelist MetaEvent error," + ex.getMessage());
			throw ex;
//			response.setCode(500);
//			response.setMsg("操作失败");
		}
		return responseData;
	}

	@Override
	public GetMetaEventTagListResponse getMetaEventTagList(GetMetaEventBaseRequest getMetaEventBaseRequest) {
		GetMetaEventTagListResponse response = new GetMetaEventTagListResponse();
		List<String> tagList = null;
		if (StringUtils.isBlank(getMetaEventBaseRequest.getProjectName())) {
			tagList = metaEventRepository.findAllMetaEventTagGroupbyTag();
		} else {
			tagList = metaEventRepository.findAllMetaEventTagGroupbyTag(getMetaEventBaseRequest.getProjectName());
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
	public List<String> getMetaEventGroupNameList(String projectName) {
		if (StringUtils.isBlank(projectName)) {
			return metaEventRepository.findAllMetaEventGroupNameGroupbyGroupName();
		} else {
			return metaEventRepository.findAllMetaEventGroupNameGroupbyGroupName(projectName);
		}
	}

//	@Override
//	@Cacheable(value = CacheConfiguration.EVENT_PROPERTIES, key = "'event_tree_'.concat(#projectName)")
//	public List<GroupedEvent> getGroupedProperties(String projectName) {
//		List<EventPropertyExtendInterface> flatProperties = eventPropertyRepository
//				.findAllByProjectNameOrderByCrtTimeAsc(projectName);
//
//		List<GroupedEvent> ret = new ArrayList<>();
//		flatProperties.stream().sorted(comparingInt(EventPropertyExtendInterface::getOrderNum))
//				.collect(Collectors.groupingBy(EventPropertyExtendInterface::getGroupName)).forEach((k, l) -> {
//					GroupedEvent groupedEvent = new GroupedEvent();
//					groupedEvent.setGroupName(k);
//					l.stream().collect(Collectors.groupingBy(p -> Pair.of(p.getName(), p.getDisplayName())))
//							.forEach((ek, el) -> {
//								MetaEventSim mes = new MetaEventSim(ek.getKey(), ek.getValue(),
//										el.stream()
//												.sorted(comparingInt(EventPropertyExtendInterface::getPropertyOrderNum))
//												.map(d -> NormalPropertySim.mapFrom(d)).collect(Collectors.toList()));
//								groupedEvent.getEvents().add(mes);
//							});
//					ret.add(groupedEvent);
//				});
//		return ret;
//	}

	@Override
	@Cacheable(value = CacheConfiguration.EVENT_PROPERTIES, key = "'event_tree_'.concat(#projectName)")
	public GroupedEvents getGroupedProperties(String projectName) {
		GroupedEvents ret = new GroupedEvents();
		List<EventPropertyExtendInterface> commonProperties = eventPropertyRepository
				.findCommonByProjectNameOrderByCrtTimeAsc(projectName);
		ret.setCommonProperties(
				commonProperties.stream().map(d -> NormalPropertySim.mapFrom(d)).collect(Collectors.toList()));

		List<EventPropertyExtendInterface> flatProperties = eventPropertyRepository
				.findNonCommonByProjectNameOrderByCrtTimeAsc(projectName);

		List<GroupedEvent> groups = new ArrayList<>();
		flatProperties.stream().collect(Collectors.groupingBy(EventPropertyExtendInterface::getGroupName))
				.forEach((k, l) -> {
					GroupedEvent groupedEvent = new GroupedEvent();
					groupedEvent.setGroupName(k);
					l.stream().collect(Collectors.groupingBy(p -> Pair.of(p.getName(), p.getDisplayName())))
							.forEach((ek, el) -> {
								EventPropertyExtendInterface top = el.get(0);
								MetaEventSim mes = new MetaEventSim(ek.getKey(), ek.getValue(), top.getOrderNum(),
										el.stream()
												.sorted(comparingInt(EventPropertyExtendInterface::getPropertyOrderNum))
												.map(d -> NormalPropertySim.mapFrom(d)).collect(Collectors.toList()));
								groupedEvent.getEvents().add(mes);
							});
					groupedEvent.getEvents().sort(Comparator.comparingInt(MetaEventSim::getOrderNum));
					groups.add(groupedEvent);
				});
		ret.setEvents(groups);
		return ret;
	}

//	static <T> Collector<T, ?, List<T>> toSortedList(Comparator<? super T> c) {
//		return Collectors.collectingAndThen(Collectors.toCollection(ArrayList::new), l -> {
//			l.sort(c);
//			return l;
//		});
//	}

	@Override
	public void deleteEventProperty(DeleteEventPropertyRequest deleteEventPropertyRequest) {
		try {
			if (StringUtils.isAnyBlank(deleteEventPropertyRequest.getMetaEventId(),
					deleteEventPropertyRequest.getPropertyId())) {
				throw new ServiceException("参数错误", 500);
			}
			List<TblEventProperty> eventPropertyList = eventPropertyRepository.findAllByMetaEventIdAndPropertyId(
					deleteEventPropertyRequest.getMetaEventId(), deleteEventPropertyRequest.getPropertyId());
			if (eventPropertyList.isEmpty()) {
				throw new ServiceException("该事件未添加此属性", 500);
			}
			eventPropertyRepository.deleteAll(eventPropertyList);
		} catch (Exception ex) {
			logger.error("deleteEventProperty EventProperty error," + ex.getMessage());
			throw new ServiceException("操作失败", 500);
		}
	}

	@Override
	public int importMetaEvent(String editor, List<ImportMetaEvent> eventList, String projectName) {
		Map<String, List<ImportMetaEvent>> byEventNameGroup = eventList.stream()
				.collect(Collectors.groupingBy(ImportMetaEvent::getEventName));
		final Timestamp currentTime = new Timestamp(System.currentTimeMillis());


		byEventNameGroup.forEach((en, record) -> {
			List<ConfProperty> confPropertyList = new ArrayList<>();
			final List<String> propertyIds = new ArrayList<>();
			record.forEach(r -> {
				// 新增属性
				AddNormalPropertyRequest addNormalPropertyRequest = new AddNormalPropertyRequest();
				addNormalPropertyRequest.setType(PropertyType.事件.name());
				addNormalPropertyRequest.setDataType(r.getPropertyDataType());
				addNormalPropertyRequest.setDisplayName(r.getPropertyDisplayName());
				addNormalPropertyRequest.setName(r.getPropertyName());
				addNormalPropertyRequest.setRemark(r.getPropertyRemark());
				addNormalPropertyRequest.setOrderNum(0);
				addNormalPropertyRequest.setProjectName(projectName);
				AddNormalPropertyResponse addNormalPropertyResponse = normalPropertyService.addNormalProperty(editor,
						addNormalPropertyRequest);
				if (addNormalPropertyResponse.getData() != null) {
					propertyIds.add(addNormalPropertyResponse.getData().getNormalPropertyId());
					ConfProperty confProperty = new ConfProperty();
					confProperty.setDataType(addNormalPropertyRequest.getDataType());
					confProperty.setName(addNormalPropertyRequest.getName());
					confProperty.setDisplayName(addNormalPropertyRequest.getDisplayName());
					confPropertyList.add(confProperty);
				}
			});

			final ImportMetaEvent sample = record.get(0);

			TblMetaEvent metaEvent = metaEventRepository.findTopByProjectNameAndNameIgnoreCase(projectName, en)
					.orElseGet(() -> {
						TblMetaEvent event = new TblMetaEvent();
						event.setMetaEventId(UUID.randomUUID().toString());
						event.setName(en);
						event.setDisplayName(sample.getEventDisplayName());
						event.setChannel(sample.getEventChannel());
						event.setProjectName(projectName);
						event.setTriggerOpportunity(sample.getEventTriggerOpportunity());
						event.setOrderNum(sample.getEventOrderNum());
						event.setIsAccept(true);
						event.setStatus("启用");
//						metaEvent.setSnapshots(addMetaEventRequest.getSnapshots());
//						metaEvent.setTag(
//								addMetaEventRequest.getTag().isEmpty() ? null : String.join(",", addMetaEventRequest.getTag()));
//						metaEvent.setRemark(addMetaEventRequest.getRemark());
//						metaEvent.setGroupName(addMetaEventRequest.getGroupName());
						event.setCreator(editor);
						event.setCreateTime(currentTime);
						return event;
					});
			metaEvent.setUpdateTime(currentTime);
			metaEvent.setUpdater(editor);
			metaEventRepository.save(metaEvent);

			savePropertyRelations(editor, metaEvent.getMetaEventId(), propertyIds);

			ConfUpdate confUpdate = new ConfUpdate();
			confUpdate.setProjectName(projectName);
			confUpdate.setUpdateType(ConfUpdateType.AddProp.getName());
			confUpdate.setConfPropertyList(confPropertyList);
			confUpdate.setType(PropertyType.事件.name());
			confUpdateService.addPropOfProject(confUpdate);
		});

		return byEventNameGroup.size();
	}

	/**
	 * 保存事件属性关联信息
	 *
	 * @param editor      操作者
	 * @param eventId     事件ID
	 * @param propertyIds 属性ID列表
	 */
	private void savePropertyRelations(String editor, String eventId, List<String> propertyIds) {
		Timestamp currentTime = new Timestamp(System.currentTimeMillis());
		List<TblEventProperty> tblEventPropertyList = new ArrayList<TblEventProperty>();
		logger.debug("event {}: adding {} properties.", eventId, propertyIds.size());
		int orderNo = 1;
		if (propertyIds != null) {
			for (String propertyId : propertyIds) {
				TblEventProperty prop = new TblEventProperty();
				prop.setId(UUID.randomUUID().toString());
				prop.setPropertyId(propertyId);
				prop.setMetaEventId(eventId);
				prop.setCreateTime(currentTime);
				prop.setCreator(editor);
				prop.setUpdateTime(currentTime);
				prop.setOrderNum(orderNo++);
				tblEventPropertyList.add(prop);
			}
			if (!tblEventPropertyList.isEmpty()) {
				eventPropertyRepository.saveAll(tblEventPropertyList);
			}
		}
	}

}
