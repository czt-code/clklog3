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

var path = require('path');
var gulp = require('gulp');
var conf = require('./conf');
var sizereport = require('gulp-sizereport');

var browserSync = require('browser-sync');

var $ = require('gulp-load-plugins')();


gulp.task('scripts-reload', ['scripts'], function() {
        browserSync.reload();
});

gulp.task('scripts', function() {
    return gulp.src(path.join(conf.paths.src, '/app/**/*.js'))
        // .pipe($.eslint())
        // .pipe($.eslint.format())
        .pipe($.babel({
            presets: ['es2015', 'stage-0'],
            plugins: ["transform-es2015-modules-commonjs"]
        }))
        .on('error', conf.errorHandler('babel'))
        .pipe($.size())
        .pipe(sizereport());
});
