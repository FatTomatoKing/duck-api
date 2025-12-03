package com.ebusiness.business.merchant.controller.duck;

import com.ebusiness.business.payout.dto.req.StatisticPaymentDataReqDto;
import com.ebusiness.business.payout.dto.rsp.StatisticPaymentDataRspDto;
import com.ebusiness.config.datasource.HikariDataSourcePlus;
import com.ebusiness.config.datasource.properties.DynamicDataSourceProviderProperties;
import com.ebusiness.constant.DataSourceEnums;
import com.ebusiness.mp.mybatis.PageParam;
import com.ebusiness.mp.mybatis.PageResult;
import com.ebusiness.mp.mysql.payout.mapper.OrderRecordMapper;
import com.ebusiness.mp.mysql.payout.mapper.duck.OrderRecordDuckMapper;
import com.ebusiness.mvc.authentication.annotation.Permit;
import com.ebusiness.util.CdapStopWatch;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * @author zard
 * @since 2025/12/2
 */
@RestController
@RequestMapping("/duck/db")
@RequiredArgsConstructor
@Validated
@Slf4j
public class DuckDBStaticsController {

    private final OrderRecordDuckMapper orderRecordDuckMapper;
    private final OrderRecordMapper orderRecordMapper;

    @RequestMapping(value = "/statics/duck", method = RequestMethod.GET)
    @Permit(required = false)
    public PageResult<StatisticPaymentDataRspDto> staticsByDuck() {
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
        return statisticPaymentDataRspDtoPageResult;
    }


    @RequestMapping(value = "/statics/mysql", method = RequestMethod.GET)
    @Permit(required = false)
    public PageResult<StatisticPaymentDataRspDto> staticsByMysql() {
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
                orderRecordMapper.selectPaymentStatisticData(new PageParam(), statisticPaymentDataReqDto);
        stopWatch.stop();
        // 输出详细计时信息
        log.info(stopWatch.prettyPrint());
        return statisticPaymentDataRspDtoPageResult;
    }

}
