package com.ebusiness.util;

import org.apache.commons.lang3.StringUtils;

/**
 * @author zard
 * @since 2025/9/18
 */
public class StringNumberUtils {


    /**
     * 判断字符串是否为纯数字（仅包含0-9，不包含正负号和小数点）
     * @param str 待校验的字符串
     * @return 若为纯数字返回true，否则返回false（null或空串返回false）
     */
    public static boolean isNumeric(String str){
        return StringUtils.isNumeric(str);
    }
}
