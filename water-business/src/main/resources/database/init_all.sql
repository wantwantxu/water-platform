\set ON_ERROR_STOP on

\echo '1/7 postgres_demo_init.sql'
\ir sql/postgres_demo_init.sql

\echo '2/7 hydrolink_portal_init.sql'
\ir sql/hydrolink_portal_init.sql

\echo '3/7 ss_iot_thing_model.sql'
\ir sql/ss_iot_thing_model.sql

\echo '4/7 ss_wechat.sql'
\ir sql/ss_wechat.sql

\echo '5/7 rbac_abac_init.sql'
\ir sql/rbac_abac_init.sql

\echo '6/7 sys_portal_config.sql'
\ir sql/sys_portal_config.sql

\echo '7/8 fcst_workflow_init.sql'
\ir sql/fcst_workflow_init.sql

\echo '8/9 hydrolink_portal_full_seed.sql'
\ir sql/hydrolink_portal_full_seed.sql

\echo '9/9 hydrolink_integration.sql'
\ir sql/hydrolink_integration.sql

\echo 'Core initialization completed.'
