
-- 创建数据库

CREATE DATABASE IF NOT EXISTS ${CLKLOG_LOG_DB} on cluster bigdata;

-- 切换数据库

use ${CLKLOG_LOG_DB};

-- 用户标签结果表

---- 本地表

CREATE TABLE IF NOT EXISTS user_tags_local on cluster bigdata
(
    `tag_name` String COMMENT '标签名称',
    `user_id` String COMMENT '用户id',
    `value_type` String COMMENT '值类型',
    `value_string` String COMMENT '字符串类型值',
    `value_datetime` DateTime COMMENT '时间类型值',
    `value_number` Float32 COMMENT '数值类型值',
    `value_bool` Bool COMMENT '布尔类型值',
    `update_time` DateTime COMMENT '标签更新时间'
)
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/{database}/{table}/{shard}/', '{replica}')
PARTITION BY tag_name
ORDER BY (user_id)
SETTINGS index_granularity = 8192 
COMMENT '用户标签/分群数据表';

---- 分布式表

CREATE TABLE IF NOT EXISTS user_tags on cluster bigdata
(
    `tag_name` String COMMENT '标签名称',
    `user_id` String COMMENT '用户id',
    `value_type` String COMMENT '值类型',
    `value_string` String COMMENT '字符串类型值',
    `value_datetime` DateTime COMMENT '时间类型值',
    `value_number` Float32 COMMENT '数值类型值',
    `value_bool` Bool COMMENT '布尔类型值',
    `update_time` DateTime COMMENT '标签更新时间'
)
ENGINE = Distributed('bigdata', '${CLKLOG_LOG_DB}', 'user_tags_local', cityHash64()) 
COMMENT '用户标签/分群数据表';

-- 用户群画像结果表

---- 本地表

CREATE TABLE IF NOT EXISTS user_portraits_local on cluster bigdata
(
    `portrait_name` String COMMENT '群画像代码',
    `user_id` String COMMENT '用户id',
    `value_type` String COMMENT '值类型',
    `group_name` String COMMENT '人群名称',
    `update_time` DateTime COMMENT '更新时间'
)
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/{database}/{table}/{shard}/', '{replica}')
PARTITION BY portrait_name
ORDER BY (user_id, group_name)
SETTINGS index_granularity = 8192 
COMMENT '用户群画像结果表';

---- 分布式表

CREATE TABLE IF NOT EXISTS user_portraits on cluster bigdata
(
    `portrait_name` String COMMENT '群画像代码',
    `user_id` String COMMENT '用户id',
    `value_type` String COMMENT '值类型',
    `group_name` String COMMENT '人群名称',
    `update_time` DateTime COMMENT '更新时间'
)
ENGINE = Distributed('bigdata', '${CLKLOG_LOG_DB}', 'user_portraits_local', cityHash64()) 
COMMENT '用户群画像结果表';
