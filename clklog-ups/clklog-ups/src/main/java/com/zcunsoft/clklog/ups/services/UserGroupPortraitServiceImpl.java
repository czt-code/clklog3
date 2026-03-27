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

import com.zcunsoft.clklog.common.utils.SecurityUtils;
import com.zcunsoft.clklog.common.utils.SpringUtils;
import com.zcunsoft.clklog.ups.assemblers.GroupPortraitAssembler;
import com.zcunsoft.clklog.ups.assemblers.GroupPortraitInfoAssembler;
import com.zcunsoft.clklog.ups.domains.UserGroupPortrait;
import com.zcunsoft.clklog.ups.domains.UserGroupPortraitInfo;
import com.zcunsoft.clklog.ups.dto.CommonIdDTO;
import com.zcunsoft.clklog.ups.dto.GroupPortraitDTO;
import com.zcunsoft.clklog.ups.dto.GroupPortraitInfoDTO;
import com.zcunsoft.clklog.ups.dto.ListWithTotalCount;
import com.zcunsoft.clklog.ups.listener.vo.JobRpcEventType;
import com.zcunsoft.clklog.ups.listener.vo.JobRpcEventVo;
import com.zcunsoft.clklog.ups.models.enums.*;
import com.zcunsoft.clklog.ups.models.request.*;
import com.zcunsoft.clklog.ups.models.response.ResponseBase;
import com.zcunsoft.clklog.ups.repository.IUserGroupPortraitInfoRepository;
import com.zcunsoft.clklog.ups.repository.IUserGroupPortraitRepository;
import com.zcunsoft.clklog.ups.rpc.common.JobRpcConstants;
import com.zcunsoft.clklog.ups.util.CronExpressionUtil;
import com.zcunsoft.clklog.ups.util.CrtClkTblUtil;
import com.zcunsoft.clklog.ups.util.ShortIdUtils;
import com.zcunsoft.clklog.ups.util.ValueTypeMapDBTypeUtil;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.criteria.Predicate;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(value = "mysqlTransactionManager")
public class UserGroupPortraitServiceImpl implements IUserGroupPortraitService {

	private static final String TARGET = "t_";

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	private final ICodeService codeService;
	private final IUserGroupPortraitRepository groupPortraitRepository;
	private final IUserGroupPortraitInfoRepository groupPortraitInfoRepository;
	private final CrtClkTblUtil crtClkTblUtil;
	public final NamedParameterJdbcTemplate mysqlJdbcTemplate;

	public UserGroupPortraitServiceImpl(IUserGroupPortraitRepository groupPortraitRepository,
			IUserGroupPortraitInfoRepository groupPortraitInfoRepository, ICodeService codeService,
			CrtClkTblUtil crtClkTblUtil, NamedParameterJdbcTemplate mysqlJdbcTemplate) {
		this.groupPortraitRepository = groupPortraitRepository;
		this.groupPortraitInfoRepository = groupPortraitInfoRepository;
		this.codeService = codeService;
		this.crtClkTblUtil = crtClkTblUtil;
		this.mysqlJdbcTemplate = mysqlJdbcTemplate;
	}

	@Override
	public ResponseBase<String> copy(String portraitId,String name) {
		ErrorCode code = ErrorCode.Success;
		String msg = codeService.getMessage(code);
		String addId = null;
		try {
			Optional<UserGroupPortrait> groupPortrait = groupPortraitRepository.findById(portraitId);
			if (groupPortrait.isPresent() && DeleteEnum.DEL_FLAG_NotDeleted.getValue().equals(groupPortrait.get().getDelFlag())) {
				UserGroupPortrait portraitSrc = groupPortrait.get();
				UserGroupPortrait add = new UserGroupPortrait();
				add.setProjectName(portraitSrc.getProjectName());
				add.setName(TARGET + StringUtils.toRootLowerCase(ShortIdUtils.genId()));
				add.setTableName(ValueTypeMapDBTypeUtil.USER_PORTRAIT + add.getProjectName() + "_" + add.getName());
				add.setDelFlag(DeleteEnum.DEL_FLAG_NotDeleted.getValue());
				add.setJobFlag(JobFlagEnum.StopSchedule.getValue());
				add.setDisplayName(name);
				add.setDescription(portraitSrc.getDescription());
				add.setCreateType(portraitSrc.getCreateType());
				add.setFormula(portraitSrc.getFormula());
				add.setUpdateType(portraitSrc.getUpdateType());
				add.setFrequency(portraitSrc.getFrequency());
				add.setFrequencyValue(portraitSrc.getFrequencyValue());
				add.setFrequencyTime(portraitSrc.getFrequencyTime());
				add.setReturnUserLimitSetting(portraitSrc.getReturnUserLimitSetting());
				add.setMatchUserJson(null);
				add.setLastExecuteStartTime(null);
				add.setLastExecuteEndTime(null);
				add.setLastExecuteStatus(null);
				add.setCreateTime(new Timestamp(System.currentTimeMillis()));
				add.setCreateBy(SecurityUtils.getUsername());
				add = groupPortraitRepository.save(add);

				crtClkTblUtil.createReplacingTable(add.getTableName(), ValueTypeMapDBTypeUtil.getMapType("String"));

				List<UserGroupPortraitInfo> list2 = groupPortraitInfoRepository
						.findByGroupPortrait_idAndDelFlagOrderByOrderNoAsc(portraitId,
								DeleteEnum.DEL_FLAG_NotDeleted.getValue());


				if(list2 != null && !list2.isEmpty()){
					List<UserGroupPortraitInfo> listNew = new ArrayList<>(list2.size());
					for(UserGroupPortraitInfo infoSrc : list2){
						UserGroupPortraitInfo info = new UserGroupPortraitInfo();
						info.setGroupPortrait(add);
						info.setName(infoSrc.getName());
						info.setType(infoSrc.getType());
						info.setFormula(infoSrc.getFormula());
						info.setOrderNo(infoSrc.getOrderNo());
						info.setDelFlag(DeleteEnum.DEL_FLAG_NotDeleted.getValue());
						info.setCreateBy(SecurityUtils.getUsername());
						info.setCreateTime(new Timestamp(System.currentTimeMillis()));
						listNew.add(info);
					}
					groupPortraitInfoRepository.saveAll(listNew);
				}

				if (UpdateType.AUTO.getName().equals(add.getUpdateType())) {
					String cron = CronExpressionUtil.getCron(add.getFrequency(), add.getFrequencyTime(), add.getFrequencyValue());
					if (StringUtils.isNotBlank(cron)) {
						JobRpcEventType eventType = JobRpcEventType.Add;
						SpringUtils.publishEvent(new JobRpcEventVo(this, ValueTypeMapDBTypeUtil.USER_PORTRAIT + add.getId(), add.getTableName(), JobRpcConstants.JOB_UPS_QUEUE, cron, eventType));
					}
				}

				addId = add.getId();
			}else{
				code = ErrorCode.Failed;
				msg = codeService.getMessage(code);
				logger.info("参数数据不存在或已删除,id:{}",portraitId);
			}
		}catch (Exception e){
			logger.error("portraitId:{},msg ",portraitId, e);
			code = ErrorCode.Failed;
			msg = codeService.getMessage(code);
		}
		return new ResponseBase<String>(code, msg, addId);
	}

	@Override
	public ResponseBase<CommonIdDTO> add(UserGroupPortraitAddModel model) {
		UserGroupPortrait add = null;
		CommonIdDTO idDTO = new CommonIdDTO();
		ErrorCode code = ErrorCode.Success;
		String msg = codeService.getMessage(code);
		try {
			add = new UserGroupPortrait();
			add.setDelFlag(DeleteEnum.DEL_FLAG_NotDeleted.getValue());
			add.setDisplayName(model.getDisplayName());
			add.setProjectName(model.getProjectName());
			add.setName(TARGET + StringUtils.toRootLowerCase(ShortIdUtils.genId()));
			add.setMatchUserJson(null);
			add.setTableName(ValueTypeMapDBTypeUtil.USER_PORTRAIT + add.getProjectName() + "_" + add.getName());
			add.setJobFlag(JobFlagEnum.StopSchedule.getValue());
			add.setCreateType(model.getCreateType());
			add.setFormula(model.getFormula());
			add.setCreateTime(new Timestamp(System.currentTimeMillis()));
			add.setCreateBy(SecurityUtils.getUsername());

			add = groupPortraitRepository.save(add);
			idDTO.setId(add.getId());

			crtClkTblUtil.createReplacingTable(add.getTableName(), ValueTypeMapDBTypeUtil.getMapType("String"));

		} catch (Exception e) {
			logger.error("", e);
			code = ErrorCode.Failed;
			msg = codeService.getMessage(code);
		}
		ResponseBase<CommonIdDTO> resp = new ResponseBase<CommonIdDTO>(code, msg, idDTO);
		return resp;
	}

	@Override
	public ResponseBase<Boolean> update(UserGroupPortraitUpdateModel model) {
		boolean isOk = false;
		ErrorCode code = ErrorCode.Success;
		String msg = codeService.getMessage(code);
		try {
			Optional<UserGroupPortrait> optApp = groupPortraitRepository.findById(model.getId());
			if (optApp.isPresent() && DeleteEnum.DEL_FLAG_NotDeleted.getValue().equals(optApp.get().getDelFlag())) {
				UserGroupPortrait update = optApp.get();
				update.setDisplayName(model.getDisplayName());
				update.setCreateType(model.getCreateType());
				update.setFormula(model.getFormula());
				update.setUpdateTime(new Timestamp(System.currentTimeMillis()));
				update.setUpdateBy(SecurityUtils.getUsername());
				groupPortraitRepository.save(update);
				isOk = true;
			} else {
				code = ErrorCode.Failed;
				msg = codeService.getMessage(code);
			}
		} catch (Exception e) {
			logger.error("", e);
			code = ErrorCode.Failed;
			msg = codeService.getMessage(code);
		}
		ResponseBase<Boolean> resp = new ResponseBase<Boolean>(code, msg, isOk);
		return resp;
	}

	@Override
	public ResponseBase<Boolean> delete(String id) {
		boolean isOk = false;
		ErrorCode code = ErrorCode.Failed;
		try {
			Optional<UserGroupPortrait> optApp = groupPortraitRepository.findById(id);
			if (optApp.isPresent()) {
				UserGroupPortrait userPortrait = optApp.get();
				userPortrait.setDelFlag(DeleteEnum.DEL_FLAG_Deleted.getValue());
				userPortrait.setUpdateTime(new Timestamp(System.currentTimeMillis()));
				userPortrait.setUpdateBy(SecurityUtils.getUsername());
				groupPortraitRepository.save(userPortrait);

				if (JobFlagEnum.Scheduling.getValue().equals(userPortrait.getJobFlag())) {
					SpringUtils.publishEvent(new JobRpcEventVo(this,
							ValueTypeMapDBTypeUtil.USER_PORTRAIT + userPortrait.getId(), userPortrait.getTableName(),
							JobRpcConstants.JOB_UPS_QUEUE, null, JobRpcEventType.Delete));
				}

				List<UserGroupPortraitInfo> list2 = groupPortraitInfoRepository
						.findByGroupPortrait_idAndDelFlagOrderByOrderNoAsc(id,
								DeleteEnum.DEL_FLAG_NotDeleted.getValue());

				if (list2 != null && !list2.isEmpty()) {
					list2.forEach(p -> {
						p.setDelFlag(DeleteEnum.DEL_FLAG_Deleted.getValue());
						p.setUpdateTime(new Timestamp(System.currentTimeMillis()));
						p.setUpdateBy(SecurityUtils.getUsername());
					});
					groupPortraitInfoRepository.saveAll(list2);
				}

				isOk = true;
				code = ErrorCode.Success;
			}
		} catch (Exception e) {
			logger.error("", e);
		}
		ResponseBase<Boolean> resp = new ResponseBase<Boolean>(code, codeService.getMessage(code), isOk);
		return resp;
	}

	@Override
	public ResponseBase<Boolean> editUpdateType(UserGroupPortraitEditModel model) {
		boolean isOk = false;
		ErrorCode code = ErrorCode.Failed;
		try {
			Optional<UserGroupPortrait> labelSet = groupPortraitRepository.findById(model.getId());
			if (labelSet.isPresent() && DeleteEnum.DEL_FLAG_NotDeleted.getValue().equals(labelSet.get().getDelFlag())) {
				UserGroupPortrait update = labelSet.get();
				update.setUpdateType(model.getUpdateType());
				update.setFrequency(model.getFrequency());
				update.setFrequencyValue(model.getFrequencyValue());
				update.setFrequencyTime(model.getFrequencyTime());
				update.setReturnUserLimitSetting(model.getReturnUserLimitSetting());
				update.setUpdateTime(new Timestamp(System.currentTimeMillis()));
				update.setUpdateBy(SecurityUtils.getUsername());
				groupPortraitRepository.save(update);

				if (JobFlagEnum.Scheduling.getValue().equals(update.getJobFlag())
						&& UpdateType.MENU.getName().equals(update.getUpdateType())) {
					SpringUtils.publishEvent(new JobRpcEventVo(this,
							ValueTypeMapDBTypeUtil.USER_PORTRAIT + update.getId(), update.getTableName(),
							JobRpcConstants.JOB_UPS_QUEUE, null, JobRpcEventType.Delete));
				} else if (UpdateType.AUTO.getName().equals(update.getUpdateType())) {
					String cron = CronExpressionUtil.getCron(update.getFrequency(), update.getFrequencyTime(),
							update.getFrequencyValue());
					if (StringUtils.isNotBlank(cron)) {
						JobRpcEventType eventType = JobRpcEventType.Update;
						if (JobFlagEnum.StopSchedule.getValue().equals(update.getJobFlag())) {// 新增
							eventType = JobRpcEventType.Add;
						}
						SpringUtils.publishEvent(
								new JobRpcEventVo(this, ValueTypeMapDBTypeUtil.USER_PORTRAIT + update.getId(),
										update.getTableName(), JobRpcConstants.JOB_UPS_QUEUE, cron, eventType));
					}
				}

				isOk = true;
				code = ErrorCode.Success;
			} else {
				logger.info("数据不存在或已删除 id:{}", model.getId());
			}
		} catch (Exception e) {
			logger.error("", e);
		}
		ResponseBase<Boolean> resp = new ResponseBase<Boolean>(code, codeService.getMessage(code), isOk);
		return resp;
	}

	@Override
	public ResponseBase<GroupPortraitDTO> get(String id, String userId) {
		GroupPortraitDTO dto = null;
		ErrorCode code = ErrorCode.Failed;
		try {
			Optional<UserGroupPortrait> portraitOp = groupPortraitRepository.findById(id);
			if (portraitOp.isPresent()) {
				UserGroupPortrait portrait = portraitOp.get();
				if (DeleteEnum.DEL_FLAG_NotDeleted.getValue().equals(portrait.getDelFlag())) {
					dto = new GroupPortraitAssembler(userId).toDTO(portrait);
					code = ErrorCode.Success;
				}
			}
		} catch (Exception e) {
			logger.error("", e);
		}
		ResponseBase<GroupPortraitDTO> resp = new ResponseBase<GroupPortraitDTO>(code, codeService.getMessage(code),
				dto);
		return resp;
	}

	@Override
	public ResponseBase<ListWithTotalCount<GroupPortraitDTO>> getPageList(UserGroupPortraitQueryModel queryReq) {
		ErrorCode code = ErrorCode.Failed;
		ListWithTotalCount<GroupPortraitDTO> list = null;
		try {
			Pageable pageable = PageRequest.of(queryReq.getPageIndex() - 1, queryReq.getPageSize(),
					Sort.by(Direction.DESC, "createTime"));

			Specification<UserGroupPortrait> spec = (root, query, cb) -> {
				List<Predicate> predicates = new ArrayList<Predicate>();
				predicates.add(cb.equal(root.get("delFlag"), DeleteEnum.DEL_FLAG_NotDeleted.getValue()));
				if (StringUtils.isNotBlank(queryReq.getProjectName())) {
					predicates.add(cb.equal(root.get("projectName"), queryReq.getProjectName()));
				}
				if (StringUtils.isNotBlank(queryReq.getUpdateType())) {
					predicates.add(cb.equal(root.get("updateType"), queryReq.getUpdateType()));
				}
				if (queryReq.getStartMatchTime() != null) {
					predicates.add(cb.greaterThanOrEqualTo(root.get("lastExecuteStartTime"), queryReq.getStartMatchTime()));
				}
				if (queryReq.getEndMatchTime() != null) {
					Calendar instance = Calendar.getInstance();
					instance.setTime(queryReq.getEndMatchTime());
					instance.add(Calendar.DAY_OF_YEAR,1);
					predicates.add(cb.lessThan(root.get("lastExecuteStartTime"), instance.getTime()));
				}
				if (StringUtils.isNotBlank(queryReq.getSearch())) {
					predicates.add(cb.or(cb.like(root.get("name"), "%" + queryReq.getSearch() + "%"),
							cb.like(root.get("displayName"), "%" + queryReq.getSearch() + "%")));
				}
				if (!predicates.isEmpty()) {
					return cb.and(predicates.toArray(new Predicate[0]));
				} else {
					return null;
				}
			};

			Page<UserGroupPortrait> pageresult = groupPortraitRepository.findAll(spec, pageable);
			List<GroupPortraitDTO> dtoList = new GroupPortraitAssembler(SecurityUtils.getUsername())
					.toDTOList(pageresult.getContent());
			list = new ListWithTotalCount<GroupPortraitDTO>(dtoList, (int) pageresult.getTotalElements());
			code = ErrorCode.Success;
		} catch (Exception e) {
			logger.error("", e);
		}
		ResponseBase<ListWithTotalCount<GroupPortraitDTO>> resp = new ResponseBase<ListWithTotalCount<GroupPortraitDTO>>(
				code, codeService.getMessage(code), list);
		return resp;
	}

	@Override
	public ResponseBase<CommonIdDTO> addInfo(UserGroupPortraitInfoAddModel model) {
		CommonIdDTO idDTO = new CommonIdDTO();
		ErrorCode code = ErrorCode.Success;
		String msg = codeService.getMessage(code);
		try {
			UserGroupPortrait groupPortrait = groupPortraitRepository.findById(model.getId()).orElse(null);
			if (groupPortrait != null && DeleteEnum.DEL_FLAG_NotDeleted.getValue().equals(groupPortrait.getDelFlag())) {
				long count = groupPortrait.getGroupPortraitInfos().stream()
						.filter(gpi -> DeleteEnum.DEL_FLAG_NotDeleted.getValue() == gpi.getDelFlag()).count();
				UserGroupPortraitInfo info = new UserGroupPortraitInfo();
				info.setGroupPortrait(groupPortrait);
				info.setName(model.getName());
				info.setType(model.getType());
				info.setFormula(model.getFormula());
				info.setOrderNo(Long.valueOf(count + 1).intValue());
				info.setDelFlag(DeleteEnum.DEL_FLAG_NotDeleted.getValue());
				info.setCreateBy(SecurityUtils.getUsername());
				info.setCreateTime(new Timestamp(System.currentTimeMillis()));
				UserGroupPortraitInfo saved = groupPortraitInfoRepository.save(info);
				idDTO.setId(saved.getId());
			} else {
				code = ErrorCode.Failed;
				msg = codeService.getMessage(code);
			}
		} catch (Exception e) {
			logger.error("", e);
			code = ErrorCode.Failed;
			msg = codeService.getMessage(code);
		}
		ResponseBase<CommonIdDTO> resp = new ResponseBase<CommonIdDTO>(code, msg, idDTO);
		return resp;
	}

	@Override
	public ResponseBase<Boolean> editInfo(UserGroupPortraitInfoEditModel model) {
		boolean isOk = false;
		ErrorCode code = ErrorCode.Failed;
		try {
			Optional<UserGroupPortraitInfo> info = groupPortraitInfoRepository.findById(model.getId());
			if (info.isPresent() && DeleteEnum.DEL_FLAG_NotDeleted.getValue().equals(info.get().getDelFlag())) {
				UserGroupPortraitInfo update = info.get();
				update.setName(model.getName());
				update.setType(model.getType());
				update.setFormula(model.getFormula());
				update.setUpdateTime(new Timestamp(System.currentTimeMillis()));
				update.setUpdateBy(SecurityUtils.getUsername());
				groupPortraitInfoRepository.save(update);
				isOk = true;
				code = ErrorCode.Success;
			} else {
				logger.info("数据不存在或已删除 id:{}", model.getId());
			}
		} catch (Exception e) {
			logger.error("", e);
		}
		ResponseBase<Boolean> resp = new ResponseBase<Boolean>(code, codeService.getMessage(code), isOk);
		return resp;
	}

	@Override
	public ResponseBase<Boolean> deleteInfo(String id) {
		boolean isOk = false;
		ErrorCode code = ErrorCode.Failed;
		try {
			Optional<UserGroupPortraitInfo> optApp = groupPortraitInfoRepository.findById(id);
			if (optApp.isPresent()) {
				UserGroupPortraitInfo info = optApp.get();
				info.setDelFlag(DeleteEnum.DEL_FLAG_Deleted.getValue());
				info.setUpdateTime(new Timestamp(System.currentTimeMillis()));
				info.setUpdateBy(SecurityUtils.getUsername());
				groupPortraitInfoRepository.save(info);
				isOk = true;
				code = ErrorCode.Success;
			}
		} catch (Exception e) {
			logger.error("", e);
		}
		ResponseBase<Boolean> resp = new ResponseBase<Boolean>(code, codeService.getMessage(code), isOk);
		return resp;
	}

	@Override
	public UserGroupPortraitInfo getInfo(String id) {
		return groupPortraitInfoRepository.findByIdFetchGroupPortrait(id).orElse(null);
	}

	@Override
	public ResponseBase<List<GroupPortraitInfoDTO>> listInfo(String portraitId) {
		ErrorCode code = ErrorCode.Failed;
		List<GroupPortraitInfoDTO> list = null;
		try {
			List<UserGroupPortraitInfo> list2 = groupPortraitInfoRepository
					.findByGroupPortrait_idAndDelFlagOrderByOrderNoAsc(portraitId,
							DeleteEnum.DEL_FLAG_NotDeleted.getValue());
			list = new GroupPortraitInfoAssembler().toDTOList(list2);
			code = ErrorCode.Success;
		} catch (Exception e) {
			logger.error("", e);
		}
		ResponseBase<List<GroupPortraitInfoDTO>> resp = new ResponseBase<List<GroupPortraitInfoDTO>>(code,
				codeService.getMessage(code), list);
		return resp;
	}

	@Override
	public ResponseBase<Boolean> jobFlag(String id, Integer jobFlag) {
		boolean isOk = false;
		ErrorCode code = ErrorCode.Failed;
		try {
			Optional<UserGroupPortrait> optApp = groupPortraitRepository.findById(id);
			if (optApp.isPresent()) {
				UserGroupPortrait userTag = optApp.get();
				userTag.setJobFlag(jobFlag);
				userTag.setUpdateTime(new Timestamp(System.currentTimeMillis()));
				userTag.setUpdateBy("jobFlag");
				groupPortraitRepository.save(userTag);

				isOk = true;
				code = ErrorCode.Success;
			}
		} catch (Exception e) {
			logger.error("", e);
		}
		ResponseBase<Boolean> resp = new ResponseBase<Boolean>(code, codeService.getMessage(code), isOk);
		return resp;
	}

	@Override
	public ResponseBase<Boolean> tagRunStatus(UserTagRunStatusModel model) {
		boolean isOk = false;
		ErrorCode code = ErrorCode.Failed;
		try {
			Optional<UserGroupPortrait> optApp = groupPortraitRepository.findById(model.getId());
			if (optApp.isPresent()) {
				UserGroupPortrait portrait = optApp.get();
				if (model.getLastExecuteStartTime() != null) {
					portrait.setLastExecuteStartTime(model.getLastExecuteStartTime());
				}
				if (model.getLastExecuteEndTime() != null) {
					portrait.setLastExecuteEndTime(model.getLastExecuteEndTime());
				}
				if (model.getLastExecuteStatus() != null) {
					portrait.setLastExecuteStatus(model.getLastExecuteStatus());
				}
				if (model.getMatchUserJson() != null) {
					portrait.setMatchUserJson(model.getMatchUserJson());
				}
				portrait.setUpdateTime(new Timestamp(System.currentTimeMillis()));
				portrait.setUpdateBy("task");
				groupPortraitRepository.save(portrait);

				isOk = true;
				code = ErrorCode.Success;
			}
		} catch (Exception e) {
			logger.error("", e);
		}
		ResponseBase<Boolean> resp = new ResponseBase<Boolean>(code, codeService.getMessage(code), isOk);
		return resp;
	}

	@Override
	public List<UserGroupPortrait> loadRpcJobAddData() {
		Specification<UserGroupPortrait> spec = (root, query, cb) -> {
			List<Predicate> predicates = new ArrayList<Predicate>();
			predicates.add(cb.equal(root.get("delFlag"), DeleteEnum.DEL_FLAG_NotDeleted.getValue()));
			predicates.add(cb.equal(root.get("updateType"), UpdateType.AUTO.getName()));
			predicates.add(cb.equal(root.get("jobFlag"), JobFlagEnum.StopSchedule.getValue()));
			if (!predicates.isEmpty()) {
				return cb.and(predicates.toArray(new Predicate[0]));
			} else {
				return null;
			}
		};
		return groupPortraitRepository.findAll(spec);
	}

	@Override
	public List<UserGroupPortrait> loadRpcJobDeleteData() {
		Specification<UserGroupPortrait> spec = (root, query, cb) -> {
			List<Predicate> predicates = new ArrayList<Predicate>();
			Predicate jobFlag = cb.equal(root.get("jobFlag"), JobFlagEnum.Scheduling.getValue());
			Predicate updateType = cb.equal(root.get("updateType"), UpdateType.MENU.getName());
			Predicate delFlag = cb.equal(root.get("delFlag"), DeleteEnum.DEL_FLAG_Deleted.getValue());
			// 条件 c = 'd' OR f = 'e'
			Predicate orCondition = cb.or(updateType, delFlag);
			predicates.add(cb.and(jobFlag, orCondition));
			if (!predicates.isEmpty()) {
				return cb.and(predicates.toArray(new Predicate[0]));
			} else {
				return null;
			}
		};
		return groupPortraitRepository.findAll(spec);
	}

}
