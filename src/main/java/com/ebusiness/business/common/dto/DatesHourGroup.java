package com.ebusiness.business.common.dto;

import com.ebusiness.rouyi.excel.annotation.Excel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author suyh
 * @since 2025-06-05
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
public class DatesHourGroup {
    public static final String MESSAGE_PREFIX = "excel.title.DatesHourGroup";

    // excel 字段位置排序
    protected static final int EXCEL_SORT_DATES = 100;
    protected static final int EXCEL_SORT_HOUR = 200;

    @Excel(sort = EXCEL_SORT_DATES, nameCode = MESSAGE_PREFIX + ".dates")
    private Integer dates;

    @Excel(sort = EXCEL_SORT_HOUR, nameCode = MESSAGE_PREFIX + ".hour")
    private Integer hour;
}
