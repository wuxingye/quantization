<template>
  <div class="quote-data">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>行情数据</span>
          <div class="header-actions">
            <el-input v-model="queryParams.stockCode" placeholder="股票代码" clearable style="width: 150px; margin-right: 10px" />
            <el-date-picker v-model="queryParams.startDate" type="date" placeholder="开始日期" value-format="YYYY-MM-DD" style="margin-right: 10px" />
            <el-date-picker v-model="queryParams.endDate" type="date" placeholder="结束日期" value-format="YYYY-MM-DD" style="margin-right: 10px" />
            <el-button type="primary" @click="handleQuery">查询</el-button>
            <el-button type="success" @click="handleSync">同步数据</el-button>
          </div>
        </div>
      </template>
      <el-table :data="quoteList" v-loading="loading" border stripe max-height="400">
        <el-table-column prop="stockCode" label="股票代码" width="120" />
        <el-table-column prop="tradeDate" label="交易日期" width="120" />
        <el-table-column prop="openPrice" label="开盘价" width="100" />
        <el-table-column prop="highPrice" label="最高价" width="100" />
        <el-table-column prop="lowPrice" label="最低价" width="100" />
        <el-table-column prop="closePrice" label="收盘价" width="100" />
        <el-table-column prop="preClose" label="昨收价" width="100" />
        <el-table-column prop="changePct" label="涨跌幅(%)" width="100">
          <template #default="{ row }">
            <span :style="{ color: row.changePct >= 0 ? 'red' : 'green' }">
              {{ row.changePct ? (row.changePct >= 0 ? '+' : '') + row.changePct.toFixed(2) : '-' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="volume" label="成交量(手)" width="120" />
        <el-table-column prop="amount" label="成交额(万)" width="120" />
        <el-table-column prop="turnoverRate" label="换手率(%)" width="100" />
      </el-table>
    </el-card>
    <div ref="chartRef" style="height: 500px; margin-top: 20px"></div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { getDailyKline, syncDailyKline } from '@/api/market'
import * as echarts from 'echarts'

const loading = ref(false)
const quoteList = ref([])
const queryParams = reactive({ stockCode: '', startDate: '', endDate: '' })
const chartRef = ref(null)
let chartInstance = null

const handleQuery = async () => {
  if (!queryParams.stockCode) { ElMessage.warning('请输入股票代码'); return }
  loading.value = true
  try {
    const res = await getDailyKline(queryParams)
    quoteList.value = res || []
    if (quoteList.value.length > 0) { await nextTick(); renderChart(quoteList.value) }
    else { ElMessage.warning('暂无行情数据') }
  } catch (error) { console.error('获取行情数据失败:', error); ElMessage.error('获取行情数据失败') }
  finally { loading.value = false }
}

const handleSync = async () => {
  if (!queryParams.stockCode) { ElMessage.warning('请输入股票代码'); return }
  if (!queryParams.startDate || !queryParams.endDate) { ElMessage.warning('请选择日期范围'); return }
  loading.value = true
  try { await syncDailyKline(queryParams.stockCode, queryParams.startDate, queryParams.endDate); ElMessage.success('同步成功'); handleQuery() }
  catch (error) { console.error('同步数据失败:', error); ElMessage.error('同步失败') }
  finally { loading.value = false }
}

const renderChart = (data) => {
  if (chartInstance) chartInstance.dispose()
  chartInstance = echarts.init(chartRef.value)
  const dates = data.map(item => item.tradeDate)
  const klineData = data.map(item => [item.openPrice, item.closePrice, item.lowPrice, item.highPrice])
  const volumes = data.map(item => ({ value: item.volume, itemStyle: { color: item.closePrice >= item.preClose ? '#ef232a' : '#14b143' } }))
  const ma5 = calculateMA(5, data), ma10 = calculateMA(10, data), ma20 = calculateMA(20, data)
  chartInstance.setOption({
    title: { text: `${queryParams.stockCode} 行情走势` },
    tooltip: { trigger: 'axis', axisPointer: { type: 'cross' } },
    legend: { data: ['K线', 'MA5', 'MA10', 'MA20', '成交量'] },
    grid: [{ left: '10%', right: '8%', height: '50%' }, { left: '10%', right: '8%', top: '70%', height: '16%' }],
    xAxis: [{ type: 'category', data: dates, gridIndex: 0 }, { type: 'category', data: dates, gridIndex: 1 }],
    yAxis: [{ scale: true, gridIndex: 0 }, { scale: true, gridIndex: 1, splitLine: { show: false } }],
    dataZoom: [{ type: 'inside', xAxisIndex: [0, 1], start: 50, end: 100 }, { show: true, xAxisIndex: [0, 1], type: 'slider', top: '90%', start: 50, end: 100 }],
    series: [
      { name: 'K线', type: 'candlestick', data: klineData, itemStyle: { color: '#ef232a', color0: '#14b143', borderColor: '#ef232a', borderColor0: '#14b143' } },
      { name: 'MA5', type: 'line', data: ma5, smooth: true, lineStyle: { width: 1 }, showSymbol: false },
      { name: 'MA10', type: 'line', data: ma10, smooth: true, lineStyle: { width: 1 }, showSymbol: false },
      { name: 'MA20', type: 'line', data: ma20, smooth: true, lineStyle: { width: 1 }, showSymbol: false },
      { name: '成交量', type: 'bar', xAxisIndex: 1, yAxisIndex: 1, data: volumes }
    ]
  })
}

const calculateMA = (dayCount, data) => {
  const result = []
  for (let i = 0; i < data.length; i++) {
    if (i < dayCount) { result.push('-'); continue }
    let sum = 0
    for (let j = 0; j < dayCount; j++) sum += data[i - j].closePrice
    result.push((sum / dayCount).toFixed(2))
  }
  return result
}

onMounted(() => {
  const today = new Date()
  const threeMonthsAgo = new Date(today.getFullYear(), today.getMonth() - 3, today.getDate())
  queryParams.endDate = today.toISOString().split('T')[0]
  queryParams.startDate = threeMonthsAgo.toISOString().split('T')[0]
  queryParams.stockCode = '600000'
})
</script>

<style scoped>
.quote-data { padding: 20px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.header-actions { display: flex; align-items: center; }
</style>
