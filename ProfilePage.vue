<template>
  <div class="profile-page">
    <el-card class="profile-container" shadow="never">
      <template #header>
        <div class="card-header">
          <h2>
            <el-icon><UserFilled /></el-icon>
            个人资料
          </h2>
          <span class="subtitle">完善您的个人信息，让更多机会找到您</span>
        </div>
      </template>

      <div class="profile-content">
        <!-- 左侧个人信息 -->
        <div class="left-section">
          <el-card class="info-card" shadow="hover">
            <template #header>
              <div class="info-header">
                <el-icon><User /></el-icon>
                <span>基本信息</span>
              </div>
            </template>
            
            <!-- 头像区域 -->
            <div class="avatar-section">
              <el-avatar :size="100" :src="formData.avatar" class="profile-avatar">
                <img v-if="!formData.avatar" src="@/assets/avatar.png" alt="avatar" />
              </el-avatar>
              <div class="avatar-actions">
                <el-upload
                  class="avatar-uploader"
                  action="/api/upload"
                  :show-file-list="false"
                  :on-success="handleAvatarSuccess"
                  :before-upload="beforeAvatarUpload"
                >
                  <el-button type="primary" size="small" :icon="Upload">
                    更换头像
                  </el-button>
                </el-upload>
                <p class="avatar-tip">支持 JPG、PNG 格式，大小不超过 2MB</p>
              </div>
            </div>

            <!-- 基本信息表单 -->
            <el-form 
              ref="baseFormRef"
              :model="formData" 
              :rules="baseRules" 
              label-width="100px"
              class="base-info-form"
            >
              <el-form-item label="姓名" prop="nickname">
                <el-input v-model="formData.nickname" placeholder="请输入您的姓名" />
              </el-form-item>
              
              <el-form-item label="性别" prop="gender">
                <el-radio-group v-model="formData.gender">
                  <el-radio label="男">男</el-radio>
                  <el-radio label="女">女</el-radio>
                </el-radio-group>
              </el-form-item>
              
              <el-form-item label="出生日期" prop="birthday">
                <el-date-picker
                  v-model="formData.birthday"
                  type="date"
                  placeholder="请选择出生日期"
                  format="YYYY-MM-DD"
                  value-format="YYYY-MM-DD"
                  style="width: 100%"
                />
              </el-form-item>
              
              <el-form-item label="联系电话" prop="phone">
                <el-input v-model="formData.phone" placeholder="请输入联系电话" />
              </el-form-item>
              
              <el-form-item label="电子邮箱" prop="email">
                <el-input v-model="formData.email" placeholder="请输入电子邮箱" />
              </el-form-item>
              
              <el-form-item label="所在城市" prop="city">
                <el-cascader
                  v-model="formData.city"
                  :options="cityOptions"
                  placeholder="请选择所在城市"
                  style="width: 100%"
                />
              </el-form-item>
              
              <el-form-item label="详细地址" prop="address">
                <el-input v-model="formData.address" placeholder="请输入详细地址" />
              </el-form-item>
            </el-form>
          </el-card>
        </div>

        <!-- 右侧扩展信息 -->
        <div class="right-section">
          <!-- 职业信息 -->
          <el-card class="info-card" shadow="hover">
            <template #header>
              <div class="info-header">
                <el-icon><Briefcase /></el-icon>
                <span>职业信息</span>
              </div>
            </template>
            
            <el-form 
              ref="careerFormRef"
              :model="formData" 
              :rules="careerRules" 
              label-width="100px"
              class="career-form"
            >
              <el-form-item label="当前职位" prop="currentPosition">
                <el-input v-model="formData.currentPosition" placeholder="请输入当前职位" />
              </el-form-item>
              
              <el-form-item label="工作年限" prop="workYears">
                <el-select v-model="formData.workYears" placeholder="请选择工作年限" style="width: 100%">
                  <el-option label="应届毕业生" value="0" />
                  <el-option label="1年以下" value="1" />
                  <el-option label="1-3年" value="1-3" />
                  <el-option label="3-5年" value="3-5" />
                  <el-option label="5-10年" value="5-10" />
                  <el-option label="10年以上" value="10+" />
                </el-select>
              </el-form-item>
              
              <el-form-item label="最高学历" prop="education">
                <el-select v-model="formData.education" placeholder="请选择最高学历" style="width: 100%">
                  <el-option label="高中及以下" value="high-school" />
                  <el-option label="大专" value="college" />
                  <el-option label="本科" value="bachelor" />
                  <el-option label="硕士" value="master" />
                  <el-option label="博士" value="doctor" />
                </el-select>
              </el-form-item>
              
              <el-form-item label="毕业院校" prop="school">
                <el-input v-model="formData.school" placeholder="请输入毕业院校" />
              </el-form-item>
              
              <el-form-item label="专业方向" prop="major">
                <el-input v-model="formData.major" placeholder="请输入专业方向" />
              </el-form-item>
              
              <el-form-item label="个人标签" prop="tags">
                <el-tag
                  v-for="tag in formData.tags"
                  :key="tag"
                  closable
                  @close="removeTag(tag)"
                  class="profile-tag"
                >
                  {{ tag }}
                </el-tag>
                <el-input
                  v-if="inputVisible"
                  ref="InputRef"
                  v-model="inputValue"
                  size="small"
                  @keyup.enter="addTag"
                  @blur="addTag"
                  class="input-new-tag"
                />
                <el-button v-else size="small" @click="showInput" class="add-tag-btn">
                  + 添加标签
                </el-button>
                <p class="tag-tip">添加技能、行业等标签，方便HR了解您</p>
              </el-form-item>
              
              <el-form-item label="个人简介" prop="introduction">
                <el-input
                  v-model="formData.introduction"
                  type="textarea"
                  :rows="4"
                  placeholder="请简要介绍自己，展示您的优势和特点"
                  maxlength="200"
                  show-word-limit
                />
              </el-form-item>
            </el-form>
          </el-card>

          <!-- 社交信息 -->
          <el-card class="info-card" shadow="hover">
            <template #header>
              <div class="info-header">
                <el-icon><Share /></el-icon>
                <span>社交信息</span>
              </div>
            </template>
            
            <el-form label-width="100px" class="social-form">
              <el-form-item label="GitHub">
                <el-input v-model="formData.github" placeholder="GitHub 用户名或链接">
                  <template #prepend>
                    <el-icon><Link /></el-icon>
                  </template>
                </el-input>
              </el-form-item>
              
              <el-form-item label="微信">
                <el-input v-model="formData.wechat" placeholder="微信账号" />
              </el-form-item>
            </el-form>
          </el-card>
        </div>
      </div>

      <!-- 操作按钮 -->
      <div class="action-footer">
        <el-button type="primary" :icon="Check" @click="saveProfile" :loading="saving">
          保存修改
        </el-button>
        <el-button :icon="Refresh" @click="logout">
          退出登录
        </el-button>
        <el-button type="success" :icon="View" @click="openProfile">
          预览资料
        </el-button>
      </div>
    </el-card>

    <!-- 预览弹窗 -->
    <el-dialog
      v-model="previewVisible"
      title="资料预览"
      width="600px"
      top="5vh"
      :destroy-on-close="false"
    >
      <div  ref="previewRef" class="preview-content">
        <div class="preview-header">
          <el-avatar :size="80" :src="formData.avatar" class="preview-avatar" />
          <div class="preview-basic">
            <h3>{{ formData.nickname }}</h3>
            <p>{{ formData.currentPosition }}</p>
            <div class="preview-tags">
              <el-tag 
                v-for="tag in formData.tags" 
                :key="tag" 
                size="small" 
                type="info"
              >
                {{ tag }}
              </el-tag>
            </div>
          </div>
        </div>
        
        <el-descriptions :column="2" border class="preview-info">
          <el-descriptions-item label="性别">{{ formData.gender }}</el-descriptions-item>
          <el-descriptions-item label="年龄">{{ calculateAge() }}岁</el-descriptions-item>
          <el-descriptions-item label="电话">{{ formData.phone }}</el-descriptions-item>
          <el-descriptions-item label="邮箱">{{ formData.email }}</el-descriptions-item>
          <el-descriptions-item label="城市">{{ getCityText(formData.city) }}</el-descriptions-item>
          <el-descriptions-item label="工作年限">{{ formData.workYears }}</el-descriptions-item>
          <el-descriptions-item label="学历">{{ getEducationText(formData.education) }}</el-descriptions-item>
          <el-descriptions-item label="毕业院校">{{ formData.school }}</el-descriptions-item>
        </el-descriptions>
        
        <div class="preview-intro">
          <h4>个人简介</h4>
          <p>{{ formData.introduction || '暂无个人简介' }}</p>
        </div>
      </div>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="previewVisible = false">关闭</el-button>
          <el-button type="primary" @click="exportPdf ">
            导出pdf
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, nextTick, onMounted } from 'vue'
import html2pdf from 'html2pdf.js'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  UserFilled,
  User,
  Upload,
  Briefcase,
  Share,
  Link,
  Check,
  Refresh,
  View
} from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
// 导入定义的接口
import { getUserInfoService, updateUserInfoService } from '@/api/user'

const userStore = useUserStore()
const baseFormRef = ref()
const careerFormRef = ref()
const saving = ref(false)
const previewVisible = ref(false)
const inputVisible = ref(false)
const inputValue = ref('')
const InputRef = ref()
const previewRef = ref(null)
const router = useRouter()


const exportPdf = async () => {
  await nextTick() 

  if (!previewRef.value) {
    console.error('previewRef 为空，无法导出')
    return
  }

  html2pdf()
    .from(previewRef.value)
    .set({
      margin: 10,
      filename: '个人资料.pdf',
      html2canvas: { scale: 2 },
      jsPDF: { unit: 'mm', format: 'a4', orientation: 'portrait' }
    })
    .save()
}

// 初始表单数据
const formData = reactive({
  id: null,
  avatar: '',
  nickname: '', 
  gender: '',
  birthday: '',
  phone: '',
  email: '',
  city: [],
  address: '',
  currentPosition: '',
  workYears: '',
  education: '',
  school: '',
  major: '',
  tags: [],
  introduction: '',
  github: '',
  wechat: ''
})

// 验证规则
const baseRules = {
  nickname: [
    { required: true, message: '请输入姓名', trigger: 'blur' },
    { min: 2, max: 10, message: '长度在 2 到 10 个字符', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱地址', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  birthday: [
    { required: true, message: '请选择出生日期', trigger: 'change' }
  ]
}

const careerRules = {
  currentPosition: [
    { required: true, message: '请输入当前职位', trigger: 'blur' }
  ],
  workYears: [
    { required: true, message: '请选择工作年限', trigger: 'change' }
  ],
  education: [
    { required: true, message: '请选择最高学历', trigger: 'change' }
  ]
}

// 城市选项
const cityOptions = [
  {
    value: '北京市',
    label: '北京市',
    children: [
      {
        value: '市辖区',
        label: '市辖区',
        children: [
          { value: '海淀区', label: '海淀区' },
          { value: '朝阳区', label: '朝阳区' },
          { value: '东城区', label: '东城区' },
          { value: '西城区', label: '西城区' }
        ]
      }
    ]
  },
  {
    value: '上海市',
    label: '上海市',
    children: [
      {
        value: '市辖区',
        label: '市辖区',
        children: [
          { value: '浦东新区', label: '浦东新区' },
          { value: '徐汇区', label: '徐汇区' },
          { value: '黄浦区', label: '黄浦区' }
        ]
      }
    ]
  }
]



const loadUserData = async () => {
  try {
    const res = await getUserInfoService()
    if (res.data.code === 200) {
      const serverData = res.data.data 
      
      // 处理字符串转数组
      serverData.city = serverData.city ? serverData.city.split(',') : []
      serverData.tags = serverData.tags ? serverData.tags.split(',') : []
      Object.assign(formData, serverData)
      
      console.log('数据加载成功:', formData)
    }
  } catch (error) {
    console.error('加载失败:', error)
    ElMessage.error('获取用户信息失败')
  }
}

onMounted(() => {
  loadUserData()
})
//保存简历
const saveProfile = async () => {
  try {
    await Promise.all([
      baseFormRef.value.validate(),
      careerFormRef.value.validate()
    ])
    
    saving.value = true
    const userId = formData.id || userStore.userInfo.id;

    if (!userId) {
      ElMessage.error('无法获取用户标识(ID)，请重新登录后再操作');
      return; 
    }
    
   
    const postData = {
      ...formData, 
      id: userId, 
      nickname: formData.nickname, 
      city: Array.isArray(formData.city) ? formData.city.join(',') : (formData.city || ''),
      tags: Array.isArray(formData.tags) ? formData.tags.join(',') : (formData.tags || '')
    }

    const res = await updateUserInfoService(postData)
    
    if (res.data.code === 200) {
      ElMessage.success('个人资料保存成功')
    
      userStore.setUserInfo({ ...postData }) 
    } else {
      ElMessage.error(res.data.message || '保存失败')
    }
  } catch (error) {
    console.error('保存流程异常:', error)
    ElMessage.warning('请检查输入内容是否完整')
  } finally {
    saving.value = false
  }
}

//退出登录
const logout = async() => {
  try{
    await ElMessageBox.confirm('确认要退出登录吗？','提示',{
      confirmButtonText:'确认',
      cancelButtonText:'取消',
      type : 'warning'
    })
    localStorage.removeItem('userInfo') 
    localStorage.removeItem('token')
    userStore.removeUserInfo()
    ElMessage.success('已安全退出')
    console.log('准备跳转到登录页...')
    router.push('/login')
  }catch(error){
    if(error === 'cancel'){
      console.log('取消退出')
    }
  }

}

const openProfile = () => {
  previewVisible.value=true
}

const handleAvatarSuccess = (response, file) => {
  formData.avatar = URL.createObjectURL(file.raw)
  ElMessage.success('头像上传成功')
}

const beforeAvatarUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2
  if (!isImage) ElMessage.error('只能上传图片文件!')
  if (!isLt2M) ElMessage.error('图片大小不能超过2MB!')
  return isImage && isLt2M
}

const removeTag = (tag) => {
  formData.tags = formData.tags.filter(t => t !== tag)
}

const showInput = () => {
  inputVisible.value = true
  nextTick(() => {
    InputRef.value.focus()
  })
}

const addTag = () => {
  if (inputValue.value) {
    if (!formData.tags.includes(inputValue.value)) {
      formData.tags.push(inputValue.value)
    }
    inputVisible.value = false
    inputValue.value = ''
  } else {
    inputVisible.value = false
  }
}

const calculateAge = () => {
  if (!formData.birthday) return ''
  return dayjs().diff(dayjs(formData.birthday), 'year')
}

const getCityText = (cityArray) => {
  return cityArray && cityArray.length ? cityArray.join(' / ') : '未填写'
}

const getEducationText = (education) => {
  const map = {
    'high-school': '高中及以下',
    'college': '大专',
    'bachelor': '本科',
    'master': '硕士',
    'doctor': '博士'
  }
  return map[education] || education || '未填写'
}
</script>


<style scoped>
  .resume-preview {
  width: 700px;
  margin: 0 auto;
  font-size: 14px;
  line-height: 1.8;
  color: #303133;
}

.resume-preview h2 {
  text-align: center;
  margin-bottom: 10px;
}

.resume-preview h3 {
  border-bottom: 1px solid #ddd;
  padding-bottom: 5px;
  margin-top: 20px;
}

.profile-page {
  padding: 20px;
  height: calc(100vh - 100px);
}

.profile-container {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h2 {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 0;
  font-size: 20px;
  color: #303133;
}

.subtitle {
  color: #909399;
  font-size: 14px;
}

.profile-content {
  flex: 1;
  display: flex;
  gap: 20px;
  overflow: hidden;
}

.left-section,
.right-section {
  height: 100%;
  overflow-y: auto;
}

.left-section {
  flex: 0 0 45%;
}

.right-section {
  flex: 0 0 55%;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.info-card {
  margin-bottom: 20px;
}

.info-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 500;
  color: #303133;
}

.avatar-section {
  display: flex;
  align-items: center;
  gap: 30px;
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 1px solid #ebeef5;
}

.profile-avatar {
  border: 2px solid #e4e7ed;
}

.avatar-actions {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.avatar-tip {
  margin: 0;
  font-size: 12px;
  color: #909399;
}

.base-info-form,
.career-form,
.social-form {
  margin-top: 10px;
}

.profile-tag {
  margin: 4px;
}

.input-new-tag {
  width: 90px;
  margin-left: 4px;
  vertical-align: bottom;
}

.add-tag-btn {
  margin-left: 4px;
}

.tag-tip {
  margin: 5px 0 0;
  font-size: 12px;
  color: #909399;
}

.action-footer {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
  text-align: center;
}

/* 预览弹窗样式 */
.preview-content {
  padding: 10px;
}

.preview-header {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 20px;
  padding-bottom: 20px;
  border-bottom: 1px solid #ebeef5;
}

.preview-avatar {
  border: 2px solid #409eff;
}

.preview-basic h3 {
  margin: 0 0 5px;
  font-size: 24px;
  color: #303133;
}

.preview-basic p {
  margin: 0 0 10px;
  color: #606266;
}

.preview-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
}

.preview-info {
  margin-bottom: 20px;
}

.preview-intro h4 {
  margin: 0 0 10px;
  color: #303133;
}

.preview-intro p {
  margin: 0;
  line-height: 1.6;
  color: #606266;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .profile-content {
    flex-direction: column;
  }
  
  .left-section,
  .right-section {
    flex: 1;
    width: 100%;
  }
}
</style>