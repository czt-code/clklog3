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

/*
 * Licensed under the Apache License, Version 2.0 Copyright 2017 Tabix LLC,Igor Strykhar and other contributors
 */

'use strict';

class DrawText extends DrawBasicChart {
    constructor(Widget, drawType) {
        super(Widget);
        this.type = drawType.toUpperCase();
        this.library='text';
        this.widget.sizeX = 0;
        this.widget.sizeY = 0;
    }


    preProcessor() {

        // find template in DrawCommand
        let template = this.getDrawCommandObject();
        this.init = this.applyText(template);
    }
    applyText(template)
    {
        if (this.isDark()) {
            this.widget.element[0].style.background = '#404a59';
        }
        if (!template) {
            this.widget.element[0].innerHTML='<pre>'+JSON.stringify(this.widget.data, null, '\t')+'</pre>';
        }
        else {
            this.widget.element[0].innerHTML= Mustache.render(template, this.widget.data);
        }
        return true;
    }
    onResize() {

    }

}