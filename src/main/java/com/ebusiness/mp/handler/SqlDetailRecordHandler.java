package com.ebusiness.mp.handler;

import com.baomidou.mybatisplus.core.enums.SqlMethod;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.TableInfo;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.core.toolkit.ClassUtils;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import com.ebusiness.json.serialize.EnumValueSerializer;
import com.ebusiness.system.dto.OperationDetailRecordDto;
import com.ebusiness.util.JsonUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import lombok.Data;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.ParameterMapping;
import org.apache.ibatis.mapping.SqlCommandType;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.plugin.Signature;
import org.apache.ibatis.reflection.MetaObject;
import org.apache.ibatis.scripting.defaults.DefaultParameterHandler;
import org.apache.ibatis.session.Configuration;
import org.springframework.context.ApplicationContext;
import org.springframework.lang.Nullable;
import org.springframework.util.CollectionUtils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * @author zard
 * @since 2025/8/28
 */
@Slf4j
@Intercepts({@Signature(type = Executor.class, method = "update", args = {MappedStatement.class, Object.class})})
public class SqlDetailRecordHandler implements Interceptor {
    public static final ThreadLocal<List<OperationDetailRecordDto>> AUDIT_DETAIL_LIST = new ThreadLocal<>();
    private final ApplicationContext applicationContext;

    /**
     * 增加一个mapper 专门处理 @EnumValue 标记某枚举字段时序列化出来对应的code, 而不是枚举 Name
     */
    private static volatile ObjectMapper ENUM_OBJECT_MAPPER = new ObjectMapper();

    public static void initMapper(ObjectMapper utilEnumMapper){
        ENUM_OBJECT_MAPPER = utilEnumMapper;
        SimpleModule module = new SimpleModule();
        module.addSerializer(new EnumValueSerializer());
        ENUM_OBJECT_MAPPER.registerModule(module);
    }

    public SqlDetailRecordHandler(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    @Data
    private static class SqlExecutionContext {
        private Invocation invocation;
        private MappedStatement mappedStatement;
        private Connection connection;
        private BoundSql boundSql;
        private Object parameterObject;
        private SqlCommandType sqlCommandType;
        private PreparedStatement preparedStatement;
        private BaseMapper<?> mapper;
        private TableInfo tableInfo;

        // ===============================
        /**
         * 表数据id
         */
        private Long tableId;
        /**
         * 表名
         */
        private String tableName;
        /**
         * 执行sql前实体对象
         */
        private Object beforeEntity;
        /**
         * 执行sql后实体对象
         */
        private Object afterEntity;
        /**
         * 执行sql前实体insertSql
         */
        private String beforeSql;
        /**
         * 执行sql后实体insertSql
         */
        private String afterSql;
        /**
         * 执行sql明细
         */
        private String sqlDetail;
    }

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        // 这里考虑要增加个如果 AUDIT_DETAIL_LIST 是空的就不进行记录调用, 防止消耗性能
        List<OperationDetailRecordDto> sqlDetailList = AUDIT_DETAIL_LIST.get();
        if (sqlDetailList == null) {
            return invocation.proceed();
        }
        return doSqlLogRecord(invocation);
    }

    private Object doSqlLogRecord(Invocation invocation) throws Throwable{
        Object[] args = invocation.getArgs();
        MappedStatement mappedStatement = (MappedStatement) args[0];
        SqlExecutionContext context = new SqlExecutionContext();

        try (Connection connection = getConnection(mappedStatement)){
            buildExecutionContext(context, invocation, mappedStatement, connection);
            // 执行sql前处理
            // 封装数据 id 和 beforeEntity 到上下文对象context中
            processBeforeExecution(context);
        } catch (Exception e) {
            log.error("doSqlLogRecord processBeforeExecution failed", e);
        }

        // 执行拦截器原始回调
        Object result = invocation.proceed();

        try (Connection connection = getConnection(mappedStatement)){
            /**
             * 此处 build 两次需要优化一下, 感觉不太合适应该拆成两个上下文好一点
             * 但不 build 两次 connection 在processBeforeExecution上一步的里边会关闭释放
             */
            buildExecutionContext(context, invocation, mappedStatement, connection);
            /**
             * 执行sql后
             * 封装数据 id 和 afterEntity 和 sqlDetail 到上下文对象context中
             * <p>
             * 注1: 为什么封装两次 id 因为 insert 的时候是插入之后才有的数据id
             * </p>
             * <p>
             * 注2: insertBatch 和 deleteBatch 方法调用的回填id暂时取不到, 暂时不支持该功能,
             * 原因:
             *     SqlHelper#executeBatch#sqlSession.flushStatements 对id的回填是在全部insert语句完成后才进行回填的
             *     源码参考: {@link com.baomidou.mybatisplus.extension.toolkit.SqlHelper#executeBatch() row: 240}
             *     及 {@link org.apache.ibatis.executor.keygen.Jdbc3KeyGenerator#processBatch(MappedStatement, Statement, List)}
             * </p>
             */
            processAfterExecution(context);
            // 将记录结果封装到 AUDIT_DETAIL_LIST 线程上下文对象中
            recordAuditInfo(context);
        } catch (Exception e) {
            log.error("doSqlLogRecord processAfterExecution and recordAuditInfo failed", e);
        }

        return result;
    }

    private void processAfterExecution(SqlExecutionContext context) {
        Long tableId = context.getTableId();
        if (tableId == null) {
            // insert 时候 tableId 在执行sql前取值等于 null
            Object parameterObject = context.getParameterObject();
            TableInfo tableInfo = context.getTableInfo();
            tableId = getEntityIdFromTableInfo(tableInfo, parameterObject);
            context.setTableId(tableId);
        }
        BaseMapper<?> mapper = context.getMapper();
        if (mapper == null) {
            mapper = getBaseMapper(context.getMappedStatement().getId());
            context.setMapper(mapper);
        }
        if (tableId != null && mapper != null) {
            Object afterEntity = mapper.selectById(tableId);
            context.setAfterEntity(afterEntity);
        }

        // 以下代码是为了记录 sql 明细
        MappedStatement mappedStatement = context.getMappedStatement();
        PreparedStatement preparedStatement = context.getPreparedStatement();
        DefaultParameterHandler defaultParameterHandler =
                new DefaultParameterHandler(mappedStatement, context.getParameterObject(), context.getBoundSql());
        defaultParameterHandler.setParameters(preparedStatement);
        context.setSqlDetail(preparedStatement.toString());
    }

    /**
     * 获取 Mapper 类名
     */
    private String getMapperClassName(String statementId) {
        return statementId.substring(0, statementId.lastIndexOf('.'));
    }

    /**
     * 封装上下文结果到线程变量list里边
     * @param context sql执行上下文对象包含 beforeEntity | afterEntity | tableId | tableName | sqlDetail
     */
    private void recordAuditInfo(SqlExecutionContext context)  {
        List<OperationDetailRecordDto> sqlDetailList = AUDIT_DETAIL_LIST.get();
        if (sqlDetailList != null) {
            OperationDetailRecordDto operationDetailRecordDto = new OperationDetailRecordDto();
            operationDetailRecordDto.setBeforeSql(context.getBeforeSql())
                    .setAfterSql(context.getAfterSql())
                    .setUpdateSql(context.getSqlDetail())
                    .setUpdateSqlType(context.getSqlCommandType())
                    .setTbId(context.getTableId())
                    .setTbName(context.getTableName())
                    .setRecordIndex(sqlDetailList.size() + 1);

            if (context.getBeforeEntity() != null) {
                Object beforeEntity = context.getBeforeEntity();
                String beforeEntityStr = serializeWithEnumValue(beforeEntity);
                operationDetailRecordDto.setBeforeEntity(beforeEntityStr);
                String beforeInsertSql = generateEntityInsertSql(beforeEntity, context);
                operationDetailRecordDto.setBeforeSql(beforeInsertSql);
            }
            if (context.getAfterEntity() != null) {
                Object afterEntity = context.getAfterEntity();
                String afterEntityStr = serializeWithEnumValue(afterEntity);
                operationDetailRecordDto.setAfterEntity(afterEntityStr);
                String afterInsertSql = generateEntityInsertSql(afterEntity, context);
                operationDetailRecordDto.setAfterSql(afterInsertSql);
            }
            sqlDetailList.add(operationDetailRecordDto);
        }
    }

    private void processBeforeExecution(SqlExecutionContext context) {
        // 统一获取 ID
        Long id = getEntityIdFromParameterValue(context);
        BaseMapper<?> mapper = getBaseMapper(context.getMappedStatement().getId());
        if (id != null) {
            try {
                if (mapper != null) {
                    context.setMapper(mapper);
                    Object beforeEntity = mapper.selectById(id);
                    if (beforeEntity != null) {
                        // 获取执行变更sql 前实体
                        context.setBeforeEntity(beforeEntity);
                    }
                }
                context.setTableId(id);
            } catch (Exception e) {
                log.warn("Failed to handle audit logic", e);
            }
        }
        String tableName = getTableName(context);
        context.setTableName(tableName);
    }

    /**
     * 获取 BaseMapper 实例
     */
    private BaseMapper<?> getBaseMapper(String statementId) {
        try {
            String mapperClassName = getMapperClassName(statementId);
            Class<?> mapperClass = Class.forName(mapperClassName);
            Object bean = applicationContext.getBean(mapperClass);
            if (bean instanceof BaseMapper){
                return (BaseMapper<?>) bean;
            }
            return null;
        } catch (Exception e) {
            log.error("Unable to get Mapper instance: {}", statementId, e);
            return null;
        }
    }

    /**
     * 获取执行参数实体id
     * @param context 封装的执行上下文
     * @return id
     */
    private Long getEntityIdFromParameterValue(SqlExecutionContext context) {
        List<ParameterMapping> parameterMappings = context.getBoundSql().getParameterMappings();
        if (!CollectionUtils.isEmpty(parameterMappings)) {
            Configuration configuration = context.getMappedStatement().getConfiguration();
            TableInfo tableInfo = context.getTableInfo();
            String key;
            // 此处匹配规则，如果表中有唯一主键属性在plus中的tableInfo中，优先取tableInfo 中的keyProperty 去param中取值
            if (tableInfo != null) {
                key = String.format("%s%s", Constants.ENTITY_DOT, tableInfo.getKeyProperty());
            } else {
                key = String.format("%s%s", Constants.ENTITY_DOT, "id");
            }
            for (ParameterMapping parameterMapping : parameterMappings) {
                String propertyName = parameterMapping.getProperty();
                // 检查是否是 ID 相关的参数
                if (key.equals(propertyName) || "id".equals(propertyName)) {
                    Object idValue = getParameterValue(
                            context.getBoundSql(), context.getParameterObject(), configuration, propertyName);
                    if (idValue != null) {
                        return (Long) idValue;
                    }
                }
            }
        }
        return null;
    }


    private Long getEntityIdFromTableInfo(TableInfo tableInfo, Object parameterObject) {
        if (tableInfo == null) {
            return null;
        }
        if (parameterObject == null) {
            return null;
        }
        if (!tableInfo.havePK()) {
            return null;
        }
        Class<?> entityType = tableInfo.getEntityType();
        if (!entityType.isInstance(parameterObject)) {
            return null; // 类型不匹配，直接返回null
        }
        try {
            Object idValue = tableInfo.getPropertyValue(parameterObject, tableInfo.getKeyProperty());
            if (idValue != null) {
                return (Long) idValue;
            }
        } catch (Exception e) {
            // 记录日志但不抛出异常
            log.warn("Failed to get entity id from tableInfo: {}", e.getMessage());
            return null;
        }
        return null;
    }



    /**
     * 获取参数值
     */
    private Object getParameterValue(BoundSql boundSql, Object parameterObject, Configuration configuration, String propertyName) {
        if (boundSql.hasAdditionalParameter(propertyName)) {
            return boundSql.getAdditionalParameter(propertyName);
        }
        if (parameterObject == null) {
            return null;
        }
        if (configuration.getTypeHandlerRegistry().hasTypeHandler(parameterObject.getClass())) {
            return parameterObject;
        }
        MetaObject metaObject = configuration.newMetaObject(parameterObject);
        return metaObject.getValue(propertyName);
    }


    /**
     * 获取数据库连接
     */
    private Connection getConnection(MappedStatement mappedStatement) throws SQLException {
        return mappedStatement.getConfiguration().getEnvironment().getDataSource().getConnection();
    }

    /**
     * 构建执行上下文
     */
    private SqlExecutionContext buildExecutionContext(
            SqlExecutionContext context, Invocation invocation, MappedStatement mappedStatement, Connection connection) throws Exception {
        Object[] args = invocation.getArgs();
        Object paramObject = args[1];
        BoundSql boundSql = mappedStatement.getBoundSql(paramObject);
        context.setInvocation(invocation);
        context.setMappedStatement(mappedStatement);
        context.setConnection(connection);
        context.setSqlCommandType(mappedStatement.getSqlCommandType());
        context.setPreparedStatement(connection.prepareStatement(boundSql.getSql()));
        context.setBoundSql(boundSql);
        context.setParameterObject(paramObject);
        Object entity = getEntityFromParameter(paramObject);
        if (entity != null) {
            TableInfo tableInfo = TableInfoHelper.getTableInfo(entity.getClass());
            context.setTableInfo(tableInfo);
        }
        return context;
    }

    private String getTableName(SqlExecutionContext context) {
        // 方式1：从实体对象获取表名（如果有实体对象）
        TableInfo tableInfo = context.getTableInfo();
        if (tableInfo != null) {
            return tableInfo.getTableName();
        }
        // 此处如果入参是deleteById
        // tableInfo == null
        Object beforeEntity = context.getBeforeEntity();
        if (beforeEntity != null){
            TableInfo beforeEntityTableInfo = TableInfoHelper.getTableInfo(beforeEntity.getClass());
            if (beforeEntityTableInfo != null) {
                return beforeEntityTableInfo.getTableName();
            }
        }
        return null;
    }


    /**
     * 从参数中获取实体对象
     */
    private Object getEntityFromParameter(@Nullable Object parameterObject) {
        if (parameterObject == null) {
            return null;
        }

        if (parameterObject instanceof Map) {
            // 尝试获取 et 或 entity
            Map<?, ?> paramMap = (Map<?, ?>) parameterObject;
            if (paramMap.containsKey(Constants.ENTITY)) {
                return paramMap.get(Constants.ENTITY);
            }
        }
        // 直接返回参数对象（可能就是实体）
        return parameterObject;
    }




    private String generateEntityInsertSql(@NonNull Object entity, @NonNull SqlExecutionContext context) {
        try {

            // 尝试获取 insert 的 MappedStatement
            MappedStatement insertStatement = getInsertMappedStatement(entity.getClass(), context.getMappedStatement().getConfiguration());
            if (insertStatement == null) {
                log.warn("Cannot find insert statement for entity class: {}", entity.getClass().getSimpleName());
                return null;
            }
            // 生成 INSERT 的 BoundSql
            BoundSql boundSql = insertStatement.getBoundSql(entity);

            // 创建 PreparedStatement 并设置参数
            try (PreparedStatement preparedStatement = context.getConnection().prepareStatement(boundSql.getSql())) {
                DefaultParameterHandler parameterHandler = new DefaultParameterHandler(
                        insertStatement, entity, boundSql);
                parameterHandler.setParameters(preparedStatement);

                return preparedStatement.toString();
            }

        } catch (Exception e) {
            log.warn("Failed to generate entity insert SQL using MyBatis", e);
            // 这个暂时删掉了降级到原来的方法, 如果测试验证不通过在找回原来的方法
            return null;
        }
    }

    /**
     * 获取实体对应的 INSERT MappedStatement
     */
    private MappedStatement getInsertMappedStatement(@NonNull Class<?> entityClass, @NonNull Configuration configuration) {
        try {
            TableInfo tableInfo = TableInfoHelper.getTableInfo(entityClass);
            if (tableInfo == null) {
                log.warn("TableInfo not found for entity class: {}", entityClass.getSimpleName());
                return null;
            }

            String currentNamespace = tableInfo.getCurrentNamespace();
            if (currentNamespace == null) {
                log.warn("Namespace not found for entity class: {}", entityClass.getSimpleName());
                return null;
            }

            Class<?> mapperClass = ClassUtils.toClassConfident(currentNamespace);
            String insertStatementId = SqlHelper.getSqlStatement(mapperClass, SqlMethod.INSERT_ONE);

            return configuration.getMappedStatement(insertStatementId);
        } catch (Exception e) {
            log.error("Failed to get insert statement for entity class: {}", entityClass.getSimpleName(), e);
            return null;
        }
    }


    /**
     * 序列化对象
     *
     * 专门处理 @EnumValue 标记某枚举字段时序列化出来对应的code, 而不是枚举Name
     * @param object 目标对象
     * @return 返回json 字符串
     */
    public static String serializeWithEnumValue(Object object) {
        return JsonUtils.serializable(object, ENUM_OBJECT_MAPPER);
    }
}
