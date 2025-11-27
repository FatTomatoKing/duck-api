package com.ebusiness.business.common.dto;

import com.ebusiness.constant.enums.EnableStatusEnums;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author suyh
 * @since 2025-06-26
 */
@Data
public class EnableDisableUpdateBody {
    @NotNull
    private Long id;

    @NotNull
    private EnableStatusEnums enable;
}
