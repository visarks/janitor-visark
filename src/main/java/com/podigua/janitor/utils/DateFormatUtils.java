package com.podigua.janitor.utils;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * @author: podigua
 * @create: 2021-07-01 16:17
 */
public class DateFormatUtils{
    /**
     * 时间
     */
    public static final String TIME_PATTERN = "yyyy-MM-dd HH:mm:ss";
    public static String format(Date date){
        SimpleDateFormat sdf = new SimpleDateFormat(TIME_PATTERN);
        return sdf.format(date);
    }
}
