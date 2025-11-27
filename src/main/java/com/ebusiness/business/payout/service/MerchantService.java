package com.ebusiness.business.payout.service;

import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.ebusiness.business.payout.dto.rsp.DropDownMerchantRspDto;
import com.ebusiness.constant.enums.EnableStatusEnums;
import com.ebusiness.mp.mysql.payout.entity.MerchantEntity;
import com.ebusiness.mp.mysql.payout.mapper.MerchantMapper;
import com.ebusiness.mvc.authentication.LoginUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MerchantService {

    private final MerchantMapper merchantMapper;

    public List<DropDownMerchantRspDto> dropDownListAll(LoginUser loginUser) {
        String merchantId = loginUser.getUser().getMerchantId();

        // 下拉选项中目前只需要这四个属性
        List<MerchantEntity> entities = selectEntitiesAll(
                merchantId,
                EnableStatusEnums.ENABLE,
                MerchantEntity::getId, MerchantEntity::getMerchantName, MerchantEntity::getMerchantId, MerchantEntity::getEnable);
        if (entities == null || entities.isEmpty()) {
            return null;
        }

        return entities.stream().map(DropDownMerchantRspDto::new).collect(Collectors.toList());
    }

    public List<MerchantEntity> selectEntitiesAll(String merchantId, EnableStatusEnums status, SFunction<MerchantEntity, ?>... columns) {
        return merchantMapper.selectEntitiesAll(merchantId, status, columns);
    }

    public MerchantEntity queryMerchantByMerchantId(String merchantId, EnableStatusEnums status) {
        return merchantMapper.queryMerchantByMerchantId(merchantId, status);
    }

    public List<MerchantEntity> selectEntitiesByMerchantIds(
            Collection<String> merchantIds,
            EnableStatusEnums status,
            SFunction<MerchantEntity, ?>... columns) {

        return merchantMapper.selectEntitiesByMerchantIds(merchantIds, status, columns);
    }
}
