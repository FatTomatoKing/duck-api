package com.ebusiness.business.common.dto;

import com.ebusiness.util.DateUtils;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

/**
 * @author zard
 * @since 2025/9/30
 */
@Data
public class CreateTimeReqDto {

    @Schema(description = "创建时间开始")
    private Integer createdDateStart;

    @Schema(description = "创建时间结束")
    private Integer createdDateLast;


    public Date getStartTime(){
        if (createdDateStart == null){
            return null;
        }
        return new Date(DateUtils.convertMidnightTimestamp(createdDateStart));
    }

    public Date getEndTime(){
        if (createdDateLast == null){
            return null;
        }
        return new Date(DateUtils.convertMidnightTimestamp(DateUtils.plusDays(createdDateLast, 1)));
    }
}
