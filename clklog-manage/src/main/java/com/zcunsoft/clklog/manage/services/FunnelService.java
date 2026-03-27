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

package com.zcunsoft.clklog.manage.services;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.persistence.criteria.Predicate;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.zcunsoft.clklog.common.exception.ServiceException;
import com.zcunsoft.clklog.manage.entity.mysql.TblFunnel;
import com.zcunsoft.clklog.manage.repository.mysql.FunnelRepository;

/**
 * 漏斗管理服务.
 */
@Transactional("mysqlTransactionManager")
@Service
public class FunnelService {

	@Autowired
	private FunnelRepository funnelRepository;

	/**
	 * 添加漏斗.
	 *
	 * @param tblFunnel 漏斗信息
	 */
	public void add(TblFunnel tblFunnel) {
		funnelRepository.save(tblFunnel);
	}

	/**
	 * 编辑漏斗.
	 *
	 * @param tblFunnel 漏斗信息
	 */
	public void edit(TblFunnel tblFunnel) {
		funnelRepository.findById(tblFunnel.getFunnelId())
				.orElseThrow(() -> new ServiceException("未找到漏斗" + tblFunnel.getName()));
		tblFunnel.setUpdateTime(new Timestamp(System.currentTimeMillis()));
		funnelRepository.save(tblFunnel);
	}

	/**
	 * 删除漏斗.
	 *
	 * @param creator 操作者
	 * @param ids     漏斗ID数组
	 */
	public void delete(String creator, String... ids) {
		funnelRepository.deleteInBulkByCreatorAndIdIn(creator, Arrays.asList(ids));
	}

	/**
	 * 通过操作者和漏斗ID获取漏斗信息.
	 *
	 * @param id      漏斗ID
	 * @param creator 操作者
	 * @return 漏斗信息
	 */
	public TblFunnel findByIdAndUser(String id, String creator) {
		return funnelRepository.findByFunnelIdAndCreator(id, creator).orElseThrow(() -> new ServiceException("未找到漏斗"));
	}

	/**
	 * 通过漏斗ID获取漏斗信息.
	 *
	 * @param id 漏斗ID
	 * @return 漏斗信息
	 */
	public TblFunnel findById(String id) {
		return funnelRepository.findById(id).orElseThrow(() -> new ServiceException("未找到漏斗"));
	}

	/**
	 * 分页获取漏斗列表信息..
	 *
	 * @param projectName 项目编码
	 * @param name        漏斗名
	 * @param username    操作者
	 * @param page        分页请求
	 * @return 漏斗分页信息
	 */
	public Page<TblFunnel> pageFind(String projectName, String name, String username, Pageable page) {
		Specification<TblFunnel> spec = (root, query, cb) -> {
			List<Predicate> predicates = new ArrayList<Predicate>();
			if (StringUtils.isNotBlank(projectName)) {
				predicates.add(cb.equal(root.get("projectName"), projectName));
			}
			if (StringUtils.isNotBlank(name)) {
				predicates.add(cb.like(root.get("name"), "%" + name + "%"));
			}
//			if (StringUtils.isNotBlank(username)) {
//				predicates.add(cb.equal(root.get("creator"), username));
//			}
			Predicate[] pre = new Predicate[predicates.size()];
			return cb.and(predicates.toArray(pre));
		};
		return funnelRepository.findAll(spec, page);
	}

}
