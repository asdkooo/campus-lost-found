<template>
  <div>
    <h3>用户管理</h3>
    <form @submit.prevent="create" style="margin-bottom:12px">
      <input v-model="form.username" placeholder="用户名" required />
      <input v-model="form.password" placeholder="密码（含字母和数字，≥6位）" required />
      <input v-model="form.nickname" placeholder="昵称" />
      <button type="submit">新建用户</button>
    </form>
    <table border="1" cellspacing="0" cellpadding="6">
      <tr><th>ID</th><th>用户名</th><th>昵称</th><th>状态</th><th>角色</th><th>操作</th></tr>
      <tr v-for="u in records" :key="u.id">
        <td>{{ u.id }}</td><td>{{ u.username }}</td><td>{{ u.nickname }}</td>
        <td>{{ u.status === 1 ? '启用' : '禁用' }}</td>
        <td>{{ (u.roles || []).join(',') }}</td>
        <td>
          <button @click="toggle(u)">{{ u.status === 1 ? '禁用' : '启用' }}</button>
          <button @click="assignRoles(u)">分配角色</button>
          <button @click="remove(u)">删除</button>
        </td>
      </tr>
    </table>
    <p>共 {{ total }} 条（角色 ID：1=admin 2=auditor 3=student）</p>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import http from '../api'

const records = ref([])
const total = ref(0)
const form = reactive({ username: '', password: '', nickname: '' })

async function load() {
  const res = await http.get('/users', { params: { page: 1, size: 50 } })
  records.value = res.data.records
  total.value = res.data.total
}

async function create() {
  await http.post('/users', form)
  form.username = ''
  form.password = ''
  load()
}

async function toggle(u) {
  await http.put(`/users/${u.id}/status`, { status: u.status === 1 ? 0 : 1 })
  load()
}

async function assignRoles(u) {
  const input = prompt('输入角色 ID，逗号分隔（如 3 或 2,3）')
  if (input === null) return
  const roleIds = input.split(',').map(s => Number(s.trim())).filter(Boolean)
  await http.put(`/users/${u.id}/roles`, { roleIds })
  load()
}

async function remove(u) {
  if (!confirm('确认删除该用户？')) return
  await http.delete('/users/' + u.id)
  load()
}

onMounted(load)
</script>
