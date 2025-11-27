
-- 新增商户类型配置表
CREATE TABLE merchant_type_config
(
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    merchant_id   varchar(50)  NOT NULL COMMENT '商户ID',
    merchant_type tinyint(1) UNSIGNED NOT NULL COMMENT '商户类型[1-仅代收｜2-仅代付｜3-代收+代付]',
    is_enabled    tinyint(1) UNSIGNED NOT NULL DEFAULT 1 COMMENT '开关状态[1-开启｜0-关闭]',
    remark        varchar(512) NULL comment '描述',
    created       datetime NULL comment '创建时间',
    updated       datetime NULL comment '更新时间',
    UNIQUE INDEX uni_merchant_type_config_merchant_id(merchant_id) USING BTREE,
    INDEX idx_merchant_type_config_merchant_type(merchant_type) USING BTREE
) ENGINE = InnoDB COMMENT = '商户类型配置表';

-- 新增商户收益配置表
CREATE TABLE merchant_profit_config
(
    id                   BIGINT AUTO_INCREMENT PRIMARY KEY,
    merchant_id          varchar(50)    NOT NULL COMMENT '商户ID',
    receive_profit_ratio decimal(10, 3) NOT NULL DEFAULT 0.000 COMMENT '代收收益比例',
    payout_profit_ratio  decimal(10, 3) NOT NULL DEFAULT 0.000 COMMENT '代付收益比例',
    is_enabled           tinyint(1) UNSIGNED NOT NULL DEFAULT 1 COMMENT '开关状态[1-开启｜0-关闭]',
    created              datetime NULL comment '创建时间',
    updated              datetime NULL comment '更新时间',
    UNIQUE INDEX uni_merchant_profit_config_merchant_id(merchant_id) USING BTREE
) ENGINE = InnoDB COMMENT = '商户收益配置';


-- 创建商户机器人配置表
CREATE TABLE merchant_bots_config
(
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    token        varchar(128) NOT NULL comment '机器人token',
    user_name    varchar(128) NULL comment '机器人用户名',
    nick_name    varchar(128) NULL comment '机器人昵称',
    type         TINYINT(1) NOT NULL comment '使用范围类型[1-merchant]',
    token_status tinyint(1) NULL DEFAULT 1 COMMENT 'Token状态[1-有效｜0-无效]',
    is_enabled   tinyint(1) NULL DEFAULT 1 COMMENT '开关[1-开启｜0-关闭]',
    created      datetime NULL comment '创建时间',
    updated      datetime NULL comment '更新时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB COMMENT='商户机器人配置表';

-- 增加唯一索引
create unique index uni_merchant_bots_config_t on merchant_bots_config (type);

-- 创建商户机器人白名单表
CREATE TABLE merchant_bot_whitelist
(
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    merchant_id          varchar(50)    NOT NULL COMMENT '商户ID',
    chat_id       VARCHAR(128)  NOT NULL COMMENT 'TG用户id',
    is_enabled    TINYINT(1) NULL DEFAULT 1 COMMENT '启用状态[1-启用｜0-禁用]',
    remark        VARCHAR(512) NULL comment '描述',
    created       datetime NULL comment '创建时间',
    updated       datetime NULL comment '更新时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB COMMENT='商户机器人白名单表';

-- 增加唯一索引
create unique index uni_merchant_bot_whitelist_ci on merchant_bot_whitelist (chat_id);

