package com.ebusiness.util;

import org.springframework.lang.Nullable;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * @author suyh
 * @since 2025-06-24
 */
public class BigDecimalUtils {
    /**
     * 保留两位小数，四舍五入
     */
    public static BigDecimal divide2(@Nullable Number numerator, @Nullable Number denominator) {
        return divide(numerator, denominator, 2, RoundingMode.HALF_UP);
    }

    /**
     * 保留四位小数，四舍五入
     */
    public static BigDecimal divide4(@Nullable Number numerator, @Nullable Number denominator) {
        return divide(numerator, denominator, 4, RoundingMode.HALF_UP);
    }

    public static BigDecimal divide(
            @Nullable Number numerator, @Nullable Number denominator, int scale, @NotNull RoundingMode roundingMode) {
        if (numerator == null || denominator == null) {
            return BigDecimal.ZERO;
        }

        if (new BigDecimal(denominator.toString()).equals(BigDecimal.ZERO)) {
            return BigDecimal.ZERO;
        }

        return BigDecimal.valueOf(numerator.doubleValue()).divide(
                BigDecimal.valueOf(denominator.doubleValue()), scale, roundingMode);
    }
}
