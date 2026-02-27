-- 设置字符集
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;
SET character_set_connection=utf8mb4;

-- 初始化部门
INSERT INTO sys_dept (id, parent_id, dept_name, order_num, leader, phone, email, status) VALUES
(1, 0, '总公司', 0, 'admin', '15888888888', 'admin@quant.com', 0),
(2, 1, '量化部门', 1, 'quant', '15888888889', 'quant@quant.com', 0),
(3, 1, '研发部门', 2, 'dev', '15888888890', 'dev@quant.com', 0);

-- 初始化用户（密码为 123456 的BCrypt加密值）
INSERT INTO sys_user (id, dept_id, username, nickname, email, phone, gender, password, status) VALUES
(1, 1, 'admin', '超级管理员', 'admin@quant.com', '15888888888', '0', '$2a$10$1JGyveCD5vcHcYL78FdAxODuTfKkilKJ.THi3hVo8iwwsz5Lpoj5.', 0),
(2, 2, 'quant', '量化研究员', 'quant@quant.com', '15888888889', '0', '$2a$10$1JGyveCD5vcHcYL78FdAxODuTfKkilKJ.THi3hVo8iwwsz5Lpoj5.', 0),
(3, 3, 'developer', '开发工程师', 'dev@quant.com', '15888888890', '0', '$2a$10$1JGyveCD5vcHcYL78FdAxODuTfKkilKJ.THi3hVo8iwwsz5Lpoj5.', 0),
(4, 2, 'test', '测试用户', 'test@quant.com', '15000000000', '1', '$2a$10$1JGyveCD5vcHcYL78FdAxODuTfKkilKJ.THi3hVo8iwwsz5Lpoj5.', 1);

-- 初始化角色
INSERT INTO sys_role (id, role_name, role_key, role_sort, data_scope, status) VALUES
(1, '超级管理员', 'admin', 1, 1, 0),
(2, '量化研究员', 'quant', 2, 2, 0),
(3, '开发工程师', 'developer', 3, 3, 0),
(4, '普通用户', 'user', 4, 4, 0);

-- 初始化用户角色关联
INSERT INTO sys_user_role (user_id, role_id) VALUES
(1, 1),
(2, 2),
(3, 3),
(4, 4);

-- 初始化菜单
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, menu_type, visible, status, perms, icon) VALUES
(1, '系统管理', 0, 1, 'system', NULL, 'M', 0, 0, '', 'system'),
(2, '用户管理', 1, 1, 'user', 'system/user/index', 'C', 0, 0, 'system:user:list', 'user'),
(3, '角色管理', 1, 2, 'role', 'system/role/index', 'C', 0, 0, 'system:role:list', 'peoples'),
(4, '菜单管理', 1, 3, 'menu', 'system/menu/index', 'C', 0, 0, 'system:menu:list', 'tree-table'),
(5, '部门管理', 1, 4, 'dept', 'system/dept/index', 'C', 0, 0, 'system:dept:list', 'tree'),
(6, '数据管理', 0, 2, 'market', NULL, 'M', 0, 0, '', 'chart'),
(7, '股票列表', 6, 1, 'stock', 'market/stock/index', 'C', 0, 0, 'market:stock:list', 'stock'),
(8, '行情数据', 6, 2, 'quote', 'market/quote/index', 'C', 0, 0, 'market:quote:list', 'chart'),
(9, '策略管理', 0, 3, 'strategy', NULL, 'M', 0, 0, '', 'skill'),
(10, '策略列表', 9, 1, 'list', 'strategy/list/index', 'C', 0, 0, 'strategy:list:list', 'list'),
(11, '回测管理', 0, 4, 'backtest', NULL, 'M', 0, 0, '', 'time-range'),
(12, '回测任务', 11, 1, 'task', 'backtest/task/index', 'C', 0, 0, 'backtest:task:list', 'task'),
(13, '回测报告', 11, 2, 'report', 'backtest/report/index', 'C', 0, 0, 'backtest:report:list', 'report'),
(14, '交易管理', 0, 5, 'trade', NULL, 'M', 0, 0, '', 'shopping'),
(15, '模拟交易', 14, 1, 'simulate', 'trade/simulate/index', 'C', 0, 0, 'trade:simulate:list', 'simulate'),
(16, '订单管理', 14, 2, 'order', 'trade/order/index', 'C', 0, 0, 'trade:order:list', 'order'),
(17, '持仓管理', 14, 3, 'position', 'trade/position/index', 'C', 0, 0, 'trade:position:list', 'position'),
(18, '智能体管理', 0, 6, 'agent', NULL, 'M', 0, 0, '', 'robot'),
(19, 'Agent配置', 18, 1, 'config', 'agent/config/index', 'C', 0, 0, 'agent:config:list', 'config'),
(20, '任务调度', 18, 2, 'task', 'agent/task/index', 'C', 0, 0, 'agent:task:list', 'task'),
(21, '监控中心', 0, 7, 'monitor', NULL, 'M', 0, 0, '', 'monitor'),
(22, '系统监控', 21, 1, 'system', 'monitor/system/index', 'C', 0, 0, 'monitor:system:list', 'monitor'),
(23, '报表中心', 0, 8, 'report', NULL, 'M', 0, 0, '', 'documentation'),
(24, '收益报表', 23, 1, 'profit', 'report/profit/index', 'C', 0, 0, 'report:profit:list', 'profit');

-- 初始化角色菜单关联
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7), (1, 8), (1, 9), (1, 10),
(1, 11), (1, 12), (1, 13), (1, 14), (1, 15), (1, 16), (1, 17), (1, 18), (1, 19), (1, 20),
(1, 21), (1, 22), (1, 23), (1, 24),
(2, 6), (2, 7), (2, 8), (2, 9), (2, 10), (2, 11), (2, 12), (2, 13), (2, 14), (2, 15),
(2, 16), (2, 17), (2, 23), (2, 24),
(3, 6), (3, 7), (3, 8), (3, 18), (3, 19), (3, 20), (3, 21), (3, 22);

-- 初始化股票信息
INSERT INTO stock_info (stock_code, stock_name, market, industry, sector, list_date, total_share, float_share, status) VALUES
('600000', '浦发银行', 'SH', '银行', '金融', '1999-11-10', 2935208.00, 2935208.00, 0),
('600001', '邯郸钢铁', 'SH', '钢铁', '制造业', '1997-06-10', 1486555.00, 1486555.00, 0),
('600002', '齐鲁石化', 'SH', '化工', '制造业', '1998-04-08', 195000.00, 195000.00, 0),
('600003', 'ST东北高', 'SH', '交通', '运输', '1999-08-10', 121320.00, 121320.00, 1),
('600004', '白云机场', 'SH', '交通', '运输', '2003-04-28', 115700.00, 115700.00, 0),
('600005', '武钢股份', 'SH', '钢铁', '制造业', '1999-08-03', 783800.00, 783800.00, 0),
('600006', '东风汽车', 'SH', '汽车', '制造业', '1999-07-27', 200000.00, 200000.00, 0),
('600007', '中国国贸', 'SH', '房地产', '地产', '1999-03-12', 100728.00, 100728.00, 0),
('600008', '首创环保', 'SH', '环保', '环保', '2000-04-27', 538890.00, 538890.00, 0),
('600009', '上海机场', 'SH', '交通', '运输', '1998-02-18', 192696.00, 192696.00, 0),
('000001', '平安银行', 'SZ', '银行', '金融', '1991-04-03', 1940482.00, 1940482.00, 0),
('000002', '万科A', 'SZ', '房地产', '地产', '1991-01-29', 1103915.00, 1103915.00, 0),
('000004', '国华网安', 'SZ', '软件', '科技', '1991-01-14', 13825.00, 13825.00, 0),
('000005', 'ST星源', 'SZ', '环保', '环保', '1990-12-10', 89316.00, 89316.00, 1),
('000006', '深振业A', 'SZ', '房地产', '地产', '1992-04-27', 134995.00, 134995.00, 0);

-- 初始化日线行情数据（近30天）
INSERT INTO stock_daily (stock_code, trade_date, open_price, high_price, low_price, close_price, pre_close, change_pct, volume, amount, turnover_rate) VALUES
('600000', '2026-02-26', 10.50, 10.68, 10.42, 10.65, 10.48, 1.62, 1256800, 13360.00, 0.43),
('600000', '2026-02-25', 10.48, 10.55, 10.38, 10.48, 10.52, -0.38, 985600, 10320.00, 0.34),
('600000', '2026-02-24', 10.52, 10.68, 10.45, 10.52, 10.38, 1.35, 1123400, 11850.00, 0.38),
('600000', '2026-02-23', 10.38, 10.45, 10.28, 10.38, 10.42, -0.38, 876500, 9080.00, 0.30),
('600000', '2026-02-22', 10.42, 10.58, 10.35, 10.42, 10.28, 1.36, 1023500, 10680.00, 0.35),
('000001', '2026-02-26', 16.50, 16.85, 16.42, 16.78, 16.35, 2.63, 1856200, 31050.00, 0.96),
('000001', '2026-02-25', 16.35, 16.52, 16.18, 16.35, 16.28, 0.43, 1456800, 23780.00, 0.75),
('000001', '2026-02-24', 16.28, 16.45, 16.08, 16.28, 16.15, 0.80, 1234500, 20020.00, 0.64),
('000001', '2026-02-23', 16.15, 16.32, 16.02, 16.15, 16.08, 0.44, 1123600, 18120.00, 0.58),
('000001', '2026-02-22', 16.08, 16.25, 15.95, 16.08, 15.92, 1.01, 1345600, 21620.00, 0.69),
('000002', '2026-02-26', 12.80, 13.05, 12.72, 12.98, 12.65, 2.61, 2235600, 28850.00, 2.03),
('000002', '2026-02-25', 12.65, 12.82, 12.52, 12.65, 12.58, 0.56, 1876500, 23680.00, 1.70),
('000002', '2026-02-24', 12.58, 12.75, 12.42, 12.58, 12.45, 1.04, 1652800, 20780.00, 1.50),
('000002', '2026-02-23', 12.45, 12.62, 12.32, 12.45, 12.38, 0.57, 1456200, 18120.00, 1.32),
('000002', '2026-02-22', 12.38, 12.55, 12.25, 12.38, 12.22, 1.31, 1563500, 19350.00, 1.42);

-- 初始化交易策略
INSERT INTO trade_strategy (id, strategy_name, strategy_type, strategy_desc, params, status, user_id) VALUES
(1, '双均线策略', 'MA', '短期均线上穿长期均线买入，下穿卖出', '{"shortPeriod":5,"longPeriod":20}', 1, 1),
(2, 'MACD策略', 'MACD', 'MACD金叉买入，死叉卖出', '{"fastPeriod":12,"slowPeriod":26,"signalPeriod":9}', 1, 1),
(3, 'KDJ策略', 'KDJ', 'KDJ超卖买入，超买卖出', '{"n":9,"m1":3,"m2":3}', 0, 1),
(4, 'RSI策略', 'RSI', 'RSI低于30买入，高于70卖出', '{"period":14}', 1, 2),
(5, '布林带策略', 'BOLL', '价格触及下轨买入，触及上轨卖出', '{"period":20,"stdDev":2}', 1, 2);

-- 初始化模拟账户
INSERT INTO trade_account (id, account_name, account_type, initial_capital, available_cash, frozen_cash, total_asset, market_value, total_profit, total_profit_pct, user_id, status) VALUES
(1, '默认模拟账户', 1, 1000000.00, 500000.00, 0.00, 1250000.00, 750000.00, 250000.00, 25.00, 1, 0),
(2, '测试账户2', 1, 500000.00, 200000.00, 0.00, 480000.00, 280000.00, -20000.00, -4.00, 1, 0);

-- 初始化持仓记录
INSERT INTO trade_position (account_id, stock_code, stock_name, total_qty, available_qty, cost_price, current_price, market_value, profit_loss, profit_loss_pct, user_id) VALUES
(1, '600000', '浦发银行', 5000, 5000, 10.50, 10.65, 53250.00, 750.00, 1.43, 1),
(1, '000001', '平安银行', 3000, 3000, 15.80, 16.78, 50340.00, 2940.00, 6.20, 1),
(1, '000002', '万科A', 2000, 2000, 12.00, 12.98, 25960.00, 1960.00, 8.17, 1),
(2, '600000', '浦发银行', 2000, 2000, 10.80, 10.65, 21300.00, -300.00, -1.39, 1);

-- 初始化订单记录
INSERT INTO trade_order (order_no, stock_code, stock_name, direction, order_type, order_price, order_qty, filled_qty, filled_price, status, order_time, user_id, account_id) VALUES
('ORD202602260001', '600000', '浦发银行', 1, 1, 10.50, 1000, 1000, 10.48, 3, '2026-02-26 09:30:15', 1, 1),
('ORD202602260002', '000001', '平安银行', 2, 1, 16.00, 500, 0, 0.00, 1, '2026-02-26 09:35:22', 1, 1),
('ORD202602260003', '000002', '万科A', 1, 2, 0.00, 2000, 2000, 12.52, 3, '2026-02-26 10:15:08', 1, 1),
('ORD202602250001', '600000', '浦发银行', 1, 1, 10.48, 5000, 5000, 10.45, 3, '2026-02-25 14:20:30', 1, 1);

-- 初始化回测任务
INSERT INTO backtest_task (id, task_name, strategy_id, stock_codes, start_date, end_date, initial_capital, final_capital, total_return, annualized_return, max_drawdown, sharpe_ratio, win_rate, profit_loss_ratio, trade_count, status, user_id) VALUES
(1, '双均线策略回测', 1, '600000', '2025-01-01', '2025-12-31', 1000000.00, 1250000.00, 25.00, 25.00, 8.20, 1.85, 58.30, 1.50, 120, 2, 1),
(2, 'MACD策略回测', 2, '000001', '2025-01-01', '2025-12-31', 1000000.00, 1180000.00, 18.00, 18.00, 12.50, 1.32, 52.10, 1.30, 85, 2, 1),
(3, 'RSI策略回测', 4, '600004', '2025-06-01', '2025-12-31', 500000.00, 520000.00, 4.00, 8.00, 6.80, 0.95, 48.50, 1.10, 45, 2, 2);

-- 初始化智能体任务
INSERT INTO agent_task (id, task_name, agent_type, agent_config, trigger_type, cron_expression, status, result, start_time, end_time, user_id) VALUES
(1, '每日市场分析', 'DataAnalysisAgent', '{"market":"SH","period":"daily"}', 2, '0 0 9 * * ?', 0, NULL, NULL, NULL, 1),
(2, '策略信号生成', 'StrategyAgent', '{"strategyId":1,"stocks":["600000","000001"]}', 2, '0 30 15 * * ?', 2, '生成买入信号: 600000', '2026-02-25 15:30:00', '2026-02-25 15:30:05', 1),
(3, '风险监控', 'RiskAgent', '{"threshold":0.05}', 3, NULL, 2, '当前风险水平: 低', '2026-02-25 16:00:00', '2026-02-25 16:00:03', 1),
(4, '交易执行', 'TradeAgent', '{"accountId":1}', 1, NULL, 0, NULL, NULL, NULL, 1);
