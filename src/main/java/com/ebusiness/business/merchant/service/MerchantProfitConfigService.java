package com.ebusiness.business.merchant.service;

import com.ebusiness.business.common.dto.EnableDisableUpdateBody;
import com.ebusiness.business.merchant.dto.req.MerchantProfitConfigQueryReqDto;
import com.ebusiness.business.merchant.dto.req.MerchantProfitConfigReqDto;
import com.ebusiness.business.merchant.dto.rsp.MerchantProfitConfigRspDto;
import com.ebusiness.business.payout.service.MerchantService;
import com.ebusiness.constant.ErrorCodeConstants;
import com.ebusiness.constant.enums.EnableStatusEnums;
import com.ebusiness.mp.mybatis.PageParam;
import com.ebusiness.mp.mybatis.PageResult;
import com.ebusiness.mp.mysql.merchant.entity.MerchantProfitConfigEntity;
import com.ebusiness.mp.mysql.merchant.entity.MerchantTypeConfigEntity;
import com.ebusiness.mp.mysql.merchant.mapper.MerchantProfitConfigMapper;
import com.ebusiness.mp.mysql.payout.entity.MerchantEntity;
import com.ebusiness.mvc.exception.ExceptionUtil;
import com.ebusiness.util.BeanUtilsPlus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * 商户收益配置服务
 * @author zard
 * @since 2025/11/21
 */
@Service
@RequiredArgsConstructor
public class MerchantProfitConfigService {

    private final MerchantProfitConfigMapper merchantProfitConfigMapper;
    private final MerchantTypeConfigService merchantTypeConfigService;
    private final MerchantService merchantService;

    /**
     * 分页查询商户收益配置
     * 
     * 多数据源场景：
     * 1. 如果有merchantKeyword，先从merchant表（PAYMENT_MYSQL）查询merchantId列表
     * 2. 用merchantId列表查询本表（MERCHANT_MYSQL）并分页
     */
    public PageResult<MerchantProfitConfigRspDto> listPage(
            PageParam pageParam, MerchantProfitConfigQueryReqDto queryDto) {
        PageResult<MerchantProfitConfigEntity> pageResult =
                merchantProfitConfigMapper.listPage(pageParam, queryDto);

        return BeanUtilsPlus.toBean(pageResult, MerchantProfitConfigRspDto.class, this::populateOtherProperties);
    }

    /**
     * 填充其他属性（商户名称、商户类型）
     */
    private void populateOtherProperties(MerchantProfitConfigRspDto merchantProfitConfigRspDto) {
        String merchantId = merchantProfitConfigRspDto.getMerchantId();
        
        MerchantEntity merchantEntity = merchantService.queryMerchantByMerchantId(merchantId, EnableStatusEnums.ENABLE);
        if (merchantEntity != null) {
            merchantProfitConfigRspDto.setMerchantName(merchantEntity.getMerchantName());
        }
        
        @SuppressWarnings("unchecked")
        MerchantTypeConfigEntity merchantTypeConfig =
                merchantTypeConfigService.selectEntityByMerchantId(merchantId, EnableStatusEnums.ENABLE, MerchantTypeConfigEntity::getMerchantType);
        if (merchantTypeConfig != null) {
            merchantProfitConfigRspDto.setMerchantType(merchantTypeConfig.getMerchantType());
        }
    }


    /**
     * 创建商户收益配置
     */
    public Long create(MerchantProfitConfigReqDto reqDto) {
        // 校验商户是否存在
        MerchantEntity merchant = merchantService.queryMerchantByMerchantId(reqDto.getMerchantId(), EnableStatusEnums.ENABLE);
        if (merchant == null) {
            throw ExceptionUtil.business(ErrorCodeConstants.ENABLED_MERCHANT_NOT_EXISTS, reqDto.getMerchantId());
        }

        // 校验配置是否已存在
        MerchantProfitConfigEntity existConfig =
            merchantProfitConfigMapper.selectByMerchantId(reqDto.getMerchantId(), EnableStatusEnums.ENABLE);
        if (existConfig != null) {
            throw ExceptionUtil.business(ErrorCodeConstants.MERCHANT_PROFIT_CONFIG_ALREADY_EXISTS);
        }

        // 手动赋值
        MerchantProfitConfigEntity entity = new MerchantProfitConfigEntity();
        entity.setMerchantId(reqDto.getMerchantId());
        entity.setReceiveProfitRatio(reqDto.getReceiveProfitRatio());
        entity.setPayoutProfitRatio(reqDto.getPayoutProfitRatio());
        entity.setEnable(reqDto.getEnable());
        Date now = new Date();
        entity.setCreated(now);
        entity.setUpdated(now);
        merchantProfitConfigMapper.insert(entity);
        return entity.getId();
    }


    /**
     * 更新商户收益配置
     */
    public void update(MerchantProfitConfigReqDto reqDto) {
        // 校验配置是否存在
        MerchantProfitConfigEntity existConfig = merchantProfitConfigMapper.selectById(reqDto.getId());
        if (existConfig == null) {
            throw ExceptionUtil.business(ErrorCodeConstants.MERCHANT_PROFIT_CONFIG_NOT_EXISTS);
        }

        // 手动赋值
        MerchantProfitConfigEntity entity = new MerchantProfitConfigEntity();
        entity.setId(reqDto.getId());
        entity.setReceiveProfitRatio(reqDto.getReceiveProfitRatio());
        entity.setPayoutProfitRatio(reqDto.getPayoutProfitRatio());
        entity.setEnable(reqDto.getEnable());
        entity.setUpdated(new Date());
        merchantProfitConfigMapper.updateById(entity);
    }


    /**
     * 更新商户收益配置状态
     */
    public void updateStatus(EnableDisableUpdateBody body) {
        // 校验配置是否存在
        MerchantProfitConfigEntity existConfig = merchantProfitConfigMapper.selectById(body.getId());
        if (existConfig == null) {
            throw ExceptionUtil.business(ErrorCodeConstants.MERCHANT_PROFIT_CONFIG_NOT_EXISTS);
        }

        // 手动赋值
        MerchantProfitConfigEntity entity = new MerchantProfitConfigEntity();
        entity.setId(body.getId());
        entity.setEnable(body.getEnable());
        entity.setUpdated(new Date());
        merchantProfitConfigMapper.updateById(entity);
    }
}

