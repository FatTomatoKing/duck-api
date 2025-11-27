package com.ebusiness.mp.mysql.merchant.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.ebusiness.business.merchant.dto.req.MerchantProfitConfigQueryReqDto;
import com.ebusiness.constant.DataSourceNames;
import com.ebusiness.constant.enums.EnableStatusEnums;
import com.ebusiness.mp.mybatis.BaseMapperX;
import com.ebusiness.mp.mybatis.LambdaQueryWrapperX;
import com.ebusiness.mp.mybatis.PageParam;
import com.ebusiness.mp.mybatis.PageResult;
import com.ebusiness.mp.mysql.merchant.entity.MerchantProfitConfigEntity;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.Collection;
import java.util.List;

/**
 * 商户收益配置Mapper
 * @author zard
 * @since 2025/11/21
 */
@Mapper
@DS(DataSourceNames.MERCHANT_MYSQL)
public interface MerchantProfitConfigMapper extends BaseMapperX<MerchantProfitConfigEntity> {

    /**
     * 根据商户ID查询
     */
    default MerchantProfitConfigEntity selectByMerchantId(String merchantId, EnableStatusEnums status) {
        if (!StringUtils.hasText(merchantId)){
            return null;
        }
        LambdaQueryWrapperX<MerchantProfitConfigEntity> queryWrapper = build();
        queryWrapper.eq(MerchantProfitConfigEntity::getMerchantId, merchantId);
        queryWrapper.eq(MerchantProfitConfigEntity::getEnable, status);
        return selectOne(queryWrapper);
    }

    default List<MerchantProfitConfigEntity> selectByMerchantIds(Collection<String> merchantIds, EnableStatusEnums status) {
        if (CollectionUtils.isEmpty(merchantIds)){
            return null;
        }
        LambdaQueryWrapperX<MerchantProfitConfigEntity> queryWrapper = build();
        queryWrapper.in(MerchantProfitConfigEntity::getMerchantId, merchantIds);
        queryWrapper.eq(MerchantProfitConfigEntity::getEnable, status);
        return selectList(queryWrapper);
    }

    /**
     * 分页查询（支持多数据源场景）
     * 如果merchantIds不为空，说明是从merchant表（其他数据源）查询后的结果
     */
    default PageResult<MerchantProfitConfigEntity> listPage(
            PageParam pageParam,
            MerchantProfitConfigQueryReqDto queryDto) {
        
        LambdaQueryWrapperX<MerchantProfitConfigEntity> queryWrapper = build();
        queryWrapper.likeIfPresent(MerchantProfitConfigEntity::getMerchantId, queryDto.getMerchantIdLike());
        // 排序
        queryWrapper.orderByDesc(MerchantProfitConfigEntity::getCreated);
        
        return selectPage(pageParam, queryWrapper);
    }

}

