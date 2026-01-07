<template>
  <el-card class="user-manage">
    <template #header>
      <div class="header-box">
        <span><el-icon style="vertical-align: middle; margin-right: 5px"><User /></el-icon>用户列表管理</span>
        <el-button type="primary" :icon="Refresh" @click="fetchData">刷新数据</el-button>
      </div>
    </template>

    <div class="search-bar">
      <el-input
        v-model="searchKeyword"
        placeholder="输入用户名或昵称搜索..."
        style="width: 300px; margin-right: 15px"
        clearable
        @clear="fetchData"
        @keyup.enter="handleSearch"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
      <el-button type="primary" @click="handleSearch">搜索</el-button>
    </div>

    <el-table 
      :data="tableData" 
      style="width: 100%" 
      v-loading="loading" 
      stripe 
      border
      height="400"
    >
      <el-table-column prop="id" label="ID" width="80" align="center" sortable />
      
      <el-table-column prop="username" label="用户名" width="150" />
      
      <el-table-column prop="nickname" label="昵称" width="150">
        <template #default="scope">
          {{ scope.row.nickname || '未设置' }}
        </template>
      </el-table-column>

      <el-table-column prop="role" label="当前角色" align="center" width="120">
        <template #default="scope">
          <el-tag :type="primary" effect="dark">
            {{ formatRole(scope.row.role) }}
          </el-tag>
        </template>
      </el-table-column>
      
      <el-table-column label="状态" align="center" width="100">
         <template #default>
            <el-tag type="success" size="small" effect="plain">正常</el-tag>
         </template>
      </el-table-column>

      <el-table-column label="操作" align="center" min-width="150">
        <template #default="scope">
          <el-button 
            size="small" 
            type="danger" 
            :icon="Delete" 
            @click="handleDelete(scope.row)"
            :disabled="scope.row.role === 'ADMIN'" 
            title="管理员无法被删除"
          >
            删除用户
          </el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>

  <div class="charts-section">
    <el-row :gutter="20">
      <el-col :span="12">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <span class="chart-title"><el-icon><TrendCharts /></el-icon> 本周新增趋势</span>
          </template>
          <div ref="resumeBarRef" style="height: 320px;"></div>
        </el-card>
      </el-col>
      
      <el-col :span="12">
        <el-card shadow="never" class="chart-card">
          <template #header>
             <span class="chart-title"><el-icon><PieChart /></el-icon> 求职者学历分布</span>
          </template>
          <div ref="eduPieRef" style="height: 320px;"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { Search, Delete, Refresh, User, TrendCharts, PieChart } from '@element-plus/icons-vue'
import { getUserListService, deleteUserService } from '@/api/user' 
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from 'echarts'


const tableData = ref([])
const allData = ref([]) 
const loading = ref(false)
const searchKeyword = ref('')
const resumeBarRef = ref(null) 
const eduPieRef = ref(null)    
let charts = [] 



// 刷新数据
const fetchData = async () => {
  loading.value = true
  try {
    const res = await getUserListService()
    if (res.data.code === 200) {
      allData.value = res.data.data
      if (searchKeyword.value) {
        handleSearch()
      } else {
        tableData.value = res.data.data
      }
    } else {
      ElMessage.error(res.data.message || '获取列表失败')
    }
  } catch (error) {
    console.error(error)
    ElMessage.error('无法连接服务器，请检查后端是否启动')
  } finally {
    loading.value = false
  }
}

// 前端搜索
const handleSearch = () => {
  if (!searchKeyword.value) {
    tableData.value = allData.value
    return
  }
  const keyword = searchKeyword.value.toLowerCase()
  tableData.value = allData.value.filter(user => 
    (user.username && user.username.toLowerCase().includes(keyword)) ||
    (user.nickname && user.nickname.toLowerCase().includes(keyword))
  )
}

// 删除用户
const handleDelete = (row) => {
  ElMessageBox.confirm(
    `警告：确定要删除用户 "${row.username}" 吗？此操作无法撤销！`,
    '删除确认',
    {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(async () => {
    try {
      const res = await deleteUserService(row.id)
      if (res.data.code === 200) {
        ElMessage.success('删除成功')
        tableData.value = tableData.value.filter(item => item.id !== row.id)
        allData.value = allData.value.filter(item => item.id !== row.id)
      } else {
        ElMessage.error(res.data.message || '删除失败')
      }
    } catch (error) {
      ElMessage.error('删除请求出错')
    }
  }).catch(() => {})
}

// 格式化角色显示
const formatRole = (role) => {
  if (!role) return '未知角色'
  const r = role.toUpperCase()
  switch (r) {
    case 'ADMIN': return '管理员'
    case 'HR': case 'RECRUITER': return '招聘者'
    case 'USER': case 'CANDIDATE': return '求职者'
    default: return role
  }
}


const initCharts = () => {
  //综合趋势柱状图 (新增简历 + 新增岗位)
  if (resumeBarRef.value) {
    const resumeBar = echarts.init(resumeBarRef.value)
    
    resumeBar.setOption({
      tooltip: { 
        trigger: 'axis',
        axisPointer: { type: 'shadow' } 
      },
      legend: { 
        data: ['新增简历', '新增岗位'],
        bottom: '0%' 
      },
      grid: { 
        left: '3%', right: '4%', bottom: '10%', top: '10%',
        containLabel: true 
      },
      xAxis: { 
        type: 'category', 
        data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'],
        axisTick: { alignWithLabel: true }
      },
      yAxis: { type: 'value' },
      series: [
        { 
          name: '新增简历', 
          type: 'bar', 
          data: [30, 45, 20, 55, 60, 10, 5], 
          itemStyle: { color: '#587BF3' },
          barGap: '0%' 
        },
        { 
          name: '新增岗位',  
          type: 'bar', 
          data: [40, 25, 16, 85, 12, 60, 31], 
          itemStyle: { color: '#409eff' }
        }
      ]
    })
    charts.push(resumeBar)
  }

  //学历分布饼图
  if (eduPieRef.value) {
    const eduPie = echarts.init(eduPieRef.value)
    eduPie.setOption({
      tooltip: { 
        trigger: 'item',
        formatter: '{b}: {c} ({d}%)'
      },
      legend: { 
        bottom: '0%',
        left: 'center'
      },
      series: [
        {
          name: '学历分布',
          type: 'pie',
          radius: ['35%', '60%'], 
          center: ['50%', '45%'], 
          avoidLabelOverlap: true,
          itemStyle: {
            borderRadius: 5,
            borderColor: '#fff',
            borderWidth: 2
          },
          label: {
            show: true,
            position: 'outside', 
            formatter: '{b}\n{c}人 ({d}%)', 
            fontSize: 12,
            lineHeight: 16
          },
          labelLine: {
            show: true,
            length: 20,   
            length2: 15,  
            smooth: false 
          },
          data: [
            { value: 50, name: '本科', itemStyle: { color: '#409eff' } },
            { value: 30, name: '大专', itemStyle: { color: '#67c23a' } },
            { value: 15, name: '硕士', itemStyle: { color: '#e6a23c' } },
            { value: 5, name: '博士', itemStyle: { color: '#f56c6c' } }
          ]
        }
      ]
    })
    charts.push(eduPie)
  }
}

const handleResize = () => {
  charts.forEach(chart => chart.resize())
}

onMounted(() => {
  fetchData()
  setTimeout(() => {
    initCharts()
  }, 100)
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  charts.forEach(chart => chart.dispose())
})
</script>

<style scoped>
.user-manage {
  border-radius: 8px;
  border: none;
  box-shadow: 0 2px 12px 0 rgba(0,0,0,0.05);
}

.header-box {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: bold;
  font-size: 16px;
  color: #303133;
}

.search-bar {
  margin-bottom: 20px;
  display: flex;
  justify-content: flex-start;
}

.charts-section {
  margin-top: 20px;
}

.chart-card {
  border-radius: 8px;
  border: none;
  box-shadow: 0 2px 12px 0 rgba(0,0,0,0.05);
}

.chart-title {
  font-weight: bold;
  font-size: 15px;
  color: #606266;
  display: flex;
  align-items: center;
  gap: 5px;
}
</style>