
-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
CREATE TABLE sys_user
(
    id                  bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
    username            varchar(64) NOT NULL COMMENT '用户名',
    password            varchar(64) NOT NULL COMMENT '通过盐值加密后的密码',
    nickname            varchar(64) NOT NULL COMMENT '昵称',
    salt                varchar(32) NOT NULL COMMENT '盐',
    two_factor_auth_key varchar(32) NOT NULL COMMENT 'google 二次认证密钥',
    created             datetime NULL DEFAULT CURRENT_TIMESTAMP,
    updated             datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    dept_id             bigint(20) NULL DEFAULT NULL COMMENT '部门ID',
    user_type           varchar(2) NULL DEFAULT '00' COMMENT '用户类型（00系统用户 01注册用户）',
    email               varchar(50) NULL DEFAULT '' COMMENT '用户邮箱',
    phonenumber         varchar(20) NULL DEFAULT '' COMMENT '手机号码',
    sex                 char(1) NULL DEFAULT '0' COMMENT '用户性别（0男 1女 2未知）',
    avatar              varchar(100) NULL DEFAULT '' COMMENT '头像路径',
    status              char(1) NULL DEFAULT '0' COMMENT '帐号状态（0正常 1停用）',
    del_flag            char(1) NULL DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
    login_ip            varchar(128) NULL DEFAULT '' COMMENT '最后登录IP',
    login_date          datetime NULL DEFAULT NULL COMMENT '最后登录时间',
    pwd_update_date     datetime NULL DEFAULT NULL COMMENT '密码最后更新时间',
    create_by           varchar(64) NULL DEFAULT '' COMMENT '创建者',
    update_by           varchar(64) NULL DEFAULT '' COMMENT '更新者',
    remark              varchar(500) NULL DEFAULT '' COMMENT '备注',
    token_id            int(11) NULL DEFAULT NULL COMMENT '用户登录状态的有效token_id(>= 0 有效，负值无效)',
    merchant_id         varchar(50) NULL COMMENT '当前用户授权的商户ID',
    PRIMARY KEY (id) USING BTREE,
    INDEX                 idx_name(username) USING BTREE
) ENGINE = InnoDB COMMENT = '用户信息';

-- ----------------------------
-- Table structure for sys_user_role
-- ----------------------------
CREATE TABLE sys_user_role
(
    user_id bigint(20) NOT NULL COMMENT '用户ID',
    role_id bigint(20) NOT NULL COMMENT '角色ID',
    PRIMARY KEY (user_id, role_id) USING BTREE
) ENGINE = InnoDB COMMENT = '用户和角色关联表';

-- ----------------------------
-- Table structure for sys_role
-- ----------------------------
CREATE TABLE sys_role
(
    role_id             bigint(20) NOT NULL AUTO_INCREMENT COMMENT '角色ID',
    role_name           varchar(30)  NOT NULL COMMENT '角色名称',
    role_key            varchar(100) NOT NULL COMMENT '角色权限字符串',
    role_sort           int(4) NOT NULL COMMENT '显示顺序',
    data_scope          char(1) NULL DEFAULT '1' COMMENT '数据范围（1：全部数据权限 2：自定数据权限 3：本部门数据权限 4：本部门及以下数据权限）',
    menu_check_strictly tinyint(1) NULL DEFAULT 1 COMMENT '菜单树选择项是否关联显示',
    dept_check_strictly tinyint(1) NULL DEFAULT 1 COMMENT '部门树选择项是否关联显示',
    status              char(1)      NOT NULL COMMENT '角色状态（0正常 1停用）',
    del_flag            char(1) NULL DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
    create_by           varchar(64) NULL DEFAULT '' COMMENT '创建者',
    create_time         datetime NULL DEFAULT NULL COMMENT '创建时间',
    update_by           varchar(64) NULL DEFAULT '' COMMENT '更新者',
    update_time         datetime NULL DEFAULT NULL COMMENT '更新时间',
    remark              varchar(500) NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (role_id) USING BTREE
) ENGINE = InnoDB COMMENT = '角色信息表';

-- ----------------------------
-- Table structure for sys_role_dept
-- ----------------------------
CREATE TABLE sys_role_dept
(
    role_id bigint(20) NOT NULL COMMENT '角色ID',
    dept_id bigint(20) NOT NULL COMMENT '部门ID',
    PRIMARY KEY (role_id, dept_id) USING BTREE
) ENGINE = InnoDB COMMENT = '角色和部门关联表';

-- ----------------------------
-- Table structure for sys_role_menu
-- ----------------------------
CREATE TABLE sys_role_menu
(
    role_id bigint(20) NOT NULL COMMENT '角色ID',
    menu_id bigint(20) NOT NULL COMMENT '菜单ID',
    PRIMARY KEY (role_id, menu_id) USING BTREE
) ENGINE = InnoDB COMMENT = '角色和菜单关联表';

-- ----------------------------
-- Table structure for sys_dept
-- ----------------------------
CREATE TABLE sys_dept
(
    dept_id     bigint(20) NOT NULL AUTO_INCREMENT COMMENT '部门id',
    parent_id   bigint(20) NULL DEFAULT 0 COMMENT '父部门id',
    ancestors   varchar(50) NULL DEFAULT '' COMMENT '祖级列表',
    dept_name   varchar(30) NULL DEFAULT '' COMMENT '部门名称',
    order_num   int(4) NULL DEFAULT 0 COMMENT '显示顺序',
    leader      varchar(20) NULL DEFAULT NULL COMMENT '负责人',
    phone       varchar(11) NULL DEFAULT NULL COMMENT '联系电话',
    email       varchar(50) NULL DEFAULT NULL COMMENT '邮箱',
    status      char(1) NULL DEFAULT '0' COMMENT '部门状态（0正常 1停用）',
    del_flag    char(1) NULL DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
    create_by   varchar(64) NULL DEFAULT '' COMMENT '创建者',
    create_time datetime NULL DEFAULT NULL COMMENT '创建时间',
    update_by   varchar(64) NULL DEFAULT '' COMMENT '更新者',
    update_time datetime NULL DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (dept_id) USING BTREE
) ENGINE = InnoDB COMMENT = '部门表';

-- ----------------------------
-- Table structure for sys_menu
-- ----------------------------
CREATE TABLE sys_menu
(
    menu_id     bigint(20) NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
    menu_name   varchar(100) NOT NULL COMMENT '菜单名称',
    parent_id   bigint(20) NULL DEFAULT 0 COMMENT '父菜单ID',
    order_num   int(4) NULL DEFAULT 0 COMMENT '显示顺序',
    path        varchar(200) NULL DEFAULT '' COMMENT '路由地址',
    component   varchar(255) NULL DEFAULT NULL COMMENT '组件路径',
    query       varchar(255) NULL DEFAULT NULL COMMENT '路由参数',
    route_name  varchar(50) NULL DEFAULT '' COMMENT '路由名称',
    is_frame    int(1) NULL DEFAULT 1 COMMENT '是否为外链（0是 1否）',
    is_cache    int(1) NULL DEFAULT 0 COMMENT '是否缓存（0缓存 1不缓存）',
    menu_type   char(1) NULL DEFAULT '' COMMENT '菜单类型（M目录 C菜单 F按钮）',
    visible     char(1) NULL DEFAULT '0' COMMENT '菜单状态（0显示 1隐藏）',
    status      char(1) NULL DEFAULT '0' COMMENT '菜单状态（0正常 1停用）',
    perms       varchar(100) NULL DEFAULT NULL COMMENT '权限标识',
    icon        varchar(100) NULL DEFAULT '#' COMMENT '菜单图标',
    create_by   varchar(64) NULL DEFAULT '' COMMENT '创建者',
    create_time datetime NULL DEFAULT NULL COMMENT '创建时间',
    update_by   varchar(64) NULL DEFAULT '' COMMENT '更新者',
    update_time datetime NULL DEFAULT NULL COMMENT '更新时间',
    remark      varchar(500) NULL DEFAULT '' COMMENT '备注',
    menu_key    varchar(64) NULL DEFAULT NULL COMMENT '每个菜单的唯一主键',
    PRIMARY KEY (menu_id) USING BTREE,
    UNIQUE INDEX uni_sys_menu_id(menu_id) USING BTREE
) ENGINE = InnoDB COMMENT = '菜单权限表';

-- ----------------------------
-- Table structure for operation_record
-- ----------------------------
CREATE TABLE operation_record
(
    id            bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    trace_id      bigint(20) NULL DEFAULT NULL COMMENT '业务操作ID',
    user_id       bigint(20) NULL DEFAULT NULL COMMENT '用户ID',
    user_nickname varchar(64) NULL DEFAULT NULL COMMENT '用户昵称',
    page          varchar(255) NULL DEFAULT NULL COMMENT '页面',
    operation     varchar(255) NULL DEFAULT NULL COMMENT '操作',
    req_method    varchar(20) NULL DEFAULT NULL COMMENT '请求方法',
    req_path      varchar(255) NULL DEFAULT NULL COMMENT '请求路径',
    req_argument  text NULL COMMENT '请求参数',
    result        text NULL COMMENT '结果',
    sql_list      text NULL COMMENT '操作SQL列表，以json 格式存储',
    created       datetime NULL DEFAULT NULL COMMENT '创建日期',
    PRIMARY KEY (id) USING BTREE,
    INDEX           idx_created(created) USING BTREE
) ENGINE = InnoDB COMMENT = '操作日志表';

-- ----------------------------
-- Table structure for operation_detail_record
-- ----------------------------
CREATE TABLE operation_detail_record
(
    id              bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    trace_id        bigint(20) NULL DEFAULT NULL COMMENT '业务操作ID，一次请求调用，一个ID',
    user_id         bigint(20) NULL DEFAULT NULL COMMENT '用户ID',
    user_nickname   varchar(64) NULL DEFAULT NULL COMMENT '用户昵称',
    page            varchar(255) NULL DEFAULT NULL COMMENT '页面',
    origin_platform varchar(64) NULL DEFAULT NULL COMMENT '数据操作平台来源：web_admin-管理后台',
    operation_code  bigint(20) NULL DEFAULT NULL COMMENT '操作对应的code，对应的是操作枚举',
    operation_name  varchar(255) NULL DEFAULT NULL COMMENT '操作（中文字符串）',
    req_method      varchar(20) NULL DEFAULT NULL COMMENT '请求方法',
    req_path        varchar(255) NULL DEFAULT NULL COMMENT '请求路径',
    req_argument    text NULL COMMENT '请求参数',
    result_code     int(11) NULL DEFAULT NULL COMMENT '执行结果，0 为成功，非0 为失败。',
    result_message  text NULL COMMENT '执行结果，明细',
    tb_name         varchar(64) NULL DEFAULT NULL COMMENT '操作相关的表名',
    tb_id           bigint(20) NULL DEFAULT NULL COMMENT '操作表对应的主键ID',
    record_index    int(11) NULL DEFAULT NULL COMMENT '操作记录序号，从1开始，至少有1条',
    record_total    int(11) NULL DEFAULT NULL COMMENT '操作记录总数，如果一个操作更新了4条记录，这里是4',
    update_sql      text NULL COMMENT '更新对应SQL',
    update_sql_type varchar(16) NULL DEFAULT NULL COMMENT '更新对应SQL类型（INSERT、UPDATE、DELETE）',
    before_sql      text NULL COMMENT '更新前SQL（整条记录）',
    after_sql       text NULL COMMENT '更新后SQL（整条记录）',
    before_entity   text NULL COMMENT '更新前的entity，以json 格式存储',
    after_entity    text NULL COMMENT '更新后的entity，以json 格式存储',
    created         datetime NULL DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (id) USING BTREE,
    INDEX             idx_operation_detail_record_c_rc(created, result_code) USING BTREE,
    INDEX             idx_operation_detail_record_traceid_rc(trace_id, result_code) USING BTREE,
    INDEX             idx_operation_detail_record_ui_rc(user_id, result_code) USING BTREE,
    INDEX             idx_operation_detail_record_tn_rc(tb_name, result_code) USING BTREE,
    INDEX             idx_operation_detail_record_tbid_rc(tb_id, result_code) USING BTREE,
    INDEX             idx_operation_detail_record_ust(update_sql_type) USING BTREE
) ENGINE = InnoDB COMMENT = '操作明细日志表';

-- 初始化一个admin 用户: 密码也是admin
-- admin 用户的ID 必须 是1 ，这在后面的关联关系的时候需要用到
INSERT INTO sys_user (id, username, password, nickname, salt, two_factor_auth_key)
VALUES (1, 'admin', '$2a$10$RO4jsSW3Xv1d9LMFk5vj/eF9Od2w5eCTroLMhOZCJBsanez/QMWA2', 'admin',
        '837dc2085500480f8b0c2b0222d15f10', 'HMG6NIOZPH65HGKIMLUW7YIDCG2M65XN');


-- ----------------------------
-- 初始化-角色信息表数据
-- ----------------------------
insert into sys_role
values ('1', 'Super Admin', 'admin', 1, 1, 1, 1, '0', '0', 'admin', sysdate(), '', null, '超级管理员');
insert into sys_role
values ('2', 'Normal role', 'common', 2, 2, 1, 1, '0', '0', 'admin', sysdate(), '', null, '普通角色');


-- ----------------------------
-- 初始化-用户和角色关联表数据
-- ----------------------------
insert into sys_user_role values ('1', '1');

