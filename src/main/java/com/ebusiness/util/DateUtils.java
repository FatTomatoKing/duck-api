package com.ebusiness.util;

import com.ebusiness.business.common.dto.DatesHourGroup;
import org.springframework.lang.NonNull;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @author suyh
 * @since 2024-08-28
 */
public final class DateUtils {
    /**
     * 按顺序生成一个列表，升序排列
     */
    public static List<Integer> datesList(int datesStart, int datesLast) {
        LocalDate start = convertToLocalDate(datesStart);
        LocalDate last = convertToLocalDate(datesLast);
        long daysBetween = ChronoUnit.DAYS.between(start, last);

        List<Integer> datesList = new ArrayList<>();
        for (int i = 0; i <= daysBetween; i++) {
            LocalDate localDate = start.plusDays(i);
            int dates = convertToInteger(localDate);
            datesList.add(dates);
        }

        return datesList;
    }

    /**
     * @param sourceDate 满足yyyyMMdd 格式的日期整数
     * @param daysToAdd  增加的天数，可以为负值。
     * @return yyyyMMdd 格式的日期结果
     */
    public static int plusDays(int sourceDate, int daysToAdd) {
        LocalDate source = convertToLocalDate(sourceDate);
        LocalDate localDate = source.plusDays(daysToAdd);

        return convertToInteger(localDate);
    }

    // 日期格式：yyyyMMdd
    public static LocalDate convertToLocalDate(int dateValue) {
        int year = dateValue / 10000;
        int month = dateValue % 10000 / 100;
        int day = dateValue % 100;

        return LocalDate.of(year, month, day);
    }

    public static Integer convertToInteger(LocalDate localDate) {
        int year = localDate.getYear();
        int monthValue = localDate.getMonthValue();
        int dayOfMonth = localDate.getDayOfMonth();

        return year * 10000 + monthValue * 100 + dayOfMonth;
    }

    public static LocalDate convertToLocalDate(Date date) {
        ZoneId zoneId = ZoneId.systemDefault();
        Instant instant = date.toInstant();
        return instant.atZone(zoneId).toLocalDate();
    }

    public static LocalDateTime convertToLocalDateTime(Date date) {
        ZoneId zoneId = ZoneId.systemDefault();
        Instant instant = date.toInstant();
        return instant.atZone(zoneId).toLocalDateTime();
    }

    /**
     * 日期差 = datesLast - datesStart
     */
    public static long diffDays(int datesStart, int datesLast) {
        LocalDate localDateStart = DateUtils.convertToLocalDate(datesStart);
        LocalDate localDateLast = DateUtils.convertToLocalDate(datesLast);
        return ChronoUnit.DAYS.between(localDateStart, localDateLast);
//        return localDateLast.toEpochDay() - localDateStart.toEpochDay();
    }

    // 日期格式：yyyyMMdd
    public static long convertMidnightTimestamp(int dateValue) {
        LocalDate localDate = convertToLocalDate(dateValue);
        LocalDateTime localDateTime = localDate.atStartOfDay();
        return localDateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }

    public static long convertTimestampBegin(@NonNull DatesHourGroup datesHour) {
        LocalDate localDate = convertToLocalDate(datesHour.getDates());
        LocalTime localTime = LocalTime.of(datesHour.getHour(), 0, 0);
        LocalDateTime localDateTime = LocalDateTime.of(localDate, localTime);
        return localDateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }

    public static long convertTimestampEnd(@NonNull DatesHourGroup datesHour) {
        long begin = convertTimestampBegin(datesHour);
        return begin + Duration.ofHours(1L).toMillis();
    }

    /**
     * 秒级时间戳转LocalDateTime（指定时区）
     */
    public static LocalDateTime timestampSecondsToLocalDateTime(long timestampSeconds) {
        return LocalDateTime.ofInstant(Instant.ofEpochSecond(timestampSeconds), ZoneId.systemDefault());
    }

    // 辅助方法：计算两个日期的时间差（秒），处理空值
    public static Integer calculateProcessingTime(Date created, Date mtime) {
        if (created == null || mtime == null) {
            return null;
        }

        long timeDiffMs = mtime.getTime() - created.getTime();
        return (int) (timeDiffMs / 1000);
    }
}
