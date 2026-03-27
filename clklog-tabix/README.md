![Tabix Logo](http://ui.tabix.io/assets/images/logo2.png?123)

Open source simple business intelligence application and sql editor tool for Clickhouse.
![Tabix](https://tabix.io/media/fullsceen.png)

## Install

Not need, open in browser http://ui.tabix.io/

### If need install

[Install to you host](https://tabix.io/doc/Install/)

[Use with Docker](https://tabix.io/doc/Install/#variant-5-from-docker)

## Documentation

https://tabix.io/doc/

## Draw charts & map

![Tabix](https://tabix.io/anime/draws.gif?gigig)

## Requirements

-   Google Chrome version up 55 (chromium engine), not support FireFox & IE
-   Clickhouse server version up v1.1.54164
-   Not readonly CH user [note](https://tabix.io/doc/Requirements/#note)

## Tabix repositories

[Docs & articles](https://github.com/tabixio/tabix.docs)

[Tabix.backend server](https://github.com/tabixio/tabix.backend)

## Tabix changelog & news

[Tabix changelog & news in twitter](http://twitter.com/tabix_io)

[Tabix changelog in Docs](https://tabix.io/doc/Changelog/)

## Roadmap

[Tabix roadmap](https://tabix.io/doc/Roadmap/)

## License

Copyright 2018 Tabix LLC,Igor Strykhar and other contributors

Licensed under the Apache License, Version 2.0

Use components:

-   [Ace.JS](https://ace.c9.io/) Copyright (c) 2010, Ajax.org B.V.
-   [eCharts](https://github.com/ecomfe/echarts) Copyright (c) 2017, Baidu Inc.
-   [Handsontable](https://github.com/handsontable/handsontable)
-   [Lodash](https://github.com/lodash/lodash) Copyright JS Foundation
-   [pivottable](https://github.com/nicolaskruchten/pivottable)

## 问题解决

"angular-material": "^1.1.5"会自动下载 1.2.5 版本，需直接下载 1.1.5 版本包
"fun-metis-menu": "\*"引用的 metisMenu 版本太新，需单独下载对应的 metisMenu 2.7.0 版本
resolutions 中 angular 版本从 1.5.11->1.6.6
vinyl-fs版本过旧，添加新版本

$cookies.put对象时会把{}转码

搜索“本地测试”有相关测试代码
自行替换登录验证token


## 项目环境
node 10.20.1
npm 切换为国内镜像源：https://registry.npmmirror.com/ (防止依赖安装失败)

## 项目启动
-   1.先npm安装依赖
-   npm install
-   2.bowera安装依赖
-   bower install
-   3.gulp启动本地服务
-   gulp serve

## 项目打包
-   1.gulp build
-   2.打包后build目录下tabix文件夹内的/scripts、/styles、icon.png、plotly.min.js移到build目录下
-   3.配置文件config.js放到build目录下
