-- common-auth + ABAC 本地演示数据（PostgreSQL）
CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE IF NOT EXISTS ss_sys_user (
    id VARCHAR(64) PRIMARY KEY,
    email VARCHAR(255),
    status SMALLINT NOT NULL DEFAULT 1,
    password VARCHAR(255) NOT NULL,
    username VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(50),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    password_modified_date TIMESTAMP,
    name VARCHAR(100),
    sex VARCHAR(10),
    login_date TIMESTAMP,
    login_ip VARCHAR(64),
    last_login_date TIMESTAMP,
    last_login_ip VARCHAR(64),
    last_failed_login_date TIMESTAMP,
    failed_login_attempts BIGINT DEFAULT 0,
    lockout INTEGER DEFAULT 0,
    lockout_date TIMESTAMP,
    wechat_id VARCHAR(100),
    comments VARCHAR(1000),
    addvcd VARCHAR(50)
);

CREATE TABLE IF NOT EXISTS ss_sys_dept (
    id VARCHAR(64) PRIMARY KEY,
    name VARCHAR(100),
    pid VARCHAR(64),
    status INTEGER DEFAULT 1,
    create_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS ss_sys_users_depts (
    id VARCHAR(64) PRIMARY KEY,
    user_id VARCHAR(64) NOT NULL,
    dept_id VARCHAR(64) NOT NULL,
    UNIQUE (user_id, dept_id)
);

CREATE TABLE IF NOT EXISTS ss_sys_role (
    id VARCHAR(64) PRIMARY KEY,
    name VARCHAR(100),
    description VARCHAR(500),
    data_scope VARCHAR(50),
    create_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_date TIMESTAMP
);

CREATE TABLE IF NOT EXISTS ss_sys_users_roles (
    id VARCHAR(64) PRIMARY KEY,
    user_id VARCHAR(64) NOT NULL,
    role_id VARCHAR(64) NOT NULL,
    UNIQUE (user_id, role_id)
);

CREATE TABLE IF NOT EXISTS ss_sys_system (
    id VARCHAR(64) PRIMARY KEY,
    name VARCHAR(100),
    code VARCHAR(100),
    icon VARCHAR(100),
    description VARCHAR(500),
    sort INTEGER DEFAULT 0,
    status INTEGER DEFAULT 1,
    create_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS ss_sys_menu (
    id VARCHAR(64) PRIMARY KEY,
    name VARCHAR(100),
    pid VARCHAR(64),
    icon VARCHAR(100),
    path VARCHAR(255),
    is_show INTEGER DEFAULT 1,
    create_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    permission VARCHAR(150),
    sort INTEGER DEFAULT 0,
    type INTEGER,
    component VARCHAR(255),
    sys_id VARCHAR(64) DEFAULT '0'
);

CREATE TABLE IF NOT EXISTS ss_sys_roles_menus (
    id VARCHAR(64) PRIMARY KEY,
    menu_id VARCHAR(64) NOT NULL,
    role_id VARCHAR(64) NOT NULL,
    UNIQUE (role_id, menu_id)
);

CREATE TABLE IF NOT EXISTS ss_sys_dict (
    id VARCHAR(64) PRIMARY KEY,
    pid VARCHAR(64),
    dict_type VARCHAR(100),
    name VARCHAR(200),
    value VARCHAR(1000),
    description VARCHAR(500),
    create_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_date TIMESTAMP,
    sort INTEGER DEFAULT 0
);

CREATE TABLE IF NOT EXISTS ss_sys_data_policy (
    id VARCHAR(36) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    expression TEXT NOT NULL,
    priority INTEGER DEFAULT 0,
    effect VARCHAR(10) DEFAULT 'ALLOW',
    role_id VARCHAR(36),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS ss_sys_operation_log (
    id BIGSERIAL PRIMARY KEY,
    user_id VARCHAR(64),
    username VARCHAR(100),
    ip_address VARCHAR(64),
    user_agent TEXT,
    module VARCHAR(100),
    operation VARCHAR(100),
    request_uri VARCHAR(255),
    request_method VARCHAR(20),
    class_method VARCHAR(255),
    request_params TEXT,
    response_data TEXT,
    log_type VARCHAR(30),
    status VARCHAR(10),
    error_msg TEXT,
    cost_time_ms BIGINT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS st_stbprp_b (
    stcd VARCHAR(32) PRIMARY KEY,
    stnm VARCHAR(255),
    sttp VARCHAR(32),
    bsnm VARCHAR(255),
    bscd VARCHAR(32),
    addvcd VARCHAR(50),
    rvnm VARCHAR(255),
    lgtd DOUBLE PRECISION,
    lttd DOUBLE PRECISION
);

CREATE TABLE IF NOT EXISTS st_river_r (
    stcd VARCHAR(32) NOT NULL,
    tm TIMESTAMP NOT NULL,
    z NUMERIC(18, 4),
    q NUMERIC(18, 4),
    xsa NUMERIC(18, 4),
    xsavv NUMERIC(18, 4),
    xsmxv NUMERIC(18, 4),
    flwchrcd VARCHAR(32),
    wptn VARCHAR(32),
    msqmt VARCHAR(32),
    msamt VARCHAR(32),
    msvmt VARCHAR(32),
    PRIMARY KEY (stcd, tm)
);

CREATE TABLE IF NOT EXISTS st_zqrl_b (
    stcd VARCHAR(32) NOT NULL,
    lnnm VARCHAR(100),
    bgtm TIMESTAMP,
    ptno NUMERIC(18, 4),
    z NUMERIC(18, 4),
    q NUMERIC(18, 4),
    comments VARCHAR(500),
    moditime TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (stcd, lnnm, bgtm, ptno)
);

CREATE TABLE IF NOT EXISTS st_zvarl_b (
    stcd VARCHAR(32) NOT NULL,
    mstm TIMESTAMP,
    ptno NUMERIC(18, 4),
    rz NUMERIC(18, 4),
    w NUMERIC(18, 4),
    wsfa NUMERIC(18, 4),
    moditime TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (stcd, mstm, ptno)
);

CREATE TABLE IF NOT EXISTS ss_video_org (
    id VARCHAR(64) PRIMARY KEY,
    parent_id VARCHAR(64),
    name VARCHAR(200),
    node_type VARCHAR(30),
    platform_type VARCHAR(30),
    device_type VARCHAR(50),
    channel_no VARCHAR(50),
    ip VARCHAR(64),
    status INTEGER DEFAULT 1,
    stream_url VARCHAR(500),
    stcd VARCHAR(32),
    sort INTEGER DEFAULT 0,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS ss_video_platform (
    id VARCHAR(64) PRIMARY KEY,
    name VARCHAR(200),
    platform_type VARCHAR(30),
    host VARCHAR(255),
    app_key VARCHAR(255),
    app_secret VARCHAR(255),
    enabled INTEGER DEFAULT 1,
    last_sync_time TIMESTAMP,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO ss_sys_dept (id, name, pid, status) VALUES
    ('dept_demo', '水文演示部门', '0', 1)
ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, status = EXCLUDED.status;

INSERT INTO ss_sys_role (id, name, description, data_scope) VALUES
    ('role_admin', '演示管理员', '全部菜单和全部站点', 'ALL'),
    ('role_operator', '站点操作员', '仅 A 站点，禁止视频配置写入', 'CUSTOM'),
    ('role_viewer', '只读观察员', '仅 A 站点曲线查询', 'CUSTOM')
ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, description = EXCLUDED.description, data_scope = EXCLUDED.data_scope;

INSERT INTO ss_sys_user (id, username, password, name, status, lockout, phone, password_modified_date, addvcd) VALUES
    ('user_admin', 'admin', crypt('admin123', gen_salt('bf')), '演示管理员', 1, 0, '13800000001', CURRENT_TIMESTAMP, '420000'),
    ('user_operator', 'operator', crypt('operator123', gen_salt('bf')), '站点操作员', 1, 0, '13800000002', CURRENT_TIMESTAMP, '420100'),
    ('user_viewer', 'viewer', crypt('viewer123', gen_salt('bf')), '只读观察员', 1, 0, '13800000003', CURRENT_TIMESTAMP, '420100')
ON CONFLICT (id) DO UPDATE SET username = EXCLUDED.username, password = EXCLUDED.password, name = EXCLUDED.name,
    status = EXCLUDED.status, lockout = EXCLUDED.lockout, phone = EXCLUDED.phone,
    password_modified_date = EXCLUDED.password_modified_date, addvcd = EXCLUDED.addvcd;

INSERT INTO ss_sys_users_depts (id, user_id, dept_id) VALUES
    ('ud_admin', 'user_admin', 'dept_demo'),
    ('ud_operator', 'user_operator', 'dept_demo'),
    ('ud_viewer', 'user_viewer', 'dept_demo')
ON CONFLICT (id) DO UPDATE SET user_id = EXCLUDED.user_id, dept_id = EXCLUDED.dept_id;

INSERT INTO ss_sys_users_roles (id, user_id, role_id) VALUES
    ('ur_admin', 'user_admin', 'role_admin'),
    ('ur_operator', 'user_operator', 'role_operator'),
    ('ur_viewer', 'user_viewer', 'role_viewer')
ON CONFLICT (id) DO UPDATE SET user_id = EXCLUDED.user_id, role_id = EXCLUDED.role_id;

INSERT INTO ss_sys_system (id, name, code, icon, description, sort, status) VALUES
    ('0', '水利数据中台', 'WATER_DEMO', 'icon-shuizi', '本地演示系统', 1, 1)
ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, code = EXCLUDED.code, status = EXCLUDED.status;

DELETE FROM ss_sys_roles_menus
WHERE menu_id IN ('demo_root', 'demo_data', 'demo_video', 'demo_permissions');

DELETE FROM ss_sys_menu
WHERE id IN ('demo_root', 'demo_data', 'demo_video', 'demo_permissions');

INSERT INTO ss_sys_menu (id, name, pid, icon, path, is_show, sort, type, component, permission, sys_id) VALUES
    ('menu_sl323', '监测数据', '0', 'icon-yibiaopan', '/sl323', 1, 10, 1, NULL, NULL, '0'),
    ('menu_sl323_striver', '实时水情', 'menu_sl323', 'icon-shouye', '/sl323/striver', 1, 10, 4, 'views/sl323/striver/index.vue', NULL, '0'),
    ('menu_sl323_stpptn', '实时雨情', 'menu_sl323', 'icon-shouye', '/sl323/stpptn', 1, 20, 4, 'views/sl323/stpptn/index.vue', NULL, '0'),
    ('menu_sl323_strsvr', '水库水情', 'menu_sl323', 'icon-shouye', '/sl323/strsvr', 1, 30, 4, 'views/sl323/strsvr/index.vue', NULL, '0'),
    ('menu_sl323_stsoil', '土壤墒情', 'menu_sl323', 'icon-shouye', '/sl323/stsoil', 1, 40, 4, 'views/sl323/stsoil/index.vue', NULL, '0'),
    ('menu_sl323_stdayev', '日蒸发量', 'menu_sl323', 'icon-shouye', '/sl323/stdayev', 1, 50, 4, 'views/sl323/stdayev/index.vue', NULL, '0'),
    ('menu_sl323_stestat', '蒸发量统计', 'menu_sl323', 'icon-shouye', '/sl323/stestat', 1, 60, 4, 'views/sl323/stestat/index.vue', NULL, '0'),

    ('menu_datamng', '基础数据', '0', 'icon-yibiaopan', '/datamng', 1, 20, 1, NULL, NULL, '0'),
    ('menu_datamng_sparepartsInfo', '备品备件', 'menu_datamng', 'icon-shouye', '/datamng/sparepartsInfo', 1, 10, 4, 'views/datamng/ssSparePartsInfo/index.vue', NULL, '0'),
    ('menu_datamng_stationFile', '测站档案', 'menu_datamng', 'icon-shouye', '/datamng/stationFile', 1, 20, 4, 'views/datamng/stationFile/index.vue', NULL, '0'),
    ('menu_datamng_stbprpb', '测站基本信息', 'menu_datamng', 'icon-shouye', '/datamng/stbprpb', 1, 30, 4, 'views/sl323/stbprpb/index.vue', NULL, '0'),
    ('menu_datamng_reservoir', '水库扩展信息', 'menu_datamng', 'icon-shouye', '/datamng/reservoir', 1, 40, 4, 'views/sl323/reservoir/index.vue', NULL, '0'),
    ('curve_zqrl', '水位流量关系', 'menu_datamng', 'icon-shouye', '/datamng/stzqrl', 1, 50, 4, 'views/sl323/stzqrl/index.vue', 'curve:zqrl:list', '0'),
    ('curve_zvarl', '库容关系', 'menu_datamng', 'icon-shouye', '/datamng/stzvarl', 1, 60, 4, 'views/sl323/stzvarl/index.vue', 'curve:zvarl:list', '0'),
    ('menu_datamng_strvfcch', '河道站防洪指标', 'menu_datamng', 'icon-shouye', '/datamng/strvfcch', 1, 70, 4, 'views/sl323/strvfcch/index.vue', NULL, '0'),
    ('menu_datamng_strsvrfcch', '库(湖)站防洪指标', 'menu_datamng', 'icon-shouye', '/datamng/strsvrfcch', 1, 80, 4, 'views/sl323/strsvrfcch/index.vue', NULL, '0'),
    ('menu_datamng_strsvrfsrb', '库(湖)站汛限水位', 'menu_datamng', 'icon-shouye', '/datamng/strsvrfsrb', 1, 90, 4, 'views/sl323/strsvrfsrb/index.vue', NULL, '0'),
    ('menu_datamng_stsoilch', '土壤墒情特征值', 'menu_datamng', 'icon-shouye', '/datamng/stsoilch', 1, 100, 4, 'views/sl323/stsoilch/index.vue', NULL, '0'),
    ('menu_datamng_hexinzhou', '河心州岛', 'menu_datamng', 'icon-shouye', '/datamng/hexinzhou', 1, 110, 4, 'views/ss/hexinzhou/index.vue', NULL, '0'),
    ('menu_datamng_inferFlowConfig', '流量计算', 'menu_datamng', 'icon-shouye', '/datamng/inferFlowConfig', 1, 120, 4, 'views/ss/inferFlowConfig/index.vue', NULL, '0'),

    ('menu_iot', '物联网管理', '0', 'icon-yibiaopan', '/iot', 1, 30, 1, NULL, NULL, '0'),
    ('menu_iot_device_management', '设备管理', 'menu_iot', 'icon-shouye', '/iot/device-management', 1, 10, 4, 'views/iot/device-management/index.vue', NULL, '0'),
    ('menu_iot_message_management', '报文管理', 'menu_iot', 'icon-shouye', '/iot/message-management', 1, 20, 4, 'views/iot/message-management/index.vue', NULL, '0'),
    ('menu_iot_remote_control', '召测管理', 'menu_iot', 'icon-shouye', '/iot/remote-control', 1, 30, 4, 'views/iot/remote-control/index.vue', NULL, '0'),
    ('menu_iot_messages', '报文监控', 'menu_iot', 'icon-shouye', '/iot/messages', 1, 40, 4, 'views/iot/messages/index.vue', NULL, '0'),
    ('menu_iot_stations', '站点管理', 'menu_iot', 'icon-shouye', '/iot/stations', 1, 50, 4, 'views/iot/stations/index.vue', NULL, '0'),
    ('menu_iot_protocols', '协议兼容', 'menu_iot', 'icon-shouye', '/iot/protocols', 1, 60, 4, 'views/iot/protocols/index.vue', NULL, '0'),
    ('menu_iot_thing_model', '物模型', 'menu_iot', 'icon-shouye', '/iot/thing-model', 1, 70, 4, 'views/iot/thing-model/index.vue', NULL, '0'),
    ('iot_thing_model_add', '物模型新增', 'menu_iot_thing_model', NULL, NULL, 0, 1, 4, NULL, 'iot:thingModel:add', '0'),
    ('iot_thing_model_edit', '物模型修改', 'menu_iot_thing_model', NULL, NULL, 0, 2, 4, NULL, 'iot:thingModel:edit', '0'),
    ('iot_thing_model_delete', '物模型删除', 'menu_iot_thing_model', NULL, NULL, 0, 3, 4, NULL, 'iot:thingModel:delete', '0'),

    ('menu_wechat_manage', '公众号管理', '0', 'icon-yibiaopan', '/wechat-manage', 1, 40, 1, NULL, NULL, '0'),
    ('menu_wechat_manage_users', '注册用户管理', 'menu_wechat_manage', 'icon-shouye', '/wechat-manage/users', 1, 10, 4, 'views/wechatManage/users/index.vue', NULL, '0'),
    ('menu_wechat_manage_groups', '用户分组管理', 'menu_wechat_manage', 'icon-shouye', '/wechat-manage/groups', 1, 20, 4, 'views/wechatManage/groups/index.vue', NULL, '0'),
    ('menu_wechat_manage_columns', '栏目管理', 'menu_wechat_manage', 'icon-shouye', '/wechat-manage/columns', 1, 30, 4, 'views/wechatManage/columns/index.vue', NULL, '0'),
    ('menu_wechat_manage_articles', '文章发布', 'menu_wechat_manage', 'icon-shouye', '/wechat-manage/articles', 1, 40, 4, 'views/wechatManage/articles/index.vue', NULL, '0'),
    ('menu_wechat_manage_menu_editor', '公众号菜单编辑', 'menu_wechat_manage', 'icon-shouye', '/wechat-manage/menu-editor', 1, 50, 4, 'views/wechatManage/menu-editor/index.vue', NULL, '0'),
    ('menu_wechat_manage_security_level', '等保配置', 'menu_wechat_manage', 'icon-shouye', '/wechat-manage/security-level', 1, 60, 4, 'views/wechatManage/security-level/index.vue', NULL, '0'),

    ('menu_ai', '知识库', '0', 'icon-yibiaopan', '/ai', 1, 50, 1, NULL, NULL, '0'),
    ('menu_ai_knowledge', '企业知识', 'menu_ai', 'icon-shouye', '/ai/knowledge', 1, 10, 4, 'views/ai/knowledge/index.vue', NULL, '0'),
    ('menu_ai_knowledge_detail', '知识库详情', 'menu_ai', NULL, '/ai/knowledge/:kbId', 0, 20, 4, 'views/ai/knowledge/detail.vue', NULL, '0'),
    ('menu_ai_retrieval', 'RAG检索', 'menu_ai', 'icon-shouye', '/ai/retrieval', 1, 30, 4, 'views/ai/retrieval/index.vue', NULL, '0'),
    ('menu_ai_graph', '知识图谱推理', 'menu_ai', 'icon-shouye', '/ai/graph', 1, 40, 4, 'views/ai/graph/index.vue', NULL, '0'),
    ('menu_ai_agent', 'Agent规划', 'menu_ai', 'icon-shouye', '/ai/agent', 1, 50, 4, 'views/ai/agent/index.vue', NULL, '0'),
    ('menu_ai_tools', '调用工具', 'menu_ai', 'icon-shouye', '/ai/tools', 1, 60, 4, 'views/ai/tools/index.vue', NULL, '0'),
    ('menu_ai_chat', '生成结果', 'menu_ai', 'icon-shouye', '/ai/chat', 1, 70, 4, 'views/ai/chat/index.vue', NULL, '0'),
    ('menu_ai_ops', '知识运营', 'menu_ai', 'icon-shouye', '/ai/ops', 1, 80, 4, 'views/ai/ops/index.vue', NULL, '0'),
    ('menu_ai_eval', '质量评测', 'menu_ai', 'icon-shouye', '/ai/eval', 1, 90, 4, 'views/ai/eval/index.vue', NULL, '0'),

    ('menu_video', '视频监控', '0', 'icon-yibiaopan', '/video', 1, 60, 1, NULL, NULL, '0'),
    ('video_device', '设备管理', 'menu_video', 'icon-shouye', '/video/device', 1, 10, 4, 'views/video/device/index.vue', NULL, '0'),
    ('menu_video_ai_config', '智能分析配置', 'menu_video', 'icon-shouye', '/video/ai-config', 1, 20, 4, 'views/video/ai-config/index.vue', NULL, '0'),
    ('menu_video_dataset', '视觉数据集', 'menu_video', 'icon-shouye', '/video/dataset', 1, 30, 4, 'views/video/dataset/index.vue', NULL, '0'),
    ('menu_video_annotate', '图像标注', 'menu_video', 'icon-shouye', '/video/annotate', 1, 40, 4, 'views/video/annotate/index.vue', NULL, '0'),
    ('menu_video_train', '模型训练', 'menu_video', 'icon-shouye', '/video/train', 1, 50, 4, 'views/video/train/index.vue', NULL, '0'),
    ('menu_video_models', '模型仓库', 'menu_video', 'icon-shouye', '/video/models', 1, 60, 4, 'views/video/models/index.vue', NULL, '0'),
    ('menu_video_recognize', '在线识别', 'menu_video', 'icon-shouye', '/video/recognize', 1, 70, 4, 'views/video/recognize/index.vue', NULL, '0'),

    ('menu_sys', '系统设置', '0', 'icon-yibiaopan', '/sys', 1, 70, 1, NULL, NULL, '0'),
    ('menu_sys_user', '用户管理', 'menu_sys', 'icon-shouye', '/sys/user', 1, 10, 4, 'views/sys/user/index.vue', 'sys:user:list', '0'),
    ('sys_user_manage', '用户管理操作', 'menu_sys_user', NULL, NULL, 0, 1, 4, NULL, 'sys:user:manage', '0'),
    ('menu_sys_dept', '部门管理', 'menu_sys', 'icon-shouye', '/sys/dept', 1, 20, 4, 'views/sys/dept/index.vue', NULL, '0'),
    ('menu_sys_role', '角色管理', 'menu_sys', 'icon-shouye', '/sys/role', 1, 30, 4, 'views/sys/role/index.vue', NULL, '0'),
    ('menu_sys_station', '测站属性', 'menu_sys', 'icon-shouye', '/sys/station', 1, 40, 4, 'views/sys/station/index.vue', NULL, '0'),
    ('menu_sys_data_policy', '数据策略', 'menu_sys', 'icon-shouye', '/sys/dataPolicy', 1, 50, 4, 'views/sys/dataPolicy/index.vue', NULL, '0'),
    ('menu_sys_user_station', '测站权限', 'menu_sys', 'icon-shouye', '/sys/userStation', 1, 60, 4, 'views/sys/userStation/index.vue', NULL, '0'),
    ('menu_sys_user_client', '应用权限', 'menu_sys', 'icon-shouye', '/sys/userClient', 1, 70, 4, 'views/sys/userClient/index.vue', NULL, '0'),
    ('menu_sys_client', '单点登录', 'menu_sys', 'icon-shouye', '/sys/client', 1, 80, 4, 'views/sys/client/index.vue', NULL, '0'),
    ('menu_sys_menu', '菜单管理', 'menu_sys', 'icon-shouye', '/sys/menu', 1, 90, 4, 'views/sys/menu/index.vue', NULL, '0'),
    ('menu_sys_dict', '字典管理', 'menu_sys', 'icon-shouye', '/sys/dict', 1, 100, 4, 'views/sys/dict/index.vue', NULL, '0'),
    ('menu_sys_map_base_layer', '底图配置', 'menu_sys', 'icon-shouye', '/sys/mapBaseLayer', 1, 110, 4, 'views/sys/mapBaseLayer/index.vue', NULL, '0'),
    ('menu_sys_map_layer', '图层配置', 'menu_sys', 'icon-shouye', '/sys/mapLayer', 1, 120, 4, 'views/sys/mapLayer/index.vue', NULL, '0'),
    ('menu_sys_portal_config', '门户参数配置', 'menu_sys', 'icon-shouye', '/sys/portalConfig', 1, 130, 4, 'views/sys/portalConfig/index.vue', NULL, '0'),
    ('menu_sys_system', '系统管理', 'menu_sys', 'icon-shouye', '/sys/system', 1, 140, 4, 'views/sys/system/index.vue', NULL, '0'),
    ('menu_sys_operation_log', '操作日志', 'menu_sys', 'icon-shouye', '/sys/operationLog', 1, 150, 4, 'views/sys/operationLog/index.vue', NULL, '0'),

    ('menu_floods', '水旱灾害', '0', 'icon-yibiaopan', '/floods', 1, 80, 1, NULL, NULL, '0'),
    ('menu_floods_duty_user', '值班管理', 'menu_floods', 'icon-shouye', '/floods/dutyUser', 1, 10, 4, 'views/floods/dutyUser/index.vue', NULL, '0'),
    ('menu_floods_emergency_plan', '应急预案', 'menu_floods', 'icon-shouye', '/floods/emergencyPlan', 1, 20, 4, 'views/floods/emergencyPlan/index.vue', NULL, '0'),
    ('menu_floods_danger_area', '山洪危险区', 'menu_floods', 'icon-shouye', '/floods/dangerArea', 1, 30, 4, 'views/floods/dangerArea/index.vue', NULL, '0'),

    ('video_org_tree', '视频组织树查询', 'video_device', NULL, NULL, 0, 10, 4, NULL, 'video:org:tree', '0'),
    ('video_org_save', '视频组织设备保存', 'video_device', NULL, NULL, 0, 20, 4, NULL, 'video:org:save', '0'),
    ('video_org_delete', '视频组织设备删除', 'video_device', NULL, NULL, 0, 30, 4, NULL, 'video:org:delete', '0'),
    ('video_platform_list', '视频平台配置查询', 'video_device', NULL, NULL, 0, 40, 4, NULL, 'video:platform:list', '0'),
    ('video_platform_save', '视频平台配置保存', 'video_device', NULL, NULL, 0, 50, 4, NULL, 'video:platform:save', '0'),
    ('video_platform_delete', '视频平台配置删除', 'video_device', NULL, NULL, 0, 60, 4, NULL, 'video:platform:delete', '0'),
    ('video_platform_connect', '视频平台连接测试', 'video_device', NULL, NULL, 0, 70, 4, NULL, 'video:platform:connect', '0'),
    ('video_platform_sync', '视频设备同步', 'video_device', NULL, NULL, 0, 80, 4, NULL, 'video:platform:sync', '0'),
    ('video_platform_sync_logs', '视频同步历史查询', 'video_device', NULL, NULL, 0, 90, 4, NULL, 'video:platform:syncLogs', '0')
ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, pid = EXCLUDED.pid, icon = EXCLUDED.icon,
    path = EXCLUDED.path, is_show = EXCLUDED.is_show, sort = EXCLUDED.sort, type = EXCLUDED.type,
    component = EXCLUDED.component, permission = EXCLUDED.permission, sys_id = EXCLUDED.sys_id;

INSERT INTO ss_sys_roles_menus (id, menu_id, role_id)
SELECT 'rm_admin_' || m.id, m.id, 'role_admin' FROM ss_sys_menu m
ON CONFLICT (role_id, menu_id) DO NOTHING;

INSERT INTO ss_sys_roles_menus (id, menu_id, role_id) VALUES
    ('rm_operator_datamng', 'menu_datamng', 'role_operator'),
    ('rm_operator_video', 'menu_video', 'role_operator'),
    ('rm_operator_video_device', 'video_device', 'role_operator'),
    ('rm_operator_video_tree', 'video_org_tree', 'role_operator'),
    ('rm_operator_curve_zqrl', 'curve_zqrl', 'role_operator'),
    ('rm_operator_curve_zvarl', 'curve_zvarl', 'role_operator'),
    ('rm_viewer_datamng', 'menu_datamng', 'role_viewer'),
    ('rm_viewer_curve_zqrl', 'curve_zqrl', 'role_viewer')
ON CONFLICT (id) DO UPDATE SET menu_id = EXCLUDED.menu_id, role_id = EXCLUDED.role_id;

INSERT INTO ss_sys_data_policy (id, name, description, expression, priority, effect, role_id) VALUES
    ('policy_operator_a', '操作员 A 站点', '只允许行政区划 420100', 'region_code:420100', 100, 'ALLOW', 'role_operator'),
    ('policy_viewer_a', '观察员 A 站点', '只允许行政区划 420100', 'region_code:420100', 100, 'ALLOW', 'role_viewer')
ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, description = EXCLUDED.description,
    expression = EXCLUDED.expression, priority = EXCLUDED.priority, effect = EXCLUDED.effect, role_id = EXCLUDED.role_id;

INSERT INTO st_stbprp_b (stcd, stnm, sttp, bsnm, bscd, addvcd, rvnm, lgtd, lttd) VALUES
    ('A', '演示 A 站', 'RR', '演示流域', 'DEMO_BASIN', '420100', '演示河', 114.30, 30.55),
    ('B', '演示 B 站', 'RR', '演示流域', 'DEMO_BASIN', '420200', '演示河', 114.40, 30.60)
ON CONFLICT (stcd) DO UPDATE SET stnm = EXCLUDED.stnm, sttp = EXCLUDED.sttp, bsnm = EXCLUDED.bsnm,
    bscd = EXCLUDED.bscd, addvcd = EXCLUDED.addvcd, rvnm = EXCLUDED.rvnm, lgtd = EXCLUDED.lgtd, lttd = EXCLUDED.lttd;

INSERT INTO st_zqrl_b (stcd, lnnm, bgtm, ptno, z, q, comments) VALUES
    ('A', '默认曲线', '2026-01-01 00:00:00', 1, 100.0, 10.0, 'A 站演示点'),
    ('B', '默认曲线', '2026-01-01 00:00:00', 1, 200.0, 20.0, 'B 站演示点')
ON CONFLICT (stcd, lnnm, bgtm, ptno) DO UPDATE SET z = EXCLUDED.z, q = EXCLUDED.q, comments = EXCLUDED.comments;

INSERT INTO st_zvarl_b (stcd, mstm, ptno, rz, w, wsfa) VALUES
    ('A', '2026-01-01 00:00:00', 1, 100.0, 1000.0, 1.0),
    ('B', '2026-01-01 00:00:00', 1, 200.0, 4000.0, 1.0)
ON CONFLICT (stcd, mstm, ptno) DO UPDATE SET rz = EXCLUDED.rz, w = EXCLUDED.w, wsfa = EXCLUDED.wsfa;

INSERT INTO ss_video_org (id, parent_id, name, node_type, platform_type, device_type, channel_no, ip, status, stcd, sort) VALUES
    ('org_demo', NULL, '演示机构', 'org', 'local', NULL, NULL, NULL, 1, NULL, 1),
    ('camera_a', 'org_demo', 'A 站摄像机', 'device', 'local', '枪机', '1', '127.0.0.1', 1, 'A', 1),
    ('camera_b', 'org_demo', 'B 站摄像机', 'device', 'local', '枪机', '2', '127.0.0.2', 0, 'B', 2)
ON CONFLICT (id) DO UPDATE SET parent_id = EXCLUDED.parent_id, name = EXCLUDED.name, node_type = EXCLUDED.node_type,
    platform_type = EXCLUDED.platform_type, device_type = EXCLUDED.device_type, channel_no = EXCLUDED.channel_no,
    ip = EXCLUDED.ip, status = EXCLUDED.status, stcd = EXCLUDED.stcd, sort = EXCLUDED.sort;

INSERT INTO ss_video_platform (id, name, platform_type, host, app_key, app_secret, enabled) VALUES
    ('platform_demo', '演示视频平台', 'local', '127.0.0.1:9000', 'demo', 'demo-secret', 1)
ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, platform_type = EXCLUDED.platform_type, host = EXCLUDED.host,
    app_key = EXCLUDED.app_key, app_secret = EXCLUDED.app_secret, enabled = EXCLUDED.enabled;

-- ABAC 条件求值索引
CREATE INDEX IF NOT EXISTS idx_st_stbprp_b_sttp ON st_stbprp_b(sttp);
CREATE INDEX IF NOT EXISTS idx_st_stbprp_b_addvcd ON st_stbprp_b(addvcd);
CREATE INDEX IF NOT EXISTS idx_st_stbprp_b_bsnm ON st_stbprp_b(bsnm);
CREATE INDEX IF NOT EXISTS idx_st_stbprp_b_rvnm ON st_stbprp_b(rvnm);
CREATE INDEX IF NOT EXISTS idx_st_stbprp_b_bscd ON st_stbprp_b(bscd);

CREATE TABLE IF NOT EXISTS ss_sys_abac_scope (
    scope_key VARCHAR(64) NOT NULL,
    stcd      VARCHAR(32) NOT NULL,
    PRIMARY KEY (scope_key, stcd)
);
CREATE INDEX IF NOT EXISTS idx_ss_sys_abac_scope_stcd ON ss_sys_abac_scope(stcd);

CREATE TABLE IF NOT EXISTS ss_sys_abac_scope_binding (
    scope_key   VARCHAR(64) PRIMARY KEY,
    role_ids    VARCHAR(1000) NOT NULL,
    policy_ver  VARCHAR(64),
    station_ver VARCHAR(64),
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_ss_sys_abac_scope_binding_role ON ss_sys_abac_scope_binding(role_ids);
-- 修复雨情服务：补齐初始化脚本遗漏的三张表（行政区划 / 流域 / 流域站点权重）
CREATE TABLE IF NOT EXISTS st_addvcd_d (
    addvcd   VARCHAR(32) PRIMARY KEY,
    addvnm   VARCHAR(100),
    parentcd VARCHAR(32),
    level    SMALLINT
);
INSERT INTO st_addvcd_d (addvcd, addvnm, parentcd, level) VALUES
    ('420000', '湖北省',   NULL,     1),
    ('420100', '武汉市',   '420000', 2),
    ('420200', '黄石市',   '420000', 2)
ON CONFLICT (addvcd) DO NOTHING;

CREATE TABLE IF NOT EXISTS ss_basin (
    id           VARCHAR(64) PRIMARY KEY,
    basin_code   VARCHAR(64),
    basin_name   VARCHAR(100),
    parent_id    VARCHAR(64),
    basin_level  INTEGER,
    area_code    VARCHAR(32),
    basin_area   NUMERIC(18,4),
    river_name   VARCHAR(100),
    remark       VARCHAR(500),
    create_time  TIMESTAMP,
    update_time  TIMESTAMP
);
INSERT INTO ss_basin (id, basin_code, basin_name, parent_id, basin_level, area_code, basin_area, river_name, remark, create_time, update_time) VALUES
    ('basin_demo_1', 'BASIN-DEMO-1', '演示流域', NULL, 1, '420000', 1000.0000, '演示河', '雨情面雨量演示', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (id) DO NOTHING;

CREATE TABLE IF NOT EXISTS ss_basin_rain_station_weight (
    id           VARCHAR(64) PRIMARY KEY,
    basin_id     VARCHAR(64),
    stcd         VARCHAR(32),
    weight_value NUMERIC(18,6),
    polygon_area NUMERIC(18,4),
    weight_type  VARCHAR(32),
    remark       VARCHAR(500),
    create_time  TIMESTAMP,
    update_time  TIMESTAMP
);
INSERT INTO ss_basin_rain_station_weight (id, basin_id, stcd, weight_value, polygon_area, weight_type, remark, create_time, update_time) VALUES
    ('bw_demo_a', 'basin_demo_1', 'A', 0.600000, 600.0000, 'AREA', '演示A站权重', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('bw_demo_c', 'basin_demo_1', 'C', 0.400000, 400.0000, 'AREA', '演示C站权重', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (id) DO NOTHING;

CREATE INDEX IF NOT EXISTS idx_ss_basin_rs_weight_basin ON ss_basin_rain_station_weight(basin_id);
CREATE INDEX IF NOT EXISTS idx_ss_basin_rs_weight_stcd ON ss_basin_rain_station_weight(stcd);
