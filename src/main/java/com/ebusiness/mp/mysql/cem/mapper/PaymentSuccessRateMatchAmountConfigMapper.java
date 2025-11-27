package com.ebusiness.mp.mysql.cem.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.ebusiness.constant.DataSourceNames;
import com.ebusiness.mp.mybatis.BaseMapperX;
import com.ebusiness.mp.mysql.cem.entity.PaymentSuccessRateMatchAmountConfigEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author suyh
 * @since 2025-05-30
 */
@Mapper
@DS(DataSourceNames.CEM_SLAVE_MYSQL)
public interface PaymentSuccessRateMatchAmountConfigMapper extends BaseMapperX<PaymentSuccessRateMatchAmountConfigEntity> {
}
