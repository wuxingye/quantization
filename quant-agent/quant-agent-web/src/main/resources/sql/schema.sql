-- 设置字符集
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;
SET character_set_connection=utf8mb4;

-- 删除所有表（按依赖顺序）
DROP TABLE IF EXISTS agent_decision;
DROP TABLE IF EXISTS agent_task;
DROP TABLE IF EXISTS backtest_trade;
DROP TABLE IF EXISTS backtest_task;
DROP TABLE IF EXISTS trade_position;
DROP TABLE IF EXISTS trade_order;
DROP TABLE IF EXISTS trade_account;
DROP TABLE IF EXISTS trade_strategy;
DROP TABLE IF EXISTS stock_daily;
DROP TABLE IF EXISTS stock_info;
DROP TABLE IF EXISTS sys_login_log;
DROP TABLE IF EXISTS sys_oper_log;
DROP TABLE IF EXISTS sys_role_dept;
DROP TABLE IF EXISTS sys_role_menu;
DROP TABLE IF EXISTS sys_user_role;
DROP TABLE IF EXISTS sys_menu;
DROP TABLE IF EXISTS sys_role;
DROP TABLE IF EXISTS sys_user;
DROP TABLE IF EXISTS sys_dept;

-- 部门表
CREATE TABLE sys_dept (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '部门ID',
    parent_id BIGINT DEFAULT 0 COMMENT '父部门ID',
    dept_name VARCHAR(50) NOT NULL COMMENT '部门名称',
    order_num INT DEFAULT 0 COMMENT '显示顺序',
    leader VARCHAR(20) COMMENT '负责人',
    phone VARCHAR(20) COMMENT '联系电话',
    email VARCHAR(50) COMMENT '邮箱',
    status TINYINT DEFAULT 0 COMMENT '部门状态（0正常 1停用）',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志（0存在 1删除）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门表';

-- 用户表
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    dept_id BIGINT COMMENT '部门ID',
    username VARCHAR(50) NOT NULL COMMENT '用户账号',
    nickname VARCHAR(50) COMMENT '用户昵称',
    email VARCHAR(100) COMMENT '用户邮箱',
    phone VARCHAR(20) COMMENT '手机号码',
    gender CHAR(1) DEFAULT '0' COMMENT '用户性别（0男 1女 2未知）',
    avatar VARCHAR(200) COMMENT '头像地址',
    password VARCHAR(100) DEFAULT '' COMMENT '密码',
    status TINYINT DEFAULT 0 COMMENT '帐号状态（0正常 1停用）',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志（0存在 1删除）',
    login_ip VARCHAR(128) COMMENT '最后登录IP',
    login_date DATETIME COMMENT '最后登录时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE INDEX uk_username (username),
    INDEX idx_dept_id (dept_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 角色表
DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '角色ID',
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
    role_key VARCHAR(100) NOT NULL COMMENT '角色权限字符串',
    role_sort INT DEFAULT 0 COMMENT '显示顺序',
    data_scope TINYINT DEFAULT 1 COMMENT '数据范围（1：全部数据权限 2：自定数据权限 3：本部门数据权限 4：本部门及以下数据权限）',
    status TINYINT DEFAULT 0 COMMENT '角色状态（0正常 1停用）',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志（0存在 1删除）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE INDEX uk_role_key (role_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 菜单表
DROP TABLE IF EXISTS sys_menu;
CREATE TABLE sys_menu (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '菜单ID',
    menu_name VARCHAR(50) NOT NULL COMMENT '菜单名称',
    parent_id BIGINT DEFAULT 0 COMMENT '父菜单ID',
    order_num INT DEFAULT 0 COMMENT '显示顺序',
    path VARCHAR(200) COMMENT '路由地址',
    component VARCHAR(200) COMMENT '组件路径',
    query VARCHAR(255) COMMENT '路由参数',
    route_name VARCHAR(50) COMMENT '路由名称',
    menu_type CHAR(1) DEFAULT '' COMMENT '菜单类型（M目录 C菜单 F按钮）',
    visible TINYINT DEFAULT 0 COMMENT '菜单状态（0显示 1隐藏）',
    status TINYINT DEFAULT 0 COMMENT '菜单状态（0正常 1停用）',
    perms VARCHAR(100) COMMENT '权限标识',
    icon VARCHAR(100) COMMENT '菜单图标',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志（0存在 1删除）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单权限表';

-- 用户角色关联表
DROP TABLE IF EXISTS sys_user_role;
CREATE TABLE sys_user_role (
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    PRIMARY KEY (user_id, role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户和角色关联表';

-- 角色菜单关联表
DROP TABLE IF EXISTS sys_role_menu;
CREATE TABLE sys_role_menu (
    role_id BIGINT NOT NULL COMMENT '角色ID',
    menu_id BIGINT NOT NULL COMMENT '菜单ID',
    PRIMARY KEY (role_id, menu_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色和菜单关联表';

-- 角色部门关联表
DROP TABLE IF EXISTS sys_role_dept;
CREATE TABLE sys_role_dept (
    role_id BIGINT NOT NULL COMMENT '角色ID',
    dept_id BIGINT NOT NULL COMMENT '部门ID',
    PRIMARY KEY (role_id, dept_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色和部门关联表';

-- 操作日志表
DROP TABLE IF EXISTS sys_oper_log;
CREATE TABLE sys_oper_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '日志主键',
    title VARCHAR(50) COMMENT '模块标题',
    business_type TINYINT DEFAULT 0 COMMENT '业务类型（0其它 1新增 2修改 3删除）',
    method VARCHAR(200) COMMENT '方法名称',
    request_method VARCHAR(10) COMMENT '请求方式',
    operator_name VARCHAR(50) COMMENT '操作人员',
    dept_name VARCHAR(50) COMMENT '部门名称',
    oper_url VARCHAR(255) COMMENT '请求URL',
    oper_ip VARCHAR(128) COMMENT '主机地址',
    oper_location VARCHAR(255) COMMENT '操作地点',
    oper_param TEXT COMMENT '请求参数',
    json_result TEXT COMMENT '返回参数',
    status TINYINT DEFAULT 0 COMMENT '操作状态（0正常 1异常）',
    error_msg TEXT COMMENT '错误消息',
    oper_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    cost_time BIGINT DEFAULT 0 COMMENT '消耗时间',
    INDEX idx_oper_time (oper_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志记录';

-- 登录日志表
DROP TABLE IF EXISTS sys_login_log;
CREATE TABLE sys_login_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '访问ID',
    username VARCHAR(50) COMMENT '用户账号',
    ipaddr VARCHAR(128) COMMENT '登录IP地址',
    login_location VARCHAR(255) COMMENT '登录地点',
    browser VARCHAR(50) COMMENT '浏览器类型',
    os VARCHAR(50) COMMENT '操作系统',
    status TINYINT DEFAULT 0 COMMENT '登录状态（0成功 1失败）',
    msg VARCHAR(255) COMMENT '提示消息',
    login_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '访问时间',
    INDEX idx_login_time (login_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统访问记录';

-- 股票基本信息表
DROP TABLE IF EXISTS stock_info;
CREATE TABLE stock_info (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    stock_code VARCHAR(20) NOT NULL COMMENT '股票代码',
    stock_name VARCHAR(50) NOT NULL COMMENT '股票名称',
    market VARCHAR(10) COMMENT '市场（SH上海 SZ深圳）',
    industry VARCHAR(50) COMMENT '所属行业',
    sector VARCHAR(50) COMMENT '所属板块',
    list_date DATE COMMENT '上市日期',
    total_share DECIMAL(20, 4) COMMENT '总股本(万股)',
    float_share DECIMAL(20, 4) COMMENT '流通股本(万股)',
    status TINYINT DEFAULT 0 COMMENT '状态（0正常 1停牌 2退市）',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE INDEX uk_stock_code (stock_code),
    INDEX idx_market (market),
    INDEX idx_industry (industry)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='股票基本信息表';

-- 日线行情数据表
DROP TABLE IF EXISTS stock_daily;
CREATE TABLE stock_daily (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    stock_code VARCHAR(20) NOT NULL COMMENT '股票代码',
    trade_date DATE NOT NULL COMMENT '交易日期',
    open_price DECIMAL(10, 3) COMMENT '开盘价',
    high_price DECIMAL(10, 3) COMMENT '最高价',
    low_price DECIMAL(10, 3) COMMENT '最低价',
    close_price DECIMAL(10, 3) COMMENT '收盘价',
    pre_close DECIMAL(10, 3) COMMENT '昨收价',
    change_pct DECIMAL(10, 4) COMMENT '涨跌幅(%)',
    change_amt DECIMAL(10, 3) COMMENT '涨跌额',
    volume DECIMAL(20, 2) COMMENT '成交量(手)',
    amount DECIMAL(20, 4) COMMENT '成交额(万元)',
    turnover_rate DECIMAL(10, 4) COMMENT '换手率(%)',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE INDEX uk_code_date (stock_code, trade_date),
    INDEX idx_trade_date (trade_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='日线行情数据表';

-- 交易策略配置表
DROP TABLE IF EXISTS trade_strategy;
CREATE TABLE trade_strategy (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    strategy_name VARCHAR(100) NOT NULL COMMENT '策略名称',
    strategy_type VARCHAR(50) COMMENT '策略类型',
    strategy_desc VARCHAR(500) COMMENT '策略描述',
    params JSON COMMENT '策略参数',
    status TINYINT DEFAULT 0 COMMENT '状态（0停用 1启用）',
    user_id BIGINT COMMENT '创建用户ID',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id),
    INDEX idx_strategy_type (strategy_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='交易策略配置表';

-- 交易订单表
DROP TABLE IF EXISTS trade_order;
CREATE TABLE trade_order (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    order_no VARCHAR(50) NOT NULL COMMENT '订单编号',
    strategy_id BIGINT COMMENT '策略ID',
    stock_code VARCHAR(20) NOT NULL COMMENT '股票代码',
    stock_name VARCHAR(50) COMMENT '股票名称',
    direction TINYINT NOT NULL COMMENT '交易方向（1买入 2卖出）',
    order_type TINYINT DEFAULT 1 COMMENT '订单类型（1限价 2市价）',
    order_price DECIMAL(10, 3) COMMENT '委托价格',
    order_qty INT COMMENT '委托数量',
    filled_qty INT DEFAULT 0 COMMENT '成交数量',
    filled_price DECIMAL(10, 3) COMMENT '成交均价',
    filled_amt DECIMAL(20, 4) COMMENT '成交金额',
    commission DECIMAL(10, 4) COMMENT '手续费',
    status TINYINT DEFAULT 0 COMMENT '订单状态（0待提交 1已提交 2部分成交 3全部成交 4已撤单 5已拒绝）',
    order_time DATETIME COMMENT '委托时间',
    filled_time DATETIME COMMENT '成交时间',
    user_id BIGINT COMMENT '用户ID',
    account_id BIGINT COMMENT '账户ID',
    remark VARCHAR(500) COMMENT '备注',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE INDEX uk_order_no (order_no),
    INDEX idx_stock_code (stock_code),
    INDEX idx_user_id (user_id),
    INDEX idx_order_time (order_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='交易订单表';

-- 持仓记录表
DROP TABLE IF EXISTS trade_position;
CREATE TABLE trade_position (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    account_id BIGINT NOT NULL COMMENT '账户ID',
    stock_code VARCHAR(20) NOT NULL COMMENT '股票代码',
    stock_name VARCHAR(50) COMMENT '股票名称',
    total_qty INT DEFAULT 0 COMMENT '持仓数量',
    available_qty INT DEFAULT 0 COMMENT '可用数量',
    cost_price DECIMAL(10, 3) COMMENT '成本价',
    current_price DECIMAL(10, 3) COMMENT '当前价',
    market_value DECIMAL(20, 4) COMMENT '市值',
    profit_loss DECIMAL(20, 4) COMMENT '盈亏',
    profit_loss_pct DECIMAL(10, 4) COMMENT '盈亏比例(%)',
    user_id BIGINT COMMENT '用户ID',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE INDEX uk_account_stock (account_id, stock_code),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='持仓记录表';

-- 模拟账户表
DROP TABLE IF EXISTS trade_account;
CREATE TABLE trade_account (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    account_name VARCHAR(100) NOT NULL COMMENT '账户名称',
    account_type TINYINT DEFAULT 1 COMMENT '账户类型（1模拟 2实盘）',
    initial_capital DECIMAL(20, 4) COMMENT '初始资金',
    available_cash DECIMAL(20, 4) COMMENT '可用资金',
    frozen_cash DECIMAL(20, 4) COMMENT '冻结资金',
    total_asset DECIMAL(20, 4) COMMENT '总资产',
    market_value DECIMAL(20, 4) COMMENT '持仓市值',
    total_profit DECIMAL(20, 4) COMMENT '总盈亏',
    total_profit_pct DECIMAL(10, 4) COMMENT '总收益率(%)',
    user_id BIGINT COMMENT '用户ID',
    status TINYINT DEFAULT 0 COMMENT '状态（0正常 1停用）',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='模拟账户表';

-- 回测任务表
DROP TABLE IF EXISTS backtest_task;
CREATE TABLE backtest_task (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    task_name VARCHAR(100) NOT NULL COMMENT '任务名称',
    strategy_id BIGINT NOT NULL COMMENT '策略ID',
    stock_codes VARCHAR(1000) COMMENT '股票代码(逗号分隔)',
    start_date DATE COMMENT '开始日期',
    end_date DATE COMMENT '结束日期',
    initial_capital DECIMAL(20, 4) COMMENT '初始资金',
    final_capital DECIMAL(20, 4) COMMENT '最终资金',
    total_return DECIMAL(10, 4) COMMENT '总收益率(%)',
    annualized_return DECIMAL(10, 4) COMMENT '年化收益率(%)',
    max_drawdown DECIMAL(10, 4) COMMENT '最大回撤(%)',
    sharpe_ratio DECIMAL(10, 4) COMMENT '夏普比率',
    win_rate DECIMAL(10, 4) COMMENT '胜率(%)',
    profit_loss_ratio DECIMAL(10, 4) COMMENT '盈亏比',
    trade_count INT COMMENT '交易次数',
    status TINYINT DEFAULT 0 COMMENT '状态（0待执行 1执行中 2已完成 3失败）',
    user_id BIGINT COMMENT '用户ID',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_strategy_id (strategy_id),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='回测任务表';

-- 回测交易记录表
DROP TABLE IF EXISTS backtest_trade;
CREATE TABLE backtest_trade (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    task_id BIGINT NOT NULL COMMENT '回测任务ID',
    stock_code VARCHAR(20) NOT NULL COMMENT '股票代码',
    stock_name VARCHAR(50) COMMENT '股票名称',
    direction TINYINT NOT NULL COMMENT '交易方向（1买入 2卖出）',
    trade_price DECIMAL(10, 3) COMMENT '成交价格',
    trade_qty INT COMMENT '成交数量',
    trade_amt DECIMAL(20, 4) COMMENT '成交金额',
    profit_loss DECIMAL(20, 4) COMMENT '盈亏',
    trade_time DATETIME COMMENT '交易时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_task_id (task_id),
    INDEX idx_stock_code (stock_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='回测交易记录表';

-- 智能体任务表
DROP TABLE IF EXISTS agent_task;
CREATE TABLE agent_task (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    task_name VARCHAR(100) NOT NULL COMMENT '任务名称',
    agent_type VARCHAR(50) NOT NULL COMMENT '智能体类型',
    agent_config JSON COMMENT '智能体配置',
    trigger_type TINYINT DEFAULT 1 COMMENT '触发类型（1手动 2定时 3事件）',
    cron_expression VARCHAR(50) COMMENT 'Cron表达式',
    status TINYINT DEFAULT 0 COMMENT '状态（0待执行 1执行中 2已完成 3失败）',
    result TEXT COMMENT '执行结果',
    start_time DATETIME COMMENT '开始时间',
    end_time DATETIME COMMENT '结束时间',
    user_id BIGINT COMMENT '用户ID',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_agent_type (agent_type),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='智能体任务表';

-- 智能体决策记录表
DROP TABLE IF EXISTS agent_decision;
CREATE TABLE agent_decision (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    task_id BIGINT COMMENT '任务ID',
    agent_name VARCHAR(50) COMMENT '智能体名称',
    decision_type VARCHAR(50) COMMENT '决策类型',
    input_data TEXT COMMENT '输入数据',
    reasoning TEXT COMMENT '推理过程',
    decision_result TEXT COMMENT '决策结果',
    confidence DECIMAL(5, 4) COMMENT '置信度',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_task_id (task_id),
    INDEX idx_agent_name (agent_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='智能体决策记录表';
