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

import com.zcunsoft.clklog.sysmgmt.models.enums.ChildType;

import java.util.List;

/**
 * 实体关联管理服务接口.
 */
public interface IRelationService {
	/**
	 * 保存角色.
	 *
	 * @param parentId  父节点ID
	 * @param children  子节点ID列表
	 * @param childType 关联类型
	 */
	public void saveRole(String parentId, List<String> children, ChildType childType);

	/**
	 * 获取子节点ID列表
	 *
	 * @param parentId  父节点ID
	 * @param childType 关联类型
	 * @return 子节点ID列表
	 */
	public List<String> getChildren(String parentId, ChildType childType);

	/**
	 * 删除指定父节点的子节点.
	 *
	 * @param parentId 父节点ID
	 */
	public void deleteByParentId(String parentId);
}
