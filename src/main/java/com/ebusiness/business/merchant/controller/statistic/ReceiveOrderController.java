package com.ebusiness.business.merchant.controller.statistic;

import com.ebusiness.business.cem.service.PaymentSuccessRateMatchAmountConfigService;
import com.ebusiness.business.cem.service.SchedulingTransferRecordService;
import com.ebusiness.business.common.dto.DatesRangeQueryReqDto;
import com.ebusiness.business.merchant.dto.req.ReceiveOrderQueryReqDto;
import com.ebusiness.business.merchant.dto.rsp.ReceiveOrderRspDto;
import com.ebusiness.business.merchant.service.ReceiveOrderService;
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
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.WebRequest;

import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author suyh
 * @since 2025-11-20
 */
@RestController
@RequestMapping("/statistics/receiveOrderReport")
@RequiredArgsConstructor
@Validated
@Slf4j
public class ReceiveOrderController {
    private static final String SWAGGER_TAG_RECEIVE_ORDER_REPORT = "Receive Order Report";
    private static final String SWAGGER_TAG_DROP_DOWN_MERCHANT = "下拉";

    private final ReceiveOrderService receiveOrderService;

    private final PaymentSuccessRateMatchAmountConfigService paymentSuccessRateAmountList;
    private final SchedulingTransferRecordService schedulingTransferRecordService;

    @Tag(name = SWAGGER_TAG_DROP_DOWN_MERCHANT)
    @Operation(summary = "商户（下拉）")
    // @PreAuthorize("@ss.hasAnyPermi('statistics:orderByDay')")
    @RequestMapping(value = "/dropDown/merchant/list", method = RequestMethod.GET)
    public List<String> dropDownMerchantList(
            @SuppressWarnings("unused") @Parameter(hidden = true) @CurrLoginUser LoginUser loginUser) {
        // TODO: suyh - 数据权限问题还需要处理。
        return schedulingTransferRecordService.dropDownMerchantList();
    }

    @Tag(name = SWAGGER_TAG_DROP_DOWN_MERCHANT)
    @Operation(summary = "匹配金额下拉列表")
    @RequestMapping(value = "/dropDown/amount/list", method = RequestMethod.GET)
    public List<BigDecimal> aountList() {
        return paymentSuccessRateAmountList.paymentSuccessRateAmountList();
    }

    @Tag(name = SWAGGER_TAG_RECEIVE_ORDER_REPORT)
    @Operation(summary = "分页查询")
    // @PreAuthorize("@ss.hasAnyPermi('statistics:orderByDay')")
    @RequestMapping(value = "/listPage", method = RequestMethod.GET)
    public PageResult<ReceiveOrderRspDto> listPage(
            @SuppressWarnings("unused") @Parameter(hidden = true) @CurrLoginUser LoginUser loginUser,
            @Validated PageParam pageParam,
            @Validated(DatesRangeQueryReqDto.Max60.class) DatesRangeQueryReqDto datesRange,
            @Validated ReceiveOrderQueryReqDto queryDto) {
        return receiveOrderService.listPageReceiveOrder(loginUser, pageParam, datesRange, queryDto);
    }

    @Tag(name = SWAGGER_TAG_RECEIVE_ORDER_REPORT)
    // @PreAuthorize("@ss.hasAnyPermi('statistics:orderByDay')")
    @Operation(summary = "【导出】")
    @RequestMapping(value = "/export", method = RequestMethod.GET)
    public void export(
            WebRequest webRequest,
            HttpServletResponse response,
            @SuppressWarnings("unused") @Parameter(hidden = true) @CurrLoginUser LoginUser loginUser,
            @Validated(DatesRangeQueryReqDto.Max60.class) DatesRangeQueryReqDto datesRange,
            @Validated ReceiveOrderQueryReqDto queryDto) {
        Map<String, Object> params = new HashMap<>();
        params.put("datesRange", datesRange);
        params.put("queryDto", queryDto);

        ExcelExport<ReceiveOrderRspDto> excelExport
                = new ExcelExport<>(ReceiveOrderRspDto.class, webRequest.getLocale());
        excelExport.pageExport(loginUser, "Statistics Management/Receive Order Report/Export", JsonUtils.serializable(params),
                response, pageParam -> receiveOrderService.listPageReceiveOrder(loginUser, pageParam, datesRange, queryDto));
    }
}
