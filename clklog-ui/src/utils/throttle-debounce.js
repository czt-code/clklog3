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

// 防抖
export function debounce(fn, wait = 500) {
    let timer;
      return function () {
        let context = this;
        let args = arguments;
        if (timer) clearTimeout(timer);
        timer = setTimeout(() => {
          fn.apply(context, args);
        }, wait)
      }
  }
  // 节流
  export function throttle(fn, wait = 200) {
    let last, timer,now;
    return function() {
      now = Date.now();
      if (last && now - last < wait) {
        clearTimeout(timer);
        timer = setTimeout(function() {
          last = now;
          fn.call(this, ...arguments);
        }, wait);
      } else {
        last = now;
        fn.call(this, ...arguments);
      }
    };
  }
  

  
  