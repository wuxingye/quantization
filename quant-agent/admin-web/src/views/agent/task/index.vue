<template>
  <div class="agent-task">
    <el-card><template #header><span>任务调度</span></template>
      <el-table :data="taskList" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="taskName" label="任务名称" width="200" />
        <el-table-column prop="agentType" label="智能体类型" width="150" />
        <el-table-column prop="triggerType" label="触发类型" width="100"><template #default="{ row }"><el-tag :type="['primary', 'success', 'warning'][row.triggerType - 1]">{{ ['手动', '定时', '事件'][row.triggerType - 1] }}</el-tag></template></el-table-column>
        <el-table-column prop="status" label="状态" width="80"><template #default="{ row }"><el-tag :type="['info', 'warning', 'success', 'danger'][row.status]">{{ ['待执行', '执行中', '已完成', '失败'][row.status] }}</el-tag></template></el-table-column>
        <el-table-column prop="startTime" label="开始时间" width="180" />
        <el-table-column prop="endTime" label="结束时间" width="180" />
        <el-table-column prop="result" label="执行结果" show-overflow-tooltip />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }"><el-button type="success" link @click="handleRun(row)" :disabled="row.status === 1">执行</el-button><el-button type="primary" link @click="handleViewResult(row)">查看结果</el-button></template>
        </el-table-column>
      </el-table>
    </el-card>
    <el-dialog v-model="resultDialogVisible" title="执行结果" width="600px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="任务名称">{{ currentTask.taskName }}</el-descriptions-item>
        <el-descriptions-item label="智能体类型">{{ currentTask.agentType }}</el-descriptions-item>
        <el-descriptions-item label="开始时间">{{ currentTask.startTime }}</el-descriptions-item>
        <el-descriptions-item label="结束时间">{{ currentTask.endTime }}</el-descriptions-item>
        <el-descriptions-item label="执行结果"><pre style="white-space: pre-wrap; word-break: break-all">{{ currentTask.result }}</pre></el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getAgentTaskList, runAgentTask } from '@/api/agent'

const loading = ref(false), taskList = ref([]), resultDialogVisible = ref(false), currentTask = ref({})

const handleQuery = async () => {
  loading.value = true
  try { const res = await getAgentTaskList(); taskList.value = res || [] }
  catch (error) { console.error('获取任务列表失败:', error); ElMessage.error('获取任务列表失败') }
  finally { loading.value = false }
}

const handleRun = async (row) => {
  try { await runAgentTask(row.id); ElMessage.success('任务已开始执行'); handleQuery() }
  catch (error) { console.error('执行任务失败:', error); ElMessage.error('执行失败') }
}

const handleViewResult = (row) => { currentTask.value = row; resultDialogVisible.value = true }

onMounted(() => { handleQuery() })
</script>

<style scoped>.agent-task { padding: 20px; }</style>
