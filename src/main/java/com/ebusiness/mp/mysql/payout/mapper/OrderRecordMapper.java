package com.ebusiness.mp.mysql.payout.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ebusiness.business.common.dto.DatesRangeQueryReqDto;
import com.ebusiness.business.merchant.dto.req.DataReceivePayoutQueryReqDto;
import com.ebusiness.business.merchant.dto.req.PayoutOrderQueryReqDto;
import com.ebusiness.business.merchant.dto.rsp.DataReceivePayoutQueryRspDto;
import com.ebusiness.constant.DataSourceNames;
import com.ebusiness.constant.enums.OrderStatusEnums;
import com.ebusiness.mp.mybatis.BaseMapperX;
import com.ebusiness.mp.mybatis.LambdaQueryWrapperX;
import com.ebusiness.mp.mybatis.PageParam;
import com.ebusiness.mp.mybatis.PageResult;
import com.ebusiness.mp.mysql.payout.entity.OrderRecordEntity;
import com.ebusiness.tgbot.dto.PayoutStatisticsDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * @author zard
 * @createDate 2025-06-07 14:10:37
 */
@Mapper
@DS(DataSourceNames.PAYMENT_MYSQL)
public interface OrderRecordMapper extends BaseMapperX<OrderRecordEntity> {

    default PageResult<OrderRecordEntity> listPagePayoutOrder(
            PageParam pageParam, DatesRangeQueryReqDto datesRange, PayoutOrderQueryReqDto queryDto,
            String merchantId) {
        IPage<OrderRecordEntity> iPage = listPagePayoutOrderPrivate(
                pageParam.toPage(), datesRange.getDatesStart(), datesRange.getDatesLast(), queryDto, merchantId,
                OrderStatusEnums.ORDER_FAILED, OrderStatusEnums.PAYMENT_FAILED, OrderStatusEnums.PAYMENT_SUCCESS);
        return PageResult.of(iPage);
    }

    IPage<OrderRecordEntity> listPagePayoutOrderPrivate(
            Page<?> page,
            @Param("datesStart") Integer datesStart,
            @Param("datesLast") Integer datesLast,
            @Param("queryDto") PayoutOrderQueryReqDto queryDto,
            // 数据权限
            @Param("merchantId") String merchantId,
            @Param("orderFailed") OrderStatusEnums orderFailed,
            @Param("orderPaymentFailed") OrderStatusEnums orderPaymentFailed,
            @Param("orderPaymentSuccess") OrderStatusEnums orderPaymentSuccess);

    default PageResult<DataReceivePayoutQueryRspDto> listPageStatisticPayout(
            PageParam pageParam, DatesRangeQueryReqDto datesRange, DataReceivePayoutQueryReqDto queryDto,
            String merchantId) {
        IPage<DataReceivePayoutQueryRspDto> iPage = listPageStatisticPayoutPrivate(
                pageParam.toPage(), datesRange.getDatesStart(), datesRange.getDatesLast(), OrderStatusEnums.PAYMENT_SUCCESS, queryDto, merchantId);
        return PageResult.of(iPage);
    }

    IPage<DataReceivePayoutQueryRspDto> listPageStatisticPayoutPrivate(
            Page<?> page,
            @Param("datesStart") Integer datesStart,
            @Param("datesLast") Integer datesLast,
            @Param("successStatus") OrderStatusEnums successStatus,
            @Param("queryDto") DataReceivePayoutQueryReqDto queryDto,
            // 这个是数据权限
            @Param("merchantId") String merchantId);

    /**
     * 查询代付订单 by merchant_order_no / order_no / utr
     *
     * @param merchantId merchant ID
     * @param queryParam search keyword (merchant_order_no / order_no / utr)
     * @return order entity or null if not found
     */
    default List<OrderRecordEntity> selectEntityByKeyword(String merchantId, String queryParam){
        LambdaQueryWrapperX<OrderRecordEntity> queryWrapperX = build();
        
        // 必须是这个商户的id
        queryWrapperX.eq(OrderRecordEntity::getMerchantId, merchantId);
        
        // 匹配当中任意一个: merchant_order_no / order_no / utr
        queryWrapperX.and(wrapper -> wrapper
                .eq(OrderRecordEntity::getMerchantOrderNo, queryParam)
                .or()
                .eq(OrderRecordEntity::getOrderNo, queryParam)
                .or()
                .eq(OrderRecordEntity::getUtr, queryParam)
        );
        
        // 按创建时间倒序
        queryWrapperX.orderByDesc(OrderRecordEntity::getCreated);


        return selectList(queryWrapperX);
    }

    /**
     * Query daily payout order statistics
     *
     * @param merchantId merchant ID
     * @param dates date in format YYYYMMDD
     * @param successStatus success status enum
     * @return payout statistics
     */
    PayoutStatisticsDto dailyPayoutStatistics(
            @Param("merchantId") String merchantId,
            @Param("dates") Integer dates,
            @Param("successStatus") OrderStatusEnums successStatus
    );

    /**
     * Query payout order statistics by time range
     *
     * @param merchantId merchant ID
     * @param startTime start time
     * @param successStatus success status enum
     * @return payout statistics
     */
    PayoutStatisticsDto payoutStatisticsByTimeRange(
            @Param("merchantId") String merchantId,
            @Param("startTime") Date startTime,
            @Param("successStatus") OrderStatusEnums successStatus
    );
}
