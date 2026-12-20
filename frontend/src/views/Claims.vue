<template>
  <div>
    <h3>认领单（我的 / 全部）</h3>
    <table border="1" cellspacing="0" cellpadding="6">
      <tr><th>ID</th><th>类型</th><th>物品ID</th><th>申请人</th><th>证明</th><th>状态</th><th>操作</th></tr>
      <tr v-for="c in records" :key="c.id">
        <td>{{ c.id }}</td><td>{{ c.itemType }}</td><td>{{ c.itemId }}</td>
        <td>{{ c.applicantId }}</td><td>{{ c.proof }}</td><td>{{ c.status }}</td>
        <td><button @click="remove(c)">删除</button></td>
      </tr>
    </table>
    <p>共 {{ total }} 条</p>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import http from '../api'

const records = ref([])
const total = ref(0)

async function load() {
  const res = await http.get('/claims', { params: { page: 1, size: 50 } })
  records.value = res.data.records
  total.value = res.data.total
}

async function remove(c) {
  if (!confirm('确认删除？')) return
  await http.delete('/claims/' + c.id)
  load()
}

onMounted(load)
</script>
