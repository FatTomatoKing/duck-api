package com.ebusiness.duck;

import com.ebusiness.config.datasource.HikariDataSourcePlus;
import com.ebusiness.config.datasource.properties.DynamicDataSourceProviderProperties;
import com.ebusiness.constant.DataSourceEnums;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.util.StopWatch;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * DuckDB数据同步测试
 * 从PAYMENT_MYSQL数据源初始化数据到DuckDB
 *
 * @author suyh
 * @since 2025-11-17
 */
@Slf4j
@SpringBootTest
@ActiveProfiles("zard")
public class DuckDBSyncServiceTest {

    @Resource
    private DynamicDataSourceProviderProperties dynamicDataSourceProviderProperties;

    // DuckDB数据库路径
    private static final String DUCKDB_PATH = "D:\\opt\\cem\\analytics.db";

    /**
     * 一键初始化：创建表 + 全量同步
     */
    @Test
    public void initDuckDB() {
        log.info("\n========================================");
        log.info("DuckDB 初始化和数据同步");
        log.info("========================================\n");

        StopWatch stopWatch = new StopWatch("DuckDB初始化");

        Connection duckConn = null;
        try {
            duckConn = DriverManager.getConnection("jdbc:duckdb:" + DUCKDB_PATH);

            // 1. 创建表结构
            stopWatch.start("创建表结构");
            createTables(duckConn);
            stopWatch.stop();
            log.info("表结构创建完成\n");

            // 2. 获取MySQL配置
            HikariDataSourcePlus paymentDs = getPaymentDataSource();
            log.info("MySQL配置:");
            log.info("  URL: {}", paymentDs.getJdbcUrl());
            log.info("  用户: {}\n", paymentDs.getUsername());

            // 3. 附加MySQL数据源
            stopWatch.start("附加MySQL");
            attachMySQL(duckConn, paymentDs);
            stopWatch.stop();
            log.info("MySQL数据源附加完成\n");

            // 4. 同步订单数据
            stopWatch.start("同步订单数据");
            syncOrderData(duckConn);
            stopWatch.stop();

            // 5. 同步商户数据
            stopWatch.start("同步商户数据");
            syncMerchantData(duckConn);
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
        } finally {
            closeConnection(duckConn);
        }
    }

    /**
     * 增量同步（用于定时任务）
     */
    @Test
    public void incrementalSync() {
        log.info("\n========================================");
        log.info("DuckDB 增量同步");
        log.info("========================================\n");

        StopWatch stopWatch = new StopWatch("增量同步");

        Connection duckConn = null;
        try {
            duckConn = DriverManager.getConnection("jdbc:duckdb:" + DUCKDB_PATH);

            // 获取MySQL配置并附加
            HikariDataSourcePlus paymentDs = getPaymentDataSource();
            stopWatch.start("附加MySQL");
            attachMySQL(duckConn, paymentDs);
            stopWatch.stop();

            // 增量同步订单
            stopWatch.start("增量同步订单");
            String orderSql = "INSERT OR REPLACE INTO order_analytics " +
                    "SELECT " +
                    "    order_no, merchant_id, merchant_order_no, amount, merchant_amount, " +
                    "    fee, status, dates, created, updated, finish_time, platform, " +
                    "    upi, pnum, code, account_no, ifsc, bank_name, utr, " +
                    "    CAST(order_type AS VARCHAR) as order_type " +
                    "FROM mysql_db.order_record " +
                    "WHERE updated > COALESCE(" +
                    "    (SELECT MAX(updated) FROM order_analytics), " +
                    "    CAST('1970-01-01' AS TIMESTAMP)" +
                    ")";

            int orderCount = duckConn.createStatement().executeUpdate(orderSql);
            stopWatch.stop();
            log.info("订单增量同步: {} 条", orderCount);

            // 增量同步商户
            stopWatch.start("增量同步商户");
            String merchantSql = "INSERT OR REPLACE INTO merchant_analytics " +
                    "SELECT merchant_id, merchant_name, balance, is_enabled, created, updated " +
                    "FROM mysql_db.merchant " +
                    "WHERE updated > COALESCE(" +
                    "    (SELECT MAX(updated) FROM merchant_analytics), " +
                    "    CAST('1970-01-01' AS TIMESTAMP)" +
                    ")";

            int merchantCount = duckConn.createStatement().executeUpdate(merchantSql);
            stopWatch.stop();
            log.info("商户增量同步: {} 条", merchantCount);

            log.info("\n" + stopWatch.prettyPrint());

        } catch (SQLException e) {
            log.error("增量同步失败", e);
            throw new RuntimeException("增量同步失败", e);
        } finally {
            closeConnection(duckConn);
        }
    }

    // ========================================
    // 私有方法
    // ========================================

    /**
     * 创建表结构
     */
    private void createTables(Connection conn) throws SQLException {
        // 创建订单表
        String orderTableSql = "CREATE TABLE IF NOT EXISTS order_analytics (" +
                "    order_no VARCHAR PRIMARY KEY," +
                "    merchant_id VARCHAR," +
                "    merchant_order_no VARCHAR," +
                "    amount DECIMAL(15,2)," +
                "    merchant_amount DECIMAL(15,2)," +
                "    fee DECIMAL(15,2)," +
                "    status INTEGER," +
                "    dates INTEGER," +
                "    created TIMESTAMP," +
                "    updated TIMESTAMP," +
                "    finish_time TIMESTAMP," +
                "    platform VARCHAR," +
                "    upi VARCHAR," +
                "    pnum VARCHAR," +
                "    code VARCHAR," +
                "    account_no VARCHAR," +
                "    ifsc VARCHAR," +
                "    bank_name VARCHAR," +
                "    utr VARCHAR," +
                "    order_type VARCHAR" +
                ")";
        conn.createStatement().execute(orderTableSql);

        // 创建索引
        conn.createStatement().execute("CREATE INDEX IF NOT EXISTS idx_dates ON order_analytics(dates)");
        conn.createStatement().execute("CREATE INDEX IF NOT EXISTS idx_merchant_dates ON order_analytics(merchant_id, dates)");
        conn.createStatement().execute("CREATE INDEX IF NOT EXISTS idx_status ON order_analytics(status)");

        // 创建商户表
        String merchantTableSql = "CREATE TABLE IF NOT EXISTS merchant_analytics (" +
                "    merchant_id VARCHAR PRIMARY KEY," +
                "    merchant_name VARCHAR," +
                "    balance DECIMAL(15,2)," +
                "    is_enabled INTEGER," +
                "    created TIMESTAMP," +
                "    updated TIMESTAMP" +
                ")";
        conn.createStatement().execute(merchantTableSql);

        log.info("表结构: order_analytics, merchant_analytics");
    }

    /**
     * 附加MySQL数据源
     */
    private void attachMySQL(Connection conn, HikariDataSourcePlus paymentDs) throws SQLException {
        // 安装MySQL扩展
        conn.createStatement().execute("INSTALL mysql");
        conn.createStatement().execute("LOAD mysql");

        // 提取连接信息
        String[] hostPort = extractHostAndPort(paymentDs.getJdbcUrl());
        String mysqlHost = hostPort[0];
        String mysqlPort = hostPort[1];
        String mysqlDatabase = extractDatabase(paymentDs.getJdbcUrl());

        // 附加MySQL - host和port需要分开传递
        String attachSql = String.format(
                "ATTACH 'host=%s port=%s database=%s user=%s password=%s' AS mysql_db (TYPE MYSQL, READ_ONLY)",
                mysqlHost,
                mysqlPort,
                mysqlDatabase,
                paymentDs.getUsername(),
                paymentDs.getPassword()
        );

        log.info("附加MySQL: {}:{}/{}", mysqlHost, mysqlPort, mysqlDatabase);
        conn.createStatement().execute(attachSql);
    }

    /**
     * 同步订单数据
     */
    private void syncOrderData(Connection conn) throws SQLException {
        String sql = "CREATE OR REPLACE TABLE order_analytics AS " +
                "SELECT " +
                "    order_no, merchant_id, merchant_order_no, amount, merchant_amount, " +
                "    fee, status, dates, created, updated, finish_time, platform, " +
                "    upi, pnum, code, account_no, ifsc, bank_name, utr, " +
                "    CAST(order_type AS VARCHAR) as order_type " +
                "FROM mysql_db.order_record";

        conn.createStatement().execute(sql);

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

        // 查询同步数量
        ResultSet rs = conn.createStatement().executeQuery("SELECT COUNT(*) as cnt FROM merchant_analytics");
        if (rs.next()) {
            log.info("商户数据同步完成: {} 条", rs.getLong("cnt"));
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
    private HikariDataSourcePlus getPaymentDataSource() {
        HikariDataSourcePlus paymentDs = dynamicDataSourceProviderProperties
                .getHikari()
                .get(DataSourceEnums.PAYMENT_MYSQL);

        if (paymentDs == null) {
            throw new RuntimeException("未找到PAYMENT_MYSQL数据源配置");
        }

        return paymentDs;
    }

    /**
     * 从JDBC URL提取host和port
     * @return [0]=host, [1]=port
     */
    private String[] extractHostAndPort(String jdbcUrl) {
        // jdbc:mysql://192.168.8.38:3306/perf_payout_cem?...
        String cleaned = jdbcUrl.replace("jdbc:mysql://", "");
        String[] parts = cleaned.split("/");
        String hostPort = parts[0]; // 192.168.8.38:3306
        
        // 分离host和port
        String[] hostPortArray = hostPort.split(":");
        if (hostPortArray.length == 2) {
            return new String[]{hostPortArray[0], hostPortArray[1]};
        } else {
            // 没有指定端口，使用默认3306
            return new String[]{hostPortArray[0], "3306"};
        }
    }

    /**
     * 从JDBC URL提取数据库名
     */
    private String extractDatabase(String jdbcUrl) {
        // jdbc:mysql://192.168.8.38:3306/perf_payout_cem?...
        String cleaned = jdbcUrl.replace("jdbc:mysql://", "");
        String[] parts = cleaned.split("/");
        if (parts.length > 1) {
            String dbPart = parts[1];
            return dbPart.split("\\?")[0]; // perf_payout_cem
        }
        return "payment";
    }

    /**
     * 关闭连接
     */
    private void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                log.warn("关闭连接失败", e);
            }
        }
    }

    /**
     * 测试：支付统计查询性能对比
     */
    @Test
    public void testPaymentStatisticsQuery() {
        log.info("\n========================================");
        log.info("支付统计查询性能对比");
        log.info("========================================\n");

        Integer datesStart = 20250501;
        Integer datesLast = 20251115;

        // MySQL查询
//        StopWatch mysqlWatch = new StopWatch("MySQL查询");
//        mysqlWatch.start();
//        List<PaymentStats> mysqlResults = queryPaymentStatsMySQL(datesStart, datesLast);
//        mysqlWatch.stop();
//
//        log.info("MySQL查询完成:");
//        log.info("  结果数: {}", mysqlResults.size());
//        log.info("  耗时: {}ms\n", mysqlWatch.getTotalTimeMillis());

        // DuckDB查询
        StopWatch duckWatch = new StopWatch("DuckDB查询");
        duckWatch.start();
        List<PaymentStats> duckResults = queryPaymentStatsDuckDB(datesStart, datesLast);
        duckWatch.stop();

        log.info("DuckDB查询完成:");
        log.info("  结果数: {}", duckResults.size());
        log.info("  耗时: {}ms\n", duckWatch.getTotalTimeMillis());

        // 性能对比
//        long mysqlTime = mysqlWatch.getTotalTimeMillis();
//        long duckTime = duckWatch.getTotalTimeMillis();
//        double speedup = mysqlTime > 0 ? (double) mysqlTime / duckTime : 0;
//
//        log.info("========================================");
//        log.info("性能对比结果");
//        log.info("========================================");
//        log.info("MySQL  耗时: {}ms", mysqlTime);
//        log.info("DuckDB 耗时: {}ms", duckTime);
//        log.info("性能提升: {:.2f}倍", speedup);
//        log.info("时间节省: {}ms ({:.1f}%)",
//                (mysqlTime - duckTime),
//                mysqlTime > 0 ? ((mysqlTime - duckTime) * 100.0 / mysqlTime) : 0);
//        log.info("========================================\n");
//
//        // 显示示例数据
//        if (!duckResults.isEmpty()) {
//            log.info("示例数据（前5条）:");
//            for (int i = 0; i < Math.min(5, duckResults.size()); i++) {
//                PaymentStats stats = duckResults.get(i);
//                log.info("  [{}] 日期:{}, 商户:{}, 总订单:{}, 成功:{}, 金额:{}",
//                        (i+1), stats.getDates(), stats.getPayoutType(),
//                        stats.getTotalOrderCount(), stats.getSuccessOrderCount(),
//                        stats.getOrderAmount());
//            }
//        }
    }

    /**
     * MySQL支付统计查询
     */
    private List<PaymentStats> queryPaymentStatsMySQL(Integer datesStart, Integer datesLast) {
        HikariDataSourcePlus paymentDs = getPaymentDataSource();
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = paymentDs.getConnection();

            String sql = "SELECT " +
                    "    ord.dates, " +
                    "    mt.merchant_name AS payoutType, " +
                    "    SUM(IF(ord.status = 1, 1, 0)) AS pendingSchedulingCount, " +
                    "    SUM(IF(ord.status = 2, 1, 0)) AS processingCount, " +
                    "    SUM(IF(ord.status IN (1, 2, 7, 3, 11, 4), 1, 0)) AS totalOrderCount, " +
                    "    SUM(IF(ord.status = 7, 1, 0)) AS unknownErrorCount, " +
                    "    SUM(IF(ord.status = 3, 1, 0)) AS failCount, " +
                    "    SUM(IF(ord.status = 11, 1, 0)) AS multipleSchedulingFailCount, " +
                    "    SUM(IF(ord.status = 4, 1, 0)) AS successOrderCount, " +
                    "    SUM(IF(ord.status != 0, amount, 0)) AS orderAmount, " +
                    "    SUM(IF(ord.status = 4, merchant_amount, 0)) AS merchantAmount, " +
                    "    SUM(ord.fee) AS fee, " +
                    "    SUM(TIMESTAMPDIFF(SECOND, ord.created, ord.finish_time)) AS paymentTimeSecond " +
                    "FROM order_record ord " +
                    "LEFT JOIN merchant mt ON ord.merchant_id = mt.merchant_id " +
                    "WHERE ord.dates >= ? AND ord.dates <= ? " +
                    "GROUP BY ord.dates, mt.merchant_name " +
                    "ORDER BY ord.dates DESC";

            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, datesStart);
            stmt.setInt(2, datesLast);

            rs = stmt.executeQuery();

            List<PaymentStats> results = new ArrayList<>();
            while (rs.next()) {
                results.add(mapPaymentStats(rs));
            }
            return results;

        } catch (SQLException e) {
            log.error("MySQL查询失败", e);
            throw new RuntimeException("MySQL查询失败", e);
        } finally {
            closeResources(rs, stmt, conn);
        }
    }

    /**
     * DuckDB支付统计查询
     */
    private List<PaymentStats> queryPaymentStatsDuckDB(Integer datesStart, Integer datesLast) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DriverManager.getConnection("jdbc:duckdb:" + DUCKDB_PATH);

            String sql = "SELECT " +
                    "    ord.dates, " +
                    "    mt.merchant_name AS payoutType, " +
                    "    SUM(CASE WHEN ord.status = 1 THEN 1 ELSE 0 END) AS pendingSchedulingCount, " +
                    "    SUM(CASE WHEN ord.status = 2 THEN 1 ELSE 0 END) AS processingCount, " +
                    "    SUM(CASE WHEN ord.status IN (1, 2, 7, 3, 11, 4) THEN 1 ELSE 0 END) AS totalOrderCount, " +
                    "    SUM(CASE WHEN ord.status = 7 THEN 1 ELSE 0 END) AS unknownErrorCount, " +
                    "    SUM(CASE WHEN ord.status = 3 THEN 1 ELSE 0 END) AS failCount, " +
                    "    SUM(CASE WHEN ord.status = 11 THEN 1 ELSE 0 END) AS multipleSchedulingFailCount, " +
                    "    SUM(CASE WHEN ord.status = 4 THEN 1 ELSE 0 END) AS successOrderCount, " +
                    "    SUM(CASE WHEN ord.status != 0 THEN ord.amount ELSE 0 END) AS orderAmount, " +
                    "    SUM(CASE WHEN ord.status = 4 THEN ord.merchant_amount ELSE 0 END) AS merchantAmount, " +
                    "    SUM(ord.fee) AS fee, " +
                    "    SUM(EXTRACT(EPOCH FROM (ord.finish_time - ord.created))) AS paymentTimeSecond " +
                    "FROM order_analytics ord " +
                    "LEFT JOIN merchant_analytics mt ON ord.merchant_id = mt.merchant_id " +
                    "WHERE ord.dates >= ? AND ord.dates <= ? " +
                    "GROUP BY ord.dates, mt.merchant_name " +
                    "ORDER BY ord.dates DESC";

            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, datesStart);
            stmt.setInt(2, datesLast);

            rs = stmt.executeQuery();

            List<PaymentStats> results = new ArrayList<>();
            while (rs.next()) {
                results.add(mapPaymentStats(rs));
            }
            return results;

        } catch (SQLException e) {
            log.error("DuckDB查询失败", e);
            throw new RuntimeException("DuckDB查询失败", e);
        } finally {
            closeResources(rs, stmt, conn);
        }
    }

    /**
     * 映射结果集到PaymentStats
     */
    private PaymentStats mapPaymentStats(ResultSet rs) throws SQLException {
        PaymentStats stats = new PaymentStats();
        stats.setDates(rs.getInt("dates"));
        stats.setPayoutType(rs.getString("payoutType"));
        stats.setPendingSchedulingCount(rs.getLong("pendingSchedulingCount"));
        stats.setProcessingCount(rs.getLong("processingCount"));
        stats.setTotalOrderCount(rs.getLong("totalOrderCount"));
        stats.setUnknownErrorCount(rs.getLong("unknownErrorCount"));
        stats.setFailCount(rs.getLong("failCount"));
        stats.setMultipleSchedulingFailCount(rs.getLong("multipleSchedulingFailCount"));
        stats.setSuccessOrderCount(rs.getLong("successOrderCount"));
        stats.setOrderAmount(rs.getBigDecimal("orderAmount"));
        stats.setMerchantAmount(rs.getBigDecimal("merchantAmount"));
        stats.setFee(rs.getBigDecimal("fee"));
        stats.setPaymentTimeSecond(rs.getLong("paymentTimeSecond"));
        return stats;
    }

    /**
     * 关闭资源
     */
    private void closeResources(ResultSet rs, Statement stmt, Connection conn) {
        if (rs != null) {
            try { rs.close(); } catch (SQLException e) { /* ignore */ }
        }
        if (stmt != null) {
            try { stmt.close(); } catch (SQLException e) { /* ignore */ }
        }
        if (conn != null) {
            try { conn.close(); } catch (SQLException e) { /* ignore */ }
        }
    }

    /**
     * 数据模型（用于验证）
     */
    @Data
    static class PaymentStatistics {
        private Integer dates;
        private String payoutType;
        private Long orderCount;
        private BigDecimal totalAmount;
    }

    /**
     * 支付统计数据模型
     */
    @Data
    static class PaymentStats {
        private Integer dates;
        private String payoutType;
        private Long pendingSchedulingCount;
        private Long processingCount;
        private Long totalOrderCount;
        private Long unknownErrorCount;
        private Long failCount;
        private Long multipleSchedulingFailCount;
        private Long successOrderCount;
        private BigDecimal orderAmount;
        private BigDecimal merchantAmount;
        private BigDecimal fee;
        private Long paymentTimeSecond;
    }
}
