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

package com.zcunsoft.clklog.sysmgmt.assemblers;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.zcunsoft.clklog.sysmgmt.domains.Menu;
import com.zcunsoft.clklog.sysmgmt.dto.MenuDTO;
import com.zcunsoft.clklog.sysmgmt.dto.MenuTree;
import org.springframework.beans.BeanUtils;

/**
 * Menu装配工具
 */
public class MenuAssembler {
    public MenuDTO toMenuDTO(Menu menu) {
        MenuDTO menuDto = new MenuDTO();
        menuDto.setMenuId(menu.getMenuId());
        menuDto.setName(menu.getName());
        menuDto.setPath(menu.getPath());
        menuDto.setParentMenuId(menu.getParentMenuId());
        menuDto.setMenuPath(menu.getMenuPath());
        menuDto.setUriPath(menu.getUriPath());
        menuDto.setComponent(menu.getComponent());
        menuDto.setComponentUri(menu.getComponentUri());
        menuDto.setIcon(menu.getIcon());
        menuDto.setHidden(menu.isHidden());
        menuDto.setOrderNumber(menu.getOrderNumber());
        menuDto.setExternalLink(menu.isExternalLink());
        return menuDto;
    }

    public List<MenuDTO> toDTOList(List<Menu> activities) {
        final List<MenuDTO> dtolList = new ArrayList<MenuDTO>(activities.size());
        for (Menu menu : activities) {
            dtolList.add(toMenuDTO(menu));
        }
        return dtolList;
    }

    // 转换为树形结构
    public static List<MenuTree> buildTreeMenu(List<MenuDTO> menuList) {
        if (menuList == null || menuList.isEmpty()) {
            return new ArrayList<>();
        }
        //menuList按照字段orderNumber正序排列
        menuList.sort((o1, o2) -> o1.getOrderNumber() - o2.getOrderNumber());

        List<MenuTree> menuTreeList = new ArrayList<>();
        for (MenuDTO menuDTO : menuList) {
            MenuTree menuTree = new MenuTree();
            BeanUtils.copyProperties(menuDTO, menuTree);
            menuTreeList.add(menuTree);
        }
        Map<String, MenuTree> menuMap = menuTreeList.stream().collect(Collectors.toMap(MenuTree::getMenuId, menu -> menu));
        List<MenuTree> rootMenu = new ArrayList<>();
        for (MenuTree menu : menuTreeList) {
            if (menu.getParentMenuId() == null || menu.getParentMenuId().isEmpty()) {
                rootMenu.add(menu);
            } else {
                MenuTree parentMenu = menuMap.get(menu.getParentMenuId());
                if (parentMenu != null) {
                    if (parentMenu.getChildren() == null) {
                        parentMenu.setChildren(new ArrayList<>());
                    }
                    parentMenu.getChildren().add(menu);
                }
            }
        }
        return rootMenu;
    }
}
