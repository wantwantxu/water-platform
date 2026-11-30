--
-- PostgreSQL database dump
--

\restrict BK8ZImNPiBJIAcdCQzAqZWSijDNyXrlmAGwUm3IfgllPAjglHCJhhlqvZh9I8Mf

-- Dumped from database version 15.20
-- Dumped by pg_dump version 15.20

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

--
-- Name: pgcrypto; Type: EXTENSION; Schema: -; Owner: -
--

CREATE EXTENSION IF NOT EXISTS pgcrypto WITH SCHEMA public;


--
-- Name: EXTENSION pgcrypto; Type: COMMENT; Schema: -; Owner: -
--

COMMENT ON EXTENSION pgcrypto IS 'cryptographic functions';


SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: ss_article; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ss_article (
    id character varying(64) NOT NULL,
    category_id character varying(64),
    title character varying(256),
    source character varying(128),
    descr text,
    create_by character varying(64),
    create_time character varying(32),
    update_by character varying(64),
    update_time character varying(32),
    model_id character varying(64)
);


--
-- Name: TABLE ss_article; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.ss_article IS '公众号文章';


--
-- Name: ss_article_files; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ss_article_files (
    id character varying(64) NOT NULL,
    title character varying(256),
    file_path character varying(512),
    create_time character varying(32),
    type character varying(32),
    article_id character varying(64)
);


--
-- Name: TABLE ss_article_files; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.ss_article_files IS '文章附件';


--
-- Name: ss_category; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ss_category (
    id character varying(64) NOT NULL,
    category_name character varying(128)
);


--
-- Name: TABLE ss_category; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.ss_category IS '文章栏目/分类';


--
-- Name: ss_config_map_base_layer; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ss_config_map_base_layer (
    id bigint NOT NULL,
    name character varying(200),
    type character varying(50),
    url character varying(1000),
    token character varying(500),
    min_zoom integer DEFAULT 1,
    max_zoom integer DEFAULT 18,
    visible integer DEFAULT 1,
    sort integer DEFAULT 0,
    config_json text,
    sys_id character varying(64),
    create_time timestamp without time zone DEFAULT CURRENT_TIMESTAMP
);


--
-- Name: ss_config_map_base_layer_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.ss_config_map_base_layer_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: ss_config_map_base_layer_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.ss_config_map_base_layer_id_seq OWNED BY public.ss_config_map_base_layer.id;


--
-- Name: ss_config_map_layer; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ss_config_map_layer (
    id bigint NOT NULL,
    layer_code character varying(100),
    layer_name character varying(200),
    layer_type character varying(50),
    data_source_type character varying(50),
    request_url character varying(1000),
    service_type character varying(50),
    icon character varying(200),
    visible integer DEFAULT 0,
    refresh_interval integer,
    style_json text,
    config_json text,
    sys_id character varying(64),
    group_name character varying(100),
    create_time timestamp without time zone DEFAULT CURRENT_TIMESTAMP
);


--
-- Name: ss_config_map_layer_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.ss_config_map_layer_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: ss_config_map_layer_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.ss_config_map_layer_id_seq OWNED BY public.ss_config_map_layer.id;


--
-- Name: ss_iot_thing_event; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ss_iot_thing_event (
    id bigint NOT NULL,
    model_id bigint NOT NULL,
    identifier character varying(64) NOT NULL,
    name character varying(128),
    event_type character varying(16) DEFAULT 'info'::character varying,
    output_data text,
    description character varying(500),
    sort integer DEFAULT 0
);


--
-- Name: TABLE ss_iot_thing_event; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.ss_iot_thing_event IS '物模型-事件';


--
-- Name: COLUMN ss_iot_thing_event.model_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ss_iot_thing_event.model_id IS '物模型 ID';


--
-- Name: COLUMN ss_iot_thing_event.event_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ss_iot_thing_event.event_type IS '事件类型 info/alert/error';


--
-- Name: COLUMN ss_iot_thing_event.output_data; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ss_iot_thing_event.output_data IS '输出参数 JSON 数组';


--
-- Name: ss_iot_thing_event_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.ss_iot_thing_event_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: ss_iot_thing_event_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.ss_iot_thing_event_id_seq OWNED BY public.ss_iot_thing_event.id;


--
-- Name: ss_iot_thing_model; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ss_iot_thing_model (
    id bigint NOT NULL,
    model_code character varying(64) NOT NULL,
    model_name character varying(128) NOT NULL,
    product_key character varying(128),
    category character varying(64),
    version character varying(32) DEFAULT '1.0'::character varying,
    description character varying(500),
    create_time timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    update_time timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    create_by character varying(64),
    update_by character varying(64)
);


--
-- Name: TABLE ss_iot_thing_model; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.ss_iot_thing_model IS '物模型（设备产品物模型定义）';


--
-- Name: COLUMN ss_iot_thing_model.model_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ss_iot_thing_model.model_code IS '模型编码（业务唯一）';


--
-- Name: COLUMN ss_iot_thing_model.model_name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ss_iot_thing_model.model_name IS '模型名称';


--
-- Name: COLUMN ss_iot_thing_model.product_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ss_iot_thing_model.product_key IS '产品标识（TSL profile.productKey）';


--
-- Name: COLUMN ss_iot_thing_model.category; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ss_iot_thing_model.category IS '设备分类';


--
-- Name: COLUMN ss_iot_thing_model.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ss_iot_thing_model.version IS '版本号';


--
-- Name: COLUMN ss_iot_thing_model.description; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ss_iot_thing_model.description IS '描述';


--
-- Name: ss_iot_thing_model_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.ss_iot_thing_model_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: ss_iot_thing_model_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.ss_iot_thing_model_id_seq OWNED BY public.ss_iot_thing_model.id;


--
-- Name: ss_iot_thing_property; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ss_iot_thing_property (
    id bigint NOT NULL,
    model_id bigint NOT NULL,
    identifier character varying(64) NOT NULL,
    name character varying(128),
    data_type character varying(32) NOT NULL,
    specs text,
    access_mode character varying(8) DEFAULT 'rw'::character varying,
    unit character varying(32),
    value_source character varying(16) NOT NULL,
    calc_method character varying(16),
    calc_config text,
    sort integer DEFAULT 0
);


--
-- Name: TABLE ss_iot_thing_property; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.ss_iot_thing_property IS '物模型-属性';


--
-- Name: COLUMN ss_iot_thing_property.model_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ss_iot_thing_property.model_id IS '物模型 ID';


--
-- Name: COLUMN ss_iot_thing_property.identifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ss_iot_thing_property.identifier IS '属性标识符';


--
-- Name: COLUMN ss_iot_thing_property.data_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ss_iot_thing_property.data_type IS '数据类型 double/int/string/bool/enum/struct/array';


--
-- Name: COLUMN ss_iot_thing_property.specs; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ss_iot_thing_property.specs IS '嵌套结构 JSON（struct/array 时）';


--
-- Name: COLUMN ss_iot_thing_property.access_mode; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ss_iot_thing_property.access_mode IS '读写模式 rw/r';


--
-- Name: COLUMN ss_iot_thing_property.value_source; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ss_iot_thing_property.value_source IS '值来源 device_upload/calc/system/manual';


--
-- Name: COLUMN ss_iot_thing_property.calc_method; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ss_iot_thing_property.calc_method IS '计算方式 java_bean/expression/sql/python/script';


--
-- Name: COLUMN ss_iot_thing_property.calc_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ss_iot_thing_property.calc_config IS '计算配置 JSON（按 calc_method）';


--
-- Name: ss_iot_thing_property_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.ss_iot_thing_property_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: ss_iot_thing_property_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.ss_iot_thing_property_id_seq OWNED BY public.ss_iot_thing_property.id;


--
-- Name: ss_iot_thing_service_def; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ss_iot_thing_service_def (
    id bigint NOT NULL,
    model_id bigint NOT NULL,
    identifier character varying(64) NOT NULL,
    name character varying(128),
    call_type character varying(8) DEFAULT 'async'::character varying,
    input_data text,
    output_data text,
    description character varying(500),
    sort integer DEFAULT 0
);


--
-- Name: TABLE ss_iot_thing_service_def; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.ss_iot_thing_service_def IS '物模型-服务';


--
-- Name: COLUMN ss_iot_thing_service_def.model_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ss_iot_thing_service_def.model_id IS '物模型 ID';


--
-- Name: COLUMN ss_iot_thing_service_def.call_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ss_iot_thing_service_def.call_type IS '调用方式 async/sync';


--
-- Name: COLUMN ss_iot_thing_service_def.input_data; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ss_iot_thing_service_def.input_data IS '输入参数 JSON 数组';


--
-- Name: COLUMN ss_iot_thing_service_def.output_data; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ss_iot_thing_service_def.output_data IS '输出参数 JSON 数组';


--
-- Name: ss_iot_thing_service_def_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.ss_iot_thing_service_def_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: ss_iot_thing_service_def_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.ss_iot_thing_service_def_id_seq OWNED BY public.ss_iot_thing_service_def.id;


--
-- Name: ss_sys_data_policy; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ss_sys_data_policy (
    id character varying(36) NOT NULL,
    name character varying(100) NOT NULL,
    description character varying(500),
    expression text NOT NULL,
    priority integer DEFAULT 0,
    effect character varying(10) DEFAULT 'ALLOW'::character varying,
    role_id character varying(36),
    create_time timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    update_time timestamp without time zone DEFAULT CURRENT_TIMESTAMP
);


--
-- Name: ss_sys_dept; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ss_sys_dept (
    id character varying(64) NOT NULL,
    name character varying(100),
    pid character varying(64),
    status integer DEFAULT 1,
    create_date timestamp without time zone DEFAULT CURRENT_TIMESTAMP
);


--
-- Name: ss_sys_menu; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ss_sys_menu (
    id character varying(64) NOT NULL,
    name character varying(100),
    pid character varying(64),
    icon character varying(100),
    path character varying(255),
    is_show integer DEFAULT 1,
    create_date timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    permission character varying(150),
    sort integer DEFAULT 0,
    type integer,
    component character varying(255),
    sys_id character varying(64) DEFAULT '0'::character varying
);


--
-- Name: ss_sys_operation_log; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ss_sys_operation_log (
    id bigint NOT NULL,
    user_id character varying(64),
    username character varying(100),
    ip_address character varying(64),
    user_agent text,
    module character varying(100),
    operation character varying(100),
    request_uri character varying(255),
    request_method character varying(20),
    class_method character varying(255),
    request_params text,
    response_data text,
    log_type character varying(30),
    status character varying(10),
    error_msg text,
    cost_time_ms bigint,
    create_time timestamp without time zone DEFAULT CURRENT_TIMESTAMP
);


--
-- Name: ss_sys_operation_log_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.ss_sys_operation_log_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: ss_sys_operation_log_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.ss_sys_operation_log_id_seq OWNED BY public.ss_sys_operation_log.id;


--
-- Name: ss_sys_role; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ss_sys_role (
    id character varying(64) NOT NULL,
    name character varying(100),
    description character varying(500),
    data_scope character varying(50),
    create_date timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    modified_date timestamp without time zone
);


--
-- Name: ss_sys_roles_layers; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ss_sys_roles_layers (
    id character varying(64) NOT NULL,
    role_id character varying(64) NOT NULL,
    layer_id bigint NOT NULL
);


--
-- Name: ss_sys_roles_menus; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ss_sys_roles_menus (
    id character varying(64) NOT NULL,
    menu_id character varying(64) NOT NULL,
    role_id character varying(64) NOT NULL
);


--
-- Name: ss_sys_roles_systems; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ss_sys_roles_systems (
    id character varying(64) NOT NULL,
    role_id character varying(64) NOT NULL,
    system_id character varying(64) NOT NULL
);


--
-- Name: ss_sys_system; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ss_sys_system (
    id character varying(64) NOT NULL,
    name character varying(100),
    code character varying(100),
    icon character varying(100),
    description character varying(500),
    sort integer DEFAULT 0,
    status integer DEFAULT 1,
    create_date timestamp without time zone DEFAULT CURRENT_TIMESTAMP
);


--
-- Name: ss_sys_user; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ss_sys_user (
    id character varying(64) NOT NULL,
    email character varying(255),
    status smallint DEFAULT 1 NOT NULL,
    password character varying(255) NOT NULL,
    username character varying(100) NOT NULL,
    phone character varying(50),
    create_time timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    password_modified_date timestamp without time zone,
    name character varying(100),
    sex character varying(10),
    login_date timestamp without time zone,
    login_ip character varying(64),
    last_login_date timestamp without time zone,
    last_login_ip character varying(64),
    last_failed_login_date timestamp without time zone,
    failed_login_attempts bigint DEFAULT 0,
    lockout integer DEFAULT 0,
    lockout_date timestamp without time zone,
    wechat_id character varying(100),
    comments character varying(1000),
    addvcd character varying(50)
);


--
-- Name: ss_sys_users_depts; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ss_sys_users_depts (
    id character varying(64) NOT NULL,
    user_id character varying(64) NOT NULL,
    dept_id character varying(64) NOT NULL
);


--
-- Name: ss_sys_users_roles; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ss_sys_users_roles (
    id character varying(64) NOT NULL,
    user_id character varying(64) NOT NULL,
    role_id character varying(64) NOT NULL
);


--
-- Name: ss_users_stations; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ss_users_stations (
    id bigint NOT NULL,
    user_id character varying(64),
    stcd character varying(32),
    tm timestamp without time zone,
    status character varying(16)
);


--
-- Name: TABLE ss_users_stations; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.ss_users_stations IS '微信用户-测站关联';


--
-- Name: ss_users_stations_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.ss_users_stations_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: ss_users_stations_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.ss_users_stations_id_seq OWNED BY public.ss_users_stations.id;


--
-- Name: ss_video_org; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ss_video_org (
    id character varying(64) NOT NULL,
    parent_id character varying(64),
    name character varying(200),
    node_type character varying(30),
    platform_type character varying(30),
    device_type character varying(50),
    channel_no character varying(50),
    ip character varying(64),
    status integer DEFAULT 1,
    stream_url character varying(500),
    stcd character varying(32),
    sort integer DEFAULT 0,
    create_time timestamp without time zone DEFAULT CURRENT_TIMESTAMP
);


--
-- Name: ss_video_platform; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ss_video_platform (
    id character varying(64) NOT NULL,
    name character varying(200),
    platform_type character varying(30),
    host character varying(255),
    app_key character varying(255),
    app_secret character varying(255),
    enabled integer DEFAULT 1,
    last_sync_time timestamp without time zone,
    create_time timestamp without time zone DEFAULT CURRENT_TIMESTAMP
);


--
-- Name: ss_wx_account; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ss_wx_account (
    appid character varying(64) NOT NULL,
    name character varying(128) NOT NULL,
    type integer DEFAULT 0,
    verified boolean DEFAULT false,
    secret character varying(128) NOT NULL,
    token character varying(128),
    aes_key character varying(256)
);


--
-- Name: TABLE ss_wx_account; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.ss_wx_account IS '微信公众号账号配置';


--
-- Name: ss_wx_fans; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ss_wx_fans (
    openid character varying(64) NOT NULL,
    appid character varying(64),
    phone character varying(32),
    nickname character varying(128),
    sex integer,
    city character varying(64),
    province character varying(64),
    head_img_url character varying(512),
    subscribe_time bigint,
    subscribe boolean DEFAULT false,
    unionid character varying(64),
    remark character varying(256),
    tag_ids character varying(256),
    subscribe_scene character varying(64),
    qr_scene_str character varying(128)
);


--
-- Name: TABLE ss_wx_fans; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.ss_wx_fans IS '微信公众号粉丝';


--
-- Name: ss_wx_msg; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ss_wx_msg (
    id bigint NOT NULL,
    appid character varying(64),
    openid character varying(64),
    in_out smallint,
    msg_type character varying(32),
    detail text,
    create_time timestamp without time zone
);


--
-- Name: TABLE ss_wx_msg; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.ss_wx_msg IS '微信消息记录';


--
-- Name: ss_wx_msg_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.ss_wx_msg_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: ss_wx_msg_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.ss_wx_msg_id_seq OWNED BY public.ss_wx_msg.id;


--
-- Name: ss_wx_msg_reply_rule; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ss_wx_msg_reply_rule (
    rule_id bigint NOT NULL,
    appid character varying(64),
    rule_name character varying(128),
    match_value character varying(256),
    exact_match boolean DEFAULT false,
    reply_type character varying(32),
    reply_content text,
    status boolean DEFAULT true,
    "desc" character varying(256),
    effect_time_start time without time zone,
    effect_time_end time without time zone,
    priority integer DEFAULT 0,
    update_time timestamp without time zone
);


--
-- Name: TABLE ss_wx_msg_reply_rule; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.ss_wx_msg_reply_rule IS '微信自动回复规则';


--
-- Name: ss_wx_msg_reply_rule_rule_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.ss_wx_msg_reply_rule_rule_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: ss_wx_msg_reply_rule_rule_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.ss_wx_msg_reply_rule_rule_id_seq OWNED BY public.ss_wx_msg_reply_rule.rule_id;


--
-- Name: ss_wx_msg_template; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ss_wx_msg_template (
    id bigint NOT NULL,
    appid character varying(64),
    template_id character varying(128),
    name character varying(128),
    title character varying(256),
    content text,
    data text,
    url character varying(512),
    miniprogram text,
    status character varying(16),
    update_time timestamp without time zone
);


--
-- Name: TABLE ss_wx_msg_template; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.ss_wx_msg_template IS '微信模板消息';


--
-- Name: ss_wx_msg_template_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.ss_wx_msg_template_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: ss_wx_msg_template_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.ss_wx_msg_template_id_seq OWNED BY public.ss_wx_msg_template.id;


--
-- Name: ss_wx_qr_code; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ss_wx_qr_code (
    id bigint NOT NULL,
    appid character varying(64),
    is_temp boolean,
    scene_str character varying(256),
    ticket character varying(512),
    url character varying(512),
    expire_time timestamp without time zone,
    create_time timestamp without time zone
);


--
-- Name: TABLE ss_wx_qr_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.ss_wx_qr_code IS '微信二维码';


--
-- Name: ss_wx_qr_code_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.ss_wx_qr_code_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: ss_wx_qr_code_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.ss_wx_qr_code_id_seq OWNED BY public.ss_wx_qr_code.id;


--
-- Name: ss_wx_template_msg_log; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ss_wx_template_msg_log (
    log_id bigint NOT NULL,
    appid character varying(64),
    touser character varying(64),
    template_id character varying(128),
    data text,
    url character varying(512),
    miniprogram text,
    send_time timestamp without time zone,
    send_result character varying(256)
);


--
-- Name: TABLE ss_wx_template_msg_log; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.ss_wx_template_msg_log IS '模板消息发送日志';


--
-- Name: ss_wx_template_msg_log_log_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.ss_wx_template_msg_log_log_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: ss_wx_template_msg_log_log_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.ss_wx_template_msg_log_log_id_seq OWNED BY public.ss_wx_template_msg_log.log_id;


--
-- Name: ss_wx_user; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ss_wx_user (
    openid character varying(64) NOT NULL,
    name character varying(128),
    created timestamp without time zone,
    status character varying(16),
    company character varying(128),
    mobile character varying(32),
    idcard character varying(32),
    nickname character varying(128),
    head_img_url character varying(512),
    sex character varying(8),
    country character varying(64),
    province character varying(64),
    city character varying(64),
    appid character varying(64),
    subscribe_time bigint,
    subscribe boolean DEFAULT false,
    unionid character varying(64),
    remark character varying(256),
    tag_ids character varying(256),
    subscribe_scene character varying(64),
    qr_scene_str character varying(128)
);


--
-- Name: TABLE ss_wx_user; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.ss_wx_user IS '微信公众号注册用户';


--
-- Name: st_pptn_r; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.st_pptn_r (
    stcd character varying(32) NOT NULL,
    tm timestamp without time zone NOT NULL,
    drp numeric(18,4),
    intv numeric(18,4),
    pdr numeric(18,4),
    dyp numeric(18,4),
    wth character varying(32)
);


--
-- Name: st_river_r; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.st_river_r (
    stcd character varying(32) NOT NULL,
    tm timestamp without time zone NOT NULL,
    z numeric(18,4),
    q numeric(18,4),
    xsa numeric(18,4),
    xsavv numeric(18,4),
    xsmxv numeric(18,4),
    flwchrcd character varying(32),
    wptn character varying(32),
    msqmt character varying(32),
    msamt character varying(32),
    msvmt character varying(32)
);


--
-- Name: st_rsvr_r; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.st_rsvr_r (
    stcd character varying(32) NOT NULL,
    tm timestamp without time zone NOT NULL,
    rz numeric(18,4),
    inq numeric(18,4),
    w numeric(18,4),
    blrz numeric(18,4),
    otq numeric(18,4),
    rwchrcd character varying(32),
    rwptn character varying(32),
    inqdr numeric(18,4),
    msqmt character varying(32)
);


--
-- Name: st_rsvrfcch_b; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.st_rsvrfcch_b (
    stcd character varying(32) NOT NULL,
    rsvrtp character varying(32),
    normz numeric(18,4),
    ckflz numeric(18,4),
    dsflz numeric(18,4),
    fldcp numeric(18,4)
);


--
-- Name: st_rsvrfsr_b; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.st_rsvrfsr_b (
    stcd character varying(32) NOT NULL,
    fsltdz numeric(18,4),
    fsltdw numeric(18,4)
);


--
-- Name: st_rvfcch_b; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.st_rvfcch_b (
    stcd character varying(32) NOT NULL,
    wrz numeric(18,4),
    grz numeric(18,4),
    grq numeric(18,4)
);


--
-- Name: st_stbprp_b; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.st_stbprp_b (
    stcd character varying(32) NOT NULL,
    stnm character varying(255),
    sttp character varying(32),
    bsnm character varying(255),
    addvcd character varying(50),
    rvnm character varying(255),
    lgtd double precision,
    lttd double precision,
    phcd character varying(100),
    comments character varying(1000),
    hnnm character varying(200),
    stlc character varying(500)
);


--
-- Name: st_zqrl_b; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.st_zqrl_b (
    stcd character varying(32) NOT NULL,
    lnnm character varying(100) NOT NULL,
    bgtm timestamp without time zone NOT NULL,
    ptno numeric(18,4) NOT NULL,
    z numeric(18,4),
    q numeric(18,4),
    comments character varying(500),
    moditime timestamp without time zone DEFAULT CURRENT_TIMESTAMP
);


--
-- Name: st_zvarl_b; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.st_zvarl_b (
    stcd character varying(32) NOT NULL,
    mstm timestamp without time zone NOT NULL,
    ptno numeric(18,4) NOT NULL,
    rz numeric(18,4),
    w numeric(18,4),
    wsfa numeric(18,4),
    moditime timestamp without time zone DEFAULT CURRENT_TIMESTAMP
);


--
-- Name: sys_portal_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.sys_portal_config (
    id bigint NOT NULL,
    system_code character varying(64) NOT NULL,
    config_key character varying(128) NOT NULL,
    config_value text,
    config_name character varying(128),
    config_group character varying(64),
    sort integer DEFAULT 0,
    description character varying(255)
);


--
-- Name: TABLE sys_portal_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.sys_portal_config IS '门户参数配置';


--
-- Name: COLUMN sys_portal_config.system_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sys_portal_config.system_code IS '归属系统编码（hydrolink / waterhub 等）';


--
-- Name: COLUMN sys_portal_config.config_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sys_portal_config.config_key IS '参数键（如 rainWarn_1h / map_center）';


--
-- Name: COLUMN sys_portal_config.config_value; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sys_portal_config.config_value IS '参数值（JSON 字符串）';


--
-- Name: COLUMN sys_portal_config.config_name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sys_portal_config.config_name IS '参数中文名（界面展示）';


--
-- Name: COLUMN sys_portal_config.config_group; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sys_portal_config.config_group IS '分组（rainWarn / map 等）';


--
-- Name: COLUMN sys_portal_config.sort; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sys_portal_config.sort IS '排序';


--
-- Name: COLUMN sys_portal_config.description; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sys_portal_config.description IS '描述';


--
-- Name: sys_portal_config_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.sys_portal_config_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: sys_portal_config_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.sys_portal_config_id_seq OWNED BY public.sys_portal_config.id;


--
-- Name: ss_config_map_base_layer id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_config_map_base_layer ALTER COLUMN id SET DEFAULT nextval('public.ss_config_map_base_layer_id_seq'::regclass);


--
-- Name: ss_config_map_layer id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_config_map_layer ALTER COLUMN id SET DEFAULT nextval('public.ss_config_map_layer_id_seq'::regclass);


--
-- Name: ss_iot_thing_event id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_iot_thing_event ALTER COLUMN id SET DEFAULT nextval('public.ss_iot_thing_event_id_seq'::regclass);


--
-- Name: ss_iot_thing_model id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_iot_thing_model ALTER COLUMN id SET DEFAULT nextval('public.ss_iot_thing_model_id_seq'::regclass);


--
-- Name: ss_iot_thing_property id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_iot_thing_property ALTER COLUMN id SET DEFAULT nextval('public.ss_iot_thing_property_id_seq'::regclass);


--
-- Name: ss_iot_thing_service_def id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_iot_thing_service_def ALTER COLUMN id SET DEFAULT nextval('public.ss_iot_thing_service_def_id_seq'::regclass);


--
-- Name: ss_sys_operation_log id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_sys_operation_log ALTER COLUMN id SET DEFAULT nextval('public.ss_sys_operation_log_id_seq'::regclass);


--
-- Name: ss_users_stations id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_users_stations ALTER COLUMN id SET DEFAULT nextval('public.ss_users_stations_id_seq'::regclass);


--
-- Name: ss_wx_msg id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_wx_msg ALTER COLUMN id SET DEFAULT nextval('public.ss_wx_msg_id_seq'::regclass);


--
-- Name: ss_wx_msg_reply_rule rule_id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_wx_msg_reply_rule ALTER COLUMN rule_id SET DEFAULT nextval('public.ss_wx_msg_reply_rule_rule_id_seq'::regclass);


--
-- Name: ss_wx_msg_template id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_wx_msg_template ALTER COLUMN id SET DEFAULT nextval('public.ss_wx_msg_template_id_seq'::regclass);


--
-- Name: ss_wx_qr_code id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_wx_qr_code ALTER COLUMN id SET DEFAULT nextval('public.ss_wx_qr_code_id_seq'::regclass);


--
-- Name: ss_wx_template_msg_log log_id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_wx_template_msg_log ALTER COLUMN log_id SET DEFAULT nextval('public.ss_wx_template_msg_log_log_id_seq'::regclass);


--
-- Name: sys_portal_config id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.sys_portal_config ALTER COLUMN id SET DEFAULT nextval('public.sys_portal_config_id_seq'::regclass);


--
-- Name: ss_article_files ss_article_files_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_article_files
    ADD CONSTRAINT ss_article_files_pkey PRIMARY KEY (id);


--
-- Name: ss_article ss_article_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_article
    ADD CONSTRAINT ss_article_pkey PRIMARY KEY (id);


--
-- Name: ss_category ss_category_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_category
    ADD CONSTRAINT ss_category_pkey PRIMARY KEY (id);


--
-- Name: ss_config_map_base_layer ss_config_map_base_layer_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_config_map_base_layer
    ADD CONSTRAINT ss_config_map_base_layer_pkey PRIMARY KEY (id);


--
-- Name: ss_config_map_layer ss_config_map_layer_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_config_map_layer
    ADD CONSTRAINT ss_config_map_layer_pkey PRIMARY KEY (id);


--
-- Name: ss_iot_thing_event ss_iot_thing_event_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_iot_thing_event
    ADD CONSTRAINT ss_iot_thing_event_pkey PRIMARY KEY (id);


--
-- Name: ss_iot_thing_model ss_iot_thing_model_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_iot_thing_model
    ADD CONSTRAINT ss_iot_thing_model_pkey PRIMARY KEY (id);


--
-- Name: ss_iot_thing_model ss_iot_thing_model_uk; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_iot_thing_model
    ADD CONSTRAINT ss_iot_thing_model_uk UNIQUE (model_code);


--
-- Name: ss_iot_thing_property ss_iot_thing_property_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_iot_thing_property
    ADD CONSTRAINT ss_iot_thing_property_pkey PRIMARY KEY (id);


--
-- Name: ss_iot_thing_service_def ss_iot_thing_service_def_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_iot_thing_service_def
    ADD CONSTRAINT ss_iot_thing_service_def_pkey PRIMARY KEY (id);


--
-- Name: ss_sys_data_policy ss_sys_data_policy_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_sys_data_policy
    ADD CONSTRAINT ss_sys_data_policy_pkey PRIMARY KEY (id);


--
-- Name: ss_sys_dept ss_sys_dept_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_sys_dept
    ADD CONSTRAINT ss_sys_dept_pkey PRIMARY KEY (id);


--
-- Name: ss_sys_menu ss_sys_menu_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_sys_menu
    ADD CONSTRAINT ss_sys_menu_pkey PRIMARY KEY (id);


--
-- Name: ss_sys_operation_log ss_sys_operation_log_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_sys_operation_log
    ADD CONSTRAINT ss_sys_operation_log_pkey PRIMARY KEY (id);


--
-- Name: ss_sys_role ss_sys_role_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_sys_role
    ADD CONSTRAINT ss_sys_role_pkey PRIMARY KEY (id);


--
-- Name: ss_sys_roles_layers ss_sys_roles_layers_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_sys_roles_layers
    ADD CONSTRAINT ss_sys_roles_layers_pkey PRIMARY KEY (id);


--
-- Name: ss_sys_roles_layers ss_sys_roles_layers_role_id_layer_id_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_sys_roles_layers
    ADD CONSTRAINT ss_sys_roles_layers_role_id_layer_id_key UNIQUE (role_id, layer_id);


--
-- Name: ss_sys_roles_menus ss_sys_roles_menus_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_sys_roles_menus
    ADD CONSTRAINT ss_sys_roles_menus_pkey PRIMARY KEY (id);


--
-- Name: ss_sys_roles_menus ss_sys_roles_menus_role_id_menu_id_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_sys_roles_menus
    ADD CONSTRAINT ss_sys_roles_menus_role_id_menu_id_key UNIQUE (role_id, menu_id);


--
-- Name: ss_sys_roles_systems ss_sys_roles_systems_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_sys_roles_systems
    ADD CONSTRAINT ss_sys_roles_systems_pkey PRIMARY KEY (id);


--
-- Name: ss_sys_roles_systems ss_sys_roles_systems_role_id_system_id_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_sys_roles_systems
    ADD CONSTRAINT ss_sys_roles_systems_role_id_system_id_key UNIQUE (role_id, system_id);


--
-- Name: ss_sys_system ss_sys_system_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_sys_system
    ADD CONSTRAINT ss_sys_system_pkey PRIMARY KEY (id);


--
-- Name: ss_sys_user ss_sys_user_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_sys_user
    ADD CONSTRAINT ss_sys_user_pkey PRIMARY KEY (id);


--
-- Name: ss_sys_user ss_sys_user_username_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_sys_user
    ADD CONSTRAINT ss_sys_user_username_key UNIQUE (username);


--
-- Name: ss_sys_users_depts ss_sys_users_depts_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_sys_users_depts
    ADD CONSTRAINT ss_sys_users_depts_pkey PRIMARY KEY (id);


--
-- Name: ss_sys_users_depts ss_sys_users_depts_user_id_dept_id_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_sys_users_depts
    ADD CONSTRAINT ss_sys_users_depts_user_id_dept_id_key UNIQUE (user_id, dept_id);


--
-- Name: ss_sys_users_roles ss_sys_users_roles_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_sys_users_roles
    ADD CONSTRAINT ss_sys_users_roles_pkey PRIMARY KEY (id);


--
-- Name: ss_sys_users_roles ss_sys_users_roles_user_id_role_id_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_sys_users_roles
    ADD CONSTRAINT ss_sys_users_roles_user_id_role_id_key UNIQUE (user_id, role_id);


--
-- Name: ss_users_stations ss_users_stations_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_users_stations
    ADD CONSTRAINT ss_users_stations_pkey PRIMARY KEY (id);


--
-- Name: ss_video_org ss_video_org_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_video_org
    ADD CONSTRAINT ss_video_org_pkey PRIMARY KEY (id);


--
-- Name: ss_video_platform ss_video_platform_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_video_platform
    ADD CONSTRAINT ss_video_platform_pkey PRIMARY KEY (id);


--
-- Name: ss_wx_account ss_wx_account_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_wx_account
    ADD CONSTRAINT ss_wx_account_pkey PRIMARY KEY (appid);


--
-- Name: ss_wx_fans ss_wx_fans_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_wx_fans
    ADD CONSTRAINT ss_wx_fans_pkey PRIMARY KEY (openid);


--
-- Name: ss_wx_msg ss_wx_msg_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_wx_msg
    ADD CONSTRAINT ss_wx_msg_pkey PRIMARY KEY (id);


--
-- Name: ss_wx_msg_reply_rule ss_wx_msg_reply_rule_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_wx_msg_reply_rule
    ADD CONSTRAINT ss_wx_msg_reply_rule_pkey PRIMARY KEY (rule_id);


--
-- Name: ss_wx_msg_template ss_wx_msg_template_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_wx_msg_template
    ADD CONSTRAINT ss_wx_msg_template_pkey PRIMARY KEY (id);


--
-- Name: ss_wx_qr_code ss_wx_qr_code_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_wx_qr_code
    ADD CONSTRAINT ss_wx_qr_code_pkey PRIMARY KEY (id);


--
-- Name: ss_wx_template_msg_log ss_wx_template_msg_log_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_wx_template_msg_log
    ADD CONSTRAINT ss_wx_template_msg_log_pkey PRIMARY KEY (log_id);


--
-- Name: ss_wx_user ss_wx_user_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ss_wx_user
    ADD CONSTRAINT ss_wx_user_pkey PRIMARY KEY (openid);


--
-- Name: st_pptn_r st_pptn_r_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.st_pptn_r
    ADD CONSTRAINT st_pptn_r_pkey PRIMARY KEY (stcd, tm);


--
-- Name: st_river_r st_river_r_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.st_river_r
    ADD CONSTRAINT st_river_r_pkey PRIMARY KEY (stcd, tm);


--
-- Name: st_rsvr_r st_rsvr_r_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.st_rsvr_r
    ADD CONSTRAINT st_rsvr_r_pkey PRIMARY KEY (stcd, tm);


--
-- Name: st_rsvrfcch_b st_rsvrfcch_b_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.st_rsvrfcch_b
    ADD CONSTRAINT st_rsvrfcch_b_pkey PRIMARY KEY (stcd);


--
-- Name: st_rsvrfsr_b st_rsvrfsr_b_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.st_rsvrfsr_b
    ADD CONSTRAINT st_rsvrfsr_b_pkey PRIMARY KEY (stcd);


--
-- Name: st_rvfcch_b st_rvfcch_b_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.st_rvfcch_b
    ADD CONSTRAINT st_rvfcch_b_pkey PRIMARY KEY (stcd);


--
-- Name: st_stbprp_b st_stbprp_b_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.st_stbprp_b
    ADD CONSTRAINT st_stbprp_b_pkey PRIMARY KEY (stcd);


--
-- Name: st_zqrl_b st_zqrl_b_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.st_zqrl_b
    ADD CONSTRAINT st_zqrl_b_pkey PRIMARY KEY (stcd, lnnm, bgtm, ptno);


--
-- Name: st_zvarl_b st_zvarl_b_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.st_zvarl_b
    ADD CONSTRAINT st_zvarl_b_pkey PRIMARY KEY (stcd, mstm, ptno);


--
-- Name: sys_portal_config sys_portal_config_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.sys_portal_config
    ADD CONSTRAINT sys_portal_config_pkey PRIMARY KEY (id);


--
-- Name: sys_portal_config sys_portal_config_uk; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.sys_portal_config
    ADD CONSTRAINT sys_portal_config_uk UNIQUE (system_code, config_key);


--
-- PostgreSQL database dump complete
--

\unrestrict BK8ZImNPiBJIAcdCQzAqZWSijDNyXrlmAGwUm3IfgllPAjglHCJhhlqvZh9I8Mf

