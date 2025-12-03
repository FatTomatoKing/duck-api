package com.ebusiness.business.merchant.controller.duck;

import com.ebusiness.config.datasource.HikariDataSourcePlus;
import com.ebusiness.config.datasource.properties.DynamicDataSourceProviderProperties;
import com.ebusiness.constant.DataSourceEnums;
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
@RequestMapping("/duck/")
@RequiredArgsConstructor
@Validated
@Slf4j
public class DuckDBSyncController {

    @Resource
    private DynamicDataSourceProviderProperties dynamicDataSourceProviderProperties;

    @RequestMapping(value = "/refresh", method = RequestMethod.GET)
    @Permit(required = false)
    public void refreshData() {
        CdapStopWatch stopWatch = new CdapStopWatch("DuckDB初始化");
        try {
            Connection duckConn = getDuckHikariData().getConnection();


            // 4. 同步订单数据
            stopWatch.start("同步订单数据");
            syncOrderData(duckConn);
            stopWatch.stop();

            // 5. 同步商户数据
            stopWatch.start("同步商户数据");
            syncMerchantData(duckConn);
            stopWatch.stop();

            // 6.同步数据
            stopWatch.start("同步App Event log 数据");
            syncAppEventLog(duckConn);
            stopWatch.stop();
            // 6. 验证数据
            stopWatch.start("验证数据");
            validateData(duckConn);
            stopWatch.stop();

            log.info("\n========================================");
            log.info("DuckDB 初始化完成！");
            log.info("========================================");
            log.info("\n" + stopWatch.prettyPrint());

        } catch (SQLException e) {
            log.error("DuckDB初始化失败", e);
            throw new RuntimeException("初始化失败", e);
        }
    }

    /**
     * 同步订单数据
     */
    private void syncOrderData(Connection conn) throws SQLException {
        // 先创建带主键的表结构
        String createTableSql = "CREATE OR REPLACE TABLE order_analytics AS " +
                "SELECT " +
                "    id, order_no, merchant_id, merchant_order_no, amount, merchant_amount, " +
                "    fee, status, dates, created, updated, finish_time, platform, " +
                "    upi, pnum, code, account_no, ifsc, bank_name, utr, " +
                "    CAST(order_type AS VARCHAR) as order_type " +
                "FROM mysql_db.order_record";

        conn.createStatement().execute(createTableSql);
        conn.createStatement().execute("ALTER TABLE order_analytics ADD PRIMARY KEY (id)");
        // 创建索引
        conn.createStatement().execute("CREATE INDEX IF NOT EXISTS idx_dates ON order_analytics(dates)");
        conn.createStatement().execute("CREATE INDEX IF NOT EXISTS idx_merchant_dates ON order_analytics(merchant_id, dates)");
        conn.createStatement().execute("CREATE INDEX IF NOT EXISTS idx_status ON order_analytics(status)");

        // 查询同步数量
        ResultSet rs = conn.createStatement().executeQuery("SELECT COUNT(*) as cnt FROM order_analytics");
        if (rs.next()) {
            log.info("订单数据同步完成: {} 条", rs.getLong("cnt"));
        }
        rs.close();
    }

    /**
     * 同步商户数据
     */
    private void syncMerchantData(Connection conn) throws SQLException {
        String sql = "CREATE OR REPLACE TABLE merchant_analytics AS " +
                "SELECT merchant_id, merchant_name, balance, is_enabled, created, updated " +
                "FROM mysql_db.merchant";

        conn.createStatement().execute(sql);

        // 商户表通常数据量不大，暂不创建额外索引（主键会自动创建）

        // 查询同步数量
        ResultSet rs = conn.createStatement().executeQuery("SELECT COUNT(*) as cnt FROM merchant_analytics");
        if (rs.next()) {
            log.info("商户数据同步完成: {} 条", rs.getLong("cnt"));
        }
        rs.close();
    }

    private void syncAppEventLog(Connection conn) throws SQLException {
        String sql = "CREATE OR REPLACE TABLE app_event_log_analytics AS " +
                "SELECT id, pnum, gaid, code, event_key, event_value, dates, created, ts, order_no " +
                "FROM mysql_db.app_event_log";

        conn.createStatement().execute(sql);

        // 重新创建索引
        conn.createStatement().execute("CREATE INDEX IF NOT EXISTS idx_app_event_dates ON app_event_log_analytics(dates)");
        conn.createStatement().execute("CREATE INDEX IF NOT EXISTS idx_app_event_pnum ON app_event_log_analytics(pnum)");
        conn.createStatement().execute("CREATE INDEX IF NOT EXISTS idx_app_event_key ON app_event_log_analytics(event_key)");
        conn.createStatement().execute("CREATE INDEX IF NOT EXISTS idx_app_event_order_no ON app_event_log_analytics(order_no)");

        // 查询同步数量
        ResultSet rs = conn.createStatement().executeQuery("SELECT COUNT(*) as cnt FROM app_event_log_analytics");
        if (rs.next()) {
            log.info("应用事件日志: {} 条", rs.getLong("cnt"));
        }
        rs.close();
    }

    /**
     * 验证数据
     */
    private void validateData(Connection conn) throws SQLException {
        log.info("\n数据验证:");

        // 验证订单表
        String orderSql = "SELECT " +
                "    COUNT(*) as total_count, " +
                "    COUNT(DISTINCT merchant_id) as merchant_count, " +
                "    MIN(dates) as min_date, " +
                "    MAX(dates) as max_date, " +
                "    SUM(amount) as total_amount " +
                "FROM order_analytics";

        ResultSet rsOrder = conn.createStatement().executeQuery(orderSql);
        if (rsOrder.next()) {
            log.info("  订单表:");
            log.info("    总记录数: {}", rsOrder.getLong("total_count"));
            log.info("    商户数: {}", rsOrder.getInt("merchant_count"));
            log.info("    日期范围: {} - {}", rsOrder.getInt("min_date"), rsOrder.getInt("max_date"));
            log.info("    总金额: {}", rsOrder.getBigDecimal("total_amount"));
        }
        rsOrder.close();

        // 验证商户表
        ResultSet rsMerchant = conn.createStatement().executeQuery(
                "SELECT COUNT(*) as cnt, SUM(balance) as total_balance FROM merchant_analytics"
        );
        if (rsMerchant.next()) {
            log.info("  商户表:");
            log.info("    总记录数: {}", rsMerchant.getLong("cnt"));
            log.info("    总余额: {}", rsMerchant.getBigDecimal("total_balance"));
        }
        rsMerchant.close();

        // 查询示例数据
        log.info("\n  示例统计数据（最近10天）:");
        String sampleSql = "SELECT " +
                "    o.dates, " +
                "    m.merchant_name, " +
                "    COUNT(*) as order_count, " +
                "    SUM(o.amount) as total_amount " +
                "FROM order_analytics o " +
                "LEFT JOIN merchant_analytics m ON o.merchant_id = m.merchant_id " +
                "GROUP BY o.dates, m.merchant_name " +
                "ORDER BY o.dates DESC " +
                "LIMIT 5";

        ResultSet rsSample = conn.createStatement().executeQuery(sampleSql);
        while (rsSample.next()) {
            log.info("    日期: {}, 商户: {}, 订单数: {}, 金额: {}",
                    rsSample.getInt("dates"),
                    rsSample.getString("merchant_name"),
                    rsSample.getLong("order_count"),
                    rsSample.getBigDecimal("total_amount"));
        }
        rsSample.close();
    }


    /**
     * 获取PAYMENT_MYSQL数据源
     */
    private HikariDataSourcePlus getDuckHikariData() {
        HikariDataSourcePlus paymentDs = dynamicDataSourceProviderProperties
                .getHikari()
                .get(DataSourceEnums.STATISTICAL_ANALYSIS_DUCK);

        if (paymentDs == null) {
            throw new RuntimeException("未找到duck数据源配置");
        }

        return paymentDs;
    }


}
