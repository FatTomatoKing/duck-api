package com.ebusiness.util;

import org.springframework.lang.Nullable;

/**
 * @author suyh
 * @since 2025-11-21
 */
public class NumberUtils {
    public static Integer divide(@Nullable Integer numerator, @Nullable Integer denominator) {
        if (numerator == null || denominator == null) {
            return 0;
        }

        if (denominator.equals(0)) {
            return 0;
        }

        return numerator / denominator;
    }

    public static Long divide(@Nullable Long numerator, @Nullable Long denominator) {
        if (numerator == null || denominator == null) {
            return 0L;
        }

        if (denominator.equals(0L)) {
            return 0L;
        }

        return numerator / denominator;
    }
}
