package com.ebusiness.business.merchant.controller.configuration;

import com.ebusiness.aop.AuditOperation;
import com.ebusiness.business.common.dto.EnableDisableUpdateBody;
import com.ebusiness.business.merchant.dto.req.MerchantProfitConfigQueryReqDto;
import com.ebusiness.business.merchant.dto.req.MerchantProfitConfigReqDto;
import com.ebusiness.business.merchant.dto.rsp.MerchantProfitConfigRspDto;
import com.ebusiness.business.merchant.service.MerchantProfitConfigService;
import com.ebusiness.group.ValidationGroups;
import com.ebusiness.mp.mybatis.PageParam;
import com.ebusiness.mp.mybatis.PageResult;
import com.ebusiness.mvc.authentication.CurrLoginUser;
import com.ebusiness.mvc.authentication.LoginUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.validation.groups.Default;

/**
 * 商户收益配置控制器
 *
 * @author zard
 * @since 2025/11/21
 */

@RestController
@RequestMapping("/merchant/profit/config")
@RequiredArgsConstructor
@Validated
@Slf4j
public class MerchantProfitConfigController {

    private final MerchantProfitConfigService merchantProfitConfigService;

    private static final String SWAGGER_TAG_MERCHANT_PROFIT = "Merchant Profit Config";


    @Tag(name = SWAGGER_TAG_MERCHANT_PROFIT)
    @Operation(summary = "商户收益配置-分页查询")
    @PreAuthorize("@ss.hasAnyPermi('configCenter:merchantProfitConfig:permissionTab')")
    @RequestMapping(value = "/listPage", method = RequestMethod.GET)
    public PageResult<MerchantProfitConfigRspDto> queryPage(
            @Validated({ValidationGroups.Req.Query.class, Default.class}) PageParam pageParam,
            @Validated({ValidationGroups.Req.Query.class, Default.class}) MerchantProfitConfigQueryReqDto queryDto) {
        return merchantProfitConfigService.listPage(pageParam, queryDto);
    }

    @Tag(name = SWAGGER_TAG_MERCHANT_PROFIT)
    @Operation(summary = "商户收益配置-创建")
    @PreAuthorize("@ss.hasAnyPermi('configCenter:merchantProfitConfig:permissionTab')")
    @AuditOperation("@audit.auditRecord(" +
            "T(com.ebusiness.constant.enums.AuditEnums).MERCHANT_PROFIT_CONFIG_CREATE, " +
            "#spelReturnValue, #request, #loginUser, #reqDto)")
    @RequestMapping(value = "/create", method = RequestMethod.POST)
    public Long create(
            @SuppressWarnings("unused") @Parameter(hidden = true) HttpServletRequest request,
            @SuppressWarnings("unused") @Parameter(hidden = true) @CurrLoginUser LoginUser loginUser,
            @Validated({ValidationGroups.Req.Create.class, Default.class}) @RequestBody MerchantProfitConfigReqDto reqDto) {
        return merchantProfitConfigService.create(reqDto);
    }

    @Tag(name = SWAGGER_TAG_MERCHANT_PROFIT)
    @Operation(summary = "商户收益配置-更新")
    @PreAuthorize("@ss.hasAnyPermi('configCenter:merchantProfitConfig:permissionTab')")
    @AuditOperation("@audit.auditRecord(" +
            "T(com.ebusiness.constant.enums.AuditEnums).MERCHANT_PROFIT_CONFIG_UPDATE, " +
            "#spelReturnValue, #request, #loginUser, #reqDto)")
    @RequestMapping(value = "/update", method = RequestMethod.POST)
    public void update(
            @SuppressWarnings("unused") @Parameter(hidden = true) HttpServletRequest request,
            @SuppressWarnings("unused") @Parameter(hidden = true) @CurrLoginUser LoginUser loginUser,
            @Validated({ValidationGroups.Req.Update.class, Default.class}) @RequestBody MerchantProfitConfigReqDto reqDto) {
        merchantProfitConfigService.update(reqDto);
    }

    @Tag(name = SWAGGER_TAG_MERCHANT_PROFIT)
    @Operation(summary = "商户收益配置-启用停用")
    @PreAuthorize("@ss.hasAnyPermi('configCenter:merchantProfitConfig:permissionTab')")
    @AuditOperation("@audit.auditRecord(" +
            "T(com.ebusiness.constant.enums.AuditEnums).MERCHANT_PROFIT_CONFIG_UPDATE_STATUS, " +
            "#spelReturnValue, #request, #loginUser, #body)")
    @RequestMapping(value = "/updateStatus", method = RequestMethod.POST)
    public void updateStatus(
            @SuppressWarnings("unused") @Parameter(hidden = true) HttpServletRequest request,
            @SuppressWarnings("unused") @Parameter(hidden = true) @CurrLoginUser LoginUser loginUser,
            @RequestBody @Validated EnableDisableUpdateBody body) {
        merchantProfitConfigService.updateStatus(body);
    }
}

