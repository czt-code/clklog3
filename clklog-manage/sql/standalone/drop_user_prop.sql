alter table `log_user_${project_name}` drop column IF EXISTS `${column_name}`;
alter table `log_user_ano_${project_name}` drop column IF EXISTS `${column_name}`;
alter table `log_user_login_${project_name}` drop column IF EXISTS `${column_name}`;
