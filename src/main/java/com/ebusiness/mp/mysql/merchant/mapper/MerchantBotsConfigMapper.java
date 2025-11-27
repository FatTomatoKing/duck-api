package com.ebusiness.mp.mysql.merchant.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.ebusiness.constant.DataSourceNames;
import com.ebusiness.constant.enums.BotTypeEnums;
import com.ebusiness.mp.mybatis.BaseMapperX;
import com.ebusiness.mp.mybatis.LambdaQueryWrapperX;
import com.ebusiness.mp.mysql.merchant.entity.MerchantBotsConfigEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author zard
 * @since 2025-07-18 11:21:01
 * @description 针对表【merchant_bots_config(机器人配置表)】的数据库操作Mapper
 */
@Mapper
@DS(DataSourceNames.MERCHANT_MYSQL)
public interface MerchantBotsConfigMapper extends BaseMapperX<MerchantBotsConfigEntity>{

    default MerchantBotsConfigEntity selectOrderBotConfig(BotTypeEnums botType){
        if (botType == null){
            return null;
        }
        LambdaQueryWrapperX<MerchantBotsConfigEntity> queryWrapperX = build();
        queryWrapperX.eq(MerchantBotsConfigEntity::getType, botType);
        return selectOne(queryWrapperX);
    }
}
