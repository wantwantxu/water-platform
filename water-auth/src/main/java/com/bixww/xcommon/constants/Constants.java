package com.bixww.xcommon.constants;

import java.nio.charset.Charset;
import java.util.function.BinaryOperator;

import com.fasterxml.jackson.databind.ObjectMapper;

/**
 *
 * Constants
 *
 */
public class Constants {
    /**
     * Json Mapper
     */
    public static final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 默认字符编码名称
     *
     * Default CharSet Name
     */
    public static final String DEFAULT_CHARSET_NAME = "UTF-8";
    /**
     * 默认字符编码
     *
     * Default CharSet
     */
    public static final Charset DEFAULT_CHARSET = Charset.forName(DEFAULT_CHARSET_NAME);
    /**
     * 间隔符
     *
     * separator
     */
    public static final String SEPARATOR = "/";
    /**
     * 空白字符串
     *
     * blank
     */
    public static final String BLANK = "";
    /**
     * 点
     *
     * dot
     */
    public static final String DOT = ".";
    /**
     * 下划线
     *
     * underline
     */
    public static final String UNDERLINE = "_";
    /**
     * 空格
     *
     * blank space
     */
    public static final String BLANK_SPACE = " ";
    /**
     * 逗号分隔符
     *
     * comma delimited
     */
    public static final String COMMA_DELIMITED = ",";
    /**
     * 逗号分隔符
     *
     * comma delimited
     */
    public static final char COMMA = ',';

    public static final String SEMICOLON = ";";

    /**
     * 菜单树根节点
     */
    public  static final Long MENU_TREE_ROOT_ID = -1L;

    /**
     * 菜单
     */
    public  static final String MENU = "0";

    /**
     * 编码
     */
    public  static final String UTF8 = "UTF-8";

    /**
     * JSON 资源
     */
    public  static final String CONTENT_TYPE = "application/json; charset=utf-8";

    /**
     * 成功标记
     */
    public  static final Integer SUCCESS = 200;

    /**
     * 失败标记
     */
    public  static final Integer FAIL = 500;

    /**
     * 当前页
     */
    public  static final String CURRENT = "current";

    /**
     * size
     */
    public  static final String SIZE = "size";

    /**
     * 请求开始时间
     */
    public  static final String REQUEST_START_TIME = "REQUEST-START-TIME";



    /**
     * 角色前缀
     */
    public  static final String ROLE = "ROLE_";

    /**
     * 前缀
     */
    public  static final String PROJECT_PREFIX = "pig";

    /**
     * 内部
     */
    public  static final String FROM_IN = "Y";

    /**
     * 标志
     */
    public  static final String FROM = "from";

    /**
     * 请求header
     */
    public  static final String HEADER_FROM_IN = FROM + "=" + FROM_IN;

    /**
     * 默认登录URL
     */
    public  static final String OAUTH_TOKEN_URL = "/oauth2/token";

    /**
     * grant_type
     */
    public  static final String REFRESH_TOKEN = "refresh_token";

    /**
     * 手机号登录
     */
    public  static final String APP = "app";

    /**
     * {bcrypt} 加密的特征码
     */
    public  static final String BCRYPT = "{bcrypt}";

    /**
     * {noop} 加密的特征码
     */
    public  static final String NOOP = "{noop}";

    /***
     * 资源服务器默认bean名称
     */
    public  static final String RESOURCE_SERVER_CONFIGURER = "resourceServerConfigurerAdapter";

    /**
     * 用户名
     */
    public  static final String USERNAME = "username";

    /**
     * 用户信息
     */
    public  static final String DETAILS_USER = "user_info";

    /**
     * 协议字段
     */
    public  static final String DETAILS_LICENSE = "license";

    /**
     * 验证码有效期,默认 60秒
     */
    public  static final long CODE_TIME = 60;

    /**
     * 验证码长度
     */
    public  static final String CODE_SIZE = "6";

    /**
     * 客户端模式
     */
    public  static final String CLIENT_CREDENTIALS = "client_credentials";

    /**
     * 客户端ID
     */
    public  static final String CLIENT_ID = "clientId";

    /**
     * 短信登录 参数名称
     */
    public  static final String SMS_PARAMETER_NAME = "phone";

    /**
     * 授权码模式confirm
     */
    public  static final String CUSTOM_CONSENT_PAGE_URI = "/token/confirm_access";


    /**
     * @return deafult meger function
     */
    public static <T> BinaryOperator<T> defaultMegerFunction() {
        return (first, second) -> first;
    }
}
