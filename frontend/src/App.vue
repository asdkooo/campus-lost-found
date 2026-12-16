<template>
  <div>
    <header v-if="!isLogin" style="display:flex;gap:12px;align-items:center;padding:10px 16px;border-bottom:1px solid #ddd">
      <strong>校园失物招领</strong>
      <router-link v-if="has('lost:view')" to="/lost">失物</router-link>
      <router-link v-if="has('found:view')" to="/found">拾物</router-link>
      <router-link v-if="has('claim:view')" to="/claims">我的认领</router-link>
      <router-link v-if="has('lost:review') || has('claim:review')" to="/review">审核中心</router-link>
      <router-link v-if="has('user:manage')" to="/admin/users">用户管理</router-link>
      <router-link v-if="has('role:manage')" to="/admin/roles">角色管理</router-link>
      <span style="margin-left:auto">{{ me.username }}（{{ rolesText }}）</span>
      <button @click="logout">退出</button>
    </header>
    <main style="padding:16px">
      <router-view />
    </main>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import http from './api'

const route = useRoute()
const router = useRouter()
const me = ref({ username: '', roles: [], permissions: [] })
const isLogin = computed(() => route.path === '/login')
const rolesText = computed(() => (me.value.roles || []).join(','))

function has(perm) {
  return (me.value.permissions || []).includes(perm)
}

async function loadMe() {
  if (!localStorage.getItem('token')) return
  const res = await http.get('/auth/me')
  me.value = res.data
}

async function logout() {
  try { await http.post('/auth/logout') } catch (e) { /* 已失效也退出 */ }
  localStorage.removeItem('token')
  router.push('/login')
}

onMounted(loadMe)
</script>
