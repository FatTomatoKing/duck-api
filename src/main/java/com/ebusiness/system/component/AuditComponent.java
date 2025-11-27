package com.ebusiness.system.component;

import com.ebusiness.constant.CommunityConstants;
import com.ebusiness.constant.enums.AuditEnums;
import com.ebusiness.constant.enums.AuditPlatformEnums;
import com.ebusiness.mp.handler.SqlDetailRecordHandler;
import com.ebusiness.mp.handler.SqlHandler;
import com.ebusiness.mp.mysql.merchant.entity.audit.OperationDetailRecordEntity;
import com.ebusiness.mp.mysql.merchant.entity.audit.OperationRecordEntity;
import com.ebusiness.mp.mysql.merchant.mapper.audit.OperationDetailRecordMapper;
import com.ebusiness.mp.mysql.merchant.mapper.audit.OperationRecordMapper;
import com.ebusiness.mvc.authentication.LoginUser;
import com.ebusiness.mvc.vo.ResponseResult;
import com.ebusiness.rouyi.constants.HttpStatus;
import com.ebusiness.rouyi.domain.AjaxResult;
import com.ebusiness.system.dto.OperationDetailRecordDto;
import com.ebusiness.util.JsonUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static com.ebusiness.rouyi.domain.AjaxResult.CODE_TAG;
import static com.ebusiness.rouyi.domain.AjaxResult.MSG_TAG;

/**
 * @author suyh
 * @since 2024-10-18
 */
@Component("audit")
@RequiredArgsConstructor
@Slf4j
@SuppressWarnings("unused")
public class AuditComponent {
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final OperationRecordMapper operationRecordMapper;
    private final OperationDetailRecordMapper operationDetailRecordMapper;

    // 审计日志记录
    public boolean auditRecord(
            AuditEnums auditOperation,
            Object spelReturnValue,
            HttpServletRequest request,
            LoginUser loginUser,
            Object... reqArgs) {

        try {
            doAuditRecord(auditOperation, spelReturnValue, request, loginUser, reqArgs);
        } catch (Exception e) {
            log.warn("audit record exception.", e);
        }

        return true;
    }

    private void doAuditRecord(
            AuditEnums auditOperation,
            Object spelReturnValue,
            HttpServletRequest request,
            LoginUser loginUser,
            Object... reqArgs) {
        if (reqArgs == null || reqArgs.length == 0) {
            log.warn("reqArgs IS EMPTY.");
        }
        OperationRecordEntity recordEntity = new OperationRecordEntity();
        recordEntity.setUserId(loginUser.getId()).setUserNickname(loginUser.getNickname())
                .setPage(auditOperation.getPage()).setOperation(auditOperation.getOperation())
                .setReqArgument(JsonUtils.serializable(reqArgs))
                .setResult(JsonUtils.serializable(spelReturnValue))
                .setReqPath(request.getServletPath()).setReqMethod(request.getMethod())
                .setCreated(new Date());

        Object traceId = request.getAttribute(CommunityConstants.TRACE_ID);
        if (traceId instanceof Long) {
            recordEntity.setTraceId(Long.parseLong(traceId + ""));
        } else {
            log.warn("LOST TRACE ID");
        }

        recordEntity.setSqlList(SqlHandler.AUDIT_SQL_LIST.get());
        executorService.submit(() -> {
            operationRecordMapper.insert(recordEntity);
        });

        List<OperationDetailRecordDto> operationDetailRecordList = SqlDetailRecordHandler.AUDIT_DETAIL_LIST.get();

        List<OperationDetailRecordEntity> insertList = new ArrayList<>();
        Integer resultCode = getResultCode(spelReturnValue);
        String resultMsg = getResultMessage(spelReturnValue);
        // 此处 code 如果非 0 或者非 200 或者操作记录为空皆只记录一条操作详情, 变更前后实体记录和 sql 记录
        if (failureResult(resultCode) || CollectionUtils.isEmpty(operationDetailRecordList)) {
            OperationDetailRecordEntity operationDetailRecordEntity = buildBaseOperationRecord(
                    auditOperation, request, loginUser, reqArgs, resultCode ,resultMsg, traceId);
            insertList.add(operationDetailRecordEntity);
        } else {
            for (OperationDetailRecordDto operationDetailRecordDto : operationDetailRecordList) {
                OperationDetailRecordEntity operationDetailRecordEntity = buildBaseOperationRecord(
                        auditOperation, request, loginUser, reqArgs, resultCode ,resultMsg, traceId);

                operationDetailRecordEntity.setTbId(operationDetailRecordDto.getTbId())
                        .setTbName(operationDetailRecordDto.getTbName())
                        .setRecordTotal(operationDetailRecordList.size())
                        .setUpdateSql(operationDetailRecordDto.getUpdateSql())
                        .setUpdateSqlType(operationDetailRecordDto.getUpdateSqlType())
                        .setRecordIndex(operationDetailRecordDto.getRecordIndex())
                        .setBeforeSql(operationDetailRecordDto.getBeforeSql())
                        .setAfterSql(operationDetailRecordDto.getAfterSql())
                        .setBeforeEntity(operationDetailRecordDto.getBeforeEntity())
                        .setAfterEntity(operationDetailRecordDto.getAfterEntity())
                ;
                insertList.add(operationDetailRecordEntity);
            }
        }
        executorService.submit(() -> operationDetailRecordMapper.insertBatch(insertList));
    }

    @NotNull
    private OperationDetailRecordEntity buildBaseOperationRecord(
            AuditEnums auditOperation,
            HttpServletRequest request,
            LoginUser loginUser,
            Object[] reqArgs,
            Integer resultCode,
            String resultMsg,
            Object traceId) {
        OperationDetailRecordEntity operationDetailRecordEntity = new OperationDetailRecordEntity();

        operationDetailRecordEntity.setUserId(loginUser.getId()).setUserNickname(loginUser.getNickname())
                .setOriginPlatform(AuditPlatformEnums.WEB_ADMIN.getPlatform())
                .setOperationCode(auditOperation.getOperationCode())
                .setOperationName(auditOperation.getOperation())
                .setPage(auditOperation.getPage())
                .setReqArgument(JsonUtils.serializable(reqArgs))
                .setResultCode(resultCode)
                .setResultMessage(resultMsg)
                .setReqPath(request.getServletPath()).setReqMethod(request.getMethod())
                .setCreated(new Date());
        if (traceId instanceof Long) {
            operationDetailRecordEntity.setTraceId(Long.parseLong(traceId + ""));
        }
        return operationDetailRecordEntity;
    }


    private boolean failureResult(Integer resultCode) {
        if (resultCode == null) {
            return false; // 或者根据业务逻辑决定null时的处理方式
        }
        return !Objects.equals(ResponseResult.SUCCESS_CODE, resultCode) && !Objects.equals(HttpStatus.SUCCESS, resultCode);
    }

    // 获取结果码的辅助方法
    private Integer getResultCode(Object spelReturnValue) {
        if (spelReturnValue instanceof ResponseResult) {
            return ((ResponseResult<?>) spelReturnValue).getCode();
        }
        if (spelReturnValue instanceof AjaxResult) {
            return (Integer) ((AjaxResult) spelReturnValue).get(CODE_TAG);
        }
        return null;
    }

    // 获取结果消息的辅助方法
    private String getResultMessage(Object spelReturnValue) {
        if (spelReturnValue instanceof ResponseResult) {
            return ((ResponseResult<?>) spelReturnValue).getMessage();
        }
        if (spelReturnValue instanceof AjaxResult) {
            return (String) ((AjaxResult) spelReturnValue).get(MSG_TAG);
        }
        return null;
    }
}
