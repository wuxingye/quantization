<template>
  <div class="strategy-list">
    <el-card>
      <template #header>
        <div class="card-header"><span>策略列表</span><el-button type="primary" @click="handleAdd">新增策略</el-button></div>
      </template>
      <el-table :data="strategyList" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="strategyName" label="策略名称" width="200" />
        <el-table-column prop="strategyType" label="策略类型" width="120" />
        <el-table-column prop="strategyDesc" label="策略描述" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }"><el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '启用' : '停用' }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="策略名称" prop="strategyName"><el-input v-model="form.strategyName" placeholder="请输入策略名称" /></el-form-item>
        <el-form-item label="策略类型" prop="strategyType">
          <el-select v-model="form.strategyType" placeholder="请选择策略类型" style="width: 100%">
            <el-option label="均线策略" value="MA" /><el-option label="MACD策略" value="MACD" /><el-option label="KDJ策略" value="KDJ" />
            <el-option label="RSI策略" value="RSI" /><el-option label="布林带策略" value="BOLL" /><el-option label="自定义策略" value="CUSTOM" />
          </el-select>
        </el-form-item>
        <el-form-item label="策略描述" prop="strategyDesc"><el-input v-model="form.strategyDesc" type="textarea" :rows="3" placeholder="请输入策略描述" /></el-form-item>
        <el-form-item label="策略参数" prop="params"><el-input v-model="form.params" type="textarea" :rows="5" placeholder="请输入JSON格式参数" /></el-form-item>
        <el-form-item label="状态" prop="status"><el-switch v-model="form.status" :active-value="1" :inactive-value="0" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialogVisible = false">取消</el-button><el-button type="primary" @click="handleSubmit">确定</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getStrategyList, createStrategy, updateStrategy, deleteStrategy } from '@/api/strategy'

const loading = ref(false), strategyList = ref([]), dialogVisible = ref(false), dialogTitle = ref('新增策略'), formRef = ref(null)
const form = reactive({ id: null, strategyName: '', strategyType: '', strategyDesc: '', params: '{}', status: 1 })
const rules = { strategyName: [{ required: true, message: '请输入策略名称', trigger: 'blur' }], strategyType: [{ required: true, message: '请选择策略类型', trigger: 'change' }] }

const handleQuery = async () => {
  loading.value = true
  try { const res = await getStrategyList(); strategyList.value = res || [] }
  catch (error) { console.error('获取策略列表失败:', error); ElMessage.error('获取策略列表失败') }
  finally { loading.value = false }
}

const handleAdd = () => { dialogTitle.value = '新增策略'; Object.assign(form, { id: null, strategyName: '', strategyType: '', strategyDesc: '', params: '{}', status: 1 }); dialogVisible.value = true }
const handleEdit = (row) => { dialogTitle.value = '编辑策略'; Object.assign(form, row); dialogVisible.value = true }

const handleSubmit = async () => {
  await formRef.value.validate()
  try {
    if (form.id) { await updateStrategy(form); ElMessage.success('更新成功') }
    else { await createStrategy(form); ElMessage.success('创建成功') }
    dialogVisible.value = false; handleQuery()
  } catch (error) { console.error('保存策略失败:', error); ElMessage.error('保存失败') }
}

const handleDelete = async (row) => {
  try { await ElMessageBox.confirm('确定要删除该策略吗？', '提示', { type: 'warning' }); await deleteStrategy(row.id); ElMessage.success('删除成功'); handleQuery() }
  catch (error) { if (error !== 'cancel') { console.error('删除策略失败:', error); ElMessage.error('删除失败') } }
}

onMounted(() => { handleQuery() })
</script>

<style scoped>
.strategy-list { padding: 20px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>
