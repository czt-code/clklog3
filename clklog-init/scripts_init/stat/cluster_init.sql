
-- 创建数据库

CREATE DATABASE IF NOT EXISTS ${CLKLOG_LOG_DB} on cluster bigdata;

-- 切换数据库

use ${CLKLOG_LOG_DB};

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
    `uv` UInt32 DEFAULT 0 COMMENT '用户数',
    `new_uv` UInt32 DEFAULT 0 COMMENT '新用户数',
    `ip_count` UInt32 DEFAULT 0 COMMENT '客户端Ip数',
    `visit_time` UInt64 DEFAULT 0 COMMENT '访问时长',
    `bounce_count` UInt32 DEFAULT 0 COMMENT '跳出次数',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/{database}/{table}/{shard}/', '{replica}')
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
    `uv` UInt32 DEFAULT 0 COMMENT '用户数',
    `new_uv` UInt32 DEFAULT 0 COMMENT '新用户数',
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
    `uv` UInt32 DEFAULT 0 COMMENT '用户数',
    `new_uv` UInt32 DEFAULT 0 COMMENT '新用户数',
    `ip_count` UInt32 DEFAULT 0 COMMENT '客户端Ip数',
    `visit_time` UInt64 DEFAULT 0 COMMENT '访问时长',
    `bounce_count` UInt32 DEFAULT 0 COMMENT '跳出次数',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/{database}/{table}/{shard}/', '{replica}')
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
    `uv` UInt32 DEFAULT 0 COMMENT '用户数',
    `new_uv` UInt32 DEFAULT 0 COMMENT '新用户数',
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
    `uv` UInt32 DEFAULT 0 COMMENT '用户数',
    `new_uv` UInt32 DEFAULT 0 COMMENT '新用户数',
    `ip_count` UInt32 DEFAULT 0 COMMENT '客户端Ip数',
    `visit_time` UInt64 DEFAULT 0 COMMENT '访问时长',
    `bounce_count` UInt32 DEFAULT 0 COMMENT '跳出次数',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/{database}/{table}/{shard}/', '{replica}')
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
    `uv` UInt32 DEFAULT 0 COMMENT '用户数',
    `new_uv` UInt32 DEFAULT 0 COMMENT '新用户数',
    `ip_count` UInt32 DEFAULT 0 COMMENT '客户端Ip数',
    `visit_time` UInt64 DEFAULT 0 COMMENT '访问时长',
    `bounce_count` UInt32 DEFAULT 0 COMMENT '跳出次数',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = Distributed('bigdata', '${CLKLOG_LOG_DB}', 'searchword_detail_bydate_local', toYYYYMMDD(`stat_date`))
COMMENT '站外搜索词详情表';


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
    `uv` UInt32 DEFAULT 0 COMMENT '用户数',
    `new_uv` UInt32 DEFAULT 0 COMMENT '新用户数',
    `ip_count` UInt32 DEFAULT 0 COMMENT '客户端Ip数',
    `visit_time` UInt64 DEFAULT 0 COMMENT '访问时长',
    `bounce_count` UInt32 DEFAULT 0 COMMENT '跳出次数',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/{database}/{table}/{shard}/', '{replica}')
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
    `uv` UInt32 DEFAULT 0 COMMENT '用户数',
    `new_uv` UInt32 DEFAULT 0 COMMENT '新用户数',
    `ip_count` UInt32 DEFAULT 0 COMMENT '客户端Ip数',
    `visit_time` UInt64 DEFAULT 0 COMMENT '访问时长',
    `bounce_count` UInt32 DEFAULT 0 COMMENT '跳出次数',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = Distributed('bigdata', '${CLKLOG_LOG_DB}', 'device_detail_bydate_local', toYYYYMMDD(`stat_date`))
COMMENT '设备详情表';

-- 新老用户生命周期详情表

---- 本地表

CREATE TABLE IF NOT EXISTS user_life_bydate_local on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `lib` String COMMENT '终端平台',
    `project_name` String COMMENT '项目名',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `new_uv` UInt32 DEFAULT 0 COMMENT '新用户数',
    `continuous_active_uv` UInt32 DEFAULT 0 COMMENT '活跃用户',
    `revisit_uv` UInt32 DEFAULT 0 COMMENT '回流用户',
    `silent_uv` UInt32 DEFAULT 0 COMMENT '沉默用户',
    `churn_uv` UInt32 DEFAULT 0 COMMENT '流失用户',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/{database}/{table}/{shard}/', '{replica}')
PARTITION BY stat_date
ORDER BY (lib, project_name,country,province)
SETTINGS index_granularity = 8192
COMMENT '用户生命周期详情表';

---- 分布式表

CREATE TABLE IF NOT EXISTS user_life_bydate on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `lib` String COMMENT '终端平台',
    `project_name` String COMMENT '项目名',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `new_uv` UInt32 DEFAULT 0 COMMENT '新用户数',
    `continuous_active_uv` UInt32 DEFAULT 0 COMMENT '活跃用户',
    `revisit_uv` UInt32 DEFAULT 0 COMMENT '回流用户',
    `silent_uv` UInt32 DEFAULT 0 COMMENT '沉默用户',
    `churn_uv` UInt32 DEFAULT 0 COMMENT '流失用户',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = Distributed('bigdata', '${CLKLOG_LOG_DB}', 'user_life_bydate_local', toYYYYMMDD(`stat_date`))
COMMENT '用户生命周期详情表';


-- 用户访问页数、访问深度分布表

---- 本地表

CREATE TABLE IF NOT EXISTS user_visituri_stat_bydate_local on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `lib` String COMMENT '终端平台',
    `project_name` String COMMENT '项目名',
    `is_first_day` String COMMENT '是否首日访问',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `pv0_uv` UInt32 DEFAULT 0 COMMENT '访问页数为0个的用户数',
    `pv1_uv` UInt32 DEFAULT 0 COMMENT '访问页数为1个的用户数',
    `pv2_5_uv` UInt32 DEFAULT 0 COMMENT '访问页数为2到5个的用户数',
    `pv6_10_uv` UInt32 DEFAULT 0 COMMENT '访问页数为6到10个的用户数',
    `pv11_20_uv` UInt32 DEFAULT 0 COMMENT '访问页数为11到20个的用户数',
    `pv21_30_uv` UInt32 DEFAULT 0 COMMENT '访问页数为21到30个的用户数',
    `pv31_40_uv` UInt32 DEFAULT 0 COMMENT '访问页数为31到40个的用户数',
    `pv41_50_uv` UInt32 DEFAULT 0 COMMENT '访问页数为41到50个的用户数',
    `pv51_100_uv` UInt32 DEFAULT 0 COMMENT '访问页数为51到100个的用户数',
    `pv101_uv` UInt32 DEFAULT 0 COMMENT '访问页数为101个以上的用户数',
    `v1_uri` UInt32 DEFAULT 0 COMMENT '浏览不同uri数量为1个的用户数',
    `v2_5_uri` UInt32 DEFAULT 0 COMMENT '浏览不同uri数量为2到5个的用户数',
    `v6_10_uri` UInt32 DEFAULT 0 COMMENT '浏览不同uri数量为6到10个的用户数',
    `v11_20_uri` UInt32 DEFAULT 0 COMMENT '浏览不同uri数量为11到20个的用户数',
    `v21_30_uri` UInt32 DEFAULT 0 COMMENT '浏览不同uri数量为21到30个的用户数',
    `v31_40_uri` UInt32 DEFAULT 0 COMMENT '浏览不同uri数量为31到40个的用户数',
    `v41_50_uri` UInt32 DEFAULT 0 COMMENT '浏览不同uri数量为41到50个的用户数',
    `v51_100_uri` UInt32 DEFAULT 0 COMMENT '浏览不同uri数量为51到100个的用户数',
    `v100_uri` UInt32 DEFAULT 0 COMMENT '浏览不同uri数量为100个以上的用户数',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/{database}/{table}/{shard}/', '{replica}')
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
    `pv0_uv` UInt32 DEFAULT 0 COMMENT '访问页数为0个的用户数',
    `pv1_uv` UInt32 DEFAULT 0 COMMENT '访问页数为1个的用户数',
    `pv2_5_uv` UInt32 DEFAULT 0 COMMENT '访问页数为2到5个的用户数',
    `pv6_10_uv` UInt32 DEFAULT 0 COMMENT '访问页数为6到10个的用户数',
    `pv11_20_uv` UInt32 DEFAULT 0 COMMENT '访问页数为11到20个的用户数',
    `pv21_30_uv` UInt32 DEFAULT 0 COMMENT '访问页数为21到30个的用户数',
    `pv31_40_uv` UInt32 DEFAULT 0 COMMENT '访问页数为31到40个的用户数',
    `pv41_50_uv` UInt32 DEFAULT 0 COMMENT '访问页数为41到50个的用户数',
    `pv51_100_uv` UInt32 DEFAULT 0 COMMENT '访问页数为51到100个的用户数',
    `pv101_uv` UInt32 DEFAULT 0 COMMENT '访问页数为101个以上的用户数',
    `v1_uri` UInt32 DEFAULT 0 COMMENT '浏览不同uri数量为1个的用户数',
    `v2_5_uri` UInt32 DEFAULT 0 COMMENT '浏览不同uri数量为2到5个的用户数',
    `v6_10_uri` UInt32 DEFAULT 0 COMMENT '浏览不同uri数量为6到10个的用户数',
    `v11_20_uri` UInt32 DEFAULT 0 COMMENT '浏览不同uri数量为11到20个的用户数',
    `v21_30_uri` UInt32 DEFAULT 0 COMMENT '浏览不同uri数量为21到30个的用户数',
    `v31_40_uri` UInt32 DEFAULT 0 COMMENT '浏览不同uri数量为31到40个的用户数',
    `v41_50_uri` UInt32 DEFAULT 0 COMMENT '浏览不同uri数量为41到50个的用户数',
    `v51_100_uri` UInt32 DEFAULT 0 COMMENT '浏览不同uri数量为51到100个的用户数',
    `v100_uri` UInt32 DEFAULT 0 COMMENT '浏览不同uri数量为100个以上的用户数',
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
    `v1_uv` UInt32 DEFAULT 0 COMMENT '访问次数为1次的用户数',
    `v2_uv` UInt32 DEFAULT 0 COMMENT '访问次数为2次的用户数',
    `v3_uv` UInt32 DEFAULT 0 COMMENT '访问次数为3次的用户数',
    `v4_uv` UInt32 DEFAULT 0 COMMENT '访问次数为4次的用户数',
    `v5_uv` UInt32 DEFAULT 0 COMMENT '访问次数为5次的用户数',
    `v6_uv` UInt32 DEFAULT 0 COMMENT '访问次数为6次的用户数',
    `v7_uv` UInt32 DEFAULT 0 COMMENT '访问次数为7次的用户数',
    `v8_uv` UInt32 DEFAULT 0 COMMENT '访问次数为8次的用户数',
    `v9_uv` UInt32 DEFAULT 0 COMMENT '访问次数为9次的用户数',
    `v10_uv` UInt32 DEFAULT 0 COMMENT '访问次数为10次的用户数',
    `v11_15_uv` UInt32 DEFAULT 0 COMMENT '访问次数为11到15次的用户数',
    `v16_50_uv` UInt32 DEFAULT 0 COMMENT '访问次数为16到50次的用户数',
    `v51_100_uv` UInt32 DEFAULT 0 COMMENT '访问次数为51到100次的用户数',
    `v101_200_uv` UInt32 DEFAULT 0 COMMENT '访问次数为101到200次的用户数',
    `v201_300_uv` UInt32 DEFAULT 0 COMMENT '访问次数为201到300次的用户数',
    `v300_uv` UInt32 DEFAULT 0 COMMENT '访问次数为300次以上的用户数',
    `vt0_10_uv` UInt32 DEFAULT 0 COMMENT '访问时长为0到10秒的用户数',
    `vt10_30_uv` UInt32 DEFAULT 0 COMMENT '访问时长为10秒到30秒的用户数',
    `vt30_60_uv` UInt32 DEFAULT 0 COMMENT '访问时长为30秒到60秒的用户数',
    `vt60_120_uv` UInt32 DEFAULT 0 COMMENT '访问时长为60秒到120秒的用户数',
    `vt120_180_uv` UInt32 DEFAULT 0 COMMENT '访问时长为120秒到180秒的用户数',
    `vt180_240_uv` UInt32 DEFAULT 0 COMMENT '访问时长为180秒到240秒的用户数',
    `vt240_300_uv` UInt32 DEFAULT 0 COMMENT '访问时长为240秒到300秒的用户数',
    `vt300_600_uv` UInt32 DEFAULT 0 COMMENT '访问时长为300秒到600秒的用户数',
    `vt600_1800_uv` UInt32 DEFAULT 0 COMMENT '访问时长为600秒到1800秒的用户数',
    `vt1800_3600_uv` UInt32 DEFAULT 0 COMMENT '访问时长为1800秒到3600秒的用户数',
    `vt3600_uv` UInt32 DEFAULT 0 COMMENT '访问时长为3600秒以上的用户数',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/{database}/{table}/{shard}/', '{replica}')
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
    `v1_uv` UInt32 DEFAULT 0 COMMENT '访问次数为1次的用户数',
    `v2_uv` UInt32 DEFAULT 0 COMMENT '访问次数为2次的用户数',
    `v3_uv` UInt32 DEFAULT 0 COMMENT '访问次数为3次的用户数',
    `v4_uv` UInt32 DEFAULT 0 COMMENT '访问次数为4次的用户数',
    `v5_uv` UInt32 DEFAULT 0 COMMENT '访问次数为5次的用户数',
    `v6_uv` UInt32 DEFAULT 0 COMMENT '访问次数为6次的用户数',
    `v7_uv` UInt32 DEFAULT 0 COMMENT '访问次数为7次的用户数',
    `v8_uv` UInt32 DEFAULT 0 COMMENT '访问次数为8次的用户数',
    `v9_uv` UInt32 DEFAULT 0 COMMENT '访问次数为9次的用户数',
    `v10_uv` UInt32 DEFAULT 0 COMMENT '访问次数为10次的用户数',
    `v11_15_uv` UInt32 DEFAULT 0 COMMENT '访问次数为11到15次的用户数',
    `v16_50_uv` UInt32 DEFAULT 0 COMMENT '访问次数为16到50次的用户数',
    `v51_100_uv` UInt32 DEFAULT 0 COMMENT '访问次数为51到100次的用户数',
    `v101_200_uv` UInt32 DEFAULT 0 COMMENT '访问次数为101到200次的用户数',
    `v201_300_uv` UInt32 DEFAULT 0 COMMENT '访问次数为201到300次的用户数',
    `v300_uv` UInt32 DEFAULT 0 COMMENT '访问次数为300次以上的用户数',
    `vt0_10_uv` UInt32 DEFAULT 0 COMMENT '访问时长为0到10秒的用户数',
    `vt10_30_uv` UInt32 DEFAULT 0 COMMENT '访问时长为10秒到30秒的用户数',
    `vt30_60_uv` UInt32 DEFAULT 0 COMMENT '访问时长为30秒到60秒的用户数',
    `vt60_120_uv` UInt32 DEFAULT 0 COMMENT '访问时长为60秒到120秒的用户数',
    `vt120_180_uv` UInt32 DEFAULT 0 COMMENT '访问时长为120秒到180秒的用户数',
    `vt180_240_uv` UInt32 DEFAULT 0 COMMENT '访问时长为180秒到240秒的用户数',
    `vt240_300_uv` UInt32 DEFAULT 0 COMMENT '访问时长为240秒到300秒的用户数',
    `vt300_600_uv` UInt32 DEFAULT 0 COMMENT '访问时长为300秒到600秒的用户数',
    `vt600_1800_uv` UInt32 DEFAULT 0 COMMENT '访问时长为600秒到1800秒的用户数',
    `vt1800_3600_uv` UInt32 DEFAULT 0 COMMENT '访问时长为1800秒到3600秒的用户数',
    `vt3600_uv` UInt32 DEFAULT 0 COMMENT '访问时长为3600秒以上的用户数',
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
    `uv` UInt32 DEFAULT 0 COMMENT '用户数',
    `new_uv` UInt32 DEFAULT 0 COMMENT '新用户数',
    `ip_count` UInt32 DEFAULT 0 COMMENT '客户端Ip数',
    `visit_time` UInt64 DEFAULT 0 COMMENT '访问时长',
    `bounce_count` UInt32 DEFAULT 0 COMMENT '跳出次数',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/{database}/{table}/{shard}/', '{replica}')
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
    `uv` UInt32 DEFAULT 0 COMMENT '用户数',
    `new_uv` UInt32 DEFAULT 0 COMMENT '新用户数',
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
    `uv` UInt32 DEFAULT 0 COMMENT '用户数',
    `new_uv` UInt32 DEFAULT 0 COMMENT '新用户数',
    `ip_count` UInt32 DEFAULT 0 COMMENT '客户端Ip数',
    `visit_time` UInt64 DEFAULT 0 COMMENT '访问时长',
    `bounce_count` UInt32 DEFAULT 0 COMMENT '跳出次数',
    `entry_count` UInt32 DEFAULT 0 COMMENT '入口页次数',
    `exit_count` UInt32 DEFAULT 0 COMMENT '退出页次数',
    `down_pv_count` UInt32 DEFAULT 0 COMMENT '贡献下游浏览量的次数',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/{database}/{table}/{shard}/', '{replica}')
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
    `uv` UInt32 DEFAULT 0 COMMENT '用户数',
    `new_uv` UInt32 DEFAULT 0 COMMENT '新用户数',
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
    `uv` UInt32 DEFAULT 0 COMMENT '用户数',
    `new_uv` UInt32 DEFAULT 0 COMMENT '新用户数',
    `ip_count` UInt32 DEFAULT 0 COMMENT '客户端Ip数',
    `visit_time` UInt64 DEFAULT 0 COMMENT '访问时长',
    `bounce_count` UInt32 DEFAULT 0 COMMENT '跳出次数',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/{database}/{table}/{shard}/', '{replica}')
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
    `uv` UInt32 DEFAULT 0 COMMENT '用户数',
    `new_uv` UInt32 DEFAULT 0 COMMENT '新用户数',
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
    `uv` UInt32 DEFAULT 0 COMMENT '用户数',
    `new_uv` UInt32 DEFAULT 0 COMMENT '新用户数',
    `ip_count` UInt32 DEFAULT 0 COMMENT '客户端Ip数',
    `visit_time` UInt64 DEFAULT 0 COMMENT '访问时长',
    `bounce_count` UInt32 DEFAULT 0 COMMENT '跳出次数',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/{database}/{table}/{shard}/', '{replica}')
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
    `uv` UInt32 DEFAULT 0 COMMENT '用户数',
    `new_uv` UInt32 DEFAULT 0 COMMENT '新用户数',
    `ip_count` UInt32 DEFAULT 0 COMMENT '客户端Ip数',
    `visit_time` UInt64 DEFAULT 0 COMMENT '访问时长',
    `bounce_count` UInt32 DEFAULT 0 COMMENT '跳出次数',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = Distributed('bigdata', '${CLKLOG_LOG_DB}', 'os_detail_bydate_local', toYYYYMMDD(`stat_date`))
COMMENT '操作系统详情表';


-- 新老用户基本信息

---- 本地表

CREATE TABLE IF NOT EXISTS user_base_bydate_local on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `lib` String COMMENT '终端平台',
    `project_name` String COMMENT '项目名',
    `is_first_day` String COMMENT '是否首日访问',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `user_id` String COMMENT '用户ID',
    `update_time` DateTime COMMENT '统计更新日期'
)
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/{database}/{table}/{shard}/', '{replica}')
PARTITION BY stat_date
ORDER BY (lib, project_name,country,province,is_first_day,user_id)
SETTINGS index_granularity = 8192
COMMENT '新老用户基本信息';

---- 分布式表

CREATE TABLE IF NOT EXISTS user_base_bydate on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `lib` String COMMENT '终端平台',
    `project_name` String COMMENT '项目名',
    `is_first_day` String COMMENT '是否首日访问',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `user_id` String COMMENT '用户ID',
    `update_time` DateTime COMMENT '统计更新日期'
)
ENGINE = Distributed('bigdata', '${CLKLOG_LOG_DB}', 'user_base_bydate_local', toYYYYMMDD(`stat_date`))
COMMENT '新老用户基本信息';


-- 用户统计信息

---- 本地表

CREATE TABLE IF NOT EXISTS user_base_summary_bydate_local on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `lib` String COMMENT '终端平台',
    `project_name` String COMMENT '项目名',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `uv` UInt32 DEFAULT 0 COMMENT '用户数',
    `update_time` DateTime COMMENT '统计更新日期'
)
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/{database}/{table}/{shard}/', '{replica}')
PARTITION BY stat_date
ORDER BY (lib, project_name,country,province)
SETTINGS index_granularity = 8192
COMMENT '用户信息统计表';

---- 分布式表

CREATE TABLE IF NOT EXISTS user_base_summary_bydate on cluster bigdata
(
    `stat_date` Date COMMENT '统计日期',
    `lib` String COMMENT '终端平台',
    `project_name` String COMMENT '项目名',
    `country` String COMMENT '国家',
    `province` String COMMENT '省份',
    `uv` UInt32 DEFAULT 0 COMMENT '用户数',
    `update_time` DateTime COMMENT '统计更新日期'
)
ENGINE = Distributed('bigdata', '${CLKLOG_LOG_DB}', 'user_base_summary_bydate_local', toYYYYMMDD(`stat_date`))
COMMENT '用户信息统计表';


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
    `uv` UInt32 DEFAULT 0 COMMENT '用户数',
    `new_uv` UInt32 DEFAULT 0 COMMENT '新用户数',
    `ip_count` UInt32 DEFAULT 0 COMMENT '客户端Ip数',
    `visit_time` UInt64 DEFAULT 0 COMMENT '访问时长',
    `bounce_count` UInt32 DEFAULT 0 COMMENT '跳出次数',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/{database}/{table}/{shard}/', '{replica}')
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
    `uv` UInt32 DEFAULT 0 COMMENT '用户数',
    `new_uv` UInt32 DEFAULT 0 COMMENT '新用户数',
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
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/{database}/{table}/{shard}/', '{replica}')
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
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/{database}/{table}/{shard}/', '{replica}')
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
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/{database}/{table}/{shard}/', '{replica}')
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
    `uv` UInt64 DEFAULT 0 COMMENT '用户数',
    `new_uv` UInt64 DEFAULT 0 COMMENT '新用户数',
    `visit_time` UInt64 DEFAULT 0 COMMENT '访问时长',
    `bounce_count` UInt64 DEFAULT 0 COMMENT '跳出次数',
    `uv_count` UInt64 DEFAULT 0 COMMENT '用户数',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/{database}/{table}/{shard}/', '{replica}')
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
    `uv` UInt64 DEFAULT 0 COMMENT '用户数',
    `new_uv` UInt64 DEFAULT 0 COMMENT '新用户数',
    `visit_time` UInt64 DEFAULT 0 COMMENT '访问时长',
    `bounce_count` UInt64 DEFAULT 0 COMMENT '跳出次数',
    `uv_count` UInt64 DEFAULT 0 COMMENT '用户数',
    `update_time` DateTime COMMENT '统计更新时间'
)
ENGINE = Distributed('bigdata', '${CLKLOG_LOG_DB}', 'channel_overview_local', cityHash64())
COMMENT '渠道累计访问统计表';


-- 用户留存趋势表

---- 本地表

CREATE TABLE IF NOT EXISTS user_trend_local on cluster bigdata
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
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/{database}/{table}/{shard}/', '{replica}')
PARTITION BY project_name
ORDER BY (lib, country, province, time_type, type, time_scope)
SETTINGS index_granularity = 8192
COMMENT '用户留存趋势表';

---- 分布式表

CREATE TABLE IF NOT EXISTS user_trend on cluster bigdata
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
ENGINE = Distributed('bigdata', '${CLKLOG_LOG_DB}', 'user_trend_local', cityHash64())
COMMENT '用户留存趋势表';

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
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/{database}/{table}/{shard}/', '{replica}')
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
    `is_first_day` String COMMENT '用户类型',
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
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/{database}/{table}/{shard}/', '{replica}')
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
    `is_first_day` String COMMENT '用户类型',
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
