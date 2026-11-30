package com.bixww.xcommon.util;


import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class CollectionUtils extends cn.hutool.core.collection.CollectionUtil {

    /**
     * 1. 基础版：用默认分隔符 "," 拼接集合元素
     *
     * @param collection 待拼接集合（支持 List、Set 等所有 Collection 实现类）
     * @param <T>        集合元素类型（支持任意引用类型）
     * @return 拼接后的字符串（空集合/Null 返回空串 ""）
     */
    public static <T> String join(Collection<T> collection) {
        return join(collection, ",");
    }

    /**
     * 2. 自定义分隔符版：用指定分隔符拼接集合元素
     *
     * @param collection 待拼接集合（Null 或空集合返回空串）
     * @param separator  自定义分隔符（如 "|", "-", " " 等，Null 则用 "," 兜底）
     * @param <T>        集合元素类型
     * @return 拼接后的字符串
     */
    public static <T> String join(Collection<T> collection, String separator) {
        // 处理集合为 Null 或空的情况
        if (collection == null || collection.isEmpty()) {
            return "";
        }

        // Java 8 兼容：分隔符兜底（替代 requireNonNullElse）
        String sep = separator != null ? separator : ",";

        // 流式拼接：过滤 null 元素，调用元素 toString()，用分隔符连接
        return collection.stream()
                .filter(Objects::nonNull) // 过滤 null 元素，避免拼接出 "null"
                .map(Object::toString)   // 转换为字符串（依赖元素的 toString() 方法）
                .collect(Collectors.joining(sep));
    }


    public int size(Collection<?> collection) {
        if (isNotEmpty(collection)) {
            return collection.size();
        }
        return 0;
    }

    public boolean compare(List<String> list, List<String> list2) {
        Collections.sort(list);
        Collections.sort(list2);
        return list.equals(list2);
    }

    /**
     * 检测list中每一项是否存在于values
     *
     * @param values 检测项集合
     * @param list   被检测集合
     * @return
     */
    public boolean contains(String[] values, List<String> list) {
        for (String str : list) {
            if (!ArrayUtils.contains(values, str)) {
                return false;
            }
        }
        return true;
    }
}
