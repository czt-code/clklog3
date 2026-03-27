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


class DrawC3 extends DrawBasicChart {
    constructor(Widget) {

        super(Widget);

        this.library = 'c3';
        this.bindto = false;//buildDrawChart запишет сюда элемент в котором рисовать
    }


    onResize() {
        // отправденна комманда resize
        if (this.chart && this.init) {
            // this.chart.setOption(this.options);
            // this.chart.resize();
        }
    }

    preProcessor() {
        //
        console.log('preProcessor>c3.generate');
        ;
        if (!this.initChartByJsCode()) {
            console.error("C3.Init by code");
            return false;
        }

        console.log("c3.options>", this.options);

        this.bindto.className += " c3";
        console.log('this.bindto.className',this.bindto.className);
        this.options.bindto = this.bindto;

        console.log("c3.options>", this.options);

        this.chart = c3.generate(this.options);
    }

}