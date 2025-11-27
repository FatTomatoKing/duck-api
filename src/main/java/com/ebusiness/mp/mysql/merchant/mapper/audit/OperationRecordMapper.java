package com.ebusiness.mp.mysql.merchant.mapper.audit;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.ebusiness.constant.DataSourceNames;
import com.ebusiness.mp.mybatis.BaseMapperX;
import com.ebusiness.mp.mysql.merchant.entity.audit.OperationRecordEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author suyh
 * @since 2024-09-02
 */
@Mapper
@DS(DataSourceNames.PAYMENT_MYSQL)
public interface OperationRecordMapper extends BaseMapperX<OperationRecordEntity> {
}
