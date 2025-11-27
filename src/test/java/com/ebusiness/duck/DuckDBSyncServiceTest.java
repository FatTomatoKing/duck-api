package com.ebusiness.duck;

import com.ebusiness.config.datasource.HikariDataSourcePlus;
import com.ebusiness.config.datasource.properties.DynamicDataSourceProviderProperties;
import com.ebusiness.constant.DataSourceEnums;
import com.ebusiness.util.CdapStopWatch;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import javax.annotation.Resource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;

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


    /**
     * 一键初始化：创建表 + 全量同步
     */
    @Test
    public void initDuckDB() {

        CdapStopWatch stopWatch = new CdapStopWatch("DuckDB初始化");
        try {
            Connection duckConn = getDuckHikariData().getConnection();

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
    private HikariDataSourcePlus getDuckHikariData() {
        HikariDataSourcePlus paymentDs = dynamicDataSourceProviderProperties
                .getHikari()
                .get(DataSourceEnums.STATISTICAL_ANALYSIS_DUCK);

        if (paymentDs == null) {
            throw new RuntimeException("未找到duck数据源配置");
        }

        return paymentDs;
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



//    /**
//     * 增量同步（用于定时任务）
//     */
//    @Test
//    public void incrementalSync() {
//        log.info("\n========================================");
//        log.info("DuckDB 增量同步");
//        log.info("========================================\n");
//
//        StopWatch stopWatch = new StopWatch("增量同步");
//
//        Connection duckConn = null;
//        try {
//            duckConn = DriverManager.getConnection("jdbc:duckdb:" + DUCKDB_PATH);
//
//            // 获取MySQL配置并附加
//            HikariDataSourcePlus paymentDs = getPaymentDataSource();
//            stopWatch.start("附加MySQL");
//            attachMySQL(duckConn, paymentDs);
//            stopWatch.stop();
//
//            // 增量同步订单
//            stopWatch.start("增量同步订单");
//            String orderSql = "INSERT OR REPLACE INTO order_analytics " +
//                    "SELECT " +
//                    "    order_no, merchant_id, merchant_order_no, amount, merchant_amount, " +
//                    "    fee, status, dates, created, updated, finish_time, platform, " +
//                    "    upi, pnum, code, account_no, ifsc, bank_name, utr, " +
//                    "    CAST(order_type AS VARCHAR) as order_type " +
//                    "FROM mysql_db.order_record " +
//                    "WHERE updated > COALESCE(" +
//                    "    (SELECT MAX(updated) FROM order_analytics), " +
//                    "    CAST('1970-01-01' AS TIMESTAMP)" +
//                    ")";
//
//            int orderCount = duckConn.createStatement().executeUpdate(orderSql);
//            stopWatch.stop();
//            log.info("订单增量同步: {} 条", orderCount);
//
//            // 增量同步商户
//            stopWatch.start("增量同步商户");
//            String merchantSql = "INSERT OR REPLACE INTO merchant_analytics " +
//                    "SELECT merchant_id, merchant_name, balance, is_enabled, created, updated " +
//                    "FROM mysql_db.merchant " +
//                    "WHERE updated > COALESCE(" +
//                    "    (SELECT MAX(updated) FROM merchant_analytics), " +
//                    "    CAST('1970-01-01' AS TIMESTAMP)" +
//                    ")";
//
//            int merchantCount = duckConn.createStatement().executeUpdate(merchantSql);
//            stopWatch.stop();
//            log.info("商户增量同步: {} 条", merchantCount);
//
//            log.info("\n" + stopWatch.prettyPrint());
//
//        } catch (SQLException e) {
//            log.error("增量同步失败", e);
//            throw new RuntimeException("增量同步失败", e);
//        } finally {
//            closeConnection(duckConn);
//        }
//    }




}
