package com.ebusiness.mp.mysql.merchant.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.ebusiness.business.merchant.dto.req.MerchantTypeConfigQueryReqDto;
import com.ebusiness.constant.DataSourceNames;
import com.ebusiness.constant.enums.EnableStatusEnums;
import com.ebusiness.mp.mybatis.BaseMapperX;
import com.ebusiness.mp.mybatis.LambdaQueryWrapperX;
import com.ebusiness.mp.mybatis.PageParam;
import com.ebusiness.mp.mybatis.PageResult;
import com.ebusiness.mp.mysql.merchant.entity.MerchantTypeConfigEntity;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.util.StringUtils;

import java.util.Collection;
import java.util.List;

/**
 * 商户类型配置Mapper
 * @author zard
 * @since 2025/11/21
 */
@Mapper
@DS(DataSourceNames.MERCHANT_MYSQL)
public interface MerchantTypeConfigMapper extends BaseMapperX<MerchantTypeConfigEntity> {

    default List<MerchantTypeConfigEntity> selectEntities(SFunction<MerchantTypeConfigEntity, ?>... columns) {
        LambdaQueryWrapperX<MerchantTypeConfigEntity> queryWrapperX = build();
        queryWrapperX.select(columns);

        return selectList(queryWrapperX);
    }

    /**
     * 根据商户ID查询商户类型配置
     */
    default MerchantTypeConfigEntity selectEntityByMerchantId(String merchantId) {
        if (!StringUtils.hasText(merchantId)){
            return null;
        }
        LambdaQueryWrapperX<MerchantTypeConfigEntity> queryWrapperX = build();
        queryWrapperX.eq(MerchantTypeConfigEntity::getMerchantId, merchantId);
        return selectOne(queryWrapperX);
    }

    /**
     * 根据商户ID查询商户类型配置
     */
    default MerchantTypeConfigEntity selectByMerchantId(String merchantId, EnableStatusEnums status, SFunction<MerchantTypeConfigEntity, ?>... columns) {
        if (!StringUtils.hasText(merchantId)){
            return null;
        }
        LambdaQueryWrapperX<MerchantTypeConfigEntity> queryWrapperX = build();
        queryWrapperX.select(columns);
        queryWrapperX.eq(MerchantTypeConfigEntity::getMerchantId, merchantId);
        queryWrapperX.eqIfPresent(MerchantTypeConfigEntity::getEnable, status);
        return selectOne(queryWrapperX);
    }

    default List<MerchantTypeConfigEntity> selectEntitiesByMerchantIds(
            Collection<String> merchantIds,
            EnableStatusEnums status,
            SFunction<MerchantTypeConfigEntity, ?>... columns) {
        LambdaQueryWrapperX<MerchantTypeConfigEntity> queryWrapperX = build();
        queryWrapperX.select(columns);
        queryWrapperX.inIfPresent(MerchantTypeConfigEntity::getMerchantId, merchantIds);
        queryWrapperX.eq(MerchantTypeConfigEntity::getEnable, status);
        return selectList(queryWrapperX);
    }

    /**
     * 分页查询商户类型配置
     * @param pageParam PageParam
     * @param queryDto Merchant ID
     * @return PageResult
     */
    default PageResult<MerchantTypeConfigEntity> listPage(PageParam pageParam, MerchantTypeConfigQueryReqDto queryDto) {
        LambdaQueryWrapperX<MerchantTypeConfigEntity> queryWrapperX = build();
        queryWrapperX.likeIfPresent(MerchantTypeConfigEntity::getMerchantId, queryDto.getMerchantIdLike());
        // 按照id 倒序
        queryWrapperX.orderByDesc(MerchantTypeConfigEntity::getId);
        return selectPage(pageParam, queryWrapperX);
    }
}
