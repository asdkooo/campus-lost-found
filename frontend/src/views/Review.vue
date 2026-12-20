<template>
  <div>
    <h3>审核中心</h3>
    <h4>待审核失物</h4>
    <table border="1" cellspacing="0" cellpadding="6">
      <tr><th>ID</th><th>名称</th><th>地点</th><th>操作</th></tr>
      <tr v-for="i in lostPending" :key="i.id">
        <td>{{ i.id }}</td><td>{{ i.name }}</td><td>{{ i.place }}</td>
        <td>
          <button @click="reviewItem('lost', i.id, true)">通过</button>
          <button @click="reviewItem('lost', i.id, false)">驳回</button>
        </td>
      </tr>
    </table>
    <h4>待审核拾物</h4>
    <table border="1" cellspacing="0" cellpadding="6">
      <tr><th>ID</th><th>名称</th><th>地点</th><th>操作</th></tr>
      <tr v-for="i in foundPending" :key="i.id">
        <td>{{ i.id }}</td><td>{{ i.name }}</td><td>{{ i.place }}</td>
        <td>
          <button @click="reviewItem('found', i.id, true)">通过</button>
          <button @click="reviewItem('found', i.id, false)">驳回</button>
        </td>
      </tr>
    </table>
    <h4>待审核认领</h4>
    <table border="1" cellspacing="0" cellpadding="6">
      <tr><th>ID</th><th>类型</th><th>物品ID</th><th>申请人</th><th>证明</th><th>操作</th></tr>
      <tr v-for="c in claimPending" :key="c.id">
        <td>{{ c.id }}</td><td>{{ c.itemType }}</td><td>{{ c.itemId }}</td>
        <td>{{ c.applicantId }}</td><td>{{ c.proof }}</td>
        <td>
          <button @click="reviewClaim(c.id, true)">通过</button>
          <button @click="reviewClaim(c.id, false)">驳回</button>
        </td>
      </tr>
    </table>
    <h4>确认归还（已认领物品）</h4>
    <p>
      <button @click="markReturned('lost')">失物归还</button>
      <button @click="markReturned('found')">拾物归还</button>
      <span style="color:#888">（输入物品 ID 操作）</span>
    </p>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import http from '../api'

const lostPending = ref([])
const foundPending = ref([])
const claimPending = ref([])

async function load() {
  const lost = await http.get('/lost', { params: { status: 'PENDING_REVIEW', page: 1, size: 50 } })
  lostPending.value = lost.data.records
  const found = await http.get('/found', { params: { status: 'PENDING_REVIEW', page: 1, size: 50 } })
  foundPending.value = found.data.records
  const claims = await http.get('/claims', { params: { status: 'PENDING', page: 1, size: 50 } })
  claimPending.value = claims.data.records
}

async function reviewItem(type, id, approve) {
  await http.put(`/${type}/${id}/review`, { approve })
  load()
}

async function reviewClaim(id, approve) {
  await http.put(`/claims/${id}/review`, { approve })
  load()
}

async function markReturned(type) {
  const id = prompt('输入已认领物品的 ID')
  if (!id) return
  await http.put(`/${type}/${id}/return`)
  alert('已确认归还')
  load()
}

onMounted(load)
</script>
