<template>
  <div class="agent-config">
    <el-card>
      <template #header><div class="card-header"><span>Agent配置</span><el-button type="primary" @click="handleAdd">新增配置</el-button></div></template>
      <el-table :data="taskList" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="taskName" label="任务名称" width="200" />
        <el-table-column prop="agentType" label="智能体类型" width="150" />
        <el-table-column prop="triggerType" label="触发类型" width="100"><template #default="{ row }"><el-tag :type="['primary', 'success', 'warning'][row.triggerType - 1]">{{ ['手动', '定时', '事件'][row.triggerType - 1] }}</el-tag></template></el-table-column>
        <el-table-column prop="cronExpression" label="Cron表达式" width="150" />
        <el-table-column prop="status" label="状态" width="80"><template #default="{ row }"><el-tag :type="['info', 'warning', 'success', 'danger'][row.status]">{{ ['待执行', '执行中', '已完成', '失败'][row.status] }}</el-tag></template></el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="success" link @click="handleRun(row)">执行</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="120px">
        <el-form-item label="任务名称" prop="taskName"><el-input v-model="form.taskName" placeholder="请输入任务名称" /></el-form-item>
        <el-form-item label="智能体类型" prop="agentType">
          <el-select v-model="form.agentType" placeholder="请选择智能体类型" style="width: 100%">
            <el-option label="数据分析Agent" value="DataAnalysisAgent" /><el-option label="策略生成Agent" value="StrategyAgent" />
            <el-option label="风险控制Agent" value="RiskAgent" /><el-option label="交易执行Agent" value="TradeAgent" /><el-option label="市场监控Agent" value="MonitorAgent" />
          </el-select>
        </el-form-item>
        <el-form-item label="触发类型" prop="triggerType"><el-radio-group v-model="form.triggerType"><el-radio :value="1">手动</el-radio><el-radio :value="2">定时</el-radio><el-radio :value="3">事件</el-radio></el-radio-group></el-form-item>
        <el-form-item v-if="form.triggerType === 2" label="Cron表达式" prop="cronExpression"><el-input v-model="form.cronExpression" placeholder="例如: 0 0 9 * * ?" /></el-form-item>
        <el-form-item label="智能体配置" prop="agentConfig"><el-input v-model="form.agentConfig" type="textarea" :rows="5" placeholder="请输入JSON格式配置" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialogVisible = false">取消</el-button><el-button type="primary" @click="handleSubmit">确定</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getAgentTaskList, createAgentTask, updateAgentTask, deleteAgentTask, runAgentTask } from '@/api/agent'

const loading = ref(false), taskList = ref([]), dialogVisible = ref(false), dialogTitle = ref('新增配置'), formRef = ref(null)
const form = reactive({ id: null, taskName: '', agentType: '', triggerType: 1, cronExpression: '', agentConfig: '{}' })
const rules = { taskName: [{ required: true, message: '请输入任务名称', trigger: 'blur' }], agentType: [{ required: true, message: '请选择智能体类型', trigger: 'change' }] }

const handleQuery = async () => {
  loading.value = true
  try { const res = await getAgentTaskList(); taskList.value = res || [] }
  catch (error) { console.error('获取任务列表失败:', error); ElMessage.error('获取任务列表失败') }
  finally { loading.value = false }
}

const handleAdd = () => { dialogTitle.value = '新增配置'; Object.assign(form, { id: null, taskName: '', agentType: '', triggerType: 1, cronExpression: '', agentConfig: '{}' }); dialogVisible.value = true }
const handleEdit = (row) => { dialogTitle.value = '编辑配置'; Object.assign(form, row); dialogVisible.value = true }

const handleSubmit = async () => {
  await formRef.value.validate()
  try {
    if (form.id) { await updateAgentTask(form); ElMessage.success('更新成功') }
    else { await createAgentTask(form); ElMessage.success('创建成功') }
    dialogVisible.value = false; handleQuery()
  } catch (error) { console.error('保存配置失败:', error); ElMessage.error('保存失败') }
}

const handleRun = async (row) => {
  try { await runAgentTask(row.id); ElMessage.success('任务已开始执行'); handleQuery() }
  catch (error) { console.error('执行任务失败:', error); ElMessage.error('执行失败') }
}

const handleDelete = async (row) => {
  try { await ElMessageBox.confirm('确定要删除该配置吗？', '提示', { type: 'warning' }); await deleteAgentTask(row.id); ElMessage.success('删除成功'); handleQuery() }
  catch (error) { if (error !== 'cancel') { console.error('删除配置失败:', error); ElMessage.error('删除失败') } }
}

onMounted(() => { handleQuery() })
</script>

<style scoped>.agent-config { padding: 20px; }.card-header { display: flex; justify-content: space-between; align-items: center; }</style>
