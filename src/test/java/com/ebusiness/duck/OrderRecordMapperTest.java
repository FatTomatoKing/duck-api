package com.ebusiness.duck;

import com.ebusiness.business.payout.dto.req.StatisticPaymentDataReqDto;
import com.ebusiness.business.payout.dto.rsp.StatisticPaymentDataRspDto;
import com.ebusiness.mp.mybatis.PageParam;
import com.ebusiness.mp.mybatis.PageResult;
import com.ebusiness.mp.mysql.payout.entity.OrderRecordEntity;
import com.ebusiness.mp.mysql.payout.mapper.duck.OrderRecordDuckMapper;
import com.ebusiness.util.CdapStopWatch;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import javax.annotation.Resource;

/**
 * @author zard
 * @since 2025/11/18
 */
@Slf4j
@SpringBootTest
@ActiveProfiles("zard")
class OrderRecordMapperTest {

    @Resource
    private OrderRecordDuckMapper orderRecordDuckMapper;

    @Test
    void selectPaymentStatisticDataWithPlatform() {
        log.info("\n========================================");
        log.info("支付统计查询性能测试（带platform分组）");
        log.info("========================================\n");

        // 准备查询参数
        StatisticPaymentDataReqDto statisticPaymentDataReqDto = new StatisticPaymentDataReqDto();
        statisticPaymentDataReqDto.setDatesStart(20250501).setDatesLast(20251115);



        // 使用StopWatch测量耗时
        CdapStopWatch stopWatch = new CdapStopWatch("支付统计查询");
        stopWatch.start("执行SQL查询");

        // 执行查询

        PageResult<StatisticPaymentDataRspDto> statisticPaymentDataRspDtoPageResult =
                orderRecordDuckMapper.selectPaymentStatisticDataWithoutPlatform(new PageParam(), statisticPaymentDataReqDto);

        stopWatch.stop();


        // 输出详细计时信息
        log.info(stopWatch.prettyPrint());

        // 显示示例数据（前5条）
        if (!statisticPaymentDataRspDtoPageResult.getList().isEmpty()) {
            log.info("\n示例数据（前5条）:");
            log.info("-----------------------------------------------------------");
            int limit = Math.min(5, statisticPaymentDataRspDtoPageResult.getList().size());
            for (int i = 0; i < limit; i++) {
                StatisticPaymentDataRspDto dto = statisticPaymentDataRspDtoPageResult.getList().get(i);
                log.info("[{}] 日期:{}, 商户:{}, 平台:{}, 总订单:{}, 成功:{}, 金额:{}",
                        (i+1),
                        dto.getDates(),
                        dto.getPayoutType(),
                        dto.getPlatform(),
                        dto.getTotalOrderCount(),
                        dto.getSuccessOrderCount(),
                        dto.getOrderAmount());
            }
            log.info("-----------------------------------------------------------");
        } else {
            log.warn("查询结果为空");
        }

        log.info("\n========================================");
        log.info("测试完成");
        log.info("========================================\n");
    }
    @Test
    void selectByIdTest(){
        OrderRecordEntity orderRecordEntity = orderRecordDuckMapper.selectByIdCustomize(1L);
        System.out.println(orderRecordEntity);
    }
}