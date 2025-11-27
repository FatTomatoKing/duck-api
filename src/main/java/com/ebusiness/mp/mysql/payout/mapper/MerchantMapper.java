package com.ebusiness.mp.mysql.payout.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.ebusiness.constant.DataSourceNames;
import com.ebusiness.constant.enums.EnableStatusEnums;
import com.ebusiness.mp.mybatis.BaseMapperX;
import com.ebusiness.mp.mybatis.LambdaQueryWrapperX;
import com.ebusiness.mp.mysql.payout.entity.MerchantEntity;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.util.StringUtils;

import java.util.Collection;
import java.util.List;

/**
 * @author user
 * @description 针对表【merchant(商户)】的数据库操作Mapper
 * @createDate 2025-06-07 17:58:27
 * @Entity generator.domain.Merchant
 */

@Mapper
@DS(DataSourceNames.PAYMENT_MYSQL)
public interface MerchantMapper extends BaseMapperX<MerchantEntity> {

    default List<MerchantEntity> selectEntitiesAll(
            String merchantId,
            EnableStatusEnums status,
            SFunction<MerchantEntity, ?>... columns) {
        LambdaQueryWrapperX<MerchantEntity> queryWrapperX = build();
        queryWrapperX.select(columns);
        queryWrapperX.eqIfPresent(MerchantEntity::getMerchantId, merchantId);
        queryWrapperX.eqIfPresent(MerchantEntity::getEnable, status);

        return selectList(queryWrapperX);
    }

    default MerchantEntity queryMerchantByMerchantId(String merchantId, EnableStatusEnums status){
        if (!StringUtils.hasText(merchantId)){
            return null;
        }
        LambdaQueryWrapperX<MerchantEntity> queryWrapperX = build();
        queryWrapperX.eq(MerchantEntity::getMerchantId, merchantId);
        queryWrapperX.eqIfPresent(MerchantEntity::getEnable, status);
        return selectOne(queryWrapperX);
    }

    default List<MerchantEntity> selectEntitiesByMerchantIds(
            Collection<String> merchantIds,
            EnableStatusEnums status,
            SFunction<MerchantEntity, ?>... columns) {

        LambdaQueryWrapperX<MerchantEntity> queryWrapperX = build();
        queryWrapperX.select(columns);
        queryWrapperX.eqIfPresent(MerchantEntity::getEnable, status);
        queryWrapperX.inIfPresent(MerchantEntity::getMerchantId, merchantIds);
        return selectList(queryWrapperX);
    }
}
