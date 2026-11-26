package com.bixww.xcommon.handler;

import cn.hutool.core.util.StrUtil;
import com.bixww.xcommon.annotation.JacksonRequestBody;
import com.bixww.xcommon.util.IOUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException;
import org.springframework.core.MethodParameter;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;

/**
 * 实现WebMvcConfigurer配置addArgumentResolvers的@JacksonRequestBody自定义解析器。
 * 目前，就简单基本jackson组件将json字符串转为目标对象
 */
public class JacksonRequestBodyArgumentResolver implements HandlerMethodArgumentResolver {

    private static final String JSONBODY_ATTRIBUTE = "JSON_REQUEST_BODY";

    /**
     * 设置支持的方法参数类型
     *
     * @param parameter 方法参数
     * @return 支持的类型
     */
    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        // 支持带@MultiRequestBody注解的参数
        return parameter.hasParameterAnnotation(JacksonRequestBody.class);
    }

    /**
     * 参数解析，利用fastjson
     * 注意：非基本类型返回null会报空指针异常，要通过反射或者JSON工具类创建一个空对象
     */
    @Override
    public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer, NativeWebRequest webRequest, WebDataBinderFactory binderFactory) throws Exception {
        ThreadLocal threadLocal = new ThreadLocal();
        threadLocal.set(System.currentTimeMillis());
        String jsonBody = getRequestBody(webRequest);

        Class<?> parameterType = parameter.getParameterType();
        Class clazz = Class.forName(parameterType.getName());
        ObjectMapper mapper = new ObjectMapper();
        Object obj = clazz.newInstance();
        try {
            obj = mapper.readValue(jsonBody, parameterType);
        } catch (UnrecognizedPropertyException e) {

        } catch (Exception e) {
            e.printStackTrace();
        }
/*
        for (; clazz != Object.class; clazz = clazz.getSuperclass()) {
            Method[] methods = clazz.getDeclaredMethods();
            for (Method method : methods) {
                Class[] paramTypes = method.getParameterTypes();
                String methodName = method.getName();
                if (!StrUtil.startWith(methodName, "set")) {
                    continue;
                }
                String fieldName = getFieldName(methodName);
                if (null == root.get(fieldName)) {
                    continue;
                }
                if (null != paramTypes && paramTypes.length > 0) {
                    String paramType = paramTypes[0].getTypeName();
                    JsonNode jsonNode = root.get(fieldName);
                    if (null == jsonNode) {
                        continue;
                    }
                    if ("java.util.Date".equals(paramType)) {
                        String paramValue = jsonNode.asText();
                        if (StrUtil.isNotBlank(paramValue) && !"null".equalsIgnoreCase(paramValue)) {
                            method.invoke(obj, DateUtil.parseDate(paramValue));
                        }
                    }else if ("java.lang.Integer".equals(paramType)) {
                        Integer paramValue = jsonNode.asInt();
                        method.invoke(obj, paramValue);
                    } else if ("java.lang.Float".equals(paramType)) {
                        Double paramValue = jsonNode.asDouble();
                        method.invoke(obj, paramValue);
                    } else if ("java.lang.Double".equals(paramType)) {
                        Double paramValue = jsonNode.asDouble();
                        method.invoke(obj, paramValue);
                    } else if ("java.math.BigDecimal".equals(paramType)) {
                        Double paramValue = jsonNode.asDouble();
                        BigDecimal bigDecimal = new BigDecimal(paramValue);
                        method.invoke(obj, bigDecimal);
                    }
                }
            }
        }
*/
        long start = (long) threadLocal.get();
        System.out.println(System.currentTimeMillis() - start);
        return obj;
    }

    /**
     * 得到泛型
     *
     * @param clazz
     * @param fieldName
     * @return
     */
    private Type[] listGeneric(Class clazz, String fieldName) {
        try {
            Field field = clazz.getDeclaredField(fieldName);
            Type type = field.getGenericType();
            ParameterizedType pt = (ParameterizedType) type;
            Type[] ts = pt.getActualTypeArguments();
            return ts;
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        }
        return null;
    }


    private String getFieldName(String methodName) {
        return StrUtil.lowerFirst(StrUtil.sub(methodName, 3, methodName.length()));
    }

    /**
     * 获取请求体JSON字符串
     */
    private String getRequestBody(NativeWebRequest webRequest) {
        HttpServletRequest servletRequest = webRequest.getNativeRequest(HttpServletRequest.class);

        // 有就直接获取
        String jsonBody = (String) webRequest.getAttribute(JSONBODY_ATTRIBUTE, NativeWebRequest.SCOPE_REQUEST);
        // 没有就从请求中读取
        if (jsonBody == null) {
            try {
                jsonBody = IOUtils.toString(servletRequest.getReader());
                webRequest.setAttribute(JSONBODY_ATTRIBUTE, jsonBody, NativeWebRequest.SCOPE_REQUEST);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        return jsonBody;
    }
}