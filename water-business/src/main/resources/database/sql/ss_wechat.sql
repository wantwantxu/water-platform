-- ===== 微信公众号模块建表（从 weixin-admin 移植，bixww_ → ss_ 已完成，SQL Server → PostgreSQL）=====
-- 注意：原项目无建表 SQL，以下根据实体字段反推生成。

-- 1. 公众号账号配置
CREATE TABLE IF NOT EXISTS ss_wx_account (
    appid       varchar(64)  PRIMARY KEY,          -- 公众号AppID
    name        varchar(128) NOT NULL,             -- 公众号名称
    type        int4         DEFAULT 0,             -- 账号类型（0普通 1认证）
    verified    boolean      DEFAULT false,         -- 是否认证
    secret      varchar(128) NOT NULL,              -- AppSecret
    token       varchar(128),                       -- 消息校验Token
    aes_key     varchar(256)                        -- 消息加解密密钥
);
COMMENT ON TABLE ss_wx_account IS '微信公众号账号配置';

-- 2. 注册用户
CREATE TABLE IF NOT EXISTS ss_wx_user (
    openid          varchar(64)  PRIMARY KEY,
    name            varchar(128),
    created         timestamp,
    status          varchar(16),
    company         varchar(128),
    mobile          varchar(32),
    idcard          varchar(32),
    nickname        varchar(128),
    head_img_url    varchar(512),
    sex             varchar(8),
    country         varchar(64),
    province        varchar(64),
    city            varchar(64),
    appid           varchar(64),
    subscribe_time  int8,
    subscribe       boolean      DEFAULT false,
    unionid         varchar(64),
    remark          varchar(256),
    tag_ids         varchar(256),
    subscribe_scene varchar(64),
    qr_scene_str    varchar(128)
);
COMMENT ON TABLE ss_wx_user IS '微信公众号注册用户';

-- 3. 粉丝表（与 wx_user 类似，部分功能使用）
CREATE TABLE IF NOT EXISTS ss_wx_fans (
    openid          varchar(64)  PRIMARY KEY,
    appid           varchar(64),
    phone           varchar(32),
    nickname        varchar(128),
    sex             int4,
    city            varchar(64),
    province        varchar(64),
    head_img_url    varchar(512),
    subscribe_time  int8,
    subscribe       boolean      DEFAULT false,
    unionid         varchar(64),
    remark          varchar(256),
    tag_ids         varchar(256),
    subscribe_scene varchar(64),
    qr_scene_str    varchar(128)
);
COMMENT ON TABLE ss_wx_fans IS '微信公众号粉丝';

-- 4. 栏目（分类）
CREATE TABLE IF NOT EXISTS ss_category (
    id            varchar(64) PRIMARY KEY,
    category_name varchar(128)
);
COMMENT ON TABLE ss_category IS '文章栏目/分类';

-- 5. 文章
CREATE TABLE IF NOT EXISTS ss_article (
    id          varchar(64)  PRIMARY KEY,
    category_id varchar(64),
    title       varchar(256),
    source      varchar(128),
    descr       text,
    create_by   varchar(64),
    create_time varchar(32),
    update_by   varchar(64),
    update_time varchar(32),
    model_id    varchar(64)
);
COMMENT ON TABLE ss_article IS '公众号文章';

-- 6. 文章附件
CREATE TABLE IF NOT EXISTS ss_article_files (
    id          varchar(64) PRIMARY KEY,
    title       varchar(256),
    file_path   varchar(512),
    create_time varchar(32),
    type        varchar(32),
    article_id  varchar(64)
);
COMMENT ON TABLE ss_article_files IS '文章附件';

-- 7. 消息记录
CREATE TABLE IF NOT EXISTS ss_wx_msg (
    id          bigserial   PRIMARY KEY,
    appid       varchar(64),
    openid      varchar(64),
    in_out      int2,                         -- 0=接收 1=发送
    msg_type    varchar(32),
    detail      text,                          -- JSON
    create_time timestamp
);
COMMENT ON TABLE ss_wx_msg IS '微信消息记录';

-- 8. 自动回复规则
CREATE TABLE IF NOT EXISTS ss_wx_msg_reply_rule (
    rule_id          bigserial    PRIMARY KEY,
    appid            varchar(64),
    rule_name        varchar(128),
    match_value      varchar(256),
    exact_match      boolean      DEFAULT false,
    reply_type       varchar(32),
    reply_content    text,
    status           boolean      DEFAULT true,
    "desc"           varchar(256),
    effect_time_start time,
    effect_time_end   time,
    priority         int4         DEFAULT 0,
    update_time      timestamp
);
COMMENT ON TABLE ss_wx_msg_reply_rule IS '微信自动回复规则';

-- 9. 模板消息
CREATE TABLE IF NOT EXISTS ss_wx_msg_template (
    id          bigserial    PRIMARY KEY,
    appid       varchar(64),
    template_id varchar(128),
    name        varchar(128),
    title       varchar(256),
    content     text,
    data        text,                          -- JSON数组
    url         varchar(512),
    miniprogram text,                          -- JSON
    status      varchar(16),
    update_time timestamp
);
COMMENT ON TABLE ss_wx_msg_template IS '微信模板消息';

-- 10. 模板消息发送日志
CREATE TABLE IF NOT EXISTS ss_wx_template_msg_log (
    log_id      bigserial    PRIMARY KEY,
    appid       varchar(64),
    touser      varchar(64),
    template_id varchar(128),
    data        text,                          -- JSON数组
    url         varchar(512),
    miniprogram text,                          -- JSON
    send_time   timestamp,
    send_result varchar(256)
);
COMMENT ON TABLE ss_wx_template_msg_log IS '模板消息发送日志';

-- 11. 二维码
CREATE TABLE IF NOT EXISTS ss_wx_qr_code (
    id          bigserial    PRIMARY KEY,
    appid       varchar(64),
    is_temp     boolean,
    scene_str   varchar(256),
    ticket      varchar(512),
    url         varchar(512),
    expire_time timestamp,
    create_time timestamp
);
COMMENT ON TABLE ss_wx_qr_code IS '微信二维码';

-- 12. 用户-站点关联
CREATE TABLE IF NOT EXISTS SS_USERS_STATIONS (
    id      bigserial    PRIMARY KEY,
    user_id varchar(64),
    stcd    varchar(32),
    tm      timestamp,
    status  varchar(16)
);
COMMENT ON TABLE SS_USERS_STATIONS IS '微信用户-测站关联';
CREATE UNIQUE INDEX IF NOT EXISTS idx_ss_users_stations_user_stcd ON SS_USERS_STATIONS(user_id, stcd);
CREATE INDEX IF NOT EXISTS idx_ss_users_stations_stcd ON SS_USERS_STATIONS(stcd);
