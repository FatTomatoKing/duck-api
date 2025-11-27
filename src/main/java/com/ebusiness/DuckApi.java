package com.ebusiness;

import com.ebusiness.bytecodes.MybatisSqlDetailText;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.util.TimeZone;

/**
 * @author suyh
 * @since 2023-11-26
 */
@EnableScheduling
@SpringBootApplication
public class DuckApi {
    public static void main(String[] args) {
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Kolkata"));
        String sqlTextRebuild = System.getProperty("cem.env.sql.textRebuild");
        if (sqlTextRebuild == null || sqlTextRebuild.equalsIgnoreCase("true")) {
            MybatisSqlDetailText.rebuildSqlDetail();
        }
        SpringApplication.run(DuckApi.class, args);
    }
}
