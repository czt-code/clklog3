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

var favicons = require('gulp-favicons'),
  gutil = require("gulp-util");
var path = require('path');
var gulp = require('gulp');
var conf = require('./conf');

gulp.task("favicons", function() {
  return gulp.src(path.join(conf.paths.src, '/assets/images/test-favicon.png')).pipe(favicons({
      path: "favicons/",
      display: "standalone",
      orientation: "portrait",
      online: false,
      html: false,
      replace: true,
      icons: {
        android: false,
        appleIcon: false,
        appleStartup: false,
        coast: false,
        favicons: true,
        firefox: false,
        opengraph: false,
        twitter: false,
        windows: false,
        yandex: false
      }
    }))
    .on("error", gutil.log)
    .pipe(gulp.dest(path.join(conf.paths.tmp, '/favicons/localhost/')));
});
