

CREATE DATABASE IF NOT EXISTS clklog DEFAULT CHARSET utf8 COLLATE utf8_general_ci;


use clklog;

CREATE TABLE IF NOT EXISTS `tbl_project` (
  `id` varchar(36) NOT NULL COMMENT '项目id',
  `project_name` varchar(40) DEFAULT NULL COMMENT '项目编码',
  `project_display_name` varchar(40) DEFAULT NULL COMMENT '项目显示名',
  `excluded_ip` text COMMENT '排除的全局的IP地址',
  `excluded_ua` text COMMENT '排除的全局的用户代理列表',
  `excluded_url_params` text COMMENT '排除的全局的URL参数列表',
  `searchword_category_key` text COMMENT '全局的站内搜索关键词参数',
  `searchword_key` text COMMENT '全局的站内搜索关键词分类参数',
  `root_urls` text COMMENT '埋点网站的根网址，含http或https',
  `status` varchar(16) DEFAULT NULL COMMENT '状态',
  `update_time` datetime(6) DEFAULT NULL COMMENT '更新时间',
  `create_time` datetime(6) DEFAULT NULL COMMENT '创建时间',
  `token` varchar(36) DEFAULT NULL COMMENT '凭据',
  PRIMARY KEY (`id`),
  KEY `i_status` (`status`),
  KEY `i_proj` (`project_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='项目表';


LOCK TABLES `tbl_project` WRITE;
INSERT INTO `tbl_project` VALUES ('90a86ab1-614f-030e-3938-7cacdb2a7e6a','clklogapp','clklog',NULL,NULL,NULL,NULL,NULL,'','已保存',now(),now(),'ddf51db3-7c99-1310-a44f-79feb7b63c69');
UNLOCK TABLES;


CREATE TABLE IF NOT EXISTS `tbl_project_log_stat` (
  `id` varchar(36) NOT NULL COMMENT '主键',
  `project_name` varchar(40) NOT NULL COMMENT '项目编码',
  `stat_date` datetime DEFAULT NULL COMMENT '统计日期',
  `log_record_count` bigint(20) DEFAULT NULL COMMENT '日志记录数',
  `log_space_size` bigint(20) DEFAULT NULL COMMENT '日志占用空间',
  `log_latest_time` datetime(6) DEFAULT NULL COMMENT '日志最新时间',
  `update_time` datetime(6) DEFAULT NULL COMMENT '统计更新时间',
  `db_first_time` datetime(6) DEFAULT NULL COMMENT '数据库表第一条时间',
  `db_latest_time` datetime(6) DEFAULT NULL COMMENT '数据库表最新时间',
  `db_record_count` bigint(20) DEFAULT NULL COMMENT '数据库表记录数',
  PRIMARY KEY (`id`),
  KEY `i_a_s` (`project_name`,`stat_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='项目日志按日统计表';


CREATE TABLE IF NOT EXISTS `tbl_project_stat` (
  `project_name` varchar(40) NOT NULL COMMENT '项目编码',
  `log_record_count` bigint(20) DEFAULT NULL COMMENT '日志记录数',
  `log_space_size` bigint(20) DEFAULT NULL COMMENT '日志占用空间',
  `log_latest_time` datetime(6) DEFAULT NULL COMMENT '日志最新时间',
  `db_record_count` bigint(20) DEFAULT NULL COMMENT '数据库表记录数',
  `db_space_size` bigint(20) DEFAULT NULL COMMENT '数据库占用空间',
  `update_time` datetime(6) DEFAULT NULL COMMENT '统计更新时间',
  `log_days` int(11) DEFAULT NULL COMMENT '日志天数',
  `db_first_time` datetime(6) DEFAULT NULL COMMENT '第一条项目日志入库时间',
  `db_latest_time` datetime(6) DEFAULT NULL COMMENT '项目日志最后入库时间',
  PRIMARY KEY (`project_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='项目日志统计表';


CREATE TABLE IF NOT EXISTS `tbl_event_property` (
  `property_id` varchar(36) NOT NULL COMMENT '属性id',
  `meta_event_id` varchar(36) NOT NULL COMMENT '元事件id',
  `create_time` datetime(6) DEFAULT NULL COMMENT '创建时间',
  `creator` varchar(255) DEFAULT NULL COMMENT '创建人',
  `update_time` datetime(6) DEFAULT NULL COMMENT '更新时间',
  `updater` varchar(255) DEFAULT NULL COMMENT '更新人',
  `id` varchar(36) NOT NULL COMMENT '属性id',
  `order_num` int(11) DEFAULT NULL COMMENT '排序号',
  PRIMARY KEY (`meta_event_id`,`property_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='事件属性表';


CREATE TABLE IF NOT EXISTS `tbl_global_setting` (
  `id` varchar(36) NOT NULL COMMENT '主键id',
  `excluded_ip` text COMMENT '排除的全局的IP地址',
  `excluded_ua` text COMMENT '排除的全局的用户代理列表',
  `excluded_url_params` text COMMENT '排除的全局的URL参数列表',
  `searchword_category_key` text COMMENT '全局的站内搜索关键词参数',
  `searchword_key` text COMMENT '全局的站内搜索关键词分类参数',
  `update_time` datetime(6) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='全局设置表';


LOCK TABLES `tbl_global_setting` WRITE;
INSERT INTO `tbl_global_setting` VALUES ('9d1df3ce-e8a7-ecb6-30af-33585b069c8a',NULL,NULL,NULL,NULL,NULL,now());
UNLOCK TABLES;


CREATE TABLE IF NOT EXISTS `tbl_meta_event` (
  `meta_event_id` varchar(36) NOT NULL COMMENT '事件id',
  `channel` varchar(255) DEFAULT NULL COMMENT '平台',
  `create_time` datetime(6) DEFAULT NULL COMMENT '创建时间',
  `creator` varchar(255) DEFAULT NULL COMMENT '创建人',
  `display_name` varchar(255) DEFAULT NULL COMMENT '事件显示名',
  `name` varchar(255) DEFAULT NULL COMMENT '事件名',
  `project_name` varchar(40) DEFAULT NULL COMMENT '项目编码',
  `remark` text COMMENT '备注',
  `snapshots` varchar(255) DEFAULT NULL COMMENT '事件截图',
  `status` varchar(40) DEFAULT NULL COMMENT '状态',
  `tag` varchar(255) DEFAULT NULL COMMENT '标签',
  `trigger_opportunity` varchar(255) DEFAULT NULL COMMENT '触发时机',
  `update_time` datetime(6) DEFAULT NULL COMMENT '更新人',
  `updater` varchar(255) DEFAULT NULL COMMENT '更新时间',
  `group_name` varchar(255) DEFAULT NULL COMMENT '分组名',
  `is_accept` bit(1) NOT NULL COMMENT '是否接收',
  `order_num` int(11) DEFAULT NULL COMMENT '排序号',
  `is_preset` bit(1) DEFAULT NULL COMMENT '是否预置',
  `display` bit(1) DEFAULT NULL COMMENT '是否显示',
  PRIMARY KEY (`meta_event_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='元事件表';


CREATE TABLE IF NOT EXISTS `tbl_normal_property` (
  `normal_property_id` varchar(36) NOT NULL COMMENT '属性id',
  `create_time` datetime(6) DEFAULT NULL COMMENT '创建时间',
  `creator` varchar(255) DEFAULT NULL COMMENT '创建人',
  `data_type` varchar(255) DEFAULT NULL COMMENT '数据类型',
  `display_name` varchar(255) DEFAULT NULL COMMENT '属性显示名',
  `group_name` varchar(255) DEFAULT NULL COMMENT '分组',
  `is_preset` bit(1) DEFAULT NULL COMMENT '是否预置',
  `name` varchar(255) DEFAULT NULL COMMENT '属性名',
  `order_num` int(11) DEFAULT NULL COMMENT '排序号',
  `precisions` int(11) NOT NULL COMMENT '数据精度',
  `project_name` varchar(40) DEFAULT NULL COMMENT '项目编码',
  `remark` text COMMENT '备注',
  `status` varchar(40) DEFAULT NULL COMMENT '状态',
  `tag` varchar(255) DEFAULT NULL COMMENT '标签',
  `type` varchar(40) DEFAULT NULL COMMENT '属性值类型（预置、自定义)',
  `unit` varchar(255) DEFAULT NULL COMMENT '数据单位',
  `update_time` datetime(6) DEFAULT NULL COMMENT '更新时间',
  `updater` varchar(255) DEFAULT NULL COMMENT '更新人',
  `display` bit(1) DEFAULT NULL COMMENT '是否显示',
  `is_common` bit(1) DEFAULT NULL COMMENT '是否公共属性',
  PRIMARY KEY (`normal_property_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='属性表';


CREATE TABLE IF NOT EXISTS `tbl_bookmark` (
  `bookmark_id` varchar(36) NOT NULL COMMENT 'id',
  `project_name` varchar(40) DEFAULT NULL COMMENT '项目名称',
  `name` varchar(40) DEFAULT NULL COMMENT '书签名称',
  `category` varchar(40) DEFAULT NULL COMMENT '类型',
  `time_section` varchar(255) DEFAULT NULL COMMENT '时间区间',
  `query_params` text COMMENT '查询参数',
  `remark` text COMMENT '备注',
  `creator` varchar(255) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime(6) DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime(6) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`bookmark_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='书签表';


CREATE TABLE IF NOT EXISTS `sys_app` (
  `app_id` varchar(36) NOT NULL COMMENT '主键',
  `app_name` varchar(255) DEFAULT NULL COMMENT '应用名称',
  `uri` varchar(255) DEFAULT NULL COMMENT 'uri',
  `createtime` datetime(6) DEFAULT NULL COMMENT '创建日期',
  `modifytime` datetime(6) DEFAULT NULL COMMENT '修改日期',
  PRIMARY KEY (`app_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 ROW_FORMAT=DYNAMIC COMMENT='应用表';


LOCK TABLES `sys_app` WRITE;
INSERT INTO `sys_app` VALUES ('8a17edb7-e6a5-4efe-b374-bb286938c7e6','ClkLog','clklog','2024-05-13 10:37:51.418000',NULL);
UNLOCK TABLES;


CREATE TABLE IF NOT EXISTS `sys_menu` (
  `menu_id` varchar(36) NOT NULL COMMENT '菜单主键',
  `parent_menu_id` varchar(36) DEFAULT NULL COMMENT '父类菜单主键',
  `app_id` varchar(36) DEFAULT NULL COMMENT '应用主键',
  `name` varchar(255) DEFAULT NULL COMMENT '菜单名称',
  `path` varchar(255) DEFAULT NULL COMMENT '路径名',
  `component` varchar(255) DEFAULT NULL COMMENT '组件名',
  `component_uri` varchar(255) DEFAULT NULL COMMENT '组件地址',
  `icon` varchar(255) DEFAULT NULL COMMENT '图标',
  `hidden` bit(1) NOT NULL COMMENT '是否隐藏',
  `menu_path` varchar(400) DEFAULT NULL COMMENT '菜单路径',
  `uri_path` varchar(255) DEFAULT NULL COMMENT '路径全地址',
  `order_number` int NOT NULL COMMENT '排序号',
  `perms` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '权限标识',
  `createtime` datetime(6) DEFAULT NULL COMMENT '创建时间',
  `modifytime` datetime(6) DEFAULT NULL COMMENT '修改时间',
  `external_link` bit(1) DEFAULT 0 COMMENT '是否外链',
  PRIMARY KEY (`menu_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 ROW_FORMAT=DYNAMIC COMMENT='菜单表';


LOCK TABLES `sys_menu` WRITE;
INSERT INTO `sys_menu` VALUES ('04dccebb-903d-4be2-9dae-d5dcf5d90dff','c0d5f4a1-38c0-41ca-997e-a7be1b8ec69e','8a17edb7-e6a5-4efe-b374-bb286938c7e6','应用管理','app','Application','/auth-manage/Application',NULL,_binary '','/c0d5f4a1-38c0-41ca-997e-a7be1b8ec69e/04dccebb-903d-4be2-9dae-d5dcf5d90dff','/authManage/app',1,'system:app:manage','2024-05-10 15:23:01.000000','2024-06-06 10:32:58.359000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('0544c4c2-0cb9-452c-9aac-9d0e034c8d09','32b7b71c-3e28-4799-9635-eae940c3a8a9','8a17edb7-e6a5-4efe-b374-bb286938c7e6','数据概览','index','Documentation','/home/index','homepage',_binary '\0','/32b7b71c-3e28-4799-9635-eae940c3a8a9/0544c4c2-0cb9-452c-9aac-9d0e034c8d09','/index',0,'data:overview','2024-05-27 09:55:20.556000','2024-06-06 10:20:29.592000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('0e3c69b8-ef4e-4d95-93ce-c6a668de2c9d','d89b0597-65d4-4aa5-84b5-1a59a8b98cd7','8a17edb7-e6a5-4efe-b374-bb286938c7e6','实时访问','access','access','/realtimeAccess/index','visitorAnaly',_binary '\0','/d89b0597-65d4-4aa5-84b5-1a59a8b98cd7/0e3c69b8-ef4e-4d95-93ce-c6a668de2c9d','/realtime/access',1,'realtime:data','2024-05-27 10:11:32.947000','2024-06-06 10:21:27.082000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('173c8e2f-6fe0-4ea1-85e5-2b89fea17561','','8a17edb7-e6a5-4efe-b374-bb286938c7e6','事件分析','/mete','meta','Layout','summary',_binary '\0','/173c8e2f-6fe0-4ea1-85e5-2b89fea17561','/mete',19,NULL,'2024-05-20 17:32:40.310000','2024-05-30 16:55:07.517000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('17c6a595-29fd-4296-aa1e-6239139d5a3f','173c8e2f-6fe0-4ea1-85e5-2b89fea17561','8a17edb7-e6a5-4efe-b374-bb286938c7e6','日志查询','logAnalysis','logAnalysis','/analysis-modules/log-analysis/index',NULL,_binary '\0','/173c8e2f-6fe0-4ea1-85e5-2b89fea17561/17c6a595-29fd-4296-aa1e-6239139d5a3f','/mete/logAnalysis',3,'event:log:list','2024-05-20 17:38:52.487000','2024-06-11 11:32:33.839000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('19290015-35eb-4bd4-ae19-043026e85b3e','b624f257-16a0-4d9b-a031-a99f631cf3bc','8a17edb7-e6a5-4efe-b374-bb286938c7e6','地域分析','regional','regional','/visitor-analysis/regional-analysis',NULL,_binary '\0','/b624f257-16a0-4d9b-a031-a99f631cf3bc/19290015-35eb-4bd4-ae19-043026e85b3e','/visitorAnalysis/regional',2,'area:analysis','2024-05-20 16:52:54.658000','2024-06-06 10:24:28.257000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('1c5cd6bd-0515-4707-810a-c117f5db19be','9b668819-7165-4dd6-9817-26cb0a9ca8fc','8a17edb7-e6a5-4efe-b374-bb286938c7e6','活跃用户分析','activeUsers','activeUsers','/user-behavior/activeUsers/index',NULL,_binary '\0','/9b668819-7165-4dd6-9817-26cb0a9ca8fc/1c5cd6bd-0515-4707-810a-c117f5db19be','/userbehavior/activeUsers',2,'active:visitor:analysis','2024-05-20 17:27:23.252000','2024-06-06 10:27:27.990000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('23bf9f32-b11f-4587-bf1f-ff710cb6b669','','8a17edb7-e6a5-4efe-b374-bb286938c7e6','访问分析','/access','accessAll2','Layout','access',_binary '\0','/23bf9f32-b11f-4587-bf1f-ff710cb6b669','/access',15,NULL,'2024-05-20 17:12:14.534000','2024-07-12 14:13:22.055000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('278dda94-91f0-4bc0-a9c1-d1d19c556fb2','173c8e2f-6fe0-4ea1-85e5-2b89fea17561','8a17edb7-e6a5-4efe-b374-bb286938c7e6','我的书签 ','bookMark','bookMark','/analysis-modules/bookMark/index','',_binary '\0','/173c8e2f-6fe0-4ea1-85e5-2b89fea17561/278dda94-91f0-4bc0-a9c1-d1d19c556fb2','/mete/bookMark',4,'bookmark:list','2024-05-31 16:42:09.817000','2024-06-11 11:32:59.545000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('2a377033-caf2-46f6-89a9-ddd425ec92a3','80ecb923-ac28-4539-b24c-33300f934a01','8a17edb7-e6a5-4efe-b374-bb286938c7e6','退出页分析','exitpage','exitpage','/access-analysis/InterviewedPage/exitpage','',_binary '\0','/23bf9f32-b11f-4587-bf1f-ff710cb6b669/80ecb923-ac28-4539-b24c-33300f934a01/2a377033-caf2-46f6-89a9-ddd425ec92a3','/access/interviewdPage/exitpage',4,'exitpage:analysis','2024-05-20 17:19:14.392000','2024-06-06 10:26:15.725000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('2a9e6051-c553-4e23-9fdb-47d49bfa42bc','3459359f-2380-4154-ac79-040312b111fa','8a17edb7-e6a5-4efe-b374-bb286938c7e6','站外搜索','siteoutSearch','siteoutSearch','/access-analysis/searchTerm/siteoutSearch','',_binary '\0','/23bf9f32-b11f-4587-bf1f-ff710cb6b669/3459359f-2380-4154-ac79-040312b111fa/2a9e6051-c553-4e23-9fdb-47d49bfa42bc','/access/searchTerm/siteoutSearch',2,'outsitesearch:analysis','2024-05-20 17:22:35.812000','2024-06-06 10:27:05.935000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('2c0a30a2-b7d2-4dc2-8039-ae48feb1d532','80ecb923-ac28-4539-b24c-33300f934a01','8a17edb7-e6a5-4efe-b374-bb286938c7e6','受访页面分析','visitedPage','visitedPage','/access-analysis/InterviewedPage/visitedpage','',_binary '\0','/23bf9f32-b11f-4587-bf1f-ff710cb6b669/80ecb923-ac28-4539-b24c-33300f934a01/2c0a30a2-b7d2-4dc2-8039-ae48feb1d532','/access/interviewdPage/visitedPage',1,'visitpage:analysis','2024-05-20 17:16:14.060000','2024-06-06 10:25:42.953000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('30a6556d-3b66-4a8b-b720-4866761ad11b','','8a17edb7-e6a5-4efe-b374-bb286938c7e6','自定义SQL查询','/tabix/','','','summary',_binary '\0','/30a6556d-3b66-4a8b-b720-4866761ad11b','/mete/tabix/',20,'','2024-08-13 18:02:32.473000','2024-09-06 13:48:15.488000',_binary '');
INSERT INTO `sys_menu` VALUES ('32b7b71c-3e28-4799-9635-eae940c3a8a9','','8a17edb7-e6a5-4efe-b374-bb286938c7e6','数据概览','/','DocumentationAll','Layout','homepage',_binary '\0','/32b7b71c-3e28-4799-9635-eae940c3a8a9','/',1,NULL,'2024-05-23 17:02:42.365000','2024-05-30 16:19:42.123000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('3459359f-2380-4154-ac79-040312b111fa','23bf9f32-b11f-4587-bf1f-ff710cb6b669','8a17edb7-e6a5-4efe-b374-bb286938c7e6','搜索词','searchTerm','searchTerm','/access-analysis/searchTerm/index','',_binary '\0','/23bf9f32-b11f-4587-bf1f-ff710cb6b669/3459359f-2380-4154-ac79-040312b111fa','/access/searchTerm',2,NULL,'2024-05-20 17:20:12.574000','2024-05-30 16:33:17.206000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('3826843c-c260-454b-9144-99e862a714b0','c0d5f4a1-38c0-41ca-997e-a7be1b8ec69e','8a17edb7-e6a5-4efe-b374-bb286938c7e6','账号管理','user','user','/auth-manage/User',NULL,_binary '\0','/c0d5f4a1-38c0-41ca-997e-a7be1b8ec69e/3826843c-c260-454b-9144-99e862a714b0','/authManage/user',2,'system:account:manage','2024-05-10 15:23:01.000000','2024-06-06 10:33:08.782000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('3adcaa50-b1fc-46d7-a591-fabe73f63a2d','d5897265-d112-42b1-80d2-b0c7745b977e','8a17edb7-e6a5-4efe-b374-bb286938c7e6','数据汇总','summary','summary','/leader-cockpit/index','summary',_binary '\0','/d5897265-d112-42b1-80d2-b0c7745b977e/3adcaa50-b1fc-46d7-a591-fabe73f63a2d','/record/summary',1,'data:summary','2024-05-27 10:13:15.027000','2024-06-06 10:21:51.727000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('4243e54d-9540-4f26-8523-d8fe5c42bcb6','b624f257-16a0-4d9b-a031-a99f631cf3bc','8a17edb7-e6a5-4efe-b374-bb286938c7e6','新老访客','newoldVisitor','newoldVisitor','/visitor-analysis/newOld-visitor-analysis','',_binary '\0','/b624f257-16a0-4d9b-a031-a99f631cf3bc/4243e54d-9540-4f26-8523-d8fe5c42bcb6','/visitorAnalysis/newoldVisitor',1,'visitor:newold:analysis','2024-05-20 16:50:23.566000','2024-06-06 10:24:15.982000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('480ee98c-4479-4d08-907c-f1cdaaf48e74','173c8e2f-6fe0-4ea1-85e5-2b89fea17561','8a17edb7-e6a5-4efe-b374-bb286938c7e6','元数据管理','meteDate','meteDate','/meteData/index',NULL,_binary '\0','/173c8e2f-6fe0-4ea1-85e5-2b89fea17561/480ee98c-4479-4d08-907c-f1cdaaf48e74','/mete/meteDate',1,NULL,'2024-05-20 17:33:42.788000','2024-05-30 16:58:24.634000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('48899b2a-3f07-44d7-998a-2959d49706b4','83f403e7-ebad-4c3d-893e-301a21deb371','8a17edb7-e6a5-4efe-b374-bb286938c7e6','项目管理','appManage','appManage','/sys-manage/app-manage',NULL,_binary '\0','/83f403e7-ebad-4c3d-893e-301a21deb371/48899b2a-3f07-44d7-998a-2959d49706b4','/sysManage/appManage',1,'system:project:manage','2024-05-20 17:39:58.804000','2024-06-06 10:34:26.235000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('4b7bdb2c-8622-4526-8ebc-7a5a0ba72f7c','c0d5f4a1-38c0-41ca-997e-a7be1b8ec69e','8a17edb7-e6a5-4efe-b374-bb286938c7e6','角色管理','role','Role','/auth-manage/Role',NULL,_binary '\0','/c0d5f4a1-38c0-41ca-997e-a7be1b8ec69e/4b7bdb2c-8622-4526-8ebc-7a5a0ba72f7c','/authManage/role',3,'system:role:manage','2024-05-10 15:23:01.000000','2024-06-06 10:33:23.239000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('4c5e1f45-d2f4-4968-883b-7304aae84b63','5994fdc4-b9d1-445f-a763-5a347911d3e7','8a17edb7-e6a5-4efe-b374-bb286938c7e6','趋势分析','trend','trend','/visitor-analysis/trend-analysis/index','trend',_binary '\0','/5994fdc4-b9d1-445f-a763-5a347911d3e7/4c5e1f45-d2f4-4968-883b-7304aae84b63','/trendAnalysis/trend',1,'trend:analysis','2024-05-24 18:00:35.759000','2024-06-06 10:22:09.880000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('5679f02a-e493-4dce-8fbf-22807fd6f977','80ecb923-ac28-4539-b24c-33300f934a01','8a17edb7-e6a5-4efe-b374-bb286938c7e6','入口页分析','portalpage','portalpage','/access-analysis/InterviewedPage/portalpage','',_binary '\0','/23bf9f32-b11f-4587-bf1f-ff710cb6b669/80ecb923-ac28-4539-b24c-33300f934a01/5679f02a-e493-4dce-8fbf-22807fd6f977','/access/interviewdPage/portalpage',3,'entrypage:analysis','2024-05-20 17:18:39.047000','2024-06-06 10:26:02.285000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('5994fdc4-b9d1-445f-a763-5a347911d3e7','','8a17edb7-e6a5-4efe-b374-bb286938c7e6','趋势分析','/trendAnalysis','trendAll','Layout','trend',_binary '\0','/5994fdc4-b9d1-445f-a763-5a347911d3e7','/trendAnalysis',4,NULL,'2024-05-23 17:06:03.154000','2024-05-30 16:32:29.223000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('5efd4143-31fc-4149-9b26-5a95cbf5e4e0','80ecb923-ac28-4539-b24c-33300f934a01','8a17edb7-e6a5-4efe-b374-bb286938c7e6','结构化页面分析','treePage','treePage','/access-analysis/InterviewedPage/treePage','',_binary '\0','/23bf9f32-b11f-4587-bf1f-ff710cb6b669/80ecb923-ac28-4539-b24c-33300f934a01/5efd4143-31fc-4149-9b26-5a95cbf5e4e0','/access/interviewdPage/treePage',2,'visitpage:tree:analysis','2024-05-20 17:18:03.210000','2024-06-06 10:25:53.322000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('62be3147-bf98-44e4-94bb-fdfce7a4e200','173c8e2f-6fe0-4ea1-85e5-2b89fea17561','8a17edb7-e6a5-4efe-b374-bb286938c7e6','漏斗分析','funnelAnalysis','funnelAnalysis','/funnel-analysis/index','',_binary '\0','/173c8e2f-6fe0-4ea1-85e5-2b89fea17561/62be3147-bf98-44e4-94bb-fdfce7a4e200','/mete/funnelAnalysis',6,'','2024-06-17 15:44:43.703000','2024-06-17 15:46:51.236000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('6930665a-d226-4f4a-a7ab-d3cc3fd2fbc9','480ee98c-4479-4d08-907c-f1cdaaf48e74','8a17edb7-e6a5-4efe-b374-bb286938c7e6','用户属性','userAttribute','userAttribute','/meteData/user-prototype/index',NULL,_binary '\0','/173c8e2f-6fe0-4ea1-85e5-2b89fea17561/480ee98c-4479-4d08-907c-f1cdaaf48e74/6930665a-d226-4f4a-a7ab-d3cc3fd2fbc9','/mete/meteDate/userAttribute',3,'meta:user:property','2024-05-20 17:36:02.507000','2024-06-06 10:29:40.791000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('708e1223-7472-4a5d-bdfc-ed103ecfb5ba','9b668819-7165-4dd6-9817-26cb0a9ca8fc','8a17edb7-e6a5-4efe-b374-bb286938c7e6','流失/留存用户','retainedUsers','retainedUsers','/user-behavior/retainedUsers/index',NULL,_binary '\0','/9b668819-7165-4dd6-9817-26cb0a9ca8fc/708e1223-7472-4a5d-bdfc-ed103ecfb5ba','/userbehavior/retainedUsers',4,'visitor:remainorchurn:analysis','2024-05-20 17:28:28.268000','2024-06-06 10:28:48.691000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('725f4afb-5081-4e85-ac63-c4686ba37b0a','3459359f-2380-4154-ac79-040312b111fa','8a17edb7-e6a5-4efe-b374-bb286938c7e6','站内搜索','siteonSearch','siteonSearch','/access-analysis/searchTerm/siteonSearch','',_binary '\0','/23bf9f32-b11f-4587-bf1f-ff710cb6b669/3459359f-2380-4154-ac79-040312b111fa/725f4afb-5081-4e85-ac63-c4686ba37b0a','/access/searchTerm/siteonSearch',1,'internalsearch:analysis','2024-05-20 17:20:53.730000','2024-06-06 10:26:48.122000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('7d5eb00f-f5ab-489b-bc37-5a4802778455','b624f257-16a0-4d9b-a031-a99f631cf3bc','8a17edb7-e6a5-4efe-b374-bb286938c7e6','渠道分析','channel','channel','/visitor-analysis/channel-analysis/index',NULL,_binary '\0','/b624f257-16a0-4d9b-a031-a99f631cf3bc/7d5eb00f-f5ab-489b-bc37-5a4802778455','/visitorAnalysis/channel',4,'chanel:analysis','2024-05-20 17:01:19.868000','2024-06-06 10:24:56.460000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('80ecb923-ac28-4539-b24c-33300f934a01','23bf9f32-b11f-4587-bf1f-ff710cb6b669','8a17edb7-e6a5-4efe-b374-bb286938c7e6','受访页面','interviewdPage','interviewdPage','/access-analysis/InterviewedPage/index','',_binary '\0','/23bf9f32-b11f-4587-bf1f-ff710cb6b669/80ecb923-ac28-4539-b24c-33300f934a01','/access/interviewdPage',1,NULL,'2024-05-20 17:15:30.819000','2024-05-30 16:33:13.855000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('83f403e7-ebad-4c3d-893e-301a21deb371','','8a17edb7-e6a5-4efe-b374-bb286938c7e6','系统设置','/sysManage','sysManage','Layout','setting',_binary '\0','/83f403e7-ebad-4c3d-893e-301a21deb371','/sysManage',21,NULL,'2024-05-20 17:39:33.794000','2024-05-30 16:34:40.138000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('88f5a0ed-5290-44d3-b7e5-a87ca15a6b38','83f403e7-ebad-4c3d-893e-301a21deb371','8a17edb7-e6a5-4efe-b374-bb286938c7e6','日志汇总','sysLog','sysLog','/sys-manage/sys-log',NULL,_binary '\0','/83f403e7-ebad-4c3d-893e-301a21deb371/88f5a0ed-5290-44d3-b7e5-a87ca15a6b38','/sysManage/sysLog',3,'system:log:stat','2024-05-20 17:40:46.098000','2024-06-06 10:34:40.569000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('8aebf1c8-500d-49d6-a28b-f6cacee491a0','','8a17edb7-e6a5-4efe-b374-bb286938c7e6','App崩溃分析','/crashAnalysis','crashAnalysis','Layout','trend',_binary '\0','/8aebf1c8-500d-49d6-a28b-f6cacee491a0','/crashAnalysis',17,'','2024-07-12 14:06:54.885000','2024-07-16 10:33:00.220000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('91e4f1a5-ac74-4e65-aa52-79618cbe52a5','173c8e2f-6fe0-4ea1-85e5-2b89fea17561','8a17edb7-e6a5-4efe-b374-bb286938c7e6','数据统计','eventAnalysis','eventAnalysis','/analysis-modules/event-analysis/index',NULL,_binary '\0','/173c8e2f-6fe0-4ea1-85e5-2b89fea17561/91e4f1a5-ac74-4e65-aa52-79618cbe52a5','/mete/eventAnalysis',3,'event:data:statistics','2024-05-20 17:38:27.123000','2024-06-11 11:33:43.473000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('9b668819-7165-4dd6-9817-26cb0a9ca8fc','','8a17edb7-e6a5-4efe-b374-bb286938c7e6','用户分析','/userbehavior','userbehaviorALL','Layout','userBehavior',_binary '\0','/9b668819-7165-4dd6-9817-26cb0a9ca8fc','/userbehavior',16,NULL,'2024-05-20 17:24:42.749000','2024-07-12 14:13:28.461000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('9e829f94-3058-496f-9029-a5c0d3c99002','9b668819-7165-4dd6-9817-26cb0a9ca8fc','8a17edb7-e6a5-4efe-b374-bb286938c7e6','回流/沉默用户','silentUsers','silentUsers','/user-behavior/silentUsers/index',NULL,_binary '\0','/9b668819-7165-4dd6-9817-26cb0a9ca8fc/9e829f94-3058-496f-9029-a5c0d3c99002','/userbehavior/silentUsers',5,'visitor:revisitandsilent:analysis','2024-05-20 17:29:06.181000','2024-06-06 10:28:57.995000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('9e90a6a7-7431-4beb-ab71-2919e1fa80a0','480ee98c-4479-4d08-907c-f1cdaaf48e74','8a17edb7-e6a5-4efe-b374-bb286938c7e6','元事件','manage','manage','/meteData/manage/index',NULL,_binary '\0','/173c8e2f-6fe0-4ea1-85e5-2b89fea17561/480ee98c-4479-4d08-907c-f1cdaaf48e74/9e90a6a7-7431-4beb-ab71-2919e1fa80a0','/mete/meteDate/manage',1,'meta:event:manage','2024-05-20 17:34:35.072000','2024-06-06 10:29:21.506000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('ab8fd19b-14ee-469a-b92d-477eaf958a6b','b624f257-16a0-4d9b-a031-a99f631cf3bc','8a17edb7-e6a5-4efe-b374-bb286938c7e6','设备分析','equipment','equipment','/visitor-analysis/equipment-analysis/index',NULL,_binary '\0','/b624f257-16a0-4d9b-a031-a99f631cf3bc/ab8fd19b-14ee-469a-b92d-477eaf958a6b','/visitorAnalysis/equipment',5,'device:analysis','2024-05-20 17:03:00.073000','2024-06-06 10:25:06.317000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('b1042405-d2e9-49b7-8651-73e439341dc7','173c8e2f-6fe0-4ea1-85e5-2b89fea17561','8a17edb7-e6a5-4efe-b374-bb286938c7e6','自定义分析','customAnalysis','customAnalysis','/analysis-modules/custom-analysis/index','',_binary '\0','/173c8e2f-6fe0-4ea1-85e5-2b89fea17561/b1042405-d2e9-49b7-8651-73e439341dc7','/mete/customAnalysis',5,'event:custom:analysis','2024-05-31 16:48:38.655000','2024-06-11 11:33:06.903000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('b564caeb-3061-43f3-b437-1204ac577da5','480ee98c-4479-4d08-907c-f1cdaaf48e74','8a17edb7-e6a5-4efe-b374-bb286938c7e6','事件属性','eventAttribute','eventAttribute','/meteData/event-prototype/index',NULL,_binary '\0','/173c8e2f-6fe0-4ea1-85e5-2b89fea17561/480ee98c-4479-4d08-907c-f1cdaaf48e74/b564caeb-3061-43f3-b437-1204ac577da5','/mete/meteDate/eventAttribute',2,'meta:event:property','2024-05-20 17:37:53.285000','2024-06-06 10:29:30.020000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('b624f257-16a0-4d9b-a031-a99f631cf3bc','','8a17edb7-e6a5-4efe-b374-bb286938c7e6','访客分析','/visitorAnalysis','visitorAnalysis','Layout','visitor',_binary '\0','/b624f257-16a0-4d9b-a031-a99f631cf3bc','/visitorAnalysis',14,NULL,'2024-05-20 16:44:12.813000','2024-07-12 14:13:12.539000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('b9773686-a714-4ce2-b497-636ac5f8b0f8','9b668819-7165-4dd6-9817-26cb0a9ca8fc','8a17edb7-e6a5-4efe-b374-bb286938c7e6','忠诚度分析','loyaltyAnalysis','loyaltyAnalysis','/user-behavior/loyaltyAnalysis/index',NULL,_binary '\0','/9b668819-7165-4dd6-9817-26cb0a9ca8fc/b9773686-a714-4ce2-b497-636ac5f8b0f8','/userbehavior/loyaltyAnalysis',3,'visitor:loyalty:analysis','2024-05-20 17:27:53.607000','2024-06-06 10:28:39.654000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('c0d5f4a1-38c0-41ca-997e-a7be1b8ec69e','','8a17edb7-e6a5-4efe-b374-bb286938c7e6','权限管理','/authManage','authManage','Layout','setting',_binary '\0','/c0d5f4a1-38c0-41ca-997e-a7be1b8ec69e','/authManage',22,NULL,'2024-05-20 14:15:42.910000','2024-05-30 16:34:56.472000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('cc426adc-45bd-4d94-9586-7d47bee1b834','83f403e7-ebad-4c3d-893e-301a21deb371','8a17edb7-e6a5-4efe-b374-bb286938c7e6','全局设置','globalSetting','globalSetting','/sys-manage/global-setting',NULL,_binary '\0','/83f403e7-ebad-4c3d-893e-301a21deb371/cc426adc-45bd-4d94-9586-7d47bee1b834','/sysManage/globalSetting',2,'system:global:setting','2024-05-20 17:40:23.619000','2024-06-06 10:34:33.177000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('d107bc23-09cc-4cbe-87e9-1010e2cd3c1f','8aebf1c8-500d-49d6-a28b-f6cacee491a0','8a17edb7-e6a5-4efe-b374-bb286938c7e6','App崩溃分析','crash','crash','/collapse-analysis/index','',_binary '\0','/8aebf1c8-500d-49d6-a28b-f6cacee491a0/d107bc23-09cc-4cbe-87e9-1010e2cd3c1f','/crashAnalysis/crash',1,'crash:analysis','2024-07-12 14:09:11.043000','2024-07-16 10:33:41.537000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('d5897265-d112-42b1-80d2-b0c7745b977e','','8a17edb7-e6a5-4efe-b374-bb286938c7e6','数据汇总','/record','summaryAll','Layout','summary',_binary '\0','/d5897265-d112-42b1-80d2-b0c7745b977e','/record',3,NULL,'2024-05-23 17:05:36.936000','2024-05-30 16:32:18.523000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('d6179fde-1efa-47e5-ae64-c2bd7e85c964','c0d5f4a1-38c0-41ca-997e-a7be1b8ec69e','8a17edb7-e6a5-4efe-b374-bb286938c7e6','菜单管理','menu','Menu','/auth-manage/Menu',NULL,_binary '\0','/c0d5f4a1-38c0-41ca-997e-a7be1b8ec69e/d6179fde-1efa-47e5-ae64-c2bd7e85c964','/authManage/menu',4,'system:menu:manage','2024-05-10 15:23:01.000000','2024-06-06 10:33:45.648000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('d89b0597-65d4-4aa5-84b5-1a59a8b98cd7','','8a17edb7-e6a5-4efe-b374-bb286938c7e6','实时访问','/realtime','accessAll','Layout','visitorAnaly',_binary '\0','/d89b0597-65d4-4aa5-84b5-1a59a8b98cd7','/realtime',2,NULL,'2024-05-23 17:04:11.744000','2024-05-30 16:31:59.031000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('fcfe8871-f31f-4063-b827-33d54b30ae2f','b624f257-16a0-4d9b-a031-a99f631cf3bc','8a17edb7-e6a5-4efe-b374-bb286938c7e6','来源网站','sourceWeb','sourceWeb','/visitor-analysis/sourceWeb-analysis',NULL,_binary '\0','/b624f257-16a0-4d9b-a031-a99f631cf3bc/fcfe8871-f31f-4063-b827-33d54b30ae2f','/visitorAnalysis/sourceWeb',3,'sourcesite:analysis','2024-05-20 16:59:02.787000','2024-06-06 10:24:43.247000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('150e84f4-9c2a-430f-b1b6-b70a6cff6caf','88e8eac9-f0b8-49a8-9dc6-c28ce7540505','8a17edb7-e6a5-4efe-b374-bb286938c7e6','分群列表','list','list','/ups/usergroup/group-list.vue','',_binary '','/b9f766b5-5ea6-4ff3-b405-f2039b833752/88e8eac9-f0b8-49a8-9dc6-c28ce7540505/150e84f4-9c2a-430f-b1b6-b70a6cff6caf','/ups/userGroup/list',0,'','2024-10-21 17:46:05.129000','2025-03-13 15:34:25.580000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('1af0a483-a209-41f7-88ef-2572c6d8fa78','1b7383ed-2e92-4cc3-a021-4fb5799b0abc','8a17edb7-e6a5-4efe-b374-bb286938c7e6','画像列表','list','list','/ups/userPortrait/portrait-list.vue','',_binary '','/b9f766b5-5ea6-4ff3-b405-f2039b833752/1b7383ed-2e92-4cc3-a021-4fb5799b0abc/1af0a483-a209-41f7-88ef-2572c6d8fa78','/ups/userportrait/list',0,'','2024-10-30 10:53:10.210000','2024-11-29 10:10:20.626000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('1b7383ed-2e92-4cc3-a021-4fb5799b0abc','b9f766b5-5ea6-4ff3-b405-f2039b833752','8a17edb7-e6a5-4efe-b374-bb286938c7e6','用户群画像','userportrait','userportrait','/ups/userPortrait/index','',_binary '\0','/b9f766b5-5ea6-4ff3-b405-f2039b833752/1b7383ed-2e92-4cc3-a021-4fb5799b0abc','/ups/userportrait',5,'','2024-10-30 10:34:31.398000','2025-01-13 11:38:37.026000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('1feb6262-6272-4927-931d-184617f849cc','4ed0a484-2119-413a-bfbf-4c3932d2b1e2','8a17edb7-e6a5-4efe-b374-bb286938c7e6','标签规则','create','create','/ups/userTag/tag-creator.vue','',_binary '','/b9f766b5-5ea6-4ff3-b405-f2039b833752/4ed0a484-2119-413a-bfbf-4c3932d2b1e2/1feb6262-6272-4927-931d-184617f849cc','/ups/userTag/create',0,'','2024-10-18 17:23:03.655000','2025-03-13 15:33:43.810000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('236727d7-7045-4eea-99ce-33dcf5feda9f','88e8eac9-f0b8-49a8-9dc6-c28ce7540505','8a17edb7-e6a5-4efe-b374-bb286938c7e6','分群规则','creator','creator','/ups/usergroup/group-creator.vue','',_binary '','/b9f766b5-5ea6-4ff3-b405-f2039b833752/88e8eac9-f0b8-49a8-9dc6-c28ce7540505/236727d7-7045-4eea-99ce-33dcf5feda9f','/ups/userGroup/creator',0,'','2024-10-21 18:00:15.344000','2025-03-13 15:34:39.276000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('3bc72856-682b-4a53-9043-4886d394e2cb','1b7383ed-2e92-4cc3-a021-4fb5799b0abc','8a17edb7-e6a5-4efe-b374-bb286938c7e6','群画像分析','analyze','analyze','/ups/userPortrait/portrait-analyze.vue','',_binary '','/b9f766b5-5ea6-4ff3-b405-f2039b833752/1b7383ed-2e92-4cc3-a021-4fb5799b0abc/3bc72856-682b-4a53-9043-4886d394e2cb','/ups/userportrait/analyze',0,'','2024-10-30 18:17:19.707000','2024-11-29 10:10:39.582000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('4ed0a484-2119-413a-bfbf-4c3932d2b1e2','b9f766b5-5ea6-4ff3-b405-f2039b833752','8a17edb7-e6a5-4efe-b374-bb286938c7e6','用户标签','userTag','userTag','/ups/userTag/index','',_binary '\0','/b9f766b5-5ea6-4ff3-b405-f2039b833752/4ed0a484-2119-413a-bfbf-4c3932d2b1e2','/ups/userTag',2,'','2024-10-12 10:27:47.526000','2025-03-13 15:33:03.057000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('88e8eac9-f0b8-49a8-9dc6-c28ce7540505','b9f766b5-5ea6-4ff3-b405-f2039b833752','8a17edb7-e6a5-4efe-b374-bb286938c7e6','用户分群','userGroup','userGroup','/ups/usergroup/index','',_binary '\0','/b9f766b5-5ea6-4ff3-b405-f2039b833752/88e8eac9-f0b8-49a8-9dc6-c28ce7540505','/ups/userGroup',3,'','2024-10-21 16:04:57.780000','2025-01-13 11:43:13.740000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('8b84758a-b642-4c10-a0ba-64081d790887','b9f766b5-5ea6-4ff3-b405-f2039b833752','8a17edb7-e6a5-4efe-b374-bb286938c7e6','标签分类','tagCategory','tagCategory','/ups/userTag/category/index','',_binary '\0','/b9f766b5-5ea6-4ff3-b405-f2039b833752/8b84758a-b642-4c10-a0ba-64081d790887','/ups/tagCategory',1,'','2024-10-12 10:37:45.192000','2025-01-13 11:42:56.728000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('8d11f72f-4c0b-4923-8838-5395ad504898','4ed0a484-2119-413a-bfbf-4c3932d2b1e2','8a17edb7-e6a5-4efe-b374-bb286938c7e6','标签列表','list','list','/ups/userTag/tag-list.vue','',_binary '','/b9f766b5-5ea6-4ff3-b405-f2039b833752/4ed0a484-2119-413a-bfbf-4c3932d2b1e2/8d11f72f-4c0b-4923-8838-5395ad504898','/ups/userTag/list',0,'','2024-11-26 16:26:22.152000','2025-03-13 15:37:12.215000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('b9f766b5-5ea6-4ff3-b405-f2039b833752','','8a17edb7-e6a5-4efe-b374-bb286938c7e6','用户画像管理','/ups','ups','Layout','visitor',_binary '\0','/b9f766b5-5ea6-4ff3-b405-f2039b833752','/ups',20,'','2024-10-12 10:19:56.538000','2025-02-11 10:03:54.038000',_binary '\0');
INSERT INTO `sys_menu` VALUES ('d3d31938-7159-4f5b-a8bc-ee90bb6f8b23','b9f766b5-5ea6-4ff3-b405-f2039b833752','8a17edb7-e6a5-4efe-b374-bb286938c7e6','个人画像','personalPortrait','personalPortrait','/ups/personalPortrait/index','',_binary '\0','/b9f766b5-5ea6-4ff3-b405-f2039b833752/d3d31938-7159-4f5b-a8bc-ee90bb6f8b23','/ups/personalPortrait',4,'','2024-12-18 10:17:00.315000',NULL,_binary '\0');
UNLOCK TABLES;


CREATE TABLE IF NOT EXISTS `sys_operrecord` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键',
  `action` varchar(4000) DEFAULT NULL COMMENT '操作动作',
  `opertime` datetime(6) DEFAULT NULL COMMENT '操作时间',
  `user` varchar(255) DEFAULT NULL COMMENT '操作用户',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 ROW_FORMAT=DYNAMIC COMMENT='操作记录表';



CREATE TABLE IF NOT EXISTS `sys_relation` (
  `master_id` varchar(36) NOT NULL COMMENT '主表主键（菜单、用户等）',
  `relation_id` varchar(36) NOT NULL COMMENT '关联表主键（角色等）',
  `type` varchar(20) DEFAULT NULL COMMENT '类型（Menu_Role、User_Role等）',
  PRIMARY KEY (`master_id`,`relation_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 ROW_FORMAT=DYNAMIC COMMENT='权限数据关系表';


LOCK TABLES `sys_relation` WRITE;
INSERT INTO `sys_relation` VALUES ('00851690-cdc0-4702-a153-fea656d207a3','efc3ab9c-91c7-4144-aa34-2b3064a7c583','User_Role');
INSERT INTO `sys_relation` VALUES ('0544c4c2-0cb9-452c-9aac-9d0e034c8d09','642638f6-3958-4e33-960e-2893777903fb','Menu_Role');
INSERT INTO `sys_relation` VALUES ('0544c4c2-0cb9-452c-9aac-9d0e034c8d09','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('0544c4c2-0cb9-452c-9aac-9d0e034c8d09','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('0e3c69b8-ef4e-4d95-93ce-c6a668de2c9d','642638f6-3958-4e33-960e-2893777903fb','Menu_Role');
INSERT INTO `sys_relation` VALUES ('0e3c69b8-ef4e-4d95-93ce-c6a668de2c9d','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('0e3c69b8-ef4e-4d95-93ce-c6a668de2c9d','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('173c8e2f-6fe0-4ea1-85e5-2b89fea17561','642638f6-3958-4e33-960e-2893777903fb','Menu_Role');
INSERT INTO `sys_relation` VALUES ('173c8e2f-6fe0-4ea1-85e5-2b89fea17561','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('173c8e2f-6fe0-4ea1-85e5-2b89fea17561','8b18b833-ab90-4896-a0c6-e3c87652d247','Menu_Role');
INSERT INTO `sys_relation` VALUES ('173c8e2f-6fe0-4ea1-85e5-2b89fea17561','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('17c6a595-29fd-4296-aa1e-6239139d5a3f','642638f6-3958-4e33-960e-2893777903fb','Menu_Role');
INSERT INTO `sys_relation` VALUES ('17c6a595-29fd-4296-aa1e-6239139d5a3f','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('17c6a595-29fd-4296-aa1e-6239139d5a3f','8b18b833-ab90-4896-a0c6-e3c87652d247','Menu_Role');
INSERT INTO `sys_relation` VALUES ('17c6a595-29fd-4296-aa1e-6239139d5a3f','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('19290015-35eb-4bd4-ae19-043026e85b3e','642638f6-3958-4e33-960e-2893777903fb','Menu_Role');
INSERT INTO `sys_relation` VALUES ('19290015-35eb-4bd4-ae19-043026e85b3e','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('19290015-35eb-4bd4-ae19-043026e85b3e','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('1c5cd6bd-0515-4707-810a-c117f5db19be','642638f6-3958-4e33-960e-2893777903fb','Menu_Role');
INSERT INTO `sys_relation` VALUES ('1c5cd6bd-0515-4707-810a-c117f5db19be','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('1c5cd6bd-0515-4707-810a-c117f5db19be','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('23bf9f32-b11f-4587-bf1f-ff710cb6b669','642638f6-3958-4e33-960e-2893777903fb','Menu_Role');
INSERT INTO `sys_relation` VALUES ('23bf9f32-b11f-4587-bf1f-ff710cb6b669','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('23bf9f32-b11f-4587-bf1f-ff710cb6b669','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('278dda94-91f0-4bc0-a9c1-d1d19c556fb2','642638f6-3958-4e33-960e-2893777903fb','Menu_Role');
INSERT INTO `sys_relation` VALUES ('278dda94-91f0-4bc0-a9c1-d1d19c556fb2','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('278dda94-91f0-4bc0-a9c1-d1d19c556fb2','8b18b833-ab90-4896-a0c6-e3c87652d247','Menu_Role');
INSERT INTO `sys_relation` VALUES ('278dda94-91f0-4bc0-a9c1-d1d19c556fb2','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('2a377033-caf2-46f6-89a9-ddd425ec92a3','642638f6-3958-4e33-960e-2893777903fb','Menu_Role');
INSERT INTO `sys_relation` VALUES ('2a377033-caf2-46f6-89a9-ddd425ec92a3','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('2a377033-caf2-46f6-89a9-ddd425ec92a3','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('2a9e6051-c553-4e23-9fdb-47d49bfa42bc','642638f6-3958-4e33-960e-2893777903fb','Menu_Role');
INSERT INTO `sys_relation` VALUES ('2a9e6051-c553-4e23-9fdb-47d49bfa42bc','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('2a9e6051-c553-4e23-9fdb-47d49bfa42bc','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('2c0a30a2-b7d2-4dc2-8039-ae48feb1d532','642638f6-3958-4e33-960e-2893777903fb','Menu_Role');
INSERT INTO `sys_relation` VALUES ('2c0a30a2-b7d2-4dc2-8039-ae48feb1d532','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('2c0a30a2-b7d2-4dc2-8039-ae48feb1d532','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('32b7b71c-3e28-4799-9635-eae940c3a8a9','642638f6-3958-4e33-960e-2893777903fb','Menu_Role');
INSERT INTO `sys_relation` VALUES ('32b7b71c-3e28-4799-9635-eae940c3a8a9','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('32b7b71c-3e28-4799-9635-eae940c3a8a9','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('3459359f-2380-4154-ac79-040312b111fa','642638f6-3958-4e33-960e-2893777903fb','Menu_Role');
INSERT INTO `sys_relation` VALUES ('3459359f-2380-4154-ac79-040312b111fa','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('3459359f-2380-4154-ac79-040312b111fa','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('3826843c-c260-454b-9144-99e862a714b0','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('3adcaa50-b1fc-46d7-a591-fabe73f63a2d','642638f6-3958-4e33-960e-2893777903fb','Menu_Role');
INSERT INTO `sys_relation` VALUES ('3adcaa50-b1fc-46d7-a591-fabe73f63a2d','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('3adcaa50-b1fc-46d7-a591-fabe73f63a2d','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('4243e54d-9540-4f26-8523-d8fe5c42bcb6','642638f6-3958-4e33-960e-2893777903fb','Menu_Role');
INSERT INTO `sys_relation` VALUES ('4243e54d-9540-4f26-8523-d8fe5c42bcb6','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('4243e54d-9540-4f26-8523-d8fe5c42bcb6','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('480ee98c-4479-4d08-907c-f1cdaaf48e74','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('480ee98c-4479-4d08-907c-f1cdaaf48e74','8b18b833-ab90-4896-a0c6-e3c87652d247','Menu_Role');
INSERT INTO `sys_relation` VALUES ('480ee98c-4479-4d08-907c-f1cdaaf48e74','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('48899b2a-3f07-44d7-998a-2959d49706b4','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('48899b2a-3f07-44d7-998a-2959d49706b4','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('4c5e1f45-d2f4-4968-883b-7304aae84b63','642638f6-3958-4e33-960e-2893777903fb','Menu_Role');
INSERT INTO `sys_relation` VALUES ('4c5e1f45-d2f4-4968-883b-7304aae84b63','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('4c5e1f45-d2f4-4968-883b-7304aae84b63','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('5679f02a-e493-4dce-8fbf-22807fd6f977','642638f6-3958-4e33-960e-2893777903fb','Menu_Role');
INSERT INTO `sys_relation` VALUES ('5679f02a-e493-4dce-8fbf-22807fd6f977','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('5679f02a-e493-4dce-8fbf-22807fd6f977','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('5994fdc4-b9d1-445f-a763-5a347911d3e7','642638f6-3958-4e33-960e-2893777903fb','Menu_Role');
INSERT INTO `sys_relation` VALUES ('5994fdc4-b9d1-445f-a763-5a347911d3e7','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('5994fdc4-b9d1-445f-a763-5a347911d3e7','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('5efd4143-31fc-4149-9b26-5a95cbf5e4e0','642638f6-3958-4e33-960e-2893777903fb','Menu_Role');
INSERT INTO `sys_relation` VALUES ('5efd4143-31fc-4149-9b26-5a95cbf5e4e0','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('5efd4143-31fc-4149-9b26-5a95cbf5e4e0','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('6930665a-d226-4f4a-a7ab-d3cc3fd2fbc9','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('6930665a-d226-4f4a-a7ab-d3cc3fd2fbc9','8b18b833-ab90-4896-a0c6-e3c87652d247','Menu_Role');
INSERT INTO `sys_relation` VALUES ('6930665a-d226-4f4a-a7ab-d3cc3fd2fbc9','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('708e1223-7472-4a5d-bdfc-ed103ecfb5ba','642638f6-3958-4e33-960e-2893777903fb','Menu_Role');
INSERT INTO `sys_relation` VALUES ('708e1223-7472-4a5d-bdfc-ed103ecfb5ba','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('708e1223-7472-4a5d-bdfc-ed103ecfb5ba','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('725f4afb-5081-4e85-ac63-c4686ba37b0a','642638f6-3958-4e33-960e-2893777903fb','Menu_Role');
INSERT INTO `sys_relation` VALUES ('725f4afb-5081-4e85-ac63-c4686ba37b0a','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('725f4afb-5081-4e85-ac63-c4686ba37b0a','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('7d5eb00f-f5ab-489b-bc37-5a4802778455','642638f6-3958-4e33-960e-2893777903fb','Menu_Role');
INSERT INTO `sys_relation` VALUES ('7d5eb00f-f5ab-489b-bc37-5a4802778455','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('7d5eb00f-f5ab-489b-bc37-5a4802778455','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('80ecb923-ac28-4539-b24c-33300f934a01','642638f6-3958-4e33-960e-2893777903fb','Menu_Role');
INSERT INTO `sys_relation` VALUES ('80ecb923-ac28-4539-b24c-33300f934a01','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('80ecb923-ac28-4539-b24c-33300f934a01','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('83f403e7-ebad-4c3d-893e-301a21deb371','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('83f403e7-ebad-4c3d-893e-301a21deb371','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('88f5a0ed-5290-44d3-b7e5-a87ca15a6b38','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('8aebf1c8-500d-49d6-a28b-f6cacee491a0','642638f6-3958-4e33-960e-2893777903fb','Menu_Role');
INSERT INTO `sys_relation` VALUES ('8aebf1c8-500d-49d6-a28b-f6cacee491a0','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('8aebf1c8-500d-49d6-a28b-f6cacee491a0','8b18b833-ab90-4896-a0c6-e3c87652d247','Menu_Role');
INSERT INTO `sys_relation` VALUES ('8aebf1c8-500d-49d6-a28b-f6cacee491a0','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('91e4f1a5-ac74-4e65-aa52-79618cbe52a5','642638f6-3958-4e33-960e-2893777903fb','Menu_Role');
INSERT INTO `sys_relation` VALUES ('91e4f1a5-ac74-4e65-aa52-79618cbe52a5','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('91e4f1a5-ac74-4e65-aa52-79618cbe52a5','8b18b833-ab90-4896-a0c6-e3c87652d247','Menu_Role');
INSERT INTO `sys_relation` VALUES ('91e4f1a5-ac74-4e65-aa52-79618cbe52a5','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('9b668819-7165-4dd6-9817-26cb0a9ca8fc','642638f6-3958-4e33-960e-2893777903fb','Menu_Role');
INSERT INTO `sys_relation` VALUES ('9b668819-7165-4dd6-9817-26cb0a9ca8fc','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('9b668819-7165-4dd6-9817-26cb0a9ca8fc','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('9e829f94-3058-496f-9029-a5c0d3c99002','642638f6-3958-4e33-960e-2893777903fb','Menu_Role');
INSERT INTO `sys_relation` VALUES ('9e829f94-3058-496f-9029-a5c0d3c99002','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('9e829f94-3058-496f-9029-a5c0d3c99002','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('9e90a6a7-7431-4beb-ab71-2919e1fa80a0','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('9e90a6a7-7431-4beb-ab71-2919e1fa80a0','8b18b833-ab90-4896-a0c6-e3c87652d247','Menu_Role');
INSERT INTO `sys_relation` VALUES ('9e90a6a7-7431-4beb-ab71-2919e1fa80a0','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('ab8fd19b-14ee-469a-b92d-477eaf958a6b','642638f6-3958-4e33-960e-2893777903fb','Menu_Role');
INSERT INTO `sys_relation` VALUES ('ab8fd19b-14ee-469a-b92d-477eaf958a6b','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('ab8fd19b-14ee-469a-b92d-477eaf958a6b','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('b1042405-d2e9-49b7-8651-73e439341dc7','642638f6-3958-4e33-960e-2893777903fb','Menu_Role');
INSERT INTO `sys_relation` VALUES ('b1042405-d2e9-49b7-8651-73e439341dc7','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('b1042405-d2e9-49b7-8651-73e439341dc7','8b18b833-ab90-4896-a0c6-e3c87652d247','Menu_Role');
INSERT INTO `sys_relation` VALUES ('b1042405-d2e9-49b7-8651-73e439341dc7','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('b564caeb-3061-43f3-b437-1204ac577da5','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('b564caeb-3061-43f3-b437-1204ac577da5','8b18b833-ab90-4896-a0c6-e3c87652d247','Menu_Role');
INSERT INTO `sys_relation` VALUES ('b564caeb-3061-43f3-b437-1204ac577da5','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('b624f257-16a0-4d9b-a031-a99f631cf3bc','642638f6-3958-4e33-960e-2893777903fb','Menu_Role');
INSERT INTO `sys_relation` VALUES ('b624f257-16a0-4d9b-a031-a99f631cf3bc','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('b624f257-16a0-4d9b-a031-a99f631cf3bc','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('b9773686-a714-4ce2-b497-636ac5f8b0f8','642638f6-3958-4e33-960e-2893777903fb','Menu_Role');
INSERT INTO `sys_relation` VALUES ('b9773686-a714-4ce2-b497-636ac5f8b0f8','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('b9773686-a714-4ce2-b497-636ac5f8b0f8','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('c0d5f4a1-38c0-41ca-997e-a7be1b8ec69e','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('cc426adc-45bd-4d94-9586-7d47bee1b834','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('d107bc23-09cc-4cbe-87e9-1010e2cd3c1f','642638f6-3958-4e33-960e-2893777903fb','Menu_Role');
INSERT INTO `sys_relation` VALUES ('d107bc23-09cc-4cbe-87e9-1010e2cd3c1f','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('d107bc23-09cc-4cbe-87e9-1010e2cd3c1f','8b18b833-ab90-4896-a0c6-e3c87652d247','Menu_Role');
INSERT INTO `sys_relation` VALUES ('d107bc23-09cc-4cbe-87e9-1010e2cd3c1f','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('d5897265-d112-42b1-80d2-b0c7745b977e','642638f6-3958-4e33-960e-2893777903fb','Menu_Role');
INSERT INTO `sys_relation` VALUES ('d5897265-d112-42b1-80d2-b0c7745b977e','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('d5897265-d112-42b1-80d2-b0c7745b977e','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('d89b0597-65d4-4aa5-84b5-1a59a8b98cd7','642638f6-3958-4e33-960e-2893777903fb','Menu_Role');
INSERT INTO `sys_relation` VALUES ('d89b0597-65d4-4aa5-84b5-1a59a8b98cd7','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('d89b0597-65d4-4aa5-84b5-1a59a8b98cd7','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('fcfe8871-f31f-4063-b827-33d54b30ae2f','642638f6-3958-4e33-960e-2893777903fb','Menu_Role');
INSERT INTO `sys_relation` VALUES ('fcfe8871-f31f-4063-b827-33d54b30ae2f','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('fcfe8871-f31f-4063-b827-33d54b30ae2f','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('30a6556d-3b66-4a8b-b720-4866761ad11b','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('30a6556d-3b66-4a8b-b720-4866761ad11b','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('62be3147-bf98-44e4-94bb-fdfce7a4e200','642638f6-3958-4e33-960e-2893777903fb','Menu_Role');
INSERT INTO `sys_relation` VALUES ('62be3147-bf98-44e4-94bb-fdfce7a4e200','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('62be3147-bf98-44e4-94bb-fdfce7a4e200','8b18b833-ab90-4896-a0c6-e3c87652d247','Menu_Role');
INSERT INTO `sys_relation` VALUES ('62be3147-bf98-44e4-94bb-fdfce7a4e200','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('150e84f4-9c2a-430f-b1b6-b70a6cff6caf','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('150e84f4-9c2a-430f-b1b6-b70a6cff6caf','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('1af0a483-a209-41f7-88ef-2572c6d8fa78','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('1af0a483-a209-41f7-88ef-2572c6d8fa78','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('1b7383ed-2e92-4cc3-a021-4fb5799b0abc','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('1b7383ed-2e92-4cc3-a021-4fb5799b0abc','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('1feb6262-6272-4927-931d-184617f849cc','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('1feb6262-6272-4927-931d-184617f849cc','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('236727d7-7045-4eea-99ce-33dcf5feda9f','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('236727d7-7045-4eea-99ce-33dcf5feda9f','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('3bc72856-682b-4a53-9043-4886d394e2cb','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('3bc72856-682b-4a53-9043-4886d394e2cb','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('4ed0a484-2119-413a-bfbf-4c3932d2b1e2','642638f6-3958-4e33-960e-2893777903fb','Menu_Role');
INSERT INTO `sys_relation` VALUES ('4ed0a484-2119-413a-bfbf-4c3932d2b1e2','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('4ed0a484-2119-413a-bfbf-4c3932d2b1e2','8b18b833-ab90-4896-a0c6-e3c87652d247','Menu_Role');
INSERT INTO `sys_relation` VALUES ('4ed0a484-2119-413a-bfbf-4c3932d2b1e2','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('88e8eac9-f0b8-49a8-9dc6-c28ce7540505','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('88e8eac9-f0b8-49a8-9dc6-c28ce7540505','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('8b84758a-b642-4c10-a0ba-64081d790887','642638f6-3958-4e33-960e-2893777903fb','Menu_Role');
INSERT INTO `sys_relation` VALUES ('8b84758a-b642-4c10-a0ba-64081d790887','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('8b84758a-b642-4c10-a0ba-64081d790887','8b18b833-ab90-4896-a0c6-e3c87652d247','Menu_Role');
INSERT INTO `sys_relation` VALUES ('8b84758a-b642-4c10-a0ba-64081d790887','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('8d11f72f-4c0b-4923-8838-5395ad504898','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('8d11f72f-4c0b-4923-8838-5395ad504898','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('b9f766b5-5ea6-4ff3-b405-f2039b833752','642638f6-3958-4e33-960e-2893777903fb','Menu_Role');
INSERT INTO `sys_relation` VALUES ('b9f766b5-5ea6-4ff3-b405-f2039b833752','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('b9f766b5-5ea6-4ff3-b405-f2039b833752','8b18b833-ab90-4896-a0c6-e3c87652d247','Menu_Role');
INSERT INTO `sys_relation` VALUES ('b9f766b5-5ea6-4ff3-b405-f2039b833752','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
INSERT INTO `sys_relation` VALUES ('d3d31938-7159-4f5b-a8bc-ee90bb6f8b23','642638f6-3958-4e33-960e-2893777903fb','Menu_Role');
INSERT INTO `sys_relation` VALUES ('d3d31938-7159-4f5b-a8bc-ee90bb6f8b23','64bbf725-1ec5-4f58-a279-78d67d7cda31','Menu_Role');
INSERT INTO `sys_relation` VALUES ('d3d31938-7159-4f5b-a8bc-ee90bb6f8b23','8b18b833-ab90-4896-a0c6-e3c87652d247','Menu_Role');
INSERT INTO `sys_relation` VALUES ('d3d31938-7159-4f5b-a8bc-ee90bb6f8b23','efc3ab9c-91c7-4144-aa34-2b3064a7c583','Menu_Role');
UNLOCK TABLES;


CREATE TABLE IF NOT EXISTS `sys_role` (
  `role_id` varchar(36) NOT NULL COMMENT '主键',
  `role_name` varchar(255) DEFAULT NULL COMMENT '角色名',
  `display_name` varchar(255) DEFAULT NULL COMMENT '显示名',
  `order_number` int DEFAULT NULL COMMENT '排序号',
  `createtime` datetime(6) DEFAULT NULL COMMENT '创建时间',
  `modifytime` datetime(6) DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`role_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 ROW_FORMAT=DYNAMIC COMMENT='角色信息表';


LOCK TABLES `sys_role` WRITE;
INSERT INTO `sys_role` VALUES ('642638f6-3958-4e33-960e-2893777903fb','dataview','数据查看',3,'2024-05-13 10:50:24.425000','2024-06-05 11:47:36.434000'),('64bbf725-1ec5-4f58-a279-78d67d7cda31','appmanage','项目管理员',1,'2024-05-13 10:48:02.897000','2024-06-05 11:47:24.064000'),('8b18b833-ab90-4896-a0c6-e3c87652d247','metadatamanage','元数据管理',2,'2024-05-13 10:49:23.206000','2024-06-05 11:47:30.255000'),('efc3ab9c-91c7-4144-aa34-2b3064a7c583','sysadmin','系统管理员',0,'2024-05-20 14:16:48.427000',NULL);
UNLOCK TABLES;


CREATE TABLE IF NOT EXISTS `sys_user` (
  `user_id` varchar(36) NOT NULL COMMENT '主键',
  `user_name` varchar(255) DEFAULT NULL COMMENT '账号',
  `display_name` varchar(255) DEFAULT NULL COMMENT '显示名',
  `password` varchar(255) DEFAULT NULL COMMENT '密码',
  `createuser` varchar(255) DEFAULT NULL COMMENT '创建人',
  `createtime` datetime(6) DEFAULT NULL COMMENT '创建时间',
  `modifyuser` varchar(255) DEFAULT NULL COMMENT '修改人',
  `modifytime` datetime(6) DEFAULT NULL COMMENT '修改时间',
  `lastlogintime` datetime(6) DEFAULT NULL COMMENT '最新登录时间',
  PRIMARY KEY (`user_id`) USING BTREE,
  KEY `i_user_name` (`user_name`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 ROW_FORMAT=DYNAMIC COMMENT='用户信息表';


LOCK TABLES `sys_user` WRITE;
INSERT INTO `sys_user` VALUES ('00851690-cdc0-4702-a153-fea656d207a3','admin','管理员','$2a$10$6bdwCqDF348m1v1QsnteHuNalhKUEHBCJ8duZ1Yv8E1ur5fCYQfkS',NULL,'2024-05-10 15:22:46.000000',NULL,'2024-05-30 13:50:16.912000',NULL),('3dbb17ba-d9a8-46a7-a86d-e33aa972b8d4','test','test','$2a$10$MjKpyU.LZBlxq9oDK525vuWA.EQcNvoaljLTJSIsEAGlfslF/NwoC',NULL,'2024-06-12 11:11:57.420000',NULL,'2024-06-12 11:12:13.774000',NULL),('f57cfab7-5aaf-4b5e-96e2-706ae08c55c5','clklog','clklog','$2a$10$nUSndaWG9ky6KC75..Av.OmNIEeg2eEbx7jlwZOyQJaBQ6C7h6G3G',NULL,'2024-05-30 10:38:58.733000',NULL,'2024-05-30 10:39:41.359000',NULL);
UNLOCK TABLES;


CREATE TABLE IF NOT EXISTS `sys_user_project_role` (
  `id` varchar(36) NOT NULL COMMENT '主键',
  `user_id` varchar(36) DEFAULT NULL COMMENT '用户主键',
  `project_name` varchar(50) DEFAULT NULL COMMENT '项目名称',
  `role_id` varchar(36) DEFAULT NULL COMMENT '角色主键',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `i_role_id` (`role_id`) USING BTREE,
  KEY `i_user_id` (`user_id`) USING BTREE,
  KEY `i_project_name` (`project_name`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 ROW_FORMAT=DYNAMIC COMMENT='用户项目角色表';


LOCK TABLES `sys_user_project_role` WRITE;
INSERT INTO `sys_user_project_role` VALUES ('105fe2ad-faea-4275-9bc6-319bd5ba4f30','3dbb17ba-d9a8-46a7-a86d-e33aa972b8d4','clklogdemopro','642638f6-3958-4e33-960e-2893777903fb'),('8a5e5322-5414-482a-8e62-1dfb29d01aed','3dbb17ba-d9a8-46a7-a86d-e33aa972b8d4','zcunsoft','8b18b833-ab90-4896-a0c6-e3c87652d247'),('95221d40-4a58-4a1d-be48-2843aa6017fc','3dbb17ba-d9a8-46a7-a86d-e33aa972b8d4','clklog','642638f6-3958-4e33-960e-2893777903fb'),('962887b3-f9f5-472f-b71c-4c9b6e3b3ba9','3dbb17ba-d9a8-46a7-a86d-e33aa972b8d4','hqq','64bbf725-1ec5-4f58-a279-78d67d7cda31'),('97a86fa1-0865-4fa1-9a0d-e2d5207fb5e8','3dbb17ba-d9a8-46a7-a86d-e33aa972b8d4','clklogdemo','8b18b833-ab90-4896-a0c6-e3c87652d247'),('b715438d-29b7-4f00-86bc-c3f0db77b992','3dbb17ba-d9a8-46a7-a86d-e33aa972b8d4','clklogdemopro','64bbf725-1ec5-4f58-a279-78d67d7cda31');
UNLOCK TABLES;

CREATE TABLE IF NOT EXISTS `sys_userlogin` (
  `token` varchar(200) NOT NULL COMMENT 'token',
  `create_time` datetime(6) DEFAULT NULL COMMENT '创建日期',
  `user_name` varchar(255) DEFAULT NULL COMMENT '用户名',
  PRIMARY KEY (`token`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 ROW_FORMAT=DYNAMIC COMMENT='用户登录表';


CREATE TABLE IF NOT EXISTS `tbl_funnel` (
  `funnel_id` varchar(36) NOT NULL COMMENT 'id主键',
  `project_name` varchar(40) DEFAULT NULL COMMENT '项目名称',
  `name` varchar(40) DEFAULT NULL COMMENT '漏斗名称',
  `funnel_window` varchar(40) DEFAULT NULL COMMENT '漏斗窗口',
  `query_params` text COMMENT '查询参数',
  `remark` text COMMENT '备注',
  `creator` varchar(255) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime(6) DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime(6) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`funnel_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='漏斗表';
