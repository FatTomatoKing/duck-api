package com.ebusiness.business.merchant.controller.configuration;

import com.ebusiness.aop.AuditOperation;
import com.ebusiness.business.merchant.dto.req.MerchantBotWhitelistQueryReqDto;
import com.ebusiness.business.merchant.dto.rsp.MerchantBotWhitelistRspDto;
import com.ebusiness.business.merchant.service.MerchantBotsWhitelistService;
import com.ebusiness.group.ValidationGroups;
import com.ebusiness.mp.mybatis.PageParam;
import com.ebusiness.mp.mybatis.PageResult;
import com.ebusiness.mp.mysql.merchant.entity.MerchantBotWhitelistEntity;
import com.ebusiness.mvc.authentication.CurrLoginUser;
import com.ebusiness.mvc.authentication.LoginUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.Nullable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.validation.groups.Default;

/**
 * @author zard
 * @since 2025/7/18
 */
@RestController
@RequestMapping("/merchant/bots/whitelist")
@RequiredArgsConstructor
@Validated
@Slf4j
public class MerchantOrderBotWhitelistController {
    private final MerchantBotsWhitelistService svipOrderBotWhitelistService;
    private static final String SWAGGER_TAG_BOTS_CONFIG = "Whitelist";
    @Operation(summary = "查询白名单列表（分页）")
    @Tag(name = SWAGGER_TAG_BOTS_CONFIG)
    @PreAuthorize("@ss.hasAnyPermi('configCenter:botsConfig:permissionTab')")
    @RequestMapping(value = "/listPage", method = RequestMethod.GET)
    public PageResult<MerchantBotWhitelistRspDto> listPage(
            PageParam pageParam, MerchantBotWhitelistQueryReqDto queryReq) {
         return svipOrderBotWhitelistService.listPage(pageParam, queryReq);
    }

    @Operation(summary = "白名单ChatId唯一性校验")
    @Tag(name = SWAGGER_TAG_BOTS_CONFIG)
    @PreAuthorize("@ss.hasAnyPermi('configCenter:botsConfig:permissionTab')")
    @RequestMapping(value = "/selectByChatId", method = RequestMethod.GET)
    public MerchantBotWhitelistEntity selectByTgUniqueIdentifier(
            @RequestParam(required = false) @Nullable String chatId) {
        return svipOrderBotWhitelistService.selectByChatId(chatId);
    }

    @Operation(summary = "创建白名单配置")
    @Tag(name = SWAGGER_TAG_BOTS_CONFIG)
    @PreAuthorize("@ss.hasAnyPermi('configCenter:botsConfig:permissionTab')")
    @AuditOperation("@audit.auditRecord(" +
            "T(com.ebusiness.constant.enums.AuditEnums).SVIP_CONFIGURATION_MERCHANT_BOT_WHITELIST_CREATE, " +
            "#spelReturnValue, #request, #loginUser, #entity)")
    @RequestMapping(value = "/create", method = RequestMethod.POST)
    public void create(
            @SuppressWarnings("unused") HttpServletRequest request,
            @SuppressWarnings("unused") @Parameter(hidden = true) @CurrLoginUser LoginUser loginUser,
            @RequestBody @Validated({ValidationGroups.Req.Create.class, Default.class}) MerchantBotWhitelistEntity entity) {
         svipOrderBotWhitelistService.create(entity);
    }

    @Operation(summary = "更新白名单配置")
    @Tag(name = SWAGGER_TAG_BOTS_CONFIG)
    @PreAuthorize("@ss.hasAnyPermi('configCenter:botsConfig:permissionTab')")
    @AuditOperation("@audit.auditRecord(" +
            "T(com.ebusiness.constant.enums.AuditEnums).SVIP_CONFIGURATION_MERCHANT_BOT_WHITELIST_UPDATE, " +
            "#spelReturnValue, #request, #loginUser, #entity)")
    @RequestMapping(value = "/update", method = RequestMethod.POST)
    public void update(
            @SuppressWarnings("unused") HttpServletRequest request,
            @SuppressWarnings("unused") @Parameter(hidden = true) @CurrLoginUser LoginUser loginUser,
            @RequestBody @Validated({ValidationGroups.Req.Update.class, Default.class}) MerchantBotWhitelistEntity entity) {
        svipOrderBotWhitelistService.update(entity);
    }
}
