package com.ebusiness.mp.mysql.payout.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.ebusiness.constant.DataSourceNames;
import com.ebusiness.mp.mybatis.BaseMapperX;
import com.ebusiness.mp.mybatis.LambdaQueryWrapperX;
import com.ebusiness.mp.mysql.payout.entity.MerchantBalanceChangeLogEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
@DS(DataSourceNames.PAYMENT_MYSQL)
public interface MerchantBalanceChangeLogMapper extends BaseMapperX<MerchantBalanceChangeLogEntity> {

    default MerchantBalanceChangeLogEntity selectLatestMerchantBalance(Integer dates, String merchantId) {
        LambdaQueryWrapperX<MerchantBalanceChangeLogEntity> queryWrapperX = build();
        queryWrapperX.eq(MerchantBalanceChangeLogEntity::getDates, dates);
        queryWrapperX.eq(MerchantBalanceChangeLogEntity::getMerchantId, merchantId);
        queryWrapperX.orderByDesc(MerchantBalanceChangeLogEntity::getCreated);
        queryWrapperX.last("limit 1");
        return selectOne(queryWrapperX);
    }
}
