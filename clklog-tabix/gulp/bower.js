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

// Place bower components order here
var order = [
    {
        regex: /d3\/d3\.js/,
        priority: 1
    },
    {
        regex: /c3\/c3\.js/,
        priority: 2
    }
];


function orderBowerComponents (file) {
    var html = file.contents.toString();
    var matches = html.match(/^\s+\<script\s+src=\".*\/bower_components\/[^"]+\"\>\<\/script\>/gm);
    var result = [];

    order.sort(function(a, b) {
        return - a.priority + b.priority;
    }).forEach(function(item) {
        for (var i = matches.length-1; i >= 0; i--) {
            if (item.regex.test(matches[i])) {
                result.push(matches[i]);
                matches.splice(i, 1);
            }
        }
    });

    html = html.replace(
        /\<\!-- bower\:js --\>((.|\n)*?)(\s+)<\!-- endbower --\>/gm,
        '<!-- bower:js -->\n' + result.concat(matches).join('\n') + '\n$3<!-- endbower -->'
    );

    file.contents = new Buffer(html);
}

module.exports = orderBowerComponents;
