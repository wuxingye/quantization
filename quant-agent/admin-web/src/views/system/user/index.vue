<template>
  <div class="user-list">
    <el-card>
      <template #header><div class="card-header"><span>用户管理</span><el-button type="primary" @click="handleAdd">新增用户</el-button></div></template>
      <el-form :inline="true" :model="queryParams" style="margin-bottom: 15px">
        <el-form-item label="用户名"><el-input v-model="queryParams.username" placeholder="请输入用户名" clearable /></el-form-item>
        <el-form-item label="状态"><el-select v-model="queryParams.status" placeholder="请选择状态" clearable style="width: 120px"><el-option label="正常" :value="0" /><el-option label="停用" :value="1" /></el-select></el-form-item>
        <el-form-item><el-button type="primary" @click="handleQuery">查询</el-button></el-form-item>
      </el-form>
      <el-table :data="userList" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="nickname" label="昵称" width="120" />
        <el-table-column prop="deptId" label="部门" width="120" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="email" label="邮箱" width="180" />
        <el-table-column prop="status" label="状态" width="80"><template #default="{ row }"><el-switch v-model="row.status" :active-value="0" :inactive-value="1" @change="handleStatusChange(row)" /></template></el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }"><el-button type="primary" link @click="handleEdit(row)">编辑</el-button><el-button type="warning" link @click="handleResetPwd(row)">重置密码</el-button><el-button type="danger" link @click="handleDelete(row)">删除</el-button></template>
        </el-table-column>
      </el-table>
    </el-card>
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="用户名" prop="username"><el-input v-model="form.username" placeholder="请输入用户名" :disabled="!!form.id" /></el-form-item>
        <el-form-item label="昵称" prop="nickname"><el-input v-model="form.nickname" placeholder="请输入昵称" /></el-form-item>
        <el-form-item v-if="!form.id" label="密码" prop="password"><el-input v-model="form.password" type="password" placeholder="请输入密码" show-password /></el-form-item>
        <el-form-item label="手机号" prop="phone"><el-input v-model="form.phone" placeholder="请输入手机号" /></el-form-item>
        <el-form-item label="邮箱" prop="email"><el-input v-model="form.email" placeholder="请输入邮箱" /></el-form-item>
        <el-form-item label="性别" prop="gender"><el-radio-group v-model="form.gender"><el-radio value="0">男</el-radio><el-radio value="1">女</el-radio></el-radio-group></el-form-item>
        <el-form-item label="状态" prop="status"><el-radio-group v-model="form.status"><el-radio :value="0">正常</el-radio><el-radio :value="1">停用</el-radio></el-radio-group></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialogVisible = false">取消</el-button><el-button type="primary" @click="handleSubmit">确定</el-button></template>
    </el-dialog>
    <el-dialog v-model="resetPwdDialogVisible" title="重置密码" width="400px">
      <el-form :model="resetPwdForm" :rules="resetPwdRules" ref="resetPwdFormRef" label-width="100px">
        <el-form-item label="新密码" prop="newPassword"><el-input v-model="resetPwdForm.newPassword" type="password" placeholder="请输入新密码" show-password /></el-form-item>
      </el-form>
      <template #footer><el-button @click="resetPwdDialogVisible = false">取消</el-button><el-button type="primary" @click="handleSubmitResetPwd">确定</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getUserList, createUser, updateUser, deleteUser, resetPassword, changeUserStatus } from '@/api/user'

const loading = ref(false), userList = ref([]), dialogVisible = ref(false), dialogTitle = ref('新增用户'), resetPwdDialogVisible = ref(false), formRef = ref(null), resetPwdFormRef = ref(null)
const queryParams = reactive({ username: '', status: null })
const form = reactive({ id: null, username: '', nickname: '', password: '', phone: '', email: '', gender: '0', status: 0 })
const resetPwdForm = reactive({ id: null, newPassword: '' })
const rules = { username: [{ required: true, message: '请输入用户名', trigger: 'blur' }], nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }], password: [{ required: true, message: '请输入密码', trigger: 'blur' }] }
const resetPwdRules = { newPassword: [{ required: true, message: '请输入新密码', trigger: 'blur' }] }

const handleQuery = async () => {
  loading.value = true
  try { const res = await getUserList(queryParams); userList.value = res?.records || res || [] }
  catch (error) { console.error('获取用户列表失败:', error); ElMessage.error('获取用户列表失败') }
  finally { loading.value = false }
}

const handleAdd = () => { dialogTitle.value = '新增用户'; Object.assign(form, { id: null, username: '', nickname: '', password: '', phone: '', email: '', gender: '0', status: 0 }); dialogVisible.value = true }
const handleEdit = (row) => { dialogTitle.value = '编辑用户'; Object.assign(form, row); dialogVisible.value = true }

const handleSubmit = async () => {
  await formRef.value.validate()
  try {
    if (form.id) { await updateUser(form); ElMessage.success('更新成功') }
    else { await createUser(form); ElMessage.success('创建成功') }
    dialogVisible.value = false; handleQuery()
  } catch (error) { console.error('保存用户失败:', error); ElMessage.error('保存失败') }
}

const handleDelete = async (row) => {
  try { await ElMessageBox.confirm('确定要删除该用户吗？', '提示', { type: 'warning' }); await deleteUser(row.id); ElMessage.success('删除成功'); handleQuery() }
  catch (error) { if (error !== 'cancel') { console.error('删除用户失败:', error); ElMessage.error('删除失败') } }
}

const handleResetPwd = (row) => { resetPwdForm.id = row.id; resetPwdForm.newPassword = ''; resetPwdDialogVisible.value = true }

const handleSubmitResetPwd = async () => {
  await resetPwdFormRef.value.validate()
  try { await resetPassword(resetPwdForm.id, resetPwdForm.newPassword); ElMessage.success('密码重置成功'); resetPwdDialogVisible.value = false }
  catch (error) { console.error('重置密码失败:', error); ElMessage.error('重置失败') }
}

const handleStatusChange = async (row) => {
  try { await changeUserStatus(row.id, row.status); ElMessage.success('状态修改成功') }
  catch (error) { row.status = row.status === 0 ? 1 : 0; console.error('修改状态失败:', error); ElMessage.error('修改失败') }
}

onMounted(() => { handleQuery() })
</script>

<style scoped>.user-list { padding: 20px; }.card-header { display: flex; justify-content: space-between; align-items: center; }</style>
