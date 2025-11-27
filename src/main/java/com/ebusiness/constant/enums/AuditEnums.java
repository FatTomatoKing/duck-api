package com.ebusiness.constant.enums;

import lombok.Getter;

/**
 * @author suyh
 * @since 2024-10-19
 */
@Getter
public enum AuditEnums {
    // VIP_INFO_CREATE("Agent/Agent Information", 10000, "新建代理商信息")

    SYSTEM_USER_CREATE("System Manage/User Manage", 20300, "新建用户"),
    SYSTEM_USER_EDIT("System Manage/User Manage", 20400, "编辑用户"),
    SYSTEM_USER_DELETE("System Manage/User Manage", 20500, "删除用户"),
    SYSTEM_ROLE_CREATE("System Manage/Role Manage", 20600, "新建角色"),
    SYSTEM_ROLE_EDIT("System Manage/Role Manage", 20700, "编辑角色"),
    SYSTEM_ROLE_DELETE("System Manage/Role Manage", 20800, "删除角色"),

    // 商户收益配置相关审计
    MERCHANT_PROFIT_CONFIG_CREATE("Configuration Center/Merchant Profit Config", 21100, "创建商户收益配置"),
    MERCHANT_PROFIT_CONFIG_UPDATE("Configuration Center/Merchant Profit Config", 21200, "更新商户收益配置"),
    MERCHANT_PROFIT_CONFIG_UPDATE_STATUS("Configuration Center/Merchant Profit Config", 21300, "更新商户收益配置状态"),
    
    // 商户类型配置相关审计
    MERCHANT_TYPE_CONFIG_CREATE("Configuration Center/Merchant Type Config", 21400, "创建商户类型配置"),
    MERCHANT_TYPE_CONFIG_UPDATE("Configuration Center/Merchant Type Config", 21500, "更新商户类型配置"),
    MERCHANT_TYPE_CONFIG_UPDATE_STATUS("Configuration Center/Merchant Type Config", 21600, "更新商户类型配置状态"),


    CONFIGURATION_MERCHANT_BOT_WHITELIST_CREATE("Configuration Center/Bots Config Whitelist/Add", 21700, "创建白名单用户"),
    CONFIGURATION_MERCHANT_BOT_WHITELIST_UPDATE("Configuration Center/Bots Config Whitelist/Edis", 21800, "更新白名单用户"),
    CONFIGURATION_MERCHANT_BOT_SAVE("Configuration Center/Bots Config/Save", 21900, "保存商户机器人"),



    ;

    private final String page;
    private final int operationCode;
    private final String operation;

    AuditEnums(String page, int operationCode, String operation) {
        this.page = page;
        this.operationCode = operationCode;
        this.operation = operation;
    }
}
