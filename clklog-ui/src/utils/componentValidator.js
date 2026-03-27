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

/**
 * 组件路径验证工具
 * 用于检查动态路由组件是否存在，避免因组件不存在导致的错误
 */

/**
 * 检查是否为外部链接
 * @param {string} path - 路径
 * @returns {boolean} - 是否为外部链接
 */
function isExternalLink(path) {
  if (!path || typeof path !== 'string') {
    return false;
  }
  
  // 检查是否以 http:// 或 https:// 开头
  if (path.startsWith('http://') || path.startsWith('https://')) {
    return true;
  }
  
  // 检查是否以 www. 开头
  if (path.startsWith('www.')) {
    return true;
  }
  
  // 检查是否包含域名模式（如 example.com）
  const domainPattern = /^[a-zA-Z0-9][a-zA-Z0-9-]{1,61}[a-zA-Z0-9]\.[a-zA-Z]{2,}/;
  if (domainPattern.test(path)) {
    return true;
  }
  
  return false;
}

/**
 * 检查组件路径是否存在
 * @param {string} componentPath - 组件路径，如 '/ups/usergroup/index'
 * @returns {boolean} - 组件是否存在
 */
export function checkComponentExists(componentPath) {
  try {
    // 如果 componentPath 为空或无效，直接返回 false
    if (!componentPath || typeof componentPath !== 'string' || componentPath.trim() === '') {
      // console.warn(`组件路径为空或无效: ${componentPath}`);
      return false;
    }
    
    // 构建完整的组件路径
    const fullPath = `@/views${componentPath}`;
    
    // 尝试动态导入组件来检查是否存在
    // 使用 webpack 的 require.context 来检查文件是否存在
    const requireContext = require.context('@/views', true, /\.vue$/);
    const componentFiles = requireContext.keys();
    
    // 将 componentPath 转换为相对路径格式
    let normalizedPath = componentPath.startsWith('/') 
      ? componentPath.substring(1) 
      : componentPath;
    
    // 如果路径已经包含.vue扩展名，去掉它
    if (normalizedPath.endsWith('.vue')) {
      normalizedPath = normalizedPath.replace('.vue', '');
    }
    
    // 检查是否存在对应的 .vue 文件
    const targetFile = `./${normalizedPath}.vue`;
    
    
    // 使用更灵活的匹配方式
    const exists = componentFiles.some(file => {
      // 直接匹配
      if (file === targetFile) {
        return true;
      }
      
      // 匹配去掉 ./ 前缀的路径
      if (file === targetFile.substring(2)) {
        return true;
      }
      
      // 标准化文件路径进行比较
      const filePath = file.replace('./', '').replace('.vue', '');
      const targetPath = normalizedPath;
      
      
      // 精确匹配
      if (filePath === targetPath) {
        return true;
      }
      
      // 匹配以目标路径结尾的文件（处理嵌套目录）
      if (filePath.endsWith('/' + targetPath) || filePath.endsWith('\\' + targetPath)) {
        return true;
      }
      
      return false;
    });
    
    if (!exists) {
      console.warn(`组件路径不存在: ${fullPath}`);
    }
    
    return exists;
  } catch (error) {
    console.error(`检查组件路径时出错: ${componentPath}`, error);
    return false;
  }
}

/**
 * 获取所有可用的组件路径
 * @returns {Array} - 所有可用的组件路径列表
 */
export function getAvailableComponents() {
  try {
    const requireContext = require.context('@/views', true, /\.vue$/);
    return requireContext.keys().map(path => {
      // 将 './path/to/component.vue' 转换为 '/path/to/component'
      return path.replace('./', '/').replace('.vue', '');
    });
  } catch (error) {
    console.error('获取可用组件列表时出错:', error);
    return [];
  }
}



/**
 * 过滤菜单列表，移除不存在的组件路径
 * @param {Array} menuList - 菜单列表
 * @returns {Array} - 过滤后的菜单列表
 */
export function filterValidMenus(menuList) {
  if (!Array.isArray(menuList)) {
    return [];
  }
  
  return menuList.filter(menu => {
    // 如果是布局组件（父级菜单）
    if (menu.componentUri === 'Layout') {
      // 递归过滤子菜单
      if (menu.children && Array.isArray(menu.children)) {
        const originalChildrenCount = menu.children.length;
        menu.children = filterValidMenus(menu.children);
        
        // 如果所有子菜单都被过滤掉了，则父级菜单也不显示
        if (menu.children.length === 0 && originalChildrenCount > 0) {
          // console.warn(`父级菜单 "${menu.name}" 的所有子菜单都不存在，跳过该菜单`);
          return false;
        }
      }
      return true;
    }
    
    // 检查是否为外部链接（基于path判断）
    if (isExternalLink(menu.path)) {
      console.log(`外部链接菜单: ${menu.name} (${menu.path})`);
      // 外部链接直接通过，不需要检查组件存在性
    } else {
      // 检查组件是否存在
      const componentExists = checkComponentExists(menu.componentUri);
      
      if (!componentExists) {
        // console.warn(`跳过不存在的组件: ${menu.name} (${menu.componentUri})`);
        return false;
      }
    }
    
    // 递归过滤子菜单
    if (menu.children && Array.isArray(menu.children)) {
      const originalChildrenCount = menu.children.length;
      menu.children = filterValidMenus(menu.children);
      
      // 如果所有子菜单都被过滤掉了，则当前菜单也不显示
      if (menu.children.length === 0 && originalChildrenCount > 0) {
        // console.warn(`菜单 "${menu.name}" 的所有子菜单都不存在，跳过该菜单`);
        return false;
      }
    }
    
    return true;
  });
}
