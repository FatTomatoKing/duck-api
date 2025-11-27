package com.ebusiness.business.cem.service;

import com.ebusiness.constant.enums.EnableStatusEnums;
import com.ebusiness.mp.mysql.cem.entity.PaymentSuccessRateMatchAmountConfigEntity;
import com.ebusiness.mp.mysql.cem.mapper.PaymentSuccessRateMatchAmountConfigMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * @author suyh
 * @since 2025-05-30
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentSuccessRateMatchAmountConfigService {
    private final PaymentSuccessRateMatchAmountConfigMapper paymentSuccessRateMatchAmountConfigMapper;

    public List<BigDecimal> paymentSuccessRateAmountList() {
        List<PaymentSuccessRateMatchAmountConfigEntity> entityList = paymentSuccessRateMatchAmountConfigMapper.selectList();
        if (entityList == null || entityList.isEmpty()) {
            return null;
        }

        List<BigDecimal> matchAmountList = new ArrayList<>();
        for (PaymentSuccessRateMatchAmountConfigEntity entity : entityList) {
            EnableStatusEnums enable = entity.getEnable();
            if (enable != null && enable == EnableStatusEnums.ENABLE && entity.getMatchAmount() != null) {
                matchAmountList.add(entity.getMatchAmount());
            }
        }
        matchAmountList.sort(BigDecimal::compareTo);
        return matchAmountList;
    }
}
