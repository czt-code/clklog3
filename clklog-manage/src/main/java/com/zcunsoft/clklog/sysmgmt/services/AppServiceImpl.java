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

import com.zcunsoft.clklog.sysmgmt.assemblers.AppAssembler;
import com.zcunsoft.clklog.sysmgmt.domains.Application;
import com.zcunsoft.clklog.sysmgmt.dto.AppDTO;
import com.zcunsoft.clklog.sysmgmt.dto.AppQueryDTO;
import com.zcunsoft.clklog.sysmgmt.dto.CommonIdDTO;
import com.zcunsoft.clklog.sysmgmt.dto.ListWithTotalCount;
import com.zcunsoft.clklog.sysmgmt.models.enums.ErrorCode;
import com.zcunsoft.clklog.sysmgmt.models.request.AppAddModel;
import com.zcunsoft.clklog.sysmgmt.models.request.AppEditModel;
import com.zcunsoft.clklog.sysmgmt.models.response.ResponseBase;
import com.zcunsoft.clklog.sysmgmt.repository.IAppRepository;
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

@Service
@Transactional("mysqlTransactionManager")
public class AppServiceImpl implements IAppService {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final ICodeService codeService;

    private final IAppRepository appRepository;

    public AppServiceImpl(ICodeService codeService, IAppRepository appRepository) {
        this.codeService = codeService;
        this.appRepository = appRepository;
    }

    @Override
    public ResponseBase<AppDTO> get(String appId) {
        AppDTO appInfo = null;
        ErrorCode code = ErrorCode.Failed;
        try {
            Optional<Application> optApp = appRepository.findById(appId);
            if (optApp.isPresent()) {
                Application app = optApp.get();
                appInfo = new AppDTO();
                appInfo.setUri(app.getUri());
                appInfo.setAppId(app.getAppId());
                appInfo.setAppName(app.getAppName());
                code = ErrorCode.Success;
            }
        } catch (Exception e) {
            logger.error("", e);
        }
        ResponseBase<AppDTO> resp = new ResponseBase<AppDTO>(code, codeService.getMessage(code), appInfo);
        return resp;
    }

    @Override
    public ResponseBase<CommonIdDTO> add(AppAddModel appAddModel) {
        Application mApp = null;
        CommonIdDTO idDTO = new CommonIdDTO();
        ErrorCode code = ErrorCode.Success;
        String msg = codeService.getMessage(code);
        try {
            Specification<Application> spec = (root, query, cb) -> {
                List<Predicate> predicates = new ArrayList<Predicate>();
                predicates.add(cb.equal(root.get("appName"), appAddModel.getAppName()));
                Predicate[] pre = new Predicate[predicates.size()];
                return cb.and(predicates.toArray(pre));
            };
            Optional<Application> optApp = appRepository.findOne(spec);
            if (optApp.isPresent()) {
                code = ErrorCode.Failed;
                msg = codeService.getMessage(code);

            } else {
                mApp = new Application();
                Timestamp ts = new Timestamp(System.currentTimeMillis());
                mApp.setCreatetime(ts);
                mApp.setAppId(UUID.randomUUID().toString());
                mApp.setUri(appAddModel.getUri());
                mApp.setAppName(appAddModel.getAppName());
                appRepository.save(mApp);
                idDTO.setId(mApp.getAppId());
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
    public ResponseBase<Boolean> edit(AppEditModel appEditModel) {
        boolean isOk = false;
        ErrorCode code = ErrorCode.Failed;
        try {
            Optional<Application> optApp = appRepository.findById(appEditModel.getAppId());
            if (optApp.isPresent()) {
                Application app = optApp.get();
                Timestamp ts = new Timestamp(System.currentTimeMillis());
                app.setModifytime(ts);
                app.setAppName(appEditModel.getAppName());
                app.setUri(appEditModel.getUri());
                appRepository.save(app);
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
    public ResponseBase<Boolean> delete(String appId) {
        boolean isOk = false;
        ErrorCode code = ErrorCode.Failed;
        try {
            Optional<Application> optApp = appRepository.findById(appId);

            if (optApp.isPresent() && !optApp.get().getAppName().equalsIgnoreCase("admin")) {
                appRepository.delete(optApp.get());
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
    public ResponseBase<ListWithTotalCount<AppDTO>> getAppPageList(AppQueryDTO queryReq) {
        ErrorCode code = ErrorCode.Failed;
        ListWithTotalCount<AppDTO> list = null;
        try {
            Pageable pageable = PageRequest.of(queryReq.getPageIndex() - 1, queryReq.getPageSize(),
                    Sort.by(Direction.ASC, "appName"));

            Specification<Application> spec = (root, query, cb) -> {
                List<Predicate> predicates = new ArrayList<Predicate>();
                if (queryReq.getAppName() != null && !queryReq.getAppName().isEmpty()) {
                    predicates.add(cb.like(root.get("appName"), "%" + queryReq.getAppName() + "%"));
                }
                if (queryReq.getUri() != null && !queryReq.getUri().isEmpty()) {
                    predicates.add(cb.like(root.get("uri"), "%" + queryReq.getUri() + "%"));
                }
                if (!predicates.isEmpty()) {
                    return cb.and(predicates.toArray(new Predicate[0]));
                } else {
                    return null;
                }
            };

            Page<Application> pageresult = appRepository.findAll(spec, pageable);
            List<AppDTO> dtoList = (new AppAssembler()).toDTOList(pageresult.getContent());
            list = new ListWithTotalCount<AppDTO>(dtoList, (int) pageresult.getTotalElements());
            code = ErrorCode.Success;
        } catch (Exception e) {
            logger.error("", e);
        }
        ResponseBase<ListWithTotalCount<AppDTO>> resp = new ResponseBase<ListWithTotalCount<AppDTO>>(code,
                codeService.getMessage(code), list);
        return resp;
    }

    @Override
    public Application getByUri(String uri) {
        Application app = null;
        try {
            Specification<Application> spec = (root, query, cb) -> {
                List<Predicate> predicates = new ArrayList<Predicate>();
                predicates.add(cb.equal(root.get("uri"), uri));
                Predicate[] pre = new Predicate[predicates.size()];
                return cb.and(predicates.toArray(pre));
            };
            Optional<Application> optApp = appRepository.findOne(spec);
            if (optApp.isPresent()) {
                app = optApp.get();
            }
        } catch (Exception e) {
            logger.error("", e);
        }

        return app;
    }

    @Override
    public Application getLatestApp() {
        Application app = null;
        try {
            Pageable pageable = PageRequest.of(0, 1, Sort.by(Direction.DESC, "createtime"));
            Page<Application> pageresult = appRepository.findAll(pageable);
            if (pageresult.hasContent()) {
                app = pageresult.getContent().get(0);
            }
        } catch (Exception e) {
            logger.error("", e);
        }
        return app;
    }
}
