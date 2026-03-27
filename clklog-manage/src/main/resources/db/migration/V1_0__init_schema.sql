
CREATE TABLE IF NOT EXISTS `tbl_project` (
  `id` varchar(36) NOT NULL,
  `project_name` varchar(40) DEFAULT NULL,
  `project_display_name` varchar(40) DEFAULT NULL,
  `excluded_ip` text,
  `excluded_ua` text,
  `excluded_url_params` text,
  `searchword_category_key` text,
  `searchword_key` text,
  `status` varchar(16) DEFAULT NULL,
  `update_time` datetime(6) DEFAULT NULL,
  `create_time` datetime(6) DEFAULT NULL,
  `token` varchar(36) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


LOCK TABLES `tbl_project` WRITE;
INSERT INTO `tbl_project` VALUES (uuid(),'clklogapp','clklog',NULL,NULL,NULL,NULL,NULL,'已保存',now(),now(),uuid());
UNLOCK TABLES;


CREATE TABLE IF NOT EXISTS `tbl_project_log_stat` (
  `id` varchar(36) NOT NULL,
  `project_name` varchar(40) NOT NULL,
  `stat_date` datetime DEFAULT NULL,
  `log_record_count` bigint(20) DEFAULT NULL,
  `log_space_size` bigint(20) DEFAULT NULL,
  `log_latest_time` datetime(6) DEFAULT NULL,
  `update_time` datetime(6) DEFAULT NULL,
  `db_first_time` datetime(6) DEFAULT NULL,
  `db_latest_time` datetime(6) DEFAULT NULL,
  `db_record_count` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `i_a_s` (`project_name`,`stat_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


CREATE TABLE IF NOT EXISTS `tbl_project_stat` (
  `project_name` varchar(40) NOT NULL,
  `log_record_count` bigint(20) DEFAULT NULL,
  `log_space_size` bigint(20) DEFAULT NULL,
  `log_latest_time` datetime(6) DEFAULT NULL,
  `db_record_count` bigint(20) DEFAULT NULL,
  `db_space_size` bigint(20) DEFAULT NULL,
  `update_time` datetime(6) DEFAULT NULL,
  `log_days` int(11) DEFAULT NULL,
  `db_first_time` datetime(6) DEFAULT NULL,
  `db_latest_time` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`project_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


CREATE TABLE IF NOT EXISTS `tbl_event_property` (
  `property_id` varchar(36) NOT NULL,
  `meta_event_id` varchar(36) NOT NULL,
  `create_time` datetime(6) DEFAULT NULL,
  `creator` varchar(255) DEFAULT NULL,
  `update_time` datetime(6) DEFAULT NULL,
  `updater` varchar(255) DEFAULT NULL,
  `id` varchar(36) NOT NULL,
  `order_num` int(11) DEFAULT NULL,
  PRIMARY KEY (`meta_event_id`,`property_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


CREATE TABLE IF NOT EXISTS `tbl_global_setting` (
  `id` varchar(36) NOT NULL,
  `excluded_ip` text,
  `excluded_ua` text,
  `excluded_url_params` text,
  `searchword_category_key` text,
  `searchword_key` text,
  `update_time` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


LOCK TABLES `tbl_global_setting` WRITE;
INSERT INTO `tbl_global_setting` VALUES (uuid(),NULL,NULL,NULL,NULL,NULL,now());
UNLOCK TABLES;

 
CREATE TABLE IF NOT EXISTS `tbl_meta_event` (
  `meta_event_id` varchar(36) NOT NULL,
  `channel` varchar(255) DEFAULT NULL,
  `create_time` datetime(6) DEFAULT NULL,
  `creator` varchar(255) DEFAULT NULL,
  `display_name` varchar(40) DEFAULT NULL,
  `name` varchar(40) DEFAULT NULL,
  `project_name` varchar(40) DEFAULT NULL,
  `remark` text,
  `snapshots` varchar(255) DEFAULT NULL,
  `status` varchar(40) DEFAULT NULL,
  `tag` varchar(255) DEFAULT NULL,
  `trigger_opportunity` varchar(255) DEFAULT NULL,
  `update_time` datetime(6) DEFAULT NULL,
  `updater` varchar(255) DEFAULT NULL,
  `group_name` varchar(255) DEFAULT NULL,
  `is_accept` bit(1) NOT NULL,
  `order_num` int(11) DEFAULT NULL,
  `is_preset` bit(1) DEFAULT NULL,
  `display` bit(1) DEFAULT NULL,
  PRIMARY KEY (`meta_event_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

 
CREATE TABLE IF NOT EXISTS `tbl_normal_property` (
  `normal_property_id` varchar(36) NOT NULL,
  `create_time` datetime(6) DEFAULT NULL,
  `creator` varchar(255) DEFAULT NULL,
  `data_type` varchar(255) DEFAULT NULL,
  `display_name` varchar(40) DEFAULT NULL,
  `group_name` varchar(255) DEFAULT NULL,
  `is_preset` bit(1) DEFAULT NULL,
  `name` varchar(40) DEFAULT NULL,
  `order_num` int(11) DEFAULT NULL,
  `precisions` int(11) NOT NULL,
  `project_name` varchar(40) DEFAULT NULL,
  `remark` text,
  `status` varchar(40) DEFAULT NULL,
  `tag` varchar(255) DEFAULT NULL,
  `type` varchar(40) DEFAULT NULL,
  `unit` varchar(255) DEFAULT NULL,
  `update_time` datetime(6) DEFAULT NULL,
  `updater` varchar(255) DEFAULT NULL,
  `display` bit(1) DEFAULT NULL,
  `is_common` bit(1) DEFAULT NULL,
  PRIMARY KEY (`normal_property_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

 
CREATE TABLE IF NOT EXISTS `sys_app` (
  `app_id` varchar(36) NOT NULL,
  `app_name` varchar(255) DEFAULT NULL,
  `createtime` datetime(6) DEFAULT NULL,
  `modifytime` datetime(6) DEFAULT NULL,
  `uri` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`app_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


LOCK TABLES `sys_app` WRITE;
INSERT INTO `sys_app` VALUES ('8a17edb7-e6a5-4efe-b374-bb286938c7e6','ClkLog',now(),NULL,'clklog'),('aae342f7-ae83-4827-9f7d-62412e47c844','后台管理',now(),NULL,'mgmtweb');
UNLOCK TABLES;

 
CREATE TABLE IF NOT EXISTS `sys_menu` (
  `menu_id` varchar(36) NOT NULL,
  `app_id` varchar(36) DEFAULT NULL,
  `component` varchar(255) DEFAULT NULL,
  `component_uri` varchar(255) DEFAULT NULL,
  `createtime` datetime(6) DEFAULT NULL,
  `hidden` bit(1) NOT NULL,
  `menu_path` varchar(400) DEFAULT NULL,
  `modifytime` datetime(6) DEFAULT NULL,
  `name` varchar(255) DEFAULT NULL,
  `order_number` int(11) NOT NULL,
  `parent_menu_id` varchar(36) DEFAULT NULL,
  `path` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`menu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


LOCK TABLES `sys_menu` WRITE;
INSERT INTO `sys_menu` VALUES ('04dccebb-903d-4be2-9dae-d5dcf5d90dff','aae342f7-ae83-4827-9f7d-62412e47c844','Application','',now(),_binary '\0','/04dccebb-903d-4be2-9dae-d5dcf5d90dff',now(),'项目管理',1,'','project'),('3826843c-c260-454b-9144-99e862a714b0','aae342f7-ae83-4827-9f7d-62412e47c844','User','',now(),_binary '\0','/3826843c-c260-454b-9144-99e862a714b0','2024-05-10 15:23:01.000000','用户管理',2,'','user'),('4b7bdb2c-8622-4526-8ebc-7a5a0ba72f7c','aae342f7-ae83-4827-9f7d-62412e47c844','Role','',now(),_binary '\0','/4b7bdb2c-8622-4526-8ebc-7a5a0ba72f7c','2024-05-10 15:23:01.000000','角色管理',3,'','role'),('d6179fde-1efa-47e5-ae64-c2bd7e85c964','aae342f7-ae83-4827-9f7d-62412e47c844','Menu','','2024-05-10 15:23:01.000000',_binary '\0','/d6179fde-1efa-47e5-ae64-c2bd7e85c964',now(),'菜单管理',4,'','menu');
UNLOCK TABLES;

 
CREATE TABLE IF NOT EXISTS `sys_operrecord` (
  `id` int(11) NOT NULL,
  `action` varchar(4000) DEFAULT NULL,
  `opertime` datetime(6) DEFAULT NULL,
  `user` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;



CREATE TABLE IF NOT EXISTS `sys_relation` (
  `child_id` varchar(36) NOT NULL,
  `parent_id` varchar(36) NOT NULL,
  `type` varchar(8) DEFAULT NULL,
  PRIMARY KEY (`child_id`,`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


LOCK TABLES `sys_relation` WRITE;
INSERT INTO `sys_relation` VALUES ('8fb74ce7-b11c-4c0c-bc80-2be678451592','04dccebb-903d-4be2-9dae-d5dcf5d90dff','Role'),('8fb74ce7-b11c-4c0c-bc80-2be678451592','3826843c-c260-454b-9144-99e862a714b0','Role'),('8fb74ce7-b11c-4c0c-bc80-2be678451592','4b7bdb2c-8622-4526-8ebc-7a5a0ba72f7c','Role'),('8fb74ce7-b11c-4c0c-bc80-2be678451592','d6179fde-1efa-47e5-ae64-c2bd7e85c964','Role');
UNLOCK TABLES;

 
CREATE TABLE IF NOT EXISTS `sys_role` (
  `role_id` varchar(36) NOT NULL,
  `createtime` datetime(6) DEFAULT NULL,
  `display_name` varchar(255) DEFAULT NULL,
  `modifytime` datetime(6) DEFAULT NULL,
  `role_name` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


LOCK TABLES `sys_role` WRITE;
INSERT INTO `sys_role` VALUES ('642638f6-3958-4e33-960e-2893777903fb',now(),'数据查看',now(),'dataview'),('64bbf725-1ec5-4f58-a279-78d67d7cda31',now(),'项目管理员',now(),'appmanage'),('8b18b833-ab90-4896-a0c6-e3c87652d247',now(),'元数据管理',now(),'metadatamanage');
UNLOCK TABLES;

 
CREATE TABLE IF NOT EXISTS `sys_user` (
  `user_id` varchar(36) NOT NULL,
  `createtime` datetime(6) DEFAULT NULL,
  `display_name` varchar(255) DEFAULT NULL,
  `modifytime` datetime(6) DEFAULT NULL,
  `password` varchar(255) DEFAULT NULL,
  `user_name` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


LOCK TABLES `sys_user` WRITE;
INSERT INTO `sys_user` VALUES (uuid(),now(),'管理员',now(),'$2a$10$6bdwCqDF348m1v1QsnteHuNalhKUEHBCJ8duZ1Yv8E1ur5fCYQfkS','admin');
UNLOCK TABLES;


CREATE TABLE IF NOT EXISTS `sys_userlogin` (
  `token` varchar(200) NOT NULL,
  `create_time` datetime(6) DEFAULT NULL,
  `user_name` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`token`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;



CREATE OR REPLACE VIEW vwuserrole (
	user_id, 
	user_name, 
	user_display_name, 
	role_id, 
	role_name, 
	role_display_name, 
	child_id, 
	parent_id
)
AS
SELECT a.user_id, a.user_name, a.display_name, c.role_id, c.role_name
	, c.display_name, b.child_id, b.parent_id
FROM sys_user a, sys_relation b, sys_role c
WHERE a.user_id = b.parent_id
	AND b.child_id = c.role_id;


CREATE OR REPLACE VIEW vwmenurole (
	menu_id, 
	app_id, 
	name, 
	menu_path, 
	path, 
	component, 
	component_uri, 
	parent_menu_id, 
	hidden, 
	order_number, 
	role_id, 
	role_name, 
	role_display_name, 
	child_id, 
	parent_id
)
AS
SELECT a.menu_id, a.app_id, a.name, a.menu_path, a.path
	, a.component, a.component_uri, a.parent_menu_id, a.hidden, a.order_number
	, c.role_id, c.role_name, c.display_name, b.child_id, b.parent_id
FROM sys_menu a, sys_relation b, sys_role c
WHERE a.menu_id = b.parent_id
	AND b.child_id = c.role_id;
