alter table `log_event_${project_name}` add column IF NOT EXISTS `${column_name}` ${data_type} COMMENT '${comment}';
