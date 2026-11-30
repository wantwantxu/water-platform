package com.bixww.xcommon.util;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.NumberUtil;
import com.bixww.xcommon.annotation.TreeElement;
import com.bixww.xcommon.annotation.TreeSum;

import java.beans.IntrospectionException;
import java.beans.PropertyDescriptor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class TreeUtils {
    /**
     * Root node value
     */
    static String rootNode = "0";
    /**
     * Root node value
     */
    static String stringType = "class java.lang.String";
    /**
     * Root node value
     */
    static String longType = "class java.lang.Long";
    /**
     * Root node value
     */
    static String integerType = "class java.lang.Integer";
    /**
     * Root node value
     */
    static String intType = "int";
    /**
     * Primary key id
     */
    static String id = "id";
    /**
     * Parent node id
     */
    static String pid = "pid";
    /**
     * Child node collection
     */
    static String children = "children";

    /**
     * Convert List to List Tree
     *
     * @param trees t
     * @param <T>   t
     * @return result
     * @throws IllegalAccessException result
     */
    public static <T> List<T> ListToTree(List<T> trees) throws IllegalAccessException {
        //Root node collection
        List<T> rootList = new ArrayList<T>();
        // 相同pid的值放map，pid作为key
        HashMap<Object, List<T>> pidAndTrees = new HashMap<>();
        for (final T t : trees) {
            Object value = getValue(t, pid);
            if (value != null) {
                if (pidAndTrees.get(value) != null) {
                    pidAndTrees.get(value).add(t);
                } else {
                    pidAndTrees.put(value, new ArrayList<T>() {{
                        this.add(t);
                    }});
                }
                //rootNode固定成0，匹配出顶层树节点
                Object type = getType(t, pid);
                if (stringType.equals(type)) {
                    if (rootNode.equals(value)) {
                        rootList.add(t);
                    }
                } else if (longType.equals(type)) {
                    if (((Long) Long.parseLong(rootNode)).equals(value)) {
                        rootList.add(t);
                    }
                } else if (integerType.equals(type)) {
                    if (((Integer) Integer.parseInt(rootNode)).equals(value)) {
                        rootList.add(t);
                    }
                } else if (intType.equals(type)) {
                    if (((Integer) Integer.parseInt(rootNode)).equals(value)) {
                        rootList.add(t);
                    }
                }

            }
        }
        if (CollectionUtil.isEmpty(rootList)) {
            for (final T t : trees) {
                Object value = getValue(t, id);
                if (CollectionUtil.isEmpty(pidAndTrees.get(value))) {
                    rootList.add(t);
                }
            }
        }
        buildChilTree(rootList, pidAndTrees);
        return rootList;
    }

    /**
     * @param t
     * @param <T>
     * @return
     * @throws IllegalAccessException
     */
    private static <T> Map<String, Integer> getSumValue(T t) throws IllegalAccessException {
        Field[] fields = t.getClass().getDeclaredFields();
        Map<String, Integer> map = new HashMap<String, Integer>();
        for (Field field : fields) {
            TreeSum treeSum = field.getAnnotation(TreeSum.class);
            if (null == treeSum) {
                continue;
            }
            field.setAccessible(true);
            Object o = field.get(t);
            if (null == o) {
                map.put(field.getName(), 0);
            } else {
                map.put(field.getName(), NumberUtil.parseInt(o.toString()));
            }
        }
        return map;
    }

    /**
     * @param t
     * @param <T>
     * @return
     * @throws IllegalAccessException
     */
    private static <T> void setSumValue(T t, Map<String, Integer> map) throws IntrospectionException, InvocationTargetException, IllegalAccessException {
        Field[] fields = t.getClass().getDeclaredFields();
        for (Field field : fields) {
            TreeSum treeSum = field.getAnnotation(TreeSum.class);
            if (null == treeSum) {
                continue;
            }
            field.setAccessible(true);
            String name = field.getName();
            PropertyDescriptor pd = new PropertyDescriptor(name, t.getClass());
            Method setMethod = pd.getWriteMethod();
            if (setMethod != null) {
                setMethod.invoke(t, map.get(name));//invoke是执行set方法
            }
        }
    }

    /**
     * Get the field value corresponding to the specified annotation value of the object
     *
     * @param t
     * @param key
     * @param <T>
     * @return
     * @throws IllegalAccessException
     */
    private static <T> Object getValue(T t, String key) throws IllegalAccessException {
        Field[] fields = t.getClass().getDeclaredFields();
        for (Field field : fields) {
            field.setAccessible(true);
            TreeElement treeElement = field.getAnnotation(TreeElement.class);
            if (treeElement != null) {
                String name = treeElement.name();
                if (key.equals(name)) {
                    Object o = field.get(t);
                    return o;
                }
            }
        }
        return null;
    }

    /**
     * Get the field value corresponding to the specified annotation value of the object
     *
     * @param t
     * @param key
     * @param <T>
     * @return
     * @throws IllegalAccessException
     */
    public static <T> Object getType(T t, String key) throws IllegalAccessException {
        Field[] fields = t.getClass().getDeclaredFields();
        for (Field field : fields) {
            field.setAccessible(true);
            if (key.equals(field.getName())) {
                return field.getType().toString();
            }
        }
        return null;
    }

    /**
     * Recursive construction
     *
     * @param currentTrees
     * @param trees
     * @param <T>
     * @throws IllegalAccessException
     */
    private static <T> void buildChilTree(List<T> currentTrees, HashMap<Object, List<T>> trees) throws IllegalAccessException {
        for (T t : currentTrees) {
            Object currentId = getValue(t, id);
            //Data exists with current id as pid
            if (trees.get(currentId) != null) {
                buildChilTree(trees.get(currentId), trees);
                //得到存放子节点的属性
                List list = (List) getValue(t, children);
                //装入子节点集合
                List<T> chilTress = trees.get(currentId);
                list.addAll(chilTress);
                sum(t, chilTress);
            }
        }
    }

    private static <T> void sum(T t, List<T> chilTress) throws IllegalAccessException {
        Map<String, Integer> totalMap = new HashMap<>();
        for (T chil : chilTress) {
            Map<String, Integer> map = getSumValue(chil);
            for (Map.Entry<String, Integer> entry : map.entrySet()) {
                Integer total = totalMap.get(entry.getKey());
                if (null == total) {
                    total = 0;
                }
                total += entry.getValue();
                totalMap.put(entry.getKey(), total);
            }
        }
        try {
            setSumValue(t, totalMap);
        } catch (IntrospectionException e) {
            e.printStackTrace();
        } catch (InvocationTargetException e) {
            e.printStackTrace();
        }
    }
}
