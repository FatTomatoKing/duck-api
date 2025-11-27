package com.ebusiness.constant.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.ebusiness.constant.CommunityConstants;
import com.ebusiness.mvc.converter.ICodeEnum;
import com.ebusiness.rouyi.excel.annotation.ExcelEnumMessageCategory;
import com.ebusiness.rouyi.excel.annotation.ExcelEnumMessageCode;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import org.springframework.lang.NonNull;

/**
 * 商户类型枚举
 * @author zard
 * @since 2025/11/21
 */
@Getter
@ExcelEnumMessageCategory(CommunityConstants.ENUM_EXCEL_FIELD_PREFIX_MERCHANT_TYPE)
public enum MerchantTypeEnums implements ICodeEnum {
    
    @Schema(description = "1 仅代收")
    ONLY_RECEIVE(1),
    
    @Schema(description = "2 仅代付")
    ONLY_PAYOUT(2),
    
    @Schema(description = "3 代收+代付")
    RECEIVE_AND_PAYOUT(3),
    ;

    @EnumValue
    private final Integer codeInteger;

    @ExcelEnumMessageCode
    private final String code;


    MerchantTypeEnums(int code) {
        this.codeInteger = code;
        this.code = code + "";
    }

    @Override
    @NonNull
    public String getCode() {
        return codeInteger + SUFFIX;
    }
}

