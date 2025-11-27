package com.ebusiness.mp.mysql.merchant.entity.audit;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import org.apache.ibatis.mapping.SqlCommandType;

import java.io.Serializable;
import java.util.Date;

/**
 * 操作明细日志表
 * @TableName operation_detail_record
 */
@TableName(value ="operation_detail_record")
@Data
public class OperationDetailRecordEntity implements Serializable {
    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 业务操作ID，一次请求调用，一个ID
     */
    private Long traceId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户昵称
     */
    private String userNickname;

    /**
     * 页面
     */
    private String page;

    /**
     * 数据操作平台来源：web_admin-管理后台
     */
    private String originPlatform;

    /**
     * 操作对应的code，对应的是操作枚举
     */
    private Integer operationCode;

    /**
     * 操作（中文字符串）
     */
    private String operationName;

    /**
     * 请求方法
     */
    private String reqMethod;

    /**
     * 请求路径
     */
    private String reqPath;

    /**
     * 请求参数
     */
    private String reqArgument;

    /**
     * 执行结果，0 为成功，非0 为失败。
     */
    private Integer resultCode;

    /**
     * 执行结果，明细
     */
    private String resultMessage;

    /**
     * 操作相关的表名
     */
    private String tbName;

    /**
     * 操作表对应的主键ID
     */
    private Long tbId;

    /**
     * 操作记录序号，从1开始，至少有1条
     */
    private Integer recordIndex;

    /**
     * 操作记录总数，如果一个操作更新了4条记录，这里是4
     */
    private Integer recordTotal;

    /**
     * 更新对应SQL
     */
    private String updateSql;

    /**
     * 更新对应SQL类型 INSERT|UPDATE|DELETE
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

    /**
     * 更新前的entity，以json 格式存储
     */
    private String beforeEntity;

    /**
     * 更新后的entity，以json 格式存储
     */
    private String afterEntity;

    /**
     * 创建时间
     */
    private Date created;
}