<template>
  <div class="backtest-task-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>创建回测任务</span>
        </div>
      </template>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="策略类型" prop="strategyId">
              <el-select v-model="form.strategyId" placeholder="请选择策略" style="width: 100%">
                <el-option label="双均线策略" :value="1" />
                <el-option label="均线交叉策略" :value="2" />
                <el-option label="RSI策略" :value="3" />
                <el-option label="MACD策略" :value="4" />
                <el-option label="布林带策略" :value="5" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="股票代码" prop="stockCode">
              <el-input v-model="form.stockCode" placeholder="请输入股票代码，如：600519" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="开始日期" prop="startDate">
              <el-date-picker
                v-model="form.startDate"
                type="date"
                placeholder="选择开始日期"
                value-format="YYYY-MM-DD"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束日期" prop="endDate">
              <el-date-picker
                v-model="form.endDate"
                type="date"
                placeholder="选择结束日期"
                value-format="YYYY-MM-DD"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="初始资金" prop="initialCapital">
              <el-input-number
                v-model="form.initialCapital"
                :min="10000"
                :max="100000000"
                :step="10000"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item>
          <el-button type="primary" :loading="loading" @click="handleRunBacktest">
            开始回测
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card v-if="report" style="margin-top: 20px">
      <template #header>
        <div class="card-header">
          <span>回测报告</span>
          <el-button type="primary" size="small" @click="exportReport">导出报告</el-button>
        </div>
      </template>
      
      <el-row :gutter="20">
        <el-col :span="6">
          <div class="metric-card">
            <div class="metric-label">累计收益率</div>
            <div class="metric-value" :class="{ 'profit-up': report.totalReturn >= 0, 'profit-down': report.totalReturn < 0 }">
              {{ report.totalReturn >= 0 ? '+' : '' }}{{ report.totalReturn?.toFixed(2) }}%
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="metric-card">
            <div class="metric-label">年化收益率</div>
            <div class="metric-value" :class="{ 'profit-up': report.annualizedReturn >= 0, 'profit-down': report.annualizedReturn < 0 }">
              {{ report.annualizedReturn >= 0 ? '+' : '' }}{{ report.annualizedReturn?.toFixed(2) }}%
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="metric-card">
            <div class="metric-label">最大回撤</div>
            <div class="metric-value profit-down">
              -{{ (report.maxDrawdown * 100)?.toFixed(2) }}%
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="metric-card">
            <div class="metric-label">交易次数</div>
            <div class="metric-value">{{ report.tradeCount }}</div>
          </div>
        </el-col>
      </el-row>

      <el-row :gutter="20" style="margin-top: 20px">
        <el-col :span="6">
          <div class="metric-card">
            <div class="metric-label">胜率</div>
            <div class="metric-value">{{ report.winRate?.toFixed(2) }}%</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="metric-card">
            <div class="metric-label">盈亏比</div>
            <div class="metric-value">{{ report.profitLossRatio?.toFixed(2) }}</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="metric-card">
            <div class="metric-label">初始资金</div>
            <div class="metric-value">{{ formatMoney(report.initialCapital) }}</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="metric-card">
            <div class="metric-label">最终资金</div>
            <div class="metric-value">{{ formatMoney(report.finalCapital) }}</div>
          </div>
        </el-col>
      </el-row>

      <div style="margin-top: 20px">
        <div class="chart-title">收益曲线</div>
        <div ref="equityChartRef" class="chart-container"></div>
      </div>

      <div style="margin-top: 20px">
        <div class="chart-title">交易明细</div>
        <el-table :data="report.trades" style="width: 100%" max-height="300">
          <el-table-column prop="tradeDate" label="交易日期" width="120" />
          <el-table-column prop="stockCode" label="股票代码" width="100" />
          <el-table-column prop="direction" label="方向" width="80">
            <template #default="{ row }">
              <el-tag :type="row.direction === 1 ? 'danger' : 'success'" size="small">
                {{ row.direction === 1 ? '买入' : '卖出' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="tradePrice" label="价格" width="100" />
          <el-table-column prop="tradeQty" label="数量" width="80" />
          <el-table-column prop="tradeAmt" label="金额" width="120" />
          <el-table-column prop="reason" label="原因" />
        </el-table>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { runBacktest } from '@/api/backtest'

const formRef = ref(null)
const equityChartRef = ref(null)
const loading = ref(false)
const report = ref(null)

const form = reactive({
  strategyId: 1,
  stockCode: '600519',
  startDate: '2023-01-01',
  endDate: '2023-12-31',
  initialCapital: 1000000
})

const rules = {
  strategyId: [{ required: true, message: '请选择策略', trigger: 'change' }],
  stockCode: [{ required: true, message: '请输入股票代码', trigger: 'blur' }],
  startDate: [{ required: true, message: '请选择开始日期', trigger: 'change' }],
  endDate: [{ required: true, message: '请选择结束日期', trigger: 'change' }],
  initialCapital: [{ required: true, message: '请输入初始资金', trigger: 'blur' }]
}

const formatMoney = (value) => {
  if (!value) return '0'
  if (value >= 10000) {
    return (value / 10000).toFixed(2) + '万'
  }
  return value.toFixed(2)
}

const handleRunBacktest = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    const res = await runBacktest(form)
    report.value = res
    ElMessage.success('回测完成')
    
    await nextTick()
    initEquityChart()
  } catch (error) {
    console.error('回测失败:', error)
  } finally {
    loading.value = false
  }
}

const initEquityChart = () => {
  if (!report.value || !equityChartRef.value) return
  
  const chart = echarts.init(equityChartRef.value)
  
  const option = {
    tooltip: {
      trigger: 'axis'
    },
    xAxis: {
      type: 'category',
      data: report.value.dates || [],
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
      data: report.value.equityCurve || [],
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

const exportReport = () => {
  ElMessage.info('导出功能开发中...')
}
</script>

<style lang="scss" scoped>
.backtest-task-container {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .metric-card {
    text-align: center;
    padding: 20px;
    background: #f5f7fa;
    border-radius: 8px;

    .metric-label {
      font-size: 14px;
      color: #909399;
      margin-bottom: 10px;
    }

    .metric-value {
      font-size: 24px;
      font-weight: bold;
      color: #303133;

      &.profit-up {
        color: #67c23a;
      }

      &.profit-down {
        color: #f56c6c;
      }
    }
  }

  .chart-title {
    font-size: 16px;
    font-weight: bold;
    margin-bottom: 15px;
  }

  .chart-container {
    height: 300px;
  }
}
</style>
