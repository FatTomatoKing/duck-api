package com.ebusiness.business.merchant.controller;

import com.ebusiness.business.merchant.service.MerchantTypeConfigService;
import com.ebusiness.business.payout.dto.rsp.DropDownMerchantRspDto;
import com.ebusiness.business.payout.service.MerchantService;
import com.ebusiness.mvc.authentication.CurrLoginUser;
import com.ebusiness.mvc.authentication.LoginUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author zard
 * @since 2025/11/25
 */
@RestController
@RequestMapping("/dropDown")
@RequiredArgsConstructor
@Validated
@Slf4j
public class DropDownController {

    private final MerchantService merchantService;
    private final MerchantTypeConfigService merchantTypeConfigService;

    @Operation(summary = "商户（下拉）")
    @RequestMapping(value = "/merchant/list", method = RequestMethod.GET)
    public List<DropDownMerchantRspDto> dropDownMerchantList(
            @SuppressWarnings("unused") @Parameter(hidden = true) @CurrLoginUser LoginUser loginUser) {
        List<DropDownMerchantRspDto> dtoList = merchantService.dropDownListAll(loginUser);
        merchantTypeConfigService.populateType(dtoList);
        return dtoList;
    }
}
