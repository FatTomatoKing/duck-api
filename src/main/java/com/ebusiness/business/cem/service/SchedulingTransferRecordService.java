package com.ebusiness.business.cem.service;

import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.ebusiness.business.common.dto.DatesRangeQueryReqDto;
import com.ebusiness.business.merchant.dto.req.DataReceivePayoutQueryReqDto;
import com.ebusiness.business.merchant.dto.req.ReceiveOrderQueryReqDto;
import com.ebusiness.business.merchant.dto.rsp.DataReceivePayoutQueryRspDto;
import com.ebusiness.mp.mybatis.PageParam;
import com.ebusiness.mp.mybatis.PageResult;
import com.ebusiness.mp.mysql.cem.entity.SchedulingTransferRecordEntity;
import com.ebusiness.mp.mysql.cem.mapper.SchedulingTransferRecordMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author suyh
 * @since 2025-11-20
 */
@RequiredArgsConstructor
@Service
@Slf4j
public class SchedulingTransferRecordService {
    private final SchedulingTransferRecordMapper schedulingTransferRecordMapper;

    public PageResult<SchedulingTransferRecordEntity> listPageReceiveOrder(
            PageParam pageParam, DatesRangeQueryReqDto datesRange, ReceiveOrderQueryReqDto reqDto,
            SFunction<SchedulingTransferRecordEntity, ?>... columns) {
        return schedulingTransferRecordMapper.listPageReceiveOrder(pageParam, datesRange, reqDto, columns);
    }

    public List<String> dropDownMerchantList() {
        List<String> pns = schedulingTransferRecordMapper.selectPnList();
        if (pns == null) {
            return null;
        }

        return pns.stream().filter(StringUtils::hasText).collect(Collectors.toList());
    }

    public PageResult<DataReceivePayoutQueryRspDto> listPageStatisticReceive(
            PageParam pageParam, DatesRangeQueryReqDto datesRange, DataReceivePayoutQueryReqDto queryDto) {
        // TODO: suyh - 需要按商户ID 分组统计，同时还需要拿到商户No 。目前还不确定这两者如何取，所以暂时做不了。
        return PageResult.empty();
    }
}
