

CREATE DATABASE IF NOT EXISTS clklog DEFAULT CHARSET utf8 COLLATE utf8_general_ci;

use clklog;

CREATE TABLE IF NOT EXISTS `user_category` (
    `id` varchar(36) NOT NULL COMMENT '主键',
    `name` varchar(100) DEFAULT NULL COMMENT '名称',
    `parent` varchar(36) DEFAULT NULL COMMENT '父节点',
    `path` varchar(2000) DEFAULT NULL COMMENT '节点路径',
    `sort` int(4) DEFAULT '0' COMMENT '排序编号',
    `remark` varchar(300) DEFAULT NULL COMMENT '备注',
    `del_flag` int(4) DEFAULT '0' COMMENT '删除标记/1已删除',
    `project_name` varchar(100) DEFAULT NULL COMMENT '项目id',
    `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
    `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
    `create_time` datetime(6) DEFAULT NULL COMMENT '创建日期',
    `update_time` datetime(6) DEFAULT NULL COMMENT '修改日期',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='标签分类类目表';


CREATE TABLE IF NOT EXISTS `user_group` (
    `id` varchar(36) NOT NULL COMMENT '主键',
    `name` varchar(100) DEFAULT NULL COMMENT '唯一标识',
    `display_name` varchar(100) DEFAULT NULL COMMENT '显示名',
    `table_name` varchar(100) DEFAULT NULL COMMENT '完整表名',
    `status` varchar(50) DEFAULT NULL COMMENT '状态',
    `update_type` varchar(100) DEFAULT NULL COMMENT '更新方式',
    `frequency` varchar(100) DEFAULT NULL COMMENT '例行的周期[天、周、月]',
    `frequency_value` varchar(100) DEFAULT NULL COMMENT '例行周期的值',
    `frequency_time` varchar(100) DEFAULT NULL COMMENT '例行时间点',
    `return_user_limit_setting` varchar(400) DEFAULT NULL COMMENT '人群返回数量限制配置',
    `match_user_count` int(11) DEFAULT '0' COMMENT '覆盖人数',
    `last_execute_start_time` datetime(6) DEFAULT NULL COMMENT '最近执行开始时间',
    `last_execute_end_time` datetime(6) DEFAULT NULL COMMENT '最近执行结束时间',
    `last_execute_status` varchar(50) DEFAULT NULL COMMENT '最近执行状态',
    `create_type` varchar(100) DEFAULT NULL COMMENT '创建方式',
    `formula` longtext COMMENT '计算规则json',
    `description` varchar(300) DEFAULT NULL COMMENT '备注',
    `job_flag` int(4) DEFAULT '0' COMMENT '标记例行数据是否已提交调度 1已提交,0未提交',
    `del_flag` int(4) DEFAULT '0' COMMENT '删除标记/1已删除',
    `project_name` varchar(100) DEFAULT NULL COMMENT '项目id',
    `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
    `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
    `create_time` datetime(6) DEFAULT NULL COMMENT '创建日期',
    `update_time` datetime(6) DEFAULT NULL COMMENT '修改日期',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='用户分群定义表';


CREATE TABLE IF NOT EXISTS `user_group_portrait` (
    `id` varchar(36) NOT NULL COMMENT '主键',
    `name` varchar(100) DEFAULT NULL COMMENT '唯一标识',
    `display_name` varchar(100) DEFAULT NULL COMMENT '显示名称',
    `create_type` varchar(100) DEFAULT NULL COMMENT '创建方式-群画像规则',
    `formula` longtext COMMENT '目标用户群计算规则json',
    `description` varchar(300) DEFAULT NULL COMMENT '备注',
    `del_flag` int(4) DEFAULT '0' COMMENT '删除标记/1已删除',
    `project_name` varchar(100) DEFAULT NULL COMMENT '项目id',
    `update_type` varchar(100) DEFAULT NULL COMMENT '更新方式',
    `job_flag` int(4) DEFAULT '0' COMMENT '标记例行数据是否已提交调度 1已提交,0未提交',
    `frequency` varchar(100) DEFAULT NULL COMMENT '例行周期',
    `frequency_value` varchar(100) DEFAULT NULL COMMENT '例行周期的值',
    `frequency_time` varchar(100) DEFAULT NULL COMMENT '例行时间点',
    `return_user_limit_setting` varchar(400) DEFAULT NULL COMMENT '人群返回数量限制配置',
    `match_user_json` varchar(4000) DEFAULT '0' COMMENT '覆盖人数[多个规则的覆盖人数]',
    `last_execute_start_time` datetime(6) DEFAULT NULL COMMENT '最近执行开始时间',
    `last_execute_end_time` datetime(6) DEFAULT NULL COMMENT '最近执行结束时间',
    `last_execute_status` varchar(50) DEFAULT NULL COMMENT '最近执行状态',
    `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
    `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
    `create_time` datetime(6) DEFAULT NULL COMMENT '创建日期',
    `update_time` datetime(6) DEFAULT NULL COMMENT '修改日期',
    `table_name` varchar(100) DEFAULT NULL COMMENT '完整表名',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='用户群画像定义表';

CREATE TABLE IF NOT EXISTS `user_group_portrait_info` (
    `id` varchar(36) NOT NULL COMMENT '主键',
    `name` varchar(100) DEFAULT NULL COMMENT '群画像信息名称',
    `portrait_id` varchar(36) DEFAULT NULL COMMENT '关联用户群画像ID',
    `type` varchar(100) DEFAULT NULL COMMENT '类型',
    `order_no` int(4) DEFAULT '0' COMMENT '排序',
    `formula` longtext COMMENT '群画像计算规则json',
    `del_flag` int(4) DEFAULT '0' COMMENT '删除标记/1已删除',
    `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
    `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
    `create_time` datetime(6) DEFAULT NULL COMMENT '创建日期',
    `update_time` datetime(6) DEFAULT NULL COMMENT '修改日期',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='群画像信息定义表';


CREATE TABLE IF NOT EXISTS `user_tag` (
    `id` varchar(36) NOT NULL COMMENT '主键',
    `name` varchar(100) DEFAULT NULL COMMENT '唯一标识',
    `display_name` varchar(100) DEFAULT NULL COMMENT '显示名',
    `table_name` varchar(100) DEFAULT NULL COMMENT '完整表名',
    `value_type` varchar(150) DEFAULT NULL COMMENT '数据类型',
    `tag_value` varchar(1000) DEFAULT NULL COMMENT '标签值',
    `status` varchar(50) DEFAULT NULL COMMENT '状态',
    `update_type` varchar(100) DEFAULT NULL COMMENT '更新方式',
    `frequency` varchar(100) DEFAULT NULL COMMENT '例行周期',
    `frequency_value` varchar(100) DEFAULT NULL COMMENT '例行周期的值',
    `frequency_time` varchar(100) DEFAULT NULL COMMENT '例行时间点',
    `match_user_count` int(11) DEFAULT '0' COMMENT '覆盖人数',
    `last_execute_end_time` datetime(6) DEFAULT NULL COMMENT '最近执行结束时间',
    `last_execute_start_time` datetime(6) DEFAULT NULL COMMENT '最近执行开始时间',
    `last_execute_status` varchar(50) DEFAULT NULL COMMENT '最近执行状态',
    `create_type` varchar(100) DEFAULT NULL COMMENT '创建方式',
    `formula` longtext COMMENT '计算规则',
    `description` varchar(300) DEFAULT NULL COMMENT '备注',
    `job_flag` int(4) DEFAULT '0' COMMENT '标记例行数据是否已提交调度 1已提交,0未提交',
    `del_flag` int(4) DEFAULT NULL COMMENT '删除标记/1已删除',
    `project_name` varchar(100) DEFAULT NULL COMMENT '项目id',
    `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
    `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
    `create_time` datetime(6) DEFAULT NULL COMMENT '创建日期',
    `update_time` datetime(6) DEFAULT NULL COMMENT '修改日期',
    `category_id` varchar(100) DEFAULT NULL COMMENT '标签类目Id',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='标签定义表';

CREATE TABLE IF NOT EXISTS `user_export_job` (
    `id` varchar(36) NOT NULL COMMENT '主键',
    `file_name` varchar(100) DEFAULT NULL COMMENT '导出的文件名',
    `task_type` varchar(150) DEFAULT NULL COMMENT '导出任务类型',
    `task_status` varchar(50) DEFAULT NULL COMMENT '状态[进行中,已完成,失败,已删除文件]',
    `used_time` varchar(100) DEFAULT NULL COMMENT '导出耗时',
    `start_time` datetime(6) DEFAULT NULL COMMENT '导出任务开始时间',
    `download_num` int(4) DEFAULT '0' COMMENT '文件下载次数',
    `project_name` varchar(100) DEFAULT NULL COMMENT '项目id',
    `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
    `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
    `create_time` datetime(6) DEFAULT NULL COMMENT '创建日期',
    `update_time` datetime(6) DEFAULT NULL COMMENT '修改日期',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='导出记录表';
