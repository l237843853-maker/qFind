<template>
  <div class="home-container">
    <component :is="currentComponent" />
  </div>
</template>

<script setup>
import { shallowRef, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import SeekerDashboard from './components/SeekerDashboard.vue'
import RecruiterDashboard from './components/RecruiterDashboard.vue'

const currentComponent = shallowRef(null)
const router = useRouter()

onMounted(() => {
  const userStr = localStorage.getItem('userInfo')
  if (!userStr) {
    router.push('/login')
    return
  }
  
  const user = JSON.parse(userStr)
  // 根据角色判断 
  if (['HR', 'RECRUITER'].includes(user.role?.toUpperCase())) {
    currentComponent.value = RecruiterDashboard
  } else {
    currentComponent.value = SeekerDashboard
  }
})
</script>

<style scoped>
.home-container {
  width: 100%;
  height: calc(100vh - 60px); /* 减去顶部导航高度 */
  background-color: #f5f7fa;
  overflow: hidden;
}
</style>