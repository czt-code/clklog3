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

import com.zcunsoft.clklog.sysmgmt.dto.ListWithTotalCount;
import com.zcunsoft.clklog.sysmgmt.dto.OperRecordDTO;
import com.zcunsoft.clklog.sysmgmt.dto.OperRecordQueryDTO;
import com.zcunsoft.clklog.sysmgmt.models.request.OperRecordAddModel;
import com.zcunsoft.clklog.sysmgmt.models.response.ResponseBase;

/**
 * 操作记录管理服务接口.
 */
public interface IOperRecordService {

	/**
	 * 分页获取操作记录列表.
	 *
	 * @param query 查询请求
	 * @return 分页获取操作记录列表的响应
	 */
	ResponseBase<ListWithTotalCount<OperRecordDTO>> getOperRecordPageList(OperRecordQueryDTO query);

	/**
	 * 添加操作记录.
	 *
	 * @param operrecord 操作记录
	 */
	void add(OperRecordAddModel operrecord);
}
