package com.ebusiness.business.merchant.service;

import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.ebusiness.business.common.dto.EnableDisableUpdateBody;
import com.ebusiness.business.merchant.dto.req.MerchantTypeConfigQueryReqDto;
import com.ebusiness.business.merchant.dto.req.MerchantTypeConfigReqDto;
import com.ebusiness.business.merchant.dto.rsp.MerchantTypeConfigRspDto;
import com.ebusiness.business.payout.dto.rsp.DropDownMerchantRspDto;
import com.ebusiness.business.payout.service.MerchantService;
import com.ebusiness.constant.ErrorCodeConstants;
import com.ebusiness.constant.enums.EnableStatusEnums;
import com.ebusiness.event.MerchantCommandRefreshEvent;
import com.ebusiness.mp.mybatis.PageParam;
import com.ebusiness.mp.mybatis.PageResult;
import com.ebusiness.mp.mysql.merchant.entity.MerchantTypeConfigEntity;
import com.ebusiness.mp.mysql.merchant.mapper.MerchantTypeConfigMapper;
import com.ebusiness.mp.mysql.payout.entity.MerchantEntity;
import com.ebusiness.mvc.exception.ExceptionUtil;
import com.ebusiness.util.BeanUtilsPlus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Date;
import java.util.List;

/**
 * 商户类型配置服务
 *
 * @author zard
 * @since 2025/11/21
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MerchantTypeConfigService {

    private final MerchantTypeConfigMapper merchantTypeConfigMapper;
    private final MerchantService merchantService;
    private final ApplicationEventPublisher eventPublisher;

    /**
     * 分页查询商户类型配置
     */
    public PageResult<MerchantTypeConfigRspDto> listPage(
            PageParam pageParam, MerchantTypeConfigQueryReqDto queryDto) {
        PageResult<MerchantTypeConfigEntity> pageResult =
                merchantTypeConfigMapper.listPage(pageParam, queryDto);

        return BeanUtilsPlus.toBean(pageResult, MerchantTypeConfigRspDto.class, this::populateOtherProperties);
    }

    /**
     * 填充其他属性（商户名称）
     */
    private void populateOtherProperties(MerchantTypeConfigRspDto merchantTypeConfigRspDto) {
        String merchantId = merchantTypeConfigRspDto.getMerchantId();
        MerchantEntity merchantEntity = merchantService.queryMerchantByMerchantId(merchantId, EnableStatusEnums.ENABLE);
        if (merchantEntity != null) {
            merchantTypeConfigRspDto.setMerchantName(merchantEntity.getMerchantName());
        }
    }


    /**
     * 创建商户类型配置
     */
    public Long create(MerchantTypeConfigReqDto reqDto) {
        // 校验商户是否存在
        MerchantEntity merchant = merchantService.queryMerchantByMerchantId(reqDto.getMerchantId(), EnableStatusEnums.ENABLE);
        if (merchant == null) {
            throw ExceptionUtil.business(ErrorCodeConstants.ENABLED_MERCHANT_NOT_EXISTS, reqDto.getMerchantId());
        }

        // 校验配置是否已存在
        MerchantTypeConfigEntity historyMerchantType =
                merchantTypeConfigMapper.selectEntityByMerchantId(reqDto.getMerchantId());
        if (historyMerchantType != null) {
            throw ExceptionUtil.business(ErrorCodeConstants.MERCHANT_TYPE_CONFIG_ALREADY_EXISTS, reqDto.getMerchantId());
        }

        // 手动赋值
        MerchantTypeConfigEntity entity = new MerchantTypeConfigEntity();
        entity.setMerchantId(reqDto.getMerchantId());
        entity.setMerchantType(reqDto.getMerchantType());
        entity.setEnable(reqDto.getEnable());
        entity.setRemark(reqDto.getRemark());
        Date now = new Date();
        entity.setCreated(now);
        entity.setUpdated(now);
        merchantTypeConfigMapper.insert(entity);
        return entity.getId();
    }


    /**
     * 更新商户类型配置
     */
    public void update(MerchantTypeConfigReqDto reqDto) {
        // 校验配置是否存在
        MerchantTypeConfigEntity existConfig = merchantTypeConfigMapper.selectById(reqDto.getId());
        if (existConfig == null) {
            throw ExceptionUtil.business(ErrorCodeConstants.MERCHANT_TYPE_CONFIG_NOT_EXISTS);
        }

        // 手动赋值
        MerchantTypeConfigEntity entity = new MerchantTypeConfigEntity();
        entity.setId(reqDto.getId());
        entity.setMerchantType(reqDto.getMerchantType());
        entity.setEnable(reqDto.getEnable());
        entity.setRemark(reqDto.getRemark());
        entity.setUpdated(new Date());
        merchantTypeConfigMapper.updateById(entity);
        
        // Publish event to refresh commands for all chats of this merchant
        // Ensure exception during command refresh does not affect main process
        try {
            eventPublisher.publishEvent(new MerchantCommandRefreshEvent(this, existConfig.getMerchantId()));
            log.info("发布商户命令刷新事件（update） - merchantId: {}", existConfig.getMerchantId());
        } catch (Exception e) {
            log.error("发布商户命令刷新事件失败，不影响主流程（update） - merchantId: {}", 
                existConfig.getMerchantId(), e);
        }
    }


    /**
     * 更新商户类型配置状态
     */
    public void updateStatus(EnableDisableUpdateBody body) {
        // 校验配置是否存在
        MerchantTypeConfigEntity existConfig = merchantTypeConfigMapper.selectById(body.getId());
        if (existConfig == null) {
            throw ExceptionUtil.business(ErrorCodeConstants.MERCHANT_TYPE_CONFIG_NOT_EXISTS);
        }

        // 手动赋值
        MerchantTypeConfigEntity entity = new MerchantTypeConfigEntity();
        entity.setId(body.getId());
        entity.setEnable(body.getEnable());
        entity.setUpdated(new Date());
        merchantTypeConfigMapper.updateById(entity);
        
        // Publish event to refresh commands for all chats of this merchant
        // Ensure exception during command refresh does not affect main process
        try {
            eventPublisher.publishEvent(new MerchantCommandRefreshEvent(this, existConfig.getMerchantId()));
            log.info("发布商户命令刷新事件（updateStatus） - merchantId: {}", existConfig.getMerchantId());
        } catch (Exception e) {
            log.error("发布商户命令刷新事件失败，不影响主流程（updateStatus） - merchantId: {}", 
                existConfig.getMerchantId(), e);
        }
    }

    public void populateType(List<DropDownMerchantRspDto> dtoList) {
        if (dtoList == null || dtoList.isEmpty()) {
            return;
        }

        List<MerchantTypeConfigEntity> entities = merchantTypeConfigMapper.selectEntities(
                MerchantTypeConfigEntity::getMerchantId, MerchantTypeConfigEntity::getMerchantType);
        if (entities == null || entities.isEmpty()) {
            return;
        }

        for (DropDownMerchantRspDto dto : dtoList) {
            for (MerchantTypeConfigEntity entity : entities) {
                if (dto.getMerchantId().equals(entity.getMerchantId())) {
                    dto.setMerchantType(entity.getMerchantType());
                    break;
                }
            }
        }
    }


    public MerchantTypeConfigEntity selectEntityByMerchantId(
            String merchantId,
            EnableStatusEnums status,
            SFunction<MerchantTypeConfigEntity, ?>... columns) {
        return merchantTypeConfigMapper.selectByMerchantId(merchantId, status, columns);
    }

    public List<MerchantTypeConfigEntity> selectEntitiesByMerchantIds(
            Collection<String> merchantIds,
            EnableStatusEnums status,
            SFunction<MerchantTypeConfigEntity, ?>... columns) {
        return merchantTypeConfigMapper.selectEntitiesByMerchantIds(merchantIds, status, columns);
    }
}

