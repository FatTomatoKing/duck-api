package com.ebusiness.business.common.dto;

import com.ebusiness.util.DateUtils;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.Max;

/**
 * 有日期范围查询的抽象基类
 *
 * @author suyh
 * @since 2024-09-05
 */
@Data
public class DatesRangeQueryReqDto {
    @Schema(description = "开始日期，格式：yyyyMMdd")
    protected Integer datesStart;

    @Schema(description = "结束日期，格式：yyyyMMdd")
    protected Integer datesLast;

    @Schema(hidden = true)
    @JsonIgnore
    @SuppressWarnings("unused")
    @Max(value = 100, groups = DatesRangeQueryReqDto.Max100.class, message = "The date range cannot exceed {value} days")
    @Max(value = 60, groups = DatesRangeQueryReqDto.Max60.class, message = "The date range cannot exceed {value} days")
    @Max(value = 30, groups = DatesRangeQueryReqDto.Max30.class, message = "The date range cannot exceed {value} days")
    @Max(value = 1, groups = DatesRangeQueryReqDto.Max1.class, message = "The date range cannot exceed {value} days")
    public Integer getBetweenDays() {
        if (datesStart == null || datesLast == null) {
            return Integer.MAX_VALUE;
        }

        int days = (int) DateUtils.diffDays(datesStart, datesLast);
        return days + 1;
    }

    public interface Max100 {
    }
    public interface Max60 {
    }
    public interface Max30 {
    }
    public interface Max1 {
    }
}
