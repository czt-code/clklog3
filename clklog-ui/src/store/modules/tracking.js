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

import { getLocalStorage, setLocalStorage } from "@/utils/localStorage";
const state = {
  // store 状态存储器 页面刷新数据还在
  projectArray: getLocalStorage("projectList") || [
    {
      projectName: "clklogapp",
      projectDisplayName: "clklog",
    },
  ],
  projectName: getLocalStorage("prejectCode") ||
    (getLocalStorage("projectList") && getLocalStorage("projectList").length > 0
      ? getLocalStorage("projectList")[0].projectName
      : "clklogapp"),
  equipmentFlag: 1,
  propertyList: getLocalStorage("propertyList")
    ? getLocalStorage("propertyList")
    : {},
};

const mutations = {
  SET_PROJECT: (state, projectName) => {
    state.projectName = projectName;
    setLocalStorage("prejectCode", projectName);
  },
  SET_EQUIPMENT: (state, value) => {
    state.equipmentFlag = value;
  },
  SET_PROJECTARRAY: (state, value) => {
    state.projectArray = value;
    setLocalStorage("projectList", value);
  },
  SET_PROPERTY: (state, value) => {
    state.propertyList = value;
    setLocalStorage("propertyList", value);
  },
};

const actions = {
  setPropertyList({ commit }, value) {
    commit("SET_PROPERTY", value);
  },
  setProject({ commit }, projectName) {
    commit("SET_PROJECT", projectName);
  },
  setEquipment({ commit }, value) {
    commit("SET_EQUIPMENT", value);
  },
  setProjectArray({ commit }, value) {
    commit("SET_PROJECTARRAY", value);
  },
};

export default {
  namespaced: true,
  state,
  mutations,
  actions,
};
