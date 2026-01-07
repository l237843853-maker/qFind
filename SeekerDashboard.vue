<template>
  <div class="seeker-dashboard">
    <div class="search-header">
      <div class="search-box">
        <el-input 
          placeholder="搜索职位 、公司..." 
          v-model="query.keyword" 
          class="input-with-select"
          @keyup.enter="handleSearch"
        >
          <template #prepend>
            <el-select v-model="query.city" placeholder="地点" style="width: 100px;">
              <el-option label="不限" value=""></el-option>
              <el-option label="上海" value="上海"></el-option>
              <el-option label="北京" value="北京"></el-option>
              <el-option label="深圳" value="深圳"></el-option>
              <el-option label="杭州" value="杭州"></el-option>
            </el-select>
          </template>
          <template #append>
            <el-button icon="el-icon-search" @click="handleSearch">搜索</el-button>
          </template>
        </el-input>
      </div>
      
      <div class="filter-tags">
        <span class="filter-label">热门搜索：</span>
        <el-tag size="small" type="info" class="clickable-tag" @click="quickSearch('Java')">Java</el-tag>
        <el-tag size="small" type="info" class="clickable-tag" @click="quickSearch('前端')">前端</el-tag>
        <el-tag size="small" type="info" class="clickable-tag" @click="quickSearch('实习')">实习</el-tag>
      </div>
    </div>

    <div class="main-container" v-loading="loading">
      
      <div class="job-list-wrapper">
        <div class="list-header">
          <span>共找到 {{ jobList.length }} 个高薪职位</span> 
        </div>
        
        <div class="job-list-content">
          <div 
            v-for="job in jobList" 
            :key="job.id" 
            class="job-card-item"
            :class="{ 'is-active': currentJob && currentJob.id === job.id }"
            @click="selectJob(job)"
          >
            <div class="card-top">
              <h4 class="job-title">{{ job.title }}</h4>
              <span class="job-salary">{{ job.salary }}</span>
            </div>
            <div class="card-mid">
              <el-tag size="mini" type="info" effect="plain">{{ job.city || '地点不限' }}</el-tag>
              <el-tag size="mini" type="info" effect="plain">{{ job.exp || '经验不限' }}</el-tag>
              <el-tag size="mini" type="info" effect="plain">{{ job.degree || '学历不限' }}</el-tag>
            </div>
            <div class="card-bot">
              <span class="company-name">{{ job.company }}</span>
              <span class="post-time">最新</span>
            </div>
          </div>

          <div v-if="jobList.length === 0 && !loading" class="empty-list">
             <p>暂无符合条件的职位</p>
          </div>
        </div>
      </div>

      <div class="job-detail-wrapper">
        
        <div v-if="!currentJob" class="empty-state">
          <i class="el-icon-document" style="font-size: 60px; color: #eee; margin-bottom: 20px;"></i>
          <p>请在左侧选择一个职位查看详情</p>
        </div>

        <div v-else class="detail-content">
          <div class="detail-header">
            <div class="header-left">
              <div class="title-row">
                <h1>{{ currentJob.title }}</h1>
                <span class="salary-large">{{ currentJob.salary }}</span>
              </div>
              <div class="tags-row">
                <span><i class="el-icon-location-outline"></i> {{ currentJob.city }}</span>
                <el-divider direction="vertical"></el-divider>
                <span><i class="el-icon-suitcase"></i> {{ currentJob.exp }}</span>
                <el-divider direction="vertical"></el-divider>
                <span><i class="el-icon-school"></i> {{ currentJob.degree }}</span>
              </div>
            </div>
            <div class="header-right">
              <el-button type="primary" size="medium" @click="handleApply">立即投递</el-button>
              <el-button size="medium" icon="el-icon-star-off">收藏</el-button>
            </div>
          </div>

          <el-divider></el-divider>

          <div class="detail-section">
            <h3>职位描述</h3>
            <div class="rich-text" style="white-space: pre-wrap;">
              {{ currentJob.description || '暂无详细描述' }}
            </div>
          </div>

          <div class="detail-section company-section">
            <h3>公司信息</h3>
            <div class="company-card">
              <div class="company-logo">
                 <i class="el-icon-office-building"></i>
              </div>
              <div class="company-desc">
                <h4>{{ currentJob.company }}</h4>
                <p>行业领先 · 融资未公开</p>
                <p class="address">工作地点：{{ currentJob.city }}</p>
              </div>
              <el-button size="small" type="text">查看主页</el-button>
            </div>
          </div>
        </div>

      </div>
    </div>
  </div>
</template>

<script>
import { listPublicJobs,applyJob } from '@/api/job'

export default {
  name: 'SeekerDashboard',
  data() {
    return {
      loading: false,
      query: {
        keyword: '',
        city: ''
      },
      // 职位列表
      jobList: [],
      currentJob: null
    }
  },
  mounted() {
    this.getList();
  },
  methods: {
    // 获取职位列表
    getList() {
      this.loading = true;
      listPublicJobs(this.query).then(res => {
        const serverData = res.data.data || [];
      
        this.jobList = serverData.map(item => ({
          id: item.id,
          title: item.title,          
          company: item.company,      
          salary: item.salary,       
          city: item.location,        
          exp: item.experience,       
          degree: item.education,     
          description: item.description
        }));

        if (this.jobList.length > 0) {
          this.currentJob = this.jobList[0];
        } else {
          this.currentJob = null;
        }
        
        this.loading = false;
      }).catch(err => {
        console.error(err);
        this.loading = false;
        this.$message.error('获取职位列表失败，请检查网络');
      });
    },

    // 搜索
    handleSearch() {
      this.getList();
    },

    // 点击快速标签搜索
    quickSearch(key) {
      this.query.keyword = key;
      this.getList();
    },

    // 选中职位
    selectJob(job) {
      this.currentJob = job;
    },

    // 投递简历 
   handleApply() {
      if(!this.currentJob) return;
      
      this.$confirm(`确定要投递【${this.currentJob.company}】的【${this.currentJob.title}】职位吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'info'
      }).then(async () => {
        try {
          const userId = localStorage.getItem('userId');
          
          if (!userId) {
            this.$message.error('用户信息缺失，请重新登录');
            return;
          }
          const res = await applyJob({ 
            jobId: this.currentJob.id,
            userId: Number(userId)  
          });
          
          if (res.data.code === 200) {
            this.$message.success(res.data.msg || '投递成功！HR将尽快查看您的简历');
          } else {
            this.$message.error(res.data.msg || '投递失败，请稍后重试');
          }
        } catch (error) {
          console.error(error);
        }
      }).catch(() => {
        console.log('取消投递');
      });
    }
  }
}
</script>

<style scoped>
/* 整体背景 */
.seeker-dashboard {
  background-color: #f6f6f8;
  height: 100vh;
  display: flex;
  flex-direction: column;
}

/* 顶部搜索栏 */
.search-header {
  background: #fff;
  padding: 15px 0;
  box-shadow: 0 1px 4px rgba(0,0,0,0.05);
  z-index: 10;
  display: flex;
  flex-direction: column;
  align-items: center;
}
.search-box {
  width: 100%;
  max-width: 800px;
}
.filter-tags {
  margin-top: 10px;
  font-size: 13px;
  color: #666;
}
.clickable-tag {
  margin-left: 8px;
  cursor: pointer;
  border: none;
  background-color: #f0f2f5;
}
.clickable-tag:hover {
  color: #409EFF;
  background-color: #e6f7ff;
}

/* 主容器 */
.main-container {
  flex: 1;
  display: flex;
  overflow: hidden; /* 防止双重滚动条 */
  max-width: 1200px;
  width: 100%;
  margin: 20px auto;
  gap: 15px;
  padding: 0 20px;
  box-sizing: border-box;
}

/* 左侧列表区 */
.job-list-wrapper {
  width: 400px;
  background: #fff;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  box-shadow: 0 2px 8px rgba(0,0,0,0.02);
}
.list-header {
  padding: 15px;
  border-bottom: 1px solid #eee;
  color: #666;
  font-size: 13px;
}
.job-list-content {
  flex: 1;
  overflow-y: auto;
}
.empty-list {
  text-align: center;
  padding: 40px;
  color: #999;
}

/* 职位小卡片 */
.job-card-item {
  padding: 16px;
  border-bottom: 1px solid #f5f5f5;
  cursor: pointer;
  transition: all 0.2s;
}
.job-card-item:hover {
  background-color: #fafafa;
}
.job-card-item.is-active {
  background-color: #f0f9ff;
  border-left: 3px solid #409EFF;
}
.card-top {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
}
.job-title {
  margin: 0;
  font-size: 16px;
  color: #333;
  font-weight: 500;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 200px;
}
.job-salary {
  color: #f56c6c;
  font-weight: bold;
  font-size: 15px;
}
.card-mid .el-tag {
  margin-right: 6px;
  border: none;
  background-color: #f4f4f5;
  color: #666;
}
.card-bot {
  margin-top: 12px;
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #999;
}

/* 右侧详情区 */
.job-detail-wrapper {
  flex: 1;
  background: #fff;
  border-radius: 8px;
  overflow-y: auto;
  padding: 30px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.02);
  position: relative;
}

/* 详情页头部 */
.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}
.title-row {
  display: flex;
  align-items: center;
  margin-bottom: 15px;
}
.title-row h1 {
  margin: 0;
  font-size: 26px;
  color: #333;
}
.salary-large {
  color: #f56c6c;
  font-size: 22px;
  font-weight: bold;
  margin-left: 20px;
}
.tags-row {
  font-size: 14px;
  color: #666;
}
.tags-row i {
  margin-right: 4px;
}

/* 详情文本段落 */
.detail-section {
  margin-bottom: 40px;
}
.detail-section h3 {
  font-size: 16px;
  font-weight: bold;
  color: #333;
  margin-bottom: 15px;
  position: relative;
  padding-left: 12px;
}
.detail-section h3::before {
  content: '';
  position: absolute;
  left: 0;
  top: 4px;
  bottom: 4px;
  width: 4px;
  background: #409EFF;
  border-radius: 2px;
}
.rich-text {
  line-height: 1.8;
  color: #555;
  font-size: 14px;
}

/* 公司卡片 */
.company-card {
  display: flex;
  align-items: center;
  background: #f8f9fa;
  padding: 20px;
  border-radius: 8px;
  border: 1px solid #eee;
}
.company-logo {
  width: 60px;
  height: 60px;
  background: #fff;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32px;
  color: #409EFF;
  border: 1px solid #e4e7ed;
  margin-right: 15px;
}
.company-desc h4 { margin: 0 0 6px 0; font-size: 16px;}
.company-desc p { margin: 0; font-size: 13px; color: #888; }
.empty-state {
  height: 100%;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  color: #ccc;
}
</style>