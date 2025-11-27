package com.ebusiness.business.merchant.service;

import com.ebusiness.business.merchant.dto.req.MerchantBotWhitelistQueryReqDto;
import com.ebusiness.business.merchant.dto.rsp.MerchantBotWhitelistRspDto;
import com.ebusiness.business.payout.service.MerchantService;
import com.ebusiness.constant.ErrorCodeConstants;
import com.ebusiness.constant.enums.EnableStatusEnums;
import com.ebusiness.event.MerchantCommandRefreshEvent;
import com.ebusiness.mp.mybatis.PageParam;
import com.ebusiness.mp.mybatis.PageResult;
import com.ebusiness.mp.mysql.merchant.entity.MerchantBotWhitelistEntity;
import com.ebusiness.mp.mysql.merchant.entity.MerchantTypeConfigEntity;
import com.ebusiness.mp.mysql.merchant.mapper.MerchantBotWhitelistMapper;
import com.ebusiness.mp.mysql.payout.entity.MerchantEntity;
import com.ebusiness.mvc.exception.ExceptionUtil;
import com.ebusiness.util.BeanUtilsPlus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * @author zard
 * @since 2025/11/24
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MerchantBotsWhitelistService {
    private final MerchantService merchantService;
    private final MerchantTypeConfigService merchantTypeConfigService;
    private final MerchantBotWhitelistMapper merchantBotWhitelistMapper;
    private final ApplicationEventPublisher eventPublisher;

    public PageResult<MerchantBotWhitelistRspDto> listPage(
            PageParam pageParam, MerchantBotWhitelistQueryReqDto queryReq) {

        PageResult<MerchantBotWhitelistEntity> pageResult = merchantBotWhitelistMapper.listPage(pageParam, queryReq);
        return BeanUtilsPlus.toBean(pageResult, MerchantBotWhitelistRspDto.class, this::populateOtherProperties);
    }


    /**
     * 填充其他属性（商户名称、商户类型）
     */
    private void populateOtherProperties(MerchantBotWhitelistRspDto merchantBotWhitelistRspDto) {
        String merchantId = merchantBotWhitelistRspDto.getMerchantId();

        MerchantEntity merchantEntity = merchantService.queryMerchantByMerchantId(merchantId, EnableStatusEnums.ENABLE);
        if (merchantEntity != null) {
            merchantBotWhitelistRspDto.setMerchantName(merchantEntity.getMerchantName());
        }

        @SuppressWarnings("unchecked")
        MerchantTypeConfigEntity merchantTypeConfig =
                merchantTypeConfigService.selectEntityByMerchantId(merchantId, EnableStatusEnums.ENABLE, MerchantTypeConfigEntity::getMerchantType);
        if (merchantTypeConfig != null) {
            merchantBotWhitelistRspDto.setMerchantType(merchantTypeConfig.getMerchantType());
        }
    }

    public MerchantBotWhitelistEntity selectByChatId(String tgUniqueIdentifier) {
        return merchantBotWhitelistMapper.selectByChatId(tgUniqueIdentifier);
    }

    /**
     * Query all whitelist records for a merchant
     * 
     * @param merchantId merchant ID
     * @return list of whitelist entities
     */
    public List<MerchantBotWhitelistEntity> selectListByMerchantId(String merchantId) {
        return merchantBotWhitelistMapper.selectListByMerchantId(merchantId);
    }

    public void create(MerchantBotWhitelistEntity entity) {
        String chatId = entity.getChatId();
        MerchantBotWhitelistEntity historyOrderBotRecord = merchantBotWhitelistMapper.selectByChatId(chatId);
        if (historyOrderBotRecord != null) {
            throw ExceptionUtil.business(ErrorCodeConstants.BASE_RECORD_DUPLICATE, "chatId: " + entity.getChatId());
        }
        String merchantId = entity.getMerchantId();
        MerchantEntity merchantEntity = merchantService.queryMerchantByMerchantId(merchantId, EnableStatusEnums.ENABLE);
        if (merchantEntity == null) {
            throw ExceptionUtil.business(ErrorCodeConstants.ENABLED_MERCHANT_NOT_EXISTS, merchantId);
        }
        Date now = new Date();
        entity.setCreated(now).setUpdated(now);
        merchantBotWhitelistMapper.insert(entity);
    }


    public void update(MerchantBotWhitelistEntity entity) {
        Long id = entity.getId();
        MerchantBotWhitelistEntity historyRecord = merchantBotWhitelistMapper.selectById(id);
        if (historyRecord == null) {
            throw ExceptionUtil.business(ErrorCodeConstants.BASE_RECORD_NOT_EXISTS, "id: " + entity.getId());
        }

        String merchantId = entity.getMerchantId();
        // 场景确认商户被disable 了允许编辑, 但是如果商户不存在抛异常出去。
        MerchantEntity merchantEntity = merchantService.queryMerchantByMerchantId(merchantId, null);
        if (merchantEntity == null) {
            throw ExceptionUtil.business(ErrorCodeConstants.MERCHANT_NOT_EXISTS, merchantId);
        }
        MerchantBotWhitelistEntity updateEntity = new MerchantBotWhitelistEntity();
        updateEntity.setId(id);
        updateEntity.setMerchantId(entity.getMerchantId());
        updateEntity.setRemark(entity.getRemark());
        updateEntity.setEnable(entity.getEnable());
        updateEntity.setUpdated(new Date());
        merchantBotWhitelistMapper.updateById(updateEntity);
        
        // 触发命令刷新功能
        // 确保其不影响主流程
        try {
            Long chatId = Long.parseLong(historyRecord.getChatId());
            eventPublisher.publishEvent(new MerchantCommandRefreshEvent(this, merchantId, chatId));
            log.info("发布商户命令刷新事件 - merchantId: {}, chatId: {}", merchantId, chatId);
        } catch (Exception e) {
            log.error("发布商户命令刷新事件失败，不影响主流程 - merchantId: {}, chatId: {}",
                merchantId, historyRecord.getChatId(), e);
        }
    }
}
