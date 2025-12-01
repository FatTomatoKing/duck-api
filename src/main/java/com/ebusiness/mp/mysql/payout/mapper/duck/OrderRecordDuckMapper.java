package com.ebusiness.mp.mysql.payout.mapper.duck;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ebusiness.business.common.dto.DatesRangeQueryReqDto;
import com.ebusiness.business.merchant.dto.req.DataReceivePayoutQueryReqDto;
import com.ebusiness.business.merchant.dto.req.PayoutOrderQueryReqDto;
import com.ebusiness.business.merchant.dto.rsp.DataReceivePayoutQueryRspDto;
import com.ebusiness.business.payout.dto.req.StatisticPaymentDataReqDto;
import com.ebusiness.business.payout.dto.rsp.StatisticPaymentDataRspDto;
import com.ebusiness.constant.DataSourceNames;
import com.ebusiness.constant.enums.OrderStatusEnums;
import com.ebusiness.mp.mybatis.BaseMapperX;
import com.ebusiness.mp.mybatis.LambdaQueryWrapperX;
import com.ebusiness.mp.mybatis.PageParam;
import com.ebusiness.mp.mybatis.PageResult;
import com.ebusiness.mp.mysql.payout.entity.AppEventLogEntity;
import com.ebusiness.mp.mysql.payout.entity.OrderRecordEntity;
import com.ebusiness.tgbot.dto.PayoutStatisticsDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.lang.NonNull;

import java.util.Date;
import java.util.List;

/**
 * @author zard
 * @createDate 2025-06-07 14:10:37
 */
@Mapper
@DS(DataSourceNames.STATISTICAL_ANALYSIS_DUCK)
public interface OrderRecordDuckMapper extends BaseMapperX<OrderRecordEntity> {

    @Select("select id,order_no from order_analytics where id = #{id}")
    OrderRecordEntity selectByIdCustomize(@Param("id") Long id);

    default PageResult<StatisticPaymentDataRspDto> selectPaymentStatisticDataWithoutPlatform(
            PageParam pageParam, @NonNull StatisticPaymentDataReqDto reqDto) {
        IPage<StatisticPaymentDataRspDto> statisticPaymentDataRspDtoIPage = byPaymentListPagePrivateWithoutPlatform(pageParam.toPage(), reqDto);
        return PageResult.of(statisticPaymentDataRspDtoIPage);
    }

    IPage<StatisticPaymentDataRspDto> byPaymentListPagePrivateWithoutPlatform(
            Page<?> page, @Param("queryDto") @NonNull StatisticPaymentDataReqDto reqDto);
}
