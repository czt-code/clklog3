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
import com.zcunsoft.clklog.ups.domains.UserCategory;
import com.zcunsoft.clklog.ups.domains.UserTag;
import com.zcunsoft.clklog.ups.dto.CategoryTreeNodeDTO;
import com.zcunsoft.clklog.ups.dto.CommonIdDTO;
import com.zcunsoft.clklog.ups.models.enums.DeleteEnum;
import com.zcunsoft.clklog.ups.models.enums.DragEnum;
import com.zcunsoft.clklog.ups.models.enums.ErrorCode;
import com.zcunsoft.clklog.ups.models.request.*;
import com.zcunsoft.clklog.ups.models.response.ResponseBase;
import com.zcunsoft.clklog.ups.repository.IUserCategoryRepository;
import com.zcunsoft.clklog.ups.repository.IUserTagRepository;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.criteria.Predicate;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(value = "mysqlTransactionManager")
public class UserCategoryServiceImpl implements IUserCategoryService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final IUserCategoryRepository categoryRepository;
    private final ICodeService codeService;
    private final IUserTagRepository labelSetRepository;

    public UserCategoryServiceImpl(IUserCategoryRepository categoryRepository, ICodeService codeService,IUserTagRepository labelSetRepository) {
        this.categoryRepository = categoryRepository;
        this.codeService = codeService;
        this.labelSetRepository = labelSetRepository;
    }

    @Override
    public ResponseBase<CommonIdDTO> addOperation(UserCategoryAddModel request) {
        UserCategory add = null;
        CommonIdDTO idDTO = new CommonIdDTO();
        ErrorCode code = ErrorCode.Success;
        String msg = codeService.getMessage(code);
        try {
            add = new UserCategory();
            BeanUtils.copyProperties(request, add);
            add.setCreateBy(SecurityUtils.getUsername());
            add = categoryRepository.save(add);
            idDTO.setId(add.getId());
        } catch (Exception e) {
            logger.error("", e);
            code = ErrorCode.Failed;
            msg = codeService.getMessage(code);
        }
        ResponseBase<CommonIdDTO> resp = new ResponseBase<CommonIdDTO>(code, msg, idDTO);
        return resp;
    }

    @Override
    public ResponseBase<Boolean> editOperation(UserCategoryEditModel model) {
        boolean isOk = false;
        ErrorCode code = ErrorCode.Failed;
        try {
            Optional<UserCategory> editData = categoryRepository.findById(model.getId());
            if (editData.isPresent() && editData.get().getDelFlag() == 0) {
                UserCategory edit = editData.get();
                edit.setName(model.getName());
                edit.setSort(model.getSort());
                edit.setRemark(model.getRemark());
                edit.setUpdateBy(SecurityUtils.getUsername());
                edit.setUpdateTime(Timestamp.from(Instant.now()));
                categoryRepository.save(edit);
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
    public ResponseBase<Boolean> dragOperation(UserCategoryDragModel request) {
        boolean isOk = false;
        ErrorCode code = ErrorCode.Failed;
        Specification<UserCategory> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<Predicate>();
            predicates.add(cb.equal(root.get("delFlag"), 0));
            predicates.add(cb.equal(root.get("id"), request.getId()));
            Predicate[] pre = new Predicate[predicates.size()];
            return cb.and(predicates.toArray(pre));
        };
        Optional<UserCategory> optional = categoryRepository.findOne(spec);
        if (optional.isPresent()) {
            UserCategory editData = optional.get();
            editData.setParent(request.getParent());
            editData.setUpdateBy(SecurityUtils.getUsername());
            editData.setUpdateTime(Timestamp.from(Instant.now()));
            if (DragEnum.INNER.getValue().equals(request.getDropType())) {
                editData.setSort(0);
                categoryRepository.save(editData);
            } else {
                Specification<UserCategory> specSub = (root, query, cb) -> {
                    List<Predicate> predicates = new ArrayList<Predicate>();
                    predicates.add(cb.equal(root.get("delFlag"), DeleteEnum.DEL_FLAG_NotDeleted.getValue()));
                    predicates.add(cb.equal(root.get("parent"), request.getParent()));
                    Predicate[] pre = new Predicate[predicates.size()];
                    return cb.and(predicates.toArray(pre));
                };
                List<UserCategory> all = categoryRepository.findAll(specSub, Sort.by(Sort.Direction.ASC, "sort"));
                int sort = -1;
                for (UserCategory userCategory : all) {
                    if (StringUtils.equals(userCategory.getId(), request.getDropId())) {
                        if (DragEnum.AFTER.getValue().equals(request.getDropType())) {
                            sort = userCategory.getSort() + 1;
                            editData.setSort(sort);
                        } else if (DragEnum.BEFORE.getValue().equals(request.getDropType())) {
                            editData.setSort(userCategory.getSort());
                            sort = userCategory.getSort() + 1;
                            userCategory.setSort(sort);
                        }
                    } else if (sort != -1) {
                        ++sort;
                        userCategory.setSort(sort);
                    }
                }
                categoryRepository.save(editData);
                categoryRepository.saveAll(all);
            }

            isOk = true;
            code = ErrorCode.Success;
        }
        ResponseBase<Boolean> resp = new ResponseBase<Boolean>(code, codeService.getMessage(code), isOk);
        return resp;
    }

    @Override
    public ResponseBase<Boolean> deleteOperation(BaseIdsModel request) {
        boolean isOk = false;
        ErrorCode code = ErrorCode.Failed;
        try {
            Specification<UserCategory> spec = (root, query, cb) -> {
                List<Predicate> predicates = new ArrayList<Predicate>();
                predicates.add(root.get("id").in(request.getIds()));
                Predicate[] pre = new Predicate[predicates.size()];
                return cb.and(predicates.toArray(pre));
            };
            List<UserCategory> editDataList = categoryRepository.findAll(spec);
            editDataList.forEach(editData -> {
                editData.setDelFlag(DeleteEnum.DEL_FLAG_Deleted.getValue());
                editData.setUpdateBy(SecurityUtils.getUsername());
                editData.setUpdateTime(Timestamp.from(Instant.now()));
            });
            categoryRepository.saveAll(editDataList);
            isOk = true;
            code = ErrorCode.Success;
        } catch (Exception e) {
            logger.error("", e);
        }
        ResponseBase<Boolean> resp = new ResponseBase<Boolean>(code, codeService.getMessage(code), isOk);
        return resp;
    }

    @Override
    public ResponseBase<UserCategory> getOneOperation(BaseIdModel request) {
        UserCategory dto = null;
        ErrorCode code = ErrorCode.Failed;
        try {
            Optional<UserCategory> optional = categoryRepository.findById(request.getId());
            if (optional.isPresent()) {
                UserCategory label = optional.get();
                if (label.getDelFlag() == 0){
                    dto = label;
                    code = ErrorCode.Success;
                }
            }
        } catch (Exception e) {
            logger.error("", e);
        }
        ResponseBase<UserCategory> resp = new ResponseBase<UserCategory>(code, codeService.getMessage(code), dto);
        return resp;
    }

    @Override
    public ResponseBase<List<UserCategory>> listOperation(UserCategoryQueryModel request) {
        ErrorCode code = ErrorCode.Failed;
        List<UserCategory> userCategoryList = null;
        try {
            Specification<UserCategory> spec = (root, query, cb) -> {
                List<Predicate> predicates = new ArrayList<Predicate>();
                predicates.add(cb.equal(root.get("delFlag"), DeleteEnum.DEL_FLAG_NotDeleted.getValue()));
                if (StringUtils.isNotBlank(request.getProjectName())) {
                    predicates.add(cb.equal(root.get("projectName"), request.getProjectName()));
                }
                Predicate[] pre = new Predicate[predicates.size()];
                return cb.and(predicates.toArray(pre));
            };
            Sort sort = Sort.by(Sort.Direction.ASC, "parent", "sort");
            userCategoryList = categoryRepository.findAll(spec, sort);
            code = ErrorCode.Success;
        } catch (Exception e) {
            logger.error("", e);
        }
        ResponseBase<List<UserCategory>> resp = new ResponseBase<List<UserCategory>>(code,
                codeService.getMessage(code), userCategoryList);
        return resp;
    }

    @Override
    public ResponseBase<List<CategoryTreeNodeDTO>> listTreeOperation(UserCategoryQueryModel request) {
        ErrorCode code = ErrorCode.Failed;
        try {
            Specification<UserCategory> spec = (root, query, cb) -> {
                List<Predicate> predicates = new ArrayList<Predicate>();
                predicates.add(cb.equal(root.get("delFlag"), DeleteEnum.DEL_FLAG_NotDeleted.getValue()));
                if (StringUtils.isNotBlank(request.getProjectName())) {
                    predicates.add(cb.equal(root.get("projectName"), request.getProjectName()));
                }
                Predicate[] pre = new Predicate[predicates.size()];
                return cb.and(predicates.toArray(pre));
            };
            Sort sort = Sort.by(Sort.Direction.ASC, "parent", "sort");
            List<UserCategory> userCategoryList = categoryRepository.findAll(spec, sort);

            Map<String, CategoryTreeNodeDTO> nodeMap = new HashMap<>();

            for(UserCategory category : userCategoryList){
                nodeMap.put(category.getId(),new CategoryTreeNodeDTO(category.getId(), category.getName(), category.getParent()));
            }

            List<CategoryTreeNodeDTO> roots = new ArrayList<>();

            for(CategoryTreeNodeDTO node : nodeMap.values()){
                if (StringUtils.equals(node.getParent(),"0")) {
                    roots.add(node); // 找到根节点
                } else {
                    CategoryTreeNodeDTO parentNode = nodeMap.get(node.getParent());
                    if (parentNode != null) {
                        parentNode.addChild(node);
                    }
                }
            }

            List<CategoryTreeNodeDTO> leafNodes = new ArrayList<>();

            for(CategoryTreeNodeDTO node : roots){
                findLeafNodes(node, leafNodes);
            }

            List<String> ids = leafNodes.stream().map(s -> s.getId()).collect(Collectors.toList());

            if (ids != null && !ids.isEmpty()) {
                Specification<UserTag> specTag = (root, query, cb) -> {
                    List<Predicate> predicates = new ArrayList<Predicate>();
                    predicates.add(cb.equal(root.get("delFlag"), DeleteEnum.DEL_FLAG_NotDeleted.getValue()));
                    if (StringUtils.isNotBlank(request.getProjectName())) {
                        predicates.add(cb.equal(root.get("projectName"), request.getProjectName()));
                    }
                    predicates.add(root.get("categoryId").in(ids));
                    Predicate[] pre = new Predicate[predicates.size()];
                    return cb.and(predicates.toArray(pre));
                };

                List<UserTag> optApp = labelSetRepository.findAll(specTag);
                for (UserTag userTag : optApp) {
                    CategoryTreeNodeDTO parentNode = nodeMap.get(userTag.getCategoryId());
                    if (parentNode != null) {
                        parentNode.addChild(new CategoryTreeNodeDTO(userTag.getId(), userTag.getDisplayName(), userTag.getTableName(), userTag.getCategoryId(), userTag.getName(), userTag.getValueType()));
                    }
                }
            }

            code = ErrorCode.Success;

            ResponseBase<List<CategoryTreeNodeDTO>> resp = new ResponseBase<List<CategoryTreeNodeDTO>>(code,
                    codeService.getMessage(code), roots);
            return resp;
        } catch (Exception e) {
            logger.error("", e);
        }
        ResponseBase<List<CategoryTreeNodeDTO>> resp = new ResponseBase<List<CategoryTreeNodeDTO>>(code,
                codeService.getMessage(code), null);
        return resp;
    }

    private void findLeafNodes(CategoryTreeNodeDTO node, List<CategoryTreeNodeDTO> leafNodes) {
        if (node.getChildren().isEmpty()) {
            // 当前节点是叶子节点
            leafNodes.add(node);
        } else {
            // 遍历子节点
            for (CategoryTreeNodeDTO child : node.getChildren()) {
                findLeafNodes(child, leafNodes);
            }
        }
    }
}
