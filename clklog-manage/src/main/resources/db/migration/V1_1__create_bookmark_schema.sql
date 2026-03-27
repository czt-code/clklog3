
CREATE TABLE IF NOT EXISTS `tbl_bookmark` (

  `bookmark_id` varchar(36) NOT NULL,
  `project_name` varchar(40) DEFAULT NULL,
  `name` varchar(40) DEFAULT NULL,
  `category` varchar(40) DEFAULT NULL,
  `time_section` varchar(255) DEFAULT NULL,
  `query_params` text,
  `remark` text,
  `creator` varchar(255) DEFAULT NULL,
  `create_time` datetime(6) DEFAULT NULL,
  `update_time` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`bookmark_id`)

)ENGINE=InnoDB DEFAULT CHARSET=UTF8;
