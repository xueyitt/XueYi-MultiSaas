package com.xueyi.common.core.utils.core;

import cn.hutool.core.date.DatePattern;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * LocalDateTime工具类
 *
 * @author xueyi
 */
public class LocalDateTimeUtil extends cn.hutool.core.date.LocalDateTimeUtil {

    /**
     * 获取最大日期（2099-01-01 00:00:00）
     *
     * @return 最大日期
     */
    public static LocalDateTime getMaxDateTime() {
        return LocalDateTime.of(2099, 1, 1, 0, 0, 0);
    }

    /**
     * 时间字符串转LocalDate
     *
     * @param time 时间字符串
     * @return LocalDate
     */
    public static LocalDate parseDate(String time) {
        if (StrUtil.isBlank(time)) {
            return null;
        }
        LocalDate date = null;
        try {
            date = cn.hutool.core.date.LocalDateTimeUtil.parseDate(time);
        } catch (Exception e) {
            try {
                String replacement = "$1";
                String regex = ".*(\\d{4}-\\d{2}-\\d{2}).*";
                if (time.matches(regex)) {
                    time = time.replaceAll(regex, replacement);
                    date = LocalDateTimeUtil.parseDate(time, "yyyy-MM-dd");
                }
                if (ObjectUtil.isNotNull(date)) {
                    return date;
                }
                regex = ".*(\\d{4}/\\d{2}/\\d{2}).*";
                if (time.matches(regex)) {
                    time = time.replaceAll(regex, replacement);
                    date = LocalDateTimeUtil.parseDate(time, "yyyy/MM/dd");
                }
                if (ObjectUtil.isNotNull(date)) {
                    return date;
                }
                regex = ".*(\\d{4}年\\d{2}月\\d{2}日).*";
                if (time.matches(regex)) {
                    time = time.replaceAll(regex, replacement);
                    date = LocalDateTimeUtil.parseDate(time, "yyyy年MM月dd日");
                }
                if (ObjectUtil.isNotNull(date)) {
                    return date;
                }
                regex = ".*(\\d{4}年\\d月\\d{2}日).*";
                if (time.matches(regex)) {
                    time = time.replaceAll(regex, replacement);
                    date = LocalDateTimeUtil.parseDate(time, "yyyy年M月dd日");
                }
                if (ObjectUtil.isNotNull(date)) {
                    return date;
                }
                regex = ".*(\\d{4}年\\d{2}月\\d日).*";
                if (time.matches(regex)) {
                    time = time.replaceAll(regex, replacement);
                    date = LocalDateTimeUtil.parseDate(time, "yyyy年MM月d日");
                }
                if (ObjectUtil.isNotNull(date)) {
                    return date;
                }
                regex = ".*(\\d{4}年\\d月\\d日).*";
                if (time.matches(regex)) {
                    time = time.replaceAll(regex, replacement);
                    date = LocalDateTimeUtil.parseDate(time, "yyyy年M月d日");
                }
            } catch (Exception ignored) {
            }
        }
        return date;
    }

    /**
     * 时间字符串转LocalDateTime
     *
     * @param text 时间字符串
     * @return LocalDateTime
     */
    public static LocalDateTime parseDateTime(String text) {
        if (StrUtil.isNotEmpty(text) && text.length() <= 10)
            return parse(text, DatePattern.NORM_DATE_PATTERN);
        else
            return parse(text, DatePattern.NORM_DATETIME_PATTERN);
    }

    /**
     * 获取指定日期的开始时间，即当天的 00:00:00.000
     *
     * @param date 输入日期对象
     * @return 当天的开始时间（HH:mm:ss.SSS 为 0），如果输入为 null 则返回 null
     */
    public static Date getBeginDate(Date date) {
        if (date == null) {
            return null;
        }
        Calendar startCalendar = new GregorianCalendar();
        startCalendar.setTime(date);
        startCalendar.set(Calendar.HOUR_OF_DAY, 0);
        startCalendar.set(Calendar.MINUTE, 0);
        startCalendar.set(Calendar.SECOND, 0);
        startCalendar.set(Calendar.MILLISECOND, 0);
        return startCalendar.getTime();
    }

    /**
     * 获取指定日期的结束时间，即当天的 23:59:59.000
     *
     * @param date 输入日期对象
     * @return 当天的结束时间（HH:mm:ss.SSS 为 23:59:59），如果输入为 null 则返回 null
     */
    public static Date getEndDate(Date date) {
        if (date == null) {
            return null;
        }
        Calendar endCalendar = new GregorianCalendar();
        endCalendar.setTime(date);
        endCalendar.set(Calendar.HOUR_OF_DAY, 23);
        endCalendar.set(Calendar.MINUTE, 59);
        endCalendar.set(Calendar.SECOND, 59);
        endCalendar.set(Calendar.MILLISECOND, 0);
        return endCalendar.getTime();
    }

    /**
     * 获取批次数据中最早的时间
     *
     * @param batchList   批次数据
     * @param timeFunction 获取时间的函数
     * @param emptyTimeFunc 当批次数据为空时返回默认时间的函数
     * @return 最早的时间
     */
    public static <D> LocalDateTime getEarliestTime(List<D> batchList, Function<D, LocalDateTime> timeFunction, Supplier<LocalDateTime> emptyTimeFunc) {
        return batchList.stream()
                .map(timeFunction)
                .filter(ObjectUtil::isNotNull)
                .min(LocalDateTime::compareTo)
                .orElseGet(emptyTimeFunc);
    }
}
