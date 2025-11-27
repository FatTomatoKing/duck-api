package com.ebusiness.constant;

/**
 * @author suyh
 * @since 2024-08-31
 */
public final class CommunityConstants {
    public static final String ROLE_ADMIN = "admin";

    public static final String TRACE_ID = "trace-id";


    public static final String ENUM_EXCEL_FIELD_PREFIX_TRANSFER_STATUS = "transfer-status";
    public static final String ENUM_EXCEL_FIELD_PREFIX_ONLINE_STATE = "online-state";
    public static final String ENUM_EXCEL_FIELD_PREFIX_FINANCIAL_CATEGORY = "financial-category";
    public static final String ENUM_EXCEL_FIELD_PREFIX_ENABLE_STATUS = "enable-status";
    public static final String ENUM_EXCEL_FIELD_PREFIX_ENABLE_STATUS_PLUS = "enable-status-plus";
    public static final String ENUM_EXCEL_FIELD_PREFIX_AVAILABLE_STATUS = "available-status";
    public static final String ENUM_EXCEL_FIELD_PREFIX_SHOW_STATUS = "show-status";
    public static final String ENUM_EXCEL_FIELD_PREFIX_REVIEW_STATUS = "review-status";
    public static final String ENUM_EXCEL_FIELD_PREFIX_ORDER_AUDIT_STATUS = "order-audit-status";
    public static final String ENUM_EXCEL_FIELD_PREFIX_PAY_TYPE = "pay-type";
    public static final String ENUM_EXCEL_FIELD_PREFIX_PAY_TYPE_PLUS = "pay-type-plus";
    public static final String ENUM_EXCEL_FIELD_PREFIX_PAY_MODE = "pay-mode";
    public static final String ENUM_EXCEL_FIELD_PREFIX_SVIP_AUDIT_STATUS = "svip-audit-status";
    public static final String ENUM_EXCEL_FIELD_PREFIX_VIP_REMITTANCE_STATUS = "vip-remittance-status";
    public static final String ENUM_EXCEL_FIELD_PREFIX_VIP_REMITTANCE_LIMITED = "vip-remittance-limited";
    public static final String ENUM_EXCEL_FIELD_PREFIX_ACCOUNT_TYPE = "account-type";
    public static final String ENUM_EXCEL_FIELD_PREFIX_UTR_EXCEPTION_RECORD_STATUS = "utr-exception-record-status";
    public static final String ENUM_EXCEL_FIELD_PREFIX_ORDER_STATUS = "order-status";
    public static final String ENUM_EXCEL_FIELD_PREFIX_CREATE_UPDATE_TYPE = "create-update-type";
    public static final String ENUM_EXCEL_FIELD_PREFIX_CARD_NO_RECORD_STATUS = "card-no-record-status";
    public static final String ENUM_EXCEL_FIELD_PREFIX_CARD_NO_RECORD_REVIEW = "card-no-record-review";
    public static final String ENUM_EXCEL_FIELD_PREFIX_UPI_BANK_CARD_TEST_STATUS = "bank-card-test-status";
    public static final String ENUM_EXCEL_FIELD_PREFIX_PAYMENT_METHOD = "payment-method";
    public static final String ENUM_EXCEL_FIELD_PREFIX_BANK_STATEMENT_TRANSACTION_TYPE = "bank-statement-transaction-type";
    public static final String ENUM_EXCEL_FIELD_UPLOAD_STATUS = "upload-status";
    public static final String ENUM_EXCEL_FIELD_AUDIT_RECORD_TYPE = "audit-record-type";
    public static final String ENUM_EXCEL_FIELD_PAYOUT_ORDER_TYPE = "payout-order-type";
    public static final String ENUM_EXCEL_FIELD_YES_OR_NO_TYPE = "yes-or-no-type";
    public static final String ENUM_EXCEL_FIELD_PREFIX_BANK_CARD_STATUS = "bank-card-status";
    public static final String ENUM_EXCEL_FIELD_PREFIX_HOUR_OF_DAY = "hour-of-day";
    public static final String ENUM_EXCEL_FIELD_PREFIX_RECEIVE_PAYOUT = "receive-payout-type";
    public static final String ENUM_EXCEL_FIELD_PREFIX_MERCHANT_TYPE = "merchant-type";


    public static final String MESSAGE_EXCEL_SUMMARY_KEY = "excel.firstExcelColumn.summary";

    // 过滤商户号
    public static final String IGNORE_PN = "aw";

    // 两个特殊的常量 pn 值
    public static final String PN_GOLD = "gold";
    public static final String PN_MASTER = "master";

    // 银行卡名特殊值常量
    public static final String AXIS_BANK = "axis bank";

    // 参考：cem-scheduling-job 项目 Constants#ALL_PN
    // 对于pn 为 'gold', 'master' 同一分组时单独为其处理一个 pn = All 的值，用于兼容web 后台查询All 选项时的处理。这里的All 为约定字符串，web 后台也使用该值。
    public static final String ALL_PN = "All";
}
