package com.ebusiness.business.merchant.controller.statistic;

import com.ebusiness.business.common.dto.DatesRangeQueryReqDto;
import com.ebusiness.business.merchant.dto.req.DataReceivePayoutQueryReqDto;
import com.ebusiness.business.merchant.dto.rsp.DataReceivePayoutQueryRspDto;
import com.ebusiness.business.merchant.service.PayoutOrderService;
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
import java.util.HashMap;
import java.util.Map;

/**
 * @author suyh
 * @since 2025-11-21
 */
@RestController
@RequestMapping("/statistics/dataReceivePayout")
@RequiredArgsConstructor
@Validated
@Slf4j
public class ReceivePayoutDataController {
    private static final String SWAGGER_TAG_RECEIVE_PAYOUT_DATA = "Receive Payout Data";

    private final ReceiveOrderService receiveOrderService;
    private final PayoutOrderService payoutOrderService;

    @Tag(name = SWAGGER_TAG_RECEIVE_PAYOUT_DATA)
    @Operation(summary = "分页查询")
    // @PreAuthorize("@ss.hasAnyPermi('statistics:orderByDay')")
    @RequestMapping(value = "/listPage", method = RequestMethod.GET)
    public PageResult<DataReceivePayoutQueryRspDto> listPage(
            @SuppressWarnings("unused") @Parameter(hidden = true) @CurrLoginUser LoginUser loginUser,
            @Validated PageParam pageParam,
            @Validated(DatesRangeQueryReqDto.Max60.class) DatesRangeQueryReqDto datesRange,
            @Validated DataReceivePayoutQueryReqDto queryDto) {
        switch (queryDto.getReceivePayoutType()) {
            case RECEIVE:
                return receiveOrderService.listPageStatisticReceive(loginUser, pageParam, datesRange, queryDto);
            case PAYOUT:
                return payoutOrderService.listPageStatisticPayout(loginUser, pageParam, datesRange, queryDto);
            default:
                return PageResult.empty();
        }
    }

    @Tag(name = SWAGGER_TAG_RECEIVE_PAYOUT_DATA)
    // @PreAuthorize("@ss.hasAnyPermi('statistics:orderByDay')")
    @Operation(summary = "【导出】")
    @RequestMapping(value = "/export", method = RequestMethod.GET)
    public void export(
            WebRequest webRequest,
            HttpServletResponse response,
            @SuppressWarnings("unused") @Parameter(hidden = true) @CurrLoginUser LoginUser loginUser,
            @Validated(DatesRangeQueryReqDto.Max60.class) DatesRangeQueryReqDto datesRange,
            @Validated DataReceivePayoutQueryReqDto queryDto) {
        Map<String, Object> params = new HashMap<>();
        params.put("datesRange", datesRange);
        params.put("queryDto", queryDto);

        ExcelExport<DataReceivePayoutQueryRspDto> excelExport
                = new ExcelExport<>(DataReceivePayoutQueryRspDto.class, webRequest.getLocale());
        excelExport.pageExport(loginUser, "Statistics Management/Receive Payout Data/Export", JsonUtils.serializable(params),
                response, pageParam -> {
                    switch (queryDto.getReceivePayoutType()) {
                        case RECEIVE:
                            return receiveOrderService.listPageStatisticReceive(loginUser, pageParam, datesRange, queryDto);
                        case PAYOUT:
                            return payoutOrderService.listPageStatisticPayout(loginUser, pageParam, datesRange, queryDto);
                        default:
                            return PageResult.empty();
                    }
                });
    }
}
