package com.podigua.janitor.utils;

import com.podigua.janitor.lang.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 数值工具类
 *
 * @author podigua
 * @date 2024/12/13
 */
public class NumberUtils {
    private static final String[] CHINESE_NUMBERS = {
            "零", "一", "二", "三", "四", "五", "六", "七", "八", "九"
    };
    private static final String[] UNITS = {
            "", "十", "百", "千"
    };

    private static final String[] BIG_UNITS = {
            "", "万", "亿"
    };

    /**
     * 默认精度
     */
    public final static int DEFAULT_SCALE = 2;
    /**
     * 一
     */
    public final static BigDecimal ONE = BigDecimal.ONE;
    /**
     * 十
     */
    public final static BigDecimal TEN = new BigDecimal("10");
    /**
     * 百
     */
    public final static BigDecimal HUNDRED = new BigDecimal("100");
    /**
     * 千
     */
    public final static BigDecimal THOUSAND = new BigDecimal("1000");
    /**
     * 万
     */
    public final static BigDecimal TEN_THOUSAND = new BigDecimal("10000");
    /**
     * 百万
     */
    public final static BigDecimal MILLION = new BigDecimal("1000000");
    /**
     * 亿
     */
    public final static BigDecimal A_HUNDRED_MILLION = new BigDecimal("100000000");

    /**
     * 除法
     * dividend ÷ divisor
     *
     * @param dividend 被除数
     * @param divisor  除数
     * @param scale    规模
     * @return {@link BigDecimal }
     */
    public static BigDecimal divide(Number dividend, Number divisor, int scale) {
        BigDecimal value = divideFixed(dividend, divisor, scale);
        return minScale(value, 2);
    }

    /**
     * 除法固定
     *
     * @param dividend 股利
     * @param divisor 除数
     * @param scale 规模
     * @return {@link BigDecimal }
     */
    public static BigDecimal divideFixed(Number dividend, Number divisor, int scale) {
        if (dividend == null || divisor == null) {
            return null;
        }
        BigDecimal total = new BigDecimal(divisor.toString());
        if (BigDecimal.ZERO.compareTo(total) == 0) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(dividend.toString()).divide(total, scale, RoundingMode.HALF_UP);
    }

    public static BigDecimal scale(BigDecimal value, int scale) {
        if (value == null) {
            return null;
        }
        return value.setScale(scale, RoundingMode.HALF_UP);
    }

    /**
     * 保留最小精度
     *
     * @param decimal 十进制
     * @param scale   规模
     * @return {@link BigDecimal }
     */
    public static BigDecimal minScale(BigDecimal decimal, int scale) {
        BigDecimal value = new BigDecimal(decimal.stripTrailingZeros().toPlainString());
        return value.setScale(Math.min(value.scale(), scale), RoundingMode.HALF_UP);
    }

    /**
     * 是否为错误数字
     *
     * @param value 价值
     * @return boolean
     */
    public static boolean isError(String value) {
        if (StringUtils.isEmpty(value)) {
            return true;
        }
        try {
            double number = Double.parseDouble(value);
            if (Double.isNaN(number)) {
                return true;
            }
            if (Double.isInfinite(number)) {
                return true;
            }
            return false;
        } catch (Exception e) {
            return true;
        }
    }

    /**
     * 将阿拉伯数字转换为中文数字
     * @param number 要转换的数字
     * @return 中文数字字符串
     */
    public static String chinese(int number) {
        if (number == 0) {
            return "零";
        }

        if (number < 0) {
            return "负" + chinese(-number);
        }

        return convertPositive(number);
    }

    /**
     * 转换正数
     */
    private static String convertPositive(int number) {
        if (number < 10) {
            return CHINESE_NUMBERS[number];
        }

        StringBuilder result = new StringBuilder();
        int unitIndex = 0;
        while (number > 0) {
            int section = number % 10000;
            if (section != 0) {
                String sectionStr = convertSection(section);
                if (unitIndex > 0) {
                    sectionStr += BIG_UNITS[unitIndex];
                }
                result.insert(0, sectionStr);
            }
            number /= 10000;
            unitIndex++;
        }
        if (result.length() >= 2 && result.substring(0, 2).equals("一十")) {
            result.deleteCharAt(0);
        }
        return result.toString();
    }

    /**
     * 转换4位数以内的数字
     */
    private static String convertSection(int section) {
        StringBuilder result = new StringBuilder();
        int unitPos = 0;
        boolean hasNonZero = false;

        while (section > 0) {
            int digit = section % 10;
            if (digit != 0) {
                result.insert(0, UNITS[unitPos]);
                result.insert(0, CHINESE_NUMBERS[digit]);
                hasNonZero = true;
            } else if (hasNonZero && result.length() > 0 &&
                    !result.substring(0, 1).equals("零")) {
                result.insert(0, "零");
                hasNonZero = false;
            }
            section /= 10;
            unitPos++;
        }

        // 移除末尾的零
        while (result.length() > 0 && result.charAt(result.length() - 1) == '零') {
            result.deleteCharAt(result.length() - 1);
        }

        return result.toString();
    }
}
