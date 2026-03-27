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

import com.zcunsoft.clklog.sysmgmt.assemblers.MenuAssembler;
import com.zcunsoft.clklog.sysmgmt.domains.Menu;
import com.zcunsoft.clklog.sysmgmt.domains.MenuRoleInterface;
import com.zcunsoft.clklog.sysmgmt.domains.VwMenuRole;
import com.zcunsoft.clklog.sysmgmt.dto.*;
import com.zcunsoft.clklog.sysmgmt.models.enums.ChildType;
import com.zcunsoft.clklog.sysmgmt.models.enums.ErrorCode;
import com.zcunsoft.clklog.sysmgmt.models.request.MenuAddModel;
import com.zcunsoft.clklog.sysmgmt.models.request.MenuEditModel;
import com.zcunsoft.clklog.sysmgmt.models.response.ResponseBase;
import com.zcunsoft.clklog.sysmgmt.repository.IMenuRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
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
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional("mysqlTransactionManager")
public class MenuServiceImpl implements IMenuService {
	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	private final ICodeService codeService;

	private final IMenuRepository menuRepository;

	private final IRelationService relationService;

	public MenuServiceImpl(ICodeService codeService, IMenuRepository menuRepository, IRelationService relationService) {
		this.codeService = codeService;
		this.menuRepository = menuRepository;
		this.relationService = relationService;
	}

	@Override
	public ResponseBase<MenuDTO> get(String menuId) {
		MenuDTO menuInfo = null;
		ErrorCode code = ErrorCode.Failed;
		try {
			Optional<Menu> optMenu = menuRepository.findById(menuId);
			if (optMenu.isPresent()) {
				Menu menu = optMenu.get();
				menuInfo = new MenuDTO();
				menuInfo.setPath(menu.getPath());
				menuInfo.setMenuId(menu.getMenuId());
				menuInfo.setName(menu.getName());
				menuInfo.setComponent(menu.getComponent());
				menuInfo.setComponentUri(menu.getComponentUri());
				menuInfo.setIcon(menu.getIcon());
				menuInfo.setHidden(menu.isHidden());
				menuInfo.setOrderNumber(menu.getOrderNumber());
				menuInfo.setPerms(menu.getPerms());
				menuInfo.setRoles(relationService.getChildren(menuId, ChildType.MenuRole));
				menuInfo.setExternalLink(menu.isExternalLink());
				code = ErrorCode.Success;
			} else {
				code = ErrorCode.Failed;
			}
		} catch (Exception e) {
			logger.error("", e);
		}

		ResponseBase<MenuDTO> resp = new ResponseBase<MenuDTO>(code, codeService.getMessage(code), menuInfo);
		return resp;
	}

	@Override
	public ResponseBase<CommonIdDTO> add(MenuAddModel menuAddModel) {
		CommonIdDTO idDTO = new CommonIdDTO();
		String menuId = "";
		ErrorCode code = ErrorCode.Success;
		String msg = codeService.getMessage(code);
		try {
			Menu m_menu = new Menu();
			Timestamp ts = new Timestamp(System.currentTimeMillis());
			m_menu.setCreatetime(ts);
			m_menu.setMenuId(UUID.randomUUID().toString());
			m_menu.setPath(menuAddModel.getPath());
			m_menu.setName(menuAddModel.getName());
			m_menu.setAppId(menuAddModel.getAppId());
			m_menu.setComponent(menuAddModel.getComponent());
			m_menu.setComponentUri(menuAddModel.getComponentUri());
			m_menu.setIcon(menuAddModel.getIcon());
			m_menu.setHidden(menuAddModel.isHidden());
			m_menu.setOrderNumber(menuAddModel.getOrderNumber());
			m_menu.setPerms(menuAddModel.getPerms());
			String menuPath = "/" + m_menu.getMenuId();
			String uriPath = ("/" + m_menu.getPath()).replace("//", "/");
			String parentMenuId = menuAddModel.getParentMenuId();
			if (parentMenuId != null && !parentMenuId.isEmpty()) {
				Optional<Menu> optParentMenu = menuRepository.findById(parentMenuId);
				if (optParentMenu.isPresent()) {
					menuPath = optParentMenu.get().getMenuPath() + "/" + m_menu.getMenuId();
					uriPath = (optParentMenu.get().getUriPath() + "/" + m_menu.getPath()).replace("//", "/");
				}
			} else {
				parentMenuId = "";
			}
			m_menu.setParentMenuId(parentMenuId);
			m_menu.setMenuPath(menuPath);
			m_menu.setUriPath(uriPath);
			m_menu.setExternalLink(menuAddModel.isExternalLink());
			menuRepository.save(m_menu);
			menuId = m_menu.getMenuId();
			idDTO.setId(menuId);
			relationService.saveRole(menuId, menuAddModel.getRoles(), ChildType.MenuRole);
		} catch (Exception e) {
			logger.error("", e);
			code = ErrorCode.Failed;
			msg = codeService.getMessage(code);
		}
		ResponseBase<CommonIdDTO> resp = new ResponseBase<CommonIdDTO>(code, msg, idDTO);
		return resp;
	}

	@Override
	public ResponseBase<Boolean> edit(MenuEditModel menuEditModel) {
		boolean isOk = false;
		ErrorCode code = ErrorCode.Failed;
		try {
			Optional<Menu> optMenu = menuRepository.findById(menuEditModel.getMenuId());
			if (optMenu.isPresent()) {
				Menu menu = optMenu.get();
				Timestamp ts = new Timestamp(System.currentTimeMillis());
				menu.setModifytime(ts);
				menu.setPath(menuEditModel.getPath());
				menu.setComponent(menuEditModel.getComponent());
				menu.setComponentUri(menuEditModel.getComponentUri());
				menu.setIcon(menuEditModel.getIcon());
				menu.setName(menuEditModel.getName());
				menu.setHidden(menuEditModel.isHidden());
				menu.setOrderNumber(menuEditModel.getOrderNumber());
				menu.setPerms(menuEditModel.getPerms());

				String menuPath = "/" + menu.getMenuId();
				String uriPath = "/" + menu.getPath();
				uriPath = uriPath.replace("//", "/");
				String parentMenuId = menu.getParentMenuId();
				if (parentMenuId != null && !parentMenuId.isEmpty()) {
					Optional<Menu> optParentMenu = menuRepository.findById(parentMenuId);
					if (optParentMenu.isPresent()) {
						menuPath = optParentMenu.get().getMenuPath() + "/" + menu.getMenuId();
						uriPath = optParentMenu.get().getUriPath() + "/" + menu.getPath();
						uriPath = uriPath.replace("//", "/");
					}
				} else {
					parentMenuId = "";
				}
				menu.setParentMenuId(parentMenuId);
				menu.setMenuPath(menuPath);
				menu.setUriPath(uriPath);
				menu.setExternalLink(menuEditModel.isExternalLink());
				menuRepository.save(menu);
				relationService.saveRole(menuEditModel.getMenuId(), menuEditModel.getRoles(), ChildType.MenuRole);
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
	public ResponseBase<Boolean> delete(String menuId) {
		boolean isOk = false;
		ErrorCode code = ErrorCode.Failed;
		try {
			Optional<Menu> optMenu = menuRepository.findById(menuId);
			if (optMenu.isPresent() && !optMenu.get().getName().equalsIgnoreCase("admin")) {
				menuRepository.delete(optMenu.get());
				relationService.deleteByParentId(menuId);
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
	public ResponseBase<ListWithTotalCount<MenuDTO>> getMenuPageList(MenuQueryDTO queryReq) {
		ErrorCode code = ErrorCode.Failed;
		ListWithTotalCount<MenuDTO> list = null;
		try {
			Pageable pageable = PageRequest.of(queryReq.getPageIndex() - 1, queryReq.getPageSize(),
					Sort.by(Direction.DESC, "name"));
			Specification<Menu> spec = (root, query, cb) -> {
				List<Predicate> predicates = new ArrayList<Predicate>();
				if (queryReq.getName() != null && !queryReq.getName().isEmpty()) {
					predicates.add(cb.like(root.get("name"), "%" + queryReq.getName() + "%"));
				}
				if (queryReq.getPath() != null && !queryReq.getPath().isEmpty()) {
					predicates.add(cb.like(root.get("path"), "%" + queryReq.getPath() + "%"));
				}
				if (!predicates.isEmpty()) {
					return cb.and(predicates.toArray(new Predicate[0]));
				} else {
					return null;
				}
			};
			Page<Menu> pageresult = menuRepository.findAll(spec, pageable);
			List<MenuDTO> dtoList = (new MenuAssembler()).toDTOList(pageresult.getContent());
			list = new ListWithTotalCount<MenuDTO>(dtoList, (int) pageresult.getTotalElements());
			code = ErrorCode.Success;
		} catch (Exception e) {
			logger.error("", e);
		}
		ResponseBase<ListWithTotalCount<MenuDTO>> resp = new ResponseBase<ListWithTotalCount<MenuDTO>>(code,
				codeService.getMessage(code), list);
		return resp;
	}

	@Override
	public ResponseBase<List<MenuTree>> load(String appId) {
		ErrorCode code = ErrorCode.Failed;
		MenuTree rootMenu = null;
		try {
			Specification<Menu> spec = (root, query, cb) -> {
				List<Predicate> predicates = new ArrayList<Predicate>();
				predicates.add(cb.equal(root.get("appId"), appId));
				return cb.and(predicates.toArray(new Predicate[0]));
			};

			List<MenuDTO> allMenu = (new MenuAssembler())
					.toDTOList(menuRepository.findAll(spec, Sort.by("orderNumber")));

			List<MenuTree> menuList = MenuAssembler.buildTreeMenu(allMenu);

			rootMenu = new MenuTree();
			rootMenu.setChildren(menuList);
			rootMenu.setMenuId("");
			rootMenu.setName("根目录");
			rootMenu.setParentMenuId("");
			code = ErrorCode.Success;
		} catch (Exception e) {
			logger.error("", e);
		}
		List<MenuTree> menuTree = new ArrayList<MenuTree>();
		menuTree.add(rootMenu);
		ResponseBase<List<MenuTree>> resp = new ResponseBase<List<MenuTree>>(code, codeService.getMessage(code),
				menuTree);
		return resp;
	}

	@Override
	public List<VwMenuRole> getMenuPathListByAppIdAndRoleIds(String appId, List<String> roleIdList) {
		List<VwMenuRole> menuList = new ArrayList<>();
		try {

			List<MenuRoleInterface> menuRoleList = menuRepository.findMenusByAppIdAndRoleId(appId, roleIdList);

			for (MenuRoleInterface menuRoleInterface : menuRoleList) {
				VwMenuRole vwMenuRole = new VwMenuRole();
				BeanUtils.copyProperties(menuRoleInterface, vwMenuRole);
				menuList.add(vwMenuRole);
			}

		} catch (Exception e) {
			logger.error("", e);
		}
		return menuList;
	}

	@Override
	public List<MenuDTO> getMenuPathListByRoleIds(List<String> roleIdList) {
		try {
			return menuRepository.findByRoleIds(roleIdList).stream().map(m -> new MenuDTO(m))
					.collect(Collectors.toList());
		} catch (Exception e) {
			logger.error("", e);
		}
		return new ArrayList<MenuDTO>();
	}
}
