<template>
  <div class="order-list">
    <el-card>
      <template #header>
        <div class="card-header"><span>订单管理</span>
          <div class="header-actions">
            <el-select v-model="queryParams.accountId" placeholder="选择账户" clearable style="width: 200px; margin-right: 10px" @change="handleQuery">
              <el-option v-for="account in accountList" :key="account.id" :label="account.accountName" :value="account.id" />
            </el-select>
            <el-button type="primary" @click="handleQuery">查询</el-button>
          </div>
        </div>
      </template>
      <el-table :data="orderList" v-loading="loading" border stripe>
        <el-table-column prop="orderNo" label="订单编号" width="180" />
        <el-table-column prop="stockCode" label="股票代码" width="120" />
        <el-table-column prop="stockName" label="股票名称" width="120" />
        <el-table-column prop="direction" label="方向" width="80"><template #default="{ row }"><el-tag :type="row.direction === 1 ? 'danger' : 'success'">{{ row.direction === 1 ? '买入' : '卖出' }}</el-tag></template></el-table-column>
        <el-table-column prop="orderType" label="类型" width="80"><template #default="{ row }">{{ row.orderType === 1 ? '限价' : '市价' }}</template></el-table-column>
        <el-table-column prop="orderPrice" label="委托价" width="100" />
        <el-table-column prop="orderQty" label="委托量" width="100" />
        <el-table-column prop="filledQty" label="成交量" width="100" />
        <el-table-column prop="filledPrice" label="成交价" width="100" />
        <el-table-column prop="status" label="状态" width="80"><template #default="{ row }"><el-tag :type="['info', 'warning', 'primary', 'success', 'info', 'danger'][row.status]">{{ ['待提交', '已提交', '部分成交', '全部成交', '已撤单', '已拒绝'][row.status] }}</el-tag></template></el-table-column>
        <el-table-column prop="orderTime" label="委托时间" width="180" />
        <el-table-column label="操作" width="100" fixed="right"><template #default="{ row }"><el-button v-if="row.status < 2" type="danger" link @click="handleCancel(row)">撤单</el-button></template></el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getOrderList, getAccountList, cancelOrder } from '@/api/trade'

const loading = ref(false), orderList = ref([]), accountList = ref([])
const queryParams = reactive({ accountId: null })

const handleQuery = async () => {
  if (!queryParams.accountId) { orderList.value = []; return }
  loading.value = true
  try { const res = await getOrderList(queryParams.accountId); orderList.value = res || [] }
  catch (error) { console.error('获取订单列表失败:', error); ElMessage.error('获取订单列表失败') }
  finally { loading.value = false }
}

const handleCancel = async (row) => {
  try { await ElMessageBox.confirm('确定要撤单吗？', '提示', { type: 'warning' }); await cancelOrder(row.id); ElMessage.success('撤单成功'); handleQuery() }
  catch (error) { if (error !== 'cancel') { console.error('撤单失败:', error); ElMessage.error('撤单失败') } }
}

const loadAccounts = async () => {
  try { const res = await getAccountList(); accountList.value = res || [] } catch (error) { console.error('获取账户列表失败:', error) }
  if (accountList.value.length > 0) { queryParams.accountId = accountList.value[0].id; handleQuery() }
}

onMounted(() => { loadAccounts() })
</script>

<style scoped>
.order-list { padding: 20px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.header-actions { display: flex; align-items: center; }
</style>
