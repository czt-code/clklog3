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

class WidgetPivot extends Widget {
    constructor(DataProvider, draw) {
        super(DataProvider, draw);

        this.type = "pivot";

        if (this.error || this.text) {
            return;
        }

        this.init = true;
        this.renderers = $.extend(
                $.pivotUtilities.renderers,
                $.pivotUtilities.c3_renderers,
                $.pivotUtilities.d3_renderers,
                $.pivotUtilities.export_renderers,
                $.pivotUtilities.subtotal_renderers
        );
        this.pivot = {
            config: {
                dataClass: $.pivotUtilities.SubtotalPivotData,
                // renderers: $.pivotUtilities.d3_renderers,

                renderer: this.renderers
            }
        };

        if (this.data.countAll == 1) {
            // результат толкьо одна отпра
            this.sizeX = 6;
            this.sizeY = 3;
        }

        this.sizeY = this.sizeY*2;
        this.sizeX = this.sizeX*2;
    }
}

angular.module(smi2.app.name).service('WidgetPivot', WidgetPivot);
