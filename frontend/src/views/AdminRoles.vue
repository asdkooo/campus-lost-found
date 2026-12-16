<template>
  <div>
    <h3>角色管理</h3>
    <form @submit.prevent="create" style="margin-bottom:12px">
      <input v-model="form.code" placeholder="角色编码（如 teacher）" required />
      <input v-model="form.name" placeholder="角色名称" required />
      <input v-model="form.description" placeholder="描述" />
      <button type="submit">新建角色</button>
    </form>
    <table border="1" cellspacing="0" cellpadding="6">
      <tr><th>ID</th><th>编码</th><th>名称</th><th>描述</th><th>权限</th><th>操作</th></tr>
      <tr v-for="r in roles" :key="r.id">
        <td>{{ r.id }}</td><td>{{ r.code }}</td><td>{{ r.name }}</td>
        <td>{{ r.description }}</td>
        <td style="max-width:420px">{{ (r.permissions || []).join(', ') }}</td>
        <td>
          <button @click="assignPermissions(r)">分配权限</button>
          <button @click="remove(r)">删除</button>
        </td>
      </tr>
    </table>
    <h4>全部权限</h4>
    <p style="color:#555">{{ permissions.map(p => p.id + '=' + p.code).join('，') }}</p>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import http from '../api'

const roles = ref([])
const permissions = ref([])
const form = reactive({ code: '', name: '', description: '' })

async function load() {
  const r = await http.get('/roles')
  roles.value = r.data
  const p = await http.get('/roles/permissions')
  permissions.value = p.data
}

async function create() {
  await http.post('/roles', form)
  form.code = ''
  form.name = ''
  load()
}

async function assignPermissions(r) {
  const input = prompt('输入权限 ID，逗号分隔（见下方权限表）')
  if (input === null) return
  const permissionIds = input.split(',').map(s => Number(s.trim())).filter(Boolean)
  await http.put(`/roles/${r.id}/permissions`, { permissionIds })
  load()
}

async function remove(r) {
  if (!confirm('确认删除该角色？')) return
  await http.delete('/roles/' + r.id)
  load()
}

onMounted(load)
</script>
