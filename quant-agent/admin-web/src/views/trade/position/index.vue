<template>
  <div class="position-list">
    <el-card>
      <template #header>
        <div class="card-header"><span>持仓管理</span>
          <div class="header-actions">
            <el-select v-model="queryParams.accountId" placeholder="选择账户" clearable style="width: 200px; margin-right: 10px" @change="handleQuery">
              <el-option v-for="account in accountList" :key="account.id" :label="account.accountName" :value="account.id" />
            </el-select>
            <el-button type="primary" @click="handleQuery">查询</el-button>
          </div>
        </div>
      </template>
      <el-table :data="positionList" v-loading="loading" border stripe>
        <el-table-column prop="stockCode" label="股票代码" width="120" />
        <el-table-column prop="stockName" label="股票名称" width="120" />
        <el-table-column prop="totalQty" label="持仓数量" width="100" />
        <el-table-column prop="availableQty" label="可用数量" width="100" />
        <el-table-column prop="costPrice" label="成本价" width="100" />
        <el-table-column prop="currentPrice" label="当前价" width="100" />
        <el-table-column prop="marketValue" label="市值" width="120" />
        <el-table-column prop="profitLoss" label="盈亏" width="100"><template #default="{ row }"><span :style="{ color: row.profitLoss >= 0 ? 'red' : 'green' }">{{ row.profitLoss?.toFixed(2) }}</span></template></el-table-column>
        <el-table-column prop="profitLossPct" label="盈亏比例(%)" width="120"><template #default="{ row }"><span :style="{ color: row.profitLossPct >= 0 ? 'red' : 'green' }">{{ row.profitLossPct?.toFixed(2) }}%</span></template></el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getPositionList, getAccountList } from '@/api/trade'

const loading = ref(false), positionList = ref([]), accountList = ref([])
const queryParams = reactive({ accountId: null })

const handleQuery = async () => {
  if (!queryParams.accountId) { positionList.value = []; return }
  loading.value = true
  try { const res = await getPositionList(queryParams.accountId); positionList.value = res || [] }
  catch (error) { console.error('获取持仓列表失败:', error); ElMessage.error('获取持仓列表失败') }
  finally { loading.value = false }
}

const loadAccounts = async () => {
  try { const res = await getAccountList(); accountList.value = res || [] } catch (error) { console.error('获取账户列表失败:', error) }
  if (accountList.value.length > 0) { queryParams.accountId = accountList.value[0].id; handleQuery() }
}

onMounted(() => { loadAccounts() })
</script>

<style scoped>
.position-list { padding: 20px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.header-actions { display: flex; align-items: center; }
</style>
