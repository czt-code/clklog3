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

'use strict';

var fs = require('fs');
var conf = require('./conf');

module.exports = function(file) {

    var loaderName = 'tabix.loader.js';
    var html = file.contents.toString();

    var scripts = html.match(/\<script\s+src=\"[^\"]+\"/gm).map(function(script) {
        var matches = script.match(/\<script\s+src=\"([^\"]+)\"/);
        return matches && matches.length ? matches[1] : '';
    });
    var styles = html.match(/link\s+rel=\"stylesheet\"\s+href=\"[^\"]+\"/gm).map(function(style) {
        var matches = style.match(/link\s+rel=\"stylesheet\"\s+href=\"([^\"]+)\"/);
        return matches && matches.length ? matches[1] : '';
    });

    var loaderContent = `
    var domain = '';
    var elements = document.getElementsByTagName("script");
    for (var i = 0; i < elements.length; i++) {
        if (/${loaderName.replace(/\\./g, '\\.')}$/.test(elements[i].src)) {
            domain = elements[i].src.match(/(https?\\:\\/\\/[^\\/]+\\/)/)[1];
            break;
        }
    }

    function loadFile( filename ) {
        var fileref;
        if (/\.js$/.test( filename )) {
            fileref = document.createElement( 'script' );
            fileref.setAttribute( "type", "text/javascript" );
            fileref.setAttribute( "src", domain + filename );
        } else if (/\.css$/.test( filename )) {
            fileref = document.createElement( "link" );
            fileref.setAttribute( "rel", "stylesheet" );
            fileref.setAttribute( "type", "text/css" );
            fileref.setAttribute( "href", domain + filename );
        }
        document.getElementsByTagName( "head" )[ 0 ].appendChild( fileref );
    }

    [
    "${styles.join('",\n    "')}",
    "${scripts.join('",\n    "')}"
    ].forEach(loadFile);`;

    // `<!doctype html><html ng-app="SMI2"><head><meta charset="utf-8"><title>Tabix.io</title><base href="/"></head><body><div ui-view="" class="content-ui"></div>
    // <script src="http://beta.tabix.io/scripts/tabix.loader.js"></script>
    // </body></html>`;


    fs.writeFileSync(conf.paths.dist + '/scripts/' + loaderName, loaderContent);
};
