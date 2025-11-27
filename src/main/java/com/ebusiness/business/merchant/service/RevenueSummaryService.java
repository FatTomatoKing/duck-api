package com.ebusiness.business.merchant.service;

import com.ebusiness.business.merchant.dto.req.MerchantIncomeStatisticReqDto;
import com.ebusiness.business.merchant.dto.rsp.MerchantRevenueStatisticRspDto;

import com.ebusiness.business.common.dto.DatesRangeQueryReqDto;
import com.ebusiness.business.payout.service.MerchantBalanceChangeLogService;
import com.ebusiness.constant.enums.EnableStatusEnums;
import com.ebusiness.mp.mybatis.PageParam;
import com.ebusiness.mp.mybatis.PageResult;
import com.ebusiness.mp.mysql.merchant.entity.MerchantProfitConfigEntity;
import com.ebusiness.mp.mysql.merchant.mapper.MerchantProfitConfigMapper;
import com.ebusiness.mp.mysql.payout.entity.MerchantBalanceChangeLogEntity;
import com.ebusiness.mp.mysql.merchant.mapper.RevenueSummaryMapper;
import com.ebusiness.util.BigDecimalUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Income Summary Service
 *
 * @author zard
 * @since 2025/11/20
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RevenueSummaryService {

    private final RevenueSummaryMapper revenueSummaryMapper;
    private final MerchantBalanceChangeLogService merchantBalanceChangeLogService;
    private final MerchantProfitConfigMapper merchantProfitConfigMapper;

    public PageResult<MerchantRevenueStatisticRspDto> listPageRevenueStatistics(
            PageParam pageParam, DatesRangeQueryReqDto dateRange, MerchantIncomeStatisticReqDto reqDto) {

        PageResult<MerchantRevenueStatisticRspDto> pageResult =
                revenueSummaryMapper.listPageRevenueStatistics(pageParam, dateRange, reqDto);

        List<MerchantRevenueStatisticRspDto> records = pageResult.getList();
        if (CollectionUtils.isEmpty(records)) {
            return pageResult;
        }

        Map<String, MerchantProfitConfigEntity> profitConfigMap = buildProfitConfigMap(records);

        records.forEach(record -> postRevenueStatisticData(record, profitConfigMap));

        return pageResult;
    }

    /**
     * 构建利润配置map
     *
     * @param records Revenue summary records
     * @return Profit config map, key: merchantId, value: MerchantProfitConfigEntity
     */
    private Map<String, MerchantProfitConfigEntity> buildProfitConfigMap(
            List<MerchantRevenueStatisticRspDto> records) {

        Set<String> merchantIdSet = records.stream()
                .map(MerchantRevenueStatisticRspDto::getMerchantId)
                .collect(Collectors.toSet());

        List<MerchantProfitConfigEntity> profitConfigList =
                merchantProfitConfigMapper.selectByMerchantIds(merchantIdSet, EnableStatusEnums.ENABLE);

        return profitConfigList.stream().collect(Collectors.toMap(MerchantProfitConfigEntity::getMerchantId, Function.identity()));
    }

    /**
     * 后置处理
     *
     * @param record Revenue summary record
     * @param profitConfigMap Merchant profit config map
     */
    private void postRevenueStatisticData(
            MerchantRevenueStatisticRspDto record,
            Map<String, MerchantProfitConfigEntity> profitConfigMap) {

        String merchantId = record.getMerchantId();
        Integer dates = record.getDates();

        // 设置余额
        setMerchantBalance(record, dates, merchantId);


        BigDecimal payoutAmount = Optional.ofNullable(record.getPayoutSuccessfulAmount())
                .orElse(BigDecimal.ZERO);
        // todo zard receiveAmount 代收的金额待确定
        BigDecimal receiveAmount = Optional.ofNullable(record.getReceiveSuccessfulAmount())
                .orElse(BigDecimal.ZERO);
        record.setDifferenceAmount(payoutAmount.subtract(receiveAmount));

        // 计算设置利润
        MerchantProfitConfigEntity profitConfig = profitConfigMap.get(merchantId);
        computeAndSetMerchantProfit(record, profitConfig, receiveAmount, payoutAmount);
    }

    /**
     * 设置商户余额
     * 以下逻辑同 payout
     * v3.4.1.4 余额字段（商户余额）取当日最新的一条的 merchant_balance_change_log 表中的 balance_settle 变动后余额字段
     * @param record Revenue summary record
     * @param dates Date
     * @param merchantId Merchant ID
     */
    private void setMerchantBalance(MerchantRevenueStatisticRspDto record, Integer dates, String merchantId) {
        MerchantBalanceChangeLogEntity balanceLog =
                merchantBalanceChangeLogService.selectLatestMerchantBalance(dates, merchantId);

        BigDecimal merchantBalance = Optional.ofNullable(balanceLog)
                .map(MerchantBalanceChangeLogEntity::getBalanceSettle)
                .orElse(BigDecimal.ZERO);
        // v3.4.1.4 余额字段（商户余额）取当日最新的一条的 merchant_balance_change_log 表中的 balance_settle 变动后余额字段
        record.setMerchantBalance(merchantBalance);
    }

    /**
     * 计算并设置商户利润
     * 利润 = 代收成功金额 × 代收收益比例% + 代付成功金额 × 代付收益比例%
     * 
     * @param record Response DTO
     * @param profitConfig Profit config entity
     * @param receiveAmount Receive successful amount
     * @param payoutAmount Payout successful amount
     */
    private void computeAndSetMerchantProfit(
            MerchantRevenueStatisticRspDto record,
            MerchantProfitConfigEntity profitConfig,
            BigDecimal receiveAmount,
            BigDecimal payoutAmount) {

        if (profitConfig == null) {
            record.setProfit("Configuration not found.");
            return;
        }
        

        BigDecimal receiveProfitRatio = Optional.ofNullable(profitConfig.getReceiveProfitRatio())
                .orElse(BigDecimal.ZERO);
        BigDecimal payoutProfitRatio = Optional.ofNullable(profitConfig.getPayoutProfitRatio())
                .orElse(BigDecimal.ZERO);
        // 利润 = 代收成功金额 × 代收收益比例% + 代付成功金额 × 代付收益比例%
        // profit: receiveAmount * receiveProfitRatio / 100 + payoutAmount * payoutProfitRatio / 100
        BigDecimal receiveProfit = BigDecimalUtils.divide2(
                receiveAmount.multiply(receiveProfitRatio), 100);
        BigDecimal payoutProfit = BigDecimalUtils.divide2(
                payoutAmount.multiply(payoutProfitRatio), 100);
        
        BigDecimal totalProfit = receiveProfit.add(payoutProfit);
        Optional.of(totalProfit).map(BigDecimal::toString).ifPresent(record::setProfit);
    }
}

