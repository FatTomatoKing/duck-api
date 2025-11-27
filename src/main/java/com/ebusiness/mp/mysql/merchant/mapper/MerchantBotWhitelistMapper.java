package com.ebusiness.mp.mysql.merchant.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.ebusiness.business.merchant.dto.req.MerchantBotWhitelistQueryReqDto;
import com.ebusiness.constant.DataSourceNames;
import com.ebusiness.mp.mybatis.BaseMapperX;
import com.ebusiness.mp.mybatis.LambdaQueryWrapperX;
import com.ebusiness.mp.mybatis.PageParam;
import com.ebusiness.mp.mybatis.PageResult;
import com.ebusiness.mp.mysql.merchant.entity.MerchantBotWhitelistEntity;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * @author zard
 * @since 2025-07-18 11:21:01
 * @description 针对表【svip_order_bot_whitelist(SVIP订单机器人白名单表)】的数据库操作Mapper
 */
@Mapper
@DS(DataSourceNames.MERCHANT_MYSQL)
public interface MerchantBotWhitelistMapper extends BaseMapperX<MerchantBotWhitelistEntity> {


    default PageResult<MerchantBotWhitelistEntity> listPage(
            PageParam pageParam, MerchantBotWhitelistQueryReqDto queryReq) {
        LambdaQueryWrapperX<MerchantBotWhitelistEntity> queryWrapperX = build();
        queryWrapperX.likeIfPresent(MerchantBotWhitelistEntity::getChatId, queryReq.getChatIdLike());
        queryWrapperX.likeIfPresent(MerchantBotWhitelistEntity::getRemark, queryReq.getRemarkLike());
        queryWrapperX.likeIfPresent(MerchantBotWhitelistEntity::getMerchantId, queryReq.getMerchantIdLike());
        queryWrapperX.orderByDesc(MerchantBotWhitelistEntity::getId);
        return selectPage(pageParam, queryWrapperX);
    }

    default MerchantBotWhitelistEntity selectByChatId(String chatId) {
        if (!StringUtils.hasText(chatId)) {
            return null;
        }
        LambdaQueryWrapperX<MerchantBotWhitelistEntity> queryWrapperX = build();
        queryWrapperX.eq(MerchantBotWhitelistEntity::getChatId, chatId);
        return selectOne(queryWrapperX);
    }

    /**
     * Query all whitelist records for a merchant
     * 
     * @param merchantId merchant ID
     * @return list of whitelist entities
     */
    default List<MerchantBotWhitelistEntity> selectListByMerchantId(String merchantId) {
        if (!StringUtils.hasText(merchantId)) {
            return null;
        }
        LambdaQueryWrapperX<MerchantBotWhitelistEntity> queryWrapperX = build();
        queryWrapperX.eq(MerchantBotWhitelistEntity::getMerchantId, merchantId);
        return selectList(queryWrapperX);
    }
}
