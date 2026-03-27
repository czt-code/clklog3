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
import com.zcunsoft.clklog.manage.entity.mysql.TblBookmark;
import com.zcunsoft.clklog.manage.repository.mysql.BookmarkRepository;

/**
 * 书签管理服务
 */
@Transactional("mysqlTransactionManager")
@Service
public class BookmarkService {

	@Autowired
	private BookmarkRepository bookmarkRepository;

	/**
	 * 添加书签
	 *
	 * @param tblBookmark 书签信息
	 */
	public void add(TblBookmark tblBookmark) {
		bookmarkRepository.save(tblBookmark);
	}

	/**
	 * 编辑书签
	 *
	 * @param tblBookmark 书签信息
	 */
	public void edit(TblBookmark tblBookmark) {
		bookmarkRepository.findById(tblBookmark.getBookmarkId())
				.orElseThrow(() -> new ServiceException("未找到书签" + tblBookmark.getName()));
		tblBookmark.setUpdateTime(new Timestamp(System.currentTimeMillis()));
		bookmarkRepository.save(tblBookmark);
	}

	/**
	 * 删除书签
	 *
	 * @param creator 操作者
	 * @param ids     书签ID数组
	 */
	public void delete(String creator, String... ids) {
		bookmarkRepository.deleteInBulkByCreatorAndIdIn(creator, Arrays.asList(ids));
	}

	/**
	 * 通过操作者和书签ID获取书签信息
	 *
	 * @param id      书签ID
	 * @param creator 操作者
	 * @return 书签信息
	 */
	public TblBookmark findByIdAndUser(String id, String creator) {
		return bookmarkRepository.findByBookmarkIdAndCreator(id, creator)
				.orElseThrow(() -> new ServiceException("未找到书签"));
	}

	/**
	 * 分页获取书签列表信息.
	 *
	 * @param projectName 项目编码
	 * @param category    分类
	 * @param name        书签名
	 * @param username    操作者
	 * @param page        分页请求
	 * @return 书签分页信息
	 */
	public Page<TblBookmark> pageFind(String projectName, String category, String name, String username,
			Pageable page) {
		Specification<TblBookmark> spec = (root, query, cb) -> {
			List<Predicate> predicates = new ArrayList<Predicate>();
			if (StringUtils.isNotBlank(projectName)) {
				predicates.add(cb.equal(root.get("projectName"), projectName));
			}
			if (StringUtils.isNotBlank(category)) {
				predicates.add(cb.equal(root.get("category"), category));
			}
			if (StringUtils.isNotBlank(name)) {
				predicates.add(cb.like(root.get("name"), "%" + name + "%"));
			}
			if (StringUtils.isNotBlank(username)) {
				predicates.add(cb.equal(root.get("creator"), username));
			}
			Predicate[] pre = new Predicate[predicates.size()];
			return cb.and(predicates.toArray(pre));
		};
		return bookmarkRepository.findAll(spec, page);
	}

}
