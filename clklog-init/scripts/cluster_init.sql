
-- 创建数据库

CREATE DATABASE IF NOT EXISTS ${CLKLOG_LOG_DB} on cluster bigdata;

-- 切换数据库

use ${CLKLOG_LOG_DB};

-- 埋点日志表

---- 本地表

CREATE TABLE IF NOT EXISTS log_analysis_local on cluster bigdata
(
    `kafka_data_time` String COMMENT '存入kafka时间',
    `project_name` String COMMENT '项目名',
    `project_token` String COMMENT '项目token',
    `crc` String COMMENT 'crc校验',
    `is_compress` String COMMENT '是否压缩',
    `client_ip` String COMMENT '客户端IP',
    `distinct_id` String COMMENT '访客ID',
    `log_time` DateTime64(3) COMMENT '日志时间',
    `stat_date` Date COMMENT '统计日期',
    `stat_hour` String COMMENT '统计时段',
    `flush_time` String COMMENT '采集刷新时间',
    `typeContext` String COMMENT '日志类型',
    `event` String COMMENT '事件',
    `time` String COMMENT '日志时间戳',
    `track_id` String COMMENT '采集ID',
    `identity_cookie_id` String COMMENT 'Web cookie ID',
    `lib` String COMMENT 'SDK 类型',
    `lib_method` String COMMENT '埋点方式',
    `lib_version` String COMMENT 'SDK 版本',
    `timezone_offset` String COMMENT '时区偏移量',
    `screen_height` String COMMENT '屏幕高度',
    `screen_width` String COMMENT '屏幕宽度',
    `viewport_height` String COMMENT '视区高度',
    `viewport_width` String COMMENT '视区宽度',
    `referrer` String COMMENT '前向地址',
    `url` String COMMENT '页面地址',
    `url_path` String COMMENT '页面路径',
    `title` String COMMENT '页面标题',
    `latest_referrer` String COMMENT '最近一次站外前向地址',
    `latest_search_keyword` String COMMENT '最近一次站外搜索引擎关键词',
    `latest_traffic_source_type` String COMMENT '最近一次站外流量来源类型',
    `is_first_day` String COMMENT '是否首日访问',
    `is_first_time` String COMMENT '是否首次触发事件',
    `referrer_host` String COMMENT '前向域名',
    `element_id` String COMMENT '页面元素编号',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `city` String COMMENT '城市',
    `app_id` String COMMENT '应用唯一标识',
    `app_name` String COMMENT '应用名称',
    `app_state` String COMMENT 'App 状态',
    `app_version` String COMMENT '应用版本',
    `app_crashed_reason` String COMMENT 'App崩溃原因',
    `brand` String COMMENT '设备品牌',
    `browser` String COMMENT '浏览器',
    `browser_version` String COMMENT '浏览器版本',
    `carrier` String COMMENT '运营商',
    `device_id` String COMMENT '设备 ID',
    `element_class_name` String COMMENT '元素样式名',
    `element_content` String COMMENT '元素内容',
    `element_name` String COMMENT '元素名称',
    `element_position` String COMMENT '元素位置',
    `element_selector` String COMMENT '元素选择器',
    `element_target_url` String COMMENT '元素链接地址',
    `element_type` String COMMENT '元素类型',
    `first_channel_ad_id` String COMMENT '首次渠道广告创意 ID',
    `first_channel_adgroup_id` String COMMENT '首次渠道广告组 ID',
    `first_channel_campaign_id` String COMMENT '首次渠道广告计划 ID',
    `first_channel_click_id` String COMMENT '首次渠道监测点击 ID',
    `first_channel_name` String COMMENT '首次渠道名称',
    `latest_landing_page` String COMMENT '最近一次落地页',
    `latest_referrer_host` String COMMENT '最近一次站外域名',
    `latest_scene` String COMMENT '最近一次启动场景',
    `latest_share_method` String COMMENT '最近一次分享时途径',
    `latest_utm_campaign` String COMMENT '最近一次广告系列名称',
    `latest_utm_content` String COMMENT '最近一次广告系列内容',
    `latest_utm_medium` String COMMENT '最近一次广告系列媒介',
    `latest_utm_source` String COMMENT '最近一次广告系列来源',
    `latest_utm_term` String COMMENT '最近一次广告系列字词',
    `latitude` Nullable(Float64) COMMENT '纬度',
    `longitude` Nullable(Float64) COMMENT '经度',
    `manufacturer` String COMMENT '设备制造商',
    `matched_key` String COMMENT '渠道匹配关键字',
    `matching_key_list` String COMMENT '渠道匹配关键字列表',
    `model` String COMMENT '设备型号',
    `network_type` String COMMENT '网络类型',
    `os` String COMMENT '操作系统',
    `os_version` String COMMENT '操作系统版本',
    `receive_time` String COMMENT '到达时间',
    `screen_name` String COMMENT '页面名称',
    `screen_orientation` String COMMENT '屏幕方向',
    `short_url_key` String COMMENT '短链 Key',
    `short_url_target` String COMMENT '短链目标地址',
    `source_package_name` String COMMENT '来源应用包名',
    `track_signup_original_id` String COMMENT '关联原始 ID',
    `user_agent` String COMMENT 'UserAgent',
    `utm_campaign` String COMMENT '广告系列名称',
    `utm_content` String COMMENT '广告系列内容',
    `utm_matching_type` String COMMENT '渠道追踪匹配模式',
    `utm_medium` String COMMENT '广告系列媒介',
    `utm_source` String COMMENT '广告系列来源',
    `utm_term` String COMMENT '广告系列字词',
    `viewport_position` Nullable(Int16) COMMENT '视区距顶部的位置',
    `wifi` String COMMENT '是否 WIFI',
    `event_duration` Float64 DEFAULT 0 COMMENT '事件时长',
    `download_channel` String COMMENT 'App下载渠道',
    `user_key` String DEFAULT '' COMMENT '用户登录信息',
    `is_logined` Int8 DEFAULT 0 COMMENT '用户是否登录',
    `event_session_id` String COMMENT '会话ID',
    `raw_url` String COMMENT '原url',
    `create_time` DateTime64(3) COMMENT '表记录创建时间',
    `internal_search_keyword` String COMMENT '站内搜索词',
    `anonymous_id` String COMMENT '匿名ID',
    `log_id` String COMMENT '日志ID',
    `user_id` String COMMENT '系统用户ID',
    `user_prop` String COMMENT '用户属性'
)
ENGINE = ReplicatedMergeTree('/clickhouse/tables/${CLKLOG_LOG_DB}/log_analysis_local/{shard}/', '{replica}')
PARTITION BY (stat_date)
ORDER BY distinct_id
SETTINGS index_granularity = 8192
COMMENT '埋点日志表';

---- 分布式表

CREATE TABLE IF NOT EXISTS log_analysis on cluster bigdata
(
    `kafka_data_time` String COMMENT '存入kafka时间',
    `project_name` String COMMENT '项目名',
    `project_token` String COMMENT '项目token',
    `crc` String COMMENT 'crc校验',
    `is_compress` String COMMENT '是否压缩',
    `client_ip` String COMMENT '客户端IP',
    `distinct_id` String COMMENT '访客ID',
    `log_time` DateTime64(3) COMMENT '日志时间',
    `stat_date` Date COMMENT '统计日期',
    `stat_hour` String COMMENT '统计时段',
    `flush_time` String COMMENT '采集刷新时间',
    `typeContext` String COMMENT '日志类型',
    `event` String COMMENT '事件',
    `time` String COMMENT '日志时间戳',
    `track_id` String COMMENT '采集ID',
    `identity_cookie_id` String COMMENT 'Web cookie ID',
    `lib` String COMMENT 'SDK 类型',
    `lib_method` String COMMENT '埋点方式',
    `lib_version` String COMMENT 'SDK 版本',
    `timezone_offset` String COMMENT '时区偏移量',
    `screen_height` String COMMENT '屏幕高度',
    `screen_width` String COMMENT '屏幕宽度',
    `viewport_height` String COMMENT '视区高度',
    `viewport_width` String COMMENT '视区宽度',
    `referrer` String COMMENT '前向地址',
    `url` String COMMENT '页面地址',
    `url_path` String COMMENT '页面路径',
    `title` String COMMENT '页面标题',
    `latest_referrer` String COMMENT '最近一次站外前向地址',
    `latest_search_keyword` String COMMENT '最近一次站外搜索引擎关键词',
    `latest_traffic_source_type` String COMMENT '最近一次站外流量来源类型',
    `is_first_day` String COMMENT '是否首日访问',
    `is_first_time` String COMMENT '是否首次触发事件',
    `referrer_host` String COMMENT '前向域名',
    `element_id` String COMMENT '页面元素编号',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `city` String COMMENT '城市',
    `app_id` String COMMENT '应用唯一标识',
    `app_name` String COMMENT '应用名称',
    `app_state` String COMMENT 'App 状态',
    `app_version` String COMMENT '应用版本',
    `app_crashed_reason` String COMMENT 'App崩溃原因',
    `brand` String COMMENT '设备品牌',
    `browser` String COMMENT '浏览器',
    `browser_version` String COMMENT '浏览器版本',
    `carrier` String COMMENT '运营商',
    `device_id` String COMMENT '设备 ID',
    `element_class_name` String COMMENT '元素样式名',
    `element_content` String COMMENT '元素内容',
    `element_name` String COMMENT '元素名称',
    `element_position` String COMMENT '元素位置',
    `element_selector` String COMMENT '元素选择器',
    `element_target_url` String COMMENT '元素链接地址',
    `element_type` String COMMENT '元素类型',
    `first_channel_ad_id` String COMMENT '首次渠道广告创意 ID',
    `first_channel_adgroup_id` String COMMENT '首次渠道广告组 ID',
    `first_channel_campaign_id` String COMMENT '首次渠道广告计划 ID',
    `first_channel_click_id` String COMMENT '首次渠道监测点击 ID',
    `first_channel_name` String COMMENT '首次渠道名称',
    `latest_landing_page` String COMMENT '最近一次落地页',
    `latest_referrer_host` String COMMENT '最近一次站外域名',
    `latest_scene` String COMMENT '最近一次启动场景',
    `latest_share_method` String COMMENT '最近一次分享时途径',
    `latest_utm_campaign` String COMMENT '最近一次广告系列名称',
    `latest_utm_content` String COMMENT '最近一次广告系列内容',
    `latest_utm_medium` String COMMENT '最近一次广告系列媒介',
    `latest_utm_source` String COMMENT '最近一次广告系列来源',
    `latest_utm_term` String COMMENT '最近一次广告系列字词',
    `latitude` Nullable(Float64) COMMENT '纬度',
    `longitude` Nullable(Float64) COMMENT '经度',
    `manufacturer` String COMMENT '设备制造商',
    `matched_key` String COMMENT '渠道匹配关键字',
    `matching_key_list` String COMMENT '渠道匹配关键字列表',
    `model` String COMMENT '设备型号',
    `network_type` String COMMENT '网络类型',
    `os` String COMMENT '操作系统',
    `os_version` String COMMENT '操作系统版本',
    `receive_time` String COMMENT '到达时间',
    `screen_name` String COMMENT '页面名称',
    `screen_orientation` String COMMENT '屏幕方向',
    `short_url_key` String COMMENT '短链 Key',
    `short_url_target` String COMMENT '短链目标地址',
    `source_package_name` String COMMENT '来源应用包名',
    `track_signup_original_id` String COMMENT '关联原始 ID',
    `user_agent` String COMMENT 'UserAgent',
    `utm_campaign` String COMMENT '广告系列名称',
    `utm_content` String COMMENT '广告系列内容',
    `utm_matching_type` String COMMENT '渠道追踪匹配模式',
    `utm_medium` String COMMENT '广告系列媒介',
    `utm_source` String COMMENT '广告系列来源',
    `utm_term` String COMMENT '广告系列字词',
    `viewport_position` Nullable(Int16) COMMENT '视区距顶部的位置',
    `wifi` String COMMENT '是否 WIFI',
    `event_duration` Float64 DEFAULT 0 COMMENT '事件时长',
    `download_channel` String COMMENT 'App下载渠道',
    `user_key` String DEFAULT '' COMMENT '用户登录信息',
    `is_logined` Int8 DEFAULT 0 COMMENT '用户是否登录',
    `event_session_id` String COMMENT '会话ID',
    `raw_url` String COMMENT '原url',
    `create_time` DateTime64(3) COMMENT '表记录创建时间',
    `internal_search_keyword` String COMMENT '站内搜索词',
    `anonymous_id` String COMMENT '匿名ID',
    `log_id` String COMMENT '日志ID',
    `user_id` String COMMENT '系统用户ID',
    `user_prop` String COMMENT '用户属性'
)
ENGINE = Distributed('bigdata', '${CLKLOG_LOG_DB}', 'log_analysis_local', rand())
COMMENT '埋点日志表';


-- 受访页面表

---- 本地表

CREATE TABLE IF NOT EXISTS visituri_summary_bydate_local on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `lib` String COMMENT '终端平台',
    `project_name` String COMMENT '项目名',
    `uri` String COMMENT '受访页面',
    `title` String COMMENT '页面标题',
    `pv` UInt32 DEFAULT 0 COMMENT '浏览量',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/${CLKLOG_LOG_DB}/visituri_summary_bydate_local/{shard}/', '{replica}')
PARTITION BY stat_date
ORDER BY (lib, project_name,uri,title)
SETTINGS index_granularity = 8192
COMMENT '受访页面表';

---- 分布式表

CREATE TABLE IF NOT EXISTS visituri_summary_bydate on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `lib` String COMMENT '终端平台',
    `project_name` String COMMENT '项目名',
    `uri` String COMMENT '受访页面',
    `title` String COMMENT '页面标题',
    `pv` UInt32 DEFAULT 0 COMMENT '浏览量',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = Distributed('bigdata', '${CLKLOG_LOG_DB}', 'visituri_summary_bydate_local', toYYYYMMDD(`stat_date`))
COMMENT '受访页面表';


-- 趋势详情按日统计表

---- 本地表

CREATE TABLE IF NOT EXISTS flow_trend_bydate_local on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `lib` String COMMENT '终端平台',
    `project_name` String COMMENT '项目名',
    `is_first_day` String COMMENT '是否首日访问',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `pv` UInt32 DEFAULT 0 COMMENT '浏览量',
    `visit_count` UInt32 DEFAULT 0 COMMENT '访问次数',
    `uv` UInt32 DEFAULT 0 COMMENT '访客数',
    `new_uv` UInt32 DEFAULT 0 COMMENT '新访客数',
    `ip_count` UInt32 DEFAULT 0 COMMENT '客户端Ip数',
    `visit_time` UInt64 DEFAULT 0 COMMENT '访问时长',
    `bounce_count` UInt32 DEFAULT 0 COMMENT '跳出次数',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/${CLKLOG_LOG_DB}/flow_trend_bydate_local/{shard}/', '{replica}')
PARTITION BY stat_date
ORDER BY (lib, project_name,country,province,is_first_day)
SETTINGS index_granularity = 8192
COMMENT '趋势详情按日统计表';


---- 分布式表

CREATE TABLE IF NOT EXISTS flow_trend_bydate on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `lib` String COMMENT '终端平台',
    `project_name` String COMMENT '项目名',
    `is_first_day` String COMMENT '是否首日访问',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `pv` UInt32 DEFAULT 0 COMMENT '浏览量',
    `visit_count` UInt32 DEFAULT 0 COMMENT '访问次数',
    `uv` UInt32 DEFAULT 0 COMMENT '访客数',
    `new_uv` UInt32 DEFAULT 0 COMMENT '新访客数',
    `ip_count` UInt32 DEFAULT 0 COMMENT '客户端Ip数',
    `visit_time` UInt64 DEFAULT 0 COMMENT '访问时长',
    `bounce_count` UInt32 DEFAULT 0 COMMENT '跳出次数',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = Distributed('bigdata', '${CLKLOG_LOG_DB}', 'flow_trend_bydate_local', toYYYYMMDD(`stat_date`))
COMMENT '趋势详情按日统计表';

-- 趋势详情按小时统计表

---- 本地表

CREATE TABLE IF NOT EXISTS flow_trend_byhour_local on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `stat_hour` String COMMENT '统计时刻',
    `lib` String COMMENT '终端平台',
    `project_name` String COMMENT '项目名',
    `is_first_day` String COMMENT '是否首日访问',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `pv` UInt32 DEFAULT 0 COMMENT '浏览量',
    `visit_count` UInt32 DEFAULT 0 COMMENT '访问次数',
    `uv` UInt32 DEFAULT 0 COMMENT '访客数',
    `new_uv` UInt32 DEFAULT 0 COMMENT '新访客数',
    `ip_count` UInt32 DEFAULT 0 COMMENT '客户端Ip数',
    `visit_time` UInt64 DEFAULT 0 COMMENT '访问时长',
    `bounce_count` UInt32 DEFAULT 0 COMMENT '跳出次数',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/${CLKLOG_LOG_DB}/flow_trend_byhour_local/{shard}/', '{replica}')
PARTITION BY stat_date
ORDER BY (lib, project_name,country,province,is_first_day,stat_hour)
SETTINGS index_granularity = 8192
COMMENT '趋势详情按小时统计表';

---- 分布式表

CREATE TABLE IF NOT EXISTS flow_trend_byhour on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `stat_hour` String COMMENT '统计时刻',
    `lib` String COMMENT '终端平台',
    `project_name` String COMMENT '项目名',
    `is_first_day` String COMMENT '是否首日访问',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `pv` UInt32 DEFAULT 0 COMMENT '浏览量',
    `visit_count` UInt32 DEFAULT 0 COMMENT '访问次数',
    `uv` UInt32 DEFAULT 0 COMMENT '访客数',
    `new_uv` UInt32 DEFAULT 0 COMMENT '新访客数',
    `ip_count` UInt32 DEFAULT 0 COMMENT '客户端Ip数',
    `visit_time` UInt64 DEFAULT 0 COMMENT '访问时长',
    `bounce_count` UInt32 DEFAULT 0 COMMENT '跳出次数',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = Distributed('bigdata', '${CLKLOG_LOG_DB}', 'flow_trend_byhour_local', toYYYYMMDD(`stat_date`))
COMMENT '趋势详情按小时统计表';


-- 搜索词详情表

---- 本地表

CREATE TABLE IF NOT EXISTS searchword_detail_bydate_local on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `lib` String COMMENT '终端平台',
    `project_name` String COMMENT '项目名',
    `is_first_day` String COMMENT '是否首日访问',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `searchword` String COMMENT '站外搜索词',
    `pv` UInt32 DEFAULT 0 COMMENT '浏览量',
    `visit_count` UInt32 DEFAULT 0 COMMENT '访问次数',
    `uv` UInt32 DEFAULT 0 COMMENT '访客数',
    `new_uv` UInt32 DEFAULT 0 COMMENT '新访客数',
    `ip_count` UInt32 DEFAULT 0 COMMENT '客户端Ip数',
    `visit_time` UInt64 DEFAULT 0 COMMENT '访问时长',
    `bounce_count` UInt32 DEFAULT 0 COMMENT '跳出次数',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/${CLKLOG_LOG_DB}/searchword_detail_bydate_local/{shard}/', '{replica}')
PARTITION BY stat_date
ORDER BY (lib, project_name,country,province,is_first_day,searchword)
SETTINGS index_granularity = 8192
COMMENT '站外搜索词详情表';

---- 分布式表

CREATE TABLE IF NOT EXISTS searchword_detail_bydate on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `lib` String COMMENT '终端平台',
    `project_name` String COMMENT '项目名',
    `is_first_day` String COMMENT '是否首日访问',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `searchword` String COMMENT '站外搜索词',
    `pv` UInt32 DEFAULT 0 COMMENT '浏览量',
    `visit_count` UInt32 DEFAULT 0 COMMENT '访问次数',
    `uv` UInt32 DEFAULT 0 COMMENT '访客数',
    `new_uv` UInt32 DEFAULT 0 COMMENT '新访客数',
    `ip_count` UInt32 DEFAULT 0 COMMENT '客户端Ip数',
    `visit_time` UInt64 DEFAULT 0 COMMENT '访问时长',
    `bounce_count` UInt32 DEFAULT 0 COMMENT '跳出次数',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = Distributed('bigdata', '${CLKLOG_LOG_DB}', 'searchword_detail_bydate_local', toYYYYMMDD(`stat_date`))
COMMENT '站外搜索词详情表';


-- 渠道详情表

----本地表

CREATE TABLE IF NOT EXISTS channel_detail_bydate_local on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `lib` String COMMENT '终端平台',
    `project_name` String COMMENT '项目名',
    `is_first_day` String COMMENT '是否首日访问',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `pv` UInt32 DEFAULT 0 COMMENT '浏览量',
    `visit_count` UInt32 DEFAULT 0 COMMENT '访问次数',
    `uv` UInt32 DEFAULT 0 COMMENT '访客数',
    `new_uv` UInt32 DEFAULT 0 COMMENT '新访客数',
    `ip_count` UInt32 DEFAULT 0 COMMENT '客户端Ip数',
    `visit_time` UInt64 DEFAULT 0 COMMENT '访问时长',
    `bounce_count` UInt32 DEFAULT 0 COMMENT '跳出次数',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/${CLKLOG_LOG_DB}/channel_detail_bydate_local/{shard}/', '{replica}')
PARTITION BY stat_date
ORDER BY (lib, project_name,country,province,is_first_day)
SETTINGS index_granularity = 8192
COMMENT '渠道详情表';

---- 分布式表

CREATE TABLE IF NOT EXISTS channel_detail_bydate on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `lib` String COMMENT '终端平台',
    `project_name` String COMMENT '项目名',
    `is_first_day` String COMMENT '是否首日访问',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `pv` UInt32 DEFAULT 0 COMMENT '浏览量',
    `visit_count` UInt32 DEFAULT 0 COMMENT '访问次数',
    `uv` UInt32 DEFAULT 0 COMMENT '访客数',
    `new_uv` UInt32 DEFAULT 0 COMMENT '新访客数',
    `ip_count` UInt32 DEFAULT 0 COMMENT '客户端Ip数',
    `visit_time` UInt64 DEFAULT 0 COMMENT '访问时长',
    `bounce_count` UInt32 DEFAULT 0 COMMENT '跳出次数',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = Distributed('bigdata', '${CLKLOG_LOG_DB}', 'channel_detail_bydate_local', toYYYYMMDD(`stat_date`))
COMMENT '渠道详情表';


-- 设备详情表

---- 本地表

CREATE TABLE IF NOT EXISTS device_detail_bydate_local on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `lib` String COMMENT '终端平台',
    `project_name` String COMMENT '项目名',
    `is_first_day` String COMMENT '是否首日访问',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `device` String COMMENT '设备',
    `pv` UInt32 DEFAULT 0 COMMENT '浏览量',
    `visit_count` UInt32 DEFAULT 0 COMMENT '访问次数',
    `uv` UInt32 DEFAULT 0 COMMENT '访客数',
    `new_uv` UInt32 DEFAULT 0 COMMENT '新访客数',
    `ip_count` UInt32 DEFAULT 0 COMMENT '客户端Ip数',
    `visit_time` UInt64 DEFAULT 0 COMMENT '访问时长',
    `bounce_count` UInt32 DEFAULT 0 COMMENT '跳出次数',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/${CLKLOG_LOG_DB}/device_detail_bydate_local/{shard}/', '{replica}')
PARTITION BY stat_date
ORDER BY (lib, project_name,country,province,is_first_day,device)
SETTINGS index_granularity = 8192
COMMENT '设备详情表';

---- 分布式表

CREATE TABLE IF NOT EXISTS device_detail_bydate on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `lib` String COMMENT '终端平台',
    `project_name` String COMMENT '项目名',
    `is_first_day` String COMMENT '是否首日访问',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `device` String COMMENT '设备',
    `pv` UInt32 DEFAULT 0 COMMENT '浏览量',
    `visit_count` UInt32 DEFAULT 0 COMMENT '访问次数',
    `uv` UInt32 DEFAULT 0 COMMENT '访客数',
    `new_uv` UInt32 DEFAULT 0 COMMENT '新访客数',
    `ip_count` UInt32 DEFAULT 0 COMMENT '客户端Ip数',
    `visit_time` UInt64 DEFAULT 0 COMMENT '访问时长',
    `bounce_count` UInt32 DEFAULT 0 COMMENT '跳出次数',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = Distributed('bigdata', '${CLKLOG_LOG_DB}', 'device_detail_bydate_local', toYYYYMMDD(`stat_date`))
COMMENT '设备详情表';


-- 新老访客详情表

---- 本地表

CREATE TABLE IF NOT EXISTS visitor_detail_bydate_local on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `lib` String COMMENT '终端平台',
    `project_name` String COMMENT '项目名',
    `is_first_day` String COMMENT '是否首日访问',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `pv` UInt32 DEFAULT 0 COMMENT '浏览量',
    `visit_count` UInt32 DEFAULT 0 COMMENT '访问次数',
    `uv` UInt32 DEFAULT 0 COMMENT '访客数',
    `new_uv` UInt32 DEFAULT 0 COMMENT '新访客数',
    `ip_count` UInt32 DEFAULT 0 COMMENT '客户端Ip数',
    `visit_time` UInt64 DEFAULT 0 COMMENT '访问时长',
    `bounce_count` UInt32 DEFAULT 0 COMMENT '跳出次数',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/${CLKLOG_LOG_DB}/visitor_detail_bydate_local/{shard}/', '{replica}')
PARTITION BY stat_date
ORDER BY (lib, project_name,country,province,is_first_day)
SETTINGS index_granularity = 8192
COMMENT '新老访客详情表';

---- 分布式表

CREATE TABLE IF NOT EXISTS visitor_detail_bydate on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `lib` String COMMENT '终端平台',
    `project_name` String COMMENT '项目名',
    `is_first_day` String COMMENT '是否首日访问',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `pv` UInt32 DEFAULT 0 COMMENT '浏览量',
    `visit_count` UInt32 DEFAULT 0 COMMENT '访问次数',
    `uv` UInt32 DEFAULT 0 COMMENT '访客数',
    `new_uv` UInt32 DEFAULT 0 COMMENT '新访客数',
    `ip_count` UInt32 DEFAULT 0 COMMENT '客户端Ip数',
    `visit_time` UInt64 DEFAULT 0 COMMENT '访问时长',
    `bounce_count` UInt32 DEFAULT 0 COMMENT '跳出次数',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = Distributed('bigdata', '${CLKLOG_LOG_DB}', 'visitor_detail_bydate_local', toYYYYMMDD(`stat_date`))
COMMENT '新老访客详情表';


-- 新老访客生命周期详情表

---- 本地表

CREATE TABLE IF NOT EXISTS visitor_life_bydate_local on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `lib` String COMMENT '终端平台',
    `project_name` String COMMENT '项目名',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `new_uv` UInt32 DEFAULT 0 COMMENT '新访客数',
    `continuous_active_uv` UInt32 DEFAULT 0 COMMENT '活跃用户',
    `revisit_uv` UInt32 DEFAULT 0 COMMENT '回流用户',
    `silent_uv` UInt32 DEFAULT 0 COMMENT '沉默用户',
    `churn_uv` UInt32 DEFAULT 0 COMMENT '流失用户',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/${CLKLOG_LOG_DB}/visitor_life_bydate_local/{shard}/', '{replica}')
PARTITION BY stat_date
ORDER BY (lib, project_name,country,province)
SETTINGS index_granularity = 8192
COMMENT '新老访客生命周期详情表';

---- 分布式表

CREATE TABLE IF NOT EXISTS visitor_life_bydate on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `lib` String COMMENT '终端平台',
    `project_name` String COMMENT '项目名',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `new_uv` UInt32 DEFAULT 0 COMMENT '新访客数',
    `continuous_active_uv` UInt32 DEFAULT 0 COMMENT '活跃用户',
    `revisit_uv` UInt32 DEFAULT 0 COMMENT '回流用户',
    `silent_uv` UInt32 DEFAULT 0 COMMENT '沉默用户',
    `churn_uv` UInt32 DEFAULT 0 COMMENT '流失用户',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = Distributed('bigdata', '${CLKLOG_LOG_DB}', 'visitor_life_bydate_local', toYYYYMMDD(`stat_date`))
COMMENT '新老访客生命周期详情表';


-- 来源网站详情表

---- 本地表

CREATE TABLE IF NOT EXISTS sourcesite_detail_bydate_local on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `lib` String COMMENT '终端平台',
    `project_name` String COMMENT '项目名',
    `is_first_day` String COMMENT '是否首日访问',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `sourcesite` String COMMENT '来源网站',
    `pv` UInt32 DEFAULT 0 COMMENT '浏览量',
    `visit_count` UInt32 DEFAULT 0 COMMENT '访问次数',
    `uv` UInt32 DEFAULT 0 COMMENT '访客数',
    `new_uv` UInt32 DEFAULT 0 COMMENT '新访客数',
    `ip_count` UInt32 DEFAULT 0 COMMENT '客户端Ip数',
    `visit_time` UInt64 DEFAULT 0 COMMENT '访问时长',
    `bounce_count` UInt32 DEFAULT 0 COMMENT '跳出次数',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/${CLKLOG_LOG_DB}/sourcesite_detail_bydate_local/{shard}/', '{replica}')
PARTITION BY stat_date
ORDER BY (lib, project_name,country,province,is_first_day,sourcesite)
SETTINGS index_granularity = 8192
COMMENT '来源网站详情表';

---- 分布式表

CREATE TABLE IF NOT EXISTS sourcesite_detail_bydate on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `lib` String COMMENT '终端平台',
    `project_name` String COMMENT '项目名',
    `is_first_day` String COMMENT '是否首日访问',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `sourcesite` String COMMENT '来源网站',
    `pv` UInt32 DEFAULT 0 COMMENT '浏览量',
    `visit_count` UInt32 DEFAULT 0 COMMENT '访问次数',
    `uv` UInt32 DEFAULT 0 COMMENT '访客数',
    `new_uv` UInt32 DEFAULT 0 COMMENT '新访客数',
    `ip_count` UInt32 DEFAULT 0 COMMENT '客户端Ip数',
    `visit_time` UInt64 DEFAULT 0 COMMENT '访问时长',
    `bounce_count` UInt32 DEFAULT 0 COMMENT '跳出次数',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = Distributed('bigdata', '${CLKLOG_LOG_DB}', 'sourcesite_detail_bydate_local', toYYYYMMDD(`stat_date`))
COMMENT '来源网站详情表';



-- 用户访问页统计分布表


---- 本地表

CREATE TABLE IF NOT EXISTS user_visituri_stat_bydate_local on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `lib` String COMMENT '终端平台',
    `project_name` String COMMENT '项目名',
    `is_first_day` String COMMENT '是否首日访问',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `pv0_uv` UInt32 DEFAULT 0 COMMENT '访问页数为0个的访客数',
    `pv1_uv` UInt32 DEFAULT 0 COMMENT '访问页数为1个的访客数',
    `pv2_5_uv` UInt32 DEFAULT 0 COMMENT '访问页数为2到5个的访客数',
    `pv6_10_uv` UInt32 DEFAULT 0 COMMENT '访问页数为6到10个的访客数',
    `pv11_20_uv` UInt32 DEFAULT 0 COMMENT '访问页数为11到20个的访客数',
    `pv21_30_uv` UInt32 DEFAULT 0 COMMENT '访问页数为21到30个的访客数',
    `pv31_40_uv` UInt32 DEFAULT 0 COMMENT '访问页数为31到40个的访客数',
    `pv41_50_uv` UInt32 DEFAULT 0 COMMENT '访问页数为41到50个的访客数',
    `pv51_100_uv` UInt32 DEFAULT 0 COMMENT '访问页数为51到100个的访客数',
    `pv101_uv` UInt32 DEFAULT 0 COMMENT '访问页数为101个以上的访客数',
    `v1_uri` UInt32 DEFAULT 0 COMMENT '浏览不同uri数量为1个的访客数',
    `v2_5_uri` UInt32 DEFAULT 0 COMMENT '浏览不同uri数量为2到5个的访客数',
    `v6_10_uri` UInt32 DEFAULT 0 COMMENT '浏览不同uri数量为6到10个的访客数',
    `v11_20_uri` UInt32 DEFAULT 0 COMMENT '浏览不同uri数量为11到20个的访客数',
    `v21_30_uri` UInt32 DEFAULT 0 COMMENT '浏览不同uri数量为21到30个的访客数',
    `v31_40_uri` UInt32 DEFAULT 0 COMMENT '浏览不同uri数量为31到40个的访客数',
    `v41_50_uri` UInt32 DEFAULT 0 COMMENT '浏览不同uri数量为41到50个的访客数',
    `v51_100_uri` UInt32 DEFAULT 0 COMMENT '浏览不同uri数量为51到100个的访客数',
    `v100_uri` UInt32 DEFAULT 0 COMMENT '浏览不同uri数量为100个以上的访客数',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/${CLKLOG_LOG_DB}/user_visituri_stat_bydate_local/{shard}/', '{replica}')
PARTITION BY stat_date
ORDER BY (lib, project_name,country,province,is_first_day)
SETTINGS index_granularity = 8192
COMMENT '用户访问页数、访问深度分布表';

---- 分布式表

CREATE TABLE IF NOT EXISTS user_visituri_stat_bydate on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `lib` String COMMENT '终端平台',
    `project_name` String COMMENT '项目名',
    `is_first_day` String COMMENT '是否首日访问',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `pv0_uv` UInt32 DEFAULT 0 COMMENT '访问页数为0个的访客数',
    `pv1_uv` UInt32 DEFAULT 0 COMMENT '访问页数为1个的访客数',
    `pv2_5_uv` UInt32 DEFAULT 0 COMMENT '访问页数为2到5个的访客数',
    `pv6_10_uv` UInt32 DEFAULT 0 COMMENT '访问页数为6到10个的访客数',
    `pv11_20_uv` UInt32 DEFAULT 0 COMMENT '访问页数为11到20个的访客数',
    `pv21_30_uv` UInt32 DEFAULT 0 COMMENT '访问页数为21到30个的访客数',
    `pv31_40_uv` UInt32 DEFAULT 0 COMMENT '访问页数为31到40个的访客数',
    `pv41_50_uv` UInt32 DEFAULT 0 COMMENT '访问页数为41到50个的访客数',
    `pv51_100_uv` UInt32 DEFAULT 0 COMMENT '访问页数为51到100个的访客数',
    `pv101_uv` UInt32 DEFAULT 0 COMMENT '访问页数为101个以上的访客数',
    `v1_uri` UInt32 DEFAULT 0 COMMENT '浏览不同uri数量为1个的访客数',
    `v2_5_uri` UInt32 DEFAULT 0 COMMENT '浏览不同uri数量为2到5个的访客数',
    `v6_10_uri` UInt32 DEFAULT 0 COMMENT '浏览不同uri数量为6到10个的访客数',
    `v11_20_uri` UInt32 DEFAULT 0 COMMENT '浏览不同uri数量为11到20个的访客数',
    `v21_30_uri` UInt32 DEFAULT 0 COMMENT '浏览不同uri数量为21到30个的访客数',
    `v31_40_uri` UInt32 DEFAULT 0 COMMENT '浏览不同uri数量为31到40个的访客数',
    `v41_50_uri` UInt32 DEFAULT 0 COMMENT '浏览不同uri数量为41到50个的访客数',
    `v51_100_uri` UInt32 DEFAULT 0 COMMENT '浏览不同uri数量为51到100个的访客数',
    `v100_uri` UInt32 DEFAULT 0 COMMENT '浏览不同uri数量为100个以上的访客数',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = Distributed('bigdata', '${CLKLOG_LOG_DB}', 'user_visituri_stat_bydate_local', toYYYYMMDD(`stat_date`))
COMMENT '用户访问页数、访问深度分布表';


-- 用户访问频次、访问时长分布表

---- 本地表

CREATE TABLE IF NOT EXISTS user_visit_stat_bydate_local on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `lib` String COMMENT '终端平台',
    `project_name` String COMMENT '项目名',
    `is_first_day` String COMMENT '是否首日访问',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `v1_uv` UInt32 DEFAULT 0 COMMENT '访问次数为1次的访客数',
    `v2_uv` UInt32 DEFAULT 0 COMMENT '访问次数为2次的访客数',
    `v3_uv` UInt32 DEFAULT 0 COMMENT '访问次数为3次的访客数',
    `v4_uv` UInt32 DEFAULT 0 COMMENT '访问次数为4次的访客数',
    `v5_uv` UInt32 DEFAULT 0 COMMENT '访问次数为5次的访客数',
    `v6_uv` UInt32 DEFAULT 0 COMMENT '访问次数为6次的访客数',
    `v7_uv` UInt32 DEFAULT 0 COMMENT '访问次数为7次的访客数',
    `v8_uv` UInt32 DEFAULT 0 COMMENT '访问次数为8次的访客数',
    `v9_uv` UInt32 DEFAULT 0 COMMENT '访问次数为9次的访客数',
    `v10_uv` UInt32 DEFAULT 0 COMMENT '访问次数为10次的访客数',
    `v11_15_uv` UInt32 DEFAULT 0 COMMENT '访问次数为11到15次的访客数',
    `v16_50_uv` UInt32 DEFAULT 0 COMMENT '访问次数为16到50次的访客数',
    `v51_100_uv` UInt32 DEFAULT 0 COMMENT '访问次数为51到100次的访客数',
    `v101_200_uv` UInt32 DEFAULT 0 COMMENT '访问次数为101到200次的访客数',
    `v201_300_uv` UInt32 DEFAULT 0 COMMENT '访问次数为201到300次的访客数',
    `v300_uv` UInt32 DEFAULT 0 COMMENT '访问次数为300次以上的访客数',
    `vt0_10_uv` UInt32 DEFAULT 0 COMMENT '访问时长为0到10秒的访客数',
    `vt10_30_uv` UInt32 DEFAULT 0 COMMENT '访问时长为10秒到30秒的访客数',
    `vt30_60_uv` UInt32 DEFAULT 0 COMMENT '访问时长为30秒到60秒的访客数',
    `vt60_120_uv` UInt32 DEFAULT 0 COMMENT '访问时长为60秒到120秒的访客数',
    `vt120_180_uv` UInt32 DEFAULT 0 COMMENT '访问时长为120秒到180秒的访客数',
    `vt180_240_uv` UInt32 DEFAULT 0 COMMENT '访问时长为180秒到240秒的访客数',
    `vt240_300_uv` UInt32 DEFAULT 0 COMMENT '访问时长为240秒到300秒的访客数',
    `vt300_600_uv` UInt32 DEFAULT 0 COMMENT '访问时长为300秒到600秒的访客数',
    `vt600_1800_uv` UInt32 DEFAULT 0 COMMENT '访问时长为600秒到1800秒的访客数',
    `vt1800_3600_uv` UInt32 DEFAULT 0 COMMENT '访问时长为1800秒到3600秒的访客数',
    `vt3600_uv` UInt32 DEFAULT 0 COMMENT '访问时长为3600秒以上的访客数',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/${CLKLOG_LOG_DB}/user_visit_stat_bydate_local/{shard}/', '{replica}')
PARTITION BY stat_date
ORDER BY (lib, project_name,country,province,is_first_day)
SETTINGS index_granularity = 8192
COMMENT '用户访问频次、访问时长分布表';

---- 分布式表

CREATE TABLE IF NOT EXISTS user_visit_stat_bydate on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `lib` String COMMENT '终端平台',
    `project_name` String COMMENT '项目名',
    `is_first_day` String COMMENT '是否首日访问',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `v1_uv` UInt32 DEFAULT 0 COMMENT '访问次数为1次的访客数',
    `v2_uv` UInt32 DEFAULT 0 COMMENT '访问次数为2次的访客数',
    `v3_uv` UInt32 DEFAULT 0 COMMENT '访问次数为3次的访客数',
    `v4_uv` UInt32 DEFAULT 0 COMMENT '访问次数为4次的访客数',
    `v5_uv` UInt32 DEFAULT 0 COMMENT '访问次数为5次的访客数',
    `v6_uv` UInt32 DEFAULT 0 COMMENT '访问次数为6次的访客数',
    `v7_uv` UInt32 DEFAULT 0 COMMENT '访问次数为7次的访客数',
    `v8_uv` UInt32 DEFAULT 0 COMMENT '访问次数为8次的访客数',
    `v9_uv` UInt32 DEFAULT 0 COMMENT '访问次数为9次的访客数',
    `v10_uv` UInt32 DEFAULT 0 COMMENT '访问次数为10次的访客数',
    `v11_15_uv` UInt32 DEFAULT 0 COMMENT '访问次数为11到15次的访客数',
    `v16_50_uv` UInt32 DEFAULT 0 COMMENT '访问次数为16到50次的访客数',
    `v51_100_uv` UInt32 DEFAULT 0 COMMENT '访问次数为51到100次的访客数',
    `v101_200_uv` UInt32 DEFAULT 0 COMMENT '访问次数为101到200次的访客数',
    `v201_300_uv` UInt32 DEFAULT 0 COMMENT '访问次数为201到300次的访客数',
    `v300_uv` UInt32 DEFAULT 0 COMMENT '访问次数为300次以上的访客数',
    `vt0_10_uv` UInt32 DEFAULT 0 COMMENT '访问时长为0到10秒的访客数',
    `vt10_30_uv` UInt32 DEFAULT 0 COMMENT '访问时长为10秒到30秒的访客数',
    `vt30_60_uv` UInt32 DEFAULT 0 COMMENT '访问时长为30秒到60秒的访客数',
    `vt60_120_uv` UInt32 DEFAULT 0 COMMENT '访问时长为60秒到120秒的访客数',
    `vt120_180_uv` UInt32 DEFAULT 0 COMMENT '访问时长为120秒到180秒的访客数',
    `vt180_240_uv` UInt32 DEFAULT 0 COMMENT '访问时长为180秒到240秒的访客数',
    `vt240_300_uv` UInt32 DEFAULT 0 COMMENT '访问时长为240秒到300秒的访客数',
    `vt300_600_uv` UInt32 DEFAULT 0 COMMENT '访问时长为300秒到600秒的访客数',
    `vt600_1800_uv` UInt32 DEFAULT 0 COMMENT '访问时长为600秒到1800秒的访客数',
    `vt1800_3600_uv` UInt32 DEFAULT 0 COMMENT '访问时长为1800秒到3600秒的访客数',
    `vt3600_uv` UInt32 DEFAULT 0 COMMENT '访问时长为3600秒以上的访客数',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = Distributed('bigdata', '${CLKLOG_LOG_DB}', 'user_visit_stat_bydate_local', toYYYYMMDD(`stat_date`))
COMMENT '用户访问频次、访问时长分布表';


-- 地域详情表

---- 本地表

CREATE TABLE IF NOT EXISTS area_detail_bydate_local on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `lib` String COMMENT '终端平台',
    `project_name` String COMMENT '项目名',
    `is_first_day` String COMMENT '是否首日访问',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `city` String COMMENT '城市',
    `pv` UInt32 DEFAULT 0 COMMENT '浏览量',
    `visit_count` UInt32 DEFAULT 0 COMMENT '访问次数',
    `uv` UInt32 DEFAULT 0 COMMENT '访客数',
    `new_uv` UInt32 DEFAULT 0 COMMENT '新访客数',
    `ip_count` UInt32 DEFAULT 0 COMMENT '客户端Ip数',
    `visit_time` UInt64 DEFAULT 0 COMMENT '访问时长',
    `bounce_count` UInt32 DEFAULT 0 COMMENT '跳出次数',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/${CLKLOG_LOG_DB}/area_detail_bydate_local/{shard}/', '{replica}')
PARTITION BY stat_date
ORDER BY (lib, project_name,country,province,is_first_day,city)
SETTINGS index_granularity = 8192
COMMENT '地域详情表';

---- 分布式表

CREATE TABLE IF NOT EXISTS area_detail_bydate on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `lib` String COMMENT '终端平台',
    `project_name` String COMMENT '项目名',
    `is_first_day` String COMMENT '是否首日访问',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `city` String COMMENT '城市',
    `pv` UInt32 DEFAULT 0 COMMENT '浏览量',
    `visit_count` UInt32 DEFAULT 0 COMMENT '访问次数',
    `uv` UInt32 DEFAULT 0 COMMENT '访客数',
    `new_uv` UInt32 DEFAULT 0 COMMENT '新访客数',
    `ip_count` UInt32 DEFAULT 0 COMMENT '客户端Ip数',
    `visit_time` UInt64 DEFAULT 0 COMMENT '访问时长',
    `bounce_count` UInt32 DEFAULT 0 COMMENT '跳出次数',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = Distributed('bigdata', '${CLKLOG_LOG_DB}', 'area_detail_bydate_local', toYYYYMMDD(`stat_date`))
COMMENT '地域详情表';


-- 受访页面详情表

---- 本地表

CREATE TABLE IF NOT EXISTS visituri_detail_bydate_local on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `lib` String COMMENT '终端平台',
    `project_name` String COMMENT '项目名',
    `is_first_day` String COMMENT '是否首日访问',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `uri` String COMMENT '受访页面',
    `uri_path` String COMMENT '受访页面路径',
    `title` String COMMENT '受访页面标题',
    `host` String COMMENT '域名',
    `pv` UInt32 DEFAULT 0 COMMENT '浏览量',
    `visit_count` UInt32 DEFAULT 0 COMMENT '访问次数',
    `uv` UInt32 DEFAULT 0 COMMENT '访客数',
    `new_uv` UInt32 DEFAULT 0 COMMENT '新访客数',
    `ip_count` UInt32 DEFAULT 0 COMMENT '客户端Ip数',
    `visit_time` UInt64 DEFAULT 0 COMMENT '访问时长',
    `bounce_count` UInt32 DEFAULT 0 COMMENT '跳出次数',
    `entry_count` UInt32 DEFAULT 0 COMMENT '入口页次数',
    `exit_count` UInt32 DEFAULT 0 COMMENT '退出页次数',
    `down_pv_count` UInt32 DEFAULT 0 COMMENT '贡献下游浏览量的次数',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/${CLKLOG_LOG_DB}/visituri_detail_bydate_local/{shard}/', '{replica}')
PARTITION BY stat_date
ORDER BY (lib, project_name,country,province,is_first_day,title,uri,uri_path,host)
SETTINGS index_granularity = 8192
COMMENT '受访页面详情表';

---- 分布式表

CREATE TABLE IF NOT EXISTS visituri_detail_bydate on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `lib` String COMMENT '终端平台',
    `project_name` String COMMENT '项目名',
    `is_first_day` String COMMENT '是否首日访问',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `uri` String COMMENT '受访页面',
    `uri_path` String COMMENT '受访页面路径',
    `title` String COMMENT '受访页面标题',
    `host` String COMMENT '域名',
    `pv` UInt32 DEFAULT 0 COMMENT '浏览量',
    `visit_count` UInt32 DEFAULT 0 COMMENT '访问次数',
    `uv` UInt32 DEFAULT 0 COMMENT '访客数',
    `new_uv` UInt32 DEFAULT 0 COMMENT '新访客数',
    `ip_count` UInt32 DEFAULT 0 COMMENT '客户端Ip数',
    `visit_time` UInt64 DEFAULT 0 COMMENT '访问时长',
    `bounce_count` UInt32 DEFAULT 0 COMMENT '跳出次数',
    `entry_count` UInt32 DEFAULT 0 COMMENT '入口页次数',
    `exit_count` UInt32 DEFAULT 0 COMMENT '退出页次数',
    `down_pv_count` UInt32 DEFAULT 0 COMMENT '贡献下游浏览量的次数',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = Distributed('bigdata', '${CLKLOG_LOG_DB}', 'visituri_detail_bydate_local', toYYYYMMDD(`stat_date`))
COMMENT '受访页面详情表';


-- 用户详细信息表

---- 本地表

CREATE TABLE IF NOT EXISTS visitor_detail_byinfo_local on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `lib` String COMMENT '终端平台',
    `project_name` String COMMENT '项目名',
    `is_first_day` String COMMENT '是否首日访问',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `city` String COMMENT '城市',
    `distinct_id` String COMMENT '访客ID',
    `client_ip` String COMMENT '客户端IP',
    `manufacturer` String COMMENT '设备制造商',
    `latest_time` DateTime64(3) COMMENT '最近访问时间',
    `first_time` DateTime64(3) COMMENT '首次访问时间',
    `visit_time` UInt64 DEFAULT 0 COMMENT '访问时长',
    `visit_count` UInt32 DEFAULT 0 COMMENT '访问次数',
    `pv` UInt32 DEFAULT 0 COMMENT '浏览量',
    `bounce_count` UInt32 DEFAULT 0 COMMENT '跳出次数',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/${CLKLOG_LOG_DB}/visitor_detail_byinfo_local/{shard}/', '{replica}')
PARTITION BY stat_date
ORDER BY (lib, project_name,is_first_day,distinct_id)
SETTINGS index_granularity = 8192
COMMENT '用户详细信息表';

---- 分布式表

CREATE TABLE IF NOT EXISTS visitor_detail_byinfo on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `lib` String COMMENT '终端平台',
    `project_name` String COMMENT '项目名',
    `is_first_day` String COMMENT '是否首日访问',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `city` String COMMENT '城市',
    `distinct_id` String COMMENT '访客ID',
    `client_ip` String COMMENT '客户端IP',
    `manufacturer` String COMMENT '设备制造商',
    `latest_time` DateTime64(3) COMMENT '最近访问时间',
    `first_time` DateTime64(3) COMMENT '首次访问时间',
    `visit_time` UInt64 DEFAULT 0 COMMENT '访问时长',
    `visit_count` UInt32 DEFAULT 0 COMMENT '访问次数',
    `pv` UInt32 DEFAULT 0 COMMENT '浏览量',
    `bounce_count` UInt32 DEFAULT 0 COMMENT '跳出次数',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = Distributed('bigdata', '${CLKLOG_LOG_DB}', 'visitor_detail_byinfo_local', toYYYYMMDD(`stat_date`))
COMMENT '用户详细信息表';


-- 用户详细信息访问表

---- 本地表

CREATE TABLE IF NOT EXISTS visitor_detail_bysession_local on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `project_name` String COMMENT '项目名',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `client_ip` String COMMENT '客户端IP',
    `sourcesite` String COMMENT '来源网站',
    `searchword` String COMMENT '搜索词',
    `distinct_id` String COMMENT '访客ID',
    `event_session_id` String COMMENT '会话ID',
    `first_time` DateTime64(3) COMMENT '首次访问时间',
    `latest_time` DateTime64(3) COMMENT '最近访问时间',
    `visit_time` UInt64 DEFAULT 0 COMMENT '访问时长',
    `pv` UInt32 DEFAULT 0 COMMENT '浏览量',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/${CLKLOG_LOG_DB}/visitor_detail_bysession_local/{shard}/', '{replica}')
PARTITION BY stat_date
ORDER BY (project_name, distinct_id, event_session_id)
SETTINGS index_granularity = 8192
COMMENT '用户详细信息访问表';

---- 分布式表

CREATE TABLE IF NOT EXISTS visitor_detail_bysession on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `project_name` String COMMENT '项目名',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `client_ip` String COMMENT '客户端IP',
    `sourcesite` String COMMENT '来源网站',
    `searchword` String COMMENT '搜索词',
    `distinct_id` String COMMENT '访客ID',
    `event_session_id` String COMMENT '会话ID',
    `first_time` DateTime64(3) COMMENT '首次访问时间',
    `latest_time` DateTime64(3) COMMENT '最近访问时间',
    `visit_time` UInt64 DEFAULT 0 COMMENT '访问时长',
    `pv` UInt32 DEFAULT 0 COMMENT '浏览量',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = Distributed('bigdata', '${CLKLOG_LOG_DB}', 'visitor_detail_bysession_local', toYYYYMMDD(`stat_date`))
COMMENT '用户详细信息访问表';


-- 来源网站详情表

---- 本地表

CREATE TABLE IF NOT EXISTS sourcesite_detail_bydate_internal_local on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `lib` String COMMENT '终端平台',
    `project_name` String COMMENT '项目名',
    `is_first_day` String COMMENT '是否首日访问',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `sourcesite` String COMMENT '来源网站',
    `latest_referrer` String COMMENT '最近一次站外前向地址',
    `pv` UInt32 DEFAULT 0 COMMENT '浏览量',
    `visit_count` UInt32 DEFAULT 0 COMMENT '访问次数',
    `uv` UInt32 DEFAULT 0 COMMENT '访客数',
    `new_uv` UInt32 DEFAULT 0 COMMENT '新访客数',
    `ip_count` UInt32 DEFAULT 0 COMMENT '客户端Ip数',
    `visit_time` UInt64 DEFAULT 0 COMMENT '访问时长',
    `bounce_count` UInt32 DEFAULT 0 COMMENT '跳出次数',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/${CLKLOG_LOG_DB}/sourcesite_detail_bydate_internal_local/{shard}/', '{replica}')
PARTITION BY stat_date
ORDER BY (lib, project_name,country,province,is_first_day,sourcesite,latest_referrer)
SETTINGS index_granularity = 8192
COMMENT '来源网站详情表';

---- 分布式表

CREATE TABLE IF NOT EXISTS sourcesite_detail_bydate_internal on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `lib` String COMMENT '终端平台',
    `project_name` String COMMENT '项目名',
    `is_first_day` String COMMENT '是否首日访问',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `sourcesite` String COMMENT '来源网站',
    `latest_referrer` String COMMENT '最近一次站外前向地址',
    `pv` UInt32 DEFAULT 0 COMMENT '浏览量',
    `visit_count` UInt32 DEFAULT 0 COMMENT '访问次数',
    `uv` UInt32 DEFAULT 0 COMMENT '访客数',
    `new_uv` UInt32 DEFAULT 0 COMMENT '新访客数',
    `ip_count` UInt32 DEFAULT 0 COMMENT '客户端Ip数',
    `visit_time` UInt64 DEFAULT 0 COMMENT '访问时长',
    `bounce_count` UInt32 DEFAULT 0 COMMENT '跳出次数',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = Distributed('bigdata', '${CLKLOG_LOG_DB}', 'sourcesite_detail_bydate_internal_local', toYYYYMMDD(`stat_date`))
COMMENT '来源网站详情表';


-- 操作系统详情表

---- 本地表

CREATE TABLE IF NOT EXISTS os_detail_bydate_local on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `lib` String COMMENT '终端平台',
    `project_name` String COMMENT '项目名',
    `is_first_day` String COMMENT '是否首日访问',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `os` String COMMENT '操作系统',
    `pv` UInt32 DEFAULT 0 COMMENT '浏览量',
    `visit_count` UInt32 DEFAULT 0 COMMENT '访问次数',
    `uv` UInt32 DEFAULT 0 COMMENT '访客数',
    `new_uv` UInt32 DEFAULT 0 COMMENT '新访客数',
    `ip_count` UInt32 DEFAULT 0 COMMENT '客户端Ip数',
    `visit_time` UInt64 DEFAULT 0 COMMENT '访问时长',
    `bounce_count` UInt32 DEFAULT 0 COMMENT '跳出次数',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/${CLKLOG_LOG_DB}/os_detail_bydate_local/{shard}/', '{replica}')
PARTITION BY stat_date
ORDER BY (lib, project_name,country,province,is_first_day,os)
SETTINGS index_granularity = 8192
COMMENT '操作系统详情表';

---- 分布式表

CREATE TABLE IF NOT EXISTS os_detail_bydate on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `lib` String COMMENT '终端平台',
    `project_name` String COMMENT '项目名',
    `is_first_day` String COMMENT '是否首日访问',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `os` String COMMENT '操作系统',
    `pv` UInt32 DEFAULT 0 COMMENT '浏览量',
    `visit_count` UInt32 DEFAULT 0 COMMENT '访问次数',
    `uv` UInt32 DEFAULT 0 COMMENT '访客数',
    `new_uv` UInt32 DEFAULT 0 COMMENT '新访客数',
    `ip_count` UInt32 DEFAULT 0 COMMENT '客户端Ip数',
    `visit_time` UInt64 DEFAULT 0 COMMENT '访问时长',
    `bounce_count` UInt32 DEFAULT 0 COMMENT '跳出次数',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = Distributed('bigdata', '${CLKLOG_LOG_DB}', 'os_detail_bydate_local', toYYYYMMDD(`stat_date`))
COMMENT '操作系统详情表';


-- 新老访客基本信息

---- 本地表

CREATE TABLE IF NOT EXISTS visitor_base_bydate_local on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `lib` String COMMENT '终端平台',
    `project_name` String COMMENT '项目名',
    `is_first_day` String COMMENT '是否首日访问',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `distinct_id` String COMMENT '访客ID',
    `update_time` DateTime COMMENT '统计更新日期'
)
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/${CLKLOG_LOG_DB}/visitor_base_bydate_local/{shard}/', '{replica}')
PARTITION BY stat_date
ORDER BY (lib, project_name,country,province,is_first_day,distinct_id)
SETTINGS index_granularity = 8192
COMMENT '新老访客基本信息';

---- 分布式表

CREATE TABLE IF NOT EXISTS visitor_base_bydate on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `lib` String COMMENT '终端平台',
    `project_name` String COMMENT '项目名',
    `is_first_day` String COMMENT '是否首日访问',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `distinct_id` String COMMENT '访客ID',
    `update_time` DateTime COMMENT '统计更新日期'
)
ENGINE = Distributed('bigdata', '${CLKLOG_LOG_DB}', 'visitor_base_bydate_local', toYYYYMMDD(`stat_date`))
COMMENT '新老访客基本信息';


-- 访客统计信息

---- 本地表

CREATE TABLE IF NOT EXISTS visitor_base_summary_bydate_local on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `lib` String COMMENT '终端平台',
    `project_name` String COMMENT '项目名',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `uv` UInt32 DEFAULT 0 COMMENT '访客数',
    `update_time` DateTime COMMENT '统计更新日期'
)
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/${CLKLOG_LOG_DB}/visitor_base_summary_bydate_local/{shard}/', '{replica}')
PARTITION BY stat_date
ORDER BY (lib, project_name,country,province)
SETTINGS index_granularity = 8192
COMMENT '访客统计信息';

---- 分布式表

CREATE TABLE IF NOT EXISTS visitor_base_summary_bydate on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `lib` String COMMENT '终端平台',
    `project_name` String COMMENT '项目名',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `uv` UInt32 DEFAULT 0 COMMENT '访客数',
    `update_time` DateTime COMMENT '统计更新日期'
)
ENGINE = Distributed('bigdata', '${CLKLOG_LOG_DB}', 'visitor_base_summary_bydate_local', toYYYYMMDD(`stat_date`))
COMMENT '访客统计信息';


-- 站内搜索词详情表

---- 本地表

CREATE TABLE IF NOT EXISTS internal_searchword_detail_bydate_local on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `lib` String COMMENT '终端平台',
    `project_name` String COMMENT '项目名',
    `is_first_day` String COMMENT '是否首日访问',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `searchword` String COMMENT '搜索词',
    `pv` UInt32 DEFAULT 0 COMMENT '浏览量',
    `visit_count` UInt32 DEFAULT 0 COMMENT '访问次数',
    `uv` UInt32 DEFAULT 0 COMMENT '访客数',
    `new_uv` UInt32 DEFAULT 0 COMMENT '新访客数',
    `ip_count` UInt32 DEFAULT 0 COMMENT '客户端Ip数',
    `visit_time` UInt64 DEFAULT 0 COMMENT '访问时长',
    `bounce_count` UInt32 DEFAULT 0 COMMENT '跳出次数',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/${CLKLOG_LOG_DB}/internal_searchword_detail_bydate_local/{shard}/', '{replica}')
PARTITION BY stat_date
ORDER BY (lib, project_name,country,province,is_first_day,searchword)
SETTINGS index_granularity = 8192
COMMENT '站内搜索词详情表';

---- 分布式表

CREATE TABLE IF NOT EXISTS internal_searchword_detail_bydate on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `lib` String COMMENT '终端平台',
    `project_name` String COMMENT '项目名',
    `is_first_day` String COMMENT '是否首日访问',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `searchword` String COMMENT '搜索词',
    `pv` UInt32 DEFAULT 0 COMMENT '浏览量',
    `visit_count` UInt32 DEFAULT 0 COMMENT '访问次数',
    `uv` UInt32 DEFAULT 0 COMMENT '访客数',
    `new_uv` UInt32 DEFAULT 0 COMMENT '新访客数',
    `ip_count` UInt32 DEFAULT 0 COMMENT '客户端Ip数',
    `visit_time` UInt64 DEFAULT 0 COMMENT '访问时长',
    `bounce_count` UInt32 DEFAULT 0 COMMENT '跳出次数',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = Distributed('bigdata', '${CLKLOG_LOG_DB}', 'internal_searchword_detail_bydate_local', toYYYYMMDD(`stat_date`))
COMMENT '站内搜索词详情表';


-- App崩溃详情表

---- 本地表

CREATE TABLE IF NOT EXISTS crashed_detail_bydate_local on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `lib` String COMMENT '终端平台',
    `project_name` String COMMENT '项目名',
    `app_version` String COMMENT 'app版本',
    `model` String COMMENT '品牌',
    `visit_count` UInt32 DEFAULT 0 COMMENT '访问次数',
    `crashed_count` UInt32 DEFAULT 0 COMMENT '崩溃次数',
    `uv` UInt32 DEFAULT 0 COMMENT '访问用户数',
    `crashed_uv` UInt32 DEFAULT 0 COMMENT '崩溃触发用户数',
    `ip_count` UInt32 DEFAULT 0 COMMENT '崩溃触发用户ip数',
    `update_time` DateTime COMMENT '更新时间'
)
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/${CLKLOG_LOG_DB}/crashed_detail_bydate_local/{shard}/', '{replica}')
PARTITION BY stat_date
ORDER BY (lib, project_name, app_version, model)
SETTINGS index_granularity = 8192
COMMENT 'App崩溃分析基本信息';

---- 分布式表

CREATE TABLE IF NOT EXISTS crashed_detail_bydate on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `lib` String COMMENT '终端平台',
    `project_name` String COMMENT '项目名',
    `app_version` String COMMENT 'app版本',
    `model` String COMMENT '品牌',
    `visit_count` UInt32 DEFAULT 0 COMMENT '访问次数',
    `crashed_count` UInt32 DEFAULT 0 COMMENT '崩溃次数',
    `uv` UInt32 DEFAULT 0 COMMENT '访问用户数',
    `crashed_uv` UInt32 DEFAULT 0 COMMENT '崩溃触发用户数',
    `ip_count` UInt32 DEFAULT 0 COMMENT '崩溃触发用户ip数',
    `update_time` DateTime COMMENT '更新时间'
)
ENGINE = Distributed('bigdata', '${CLKLOG_LOG_DB}', 'crashed_detail_bydate_local', toYYYYMMDD(`stat_date`))
COMMENT 'App崩溃分析基本信息';


-- 事件记录表

---- 本地表

CREATE TABLE IF NOT EXISTS log_event_local on cluster bigdata
(
    `log_id` String COMMENT '日志ID',
    `project_name` String COMMENT '项目名',
    `client_ip` String COMMENT '客户端IP',
    `user_id` String COMMENT '系统用户ID',
    `log_time` DateTime64(3) COMMENT '日志时间',
    `stat_date` Date COMMENT '统计日期',
    `event_name` String COMMENT '事件名',
    `event_session_id` String COMMENT '会话ID',
    `event_prop` String COMMENT '事件属性',
    `stat_week` String COMMENT '统计周',
    `stat_hour` String COMMENT '统计小时',
    `stat_month` String COMMENT '统计月'
)
ENGINE = ReplicatedMergeTree('/clickhouse/tables/${CLKLOG_LOG_DB}/log_event_local/{shard}/', '{replica}')
PARTITION BY toYYYYMM(stat_date)
ORDER BY (event_name, sipHash64(user_id))
SAMPLE BY sipHash64(user_id)
SETTINGS index_granularity = 8192
COMMENT '事件记录表';

---- 分布式表

CREATE TABLE IF NOT EXISTS log_event on cluster bigdata
(
    `log_id` String COMMENT '日志ID',
    `project_name` String COMMENT '项目名',
    `client_ip` String COMMENT '客户端IP',
    `user_id` String COMMENT '系统用户ID',
    `log_time` DateTime64(3) COMMENT '日志时间',
    `stat_date` Date COMMENT '统计日期',
    `event_name` String COMMENT '事件名',
    `event_session_id` String COMMENT '会话ID',
    `event_prop` String COMMENT '事件属性',
    `stat_week` String COMMENT '统计周',
    `stat_hour` String COMMENT '统计小时',
    `stat_month` String COMMENT '统计月'
)
ENGINE = Distributed('bigdata', '${CLKLOG_LOG_DB}', 'log_event_local', sipHash64(user_id))
COMMENT '事件记录表';


-- 系统用户表

---- 本地表

CREATE TABLE IF NOT EXISTS log_user_local on cluster bigdata
(
    `user_id` String COMMENT '系统用户ID',
    `project_name` String COMMENT '项目名',
    `login_id` String COMMENT '登录ID(业务系统)',
    `anonymous_id` String COMMENT '匿名ID',
    `user_prop` String COMMENT '用户属性',
    `status` Int32 COMMENT '用户状态',
    `create_time` DateTime64(3) COMMENT '创建时间',
    `update_time` DateTime64(3) COMMENT '更新时间',
    `flush_time` Int64 COMMENT '刷新时间戳'
)
ENGINE = ReplicatedMergeTree('/clickhouse/tables/${CLKLOG_LOG_DB}/log_user_local/{shard}/', '{replica}')
PARTITION BY toYYYYMMDD(create_time)
ORDER BY user_id
SETTINGS index_granularity = 8192
COMMENT '系统用户表';

---- 分布式表

CREATE TABLE IF NOT EXISTS log_user on cluster bigdata
(
    `user_id` String COMMENT '系统用户ID',
    `project_name` String COMMENT '项目名',
    `login_id` String COMMENT '登录ID(业务系统)',
    `anonymous_id` String COMMENT '匿名ID',
    `user_prop` String COMMENT '用户属性',
    `status` Int32 COMMENT '用户状态',
    `create_time` DateTime64(3) COMMENT '创建时间',
    `update_time` DateTime64(3) COMMENT '更新时间',
    `flush_time` Int64 COMMENT '刷新时间戳'
)
ENGINE = Distributed('bigdata', '${CLKLOG_LOG_DB}', 'log_user_local', sipHash64(user_id))
COMMENT '系统用户表';

-- 用户属性表

---- 本地表

CREATE TABLE IF NOT EXISTS log_user_property_local on cluster bigdata
(
    `id` String COMMENT '主键',
    `project_name` String COMMENT '项目名',
    `property_id` String COMMENT '属性ID',
    `property_name` String COMMENT '属性名',
    `property_display_name` String COMMENT '属性显示名',
    `property_type` String COMMENT '属性类型',
    `property_data_type` String COMMENT '属性数据类型',
    `property_precisions` Nullable(Int8) COMMENT '属性数据精度',
    `property_tag` Nullable(String) COMMENT '属性标签',
    `property_group_name` Nullable(String) COMMENT '属性分组',
    `property_status` String COMMENT '属性状态',
    `property_order_num` Nullable(Int8) COMMENT '属性排序号',
    `remark` Nullable(String) COMMENT '属性备注',
    `update_time` Nullable(DateTime64(3)) COMMENT '更新时间',
    `display` Nullable(Bool) DEFAULT true COMMENT '属性是否显示'
)
ENGINE = ReplicatedMergeTree('/clickhouse/tables/${CLKLOG_LOG_DB}/log_user_property_local/{shard}/', '{replica}')
PARTITION BY project_name
ORDER BY property_id
SETTINGS index_granularity = 8192
COMMENT '用户属性表';

---- 分布式表

CREATE TABLE IF NOT EXISTS log_user_property on cluster bigdata
(
    `id` String COMMENT '主键',
    `project_name` String COMMENT '项目名',
    `property_id` String COMMENT '属性ID',
    `property_name` String COMMENT '属性名',
    `property_display_name` String COMMENT '属性显示名',
    `property_type` String COMMENT '属性类型',
    `property_data_type` String COMMENT '属性数据类型',
     `property_precisions` Nullable(Int8) COMMENT '属性数据精度',
    `property_tag` Nullable(String) COMMENT '属性标签',
    `property_group_name` Nullable(String) COMMENT '属性分组',
    `property_status` String COMMENT '属性状态',
    `property_order_num` Nullable(Int8) COMMENT '属性排序号',
    `remark` Nullable(String) COMMENT '属性备注',
    `update_time` Nullable(DateTime64(3)) COMMENT '更新时间',
    `display` Nullable(Bool) DEFAULT true COMMENT '属性是否显示'
)
ENGINE = Distributed('bigdata', '${CLKLOG_LOG_DB}', 'log_user_property_local', rand())
COMMENT '用户属性表';


-- 事件属性表

---- 本地表

CREATE TABLE IF NOT EXISTS log_event_property_local on cluster bigdata
(
    `id` String COMMENT '属性ID',
    `project_name` String COMMENT '项目名',
    `event_id` String COMMENT '事件ID',
    `event_channel` Nullable(String) COMMENT '事件平台',
    `event_display_name` String COMMENT '事件显示名',
    `event_name` String COMMENT '事件名',
    `event_status` String COMMENT '事件状态',
    `event_tag` Nullable(String) COMMENT '事件标签',
    `event_trigger_opportunity` Nullable(String) COMMENT '事件触发时机',
    `event_group_name` Nullable(String) COMMENT '事件分组',
    `event_order_num` Nullable(Int8) COMMENT '事件排序号',
    `property_id` String COMMENT '属性ID',
    `property_name` String COMMENT '属性名',
    `property_display_name` String COMMENT '属性显示名',
    `property_type` String COMMENT '属性类型',
    `property_data_type` String COMMENT '属性数据类型',
    `property_precisions` Nullable(Int8) COMMENT '属性数据精度',
    `property_tag` Nullable(String) COMMENT '属性标签',
    `property_group_name` Nullable(String) COMMENT '属性分组',
    `property_status` String COMMENT '属性状态',
    `property_order_num` Nullable(Int8) COMMENT '属性排序号',
    `remark` Nullable(String) COMMENT '属性备注',
    `update_time` Nullable(DateTime64(3)) COMMENT '更新时间',
    `display` Nullable(Bool) DEFAULT true COMMENT '属性是否显示'
)
ENGINE = ReplicatedMergeTree('/clickhouse/tables/${CLKLOG_LOG_DB}/log_event_property_local/{shard}/', '{replica}')
PARTITION BY project_name
ORDER BY (event_id, property_id)
SETTINGS index_granularity = 8192
COMMENT '事件属性表';

---- 分布式表

CREATE TABLE IF NOT EXISTS log_event_property on cluster bigdata
(
    `id` String COMMENT '属性ID',
    `project_name` String COMMENT '项目名',
    `event_id` String COMMENT '事件ID',
    `event_channel` Nullable(String) COMMENT '事件平台',
    `event_display_name` String COMMENT '事件显示名',
    `event_name` String COMMENT '事件名',
    `event_status` String COMMENT '事件状态',
    `event_tag` Nullable(String) COMMENT '事件标签',
    `event_trigger_opportunity` Nullable(String) COMMENT '事件触发时机',
    `event_group_name` Nullable(String) COMMENT '事件分组',
    `event_order_num` Nullable(Int8) COMMENT '事件排序号',
    `property_id` String COMMENT '属性ID',
    `property_name` String COMMENT '属性名',
    `property_display_name` String COMMENT '属性显示名',
    `property_type` String COMMENT '属性类型',
    `property_data_type` String COMMENT '属性数据类型',
    `property_precisions` Nullable(Int8) COMMENT '属性数据精度',
    `property_tag` Nullable(String) COMMENT '属性标签',
    `property_group_name` Nullable(String) COMMENT '属性分组',
    `property_status` String COMMENT '属性状态',
    `property_order_num` Nullable(Int8) COMMENT '属性排序号',
    `remark` Nullable(String) COMMENT '属性备注',
    `update_time` Nullable(DateTime64(3)) COMMENT '更新时间',
    `display` Nullable(Bool) DEFAULT true COMMENT '属性是否显示'
)
ENGINE = Distributed('bigdata', '${CLKLOG_LOG_DB}', 'log_event_property_local', rand())
COMMENT '事件属性表';




-- 会话表

---- 本地表

CREATE TABLE IF NOT EXISTS session_detail_bydate_local on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `event_session_id` String COMMENT '会话ID',
    `stat_dates` Array(Date) COMMENT '会话日期',
    `min_time` DateTime64(3) COMMENT '首次访问时间',
    `max_time` DateTime64(3) COMMENT '最近访问时间',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/${CLKLOG_LOG_DB}/session_detail_bydate_local/{shard}/', '{replica}')
PARTITION BY stat_date
ORDER BY (event_session_id)
SETTINGS index_granularity = 8192
COMMENT '会话表';

---- 分布式表

CREATE TABLE IF NOT EXISTS session_detail_bydate on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `event_session_id` String COMMENT '会话ID',
    `stat_dates` Array(Date) COMMENT '会话日期',
    `min_time` DateTime64(3) COMMENT '首次访问时间',
    `max_time` DateTime64(3) COMMENT '最近访问时间',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = Distributed('bigdata', '${CLKLOG_LOG_DB}', 'session_detail_bydate_local', toYYYYMMDD(`stat_date`))
COMMENT '会话表';

-- 页面会话表

---- 本地表

CREATE TABLE IF NOT EXISTS visituri_session_bydate_local on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `event_session_id` String COMMENT '会话ID',
    `lib` String COMMENT '终端平台',
    `project_name` String COMMENT '项目名',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `is_first_day` String COMMENT '是否首日访问',
    `url` String COMMENT '受访页面',
    `url_path` String COMMENT '受访页面路径',
    `title` String COMMENT '受访页面标题',
    `stat_dates` Array(Date) COMMENT '会话日期',
    `pv` UInt32 DEFAULT 0 COMMENT '浏览量',
    `visit_time` Float32 DEFAULT 0 COMMENT '访问时长',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/${CLKLOG_LOG_DB}/visituri_session_bydate_local/{shard}/', '{replica}')
PARTITION BY stat_date
ORDER BY (event_session_id, lib, project_name, country, province, is_first_day, url, url_path, title)
SETTINGS index_granularity = 8192
COMMENT '页面会话表';

---- 分布式表

CREATE TABLE IF NOT EXISTS visituri_session_bydate on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `event_session_id` String COMMENT '会话ID',
    `lib` String COMMENT '终端平台',
    `project_name` String COMMENT '项目名',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `is_first_day` String COMMENT '是否首日访问',
    `url` String COMMENT '受访页面',
    `url_path` String COMMENT '受访页面路径',
    `title` String COMMENT '受访页面标题',
    `stat_dates` Array(Date) COMMENT '会话日期',
    `pv` UInt32 DEFAULT 0 COMMENT '浏览量',
    `visit_time` Float32 DEFAULT 0 COMMENT '访问时长',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = Distributed('bigdata', '${CLKLOG_LOG_DB}', 'visituri_session_bydate_local', toYYYYMMDD(`stat_date`))
COMMENT '页面会话表';

-- 渠道累计访问统计表

---- 本地表

CREATE TABLE IF NOT EXISTS channel_overview_local on cluster bigdata
(
    `project_name` String COMMENT '项目名',
    `time_type` String COMMENT '统计时间维度类型',
    `time_scope` String COMMENT '统计时间范围',
    `lib` String COMMENT '终端平台',
    `pv` UInt64 DEFAULT 0 COMMENT '浏览量',
    `ip_count` UInt64 DEFAULT 0 COMMENT 'IP数',
    `visit_count` UInt64 DEFAULT 0 COMMENT '访问次数',
    `uv` UInt64 DEFAULT 0 COMMENT '访客数',
    `new_uv` UInt64 DEFAULT 0 COMMENT '新访客数',
    `visit_time` UInt64 DEFAULT 0 COMMENT '访问时长',
    `bounce_count` UInt64 DEFAULT 0 COMMENT '跳出次数',
    `uv_count` UInt64 DEFAULT 0 COMMENT '用户数',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/${CLKLOG_LOG_DB}/channel_overview_local/{shard}/', '{replica}')
PARTITION BY project_name
ORDER BY (lib, time_type, time_scope)
SETTINGS index_granularity = 8192
COMMENT '渠道累计访问统计表';

---- 分布式表

CREATE TABLE IF NOT EXISTS channel_overview on cluster bigdata
(
    `project_name` String COMMENT '项目名',
    `time_type` String COMMENT '统计时间维度类型',
    `time_scope` String COMMENT '统计时间范围',
    `lib` String COMMENT '终端平台',
    `pv` UInt64 DEFAULT 0 COMMENT '浏览量',
    `ip_count` UInt64 DEFAULT 0 COMMENT 'IP数',
    `visit_count` UInt64 DEFAULT 0 COMMENT '访问次数',
    `uv` UInt64 DEFAULT 0 COMMENT '访客数',
    `new_uv` UInt64 DEFAULT 0 COMMENT '新访客数',
    `visit_time` UInt64 DEFAULT 0 COMMENT '访问时长',
    `bounce_count` UInt64 DEFAULT 0 COMMENT '跳出次数',
    `uv_count` UInt64 DEFAULT 0 COMMENT '用户数',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = Distributed('bigdata', '${CLKLOG_LOG_DB}', 'channel_overview_local', cityHash64())
COMMENT '渠道累计访问统计表';


-- 用户留存趋势表

---- 本地表

CREATE TABLE IF NOT EXISTS visitor_trend_local on cluster bigdata
(
    `time_type` String COMMENT '统计时间维度类型',
    `type` String COMMENT '留存类型',
    `project_name` String COMMENT '项目名',
    `time_scope` String COMMENT '统计时间范围',
    `lib` String COMMENT '终端平台',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `count1` UInt64 DEFAULT 0 COMMENT '计数1',
    `count2` UInt64 DEFAULT 0 COMMENT '计数2',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/${CLKLOG_LOG_DB}/visitor_trend_local/{shard}/', '{replica}')
PARTITION BY project_name
ORDER BY (lib, country, province, time_type, type, time_scope)
SETTINGS index_granularity = 8192
COMMENT '用户留存趋势表';

---- 分布式表

CREATE TABLE IF NOT EXISTS visitor_trend on cluster bigdata
(
    `time_type` String COMMENT '统计时间维度类型',
    `type` String COMMENT '留存类型',
    `project_name` String COMMENT '项目名',
    `time_scope` String COMMENT '统计时间范围',
    `lib` String COMMENT '终端平台',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `count1` UInt64 DEFAULT 0 COMMENT '计数1',
    `count2` UInt64 DEFAULT 0 COMMENT '计数2',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = Distributed('bigdata', '${CLKLOG_LOG_DB}', 'visitor_trend_local', cityHash64())
COMMENT '用户留存趋势表';

-- 事件属性表(映射mysql的tbl_event_property表)
-- 注意根据Mysql实际情况，修改ENGINE里的mysql的地址、数据库名、用户、密码

CREATE TABLE IF NOT EXISTS mysql_tbl_event_property on cluster bigdata
(
    `property_id` String COMMENT '属性id',
    `meta_event_id` String COMMENT '事件id',
    `create_time` Nullable(DateTime64(3, 'Asia/Shanghai')) COMMENT '创建时间',
    `creator` String COMMENT '创建者',
    `update_time` Nullable(DateTime64(3, 'Asia/Shanghai')) COMMENT '更新时间',
    `updater` String COMMENT '更新者',
    `id` String,
    `order_num` Nullable(Int32) COMMENT '属性排序号'
)
ENGINE = MySQL('${MYSQL_HOST}', '${MYSQL_DB}', 'tbl_event_property', '${MYSQL_USERNAME}', '${MYSQL_PASSWORD}')
COMMENT '事件属性表(映射mysql的tbl_event_property表)';

-- 元事件表(映射mysql的tbl_meta_event表)
-- 注意根据Mysql实际情况，修改ENGINE里的mysql的地址、数据库名、用户、密码

CREATE TABLE IF NOT EXISTS mysql_tbl_meta_event on cluster bigdata
(
    `meta_event_id` String COMMENT '元事件id',
    `channel` String COMMENT '渠道',
    `create_time` Nullable(DateTime64(3, 'Asia/Shanghai')) COMMENT '创建时间',
    `creator` String COMMENT '创建者',
    `display_name` String COMMENT '显示名称',
    `name` String COMMENT '名称',
    `project_name` String COMMENT '项目编码',
    `remark` String COMMENT '备注',
    `snapshots` String COMMENT '快照',
    `tag` String COMMENT '标签',
    `trigger_opportunity` String COMMENT '触发时机',
    `update_time` Nullable(DateTime64(3, 'Asia/Shanghai')) COMMENT '更新时间',
    `updater` String COMMENT '更新者',
    `group_name` String COMMENT '分组',
    `is_accept` String COMMENT '是否接受',
    `order_num` Nullable(Int32) COMMENT '排序',
    `is_preset` String COMMENT '是否预置',
    `display` String COMMENT '是否显示'
)
ENGINE = MySQL('${MYSQL_HOST}', '${MYSQL_DB}', 'tbl_meta_event', '${MYSQL_USERNAME}', '${MYSQL_PASSWORD}')
COMMENT '元事件表(映射mysql的tbl_meta_event表)';

-- 基本属性表(映射mysql的tbl_normal_property表)
-- 注意根据Mysql实际情况，修改ENGINE里的mysql的地址、数据库名、用户、密码

CREATE TABLE IF NOT EXISTS mysql_tbl_normal_property on cluster bigdata
(
    `normal_property_id` String COMMENT '属性id',
    `create_time` Nullable(DateTime64(3, 'Asia/Shanghai')) COMMENT '创建时间',
    `creator` String COMMENT '创建者',
    `data_type` String COMMENT '数据类型',
    `display_name` String COMMENT '属性显示名称',
    `group_name` String COMMENT '分组',
    `is_preset` String COMMENT '是否预置',
    `name` String COMMENT '属性名称',
    `order_num` Nullable(Int32) COMMENT '排序',
    `precisions` Int32 COMMENT '精度',
    `project_name` String COMMENT '项目编码',
    `remark` String COMMENT '备注',
    `tag` String COMMENT '标签',
    `type` String COMMENT '属性类型',
    `unit` String COMMENT '单位',
    `update_time` Nullable(DateTime64(3, 'Asia/Shanghai')) COMMENT '更新时间',
    `updater` String COMMENT '更新者',
    `display` String COMMENT '是否显示',
    `is_common` String COMMENT '是否通用属性'
)
ENGINE = MySQL('${MYSQL_HOST}', '${MYSQL_DB}', 'tbl_normal_property', '${MYSQL_USERNAME}', '${MYSQL_PASSWORD}')
COMMENT '基本属性表(映射mysql的tbl_normal_property表)';

-- 事件属性视图

CREATE VIEW IF NOT EXISTS v_log_event_property on cluster bigdata
(
    `project_name` String COMMENT '项目名',
    `event_id` String COMMENT '事件ID',
    `event_channel` String COMMENT '事件埋点平台',
    `event_display_name` String COMMENT '事件显示名',
    `event_name` String COMMENT '事件名',
    `event_tag` String COMMENT '事件标签',
    `event_trigger_opportunity` String COMMENT '事件触发时机',
    `event_group_name` String COMMENT '事件分组',
    `event_order_num` Nullable(Int32) COMMENT '事件排序号',
    `property_id` String COMMENT '属性ID',
    `property_name` String COMMENT '属性名',
    `property_display_name` String COMMENT '属性显示名',
    `property_type` String COMMENT '属性类型',
    `property_data_type` String COMMENT '属性数据类型',
    `property_precisions` Int32 COMMENT '属性数据精度',
    `property_tag` String COMMENT '属性标签',
    `property_group_name` String COMMENT '属性分组',
    `property_order_num` Nullable(Int32) COMMENT '属性排序号',
    `remark` String COMMENT '备注',
    `update_time` Nullable(DateTime64(3, 'Asia/Shanghai')) COMMENT '更新时间',
    `display` UInt8 COMMENT '是否显示'
) AS
SELECT
    e.project_name AS project_name,
    e.meta_event_id AS event_id,
    e.channel AS event_channel,
    e.display_name AS event_display_name,
    e.name AS event_name,
    e.tag AS event_tag,
    e.trigger_opportunity AS event_trigger_opportunity,
    e.group_name AS event_group_name,
    e.order_num AS event_order_num,
    ep.property_id AS property_id,
    p.name AS property_name,
    p.display_name AS property_display_name,
    p.type AS property_type,
    p.data_type AS property_data_type,
    p.precisions AS property_precisions,
    p.tag AS property_tag,
    p.group_name AS property_group_name,
    ep.order_num AS property_order_num,
    p.remark AS remark,
    p.update_time AS update_time,
    reinterpretAsUInt8(p.display) AS display
FROM mysql_tbl_meta_event AS e
LEFT JOIN mysql_tbl_event_property AS ep ON e.meta_event_id = ep.meta_event_id
LEFT JOIN mysql_tbl_normal_property AS p ON ep.property_id = p.normal_property_id;

-- 用户属性视图

CREATE VIEW IF NOT EXISTS v_log_user_property on cluster bigdata
(
    `property_id` String COMMENT '属性ID',
    `project_name` String COMMENT '项目名',
    `property_name` String COMMENT '属性名',
    `property_display_name` String COMMENT '属性显示名',
    `property_data_type` String COMMENT '属性数据类型',
    `property_group_name` String COMMENT '属性分组',
    `property_order_num` Nullable(Int32) COMMENT '属性排序号',
    `property_precisions` Int32 COMMENT '属性数据精度',
    `property_tag` String COMMENT '属性标签',
    `display` UInt8  COMMENT '属性是否显示',
    `update_time` Nullable(DateTime64(3, 'Asia/Shanghai'))  COMMENT '更新时间'
) AS
SELECT
    x.normal_property_id AS property_id,
    x.project_name,
    x.name AS property_name,
    x.display_name AS property_display_name,
    x.data_type AS property_data_type,
    x.group_name AS property_group_name,
    x.order_num AS property_order_num,
    x.precisions AS property_precisions,
    x.tag AS property_tag,
    reinterpretAsUInt8(x.display) AS display,
    x.update_time
FROM mysql_tbl_normal_property AS x
WHERE x.type = '用户';

-- 用户会话统计表

---- 本地表

CREATE TABLE IF NOT EXISTS user_detail_bysession_local on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `project_name` String COMMENT '项目名',
    `user_id` String COMMENT '用户ID',
    `event_session_id` String COMMENT '会话ID',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `client_ip` String COMMENT '客户端IP',
    `sourcesite` String COMMENT '来源网站',
    `searchword` String COMMENT '搜索词',
    `first_time` DateTime64(3) COMMENT '首次访问时间',
    `latest_time` DateTime64(3) COMMENT '最近访问时间',
    `visit_time` UInt64 DEFAULT 0 COMMENT '访问时长',
    `pv` UInt32 DEFAULT 0 COMMENT '浏览量',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/${CLKLOG_LOG_DB}/user_detail_bysession_local/{shard}/', '{replica}')
PARTITION BY stat_date
ORDER BY (project_name, user_id, event_session_id)
SETTINGS index_granularity = 8192
COMMENT '用户会话统计表';

---- 分布式表

CREATE TABLE IF NOT EXISTS user_detail_bysession on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `project_name` String COMMENT '项目名',
    `user_id` String COMMENT '用户ID',
    `event_session_id` String COMMENT '会话ID',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `client_ip` String COMMENT '客户端IP',
    `sourcesite` String COMMENT '来源网站',
    `searchword` String COMMENT '搜索词',
    `first_time` DateTime64(3) COMMENT '首次访问时间',
    `latest_time` DateTime64(3) COMMENT '最近访问时间',
    `visit_time` UInt64 DEFAULT 0 COMMENT '访问时长',
    `pv` UInt32 DEFAULT 0 COMMENT '浏览量',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = Distributed('bigdata', '${CLKLOG_LOG_DB}', 'user_detail_bysession_local', toYYYYMMDD(`stat_date`))
COMMENT '用户会话统计表';

-- 用户详情统计表

---- 本地表

CREATE TABLE IF NOT EXISTS user_detail_byinfo_local on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `project_name` String COMMENT '项目名',
    `user_id` String COMMENT '用户ID',
    `distinct_ids` String COMMENT '匿名IDs',
    `lib` String COMMENT '终端平台',
    `is_first_day` String COMMENT '访客类型',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `city` String COMMENT '城市',
    `client_ip` String COMMENT '客户端IP',
    `manufacturer` String COMMENT '设备制造商',
    `latest_time` DateTime64(3) COMMENT '最近访问时间',
    `first_time` DateTime64(3) COMMENT '首次访问时间',
    `visit_time` UInt64 DEFAULT 0 COMMENT '访问时长',
    `visit_count` UInt32 DEFAULT 0 COMMENT '访问次数',
    `pv` UInt32 DEFAULT 0 COMMENT '浏览量',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/${CLKLOG_LOG_DB}/user_detail_byinfo_local/{shard}/', '{replica}')
PARTITION BY stat_date
ORDER BY (project_name, user_id)
SETTINGS index_granularity = 8192
COMMENT '访客详细信息统计表';

---- 分布式表

CREATE TABLE IF NOT EXISTS user_detail_byinfo on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `project_name` String COMMENT '项目名',
    `user_id` String COMMENT '用户ID',
    `distinct_ids` String COMMENT '匿名IDs',
    `lib` String COMMENT '终端平台',
    `is_first_day` String COMMENT '访客类型',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `city` String COMMENT '城市',
    `client_ip` String COMMENT '客户端IP',
    `manufacturer` String COMMENT '设备制造商',
    `latest_time` DateTime64(3) COMMENT '最近访问时间',
    `first_time` DateTime64(3) COMMENT '首次访问时间',
    `visit_time` UInt64 DEFAULT 0 COMMENT '访问时长',
    `visit_count` UInt32 DEFAULT 0 COMMENT '访问次数',
    `pv` UInt32 DEFAULT 0 COMMENT '浏览量',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = Distributed('bigdata', '${CLKLOG_LOG_DB}', 'user_detail_byinfo_local', toYYYYMMDD(`stat_date`))
COMMENT '访客详细信息统计表';
