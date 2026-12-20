<template>
  <div>
    <h3>拾物列表</h3>
    <div style="margin-bottom:10px">
      <input v-model="keyword" placeholder="按名称搜索" />
      <select v-model="status">
        <option value="">全部状态</option>
        <option value="PENDING_REVIEW">待审核</option>
        <option value="PUBLISHED">已发布</option>
        <option value="REJECTED">已驳回</option>
        <option value="CLAIMED">已认领</option>
        <option value="RETURNED">已归还</option>
      </select>
      <button @click="load(1)">查询</button>
    </div>
    <form @submit.prevent="create" style="margin-bottom:12px">
      <input v-model="form.name" placeholder="物品名称" required />
      <input v-model="form.category" placeholder="分类" />
      <input v-model="form.place" placeholder="拾到地点" />
      <input v-model="form.description" placeholder="描述" />
      <button type="submit">发布拾物</button>
    </form>
    <table border="1" cellspacing="0" cellpadding="6">
      <tr><th>ID</th><th>名称</th><th>分类</th><th>地点</th><th>状态</th><th>操作</th></tr>
      <tr v-for="i in records" :key="i.id">
        <td>{{ i.id }}</td><td>{{ i.name }}</td><td>{{ i.category }}</td>
        <td>{{ i.place }}</td><td>{{ i.status }}</td>
        <td>
          <button v-if="i.status === 'PUBLISHED'" @click="claim(i)">申请认领</button>
          <button @click="remove(i)">删除</button>
        </td>
      </tr>
    </table>
    <p>
      <button :disabled="page <= 1" @click="load(page - 1)">上一页</button>
      第 {{ page }} 页 / 共 {{ total }} 条
      <button @click="load(page + 1)">下一页</button>
    </p>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import http from '../api'

const records = ref([])
const total = ref(0)
const page = ref(1)
const size = 10
const keyword = ref('')
const status = ref('')
const form = reactive({ name: '', category: '', place: '', description: '' })

async function load(p) {
  page.value = p
  const res = await http.get('/found', { params: { page: p, size, keyword: keyword.value, status: status.value } })
  records.value = res.data.records
  total.value = res.data.total
}

async function create() {
  await http.post('/found', form)
  form.name = ''
  load(1)
}

async function claim(item) {
  const proof = prompt('填写认领证明（如物品特征）')
  if (proof === null) return
  await http.post('/claims', { itemType: 'FOUND', itemId: item.id, proof })
  alert('已提交认领申请，等待审核')
}

async function remove(item) {
  if (!confirm('确认删除？')) return
  await http.delete('/found/' + item.id)
  load(page.value)
}

onMounted(() => load(1))
</script>
