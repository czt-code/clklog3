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

import com.zcunsoft.clklog.ups.domains.UserExportJob;
import com.zcunsoft.clklog.ups.models.enums.UserExportJobConstant;
import com.zcunsoft.clklog.ups.repository.IExportJobRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.criteria.Predicate;
import java.io.File;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

@Service
@Transactional(value = "mysqlTransactionManager")
public class UserExportJobServiceImpl implements IUserExportJobService{

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private  final IExportJobRepository exportJobRepository;

    public UserExportJobServiceImpl(IExportJobRepository exportJobRepository) {
        this.exportJobRepository = exportJobRepository;
    }

    @Override
    public void delete(String id, String path) {
        String filePath = path + File.separator + id + ".xlsx";
        try {
            File file = new File(filePath);
            if (file.exists()) {
                file.delete();
            }
        } catch (Exception e) {
            logger.error("UserExportJob delete file error msg:{}", e.getMessage());
        }
        UserExportJob exportJob = exportJobRepository.findById(id).orElse(null);
        if(exportJob != null){
            exportJob.updateDeleteFile();
            exportJobRepository.save(exportJob);
        }
    }

    @Override
    public void deleteExportFileWhenExpired(int exportFileExpired, String path) {
        Specification<UserExportJob> spec = getExpiredExportJobSpecification(exportFileExpired);
        List<UserExportJob> all = exportJobRepository.findAll(spec);
        for (UserExportJob task : all) {
            String filePath = path + File.separator + task.getId() + ".xlsx";
            try {
                File file = new File(filePath);
                if (file.exists()) {
                    file.delete();
                }
            } catch (Exception e) {
                logger.error("UserExportJob delete old file error msg:{}", e.getMessage());
            } finally {
                task.updateDeleteFile();
            }
        }
        exportJobRepository.saveAll(all);
    }

    @Override
    public List<UserExportJob> getUnExpiredExportJobList(int exportFileExpired,String projectName) {
        Calendar instance = Calendar.getInstance();
        instance.add(Calendar.DAY_OF_YEAR, -1*exportFileExpired);
        instance.set(Calendar.HOUR_OF_DAY, 0);
        instance.set(Calendar.MINUTE, 0);
        instance.set(Calendar.SECOND, 0);
        Specification<UserExportJob> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<Predicate>();
            predicates.add(cb.equal(root.get("projectName"), projectName));
            predicates.add(cb.notEqual(root.get("taskStatus"), UserExportJobConstant.TASK_STATUS_DEL));
            predicates.add(cb.greaterThan(root.get("startTime"), instance.getTime()));
            if (!predicates.isEmpty()) {
                return cb.and(predicates.toArray(new Predicate[0]));
            } else {
                return null;
            }
        };
        return exportJobRepository.findAll(spec, Sort.by(Sort.Direction.DESC, "createTime"));
    }

    @Override
    public UserExportJob getExportJobById(String id) {
        return exportJobRepository.findById(id).orElse(null);
    }

    @Override
    public void updateExportJob(UserExportJob exportJob) {
        exportJobRepository.save(exportJob);
    }

    @Override
    public UserExportJob addExportJob(UserExportJob exportJob) {
        return exportJobRepository.save(exportJob);
    }

    private Specification<UserExportJob> getExpiredExportJobSpecification(int exportFileExpired) {
        Calendar instance = Calendar.getInstance();
        instance.add(Calendar.DAY_OF_YEAR, -1*exportFileExpired);
        Specification<UserExportJob> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<Predicate>();
            predicates.add(cb.equal(root.get("taskStatus"), UserExportJobConstant.TASK_STATUS_DOWN));
            predicates.add(cb.lessThan(root.get("startTime"), instance.getTime()));
            if (!predicates.isEmpty()) {
                return cb.and(predicates.toArray(new Predicate[0]));
            } else {
                return null;
            }
        };
        return spec;
    }
}
