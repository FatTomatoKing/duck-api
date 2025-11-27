package com.ebusiness.business.payout.dto.rsp;

import com.ebusiness.constant.enums.EnableStatusEnums;
import com.ebusiness.constant.enums.MerchantTypeEnums;
import io.swagger.v3.oas.annotations.media.Schema;
import com.ebusiness.mp.mysql.payout.entity.MerchantEntity;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author suyh
 * @since 2025-11-20
 */
@NoArgsConstructor
@Data
public class DropDownMerchantRspDto {

    public DropDownMerchantRspDto(MerchantEntity entity) {
        if (entity == null) {
            return;
        }

        this.id = entity.getId();
        this.merchantName = entity.getMerchantName();
        this.merchantId = entity.getMerchantId();
    }

    private Long id;

    private String merchantName;

    private String merchantId;

    // @Schema(description = "启用/禁用", enumAsRef = true)
    // private EnableStatusEnums enable;

    @Schema(description = "商户类型", enumAsRef = true)
    private MerchantTypeEnums merchantType;
}
