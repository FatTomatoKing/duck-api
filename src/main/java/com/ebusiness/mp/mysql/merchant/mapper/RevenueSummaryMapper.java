package com.ebusiness.mp.mysql.merchant.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ebusiness.business.merchant.dto.req.MerchantIncomeStatisticReqDto;
import com.ebusiness.business.merchant.dto.rsp.MerchantRevenueStatisticRspDto;
import com.ebusiness.business.common.dto.DatesRangeQueryReqDto;
import com.ebusiness.constant.DataSourceNames;
import com.ebusiness.constant.enums.OrderStatusEnums;
import com.ebusiness.mp.mybatis.PageParam;
import com.ebusiness.mp.mybatis.PageResult;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.lang.NonNull;

/**
 * Merchant Income Statistic Mapper
 *
 * @author zard
 * @since 2025/11/20
 */
@Mapper
@DS(DataSourceNames.PAYMENT_MYSQL)
public interface RevenueSummaryMapper {

    default PageResult<MerchantRevenueStatisticRspDto> listPageRevenueStatistics(
            PageParam pageParam,
            DatesRangeQueryReqDto dateRange,
            MerchantIncomeStatisticReqDto queryDto) {

        IPage<MerchantRevenueStatisticRspDto> orderStatusLogEntityIPage = listPageRevenueStatisticsPrivate(
                pageParam.toPage(), dateRange.getDatesStart(), dateRange.getDatesLast(), queryDto, OrderStatusEnums.PAYMENT_SUCCESS);
        return PageResult.of(orderStatusLogEntityIPage);
    }

    IPage<MerchantRevenueStatisticRspDto> listPageRevenueStatisticsPrivate(
            Page<?> page,
            @Param("datesStart") Integer datesStart,
            @Param("datesLast") Integer datesLast,
            @Param("queryDto") @NonNull MerchantIncomeStatisticReqDto queryDto,
            @Param("paymentSuccess") @NonNull OrderStatusEnums paymentSuccess);
}

