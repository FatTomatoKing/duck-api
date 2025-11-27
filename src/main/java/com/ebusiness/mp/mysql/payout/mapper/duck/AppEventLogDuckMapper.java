package com.ebusiness.mp.mysql.payout.mapper.duck;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.ebusiness.constant.DataSourceNames;
import com.ebusiness.mp.mybatis.BaseMapperX;
import com.ebusiness.mp.mysql.payout.entity.AppEventLogEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * @author zard
 * @since 2025/11/27
 */
@Mapper
@DS(DataSourceNames.STATISTICAL_ANALYSIS_DUCK)
public interface AppEventLogDuckMapper extends BaseMapperX<AppEventLogEntity> {

    @Select("select * from app_event_log_analytics where id = #{id}")
    AppEventLogEntity selectByIdCustomize(@Param("id") Long id);
}
