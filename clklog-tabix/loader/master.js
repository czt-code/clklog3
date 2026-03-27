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

var cssId = 'TabixCss';
var tabix_build = "201706";

window.global_tabix_embedded = true;

if (!document.getElementById(cssId))
{
    var head  = document.getElementsByTagName('head')[0];
    var link  = document.createElement('link');
    link.id   = cssId;
    link.rel  = 'stylesheet';
    link.type = 'text/css';
    link.href = 'http://ui.tabix.io/styles/app.css?build='+tabix_build;
    link.media = 'all';
    head.appendChild(link);


    var sc = document.createElement('script');
    sc.type = 'text/javascript';
    sc.async = false;// !not ASYNC!
    sc.src = 'http://ui.tabix.io/scripts/app.js?build='+tabix_build;
    sc.charset = 'utf-8';
    head.appendChild(sc);


}


