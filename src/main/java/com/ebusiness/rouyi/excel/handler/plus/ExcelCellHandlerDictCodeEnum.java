package com.ebusiness.rouyi.excel.handler.plus;

import com.ebusiness.constant.ErrorCodeConstants;
import com.ebusiness.mvc.exception.ExceptionUtil;
import com.ebusiness.rouyi.entity.SysDictData;
import com.ebusiness.rouyi.excel.args.HandlerArgsDictEnums;
import com.ebusiness.rouyi.excel.handler.ExcelHandlerAdapter;
import com.ebusiness.system.service.SysDictService;
import com.ebusiness.util.JsonUtils;
import java.util.List;
import java.util.Locale;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.context.MessageSource;
import org.springframework.util.StringUtils;

/**
 * @author suyh
 * @since 2025-06-23
 */
@Slf4j
public class ExcelCellHandlerDictCodeEnum implements ExcelHandlerAdapter {
    public static SysDictService sysDictService = null;

    @Override
    public void serializable(Workbook wb, Cell cell, MessageSource messageSource, Locale locale, Object value, String argsJson) {
        Object cellValue = format(value, argsJson);
        if (cellValue == null) {
            return;
        }

        cell.setCellValue(cellValue.toString());
    }

    private Object format(Object value, String argsJson) {
        if (value == null) {
            return null;
        }

        if (!StringUtils.hasText(argsJson)) {
            log.warn("lost argsJson params");
            throw ExceptionUtil.business(ErrorCodeConstants.PARAMETER_ERROR_PARAM, "excel export lost args");
        }
        HandlerArgsDictEnums handlerArgsDict = JsonUtils.deserialize(argsJson, HandlerArgsDictEnums.class);


        if (handlerArgsDict == null) {
            log.warn("handlerArgsDict is null.");
            return null;
        }

        String dictType = handlerArgsDict.getDictType();
        if (!StringUtils.hasText(dictType)) {
            log.warn("handlerArgsDict.dictType is empty.");
            return null;
        }

        List<SysDictData> dictList = sysDictService.getDictList(dictType);
        if (dictList == null || dictList.isEmpty()) {
            log.warn("CANNOT FOUND dictType: {}", dictType);
            return null;
        }

        String curDictValue = value.toString();

        for (SysDictData dictData : dictList) {
            if (dictData.getDictValue().equals(curDictValue)) {
                return dictData.getDictLabel();
            }
        }

        log.warn("CANNOT FOUND dictData, by dictType: {}, dictValue: {}", dictType, curDictValue);
        return curDictValue;
    }
}
