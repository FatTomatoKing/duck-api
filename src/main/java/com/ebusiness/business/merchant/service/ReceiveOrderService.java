package com.ebusiness.business.merchant.service;

import com.ebusiness.business.cem.service.SchedulingTransferRecordService;
import com.ebusiness.business.common.dto.DatesRangeQueryReqDto;
import com.ebusiness.business.merchant.dto.req.DataReceivePayoutQueryReqDto;
import com.ebusiness.business.merchant.dto.req.ReceiveOrderQueryReqDto;
import com.ebusiness.business.merchant.dto.rsp.DataReceivePayoutQueryRspDto;
import com.ebusiness.business.merchant.dto.rsp.ReceiveOrderRspDto;
import com.ebusiness.mp.mybatis.PageParam;
import com.ebusiness.mp.mybatis.PageResult;
import com.ebusiness.mp.mysql.cem.entity.SchedulingTransferRecordEntity;
import com.ebusiness.mvc.authentication.LoginUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author suyh
 * @since 2025-11-20
 */
@RequiredArgsConstructor
@Service
@Slf4j
public class ReceiveOrderService {
    private final SchedulingTransferRecordService schedulingTransferRecordService;

    public PageResult<ReceiveOrderRspDto> listPageReceiveOrder(
            LoginUser loginUser, PageParam pageParam,
            DatesRangeQueryReqDto datesRange, ReceiveOrderQueryReqDto reqDto) {
        // TODO: suyh - 用户数据权限。
        PageResult<SchedulingTransferRecordEntity> entityPageResult = schedulingTransferRecordService.listPageReceiveOrder(
                pageParam, datesRange, reqDto,
                SchedulingTransferRecordEntity::getId,
                SchedulingTransferRecordEntity::getDates,
                SchedulingTransferRecordEntity::getCpOrder, SchedulingTransferRecordEntity::getMchntOrderNo,
                SchedulingTransferRecordEntity::getStatusField, SchedulingTransferRecordEntity::getReceiverUid,
                SchedulingTransferRecordEntity::getCreated, SchedulingTransferRecordEntity::getMtime,
                SchedulingTransferRecordEntity::getAmount, SchedulingTransferRecordEntity::getUtr,
                SchedulingTransferRecordEntity::getUpi, SchedulingTransferRecordEntity::getReason);

        return entityPageResult.map(ReceiveOrderRspDto::new);
    }

    public PageResult<DataReceivePayoutQueryRspDto> listPageStatisticReceive(
            LoginUser loginUser, PageParam pageParam, DatesRangeQueryReqDto datesRange,
            DataReceivePayoutQueryReqDto queryDto) {
        // TODO: suyh - 用户数据权限。
        return schedulingTransferRecordService.listPageStatisticReceive(pageParam, datesRange, queryDto);
    }
}
