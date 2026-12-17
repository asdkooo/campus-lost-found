<template>
  <div style="max-width:360px;margin:60px auto">
    <h2>{{ mode === 'login' ? '登录' : '注册' }}</h2>
    <p><input v-model="form.username" placeholder="用户名" style="width:100%" /></p>
    <p><input v-model="form.password" type="password" placeholder="密码（至少6位，含字母和数字）" style="width:100%" /></p>
    <p v-if="mode === 'register'"><input v-model="form.nickname" placeholder="昵称（可选）" style="width:100%" /></p>
    <p style="color:red">{{ error }}</p>
    <button @click="submit" style="width:100%">{{ mode === 'login' ? '登录' : '注册' }}</button>
    <p>
      <a href="#" @click.prevent="mode = mode === 'login' ? 'register' : 'login'">
        {{ mode === 'login' ? '没有账号？去注册' : '已有账号？去登录' }}
      </a>
    </p>
    <p style="color:#888;font-size:12px">演示账号：admin/Admin@123、auditor/Audit@123、student/Student@123</p>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import http from '../api'

const router = useRouter()
const mode = ref('login')
const error = ref('')
const form = reactive({ username: '', password: '', nickname: '' })

async function submit() {
  error.value = ''
  try {
    if (mode.value === 'register') {
      await http.post('/auth/register', form)
      mode.value = 'login'
      error.value = '注册成功，请登录'
      return
    }
    const res = await http.post('/auth/login', form)
    localStorage.setItem('token', res.data.token)
    router.push('/lost').then(() => location.reload())
  } catch (e) {
    error.value = e.message || '操作失败'
  }
}
</script>
