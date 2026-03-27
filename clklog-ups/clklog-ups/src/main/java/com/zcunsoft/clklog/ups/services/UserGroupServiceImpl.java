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
import com.zcunsoft.clklog.ups.assemblers.UserGroupAssembler;
import com.zcunsoft.clklog.ups.domains.UserGroup;
import com.zcunsoft.clklog.ups.dto.CommonIdDTO;
import com.zcunsoft.clklog.ups.dto.ListWithTotalCount;
import com.zcunsoft.clklog.ups.dto.UserGroupDTO;
import com.zcunsoft.clklog.ups.listener.vo.JobRpcEventType;
import com.zcunsoft.clklog.ups.listener.vo.JobRpcEventVo;
import com.zcunsoft.clklog.ups.models.enums.*;
import com.zcunsoft.clklog.ups.models.request.*;
import com.zcunsoft.clklog.ups.models.response.ResponseBase;
import com.zcunsoft.clklog.ups.repository.IUserGroupRepository;
import com.zcunsoft.clklog.ups.rpc.common.JobRpcConstants;
import com.zcunsoft.clklog.ups.util.CronExpressionUtil;
import com.zcunsoft.clklog.ups.util.CrtClkTblUtil;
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.criteria.Predicate;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.*;

@Service
@Transactional(value = "mysqlTransactionManager")
public class UserGroupServiceImpl implements IUserGroupService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final ICodeService codeService;
    private final IUserGroupRepository userGroupRepository;

    private final CrtClkTblUtil crtClkTblUtil;


    public UserGroupServiceImpl(IUserGroupRepository userGroupRepository, ICodeService codeService, CrtClkTblUtil crtClkTblUtil) {
        this.userGroupRepository = userGroupRepository;
        this.codeService = codeService;
        this.crtClkTblUtil = crtClkTblUtil;
    }

    @Override
    public ResponseBase<UserGroupDTO> get(String id,String userId) {
        UserGroupDTO dto = null;
        ErrorCode code = ErrorCode.Failed;
        try {
            Optional<UserGroup> labelSet = userGroupRepository.findById(id);
            if (labelSet.isPresent()) {
                UserGroup label = labelSet.get();
                if (label.getDelFlag() == 0) {
                    dto = new UserGroupAssembler(userId).toDTO(label);
                    code = ErrorCode.Success;
                }
            }
        } catch (Exception e) {
            logger.error("", e);
        }
        ResponseBase<UserGroupDTO> resp = new ResponseBase<UserGroupDTO>(code, codeService.getMessage(code), dto);
        return resp;
    }

    @Override
    public ResponseBase<CommonIdDTO> add(UserGroupAddModel model) {
        UserGroup add = null;
        CommonIdDTO idDTO = new CommonIdDTO();
        ErrorCode code = ErrorCode.Success;
        String msg = codeService.getMessage(code);
        try {
            Specification<UserGroup> spec = (root, query, cb) -> {
                List<Predicate> predicates = new ArrayList<Predicate>();
                predicates.add(cb.equal(root.get("name"), StringUtils.toRootLowerCase(model.getName())));
                predicates.add(cb.equal(root.get("delFlag"), DeleteEnum.DEL_FLAG_NotDeleted.getValue()));
                if (StringUtils.isNotBlank(model.getProjectName())) {
                    predicates.add(cb.equal(root.get("projectName"), model.getProjectName()));
                }
                Predicate[] pre = new Predicate[predicates.size()];
                return cb.and(predicates.toArray(pre));
            };
            Optional<UserGroup> optApp = userGroupRepository.findOne(spec);
            if (optApp.isPresent()) {
                code = ErrorCode.Failed;
                msg = codeService.getMessage(code);
                logger.info("标签标识重复 name:{}", model.getName());
            } else {
                add = new UserGroup();
                add.setMatchUserCount(null);
                add.setDelFlag(DeleteEnum.DEL_FLAG_NotDeleted.getValue());
                add.setName(StringUtils.toRootLowerCase(model.getName()));
                add.setTableName(ValueTypeMapDBTypeUtil.USER_GROUP + model.getProjectName()+"_"+add.getName());
                add.setDisplayName(model.getDisplayName());
                add.setStatus(StatusEnum.ENABLE.getName());
                add.setJobFlag(JobFlagEnum.StopSchedule.getValue());
                add.setUpdateType(model.getUpdateType());
                add.setFrequency(model.getFrequency());
                add.setFrequencyValue(model.getFrequencyValue());
                add.setFrequencyTime(model.getFrequencyTime());
                add.setReturnUserLimitSetting(model.getReturnUserLimitSetting());
                add.setCreateType(model.getCreateType());
                add.setFormula(model.getFormula());
                add.setDescription(model.getDescription());
                add.setProjectName(model.getProjectName());
                Timestamp ts = new Timestamp(System.currentTimeMillis());
                add.setCreateTime(ts);
                add.setCreateBy(SecurityUtils.getUsername());

                add = userGroupRepository.save(add);

                if(UpdateType.AUTO.getName().equals(add.getUpdateType())) {
                    String cron = CronExpressionUtil.getCron(add.getFrequency(), add.getFrequencyTime(),add.getFrequencyValue());
                    if (StringUtils.isNotBlank(cron)) {
                        SpringUtils.publishEvent(new JobRpcEventVo(this, ValueTypeMapDBTypeUtil.USER_GROUP + add.getId(), add.getTableName(), JobRpcConstants.JOB_UPS_QUEUE, cron, JobRpcEventType.Add));
                    }
                }

                idDTO.setId(add.getId());
                crtClkTblUtil.createReplacingTable(add.getTableName(), ValueTypeMapDBTypeUtil.getMapType("String"));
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
    public ResponseBase<Boolean> edit(UserGroupEditModel model) {
        boolean isOk = false;
        ErrorCode code = ErrorCode.Failed;
        try {
            Optional<UserGroup> labelSet = userGroupRepository.findById(model.getId());
            if (labelSet.isPresent() && labelSet.get().getDelFlag() == 0) {
                UserGroup add = labelSet.get();
                add.setDisplayName(model.getDisplayName());
                add.setUpdateType(model.getUpdateType());
                add.setFrequency(model.getFrequency());
                add.setFrequencyValue(model.getFrequencyValue());
                add.setFrequencyTime(model.getFrequencyTime());
                add.setReturnUserLimitSetting(model.getReturnUserLimitSetting());
                add.setCreateType(model.getCreateType());
                add.setFormula(model.getFormula());
                add.setDescription(model.getDescription());
                Timestamp ts = new Timestamp(System.currentTimeMillis());
                add.setUpdateTime(ts);
                add.setUpdateBy(SecurityUtils.getUsername());
                userGroupRepository.save(add);
                isOk = true;
                code = ErrorCode.Success;

                if(JobFlagEnum.Scheduling.getValue().equals(add.getJobFlag()) && UpdateType.MENU.getName().equals(add.getUpdateType())) {
                    SpringUtils.publishEvent(new JobRpcEventVo(this, ValueTypeMapDBTypeUtil.USER_GROUP + add.getId(), add.getTableName(), JobRpcConstants.JOB_UPS_QUEUE, null, JobRpcEventType.Delete));
                }else if (UpdateType.AUTO.getName().equals(add.getUpdateType())) {
                    String cron = CronExpressionUtil.getCron(add.getFrequency(), add.getFrequencyTime(),add.getFrequencyValue());
                    if (StringUtils.isNotBlank(cron)) {
                        JobRpcEventType eventType = JobRpcEventType.Update;
                        if(JobFlagEnum.StopSchedule.getValue().equals(add.getJobFlag())){//新增
                            eventType = JobRpcEventType.Add;
                        }
                        SpringUtils.publishEvent(new JobRpcEventVo(this, ValueTypeMapDBTypeUtil.USER_GROUP + add.getId(), add.getTableName(), JobRpcConstants.JOB_UPS_QUEUE, cron, eventType));
                    }
                }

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
    public ResponseBase<Boolean> checkNameExist(UserTagCheckModel model) {
        boolean isOk = false;
        ErrorCode code = ErrorCode.Success;
        try {
            Specification<UserGroup> spec = (root, query, cb) -> {
                List<Predicate> predicates = new ArrayList<Predicate>();
                predicates.add(cb.equal(root.get("name"), StringUtils.toRootLowerCase(model.getName())));
                predicates.add(cb.equal(root.get("delFlag"), DeleteEnum.DEL_FLAG_NotDeleted.getValue()));
                if (StringUtils.isNotBlank(model.getProjectName())) {
                    predicates.add(cb.equal(root.get("projectName"), model.getProjectName()));
                }
                Predicate[] pre = new Predicate[predicates.size()];
                return cb.and(predicates.toArray(pre));
            };
            Optional<UserGroup> optApp = userGroupRepository.findOne(spec);
            if (optApp.isPresent()) {
                isOk = true;
                logger.info("标签标识重复 key:{}", model.getName());
            }
        } catch (Exception e) {
            logger.error("", e);
        }
        ResponseBase<Boolean> resp = new ResponseBase<Boolean>(code, codeService.getMessage(code), isOk);
        return resp;
    }

    @Override
    public ResponseBase<Boolean> status(UserTagStatusModel model) {
        boolean isOk = false;
        ErrorCode code = ErrorCode.Failed;
        try {
            Optional<UserGroup> labelSet = userGroupRepository.findById(model.getId());
            if (labelSet.isPresent() && labelSet.get().getDelFlag() == 0) {
                UserGroup add = labelSet.get();
                add.setStatus(model.getStatus());
                add.setUpdateTime(new Timestamp(System.currentTimeMillis()));
                add.setUpdateBy(SecurityUtils.getUsername());
                userGroupRepository.save(add);
                isOk = true;
                code = ErrorCode.Success;

                if(StatusEnum.SUSPEND.getName().equals(add.getStatus()) && JobFlagEnum.Scheduling.getValue().equals(add.getJobFlag())) {
                    SpringUtils.publishEvent(new JobRpcEventVo(this, ValueTypeMapDBTypeUtil.USER_GROUP + add.getId(), add.getTableName(), JobRpcConstants.JOB_UPS_QUEUE, null, JobRpcEventType.Delete));
                }else
                if(StatusEnum.ENABLE.getName().equals(add.getStatus())
                        && UpdateType.AUTO.getName().equals(add.getUpdateType())
                        && JobFlagEnum.StopSchedule.getValue().equals(add.getJobFlag())) {
                    String cron = CronExpressionUtil.getCron(add.getFrequency(), add.getFrequencyTime(),add.getFrequencyValue());
                    if (StringUtils.isNotBlank(cron)) {
                        SpringUtils.publishEvent(new JobRpcEventVo(this, ValueTypeMapDBTypeUtil.USER_GROUP + add.getId(), add.getTableName(), JobRpcConstants.JOB_UPS_QUEUE, cron, JobRpcEventType.Add));
                    }
                }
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
    public ResponseBase<Boolean> tagRunStatus(UserTagRunStatusModel model) {
        boolean isOk = false;
        ErrorCode code = ErrorCode.Failed;
        try {
            Optional<UserGroup> optApp = userGroupRepository.findById(model.getId());
            if (optApp.isPresent()) {
                UserGroup group = optApp.get();
                if(model.getLastExecuteStartTime() !=null){
                    group.setLastExecuteStartTime(model.getLastExecuteStartTime());
                }
                if(model.getLastExecuteEndTime() !=null){
                    group.setLastExecuteEndTime(model.getLastExecuteEndTime());
                }
                if(model.getLastExecuteStatus() !=null){
                    group.setLastExecuteStatus(model.getLastExecuteStatus());
                }
                if(model.getMatchUserCount() !=null){
                    group.setMatchUserCount(model.getMatchUserCount());
                }
                group.setUpdateTime( new Timestamp(System.currentTimeMillis()));
                group.setUpdateBy("task");
                userGroupRepository.save(group);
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
    public ResponseBase<Boolean> jobFlag(String id,Integer jobFlag) {
        boolean isOk = false;
        ErrorCode code = ErrorCode.Failed;
        try {
            Optional<UserGroup> optApp = userGroupRepository.findById(id);
            if (optApp.isPresent()) {
                UserGroup group = optApp.get();
                group.setJobFlag(jobFlag);
                group.setUpdateTime(new Timestamp(System.currentTimeMillis()));
                group.setUpdateBy("jobFlag");
                userGroupRepository.save(group);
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
    public ResponseBase<Boolean> delete(String id) {
        boolean isOk = false;
        ErrorCode code = ErrorCode.Failed;
        try {
            Optional<UserGroup> optApp = userGroupRepository.findById(id);
            if (optApp.isPresent()) {
                UserGroup userGroup = optApp.get();
                userGroup.setDelFlag(DeleteEnum.DEL_FLAG_Deleted.getValue());
                Timestamp ts = new Timestamp(System.currentTimeMillis());
                userGroup.setUpdateTime(ts);
                userGroup.setUpdateBy(SecurityUtils.getUsername());
                userGroupRepository.save(userGroup);
                isOk = true;
                code = ErrorCode.Success;

                if(JobFlagEnum.Scheduling.getValue().equals(userGroup.getJobFlag())) {
                    SpringUtils.publishEvent(new JobRpcEventVo(this, ValueTypeMapDBTypeUtil.USER_GROUP + userGroup.getId(), userGroup.getTableName(), JobRpcConstants.JOB_UPS_QUEUE, null, JobRpcEventType.Delete));
                }
            }
        } catch (Exception e) {
            logger.error("", e);
        }
        ResponseBase<Boolean> resp = new ResponseBase<Boolean>(code, codeService.getMessage(code), isOk);
        return resp;
    }

    @Override
    public ResponseBase<ListWithTotalCount<UserGroupDTO>> getPageList(UserGroupQueryModel queryReq) {
        ErrorCode code = ErrorCode.Failed;
        ListWithTotalCount<UserGroupDTO> list = null;
        try {
            Pageable pageable = PageRequest.of(queryReq.getPageIndex() - 1,
                    queryReq.getPageSize(),
                    Sort.by(Direction.DESC, "createTime"));

            Specification<UserGroup> spec = (root, query, cb) -> {
                List<Predicate> predicates = new ArrayList<Predicate>();
                predicates.add(cb.equal(root.get("delFlag"), DeleteEnum.DEL_FLAG_NotDeleted.getValue()));
                if (StringUtils.isNotBlank(queryReq.getProjectName())) {
                    predicates.add(cb.equal(root.get("projectName"), queryReq.getProjectName()));
                }
                if (StringUtils.isNotBlank(queryReq.getStatus())) {
                    predicates.add(cb.equal(root.get("status"), queryReq.getStatus()));
                }
                if (StringUtils.isNotBlank(queryReq.getUpdateType())) {
                    predicates.add(cb.equal(root.get("updateType"), queryReq.getUpdateType()));
                }
                if (StringUtils.isNotBlank(queryReq.getCreateType())) {
                    predicates.add(cb.equal(root.get("createType"), queryReq.getCreateType()));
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
                    predicates.add(cb.or(cb.like(root.get("name"), "%" + queryReq.getSearch() + "%"), cb.like(root.get("displayName"), "%" + queryReq.getSearch() + "%")));
                }

                if (!predicates.isEmpty()) {
                    return cb.and(predicates.toArray(new Predicate[0]));
                } else {
                    return null;
                }
            };

            Page<UserGroup> pageresult = userGroupRepository.findAll(spec, pageable);
            List<UserGroupDTO> dtoList = new UserGroupAssembler(SecurityUtils.getUsername()).toDTOList(pageresult.getContent());
            list = new ListWithTotalCount<UserGroupDTO>(dtoList, (int) pageresult.getTotalElements());
            code = ErrorCode.Success;
        } catch (Exception e) {
            logger.error("", e);
        }
        ResponseBase<ListWithTotalCount<UserGroupDTO>> resp = new ResponseBase<ListWithTotalCount<UserGroupDTO>>(code,
                codeService.getMessage(code), list);
        return resp;
    }

    @Override
    public List<UserGroup> loadRpcJobAddData() {
        Specification<UserGroup> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<Predicate>();
            predicates.add(cb.equal(root.get("delFlag"), DeleteEnum.DEL_FLAG_NotDeleted.getValue()));
            predicates.add(cb.equal(root.get("status"), StatusEnum.ENABLE.getName()));
            predicates.add(cb.equal(root.get("updateType"), UpdateType.AUTO.getName()));
            predicates.add(cb.equal(root.get("jobFlag"), JobFlagEnum.StopSchedule.getValue()));
            if (!predicates.isEmpty()) {
                return cb.and(predicates.toArray(new Predicate[0]));
            } else {
                return null;
            }
        };
        return userGroupRepository.findAll(spec);
    }

    @Override
    public List<UserGroup> loadRpcJobDeleteData() {
        Specification<UserGroup> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<Predicate>();
            Predicate jobFlag = cb.equal(root.get("jobFlag"), JobFlagEnum.Scheduling.getValue());
            Predicate status = cb.equal(root.get("status"), StatusEnum.SUSPEND.getName());
            Predicate updateType = cb.equal(root.get("updateType"), UpdateType.MENU.getName());
            Predicate delFlag = cb.equal(root.get("delFlag"), DeleteEnum.DEL_FLAG_Deleted.getValue());
            // 条件 c = 'd' OR f = 'e'
            Predicate orCondition = cb.or(status, updateType, delFlag);
            predicates.add(cb.and(jobFlag, orCondition));
            if (!predicates.isEmpty()) {
                return cb.and(predicates.toArray(new Predicate[0]));
            } else {
                return null;
            }
        };
        return userGroupRepository.findAll(spec);
    }

    @Override
    public List<UserGroup> getGroupListByTableNameSet(Set<String> tableNames, String projectName) {
        Specification<UserGroup> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<Predicate>();
            predicates.add(cb.equal(root.get("projectName"), projectName));
            predicates.add(cb.equal(root.get("delFlag"), DeleteEnum.DEL_FLAG_NotDeleted.getValue()));
            predicates.add(root.get("tableName").in(tableNames));
            if (!predicates.isEmpty()) {
                return cb.and(predicates.toArray(new Predicate[0]));
            } else {
                return null;
            }
        };
        return  userGroupRepository.findAll(spec);
    }
}
