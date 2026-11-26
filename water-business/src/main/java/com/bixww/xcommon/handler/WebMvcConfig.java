package com.bixww.xcommon.handler;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;

/**
 * 这个类是解决入参时间是字符串，接收类是LocalDateTime的转换问题。
 * 还解决出参类型是LocalDateTime返回时间戳的问题（如果没有这个类则返回的可能是数组）
 *
 * 兼容 Fastjson：通过 converters.add(0, jacksonConverter)，
 * 即便你项目中依赖了 Fastjson，Spring 也会优先询问 Jackson 是否能处理该对象。
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private static final String DATETIME_PATTERN = "yyyy-MM-dd HH:mm:ss";
    private static final String DATE_PATTERN = "yyyy-MM-dd";

    private static final DateTimeFormatter DATETIME_FORMATTER =
            DateTimeFormatter.ofPattern(DATETIME_PATTERN);

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern(DATE_PATTERN);

    /**
     * 1️⃣ GET 参数 String 转时间类型
     */
    @Override
    public void addFormatters(FormatterRegistry registry) {

        // String -> LocalDateTime
        registry.addConverter(String.class, LocalDateTime.class, source -> {
            if (source == null || source.trim().isEmpty()) {
                return null;
            }
            String s = source.trim();
            // 兼容 ISO 格式 "yyyy-MM-ddTHH:mm:ss" 和常规格式 "yyyy-MM-dd HH:mm:ss"
            if (s.contains("T")) {
                return LocalDateTime.parse(s, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
            }
            return LocalDateTime.parse(s, DATETIME_FORMATTER);
        });

        // String -> LocalDate
        registry.addConverter(String.class, LocalDate.class, source -> {
            if (source == null || source.trim().isEmpty()) {
                return null;
            }
            return LocalDate.parse(source.trim(), DATE_FORMATTER);
        });

        // String -> Date
        registry.addConverter(String.class, Date.class, source -> {
            if (source == null || source.trim().isEmpty()) {
                return null;
            }
            LocalDateTime ldt = LocalDateTime.parse(source.trim(), DATETIME_FORMATTER);
            return Date.from(ldt.atZone(ZoneId.systemDefault()).toInstant());
        });
    }

    /**
     * 2️⃣ JSON 入参 & 出参
     */
    @Override
    public void extendMessageConverters(List<HttpMessageConverter<?>> converters) {

        converters.removeIf(c -> c instanceof MappingJackson2HttpMessageConverter);

        MappingJackson2HttpMessageConverter jacksonConverter =
                new MappingJackson2HttpMessageConverter();

        ObjectMapper mapper = new ObjectMapper();
        JavaTimeModule javaTimeModule = new JavaTimeModule();

        // LocalDateTime -> 时间戳
        javaTimeModule.addSerializer(LocalDateTime.class,
                new JsonSerializer<LocalDateTime>() {
                    @Override
                    public void serialize(
                            LocalDateTime value,
                            JsonGenerator gen,
                            SerializerProvider serializers) throws IOException {
                        if (value != null) {
                            gen.writeNumber(
                                    value.atZone(ZoneId.systemDefault())
                                            .toInstant()
                                            .toEpochMilli()
                            );
                        }
                    }
                });

        // LocalDate -> 当天 00:00:00 时间戳
        javaTimeModule.addSerializer(LocalDate.class,
                new JsonSerializer<LocalDate>() {
                    @Override
                    public void serialize(
                            LocalDate value,
                            JsonGenerator gen,
                            SerializerProvider serializers) throws IOException {
                        if (value != null) {
                            gen.writeNumber(
                                    value.atStartOfDay(ZoneId.systemDefault())
                                            .toInstant()
                                            .toEpochMilli()
                            );
                        }
                    }
                });

        // 入参反序列化
        javaTimeModule.addDeserializer(
                LocalDateTime.class,
                new LocalDateTimeDeserializer(DATETIME_FORMATTER)
        );

        javaTimeModule.addDeserializer(
                LocalDate.class,
                new LocalDateDeserializer(DATE_FORMATTER)
        );

        mapper.registerModule(javaTimeModule);
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false); // 忽略未知字段
        mapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, true);
        mapper.configure(SerializationFeature.WRITE_DATE_TIMESTAMPS_AS_NANOSECONDS, false);

        jacksonConverter.setObjectMapper(mapper);

        converters.add(0, jacksonConverter);
    }
}