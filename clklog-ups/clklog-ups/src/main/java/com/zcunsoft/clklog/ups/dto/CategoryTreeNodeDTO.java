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

package com.zcunsoft.clklog.ups.dto;

import java.util.ArrayList;
import java.util.List;

public class CategoryTreeNodeDTO {
    private String id;
    private String displayName;
    private String parent;
    private String tagName;
    /**
     * 完整表名
     */
    private String tableName;
    /**
     * 数据类型、值类型
     */
    private String valueType;
    private boolean tag;
    private List<CategoryTreeNodeDTO> children = new ArrayList<>();

    public CategoryTreeNodeDTO(String id, String displayName, String parent) {
        this.id = id;
        this.displayName = displayName;
        this.parent = parent;
    }

    public CategoryTreeNodeDTO(String id, String displayName,String tableName,String parent,String tagName,String valueType) {
        this.id = id;
        this.displayName = displayName;
        this.parent = parent;
        this.tagName =tagName;
        this.tableName = tableName;
        this.valueType = valueType;
        this.tag =true;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTagName() {
        return tagName;
    }

    public void setTagName(String tagName) {
        this.tagName = tagName;
    }

    public String getValueType() {
        return valueType;
    }

    public void setValueType(String valueType) {
        this.valueType = valueType;
    }

    public String getParent() {
        return parent;
    }

    public void setParent(String parent) {
        this.parent = parent;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public boolean isTag() {
        return tag;
    }

    public void setTag(boolean tag) {
        this.tag = tag;
    }

    public void setChildren(List<CategoryTreeNodeDTO> children) {
        this.children = children;
    }

    public List<CategoryTreeNodeDTO> getChildren() {
        return children;
    }

    public void addChild(CategoryTreeNodeDTO child) {
        children.add(child);
    }

    public String getTableName() {
        return tableName;
    }

    public void setTableName(String tableName) {
        this.tableName = tableName;
    }
}
