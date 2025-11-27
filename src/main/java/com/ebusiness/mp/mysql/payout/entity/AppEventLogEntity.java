package com.ebusiness.mp.mysql.payout.entity;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ebusiness.rouyi.excel.annotation.Excel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;


@TableName(value ="app_event_log")
@Data
public class AppEventLogEntity implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final String MESSAGE_PREFIX = "excel.title.AppEventLogEntity";
    // excel 字段位置排序
    protected static final int EXCEL_SORT_DATES = 100;
    protected static final int EXCEL_SORT_PAYOUT_TYPE = 150;
    protected static final int EXCEL_SORT_CODE = 200;
    protected static final int EXCEL_SORT_PHONE_NUM = 300;
    protected static final int EXCEL_SORT_GAID = 400;
    protected static final int EXCEL_SORT_ORDER_NUMBER = 500;
    protected static final int EXCEL_SORT_EVENT_KEY = 600;
    protected static final int EXCEL_SORT_EVENT_VALUE = 700;
    protected static final int EXCEL_SORT_CREATED = 800;
    protected static final int EXCEL_SORT_TS = 900;


    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "代理手机号")
    @Excel(sort = EXCEL_SORT_PHONE_NUM, name = "pnum", nameCode = MESSAGE_PREFIX + ".pnum")
    private String pnum;

    @Schema(description = "gaid")
    @Excel(sort = EXCEL_SORT_GAID, name = "gaid", nameCode = MESSAGE_PREFIX + ".gaid")
    private String gaid;

    @Schema(description = "code")
    @Excel(sort = EXCEL_SORT_CODE, name = "code", nameCode = MESSAGE_PREFIX + ".code")
    private String code;

    @Schema(description = "事件key")
    @Excel(sort = EXCEL_SORT_EVENT_KEY, name = "eventKey", nameCode = MESSAGE_PREFIX + ".eventKey")
    private String eventKey;

    @Schema(description = "事件值")
    @Excel(sort = EXCEL_SORT_EVENT_VALUE, name = "eventValue", nameCode = MESSAGE_PREFIX + ".eventValue")
    private String eventValue;

    @Schema(description = "日期")
    @Excel(sort = EXCEL_SORT_DATES, name = "dates", nameCode = MESSAGE_PREFIX + ".dates")
    private Integer dates;

    @Schema(description = "创建时间")
    @Excel(sort = EXCEL_SORT_CREATED, name = "created", nameCode = MESSAGE_PREFIX + ".created")
    private Date created;

    @Schema(description = "客户端上报时间戳")
    @Excel(sort = EXCEL_SORT_TS, name = "ts", nameCode = MESSAGE_PREFIX + ".ts")
    private String ts;

    @Schema(description = "订单号")
    @Excel(sort = EXCEL_SORT_ORDER_NUMBER, name = "orderNo", nameCode = MESSAGE_PREFIX + ".orderNo")
    private String orderNo;
}