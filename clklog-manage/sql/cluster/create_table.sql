CREATE TABLE IF NOT EXISTS `log_event_${project_name}_local` on cluster ${cluster_name}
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
    `flush_time`   Int64 COMMENT '刷新时间戳',
    `create_time`  DateTime64(3) COMMENT '创建时间'
)
ENGINE = ReplicatedMergeTree('/clickhouse/tables/${clklog_log_db}/log_event_${project_name}_local/{shard}/', '{replica}')
PARTITION BY toYYYYMM(stat_date)
ORDER BY (event_name, sipHash64(user_id))
SAMPLE BY sipHash64(user_id)
SETTINGS index_granularity = 8192;

---- 分布式表

CREATE TABLE IF NOT EXISTS `log_event_${project_name}` on cluster ${cluster_name}
(
    `log_id`           String COMMENT '日志ID',
    `project_name` String COMMENT '项目名',
    `client_ip`        String COMMENT '客户端IP',
    `user_id`          String COMMENT '系统用户ID',
    `log_time`         DateTime64(3) COMMENT '日志时间',
    `stat_date`        Date COMMENT '统计日期',
    `event_name`       String COMMENT '事件名',
    `event_session_id` String COMMENT '会话ID',
    `stat_week`        String COMMENT '统计周',
    `stat_hour`        String COMMENT '统计小时',
    `stat_month`       String COMMENT '统计月',
    `flush_time`   Int64 COMMENT '刷新时间戳',
    `create_time`  DateTime64(3) COMMENT '创建时间'
)
ENGINE = Distributed('bigdata', '${clklog_log_db}', 'log_event_${project_name}_local', sipHash64(user_id));


CREATE TABLE IF NOT EXISTS `log_user_${project_name}_local` on cluster bigdata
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
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/${clklog_log_db}/log_user_${project_name}_local/{shard}/', '{replica}')
PARTITION BY toYYYYMM(create_time)
ORDER BY (user_id)
SETTINGS index_granularity = 8192;

---- 分布式表

CREATE TABLE IF NOT EXISTS `log_user_${project_name}` on cluster ${cluster_name}
(
    `user_id`      String COMMENT '系统用户ID',
    `project_name` String COMMENT '项目名',
    `login_id`     String COMMENT '登录ID(业务系统)',
    `anonymous_id` String COMMENT '匿名ID',
    `is_first_day` Boolean COMMENT '新老用户',
    `user_prop`    String COMMENT '用户属性',
    `create_time`  DateTime64(3) COMMENT '创建时间',
    `update_time`  DateTime64(3) COMMENT '更新时间',
    `flush_time`   Int64 COMMENT '刷新时间戳'
)
ENGINE = Distributed('bigdata', '${clklog_log_db}', 'log_user_${project_name}_local', sipHash64(user_id));

CREATE TABLE IF NOT EXISTS `log_user_ano_${project_name}_local` on cluster bigdata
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
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/${clklog_log_db}/log_user_ano_${project_name}_local/{shard}/', '{replica}')
PARTITION BY toYYYYMM(create_time)
ORDER BY (anonymous_id)
SETTINGS index_granularity = 8192;

---- 分布式表

CREATE TABLE IF NOT EXISTS `log_user_ano_${project_name}` on cluster ${cluster_name}
(
    `user_id`      String COMMENT '系统用户ID',
    `project_name` String COMMENT '项目名',
    `login_id`     String COMMENT '登录ID(业务系统)',
    `anonymous_id` String COMMENT '匿名ID',
    `is_first_day` Boolean COMMENT '新老用户',
    `user_prop`    String COMMENT '用户属性',
    `create_time`  DateTime64(3) COMMENT '创建时间',
    `update_time`  DateTime64(3) COMMENT '更新时间',
    `flush_time`   Int64 COMMENT '刷新时间戳'
)
ENGINE = Distributed('bigdata', '${clklog_log_db}', 'log_user_ano_${project_name}_local', sipHash64(anonymous_id));


CREATE TABLE IF NOT EXISTS `log_user_login_${project_name}_local` on cluster bigdata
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
ENGINE = ReplicatedReplacingMergeTree('/clickhouse/tables/${clklog_log_db}/log_user_login_${project_name}_local/{shard}/', '{replica}')
PARTITION BY toYYYYMM(create_time)
ORDER BY (login_id)
SETTINGS index_granularity = 8192;

---- 分布式表

CREATE TABLE IF NOT EXISTS `log_user_login_${project_name}` on cluster ${cluster_name}
(
    `user_id`      String COMMENT '系统用户ID',
    `project_name` String COMMENT '项目名',
    `login_id`     String COMMENT '登录ID(业务系统)',
    `anonymous_id` String COMMENT '匿名ID',
    `is_first_day` Boolean COMMENT '新老用户',
    `user_prop`    String COMMENT '用户属性',
    `create_time`  DateTime64(3) COMMENT '创建时间',
    `update_time`  DateTime64(3) COMMENT '更新时间',
    `flush_time`   Int64 COMMENT '刷新时间戳'
)
ENGINE = Distributed('bigdata', '${clklog_log_db}', 'log_user_login_${project_name}_local', sipHash64(login_id));
