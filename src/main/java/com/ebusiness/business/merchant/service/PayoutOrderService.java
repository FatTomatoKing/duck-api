package com.ebusiness.business.merchant.service;

import com.ebusiness.business.common.dto.DatesRangeQueryReqDto;
import com.ebusiness.business.merchant.dto.req.DataReceivePayoutQueryReqDto;
import com.ebusiness.business.merchant.dto.req.PayoutOrderQueryReqDto;
import com.ebusiness.business.merchant.dto.rsp.DataReceivePayoutQueryRspDto;
import com.ebusiness.business.merchant.dto.rsp.PayoutOrderRspDto;
import com.ebusiness.business.payout.service.MerchantService;
import com.ebusiness.business.payout.service.OrderRecordService;
import com.ebusiness.mp.mybatis.PageParam;
import com.ebusiness.mp.mybatis.PageResult;
import com.ebusiness.mp.mysql.payout.entity.MerchantEntity;
import com.ebusiness.mp.mysql.payout.entity.OrderRecordEntity;
import com.ebusiness.mvc.authentication.LoginUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @author suyh
 * @since 2025-11-20
 */
@RequiredArgsConstructor
@Service
@Slf4j
public class PayoutOrderService {
    private final OrderRecordService orderRecordService;
    private final MerchantService merchantService;

    public PageResult<PayoutOrderRspDto> listPagePayoutOrder(
            LoginUser loginUser, PageParam pageParam, DatesRangeQueryReqDto datesRange,
            PayoutOrderQueryReqDto queryDto) {
        String merchantId = loginUser.getUser().getMerchantId();

        PageResult<OrderRecordEntity> entityPageResult = orderRecordService.listPagePayoutOrder(
                pageParam, datesRange, queryDto, merchantId);
        return postListPagePayoutOrder(entityPageResult);
    }

    private PageResult<PayoutOrderRspDto> postListPagePayoutOrder(
            PageResult<OrderRecordEntity> entityPageResult) {
        List<OrderRecordEntity> sourceEntities = entityPageResult.getList();
        if (sourceEntities == null || sourceEntities.isEmpty()) {
            return PageResult.of(null, entityPageResult.getTotal());
        }

        List<MerchantEntity> merchantEntities = merchantService.selectEntitiesAll(
                null, null,
                MerchantEntity::getMerchantId, MerchantEntity::getMerchantName);
        if (merchantEntities == null) {
            merchantEntities = new ArrayList<>();
        }

        List<PayoutOrderRspDto> dtoList = new ArrayList<>();
        for (OrderRecordEntity entity : sourceEntities) {
            String merchantId = entity.getMerchantId();
            String merchantName = null;
            if (StringUtils.hasText(merchantId)) {
                for (MerchantEntity merchantEntity : merchantEntities) {
                    if (Objects.equals(merchantId, merchantEntity.getMerchantId())) {
                        merchantName = merchantEntity.getMerchantName();
                        break;
                    }
                }
            }

            PayoutOrderRspDto dto = new PayoutOrderRspDto(entity);
            dto.setMerchantName(merchantName);
            dtoList.add(dto);
        }

        return PageResult.of(dtoList, entityPageResult.getTotal());
    }

    public PageResult<DataReceivePayoutQueryRspDto> listPageStatisticPayout(
            LoginUser loginUser, PageParam pageParam, DatesRangeQueryReqDto datesRange,
            DataReceivePayoutQueryReqDto queryDto) {
        String merchantId = loginUser.getUser().getMerchantId();
        return orderRecordService.listPageStatisticPayout(pageParam, datesRange, queryDto, merchantId);
    }
}
