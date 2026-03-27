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

import com.zcunsoft.clklog.sysmgmt.domains.Relation;
import com.zcunsoft.clklog.sysmgmt.domains.RelationKey;
import com.zcunsoft.clklog.sysmgmt.models.enums.ChildType;
import com.zcunsoft.clklog.sysmgmt.repository.IRelationRepository;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import javax.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 实体关联管理服务.
 */
@Service
public class RelationServiceImpl implements IRelationService {

    private final IRelationRepository relationRepository;

    public RelationServiceImpl(IRelationRepository relationRepository) {
        this.relationRepository = relationRepository;
    }

    @Override
    public void saveRole(String parentId, List<String> children, ChildType childType) {
        Specification<Relation> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<Predicate>();
            predicates.add(cb.equal(root.get("id").get("masterId"), parentId));
            predicates.add(cb.equal(root.get("type"), childType.getValue()));
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        relationRepository.deleteAll(relationRepository.findAll(spec));
        List<Relation> relList = new ArrayList<Relation>();
        for (String roleId : children) {
            RelationKey relKey = new RelationKey();
            relKey.setMasterId(parentId);
            relKey.setRelationId(roleId);
            Relation rel = new Relation();
            rel.setId(relKey);
            rel.setType(childType.getValue());
            relList.add(rel);
        }
        relationRepository.saveAll(relList);
    }

    @Override
    public List<String> getChildren(String parentId, ChildType childType) {
        Specification<Relation> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<Predicate>();
            predicates.add(cb.equal(root.get("id").get("masterId"), parentId));
            predicates.add(cb.equal(root.get("type"), childType.getValue()));
            if (!predicates.isEmpty()) {
                return cb.and(predicates.toArray(new Predicate[0]));
            } else {
                return null;
            }
        };
        List<Relation> relList = relationRepository.findAll(spec);
        return relList.stream().map(m -> m.getId().getRelationId()).collect(Collectors.toList());
    }

    @Override
    public void deleteByParentId(String parentId) {
        Specification<Relation> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<Predicate>();
            predicates.add(cb.equal(root.get("id").get("masterId"), parentId));
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        relationRepository.deleteAll(relationRepository.findAll(spec));
    }
}
