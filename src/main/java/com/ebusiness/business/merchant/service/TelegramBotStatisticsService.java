package com.ebusiness.business.merchant.service;

import com.ebusiness.business.payout.service.OrderRecordService;
import com.ebusiness.mp.mysql.payout.entity.OrderRecordEntity;
import com.ebusiness.system.service.SysDictService;
import com.ebusiness.tgbot.dto.PayoutOrderDetailDto;
import com.ebusiness.tgbot.dto.PayoutStatisticsDto;
import com.ebusiness.tgbot.dto.TelegramBotStatisticsDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Telegram bot statistics service
 * 
 * @author zard
 * @since 2025/11/25
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TelegramBotStatisticsService {
    private final OrderRecordService orderRecordService;
    private final SysDictService sysDictService;

    /**
     * 查询代收订单统计信息 (today, last 30min, last 1hour)
     * 
     * @param merchantId merchant ID
     * @return statistics data
     */
    public TelegramBotStatisticsDto getReceiveStatistics(String merchantId) {
        TelegramBotStatisticsDto dto = new TelegramBotStatisticsDto();
        
        // TODO zard: Query today's receive order statistics
        // Query conditions:
        // - merchant_id = merchantId
        // - dates = today (format: yyyyMMdd)
        // - Calculate: total orders, success orders (status=2), success rate, success amount
        // - Average callback = AVG(finish_time - create_time) in seconds
        
        // TODO zard: Query last 30 minutes receive order statistics
        // Query conditions:
        // - merchant_id = merchantId
        // - created >= NOW() - 30 minutes
        // - Same calculation as above
        
        // TODO zard: Query last 1 hour receive order statistics
        // Query conditions:
        // - merchant_id = merchantId
        // - created >= NOW() - 1 hour
        // - Same calculation as above
        
        log.debug("Get receive statistics for merchantId: {}", merchantId);
        return dto;
    }
    
    /**
     * 查询代付统计信息 (today, last 30min, last 1hour)
     * 
     * @param merchantId merchant ID
     * @return statistics data
     */
    public TelegramBotStatisticsDto getPayoutStatistics(String merchantId) {
        TelegramBotStatisticsDto dto = new TelegramBotStatisticsDto();
        
        // 查询当天的代付数据
        PayoutStatisticsDto todayStats = orderRecordService.dailyPayoutStatistics(merchantId);
        if (todayStats != null) {
            dto.setTodayTotalOrders(todayStats.getTotalNumber());
            dto.setTodaySuccessOrders(todayStats.getSuccessNumber());
            dto.setTodaySuccessRate(todayStats.getSuccessRate());
            dto.setTodaySuccessAmount(todayStats.getSuccessAmount());
        }

        // 查询最近三十分钟的代付统计数据
        PayoutStatisticsDto last30MinStats = orderRecordService.last30MinutesPayoutStatistics(merchantId);
        if (last30MinStats != null) {
            dto.setLast30MinTotalOrders(last30MinStats.getTotalNumber());
            dto.setLast30MinSuccessOrders(last30MinStats.getSuccessNumber());
            dto.setLast30MinSuccessRate(last30MinStats.getSuccessRate());
            dto.setLast30MinSuccessAmount(last30MinStats.getSuccessAmount());
        }
        
        // 查询最近一小时的代付统计数据
        PayoutStatisticsDto lastHourStats = orderRecordService.lastHourPayoutStatistics(merchantId);
        if (lastHourStats != null) {
            dto.setLast1HourTotalOrders(lastHourStats.getTotalNumber());
            dto.setLast1HourSuccessOrders(lastHourStats.getSuccessNumber());
            dto.setLast1HourSuccessRate(lastHourStats.getSuccessRate());
            dto.setLast1HourSuccessAmount(lastHourStats.getSuccessAmount());
        }
        
        log.debug("Get payout statistics for merchantId: {}", merchantId);
        return dto;
    }
    
    /**
     * 查询代付订单详情通过输入订单号或者商户订单号或者平台订单号或者utr
     * Query payout order by merchant order no / platform order no / UTR
     * @param merchantId merchant ID
     * @param queryParam search parameter (merchant order no / platform order no / UTR)
     * @return order detail or null if not found
     */
    public List<PayoutOrderDetailDto> queryPayoutOrder(String merchantId, String queryParam) {
        log.debug("Query payout order for merchantId: {}, queryParam: {}", merchantId, queryParam);
        
        // 查询代付详情通过查询参数
        List<OrderRecordEntity> orderRecordEntities = orderRecordService.selectEntityByKeyword(merchantId, queryParam);

        if (CollectionUtils.isEmpty(orderRecordEntities)) {
            log.info("Payout order not found, merchantId: {}, queryParam: {}", merchantId, queryParam);
            return null;
        }

        List<PayoutOrderDetailDto> resultList = new ArrayList<>();
        for (OrderRecordEntity entity : orderRecordEntities) {
            // 封装个dto 出来
            PayoutOrderDetailDto dto = new PayoutOrderDetailDto();
            dto.setOrderNo(entity.getOrderNo());
            dto.setMerchantOrderNo(entity.getMerchantOrderNo());
            dto.setCreated(formatDateTime(entity.getCreated()));
            dto.setFinishTime(formatDateTime(entity.getFinishTime()));
            dto.setMerchantId(entity.getMerchantId());
            if (entity.getStatus() != null) {
                String label = sysDictService.queryDictLabelByDictValue("OrderStatusEnums", entity.getStatus().name());
                dto.setStatus(label);
            }

            dto.setUid(entity.getUid());
            dto.setAmount(entity.getAmount());
            dto.setUtr(entity.getUtr());
            dto.setUpi(entity.getUpi());
            resultList.add(dto);
            log.info("Payout order found, orderNo: {}, merchantOrderNo: {}", entity.getOrderNo(), entity.getMerchantOrderNo());
        }

        return resultList;
    }
    
    /**
     * Format Date to String (yyyy-MM-dd HH:mm:ss)
     */
    private String formatDateTime(Date date) {
        if (date == null) {
            return null;
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return sdf.format(date);
    }
}

