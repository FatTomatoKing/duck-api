package com.ebusiness.business.merchant.controller.configuration;

import com.ebusiness.aop.AuditOperation;
import com.ebusiness.business.merchant.service.MerchantBotsConfigService;
import com.ebusiness.constant.enums.BotTypeEnums;
import com.ebusiness.group.ValidationGroups;
import com.ebusiness.mp.mysql.merchant.entity.MerchantBotsConfigEntity;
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
 * @author zard
 * @since 2025/7/18
 */
@RestController
@RequestMapping("/merchant/bots/config")
@RequiredArgsConstructor
@Validated
@Slf4j
public class MerchantBotsConfigController {

    private final MerchantBotsConfigService merchantBotsConfigService;
    private static final String SWAGGER_TAG_BOTS_CONFIG = "Bots Config";

    @Operation(summary = "查询商户机器人配置")
    @Tag(name = SWAGGER_TAG_BOTS_CONFIG)
    @PreAuthorize("@ss.hasAnyPermi('configCenter:botsConfig:permissionTab')")
    @RequestMapping(value = "/queryMerchantBot", method = RequestMethod.GET)
    public MerchantBotsConfigEntity queryOrderBotConfig() {
        return merchantBotsConfigService.selectBotConfigByType(BotTypeEnums.MERCHANT);
    }

    @Operation(summary = "保存机器人配置")
    @Tag(name = SWAGGER_TAG_BOTS_CONFIG)
    @PreAuthorize("@ss.hasAnyPermi('configCenter:botsConfig:permissionTab')")
    @AuditOperation("@audit.auditRecord(" +
            "T(com.ebusiness.constant.enums.AuditEnums).CONFIGURATION_MERCHANT_BOT_SAVE, " +
            "#spelReturnValue, #request, #loginUser, #entity)")
    @RequestMapping(value = "/save", method = RequestMethod.POST)
    public void save(
            @SuppressWarnings("unused") HttpServletRequest request,
            @SuppressWarnings("unused") @Parameter(hidden = true) @CurrLoginUser LoginUser loginUser,
            @RequestBody @Validated({ValidationGroups.Req.Create.class, Default.class}) MerchantBotsConfigEntity entity) {
        merchantBotsConfigService.save(entity);
    }


}
