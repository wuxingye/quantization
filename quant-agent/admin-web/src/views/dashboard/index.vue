<template>
  <div class="dashboard-container">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #409eff">
              <el-icon :size="30"><Wallet /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ formatMoney(accountInfo.totalAsset) }}</div>
              <div class="stat-label">总资产</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" :style="{ background: todayProfit >= 0 ? '#67c23a' : '#f56c6c' }">
              <el-icon :size="30"><TrendCharts /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value" :class="{ 'profit-up': todayProfit >= 0, 'profit-down': todayProfit < 0 }">
                {{ todayProfit >= 0 ? '+' : '' }}{{ todayProfit.toFixed(2) }}%
              </div>
              <div class="stat-label">今日收益</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" :style="{ background: totalProfit >= 0 ? '#67c23a' : '#f56c6c' }">
              <el-icon :size="30"><DataLine /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value" :class="{ 'profit-up': totalProfit >= 0, 'profit-down': totalProfit < 0 }">
                {{ totalProfit >= 0 ? '+' : '' }}{{ totalProfit.toFixed(2) }}%
              </div>
              <div class="stat-label">累计收益</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #e6a23c">
              <el-icon :size="30"><Document /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ strategyCount }}</div>
              <div class="stat-label">运行策略</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="16">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>资金曲线</span>
            </div>
          </template>
          <div ref="equityChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>持仓分布</span>
            </div>
          </template>
          <div ref="positionChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>Agent运行状态</span>
            </div>
          </template>
          <el-table :data="agentList" style="width: 100%">
            <el-table-column prop="name" label="Agent名称" />
            <el-table-column prop="status" label="状态">
              <template #default="{ row }">
                <el-tag :type="row.status === 'running' ? 'success' : 'info'">
                  {{ row.status === 'running' ? '运行中' : '待机' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="lastTime" label="最后执行时间" />
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>最近交易</span>
            </div>
          </template>
          <el-table :data="recentTrades" style="width: 100%">
            <el-table-column prop="stockCode" label="股票代码" width="100" />
            <el-table-column prop="stockName" label="股票名称" width="100" />
            <el-table-column prop="direction" label="方向" width="60">
              <template #default="{ row }">
                <el-tag :type="row.direction === 1 ? 'danger' : 'success'" size="small">
                  {{ row.direction === 1 ? '买入' : '卖出' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="price" label="价格" width="80" />
            <el-table-column prop="quantity" label="数量" width="80" />
            <el-table-column prop="time" label="时间" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import * as echarts from 'echarts'

const equityChartRef = ref(null)
const positionChartRef = ref(null)

const accountInfo = ref({
  totalAsset: 1000000,
  availableCash: 800000,
  marketValue: 200000
})

const todayProfit = ref(2.35)
const totalProfit = ref(45.67)
const strategyCount = ref(5)

const agentList = ref([
  { name: '市场分析Agent', status: 'running', lastTime: '2024-01-15 10:30:00' },
  { name: '策略制定Agent', status: 'running', lastTime: '2024-01-15 10:30:00' },
  { name: '风险管理Agent', status: 'idle', lastTime: '2024-01-15 09:00:00' },
  { name: '交易执行Agent', status: 'idle', lastTime: '2024-01-14 15:00:00' }
])

const recentTrades = ref([
  { stockCode: '600519', stockName: '贵州茅台', direction: 1, price: 1850, quantity: 100, time: '2024-01-15 09:35' },
  { stockCode: '000858', stockName: '五粮液', direction: 2, price: 165, quantity: 500, time: '2024-01-14 14:50' },
  { stockCode: '000001', stockName: '平安银行', direction: 1, price: 12.5, quantity: 2000, time: '2024-01-14 10:20' }
])

const formatMoney = (value) => {
  if (value >= 10000) {
    return (value / 10000).toFixed(2) + '万'
  }
  return value.toFixed(2)
}

const initEquityChart = () => {
  const chart = echarts.init(equityChartRef.value)
  
  const dates = []
  const values = []
  for (let i = 30; i >= 0; i--) {
    const date = new Date()
    date.setDate(date.getDate() - i)
    dates.push(date.toLocaleDateString())
    values.push((1000000 + Math.random() * 100000 - 50000).toFixed(0))
  }

  const option = {
    tooltip: {
      trigger: 'axis'
    },
    xAxis: {
      type: 'category',
      data: dates,
      axisLabel: {
        rotate: 45
      }
    },
    yAxis: {
      type: 'value',
      axisLabel: {
        formatter: '{value}'
      }
    },
    series: [{
      data: values,
      type: 'line',
      smooth: true,
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(64, 158, 255, 0.5)' },
          { offset: 1, color: 'rgba(64, 158, 255, 0.1)' }
        ])
      },
      lineStyle: {
        color: '#409eff'
      }
    }]
  }

  chart.setOption(option)
  window.addEventListener('resize', () => chart.resize())
}

const initPositionChart = () => {
  const chart = echarts.init(positionChartRef.value)

  const option = {
    tooltip: {
      trigger: 'item'
    },
    legend: {
      orient: 'vertical',
      left: 'left'
    },
    series: [{
      type: 'pie',
      radius: '50%',
      data: [
        { value: 1048, name: '贵州茅台' },
        { value: 735, name: '五粮液' },
        { value: 580, name: '宁德时代' },
        { value: 484, name: '中国平安' },
        { value: 300, name: '招商银行' }
      ],
      emphasis: {
        itemStyle: {
          shadowBlur: 10,
          shadowOffsetX: 0,
          shadowColor: 'rgba(0, 0, 0, 0.5)'
        }
      }
    }]
  }

  chart.setOption(option)
  window.addEventListener('resize', () => chart.resize())
}

onMounted(() => {
  initEquityChart()
  initPositionChart()
})
</script>

<style lang="scss" scoped>
.dashboard-container {
  .stat-card {
    .stat-content {
      display: flex;
      align-items: center;

      .stat-icon {
        width: 60px;
        height: 60px;
        border-radius: 8px;
        display: flex;
        align-items: center;
        justify-content: center;
        color: #fff;
      }

      .stat-info {
        margin-left: 15px;

        .stat-value {
          font-size: 24px;
          font-weight: bold;
          color: #333;

          &.profit-up {
            color: #67c23a;
          }

          &.profit-down {
            color: #f56c6c;
          }
        }

        .stat-label {
          font-size: 14px;
          color: #999;
          margin-top: 5px;
        }
      }
    }
  }

  .chart-container {
    height: 300px;
  }

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>
