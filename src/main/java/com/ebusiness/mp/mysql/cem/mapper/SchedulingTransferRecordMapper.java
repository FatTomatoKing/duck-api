package com.ebusiness.mp.mysql.cem.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.ebusiness.business.common.dto.DatesRangeQueryReqDto;
import com.ebusiness.business.merchant.dto.req.ReceiveOrderQueryReqDto;
import com.ebusiness.constant.DataSourceNames;
import com.ebusiness.mp.mybatis.BaseMapperX;
import com.ebusiness.mp.mybatis.LambdaQueryWrapperX;
import com.ebusiness.mp.mybatis.PageParam;
import com.ebusiness.mp.mybatis.PageResult;
import com.ebusiness.mp.mysql.cem.entity.SchedulingTransferRecordEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @author suyh
 * @since 2024-09-02
 */
@Mapper
@DS(DataSourceNames.CEM_SLAVE_MYSQL)
public interface SchedulingTransferRecordMapper extends BaseMapperX<SchedulingTransferRecordEntity> {
    default PageResult<SchedulingTransferRecordEntity> listPageReceiveOrder(
            PageParam pageParam, DatesRangeQueryReqDto datesRange, ReceiveOrderQueryReqDto reqDto,
            SFunction<SchedulingTransferRecordEntity, ?>... columns) {

        LambdaQueryWrapperX<SchedulingTransferRecordEntity> queryWrapperX = build();
        queryWrapperX.select(columns);

        queryWrapperX.betweenIfPresent(SchedulingTransferRecordEntity::getDates, datesRange.getDatesStart(), datesRange.getDatesLast());

        queryWrapperX.eqIfPresent(SchedulingTransferRecordEntity::getCpOrder, reqDto.getCpOrder());
        queryWrapperX.likeIfPresent(SchedulingTransferRecordEntity::getCpOrder, reqDto.getCpOrderLike());
        queryWrapperX.likeIfPresent(SchedulingTransferRecordEntity::getMchntOrderNo, reqDto.getMchntOrderNoLike());
        queryWrapperX.eqIfPresent(SchedulingTransferRecordEntity::getPn, reqDto.getPn());
        // TODO: suyh - 待定
        // queryWrapperX.eqIfPresent(SchedulingTransferRecordEntity::getPushed, reqDto.getPushed());
        queryWrapperX.eqIfPresent(SchedulingTransferRecordEntity::getReceiverUid, reqDto.getReceiverUid());
        queryWrapperX.likeIfPresent(SchedulingTransferRecordEntity::getReceiverUid, reqDto.getReceiverUidLike());
        queryWrapperX.eqIfPresent(SchedulingTransferRecordEntity::getAmount, reqDto.getOrderAmount());
        queryWrapperX.eqIfPresent(SchedulingTransferRecordEntity::getUtr, reqDto.getUtr());
        queryWrapperX.likeIfPresent(SchedulingTransferRecordEntity::getUtr, reqDto.getUtrLike());
        queryWrapperX.eqIfPresent(SchedulingTransferRecordEntity::getUpi, reqDto.getAgentUpi());
        queryWrapperX.likeIfPresent(SchedulingTransferRecordEntity::getUpi, reqDto.getAgentUpiLike());
        queryWrapperX.likeIfPresent(SchedulingTransferRecordEntity::getReason, reqDto.getReasonLike());

        queryWrapperX.orderByDesc(SchedulingTransferRecordEntity::getCreated);

        return selectPage(pageParam, queryWrapperX);
    }

    @Select("SELECT DISTINCT pn FROM scheduling_transfer_record")
    List<String> selectPnList();
}
