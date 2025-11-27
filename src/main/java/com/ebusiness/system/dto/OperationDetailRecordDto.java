package com.ebusiness.system.dto;

import lombok.Data;
import org.apache.ibatis.mapping.SqlCommandType;

/**
 * @author zard
 * @since 2025/8/26
 */
@Data
public class OperationDetailRecordDto {
    /**
     * 记录索引
     */
    private int recordIndex;

    /**
     * 表名
     */
    private String tbName;

    /**
     * 数据id
     */
    private Long tbId;

    /**
     * JSON 格式存储。更新前的数据，基于更新的主键ID 提前查询得到
     */
    private String beforeEntity;

    /**
     * JSON 格式存储。更新后的数据，基于更新的主键ID 更新后查询得到
     */
    private String afterEntity;

    /**
     * 更新对应SQL
     */
    private String updateSql;

    /**
     * Sql 对应类型
     */
    private SqlCommandType updateSqlType;

    /**
     * 更新前SQL（整条记录）
     */
    private String beforeSql;
    /**
     * 更新后SQL（整条记录）
     */
    private String afterSql;

}
