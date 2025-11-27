package com.ebusiness.beans;

import com.ebusiness.rouyi.excel.export.ExcelExport;
import com.ebusiness.rouyi.excel.poi.RuoyiExcelUtil;
import org.springframework.context.MessageSource;
import org.springframework.context.MessageSourceAware;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;

/**
 * @author suyh
 * @since 2024-09-04
 */
@Component
public class MessageSourcePostInit implements MessageSourceAware {

    @Override
    public void setMessageSource(@NonNull MessageSource messageSource) {
        ExcelExport.MESSAGE_SOURCE = messageSource;
    }
}
