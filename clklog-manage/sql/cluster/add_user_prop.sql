alter table `log_user_${project_name}` on cluster ${cluster_name} add column IF NOT EXISTS `${column_name}` ${data_type} COMMENT '${comment}';
alter table `log_user_${project_name}_local` on cluster ${cluster_name} add column IF NOT EXISTS `${column_name}` ${data_type} COMMENT '${comment}';
alter table `log_user_ano_${project_name}` on cluster ${cluster_name} add column IF NOT EXISTS `${column_name}` ${data_type} COMMENT '${comment}';
alter table `log_user_ano_${project_name}_local` on cluster ${cluster_name} add column IF NOT EXISTS `${column_name}` ${data_type} COMMENT '${comment}';
alter table `log_user_login_${project_name}` on cluster ${cluster_name} add column IF NOT EXISTS `${column_name}` ${data_type} COMMENT '${comment}';
alter table `log_user_login_${project_name}_local` on cluster ${cluster_name} add column IF NOT EXISTS `${column_name}` ${data_type} COMMENT '${comment}';
