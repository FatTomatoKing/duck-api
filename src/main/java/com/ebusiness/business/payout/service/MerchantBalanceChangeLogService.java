package com.ebusiness.business.payout.service;


import com.ebusiness.mp.mysql.payout.entity.MerchantBalanceChangeLogEntity;
import com.ebusiness.mp.mysql.payout.mapper.MerchantBalanceChangeLogMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class MerchantBalanceChangeLogService {

    private final MerchantBalanceChangeLogMapper merchantBalanceChangeLogMapper;

    public MerchantBalanceChangeLogEntity selectLatestMerchantBalance(Integer dates, String merchantId) {
        if (dates == null || !StringUtils.hasText(merchantId)){
            return null;
        }
        return merchantBalanceChangeLogMapper.selectLatestMerchantBalance(dates, merchantId);
    }
}
