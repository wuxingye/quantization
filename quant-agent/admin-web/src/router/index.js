import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: () => import('@/layout/index.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '首页', icon: 'HomeFilled' }
      },
      {
        path: 'market',
        name: 'Market',
        meta: { title: '数据管理', icon: 'DataLine' },
        children: [
          {
            path: 'stock',
            name: 'StockList',
            component: () => import('@/views/market/stock/index.vue'),
            meta: { title: '股票列表', icon: 'List' }
          },
          {
            path: 'quote',
            name: 'QuoteData',
            component: () => import('@/views/market/quote/index.vue'),
            meta: { title: '行情数据', icon: 'TrendCharts' }
          }
        ]
      },
      {
        path: 'strategy',
        name: 'Strategy',
        meta: { title: '策略管理', icon: 'Setting' },
        children: [
          {
            path: 'list',
            name: 'StrategyList',
            component: () => import('@/views/strategy/list/index.vue'),
            meta: { title: '策略列表', icon: 'List' }
          }
        ]
      },
      {
        path: 'backtest',
        name: 'Backtest',
        meta: { title: '回测管理', icon: 'Timer' },
        children: [
          {
            path: 'task',
            name: 'BacktestTask',
            component: () => import('@/views/backtest/task/index.vue'),
            meta: { title: '回测任务', icon: 'Document' }
          },
          {
            path: 'report',
            name: 'BacktestReport',
            component: () => import('@/views/backtest/report/index.vue'),
            meta: { title: '回测报告', icon: 'DataAnalysis' }
          }
        ]
      },
      {
        path: 'trade',
        name: 'Trade',
        meta: { title: '交易管理', icon: 'ShoppingCart' },
        children: [
          {
            path: 'simulate',
            name: 'SimulateTrade',
            component: () => import('@/views/trade/simulate/index.vue'),
            meta: { title: '模拟交易', icon: 'Coin' }
          },
          {
            path: 'order',
            name: 'OrderList',
            component: () => import('@/views/trade/order/index.vue'),
            meta: { title: '订单管理', icon: 'Tickets' }
          },
          {
            path: 'position',
            name: 'PositionList',
            component: () => import('@/views/trade/position/index.vue'),
            meta: { title: '持仓管理', icon: 'Briefcase' }
          }
        ]
      },
      {
        path: 'agent',
        name: 'Agent',
        meta: { title: '智能体管理', icon: 'Cpu' },
        children: [
          {
            path: 'config',
            name: 'AgentConfig',
            component: () => import('@/views/agent/config/index.vue'),
            meta: { title: 'Agent配置', icon: 'Setting' }
          },
          {
            path: 'task',
            name: 'AgentTask',
            component: () => import('@/views/agent/task/index.vue'),
            meta: { title: '任务调度', icon: 'Clock' }
          }
        ]
      },
      {
        path: 'system',
        name: 'System',
        meta: { title: '系统管理', icon: 'Tools' },
        children: [
          {
            path: 'user',
            name: 'UserList',
            component: () => import('@/views/system/user/index.vue'),
            meta: { title: '用户管理', icon: 'User' }
          },
          {
            path: 'role',
            name: 'RoleList',
            component: () => import('@/views/system/role/index.vue'),
            meta: { title: '角色管理', icon: 'UserFilled' }
          }
        ]
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 量化交易智能体` : '量化交易智能体'
  
  const token = localStorage.getItem('token')
  if (to.path !== '/login' && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router
