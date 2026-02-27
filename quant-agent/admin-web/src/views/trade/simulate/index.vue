<template>
  <div class="simulate-trade">
    <el-card>
      <template #header><div class="card-header"><span>模拟交易</span><el-button type="primary" @click="handleCreateAccount">创建账户</el-button></div></template>
      <el-row :gutter="20" style="margin-bottom: 20px">
        <el-col :span="6" v-for="account in accountList" :key="account.id">
          <el-card shadow="hover" @click="selectAccount(account)" :class="{ active: currentAccount?.id === account.id }" style="cursor: pointer">
            <div class="account-info">
              <div class="account-name">{{ account.accountName }}</div>
              <div class="account-balance">
                <div>总资产: <span class="amount">{{ account.totalAsset?.toFixed(2) }}</span></div>
                <div>可用资金: <span class="amount">{{ account.availableCash?.toFixed(2) }}</span></div>
                <div>持仓市值: <span class="amount">{{ account.marketValue?.toFixed(2) }}</span></div>
                <div>总盈亏: <span :style="{ color: account.totalProfit >= 0 ? 'red' : 'green' }">{{ account.totalProfit?.toFixed(2) }}</span></div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </el-card>
    <el-card v-if="currentAccount" style="margin-top: 20px">
      <template #header><span>交易下单</span></template>
      <el-form :model="orderForm" :rules="orderRules" ref="orderFormRef" :inline="true">
        <el-form-item label="股票代码" prop="stockCode"><el-input v-model="orderForm.stockCode" placeholder="股票代码" style="width: 150px" /></el-form-item>
        <el-form-item label="交易方向" prop="direction"><el-radio-group v-model="orderForm.direction"><el-radio :value="1">买入</el-radio><el-radio :value="2">卖出</el-radio></el-radio-group></el-form-item>
        <el-form-item label="委托价格" prop="price"><el-input-number v-model="orderForm.price" :precision="2" :min="0" style="width: 150px" /></el-form-item>
        <el-form-item label="委托数量" prop="quantity"><el-input-number v-model="orderForm.quantity" :min="100" :step="100" style="width: 150px" /></el-form-item>
        <el-form-item><el-button type="primary" @click="handlePlaceOrder">下单</el-button></el-form-item>
      </el-form>
    </el-card>
    <el-card v-if="currentAccount" style="margin-top: 20px">
      <template #header><span>当前持仓</span></template>
      <el-table :data="positionList" border stripe>
        <el-table-column prop="stockCode" label="股票代码" width="120" />
        <el-table-column prop="stockName" label="股票名称" width="120" />
        <el-table-column prop="totalQty" label="持仓数量" width="100" />
        <el-table-column prop="availableQty" label="可用数量" width="100" />
        <el-table-column prop="costPrice" label="成本价" width="100" />
        <el-table-column prop="currentPrice" label="当前价" width="100" />
        <el-table-column prop="marketValue" label="市值" width="120" />
        <el-table-column prop="profitLoss" label="盈亏" width="100"><template #default="{ row }"><span :style="{ color: row.profitLoss >= 0 ? 'red' : 'green' }">{{ row.profitLoss?.toFixed(2) }}</span></template></el-table-column>
        <el-table-column prop="profitLossPct" label="盈亏比例(%)"><template #default="{ row }"><span :style="{ color: row.profitLossPct >= 0 ? 'red' : 'green' }">{{ row.profitLossPct?.toFixed(2) }}%</span></template></el-table-column>
      </el-table>
    </el-card>
    <el-dialog v-model="createAccountDialogVisible" title="创建模拟账户" width="400px">
      <el-form :model="accountForm" :rules="accountRules" ref="accountFormRef" label-width="100px">
        <el-form-item label="账户名称" prop="accountName"><el-input v-model="accountForm.accountName" placeholder="请输入账户名称" /></el-form-item>
        <el-form-item label="初始资金" prop="initialCapital"><el-input-number v-model="accountForm.initialCapital" :min="10000" :step="10000" style="width: 100%" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="createAccountDialogVisible = false">取消</el-button><el-button type="primary" @click="handleSubmitAccount">确定</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getAccountList, createAccount, placeOrder, getPositionList } from '@/api/trade'

const accountList = ref([]), currentAccount = ref(null), positionList = ref([]), createAccountDialogVisible = ref(false), accountFormRef = ref(null), orderFormRef = ref(null)
const accountForm = reactive({ accountName: '', initialCapital: 1000000 })
const orderForm = reactive({ stockCode: '', direction: 1, price: 0, quantity: 100 })
const accountRules = { accountName: [{ required: true, message: '请输入账户名称', trigger: 'blur' }], initialCapital: [{ required: true, message: '请输入初始资金', trigger: 'blur' }] }
const orderRules = { stockCode: [{ required: true, message: '请输入股票代码', trigger: 'blur' }], direction: [{ required: true, message: '请选择交易方向', trigger: 'change' }], quantity: [{ required: true, message: '请输入委托数量', trigger: 'blur' }] }

const handleQuery = async () => {
  try { const res = await getAccountList(); accountList.value = res || [] } catch (error) { console.error('获取账户列表失败:', error); ElMessage.error('获取账户列表失败') }
  if (accountList.value.length > 0 && !currentAccount.value) selectAccount(accountList.value[0])
}

const selectAccount = async (account) => {
  currentAccount.value = account
  try { const res = await getPositionList(account.id); positionList.value = res || [] } catch (error) { console.error('获取持仓列表失败:', error) }
}

const handleCreateAccount = () => { Object.assign(accountForm, { accountName: '', initialCapital: 1000000 }); createAccountDialogVisible.value = true }

const handleSubmitAccount = async () => {
  await accountFormRef.value.validate()
  try { await createAccount(accountForm); ElMessage.success('创建成功'); createAccountDialogVisible.value = false; handleQuery() }
  catch (error) { console.error('创建账户失败:', error); ElMessage.error('创建失败') }
}

const handlePlaceOrder = async () => {
  await orderFormRef.value.validate()
  try { await placeOrder({ accountId: currentAccount.value.id, ...orderForm }); ElMessage.success('下单成功'); selectAccount(currentAccount.value) }
  catch (error) { console.error('下单失败:', error); ElMessage.error('下单失败') }
}

onMounted(() => { handleQuery() })
</script>

<style scoped>
.simulate-trade { padding: 20px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.account-info { text-align: center; }
.account-name { font-size: 16px; font-weight: bold; margin-bottom: 10px; }
.account-balance { font-size: 12px; color: #666; }
.account-balance .amount { color: #409eff; font-weight: bold; }
.el-card.active { border-color: #409eff; }
</style>
