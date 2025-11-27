package com.ebusiness.system.service;

import com.ebusiness.config.base.properties.BaseProperties;
import com.ebusiness.config.base.properties.nested.DictProperties;
import com.ebusiness.rouyi.entity.SysDictData;
import com.ebusiness.rouyi.entity.SysDictType;
import com.ebusiness.rouyi.excel.handler.plus.ExcelCellHandlerDictCodeEnum;
import com.ebusiness.rouyi.mapper.SysDictDataMapper;
import com.ebusiness.rouyi.mapper.SysDictTypeMapper;
import com.ebusiness.system.vo.SysDict;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.PostConstruct;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author suyh
 * @since 2025-07-01
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SysDictService {
    private final SysDictTypeMapper sysDictTypeMapper;
    private final SysDictDataMapper sysDictDataMapper;
    private final BaseProperties baseProperties;
    private Cache<String, List<SysDict>> cacheDict = null;


    @PostConstruct
    public void initCache() {
        DictProperties dictProperties = baseProperties.getDict();
        int dictExpireMinutes = dictProperties.getDictExpireMinutes();
        cacheDict = Caffeine.newBuilder().expireAfterWrite(dictExpireMinutes, TimeUnit.SECONDS).initialCapacity(10).build();
        log.info("SysDict cache initialized with expire: {} minutes", dictExpireMinutes);

        ExcelCellHandlerDictCodeEnum.sysDictService = this;
    }

    public List<SysDictData> getDictList(String dictType) {
        if (!StringUtils.hasText(dictType)) {
            return null;
        }

        List<SysDict> sysDictList = obtainSysDictList();
        if (sysDictList.isEmpty()) {
            return null;
        }

        for (SysDict sysDict : sysDictList) {
            if (sysDict.getDictType().getDictType().equals(dictType)) {
                return sysDict.getDictDataList();
            }
        }

        return null;
    }

    @NonNull
    public List<SysDict> obtainSysDictList() {
        String sysDictKey = "sysDictKey";
        List<SysDict> result = cacheDict.getIfPresent(sysDictKey);
        if (result == null) {
            log.info("refresh dict method called");
            result = initSysDictList();
            cacheDict.put(sysDictKey, result);
            log.info("refresh dict method ended");
        }
        return result;
    }

    private List<SysDict> initSysDictList() {
        List<SysDictType> sysDictTypeList = sysDictTypeMapper.selectList();
        List<SysDict> sysDictList;
        if (sysDictTypeList == null || sysDictTypeList.isEmpty()) {
            sysDictList = new ArrayList<>();
            return sysDictList;
        }

        sysDictList = sysDictTypeList.stream().filter(Objects::nonNull).filter(SysDictType::isEnabled)
                .filter(t -> StringUtils.hasText(t.getDictType()))
                .peek(t -> t.setDictType(t.getDictType().trim()))
                .map(SysDict::new).collect(Collectors.toList());

        if (sysDictList.isEmpty()) {
            return sysDictList;
        }

        List<SysDictData> sysDictDataList = sysDictDataMapper.selectList();
        if (sysDictDataList == null || sysDictDataList.isEmpty()) {
            return sysDictList;
        }

        for (SysDictData sysDictData : sysDictDataList) {
            if (!sysDictData.isEnabled()) {
                continue;
            }

            // 处理空白字符串
            {
                String dictType = sysDictData.getDictType();
                if (!StringUtils.hasText(dictType)) {
                    continue;
                }
                dictType = dictType.trim();
                sysDictData.setDictType(dictType);
            }

            // 处理空白字符串
            {
                String dictValue = sysDictData.getDictValue();
                if (!StringUtils.hasText(dictValue)) {
                    continue;
                }
                dictValue = dictValue.trim();
                sysDictData.setDictValue(dictValue);
            }

            for (SysDict sysDict : sysDictList) {
                SysDictType sysDictType = sysDict.getDictType();
                if (sysDictType.getDictType().equals(sysDictData.getDictType())) {
                    sysDict.getDictDataList().add(sysDictData);
                }
            }
        }

        for (SysDict sysDict : sysDictList) {
            List<SysDictData> dictDataList = sysDict.getDictDataList();
            dictDataList.sort(Comparator.comparingInt(SysDictData::getDictSort));
        }
        return sysDictList;
    }


    public String queryDictLabelByDictValue(@NotNull String dictType, @NotNull String dictValue) {
        if (!StringUtils.hasText(dictType) || !StringUtils.hasText(dictValue)) {
            return null;
        }
        for (SysDict sysDict : obtainSysDictList()) {
            SysDictType dictTypeEntity = sysDict.getDictType();
            if (!dictType.equals(dictTypeEntity.getDictType())) {
                continue;
            }
            return sysDict.getDictDataList().stream()
                    .filter(e -> Objects.equals(e.getDictValue(), dictValue))
                    .map(SysDictData::getDictLabel)
                    .findFirst()
                    .orElse(null);
        }
        return null;
    }

    public String queryDictValueByDictLabelName(@NotNull String dictType, @NotNull String dictLabelName) {
        if (!StringUtils.hasText(dictType) || !StringUtils.hasText(dictLabelName)) {
            return null;
        }
        for (SysDict sysDict : obtainSysDictList()) {
            SysDictType dictTypeEntity = sysDict.getDictType();
            if (!dictType.equals(dictTypeEntity.getDictType())) {
                continue;
            }
            return sysDict.getDictDataList().stream()
                    .filter(e -> StringUtils.hasText(e.getDictLabel()))
                    .filter(e -> dictLabelName.equalsIgnoreCase(e.getDictLabel()))
                    .map(SysDictData::getDictValue)
                    .findFirst()
                    .orElse(null);
        }
        return null;
    }
}
