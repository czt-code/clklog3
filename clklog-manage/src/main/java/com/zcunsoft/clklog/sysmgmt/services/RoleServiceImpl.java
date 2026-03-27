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

package com.zcunsoft.clklog.sysmgmt.services;

import com.zcunsoft.clklog.sysmgmt.assemblers.RoleAssembler;
import com.zcunsoft.clklog.sysmgmt.domains.Relation;
import com.zcunsoft.clklog.sysmgmt.domains.Role;
import com.zcunsoft.clklog.sysmgmt.dto.CommonIdDTO;
import com.zcunsoft.clklog.sysmgmt.dto.ListWithTotalCount;
import com.zcunsoft.clklog.sysmgmt.dto.RoleDTO;
import com.zcunsoft.clklog.sysmgmt.dto.RoleQueryDTO;
import com.zcunsoft.clklog.sysmgmt.models.enums.ErrorCode;
import com.zcunsoft.clklog.sysmgmt.models.request.RoleAddModel;
import com.zcunsoft.clklog.sysmgmt.models.request.RoleEditModel;
import com.zcunsoft.clklog.sysmgmt.models.request.RoleGetListModel;
import com.zcunsoft.clklog.sysmgmt.models.response.ResponseBase;
import com.zcunsoft.clklog.sysmgmt.repository.IRelationRepository;
import com.zcunsoft.clklog.sysmgmt.repository.IRoleRepository;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional("mysqlTransactionManager")
public class RoleServiceImpl implements IRoleService {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final ICodeService codeService;

    private final IRoleRepository roleRepository;

    private final IRelationRepository relationRepository;

    public RoleServiceImpl(ICodeService codeService, IRoleRepository roleRepository,
                           IRelationRepository relationRepository) {
        this.codeService = codeService;
        this.roleRepository = roleRepository;
        this.relationRepository = relationRepository;
    }

    @Override
    public ResponseBase<RoleDTO> get(String roleId) {
        RoleDTO roleInfo = null;
        ErrorCode code = ErrorCode.Failed;
        try {
            Optional<Role> optRole = roleRepository.findById(roleId);
            if (optRole.isPresent()) {
                Role role = optRole.get();
                roleInfo = new RoleDTO();
                roleInfo.setDisplayName(role.getDisplayName());
                roleInfo.setRoleId(role.getRoleId());
                roleInfo.setRoleName(role.getRoleName());
                roleInfo.setOrderNumber(role.getOrderNumber());
                code = ErrorCode.Success;
            }
        } catch (Exception e) {
            logger.error("", e);
        }

        ResponseBase<RoleDTO> resp = new ResponseBase<RoleDTO>(code, codeService.getMessage(code), roleInfo);
        return resp;
    }

    @Override
    public ResponseBase<CommonIdDTO> add(RoleAddModel roleAddModel) {
        CommonIdDTO idDTO = new CommonIdDTO();
        Role m_role = null;
        ErrorCode code = ErrorCode.Success;
        String msg = codeService.getMessage(code);
        try {
            Specification<Role> spec = (root, query, cb) -> {
                List<Predicate> predicates = new ArrayList<Predicate>();
                predicates.add(cb.equal(root.get("roleName"), roleAddModel.getRoleName()));
                Predicate[] pre = new Predicate[predicates.size()];
                return cb.and(predicates.toArray(pre));
            };
            Optional<Role> optRole = roleRepository.findOne(spec);
            if (optRole.isPresent()) {
                code = ErrorCode.Failed;
                msg = codeService.getMessage(code);
            } else {
                m_role = new Role();
                Timestamp ts = new Timestamp(System.currentTimeMillis());
                m_role.setCreatetime(ts);
                m_role.setRoleId(UUID.randomUUID().toString());
                m_role.setDisplayName(roleAddModel.getDisplayName());
                m_role.setRoleName(roleAddModel.getRoleName());
                m_role.setOrderNumber(roleAddModel.getOrderNumber());
                roleRepository.save(m_role);
                idDTO.setId(m_role.getRoleId());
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
    public ResponseBase<Boolean> edit(RoleEditModel roleEditModel) {
        boolean isOk = false;
        ErrorCode code = ErrorCode.Failed;
        try {
            Optional<Role> optRole = roleRepository.findById(roleEditModel.getRoleId());

            if (optRole.isPresent()) {
                Role role = optRole.get();
                Timestamp ts = new Timestamp(System.currentTimeMillis());
                role.setModifytime(ts);
                role.setDisplayName(roleEditModel.getDisplayName());
                role.setOrderNumber(roleEditModel.getOrderNumber());
                roleRepository.save(role);
            }
            isOk = true;
            code = ErrorCode.Success;

        } catch (Exception e) {
            logger.error("", e);
        }

        ResponseBase<Boolean> resp = new ResponseBase<Boolean>(code, codeService.getMessage(code), isOk);
        return resp;
    }

    @Override
    public ResponseBase<Boolean> delete(String roleId) {
        boolean isOk = false;
        ErrorCode code = ErrorCode.Failed;
        try {
            Optional<Role> optRole = roleRepository.findById(roleId);

            if (optRole.isPresent() && !optRole.get().getRoleName().equalsIgnoreCase("sysadmin")) {
                roleRepository.delete(optRole.get());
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
    public ResponseBase<ListWithTotalCount<RoleDTO>> getRolePageList(RoleQueryDTO queryReq) {
        ErrorCode code = ErrorCode.Failed;
        ListWithTotalCount<RoleDTO> list = null;
        try {
            Pageable pageable = PageRequest.of(queryReq.getPageIndex() - 1, queryReq.getPageSize(),
                    Sort.by(Direction.ASC, "orderNumber"));

            Specification<Role> spec = (root, query, cb) -> {
                List<Predicate> predicates = new ArrayList<Predicate>();
                predicates.add(cb.notEqual(root.get("roleName"), "sysadmin"));
                if (queryReq.getRoleName() != null && !queryReq.getRoleName().isEmpty()) {
                    predicates.add(cb.like(root.get("roleName"), "%" + queryReq.getRoleName() + "%"));
                }
                if (queryReq.getDisplayName() != null && !queryReq.getDisplayName().isEmpty()) {
                    predicates.add(cb.like(root.get("displayName"), "%" + queryReq.getDisplayName() + "%"));
                }
                if (!predicates.isEmpty()) {
                    return cb.and(predicates.toArray(new Predicate[0]));
                } else {
                    return null;
                }
            };
            Page<Role> pageresult = roleRepository.findAll(spec, pageable);
            List<RoleDTO> dtoList = (new RoleAssembler()).toDTOList(pageresult.getContent());
            list = new ListWithTotalCount<RoleDTO>(dtoList, (int) pageresult.getTotalElements());
            code = ErrorCode.Success;
        } catch (Exception e) {
            logger.error("", e);
        }
        ResponseBase<ListWithTotalCount<RoleDTO>> resp = new ResponseBase<ListWithTotalCount<RoleDTO>>(code,
                codeService.getMessage(code), list);
        return resp;
    }

    @Override
    public ResponseBase<List<RoleDTO>> getRoleList(RoleGetListModel roleGetListModel) {
        ErrorCode code = ErrorCode.Failed;
        List<RoleDTO> list = null;
        try {
            Specification<Role> spec = (root, query, cb) -> {
                List<Predicate> predicates = new ArrayList<Predicate>();
                if (!roleGetListModel.isIncludeSysAdmin()) {
                    predicates.add(cb.notEqual(root.get("roleName"), "sysadmin"));
                }
                return cb.and(predicates.toArray(new Predicate[0]));
            };

            list = (new RoleAssembler()).toDTOList(roleRepository.findAll(spec, Sort.by(Direction.ASC, "orderNumber")));
            code = ErrorCode.Success;
        } catch (Exception e) {
            logger.error("", e);
        }
        ResponseBase<List<RoleDTO>> resp = new ResponseBase<List<RoleDTO>>(code, codeService.getMessage(code), list);
        return resp;
    }

    @Override
    public List<String> getRoleListByUserId(String userId) {
        List<String> roleList = new ArrayList<>();
        try {
            Specification<Relation> spec = (root, query, cb) -> {
                List<Predicate> predicates = new ArrayList<Predicate>();
                predicates.add(cb.equal(root.get("id").get("masterId"), userId));
                Predicate[] pre = new Predicate[predicates.size()];
                return cb.and(predicates.toArray(pre));
            };

            List<Relation> relationList = relationRepository.findAll(spec);
            roleList = relationList.stream().map(m -> m.getId().getRelationId()).collect(Collectors.toList());
        } catch (Exception e) {
            logger.error("", e);
        }
        return roleList;
    }
}
