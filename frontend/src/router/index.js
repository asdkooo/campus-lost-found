import { createRouter, createWebHashHistory } from 'vue-router'
import Login from '../views/Login.vue'
import LostList from '../views/LostList.vue'
import FoundList from '../views/FoundList.vue'
import Claims from '../views/Claims.vue'
import Review from '../views/Review.vue'
import AdminUsers from '../views/AdminUsers.vue'
import AdminRoles from '../views/AdminRoles.vue'

const routes = [
  { path: '/', redirect: '/lost' },
  { path: '/login', component: Login },
  { path: '/lost', component: LostList },
  { path: '/found', component: FoundList },
  { path: '/claims', component: Claims },
  { path: '/review', component: Review },
  { path: '/admin/users', component: AdminUsers },
  { path: '/admin/roles', component: AdminRoles }
]

const router = createRouter({ history: createWebHashHistory(), routes })

router.beforeEach((to) => {
  if (to.path !== '/login' && !localStorage.getItem('token')) return '/login'
})

export default router
