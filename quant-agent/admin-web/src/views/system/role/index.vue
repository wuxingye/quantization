<template>
  <div class="role-list">
    <el-card>
      <template #header><div class="card-header"><span>角色管理</span><el-button type="primary" @click="handleAdd">新增角色</el-button></div></template>
      <el-table :data="roleList" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="roleName" label="角色名称" width="150" />
        <el-table-column prop="roleKey" label="权限字符" width="150" />
        <el-table-column prop="roleSort" label="显示顺序" width="100" />
        <el-table-column prop="dataScope" label="数据范围" width="150"><template #default="{ row }">{{ ['全部数据权限', '自定数据权限', '本部门数据权限', '本部门及以下数据权限'][row.dataScope - 1] }}</template></el-table-column>
        <el-table-column prop="status" label="状态" width="80"><template #default="{ row }"><el-tag :type="row.status === 0 ? 'success' : 'danger'">{{ row.status === 0 ? '正常' : '停用' }}</el-tag></template></el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }"><el-button type="primary" link @click="handleEdit(row)">编辑</el-button><el-button type="danger" link @click="handleDelete(row)">删除</el-button></template>
        </el-table-column>
      </el-table>
    </el-card>
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="角色名称" prop="roleName"><el-input v-model="form.roleName" placeholder="请输入角色名称" /></el-form-item>
        <el-form-item label="权限字符" prop="roleKey"><el-input v-model="form.roleKey" placeholder="请输入权限字符" /></el-form-item>
        <el-form-item label="显示顺序" prop="roleSort"><el-input-number v-model="form.roleSort" :min="0" style="width: 100%" /></el-form-item>
        <el-form-item label="数据范围" prop="dataScope">
          <el-select v-model="form.dataScope" placeholder="请选择数据范围" style="width: 100%">
            <el-option label="全部数据权限" :value="1" /><el-option label="自定数据权限" :value="2" /><el-option label="本部门数据权限" :value="3" /><el-option label="本部门及以下数据权限" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status"><el-radio-group v-model="form.status"><el-radio :value="0">正常</el-radio><el-radio :value="1">停用</el-radio></el-radio-group></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialogVisible = false">取消</el-button><el-button type="primary" @click="handleSubmit">确定</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getRoleList, createRole, updateRole, deleteRole } from '@/api/role'

const loading = ref(false), roleList = ref([]), dialogVisible = ref(false), dialogTitle = ref('新增角色'), formRef = ref(null)
const form = reactive({ id: null, roleName: '', roleKey: '', roleSort: 0, dataScope: 1, status: 0 })
const rules = { roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }], roleKey: [{ required: true, message: '请输入权限字符', trigger: 'blur' }] }

const handleQuery = async () => {
  loading.value = true
  try { const res = await getRoleList(); roleList.value = res || [] }
  catch (error) { console.error('获取角色列表失败:', error); ElMessage.error('获取角色列表失败') }
  finally { loading.value = false }
}

const handleAdd = () => { dialogTitle.value = '新增角色'; Object.assign(form, { id: null, roleName: '', roleKey: '', roleSort: 0, dataScope: 1, status: 0 }); dialogVisible.value = true }
const handleEdit = (row) => { dialogTitle.value = '编辑角色'; Object.assign(form, row); dialogVisible.value = true }

const handleSubmit = async () => {
  await formRef.value.validate()
  try {
    if (form.id) { await updateRole(form); ElMessage.success('更新成功') }
    else { await createRole(form); ElMessage.success('创建成功') }
    dialogVisible.value = false; handleQuery()
  } catch (error) { console.error('保存角色失败:', error); ElMessage.error('保存失败') }
}

const handleDelete = async (row) => {
  try { await ElMessageBox.confirm('确定要删除该角色吗？', '提示', { type: 'warning' }); await deleteRole(row.id); ElMessage.success('删除成功'); handleQuery() }
  catch (error) { if (error !== 'cancel') { console.error('删除角色失败:', error); ElMessage.error('删除失败') } }
}

onMounted(() => { handleQuery() })
</script>

<style scoped>.role-list { padding: 20px; }.card-header { display: flex; justify-content: space-between; align-items: center; }</style>
