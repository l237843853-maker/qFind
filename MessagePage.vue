<template>
  <div class="message-page">
    <el-card class="message-container" shadow="never">
      <template #header>
        <div class="header">
          <div class="header-left">
            <h2><el-icon><Bell /></el-icon> 投递消息</h2>
            <el-tag v-if="messages.length > 0" type="info">共 {{ messages.length }} 条投递动态</el-tag>
          </div>
          <div class="header-right">
            <el-button type="success" :icon="Download" @click="handleExport">导出 Excel</el-button>
            <el-button type="primary" :icon="Upload" @click="triggerFileSelect">导入 Excel</el-button>
            <input ref="fileInputRef" type="file" accept=".xlsx,.xls" style="display: none" @change="onFileChange"/>
            <el-button :icon="Refresh" @click="fetchMessages" :loading="loading">刷新动态</el-button>
          </div>
        </div>
      </template>

      <div class="message-list" v-loading="loading">
        <el-empty v-if="messages.length === 0" description="暂无共享动态" />
        
        <div v-else class="messages">
          <div v-for="message in messages" :key="message.id" class="message-item">
            <div class="message-icon">
              <el-icon :size="24" color="#67C23A"><SuccessFilled /></el-icon>
            </div>

            <div class="message-content">
              <div class="message-header">
                <span class="message-title">{{ message.title }}</span>
                <el-tag type="success" size="small">职位相关</el-tag>
              </div>
              <div class="message-body">
                <p class="message-text">{{ message.content }}</p>
                <div class="message-meta">
                  <span><el-icon><Calendar /></el-icon> {{ formatTime(message.time) }}</span>
                  <span><el-icon><User /></el-icon> 投递人：{{ message.sender }}</span>
                </div>
              </div>
            </div>

            <div class="message-actions">
              <el-button type="primary" size="small" plain @click="viewResume(message.applicantId)">
                查看简历
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </el-card>

    <el-dialog 
      v-model="resumeVisible" 
      title="个人简历详情" 
      width="900px" 
      destroy-on-close
    >
      <div class="resume-wrapper" v-if="resumeVisible && currentApplicant && currentApplicant.nickname">
        <div class="resume-header">
          <div class="avatar-container">
            <el-avatar :size="100" :src="currentApplicant.avatar">
              {{ (currentApplicant.nickname || '匿').charAt(0) }}
            </el-avatar>
          </div>
          <div class="header-main">
            <div class="name-box">
              <h1 class="user-name">{{ currentApplicant.nickname }}</h1>
              <span class="job-tag">{{ currentApplicant.currentPosition || '高级工程师' }}</span>
            </div>
            <div class="quick-info">
              <span><el-icon><User /></el-icon> {{ currentApplicant.gender || '保密' }} | {{ calculateAge(currentApplicant.birthday) }}岁</span>
              <span><el-icon><Phone /></el-icon> {{ currentApplicant.phone }}</span>
              <span><el-icon><Message /></el-icon> {{ currentApplicant.email }}</span>
              <span><el-icon><Location /></el-icon> {{ currentApplicant.city }}</span>
            </div>
          </div>
        </div>

        <div class="resume-content">
          <div class="info-block">
            <h3 class="block-title">基本信息</h3>
            <el-descriptions :column="2" border>
              <el-descriptions-item label="姓名">{{ currentApplicant.nickname }}</el-descriptions-item>
              <el-descriptions-item label="性别">{{ currentApplicant.gender }}</el-descriptions-item>
              <el-descriptions-item label="年龄">{{ calculateAge(currentApplicant.birthday) }}</el-descriptions-item>
              <el-descriptions-item label="出生日期">{{ currentApplicant.birthday || '未填写' }}</el-descriptions-item>
              <el-descriptions-item label="联系电话">{{ currentApplicant.phone }}</el-descriptions-item>
              <el-descriptions-item label="电子邮箱">{{ currentApplicant.email }}</el-descriptions-item>
              <el-descriptions-item label="现居城市">{{ currentApplicant.city }}</el-descriptions-item>
              <el-descriptions-item label="详细地址">{{ currentApplicant.address || '暂未填写' }}</el-descriptions-item>
              <el-descriptions-item label="工作年限">{{ currentApplicant.workYears }}</el-descriptions-item>
              <el-descriptions-item label="最高学历">{{ educationMap[currentApplicant.education] || currentApplicant.education }}</el-descriptions-item>
              <el-descriptions-item label="毕业院校">{{ currentApplicant.school }}</el-descriptions-item>
              <el-descriptions-item label="专业方向">{{ currentApplicant.major }}</el-descriptions-item>
            </el-descriptions>
          </div>

          <div class="info-block" style="margin-top: 20px;">
            <h3 class="block-title">自我介绍</h3>
            <div class="introduction-text">
              {{ currentApplicant.introduction || '该用户暂未填写自我介绍。' }}
            </div>
          </div>
        </div>
      </div>
      <el-skeleton v-else :rows="10" animated />
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Bell, Refresh, SuccessFilled, User, Calendar, Phone, Message, Location,Download, Upload } from '@element-plus/icons-vue'
import request from '@/utils/request' 
import dayjs from 'dayjs'

const fileInputRef = ref(null)
const messages = ref([])
const loading = ref(false)
const resumeVisible = ref(false)
const currentApplicant = ref(null) 
const educationMap = {
  'high-school': '高中',
  'bachelor': '本科',
  'master': '硕士',
  'doctor': '博士',
  'other': '其他'
};


// 导出按钮点击事件
const handleExport = () => {
  
  const exportUrl = 'http://localhost:8080/job/export';
  window.location.href = exportUrl;
  ElMessage.success('正在下载投递记录...');
};

const triggerFileSelect = () => {
  if (fileInputRef.value) {
    fileInputRef.value.click()
  } else {
    ElMessage.error('文件选择器未就绪')
  }
}
const onFileChange = async (event) => {
  const rawFile = event.target.files[0]
  if (!rawFile) return

  if (!rawFile.name.endsWith('.xlsx') && !rawFile.name.endsWith('.xls')) {
    ElMessage.error('请上传 Excel 文件')
    event.target.value = ''
    return
  }

  const formData = new FormData()
  formData.append('file', rawFile)

  try {
    const res = await request.post('/job/import', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })

    if (res.data.code === 200) {
      ElMessage.success(res.data.msg || '导入成功')
      fetchMessages() // 🔄 刷新页面数据
    } else {
      ElMessage.error(res.data.msg || '导入失败')
    }
  } catch (e) {
    ElMessage.error('导入失败')
  } finally {
    // 允许再次选择同一个文件
    event.target.value = ''
  }
}








// 计算年龄函数
const calculateAge = (birthday) => {
  if (!birthday) return '未知'
  try {
    const birthDate = new Date(birthday)
    if (isNaN(birthDate.getTime())) return '未知'
    const today = new Date()
    let age = today.getFullYear() - birthDate.getFullYear()
    const m = today.getMonth() - birthDate.getMonth()
    if (m < 0 || (m === 0 && today.getDate() < birthDate.getDate())) {
      age--
    }
    return age
  } catch (e) {
    return '未知'
  }
}

//显示所有人的投递消息
const fetchMessages = async () => {
  loading.value = true
  try {
    const res = await request.get('/api/job/public-messages')
    if (res.data && res.data.code === 200) {
      const rawData = res.data.data || []
      messages.value = rawData.map(item => ({
        id: item.id,
        applicantId: item.userId, 
        title: `${item.userId || '匿名用户'} 提交了申请`,
        content: `投递了 ${item.company} 的 ${item.jobTitle} 职位。`,
        time: item.applyTime,
        sender: item.userId,
      }))
    }
  } catch (error) {
    ElMessage.error('无法加载动态数据')
  } finally {
    loading.value = false
  }
}

// 查看投递者简历
const viewResume = async (nickname) => {
  if (!nickname || nickname === 'undefined') {
    ElMessage.warning('无法识别该投递者')
    return
  }
  

  currentApplicant.value = null
  
  try {
    const res = await request.get(`/user/info/byNickname/${nickname}`)
    if (res.data.code === 200) {
      currentApplicant.value = res.data.data
      resumeVisible.value = true
    } else {
      ElMessage.error(res.data.message || '获取简历详情失败')
    }
  } catch (e) {
    ElMessage.error("后端接口异常，请确认 /user/info/byNickname 是否正确")
  }
}

const formatTime = (time) => dayjs(time).format('YYYY-MM-DD HH:mm')

onMounted(fetchMessages)
</script>

<style scoped>
.message-page { padding: 20px; }
.message-item { 
  display: flex; padding: 16px; border: 1px solid #ebeef5; 
  border-radius: 8px; margin-bottom: 12px; transition: 0.3s;
  align-items: center; gap: 15px;
}
.message-item:hover { background-color: #f5f7fa; }
.message-content { flex: 1; }
.message-title { font-weight: bold; font-size: 16px; }
.message-meta { display: flex; gap: 20px; font-size: 12px; color: #909399; margin-top: 8px; }
.message-meta span { display: flex; align-items: center; gap: 4px; }

/* 简历样式 */
.resume-header {
  background: linear-gradient(135deg, #6a82fb, #a033ff);
  padding: 40px;
  color: white;
  display: flex;
  align-items: center;
  border-radius: 8px 8px 0 0;
}
.avatar-container {
  margin-right: 30px;
  border: 4px solid rgba(255, 255, 255, 0.3);
  border-radius: 50%;
}
.name-box { display: flex; align-items: center; gap: 15px; margin-bottom: 10px; }
.user-name { font-size: 28px; margin: 0; }
.job-tag { font-size: 16px; background: rgba(255,255,255,0.2); padding: 2px 10px; border-radius: 4px; }
.quick-info { display: flex; gap: 20px; font-size: 14px; opacity: 0.8; }
.quick-info span { display: flex; align-items: center; gap: 5px; }

.resume-content { padding: 30px; background: #fff; }
.block-title {
  color: #409eff;
  font-size: 16px;
  margin-bottom: 15px;
  border-left: 4px solid #409eff;
  padding-left: 10px;
}
.introduction-text {
  background: #fdfdfd;
  padding: 20px;
  border: 1px solid #f0f0f0;
  line-height: 1.8;
  color: #666;
  white-space: pre-line;
}
</style>