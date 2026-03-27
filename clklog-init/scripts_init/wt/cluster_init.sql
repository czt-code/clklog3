
-- 创建数据库

CREATE DATABASE IF NOT EXISTS ${CLKLOG_LOG_DB} on cluster bigdata;

-- 切换数据库

use ${CLKLOG_LOG_DB};

-- 埋点日志表

---- 本地表

CREATE TABLE IF NOT EXISTS log_analysis_local on cluster bigdata
(
    `project_name` String COMMENT '项目名',
    `client_ip` String COMMENT '客户端IP',
    `distinct_id` String COMMENT '访客ID',
    `log_time` DateTime64(3) COMMENT '日志时间',
    `stat_date` Date COMMENT '统计日期',
    `stat_hour` String COMMENT '统计时段',
    `flush_time` String COMMENT '采集刷新时间',
    `event` String COMMENT '事件',
    `lib` String COMMENT 'SDK 类型',
    `url` String COMMENT '页面地址',
    `url_path` String COMMENT '页面路径',
    `title` String COMMENT '页面标题',
    `latest_referrer` String COMMENT '最近一次站外前向地址',
    `latest_search_keyword` String COMMENT '最近一次站外搜索引擎关键词',
    `is_first_day` String COMMENT '是否首日访问',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `city` String COMMENT '城市',
    `app_version` String COMMENT '应用版本',
    `app_crashed_reason` String COMMENT 'App崩溃原因',
    `brand` String COMMENT '设备品牌',
    `browser` String COMMENT '浏览器',
    `latest_referrer_host` String COMMENT '最近一次站外域名',
    `manufacturer` String COMMENT '设备制造商',
    `model` String COMMENT '设备型号',
    `os` String COMMENT '操作系统',
    `os_version` String COMMENT '操作系统版本',
    `event_duration` Float64 DEFAULT 0 COMMENT '事件时长',
    `event_session_id` String COMMENT '会话ID',
    `raw_url` String COMMENT '原url',
    `internal_search_keyword` String COMMENT '站内搜索词',
    `log_id` String COMMENT '日志ID',
    `user_id` String COMMENT '系统用户ID',
    `create_time` DateTime64(3) COMMENT '记录创建时间',
    `is_first_day_frontend` Nullable(String) COMMENT '前端的是否首日访问'
    )
ENGINE = ReplicatedMergeTree('/clickhouse/tables/{database}/{table}/{shard}/', '{replica}')
PARTITION BY (stat_date)
ORDER BY (project_name, lib, event, user_id)
SETTINGS index_granularity = 8192
COMMENT '埋点日志表';

---- 分布式表

CREATE TABLE IF NOT EXISTS log_analysis on cluster bigdata
(
    `project_name` String COMMENT '项目名',
    `client_ip` String COMMENT '客户端IP',
    `distinct_id` String COMMENT '访客ID',
    `log_time` DateTime64(3) COMMENT '日志时间',
    `stat_date` Date COMMENT '统计日期',
    `stat_hour` String COMMENT '统计时段',
    `flush_time` String COMMENT '采集刷新时间',
    `event` String COMMENT '事件',
    `lib` String COMMENT 'SDK 类型',
    `url` String COMMENT '页面地址',
    `url_path` String COMMENT '页面路径',
    `title` String COMMENT '页面标题',
    `latest_referrer` String COMMENT '最近一次站外前向地址',
    `latest_search_keyword` String COMMENT '最近一次站外搜索引擎关键词',
    `is_first_day` String COMMENT '是否首日访问',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `city` String COMMENT '城市',
    `app_version` String COMMENT '应用版本',
    `app_crashed_reason` String COMMENT 'App崩溃原因',
    `brand` String COMMENT '设备品牌',
    `browser` String COMMENT '浏览器',
    `latest_referrer_host` String COMMENT '最近一次站外域名',
    `manufacturer` String COMMENT '设备制造商',
    `model` String COMMENT '设备型号',
    `os` String COMMENT '操作系统',
    `os_version` String COMMENT '操作系统版本',
    `event_duration` Float64 DEFAULT 0 COMMENT '事件时长',
    `event_session_id` String COMMENT '会话ID',
    `raw_url` String COMMENT '原url',
    `internal_search_keyword` String COMMENT '站内搜索词',
    `log_id` String COMMENT '日志ID',
    `user_id` String COMMENT '系统用户ID',
    `create_time` DateTime64(3) COMMENT '记录创建时间',
    `is_first_day_frontend` Nullable(String) COMMENT '前端的是否首日访问'
    )
ENGINE = Distributed('bigdata', '${CLKLOG_LOG_DB}', 'log_analysis_local', rand())
COMMENT '埋点日志表';

-- 事件记录表

---- 本地表

CREATE TABLE IF NOT EXISTS log_event_clklogapp_local on cluster bigdata
(
    `log_id` String COMMENT '日志ID',
    `project_name` String COMMENT '项目名',
    `client_ip` String COMMENT '客户端IP',
    `user_id` String COMMENT '系统用户ID',
    `log_time` DateTime64(3) COMMENT '日志时间',
    `stat_date` Date COMMENT '统计日期',
    `event_name` String COMMENT '事件名',
    `event_session_id` String COMMENT '会话ID',
    `stat_week` String COMMENT '统计周',
    `stat_hour` String COMMENT '统计小时',
    `stat_month` String COMMENT '统计月',
    `create_time` DateTime64(3) COMMENT '创建时间',
    `flush_time` Int64 COMMENT '刷新时间戳'
)
ENGINE = ReplicatedMergeTree('/clickhouse/tables/{database}/{table}/{shard}/', '{replica}')
PARTITION BY toYYYYMM(stat_date)
ORDER BY (event_name, sipHash64(user_id))
SAMPLE BY sipHash64(user_id)
SETTINGS index_granularity = 8192
COMMENT '项目（clklogapp）事件记录表';

---- 分布式表

CREATE TABLE IF NOT EXISTS log_event_clklogapp on cluster bigdata
(
    `log_id` String COMMENT '日志ID',
    `project_name` String COMMENT '项目名',
    `client_ip` String COMMENT '客户端IP',
    `user_id` String COMMENT '系统用户ID',
    `log_time` DateTime64(3) COMMENT '日志时间',
    `stat_date` Date COMMENT '统计日期',
    `event_name` String COMMENT '事件名',
    `event_session_id` String COMMENT '会话ID',
    `stat_week` String COMMENT '统计周',
    `stat_hour` String COMMENT '统计小时',
    `stat_month` String COMMENT '统计月',
    `create_time` DateTime64(3) COMMENT '创建时间',
    `flush_time` Int64 COMMENT '刷新时间戳'
)
ENGINE = Distributed('bigdata', '${CLKLOG_LOG_DB}', 'log_event_clklogapp_local', sipHash64(user_id))
COMMENT '项目（clklogapp）事件记录表';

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
    `update_time` Nullable(DateTime64(3, 'Asia/Shanghai')) COMMENT '更新时间'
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

-- 系统用户表

---- 本地表

CREATE TABLE IF NOT EXISTS log_user_clklogapp_local on cluster bigdata
(
    `user_id` String COMMENT '系统用户ID',
    `project_name` String COMMENT '项目名',
    `login_id` String COMMENT '登录ID(业务系统)',
    `anonymous_id` String COMMENT '匿名ID',
    `is_first_day` Boolean COMMENT '新老用户',
    `user_prop` String COMMENT '用户属性',
    `create_time` DateTime64(3) COMMENT '创建时间',
    `update_time` DateTime64(3) COMMENT '更新时间',
    `flush_time` Int64 COMMENT '刷新时间戳'
    )
    ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/{database}/{table}/{shard}/', '{replica}')
    PARTITION BY toYYYYMM(create_time)
    ORDER BY (user_id)
    SETTINGS index_granularity = 8192
	COMMENT '项目（clklogapp）用户表';

---- 分布式表

CREATE TABLE IF NOT EXISTS log_user_clklogapp on cluster bigdata
(
    `user_id` String COMMENT '系统用户ID',
    `project_name` String COMMENT '项目名',
    `login_id` String COMMENT '登录ID(业务系统)',
    `anonymous_id` String COMMENT '匿名ID',
    `is_first_day` Boolean COMMENT '新老用户',
    `user_prop` String COMMENT '用户属性',
    `create_time` DateTime64(3) COMMENT '创建时间',
    `update_time` DateTime64(3) COMMENT '更新时间',
    `flush_time` Int64 COMMENT '刷新时间戳'
    )
    ENGINE = Distributed('bigdata', '${CLKLOG_LOG_DB}', 'log_user_clklogapp_local', sipHash64(user_id))
	COMMENT '项目（clklogapp）用户表';

-- 匿名用户表

---- 本地表

CREATE TABLE IF NOT EXISTS log_user_ano_clklogapp_local on cluster bigdata
(
    `user_id` String COMMENT '系统用户ID',
    `project_name` String COMMENT '项目名',
    `login_id` String COMMENT '登录ID(业务系统)',
    `anonymous_id` String COMMENT '匿名ID',
    `is_first_day` Boolean COMMENT '新老用户',
    `user_prop` String COMMENT '用户属性',
    `create_time` DateTime64(3) COMMENT '创建时间',
    `update_time` DateTime64(3) COMMENT '更新时间',
    `flush_time` Int64 COMMENT '刷新时间戳'
    )
    ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/{database}/{table}/{shard}/', '{replica}')
    PARTITION BY toYYYYMM(create_time)
    ORDER BY (anonymous_id)
    SETTINGS index_granularity = 8192
    COMMENT '项目（clklogapp）匿名用户表';

---- 分布式表

CREATE TABLE IF NOT EXISTS log_user_ano_clklogapp on cluster bigdata
(
    `user_id` String COMMENT '系统用户ID',
    `project_name` String COMMENT '项目名',
    `login_id` String COMMENT '登录ID(业务系统)',
    `anonymous_id` String COMMENT '匿名ID',
    `is_first_day` Boolean COMMENT '新老用户',
    `user_prop` String COMMENT '用户属性',
    `create_time` DateTime64(3) COMMENT '创建时间',
    `update_time` DateTime64(3) COMMENT '更新时间',
    `flush_time` Int64 COMMENT '刷新时间戳'
    )
    ENGINE = Distributed('bigdata', '${CLKLOG_LOG_DB}', 'log_user_ano_clklogapp_local', sipHash64(anonymous_id))
    COMMENT '项目（clklogapp）匿名用户表';

-- 登录用户表

---- 本地表

CREATE TABLE IF NOT EXISTS log_user_login_clklogapp_local on cluster bigdata
(
    `user_id` String COMMENT '系统用户ID',
    `project_name` String COMMENT '项目名',
    `login_id` String COMMENT '登录ID(业务系统)',
    `anonymous_id` String COMMENT '匿名ID',
    `is_first_day` Boolean COMMENT '新老用户',
    `user_prop` String COMMENT '用户属性',
    `create_time` DateTime64(3) COMMENT '创建时间',
    `update_time` DateTime64(3) COMMENT '更新时间',
    `flush_time` Int64 COMMENT '刷新时间戳'
    )
    ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/{database}/{table}/{shard}/', '{replica}')
    PARTITION BY toYYYYMM(create_time)
    ORDER BY (login_id)
    SETTINGS index_granularity = 8192
    COMMENT '项目（clklogapp）登录用户表';

---- 分布式表

CREATE TABLE IF NOT EXISTS log_user_login_clklogapp on cluster bigdata
(
    `user_id` String COMMENT '系统用户ID',
    `project_name` String COMMENT '项目名',
    `login_id` String COMMENT '登录ID(业务系统)',
    `anonymous_id` String COMMENT '匿名ID',
    `is_first_day` Boolean COMMENT '新老用户',
    `user_prop` String COMMENT '用户属性',
    `create_time` DateTime64(3) COMMENT '创建时间',
    `update_time` DateTime64(3) COMMENT '更新时间',
    `flush_time` Int64 COMMENT '刷新时间戳'
    )
    ENGINE = Distributed('bigdata', '${CLKLOG_LOG_DB}', 'log_user_login_clklogapp_local', sipHash64(login_id))
    COMMENT '项目（clklogapp）登录用户表';
