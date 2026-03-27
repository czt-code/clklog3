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

import com.zcunsoft.clklog.sysmgmt.domains.UserProjectRole;
import com.zcunsoft.clklog.sysmgmt.repository.IUserProjectRoleRepository;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import javax.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;

/**
 * 用户项目角色服务
 */
@Service
public class UserProjectRoleServiceImpl implements IUserProjectRoleService {
    private final IUserProjectRoleRepository userProjectRoleRepository;

    public UserProjectRoleServiceImpl(IUserProjectRoleRepository userProjectRoleRepository) {
        this.userProjectRoleRepository = userProjectRoleRepository;
    }
    @Override
    public void deleteByUserId(String userId) {
        Specification<UserProjectRole> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<Predicate>();
            predicates.add(cb.equal(root.get("userId"), userId));
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        userProjectRoleRepository.deleteAll(userProjectRoleRepository.findAll(spec));
    }

    @Override
    public List<UserProjectRole> selectListByUserId(String userId) {
        Specification<UserProjectRole> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<Predicate>();
            predicates.add(cb.equal(root.get("userId"), userId));
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return userProjectRoleRepository.findAll(spec);
    }

    @Override
    public List<UserProjectRole> selectListByUserIdAndProjectName(String userId, String projectName) {
        Specification<UserProjectRole> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<Predicate>();
            predicates.add(cb.equal(root.get("userId"), userId));
            predicates.add(cb.equal(root.get("projectName"), projectName));
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return userProjectRoleRepository.findAll(spec);
    }

    @Override
    public List<String> selectProjectNameListByUserId(String userId){
        return userProjectRoleRepository.findProjectNamesByUserId(userId);
    }
}
