package com.ebusiness.business.payout.service;

import com.ebusiness.business.common.dto.DatesRangeQueryReqDto;
import com.ebusiness.business.merchant.dto.req.DataReceivePayoutQueryReqDto;
import com.ebusiness.business.merchant.dto.req.PayoutOrderQueryReqDto;
import com.ebusiness.business.merchant.dto.rsp.DataReceivePayoutQueryRspDto;
import com.ebusiness.constant.enums.OrderStatusEnums;
import com.ebusiness.constant.enums.ReceivePayoutTypeEnums;
import com.ebusiness.mp.mybatis.PageParam;
import com.ebusiness.mp.mybatis.PageResult;
import com.ebusiness.mp.mysql.payout.entity.OrderRecordEntity;
import com.ebusiness.mp.mysql.payout.mapper.OrderRecordMapper;
import com.ebusiness.tgbot.dto.PayoutStatisticsDto;
import com.ebusiness.util.BigDecimalUtils;
import com.ebusiness.util.DateUtils;
import com.ebusiness.util.NumberUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderRecordService {
    private final OrderRecordMapper orderRecordMapper;

    public PageResult<OrderRecordEntity> listPagePayoutOrder(
            PageParam pageParam, DatesRangeQueryReqDto datesRange, PayoutOrderQueryReqDto queryDto,
            String merchantId) {
        return orderRecordMapper.listPagePayoutOrder(pageParam, datesRange, queryDto, merchantId);
    }

    public PageResult<DataReceivePayoutQueryRspDto> listPageStatisticPayout(
            PageParam pageParam, DatesRangeQueryReqDto datesRange, DataReceivePayoutQueryReqDto queryDto,
            String merchantId) {
        PageResult<DataReceivePayoutQueryRspDto> pageResult = orderRecordMapper.listPageStatisticPayout(
                pageParam, datesRange, queryDto, merchantId);
        List<DataReceivePayoutQueryRspDto> dtoList = pageResult.getList();
        postStatisticPayout(dtoList);
        return pageResult;
    }

    private void postStatisticPayout(List<DataReceivePayoutQueryRspDto> dtoList) {
        if (dtoList == null || dtoList.isEmpty()) {
            return;
        }

        for (DataReceivePayoutQueryRspDto dto : dtoList) {
            dto.setReceivePayoutType(ReceivePayoutTypeEnums.PAYOUT);
            dto.setSuccessRate(BigDecimalUtils.divide4(dto.getSuccessNumber(), dto.getTotalNumber()));
            dto.setAverageSeconds(NumberUtils.divide(dto.getTotalSeconds(), dto.getTotalNumber()));
        }
    }

    public List<OrderRecordEntity> selectEntityByKeyword(String merchantId, String queryParam) {
        return orderRecordMapper.selectEntityByKeyword(merchantId, queryParam);
    }

    /**
     * Query daily payout statistics
     *
     * @param merchantId merchant ID
     * @return payout statistics
     */
    public PayoutStatisticsDto dailyPayoutStatistics(String merchantId){
        Integer dates = DateUtils.convertToInteger(LocalDate.now());
        PayoutStatisticsDto payoutStatisticsDto = orderRecordMapper.dailyPayoutStatistics(merchantId, dates, OrderStatusEnums.PAYMENT_SUCCESS);
        postPayoutStatistics(payoutStatisticsDto);
        return payoutStatisticsDto;
    }

    /**
     * 查询最近半小时统计
     *
     * @param merchantId merchant ID
     * @return payout statistics
     */
    public PayoutStatisticsDto last30MinutesPayoutStatistics(String merchantId){
        Date startTime = new Date(System.currentTimeMillis() - 30 * 60 * 1000);
        PayoutStatisticsDto payoutStatisticsDto =
                orderRecordMapper.payoutStatisticsByTimeRange(merchantId, startTime, OrderStatusEnums.PAYMENT_SUCCESS);
        postPayoutStatistics(payoutStatisticsDto);
        return payoutStatisticsDto;
    }

    /**
     * 查询最近一小时统计
     *
     * @param merchantId merchant ID
     * @return payout statistics
     */
    public PayoutStatisticsDto lastHourPayoutStatistics(String merchantId){
        Date startTime = new Date(System.currentTimeMillis() - 60 * 60 * 1000);
        PayoutStatisticsDto payoutStatisticsDto =
                orderRecordMapper.payoutStatisticsByTimeRange(merchantId, startTime, OrderStatusEnums.PAYMENT_SUCCESS);
        postPayoutStatistics(payoutStatisticsDto);
        return payoutStatisticsDto;
    }

    private void postPayoutStatistics(PayoutStatisticsDto dto) {
        if (dto == null) {
            return;
        }
        // Calculate success rate as percentage (multiply by 100)
        BigDecimal rate = BigDecimalUtils.divide4(dto.getSuccessNumber(), dto.getTotalNumber());
        if (rate != null) {
            dto.setSuccessRate(rate.multiply(BigDecimal.valueOf(100)));
        }
    }
}
