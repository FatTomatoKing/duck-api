package com.ebusiness.mp.mysql.merchant.mapper.audit;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.ebusiness.constant.DataSourceNames;
import com.ebusiness.mp.mybatis.BaseMapperX;
import com.ebusiness.mp.mysql.merchant.entity.audit.OperationDetailRecordEntity;
import org.apache.ibatis.annotations.Mapper;

/**
* @author user
* @description 针对表【operation_detail_record(操作明细日志表)】的数据库操作Mapper
* @createDate 2025-08-26 16:06:55
* @Entity generator.domain.OperationDetailRecord
*/
@Mapper
@DS(DataSourceNames.PAYMENT_MYSQL)
public interface OperationDetailRecordMapper extends BaseMapperX<OperationDetailRecordEntity> {



}
