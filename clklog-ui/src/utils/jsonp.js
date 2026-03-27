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

export const jsonp = function (url, data) {
    return new Promise((resolve, reject) => {
      // 1.初始化url
      let dataString = url.indexOf('?') === -1 ? '?' : '&'
      let callbackName = `jsonpCB_${Date.now()}`;
      url += `${dataString}callback=${callbackName}`
      if (data) {
  
        // 2.有请求参数，依次添加到url
        for (let k in data) {
          url += `&${k}=${data[k]}`
        }
      }
  
      let scriptNode = document.createElement('script');
      scriptNode.src = url;
  
      window[callbackName] = (result) => {
        result ? resolve(result) : reject('没有返回数据');
        delete window[callbackName];
        document.body.removeChild(scriptNode);
      }
  
      scriptNode.addEventListener('error', () => {
        reject('接口返回数据失败');     
        delete window[callbackName];
        document.body.removeChild(scriptNode);
      }, false)
      
      document.body.appendChild(scriptNode)
    })
  }