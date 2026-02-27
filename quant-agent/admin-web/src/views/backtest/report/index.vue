<template>
  <div class="backtest-report">
    <el-card><template #header><span>回测报告</span></template>
      <el-table :data="reportList" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="taskName" label="任务名称" width="200" />
        <el-table-column prop="stockCodes" label="股票代码" width="150" />
        <el-table-column prop="startDate" label="开始日期" width="120" />
        <el-table-column prop="endDate" label="结束日期" width="120" />
        <el-table-column prop="totalReturn" label="总收益率(%)" width="120">
          <template #default="{ row }"><span :style="{ color: row.totalReturn >= 0 ? 'red' : 'green' }">{{ row.totalReturn ? (row.totalReturn >= 0 ? '+' : '') + row.totalReturn.toFixed(2) : '-' }}</span></template>
        </el-table-column>
        <el-table-column prop="annualizedReturn" label="年化收益率(%)" width="120" />
        <el-table-column prop="maxDrawdown" label="最大回撤(%)" width="120" />
        <el-table-column prop="sharpeRatio" label="夏普比率" width="100" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }"><el-tag :type="row.status === 2 ? 'success' : 'info'">{{ ['待执行', '执行中', '已完成', '失败'][row.status] }}</el-tag></template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }"><el-button type="primary" link @click="handleViewReport(row)">查看报告</el-button></template>
        </el-table-column>
      </el-table>
    </el-card>
    <el-dialog v-model="reportDialogVisible" title="回测报告详情" width="80%">
      <el-descriptions :column="3" border>
        <el-descriptions-item label="任务名称">{{ currentReport.taskName }}</el-descriptions-item>
        <el-descriptions-item label="股票代码">{{ currentReport.stockCodes }}</el-descriptions-item>
        <el-descriptions-item label="策略ID">{{ currentReport.strategyId }}</el-descriptions-item>
        <el-descriptions-item label="开始日期">{{ currentReport.startDate }}</el-descriptions-item>
        <el-descriptions-item label="结束日期">{{ currentReport.endDate }}</el-descriptions-item>
        <el-descriptions-item label="初始资金">{{ currentReport.initialCapital }}</el-descriptions-item>
        <el-descriptions-item label="最终资金">{{ currentReport.finalCapital }}</el-descriptions-item>
        <el-descriptions-item label="总收益率"><span :style="{ color: currentReport.totalReturn >= 0 ? 'red' : 'green' }">{{ currentReport.totalReturn ? (currentReport.totalReturn >= 0 ? '+' : '') + currentReport.totalReturn.toFixed(2) + '%' : '-' }}</span></el-descriptions-item>
        <el-descriptions-item label="年化收益率">{{ currentReport.annualizedReturn ? currentReport.annualizedReturn.toFixed(2) + '%' : '-' }}</el-descriptions-item>
        <el-descriptions-item label="最大回撤">{{ currentReport.maxDrawdown ? currentReport.maxDrawdown.toFixed(2) + '%' : '-' }}</el-descriptions-item>
        <el-descriptions-item label="夏普比率">{{ currentReport.sharpeRatio ? currentReport.sharpeRatio.toFixed(2) : '-' }}</el-descriptions-item>
        <el-descriptions-item label="胜率">{{ currentReport.winRate ? currentReport.winRate.toFixed(2) + '%' : '-' }}</el-descriptions-item>
        <el-descriptions-item label="盈亏比">{{ currentReport.profitLossRatio ? currentReport.profitLossRatio.toFixed(2) : '-' }}</el-descriptions-item>
        <el-descriptions-item label="交易次数">{{ currentReport.tradeCount }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getBacktestReportList, getBacktestReport } from '@/api/backtest'

const loading = ref(false), reportList = ref([]), reportDialogVisible = ref(false), currentReport = ref({})

const handleQuery = async () => {
  loading.value = true
  try { const res = await getBacktestReportList(); reportList.value = res || [] }
  catch (error) { console.error('获取回测报告失败:', error); ElMessage.error('获取回测报告失败') }
  finally { loading.value = false }
}

const handleViewReport = async (row) => {
  try { const res = await getBacktestReport(row.id); currentReport.value = res || row }
  catch (error) { currentReport.value = row }
  reportDialogVisible.value = true
}

onMounted(() => { handleQuery() })
</script>

<style scoped>.backtest-report { padding: 20px; }</style>
