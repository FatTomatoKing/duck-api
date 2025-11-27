package com.ebusiness.rouyi.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.ebusiness.constant.DataSourceNames;
import com.ebusiness.mp.mybatis.BaseMapperX;
import com.ebusiness.rouyi.entity.SysDictData;
import org.apache.ibatis.annotations.Mapper;

@Mapper
@DS(DataSourceNames.CEM_SLAVE_MYSQL)
public interface SysDictDataMapper extends BaseMapperX<SysDictData> {
}
