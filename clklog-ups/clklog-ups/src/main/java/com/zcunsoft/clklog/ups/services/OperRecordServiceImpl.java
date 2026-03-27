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


import com.zcunsoft.clklog.ups.assemblers.OperRecordAssembler;
import com.zcunsoft.clklog.ups.domains.OperRecords;
import com.zcunsoft.clklog.ups.dto.ListWithTotalCount;
import com.zcunsoft.clklog.ups.dto.OperRecordDTO;
import com.zcunsoft.clklog.ups.dto.OperRecordQueryDTO;
import com.zcunsoft.clklog.ups.models.response.ResponseBase;
import com.zcunsoft.clklog.ups.repository.IOperRecordRepository;
import com.zcunsoft.clklog.ups.models.enums.ErrorCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.criteria.Predicate;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(value = "mysqlTransactionManager")
public class OperRecordServiceImpl implements IOperRecordService {
	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	private final ICodeService codeService;

	private final IOperRecordRepository operRecordRepository;

	public OperRecordServiceImpl(ICodeService codeService, IOperRecordRepository operRecordRepository) {
		this.codeService = codeService;
		this.operRecordRepository = operRecordRepository;
	}

	@Override
	public ResponseBase<ListWithTotalCount<OperRecordDTO>> getOperRecordPageList(OperRecordQueryDTO queryReq) {
		ErrorCode code = ErrorCode.Success;
		String msg = codeService.getMessage(code);

		ListWithTotalCount<OperRecordDTO> list = null;
		try {
			Pageable pageable =   PageRequest.of(queryReq.getPageIndex() - 1, queryReq.getPageSize(),
					  Sort.by(Direction.DESC, "id"));
			Specification<OperRecords> spec = (root, query, cb) -> {
				List<Predicate> predicates = new ArrayList<Predicate>();
				if (!queryReq.getUser().isEmpty()) {
					predicates.add(cb.equal(root.get("user"), queryReq.getUser()));
				}
				if (queryReq.getStartTime() != null && !queryReq.getStartTime().isEmpty()) {
					Timestamp m_startTime = Timestamp
							.valueOf(queryReq.getStartTime().replace("T", " ").replace("Z", ""));
					predicates.add(cb.greaterThan(root.get("opertime"), m_startTime));
				}
				if (queryReq.getEndTime() != null && !queryReq.getEndTime().isEmpty()) {
					Timestamp m_endTime = Timestamp.valueOf(queryReq.getEndTime().replace("T", " ").replace("Z", ""));
					predicates.add(cb.lessThan(root.get("opertime"), m_endTime));
				}
				if (!predicates.isEmpty()) {
					Predicate[] pre = new Predicate[predicates.size()];
					return cb.and(predicates.toArray(pre));
				} else {
					return null;
				}
			};

			Page<OperRecords> pageresult = operRecordRepository.findAll(spec, pageable);
			List<OperRecordDTO> dtoList = (new OperRecordAssembler()).toOperRecordDTOList(pageresult.getContent());

			list = new ListWithTotalCount<OperRecordDTO>(dtoList, (int) pageresult.getTotalElements());

		} catch (Exception e) {
			logger.error("", e);
			code = ErrorCode.Failed;
			msg = e.getMessage();
		}
		ResponseBase<ListWithTotalCount<OperRecordDTO>> resp = new ResponseBase<ListWithTotalCount<OperRecordDTO>>(code,
				msg, list);
		return resp;
	}

	@Async
	@Override
	public void asyncAdd(long endTime, String methodName, String controllerName, String para, String resultContent) {
		try {
			Timestamp ts = new Timestamp(endTime);
			String desc = "";

			if (methodName.equalsIgnoreCase("add")) {
				desc += "增加";
			} else if (methodName.equalsIgnoreCase("edit")) {
				desc += "编辑";
			} else if (methodName.equalsIgnoreCase("delete")) {
				desc += "删除";
			} else if (methodName.equalsIgnoreCase("enable")) {
				desc += "启用";
			} else if (methodName.equalsIgnoreCase("audit")) {
				desc += "审核";
			} else if (methodName.equalsIgnoreCase("cancel")) {
				desc += "撤回";
			}
			if (!desc.isEmpty()) {
				if (controllerName.equalsIgnoreCase("Role")) {
					desc += "角色";
				}
				if (controllerName.equalsIgnoreCase("Menu")) {
					desc += "菜单";
				} else if (controllerName.equalsIgnoreCase("User")) {
					desc += "用户";
				} else if (controllerName.equalsIgnoreCase("Application")) {
					desc += "应用";
				}

				OperRecords m_operrecord = new OperRecords();
				if (resultContent.length() > 1200) {
					m_operrecord.setAction(String.format("%s;参数:%s;结果:%s", desc, para, resultContent.substring(0, 1200)));
				} else {
					m_operrecord.setAction(String.format("%s;参数:%s;结果:%s", desc, para, resultContent));
				}
				m_operrecord.setOpertime(ts);
				m_operrecord.setUser("admin");
				this.operRecordRepository.save(m_operrecord);
				System.out.println("async:"+System.currentTimeMillis());
			}
		} catch (Exception e) {
			//此处无法捕获事务回滚的异常,如主键重复
			logger.error("Exception", e);
		}
	}
}
