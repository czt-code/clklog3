drop table IF EXISTS IF EMPTY `log_event_${project_name}_local` on cluster ${cluster_name};
drop table IF EXISTS IF EMPTY `log_event_${project_name}` on cluster ${cluster_name};
drop table IF EXISTS IF EMPTY `log_user_${project_name}_local` on cluster ${cluster_name};
drop table IF EXISTS IF EMPTY `log_user_${project_name}` on cluster ${cluster_name};
drop table IF EXISTS IF EMPTY `log_user_ano_${project_name}_local` on cluster ${cluster_name};
drop table IF EXISTS IF EMPTY `log_user_ano_${project_name}` on cluster ${cluster_name};
drop table IF EXISTS IF EMPTY `log_user_login_${project_name}_local` on cluster ${cluster_name};
drop table IF EXISTS IF EMPTY `log_user_login_${project_name}` on cluster ${cluster_name};
