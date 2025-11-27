package com.ebusiness.business.merchant.controller.statistic;

import com.ebusiness.business.common.dto.DatesRangeQueryReqDto;
import com.ebusiness.business.merchant.dto.req.MerchantIncomeStatisticReqDto;
import com.ebusiness.business.merchant.dto.rsp.MerchantRevenueStatisticRspDto;
import com.ebusiness.business.merchant.service.RevenueSummaryService;
import com.ebusiness.group.ValidationGroups;
import com.ebusiness.mp.mybatis.PageParam;
import com.ebusiness.mp.mybatis.PageResult;
import com.ebusiness.mvc.authentication.CurrLoginUser;
import com.ebusiness.mvc.authentication.LoginUser;
import com.ebusiness.rouyi.excel.export.ExcelExport;
import com.ebusiness.util.JsonUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.WebRequest;

import javax.servlet.http.HttpServletResponse;
import javax.validation.groups.Default;
import java.util.HashMap;
import java.util.Map;

/**
 * @author zard
 * @since 2025/11/20
 */
@RestController
@RequestMapping("/statistics/revenueSummary")
@RequiredArgsConstructor
@Validated
@Slf4j
public class RevenueSummaryController {

    private final RevenueSummaryService revenueSummaryService;
    private static final String SWAGGER_TAG_REVENUE_SUMMARY = "Revenue Summary";

    @Tag(name = SWAGGER_TAG_REVENUE_SUMMARY)
    @Operation(summary = "商户收益汇总-表单列表查询")
    @PreAuthorize("@ss.hasAnyPermi('statistics:revenueSummary')")
    @RequestMapping(value = "/listPage", method = RequestMethod.GET)
    public PageResult<MerchantRevenueStatisticRspDto> listPageRevenueStatistics(
            @Validated({ValidationGroups.Req.Query.class, Default.class}) PageParam pageParam,
            @Validated({DatesRangeQueryReqDto.Max60.class}) DatesRangeQueryReqDto dateRange,
            @Validated({ValidationGroups.Req.Query.class, Default.class}) MerchantIncomeStatisticReqDto reqDto) {

        return revenueSummaryService.listPageRevenueStatistics(pageParam, dateRange, reqDto);
    }

    @Tag(name = SWAGGER_TAG_REVENUE_SUMMARY)
    @PreAuthorize("@ss.hasAnyPermi('statistics:revenueSummary')")
    @Operation(summary = "【导出】")
    @RequestMapping(value = "/export", method = RequestMethod.GET)
    public void export(
            WebRequest webRequest,
            HttpServletResponse response,
            @SuppressWarnings("unused") @Parameter(hidden = true) @CurrLoginUser LoginUser loginUser,
            @Validated(DatesRangeQueryReqDto.Max60.class) DatesRangeQueryReqDto datesRange,
            @Validated({ValidationGroups.Req.Query.class, Default.class}) MerchantIncomeStatisticReqDto queryDto) {
        Map<String, Object> params = new HashMap<>();
        params.put("datesRange", datesRange);
        params.put("queryDto", queryDto);

        ExcelExport<MerchantRevenueStatisticRspDto> excelExport
                = new ExcelExport<>(MerchantRevenueStatisticRspDto.class, webRequest.getLocale());
        excelExport.pageExport(loginUser, "Statistics Management/Revenue Summary/Export", JsonUtils.serializable(params),
                response, pageParam -> revenueSummaryService.listPageRevenueStatistics(pageParam, datesRange, queryDto));
    }
}
