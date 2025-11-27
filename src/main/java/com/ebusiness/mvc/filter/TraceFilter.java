package com.ebusiness.mvc.filter;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.ebusiness.constant.CommunityConstants;
import com.ebusiness.mp.handler.SqlDetailRecordHandler;
import com.ebusiness.mp.handler.SqlHandler;
import org.jetbrains.annotations.NotNull;
import org.slf4j.MDC;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;

@Component
public class TraceFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(
            @NotNull HttpServletRequest request,
            @NotNull HttpServletResponse response,
            @NotNull FilterChain filterChain) throws ServletException, IOException {

        Long traceId = IdWorker.getId();
        // 生成或获取 traceId，这里使用 UUID 作为示例
        // 将 traceId 放入 MDC
        MDC.put(CommunityConstants.TRACE_ID, traceId + "");
        response.setHeader(CommunityConstants.TRACE_ID, traceId + "");
        request.setAttribute(CommunityConstants.TRACE_ID, traceId);
        SqlHandler.AUDIT_SQL_LIST.set(new ArrayList<>());
        SqlDetailRecordHandler.AUDIT_DETAIL_LIST.set(new ArrayList<>());

        try {
            filterChain.doFilter(request, response);
        } finally {
            SqlHandler.AUDIT_SQL_LIST.remove();
            SqlDetailRecordHandler.AUDIT_DETAIL_LIST.remove();
            MDC.remove(CommunityConstants.TRACE_ID);
        }
    }
}
