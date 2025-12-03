package com.ebusiness.mp.mysql.payout.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ebusiness.business.payout.dto.req.StatisticPaymentDataReqDto;
import com.ebusiness.business.payout.dto.rsp.StatisticPaymentDataRspDto;
import com.ebusiness.constant.DataSourceNames;
import com.ebusiness.mp.mybatis.BaseMapperX;
import com.ebusiness.mp.mybatis.PageParam;
import com.ebusiness.mp.mybatis.PageResult;
import com.ebusiness.mp.mysql.payout.entity.OrderRecordEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.lang.NonNull;

/**
 * @author zard
 * @createDate 2025-06-07 14:10:37
 */
@Mapper
@DS(DataSourceNames.PAYMENT_MYSQL)
public interface OrderRecordMapper extends BaseMapperX<OrderRecordEntity> {

    /**
     * 合并后的统一查询方法，根据platform参数自动决定分组维度
     * 当platform=null或''或'all'时，按dates+merchant_name分组
     * 否则按dates+merchant_name+platform分组
     */
    default PageResult<StatisticPaymentDataRspDto> selectPaymentStatisticData(
            PageParam pageParam, @NonNull StatisticPaymentDataReqDto reqDto) {
        IPage<StatisticPaymentDataRspDto> statisticPaymentDataRspDtoIPage =
                byPaymentListPagePrivateWithoutPlatform(pageParam.toPage(), reqDto);
        return PageResult.of(statisticPaymentDataRspDtoIPage);
    }

    IPage<StatisticPaymentDataRspDto> byPaymentListPagePrivateWithoutPlatform(
            Page<?> page, @Param("queryDto") @NonNull StatisticPaymentDataReqDto reqDto);
}
