<template>
  <div class="audit-layout">
    <div class="category-sidebar">
      <el-menu :default-active="activeCategory" class="sidebar-menu" @select="handleCategorySelect">
        <el-menu-item index="0">
          <el-icon><Clock /></el-icon><span>待审批</span>
        </el-menu-item>
        <el-menu-item index="1">
          <el-icon><CircleCheck /></el-icon><span>已通过</span>
        </el-menu-item>
        <el-menu-item index="2">
          <el-icon><CircleClose /></el-icon><span>已驳回</span>
        </el-menu-item>
      </el-menu>
    </div>

    <div class="job-list-pane">
      <div class="pane-header">
        <el-input v-model="searchQuery" placeholder="搜索职位或公司..." :prefix-icon="Search" clearable />
      </div>
      <el-scrollbar>
        <div 
          v-for="job in filteredJobs" 
          :key="job.id" 
          class="job-brief-card"
          :class="{ 'is-active': activeJobId === job.id }"
          @click="selectJob(job)"
        >
          <div class="card-top">
            <span class="job-name">{{ job.title }}</span>
            <span class="salary-text">{{ job.salary }}</span>
          </div>
          <div class="card-mid">
            <span class="company-name">{{ job.company }}</span>
          </div>
          <div class="card-bottom">
            <span class="location-text">{{ job.location }}</span>
            <el-tag size="small" :type="getStatusTag(job.status)" effect="plain">
              {{ getStatusText(job.status) }}
            </el-tag>
          </div>
        </div>
        <el-empty v-if="filteredJobs.length === 0" description="暂无数据" :image-size="60" />
      </el-scrollbar>
    </div>

    <div class="detail-pane">
      <template v-if="selectedJob">
        <div class="detail-container">
          
          <div class="detail-header">
            <div class="header-left">
              <div class="job-breadcrumb">职位ID: #{{ selectedJob.id }}</div>
              <h1 class="main-title">{{ selectedJob.title }}</h1>
              <div class="quick-tags">
                <el-tag type="danger" effect="light">{{ selectedJob.salary }}</el-tag>
                <el-tag type="info" effect="plain">{{ selectedJob.location }}</el-tag>
                <el-tag type="info" effect="plain">{{ selectedJob.experience }}</el-tag>
              </div>
            </div>
            
            <div class="header-right" v-if="selectedJob.status === 0">
              <el-button plain type="danger" @click="handleAuditAction(2)">驳回</el-button>
              <el-button type="primary" @click="handleAuditAction(1)">通过发布</el-button>
            </div>
          </div>

          <el-divider />

          <div class="detail-section">
            <h3 class="section-title">基本信息</h3>
            <div class="info-grid">
              <div class="grid-item"><span class="label">职位类别</span><span class="value">{{ selectedJob.category || '未分类' }}</span></div>
              <div class="grid-item"><span class="label">招聘人数</span><span class="value">{{ selectedJob.recruitNum || 1 }} 人</span></div>
              <div class="grid-item"><span class="label">工作地点</span><span class="value">{{ selectedJob.location }}</span></div>
              <div class="grid-item"><span class="label">学历要求</span><span class="value">{{ selectedJob.education }}</span></div>
              <div class="grid-item"><span class="label">工作经验</span><span class="value">{{ selectedJob.experience }}</span></div>
              <div class="grid-item"><span class="label">薪资范围</span><span class="value highlight">{{ selectedJob.salary }}</span></div>
            </div>
          </div>

          <div class="detail-section">
            <h3 class="section-title">职位描述</h3>
            <div class="rich-text">{{ selectedJob.description }}</div>
          </div>
          
          <el-divider />

          <div class="detail-section">
            <h3 class="section-title">审批进程</h3>
            <div class="audit-timeline">
              <div class="timeline-node">
                <div class="node-avatar-col">
                  <el-avatar :size="32" class="avatar-hr">HR</el-avatar>
                  <div class="line"></div>
                </div>
                <div class="node-content-col">
                  <div class="node-top">
                    <span class="u-name">{{ selectedJob.company }}</span>
                    <span class="u-action">发起申请</span>
                    <span class="u-time">2026-01-06</span>
                  </div>
                  <div class="node-comment">提交职位审核申请</div>
                </div>
              </div>

              <div class="timeline-node last-node">
                <div class="node-avatar-col">
                   <el-avatar :size="32" class="avatar-admin">管</el-avatar>
                </div>
                <div class="node-content-col">
                  <div class="node-top">
                    <span class="u-name">系统管理员</span>
                    <span class="u-action pending" v-if="selectedJob.status === 0">审批中...</span>
                    <span class="u-action pass" v-else-if="selectedJob.status === 1">已通过</span>
                    <span class="u-action reject" v-else>已驳回</span>
                  </div>
                  
                  <div class="reject-box" v-if="selectedJob.status === 2">
                     <el-icon style="margin-right: 4px; vertical-align: middle;"><WarningFilled /></el-icon>
                     驳回原因：{{ selectedJob.rejectReason || '未填写具体原因' }}
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </template>
      <div v-else class="empty-state"><el-empty description="请从左侧选择一个职位进行审核" /></div>
    </div>

    <el-dialog
      v-model="rejectDialogVisible"
      title="🚫 驳回职位申请"
      width="500px"
      align-center
    >
      <div style="margin-bottom: 10px; color: #666;">请填写驳回原因，以便HR修改后重新提交：</div>
      <el-input
        v-model="rejectReason"
        type="textarea"
        :rows="4"
        placeholder="例如：职位描述含有违规词汇；薪资范围填写不规范..."
        maxlength="200"
        show-word-limit
      />
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="rejectDialogVisible = false">取消</el-button>
          <el-button type="danger" @click="confirmReject">确认驳回</el-button>
        </span>
      </template>
    </el-dialog>

  </div>
</template>

<script setup>
import { ref, computed,onMounted,watch } from 'vue'
import { Clock, CircleCheck, CircleClose, Search, WarningFilled } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'
// --- 状态定义 ---
const activeCategory = ref('0')
const searchQuery = ref('')
const activeJobId = ref(null)
const selectedJob = ref(null)
const rejectDialogVisible = ref(false)
const rejectReason = ref('')
const allJobs = ref([])
const loading = ref(false)

//获取审核列表
const fetchData = async() =>{
  loading.value = true
  try {
    const res =await request.get('/api/job/audit/list',{
      params:{status : activeCategory.value}
    })
    if(res.data.code === 200){
      allJobs.value = res.data.data
    }
  }catch(error){
    ElMessage.error('获取列表失败')
  }finally{
    loading.value = false
  }
}

//监听分类
watch(activeCategory,() =>{
  selectedJob.value = null
  activeJobId.value = null
  fetchData()
})

//提交审核结果
  const submitAuditResult = async(status , reason = '')=>{
    try{
      const res = await request.post('/api/job/audit',{
        id:selectedJob.value.id,
        status:status,
        rejectReason:reason
      })
      if(res.data.code === 200){
        ElMessage.success(status === 1 ? '职位已发布' :'已驳回申请')
        rejectDialogVisible.value = false
        selectedJob.value = null
        fetchData()
      }else{
        ElMessage.error(res.data.msg||'操作失败')
      }
    }catch(error){
      ElMessage.error('网络错误')
    }
  }

const filteredJobs = computed(() => {
  return allJobs.value.filter(job => {
    const matchStatus = job.status.toString() === activeCategory.value
    const matchSearch = job.title.includes(searchQuery.value) || job.company.includes(searchQuery.value)
    return matchStatus && matchSearch
  })
})

const selectJob = (job) => {
  activeJobId.value = job.id
  selectedJob.value = job
}

const handleCategorySelect = (index) => {
  activeCategory.value = index
  selectedJob.value = null
  activeJobId.value = null
}

const getStatusTag = (s) => s === 0 ? 'warning' : (s === 1 ? 'success' : 'danger')
const getStatusText = (s) => s === 0 ? '待审批' : (s === 1 ? '已通过' : '已驳回')


// 1. 点击按钮时的预处理
const handleAuditAction = (status) => {
  if (status === 1) {
    // 如果是“通过”，直接提交
    submitAuditResult(1)
  } else {
    // 如果是“驳回”，先打开弹窗
    rejectReason.value = '' // 清空上次的内容
    rejectDialogVisible.value = true
  }
}

// 2. 确认驳回
const confirmReject = () => {
  if (!rejectReason.value.trim()) {
    ElMessage.warning('请务必填写驳回原因')
    return
  }
  submitAuditResult(2, rejectReason.value)
  rejectDialogVisible.value = false
}
onMounted(() => {
  fetchData()
})

</script>

<style scoped>
/* 保持原有布局样式 */
.audit-layout { display: flex; height: calc(100vh - 64px); background-color: #f7f8fa; }
.category-sidebar { width: 160px; background: #fff; border-right: 1px solid #eee; }
.sidebar-menu { border: none; padding-top: 10px; }

.job-list-pane { width: 300px; background: #fff; border-right: 1px solid #eee; display: flex; flex-direction: column; }
.pane-header { padding: 12px; border-bottom: 1px solid #f2f2f2; }
.job-brief-card { padding: 16px; border-bottom: 1px solid #f7f7f7; cursor: pointer; transition: 0.2s; }
.job-brief-card:hover { background: #f5f7fa; }
.job-brief-card.is-active { background: #eef6ff; border-right: 3px solid #409eff; }
.card-top { display: flex; justify-content: space-between; font-weight: 600; color: #333; margin-bottom: 6px; }
.salary-text { color: #f56c6c; font-size: 14px; }
.card-mid { font-size: 13px; color: #666; margin-bottom: 6px; }
.card-bottom { display: flex; justify-content: space-between; align-items: center; }
.location-text { font-size: 12px; color: #999; }

.detail-pane { flex: 1; background: #fff; overflow-y: auto; }
.detail-container { max-width: 900px; margin: 0 auto; padding: 30px 40px; }
.detail-header { display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 20px; }
.job-breadcrumb { font-size: 12px; color: #999; margin-bottom: 5px; }
.main-title { margin: 0 0 10px 0; font-size: 24px; color: #1f2329; }
.quick-tags { display: flex; gap: 8px; }
.detail-section { margin-bottom: 35px; }
.section-title { font-size: 16px; font-weight: 600; color: #1f2329; margin-bottom: 15px; border-left: 4px solid #409eff; padding-left: 10px; }

.info-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 20px; background: #f5f6f7; padding: 20px; border-radius: 6px; }
.grid-item { display: flex; flex-direction: column; }
.grid-item .label { font-size: 12px; color: #8f959e; margin-bottom: 4px; }
.grid-item .value { font-size: 14px; color: #1f2329; font-weight: 500; }
.grid-item .highlight { color: #f56c6c; font-weight: bold; }
.rich-text { font-size: 14px; line-height: 1.8; color: #1f2329; white-space: pre-wrap; }

/* 审批流样式 */
.audit-timeline { margin-top: 10px; }
.timeline-node { display: flex; gap: 15px; min-height: 60px; }
.node-avatar-col { display: flex; flex-direction: column; align-items: center; width: 40px; }
.avatar-hr { background: #ff9a2e; font-size: 12px; }
.avatar-admin { background: #3370ff; font-size: 14px; }
.line { width: 2px; background: #dee0e3; flex: 1; margin: 5px 0; }
.last-node .line { display: none; }
.node-content-col { flex: 1; padding-bottom: 20px; }
.node-top { display: flex; align-items: center; gap: 10px; font-size: 14px; margin-bottom: 6px; }
.u-name { font-weight: 600; color: #1f2329; }
.u-action { color: #646a73; }
.u-action.pass { color: #3370ff; font-weight: 600; }
.u-action.reject { color: #f54a45; font-weight: 600; }
.u-time { margin-left: auto; font-size: 12px; color: #8f959e; }
.node-comment { font-size: 13px; color: #646a73; background: #f5f6f7; padding: 8px 12px; border-radius: 4px; display: inline-block; }

/* 🟢 驳回原因样式 */
.reject-box { 
  margin-top: 8px; 
  font-size: 13px; 
  color: #f54a45; 
  background: #fff2f1; 
  padding: 10px 12px; 
  border-radius: 4px;
  border: 1px solid #ffccc7;
}
.empty-state { display: flex; align-items: center; justify-content: center; height: 100%; }
</style>