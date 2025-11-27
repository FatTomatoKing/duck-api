

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, menu_key)
VALUES (19, 'System Manage', 0, 2000, 'system', NULL, NULL, '', 1, 0, 'M', '0', '0', NULL, 'SettingOutlined', 'admin', now(), 'admin', now(), '', 'routes.system'),
       (20, 'User Manage', 19, 100, 'user-manage', 'pages/system/user-manage/index', NULL, 'systemUser', 1, 0, 'C', '0', '0', 'system:user:mange', 'UserOutlined', 'admin', now(), 'admin', now(), '', 'routes.systemUser'),
       (21, 'Role Manage', 19, 200, 'role-manage', 'pages/system/role-manage/index', NULL, 'systemRole', 1, 0, 'C', '0', '0', 'system:role:mange', '#', 'admin', now(), 'admin', now(), '', 'routes.systemRole'),
       (22, 'Menu Manage', 19, 300, 'menu-manage', 'pages/system/menu-manage/index', NULL, 'systemMenu', 1, 0, 'C', '0', '0', 'system:menu:mange', '#', 'admin', now(), 'admin', now(), '', 'routes.systemMenu'),
       (23, 'Statistics Manage', 0, 500, 'statistics-manage', NULL, NULL, '', 1, 0, 'M', '0', '0', NULL, 'BarChartOutlined', 'admin', now(), 'admin', now(), '', 'routes.statisticsManage'),
       (24, 'Receive Order Report', 23, 100, 'receive-order-report', 'pages/statistics-manage/receive-order-report/index', NULL, 'StatisticsReceiveOrderReport', 1, 0, 'C', '0', '0', 'statistics:receiveOrderReport', '#', 'admin', now(), 'admin', now(), '', 'routes.statisticsReceiveOrderReport'),
       (25, 'Payout Order Report', 23, 200, 'payout-order-report', 'pages/statistics-manage/payout-order-report/index', NULL, 'StatisticsPayoutOrderReport', 1, 0, 'C', '0', '0', 'statistics:payoutOrderReport', '#', 'admin', now(), 'admin', now(), '', 'routes.statisticsPayoutOrderReport'),
       (26, 'Receive/Payout Data', 23, 300, 'receive-payout-data', 'pages/statistics-manage/receive-payout-data/index', NULL, 'StatisticsReceivePayoutData', 1, 0, 'C', '0', '0', 'statistics:receivePayoutData', '#', 'admin', now(), 'admin', now(), '', 'routes.statisticsReceivePayoutData'),
       (27, 'Revenue Summary', 23, 400, 'revenue-summary', 'pages/statistics-manage/revenue-summary/index', NULL, 'StatisticsRevenueSummary', 1, 0, 'C', '0', '0', 'statistics:revenueSummary', '#', 'admin', now(), 'admin', now(), '', 'routes.statisticsRevenueSummary'),
       (28, 'Configuration Center', 0, 800, 'configuration-center', 'pages/configuration-center/index', NULL, 'ConfigurationCenter', 1, 0, 'C', '0', '0', '', 'ControlOutlined', 'admin', now(), 'admin', now(), '', 'routes.configurationCenter'),
       (29, 'Merchant Type Config(Tab)', 28, 100, '', NULL, NULL, '', 1, 0, 'F', '0', '0', 'configCenter:merchantTypeConfig:permissionTab', '#', 'admin', now(), 'admin', now(), '', NULL),
       (30, 'Bots Config', 28, 200, '', NULL, NULL, '', 1, 0, 'F', '0', '0', 'configCenter:botsConfig:permissionTab', '#', 'admin', now(), 'admin', now(), '', NULL),
       (31, 'Merchant Profit Config(Tab)', 28, 300, '', NULL, NULL, '', 1, 0, 'F', '0', '0', 'configCenter:merchantProfitConfig:permissionTab', '#', 'admin', now(), 'admin', now(), '', NULL)
       ;
