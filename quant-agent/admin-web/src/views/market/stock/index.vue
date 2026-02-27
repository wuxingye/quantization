<template>
  <div class="stock-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>股票列表</span>
          <div class="header-actions">
            <el-select v-model="queryParams.market" placeholder="选择市场" clearable style="width: 120px; margin-right: 10px">
              <el-option label="上海" value="SH" />
              <el-option label="深圳" value="SZ" />
            </el-select>
            <el-input v-model="queryParams.keyword" placeholder="股票代码/名称" clearable style="width: 200px; margin-right: 10px" @keyup.enter="handleQuery" />
            <el-button type="primary" @click="handleQuery">查询</el-button>
            <el-button type="success" @click="handleSync">同步股票</el-button>
          </div>
        </div>
      </template>
      <el-table :data="stockList" v-loading="loading" border stripe>
        <el-table-column prop="stockCode" label="股票代码" width="120" />
        <el-table-column prop="stockName" label="股票名称" width="150" />
        <el-table-column prop="market" label="市场" width="80">
          <template #default="{ row }">
            <el-tag :type="row.market === 'SH' ? 'danger' : 'success'">{{ row.market }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="industry" label="行业" width="120" />
        <el-table-column prop="sector" label="板块" width="120" />
        <el-table-column prop="listDate" label="上市日期" width="120" />
        <el-table-column prop="totalShare" label="总股本(万股)" width="120" />
        <el-table-column prop="floatShare" label="流通股本(万股)" width="120" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'success' : 'danger'">{{ row.status === 0 ? '正常' : '停牌' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleViewKline(row)">查看行情</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="klineDialogVisible" title="行情数据" width="80%">
      <el-form :inline="true" :model="klineParams" style="margin-bottom: 15px">
        <el-form-item label="开始日期">
          <el-date-picker v-model="klineParams.startDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="结束日期">
          <el-date-picker v-model="klineParams.endDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQueryKline">查询</el-button>
        </el-form-item>
      </el-form>
      <div ref="chartRef" style="height: 400px"></div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { getStockList, syncStockList, getDailyKline } from '@/api/market'
import * as echarts from 'echarts'

const loading = ref(false)
const stockList = ref([])
const queryParams = reactive({
  market: '',
  keyword: ''
})

const klineDialogVisible = ref(false)
const klineParams = reactive({
  stockCode: '',
  stockName: '',
  startDate: '',
  endDate: ''
})
const chartRef = ref(null)
let chartInstance = null

const handleQuery = async () => {
  loading.value = true
  try {
    const res = await getStockList(queryParams)
    stockList.value = res || []
  } catch (error) {
    console.error('获取股票列表失败:', error)
    ElMessage.error('获取股票列表失败')
  } finally {
    loading.value = false
  }
}

const handleSync = async () => {
  if (!queryParams.market) {
    ElMessage.warning('请选择要同步的市场')
    return
  }
  loading.value = true
  try {
    await syncStockList(queryParams.market)
    ElMessage.success('同步成功')
    handleQuery()
  } catch (error) {
    console.error('同步股票失败:', error)
    ElMessage.error('同步失败')
  } finally {
    loading.value = false
  }
}

const handleViewKline = async (row) => {
  klineParams.stockCode = row.stockCode
  klineParams.stockName = row.stockName
  const today = new Date()
  const threeMonthsAgo = new Date(today.getFullYear(), today.getMonth() - 3, today.getDate())
  klineParams.endDate = today.toISOString().split('T')[0]
  klineParams.startDate = threeMonthsAgo.toISOString().split('T')[0]
  klineDialogVisible.value = true
  await nextTick()
  handleQueryKline()
}

const handleQueryKline = async () => {
  try {
    const res = await getDailyKline({
      stockCode: klineParams.stockCode,
      startDate: klineParams.startDate,
      endDate: klineParams.endDate
    })
    const data = res || []
    if (data.length === 0) {
      ElMessage.warning('暂无行情数据')
      return
    }
    renderChart(data)
  } catch (error) {
    console.error('获取行情数据失败:', error)
    ElMessage.error('获取行情数据失败')
  }
}

const renderChart = (data) => {
  if (chartInstance) {
    chartInstance.dispose()
  }
  chartInstance = echarts.init(chartRef.value)
  
  const dates = data.map(item => item.tradeDate)
  const klineData = data.map(item => [item.openPrice, item.closePrice, item.lowPrice, item.highPrice])
  const volumes = data.map(item => item.volume)

  const option = {
    title: {
      text: `${klineParams.stockName} (${klineParams.stockCode})`
    },
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'cross' }
    },
    legend: {
      data: ['K线', '成交量']
    },
    grid: [
      { left: '10%', right: '8%', height: '50%' },
      { left: '10%', right: '8%', top: '70%', height: '16%' }
    ],
    xAxis: [
      { type: 'category', data: dates, gridIndex: 0 },
      { type: 'category', data: dates, gridIndex: 1 }
    ],
    yAxis: [
      { scale: true, gridIndex: 0 },
      { scale: true, gridIndex: 1, splitLine: { show: false } }
    ],
    dataZoom: [
      { type: 'inside', xAxisIndex: [0, 1], start: 50, end: 100 },
      { show: true, xAxisIndex: [0, 1], type: 'slider', top: '90%', start: 50, end: 100 }
    ],
    series: [
      {
        name: 'K线',
        type: 'candlestick',
        data: klineData,
        itemStyle: {
          color: '#ef232a',
          color0: '#14b143',
          borderColor: '#ef232a',
          borderColor0: '#14b143'
        }
      },
      {
        name: '成交量',
        type: 'bar',
        xAxisIndex: 1,
        yAxisIndex: 1,
        data: volumes
      }
    ]
  }
  chartInstance.setOption(option)
}

onMounted(() => {
  handleQuery()
})
</script>

<style scoped>
.stock-list {
  padding: 20px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.header-actions {
  display: flex;
  align-items: center;
}
</style>
