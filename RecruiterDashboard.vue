<template>
  <div class="hr-dashboard">
    <el-row :gutter="20" class="mb-20">
      <el-col :span="6">
        <el-card shadow="hover" class="data-card">
          <div class="card-title">在招职位</div>
          <div class="card-num text-blue">{{ myJobs.length }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="data-card">
          <div class="card-title">收到简历</div>
          <div class="card-num text-orange">128</div> </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="data-card">
          <div class="card-title">今日浏览</div>
          <div class="card-num text-green">1,024</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="action-card" @click="goToPost">
          <el-icon :size="24"><Plus /></el-icon>
          <div>发布新职位</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="mb-20">
      <el-col :span="14">
        <el-card shadow="never" header="招聘漏斗分析">
          <div ref="funnelChartRef" style="height: 300px;"></div>
        </el-card>
      </el-col>
      <el-col :span="10">
        <el-card shadow="never" header="候选人学历分布">
          <div ref="pieChartRef" style="height: 300px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never" class="list-card">
      <template #header>
        <div class="flex-between">
          <span>我发布的职位</span>
          <el-button link type="primary" @click="fetchMyJobs">刷新</el-button>
        </div>
      </template>
      <el-table :data="myJobs" height="300" style="width: 100%">
        <el-table-column prop="title" label="职位名称" width="200" />
        <el-table-column prop="recruitNum" label="招聘人数" align="center" width="100" />
        <el-table-column prop="createTime" label="发布时间" width="180" />
        <el-table-column label="状态" align="center" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="150">
          <template #default="{ row }">
            <el-button link type="primary" size="small">编辑</el-button>
            <el-button link type="danger" size="small" v-if="row.status!==1">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted,onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { Plus } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import request from '@/utils/request'

const router = useRouter()
const myJobs = ref([])
const pieChartRef = ref(null)
const funnelChartRef = ref(null)

const fetchMyJobs = async () => {
  const res = await request.get('/api/job/list/active') 
  if(res.data.code === 200) myJobs.value = res.data.data
}

const initCharts = () => {
  if (pieChartRef.value) {
    const pieChart = echarts.init(pieChartRef.value)
    pieChart.setOption({
      tooltip: { trigger: 'item' },
      legend: { bottom: 0, left: 'center' },
      series: [{
        name: '学历分布',
        type: 'pie',
        radius: ['40%', '65%'], 
        center: ['50%', '45%'],
        itemStyle: { borderRadius: 5, borderColor: '#fff', borderWidth: 2 },
        label: {
          show: true,
          position: 'outside',
          formatter: '{b}\n{d}%',
          color: '#333'
        },
        labelLine: {
          show: true,
          length: 15,
          length2: 20,
          smooth: true
        },
        data: [
          { value: 50, name: '本科', itemStyle: { color: '#409eff' }},
          { value: 30, name: '大专', itemStyle: { color: '#67c23a' }},
          { value: 15, name: '硕士', itemStyle: { color: '#e6a23c' }},
          { value: 5, name: '博士', itemStyle: { color: '#f56c6c' }}
        ]
      }]
    })
  }
  
  // 2. 漏斗图 (展示招聘效率)
  if (funnelChartRef.value) {
    const funnelChart = echarts.init(funnelChartRef.value)
    funnelChart.setOption({
      tooltip: { trigger: 'item' },
      series: [{
        name: '招聘转化',
        type: 'funnel',
        left: '10%', top: 10, bottom: 10, width: '80%',
        min: 0, max: 100,
        minSize: '0%', maxSize: '100%',
        sort: 'descending',
        label: { show: true, position: 'inside' },
        data: [
          { value: 100, name: '简历投递' },
          { value: 60, name: '通过初筛' },
          { value: 40, name: '安排面试' },
          { value: 20, name: '发放Offer' },
          { value: 10, name: '成功入职' }
        ]
      }]
    })
  }
}
const handleResize = () => {
  if (pieChartRef.value) {
    echarts.getInstanceByDom(pieChartRef.value)?.resize()
  }
  if (funnelChartRef.value) {
    echarts.getInstanceByDom(funnelChartRef.value)?.resize()
  }
}

const getStatusType = (s) => s===1?'success':(s===2?'danger':'warning')
const getStatusText = (s) => s===1?'已发布':(s===2?'已驳回':'审核中')
const goToPost = () => router.push('/home/jobadd')

onMounted(() => {
  fetchMyJobs()
  setTimeout(initCharts, 100)
  window.addEventListener('resize', handleResize)
})
onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  if (pieChartRef.value) echarts.getInstanceByDom(pieChartRef.value)?.dispose()
  if (funnelChartRef.value) echarts.getInstanceByDom(funnelChartRef.value)?.dispose()
})
</script>

<style scoped>
.hr-dashboard { padding: 20px; overflow-y: auto; height: 100%; }
.mb-20 { margin-bottom: 20px; }
.data-card { text-align: center; height: 120px; display: flex; flex-direction: column; justify-content: center; }
.card-title { color: #909399; font-size: 14px; margin-bottom: 10px; }
.card-num { font-size: 28px; font-weight: bold; }
.text-blue { color: #409eff; }
.text-orange { color: #e6a23c; }
.text-green { color: #67c23a; }

.action-card {
  height: 120px; display: flex; align-items: center; justify-content: center;
  cursor: pointer; background-color: #f0f9eb; border: 1px dashed #67c23a; color: #67c23a;
  transition: all 0.3s;
}
.action-card:hover { background-color: #e1f3d8; transform: scale(1.02); }
.flex-between { display: flex; justify-content: space-between; align-items: center; }
</style>