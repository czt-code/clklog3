alter table `log_user_${project_name}` on cluster ${cluster_name} drop column IF EXISTS `${column_name}`;
alter table `log_user_${project_name}_local` on cluster ${cluster_name} drop column IF EXISTS `${column_name}`;
alter table `log_user_ano_${project_name}` on cluster ${cluster_name} drop column IF EXISTS `${column_name}`;
alter table `log_user_ano_${project_name}_local` on cluster ${cluster_name} drop column IF EXISTS `${column_name}`;
alter table `log_user_login_${project_name}` on cluster ${cluster_name} drop column IF EXISTS `${column_name}`;
alter table `log_user_login_${project_name}_local` on cluster ${cluster_name} drop column IF EXISTS `${column_name}`;
