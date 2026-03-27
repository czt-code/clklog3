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

package com.zcunsoft.clklog.sysmgmt.domains;

import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.validation.constraints.NotEmpty;
import java.sql.Timestamp;

/**
 * 菜单实体表.
 */
@Entity
@Table(name = "sys_menu")
@Data
public class Menu {

    /**
     * 菜单ID.
     */
    @Id
    @Column(length = 36)
    private String menuId;

    /**
     * 父菜单ID.
     */
    @Column(length = 36)
    private String parentMenuId;

    /**
     * 菜单明.
     */
    @NotEmpty(message = "菜单名不能为空")
    private String name;

    /**
     * 路径.
     */
    private String path;

    /**
     * 组件名.
     */
    private String component = "";

    /**
     * 组件地址.
     */
    private String componentUri = "";

    /**
     * 图标.
     */
    private String icon = "";

    /**
     * 排序号.
     */
    private int orderNumber;

    /**
     * 是否隐藏.
     */
    private boolean hidden;

    /**
     * 应用ID.
     */
    @Column(length = 36)
    private String appId;

    /**
     * 菜单路径.
     */
    @Column(length = 400)
    private String menuPath;

    /**
     * 地址路径.
     */
    @Column(length = 255)
    private String uriPath;

    /**
     * 权限标识
     */
    @Column(length = 100)
    private String perms;

    /**
     * 创建时间.
     */
    @Column(columnDefinition = "DATETIME(3) NOT NULL")
    private Timestamp createtime;

    /**
     * 修改时间.
     */
    @Column(columnDefinition = "DATETIME(3)")
    private Timestamp modifytime;

    /**
     * 是否外部链接
     */
    private boolean externalLink;
}
