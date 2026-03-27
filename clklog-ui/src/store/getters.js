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

const getters = {
  sidebar: state => state.app.sidebar,
  size: state => state.app.size,
  device: state => state.app.device,
  visitedViews: state => state.tagsView.visitedViews,
  cachedViews: state => state.tagsView.cachedViews,
  token: state => state.user.token,
  avatar: state => state.user.avatar,
  password:state => state.user.password,
  name: state => state.user.name,
  introduction: state => state.user.introduction,
  roles: state => state.user.roles,
  menuList: state => state.user.menuList,
  channelList: state => state.user.channelList,
  permission_routes: state => state.permission.routes,
  permission_uri_routes: state => state.permission.uriRoutes,
  errorLogs: state => state.errorLog.logs,
  // tracking
  projectName: state => state.tracking.projectName,
  propertyList: state => state.tracking.propertyList,//源数据回显用途
  projectArray: state => state.tracking.projectArray,
  equipmentFlag:state => state.tracking.equipmentFlag,
  filterBar: state => state.filterBar.checkList
}
export default getters
