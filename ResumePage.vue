<template>
  <el-config-provider :locale="zhCn">
  <div class="resume-page">
    <el-card class="resume-container" shadow="never">
      <div class="resume-header">
        <div class="header-content">
          <div class="avatar-section">
            <el-avatar :size="80" :src="userStore.userInfo.avatar" class="user-avatar">
              <img v-if="!userStore.userInfo.avatar" src="@/assets/avatar.png" alt="avatar" />
            </el-avatar>
            <el-upload
              class="avatar-uploader"
              action="/api/upload"
              :show-file-list="false"
              :on-success="handleAvatarSuccess"
              :before-upload="beforeAvatarUpload"
            >
              <el-button type="text" size="small" style="color: white">更换头像</el-button>
            </el-upload>
          </div>
          
          <div class="info-section">
            <div class="user-name">{{ userStore.userInfo.nickname || '未设置姓名' }}</div>
            <div class="user-title">{{ userStore.userInfo.currentPosition || '尚未设置职位' }}</div>
            <div class="user-meta">
              <span class="meta-item">
                <el-icon><User /></el-icon>
                {{ userStore.userInfo.gender || '保密' }} | {{ userStore.userInfo.age || 0 }}岁
              </span>
              <span class="meta-item">
                <el-icon><Phone /></el-icon>
                {{ userStore.userInfo.phone || '未填写手机' }}
              </span>
              <span class="meta-item">
                <el-icon><Message /></el-icon>
                {{ userStore.userInfo.email || '未填写邮箱' }}
              </span>
              <span class="meta-item">
                <el-icon><Location /></el-icon>
                {{ userStore.userInfo.city || '未设置城市' }}
              </span>
            </div>
          </div>
          
          <div class="action-section">
            <el-button type="primary" :icon="Edit" @click="editResume">编辑简历</el-button>
            <el-button type="success" :icon="Download" @click="exportResume">导出简历</el-button>
            <el-button :icon="Printer" @click="printResume">打印简历</el-button>
          </div>
        </div>
      </div>

      <div class="resume-content">
        <el-tabs v-model="activeTab" class="resume-tabs">
          <el-tab-pane label="基本信息" name="basic">
            <el-descriptions :column="2" border>
              <el-descriptions-item label="姓名">{{ userStore.userInfo.nickname }}</el-descriptions-item>
              <el-descriptions-item label="性别">{{ userStore.userInfo.gender }}</el-descriptions-item>
              <el-descriptions-item label="年龄">{{ userStore.userInfo.age }}</el-descriptions-item>
              <el-descriptions-item label="联系电话">{{ userStore.userInfo.phone }}</el-descriptions-item>
              <el-descriptions-item label="电子邮箱">{{ userStore.userInfo.email }}</el-descriptions-item>
              <el-descriptions-item label="现居城市">{{ userStore.userInfo.city }}</el-descriptions-item>
              <el-descriptions-item label="工作年限">{{ userStore.userInfo.workYears }}</el-descriptions-item>
              <el-descriptions-item label="求职状态">{{ userStore.userInfo.jobStatus || '未知' }}</el-descriptions-item>
              <el-descriptions-item label="期望薪资">{{ userStore.userInfo.expectSalary || '面议' }}</el-descriptions-item>
            </el-descriptions>
          </el-tab-pane>
          
      <el-tab-pane label="教育经历" name="education">
        <div class="education-edit-container">
            <div class="action-bar">
              <span class="tip">请完善您的教育经历</span>
              <el-button 
              type="primary" 
              :icon="Check" 
              @click="saveUpdateEdu" 
              >保存修改
            </el-button>
            </div>
        </div>
        <div v-for="edu in eduDetails" :key="edu.label" class="edu-form-row">
          <el-row gutter="20" align="middle">  
            <el-col :span="4">
              <span class="edu-label-inline">{{ edu.label }}名称</span>  
            </el-col>
            <el-col :span="6">
              <el-input
              v-model="userStore.userInfo[edu.model]"
              :placeholder="'请输入'+edu.label+'名称'"
              clearable
              />
            </el-col>
            <el-col :span="10">
              <el-date-picker
              v-model="userStore.userInfo[edu.datemodel]"
              type="monthrange"
              range-separator="至"
              start-placeholder="入学时间"
              end-placeholder="毕业时间"
              format="YYYY/MM"
              value-format="YYYY/MM"
              style="width: 100%"
              />
            </el-col>
          </el-row>
        </div>
        <div class="research-direction">
          <div class="edu-label-inline" style="margin-bottom: 10px;">
            <el-input
            v-model="userStore.userInfo.researchDirection"
            type="textarea"
            :rows="3"
            placeholder="请输入研究方向"
            />
          </div>
        </div>
      </el-tab-pane>


      <el-tab-pane label="工作履历" name="work">
        <div class="work-edit-container">
          <div class="edit-bar">
            <span class="text">请完善您的工作经历</span>
            <el-button
            type="primary"
            :icon="Plus"
            @click="addWorkExp"
            >添加工作经历
            </el-button>
          </div>
        </div>
        <div class="work-list-display" style="margin-top: 20px;">
      <el-empty v-if="!workList.length" description="暂无工作经历" />
      <el-card v-for="(item, index) in workList" :key="index" class="work-item-card" style="margin-bottom: 15px;">
        <div class="item-header">
          <div class="item-title">
            <h4>{{ item.companyName }}</h4>
            <el-tag size="small">{{ item.sector }}</el-tag>
          </div>
          <div class="item-actions">
            <el-button type="danger"  :icon="Delete" link @click="deleteWorkItem(item.id)">删除</el-button>
            <el-button type="primary" :icon="Edit"   link @click="editWorkItem(item.id)">修改</el-button>
          </div>
          <span class="item-time" style="margin-left: 15px;">{{ item.startDate }} 至 {{ item.endDate }}</span>
        </div>
        <div class="item-details">
          <p><strong>部门：</strong>{{ item.department }} | <strong>职位：</strong>{{ item.title }}</p>
        </div>
      </el-card>
    </div>
       <el-dialog 
  title="添加工作履历" 
  v-model="workDialogVisible" 
  width="650px" 
  destroy-on-close
  class="custom-work-dialog"
>
  <el-form :model="editWork" label-width="100px" class="premium-form" label-position="top">
    <el-row :gutter="25">
      <el-col :span="12">
        <el-form-item label="公司名称" required>
          <el-input v-model="editWork.companyName" placeholder="例如：某某科技集团">
            <template #prefix><el-icon><OfficeBuilding /></el-icon></template>
          </el-input>
        </el-form-item>
      </el-col>
      <el-col :span="12">
        <el-form-item label="所属行业">
          <el-input v-model="editWork.sector" placeholder="例如：互联网/计算机">
            <template #prefix><el-icon><Guide /></el-icon></template>
          </el-input>
        </el-form-item>
      </el-col>
    </el-row>

    <el-row :gutter="25">
      <el-col :span="12">
        <el-form-item label="所属部门">
          <el-input v-model="editWork.department" placeholder="例如：技术研发部">
            <template #prefix><el-icon><Coordinate /></el-icon></template>
          </el-input>
        </el-form-item>
      </el-col>
      <el-col :span="12">
        <el-form-item label="职位名称" required>
          <el-input v-model="editWork.title" placeholder="例如：高级开发工程师">
            <template #prefix><el-icon><User /></el-icon></template>
          </el-input>
        </el-form-item>
      </el-col>
    </el-row>

    <el-form-item label="在职时间" required>
      <el-date-picker
        v-model="editWork.workDate"
        type="monthrange"
        range-separator="至"
        start-placeholder="入职月份"
        end-placeholder="离职月份"
        format="YYYY/MM"
        value-format="YYYY/MM"
        style="width: 100%"
        class="premium-date-picker"
      />
    </el-form-item>
  </el-form>

        <template #footer>
          <div class="dialog-footer">
            <el-button @click="workDialogVisible = false" round>取消</el-button>
            <el-button type="primary" @click="saveWorkExp" :loading="formLoading" round class="submit-btn">
              确认提交
            </el-button>
          </div>
        </template>
      </el-dialog>
      </el-tab-pane>
      </el-tabs>
      </div>
    </el-card>

    <el-dialog title="修改个人简历" v-model="dialogVisible" width="600px" destroy-on-close>
      <el-form :model="editForm" label-width="80px" class="edit-form">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="姓名">
              <el-input v-model="editForm.nickname" placeholder="请输入姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="求职职位">
              <el-input v-model="editForm.currentPosition" placeholder="请输入求职职位" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="性别">
              <el-radio-group v-model="editForm.gender">
                <el-radio label="男">男</el-radio>
                <el-radio label="女">女</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="年龄">
              <el-input-number v-model="editForm.age" :min="18" :max="60" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="联系电话">
              <el-input v-model="editForm.phone" placeholder="请输入电话" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="电子邮箱">
              <el-input v-model="editForm.email" placeholder="请输入邮箱" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="现居城市">
          <el-input v-model="editForm.city" placeholder="请输入所在城市" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="期望薪资">
              <el-input v-model="editForm.expectSalary" placeholder="如：25k-30k" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="求职状态">
              <el-select v-model="editForm.jobStatus" placeholder="请选择" style="width: 100%">
                <el-option label="在职，考虑新机会" value="在职，考虑新机会" />
                <el-option label="离职，正在找工作" value="离职，正在找工作" />
                <el-option label="在职，暂无跳槽打算" value="在职，暂无跳槽打算" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleUpdate" :loading="formLoading">保存修改</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
  </el-config-provider>
</template>

<script setup>
import jsPDF from 'jspdf'
import { calculateAge } from '@/utils/date'
import html2canvas from 'html2canvas'
import { ElMessageBox, ElMessage } from 'element-plus'
import { ref, onMounted } from 'vue'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'
import { useUserStore } from '@/store/user'
import { 
  updateUserInfoService, 
  getUserInfoService, 
  addWorkExperienceService, 
  updateWorkService,
  deleteWorkService,
  getWorkListService 
} from '@/api/user'
import {
  User, Phone, Message, Location, Edit, Download, 
  Printer, Plus, Check,Delete
} from '@element-plus/icons-vue'

const userStore = useUserStore()
const activeTab = ref('basic')
const dialogVisible = ref(false)
const workDialogVisible = ref(false)
const isEditWork = ref()
const formLoading = ref(false)
const editForm = ref({})
const workList = ref([]) 

const eduDetails = [
  { label: '小学', model: 'primarySchool', datemodel: 'primaryDate' },
  { label: '中学', model: 'juniorSchool', datemodel: 'juniorDate' },
  { label: '高中', model: 'seniorSchool', datemodel: 'seniorDate' },
  { label: '大学', model: 'bachelorSchool', datemodel: 'bachelorDate' },
  { label: '硕士学校', model: 'masterSchool', datemodel: 'masterDate' },
  { label: '博士学校', model: 'doctorSchool', datemodel: 'doctorDate' },
]

// 初始化表单对象 
const editWork = ref({  
  companyName: '', 
  sector: '',
  department: '',
  title: '',
  workDate: []
})
// 添加工作履历
const addWorkExp = () => {
  editWork.value = {
    companyName: '',
    sector: '',
    department: '',
    title: '',
    workDate: []
  }
  workDialogVisible.value = true
}
// 删除工作经历
const deleteWorkItem = async (id) => {
  try {
    // 1. 等待确认。如果点击取消，会抛出 'cancel' 异常并进入 catch 块
    await ElMessageBox.confirm('确定删除该经历吗？', '提示', { 
      type: 'warning',
      confirmButtonText: '确定',
      cancelButtonText: '取消'
    })

    // 2. 执行删除请求
    const res = await deleteWorkService(id)
    
    // 3. 处理返回结果
    if (res.data.code === 200) {
      ElMessage.success('删除成功')
      await fetchWorkList() // 刷新列表
    } else {
      ElMessage.error(res.data.message || '删除失败')
    }
  } catch (error) {
    // 4. 这里的 error 可能是字符串 'cancel'，也可能是请求产生的错误对象
    if (error === 'cancel') {
      console.log('用户点击了取消，不执行删除')
    } else {
      console.error('删除过程中出现异常：', error)
    }
  }
}
// 修改工作经历
const editWorkItem = (id) => {
  const item = workList.value.find(w => w.id === id)
  if (item) {
    isEditWork.value = true
   
    editWork.value = { 
    id: item.id,
    companyName: item.companyName,
    sector: item.sector,
    department: item.department,
    title: item.title,
    workDate: [item.startDate, item.endDate] 
    }
    workDialogVisible.value = true
  }
}



// 获取工作履历列表
const fetchWorkList = async () => {
  const userId = userStore.userInfo.id;
  if (!userId) return
  try {
    const res = await getWorkListService(userId)
    if (res.data.code === 200) {
      workList.value = res.data.data
    }
  } catch (error) {
    console.error('获取履历失败', error)
  }
}

onMounted(async () => {
  const userId = userStore.userInfo.id || 1 
  
  try {
    await fetchUserInfo(userId) 
    await fetchWorkList()
    
  } catch (error) {
    console.error('初始化数据失败:', error)
  }
})

const saveWorkExp = async () => {
  if (!editWork.value.companyName) return ElMessage.warning('请输入公司名称')
  if (!editWork.value.workDate || editWork.value.workDate.length < 2) {
    return ElMessage.warning('请选择在职时间')
  }

  formLoading.value = true
  
  const submitData = {
    id: isEditWork.value ? editWork.value.id : undefined, 
    userId: userStore.userInfo.id,
    companyName: editWork.value.companyName,
    sector: editWork.value.sector,
    department: editWork.value.department,
    title: editWork.value.title,
    startDate: editWork.value.workDate[0],
    endDate: editWork.value.workDate[1]
  }

  try {
    const res = isEditWork.value 
      ? await updateWorkService(submitData) // 修改接口
      : await addWorkExperienceService(submitData) // 新增接口

    if (res.data.code === 200) {
      ElMessage.success(isEditWork.value ? '修改成功' : '工作经历保存成功')
      workDialogVisible.value = false
      await fetchWorkList() // 刷新列表
    } else {
      ElMessage.error(res.data.message || '操作失败')
    }
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error('保存失败，请检查接口或网络')
  } finally {
    formLoading.value = false
  }
}

// 导出与打印
const printResume = () => window.print()
const exportResume = async () => {
  ElMessage.info('正在生成高清PDF，请稍候...')
  
  const info = userStore.userInfo
  
  
  const element = document.createElement('div')
  element.style.width = '794px'
  element.style.padding = '40px'
  element.style.boxSizing = 'border-box'
  element.style.background = '#fff'
  element.style.fontFamily = '"Helvetica Neue", Helvetica, "PingFang SC", "Hiragino Sans GB", "Microsoft YaHei", Arial, sans-serif'


  
  const headerHtml = `
    <div style="text-align: center; margin-bottom: 30px;">
      <h1 style="margin: 0; font-size: 28px; color: #333;">${info.nickname || '个人简历'}</h1>
      <p style="margin: 10px 0 0; color: #666; font-size: 16px;">${info.currentPosition || ''}</p>
    </div>
  `

  
  const basicInfoHtml = `
    <section style="margin-bottom: 25px;">
      <h3 style="background: #f5f7fa; padding: 8px 12px; border-left: 5px solid #409EFF; color: #333; margin-bottom: 15px; font-size: 16px;">📍 基本信息</h3>
      <div style="display: flex; flex-wrap: wrap; padding: 0 10px;">
        <div style="width: 50%; margin-bottom: 12px; font-size: 14px;">
          <span style="color: #666; width: 70px; display: inline-block;">性 别：</span>
          <span style="color: #333;">${info.gender || '保密'}</span>
        </div>
        <div style="width: 50%; margin-bottom: 12px; font-size: 14px;">
          <span style="color: #666; width: 70px; display: inline-block;">年 龄：</span>
          <span style="color: #333;">${info.age || 0} 岁</span>
        </div>
        <div style="width: 50%; margin-bottom: 12px; font-size: 14px;">
          <span style="color: #666; width: 70px; display: inline-block;">电 话：</span>
          <span style="color: #333;">${info.phone || '未填写'}</span>
        </div>
        <div style="width: 50%; margin-bottom: 12px; font-size: 14px;">
          <span style="color: #666; width: 70px; display: inline-block;">邮 箱：</span>
          <span style="color: #333;">${info.email || '未填写'}</span>
        </div>
        <div style="width: 50%; margin-bottom: 12px; font-size: 14px;">
          <span style="color: #666; width: 70px; display: inline-block;">现居城市：</span>
          <span style="color: #333;">${info.city || '未填写'}</span>
        </div>
        <div style="width: 50%; margin-bottom: 12px; font-size: 14px;">
          <span style="color: #666; width: 70px; display: inline-block;">求职状态：</span>
          <span style="color: #333;">${info.jobStatus || '未填写'}</span>
        </div>
      </div>
    </section>
  `

  
  const eduItemsHtml = eduDetails.map(edu => {
    const school = info[edu.model]
    const date = info[edu.datemodel]
    if (!school) return ''
    return `
      <div style="display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 12px; padding: 0 10px;">
        <div style="font-size: 14px; color: #333;">
          <strong style="font-size: 15px;">${school}</strong>
          <span style="color: #666; margin-left: 10px;">(${edu.label})</span>
        </div>
        <div style="color: #666; font-size: 13px;">
          ${Array.isArray(date) ? date.join(' — ') : (date || '')}
        </div>
      </div>
    `
  }).join('')

  const educationHtml = `
    <section style="margin-bottom: 25px;">
      <h3 style="background: #f5f7fa; padding: 8px 12px; border-left: 5px solid #409EFF; color: #333; margin-bottom: 15px; font-size: 16px;">🎓 教育背景</h3>
      ${eduItemsHtml || '<p style="padding:0 10px; color:#999; font-size:14px;">暂无教育经历数据</p>'}
    </section>
  `
  const workItemsHtml = workList.value.map(item => `
    <div style="margin-bottom: 18px; padding: 0 10px;">
      <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 6px;">
        <strong style="font-size: 15px; color: #333;">${item.companyName}</strong>
        <span style="color: #666; font-size: 13px;">${item.startDate} — ${item.endDate}</span>
      </div>
      <div style="color: #606266; font-size: 14px;">
        <span style="background: #e6f7ff; color: #1890ff; padding: 2px 6px; border-radius: 4px; font-size: 12px; margin-right: 8px;">${item.sector || '行业'}</span>
        <span>${item.department}</span> | <span>${item.title}</span>
      </div>
    </div>
  `).join('')

  const workHtml = `
    <section style="margin-bottom: 25px;">
      <h3 style="background: #f5f7fa; padding: 8px 12px; border-left: 5px solid #409EFF; color: #333; margin-bottom: 15px; font-size: 16px;">💼 工作履历</h3>
      ${workItemsHtml || '<p style="padding:0 10px; color:#999; font-size:14px;">暂无工作履历数据</p>'}
    </section>
  `

  // 组合所有 HTML
  element.innerHTML = headerHtml + basicInfoHtml + educationHtml + workHtml
  document.body.appendChild(element)

  // 3. 执行转换并导出
  try {
    const canvas = await html2canvas(element, {
      scale: 2, // 提高清晰度
      useCORS: true,
      backgroundColor: '#ffffff',
      logging: false
    })
    
    const imgData = canvas.toDataURL('image/png')
    const pdf = new jsPDF('p', 'mm', 'a4')
    const pdfWidth = pdf.internal.pageSize.getWidth()
    const pdfHeight = (canvas.height * pdfWidth) / canvas.width
    
    pdf.addImage(imgData, 'PNG', 0, 0, pdfWidth, pdfHeight)
    pdf.save(`${info.nickname || '个人简历'}_${new Date().toLocaleDateString()}.pdf`)
    ElMessage.success('简历 PDF 导出成功！')
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error('生成 PDF 失败，请检查浏览器控制台')
  } finally {
    document.body.removeChild(element) // 清理临时元素
  }
}

// 基本信息弹窗
const editResume = () => {
  editForm.value = JSON.parse(JSON.stringify(userStore.userInfo))
  dialogVisible.value = true
}

const handleUpdate = async () => {
  if (!editForm.value.nickname) return ElMessage.warning('姓名不能为空')
  formLoading.value = true
  
  
  const submitData = {
    id: editForm.value.id, // 必须提供 ID
    nickname: editForm.value.nickname,
    gender: editForm.value.gender,
    age: Number(editForm.value.age), // 确保是数字
    phone: editForm.value.phone,
    email: editForm.value.email,
    city: editForm.value.city,
    currentPosition: editForm.value.currentPosition,
    jobStatus: editForm.value.jobStatus || "", 
    birthday: editForm.value.birthday 
  }

  try {
    const res = await updateUserInfoService(submitData)
    if (res.data.code === 200) {
      ElMessage.success('资料更新成功')
      await fetchUserInfo(submitData.id) // 刷新并重新格式化日期
      dialogVisible.value = false
    }
  } catch (error) {
    ElMessage.error('保存失败，请检查填写内容')
  } finally {
    formLoading.value = false
  }
}

const dateFields = ['primaryDate', 'juniorDate', 'seniorDate', 'bachelorDate', 'masterDate', 'doctorDate'];

const fetchUserInfo = async (id) => {
  const res = await getUserInfoService(id);
  if (res.data.code === 200) {
    let userData = res.data.data;
    if (userData.birthday) {
      userData.age = calculateAge(userData.birthday); 
    }
    dateFields.forEach(field => {
      if (userData[field] && typeof userData[field] === 'string' && userData[field].includes('-')) {
        userData[field] = userData[field].split('-');//将字符串转化为数组
      } else {
        userData[field] = []; 
      }
    });

    userStore.setUserInfo(userData);
  }
};

const saveUpdateEdu = async () => {
  const submitData = JSON.parse(JSON.stringify(userStore.userInfo));

  dateFields.forEach(field => {
    if (Array.isArray(submitData[field]) && submitData[field].length === 2) {
      submitData[field] = submitData[field].join('-');
    } else {
      submitData[field] = ""; 
    }
  });

  const res = await updateUserInfoService(submitData);
  if (res.data.code === 200) {
    ElMessage.success('保存成功');
  }
};
</script>


<style scoped>
  
:deep(.custom-work-dialog) {
  border-radius: 12px;
  overflow: hidden;
}

:deep(.custom-work-dialog .el-dialog__header) {
  margin-right: 0;
  padding: 20px 25px;
  background: #f8fafc;
  border-bottom: 1px solid #edf2f7;
}

:deep(.custom-work-dialog .el-dialog__title) {
  font-weight: 600;
  color: #2d3748;
}


.premium-form {
  padding: 10px 5px;
}

:deep(.el-form-item__label) {
  font-weight: 500;
  padding-bottom: 8px !important;
  color: #4a5568;
}

:deep(.el-input__wrapper) {
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05) !important;
  padding: 8px 12px;
  border-radius: 8px;
  transition: all 0.3s;
}

:deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 3px rgba(64, 158, 255, 0.1) !important;
}


.premium-date-picker :deep(.el-range-input) {
  font-size: 14px;
}


.dialog-footer {
  padding: 10px 0 20px;
  text-align: right;
}

.submit-btn {
  padding: 12px 30px;
  font-weight: 500;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  transition: transform 0.2s;
}

.submit-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(118, 75, 162, 0.3);
}
  .education-edit.container{
    padding: 10px;
    background-color: #fff;
  }
  .edu-form-row{
    margin-bottom: 20px;
    padding-bottom: 20px;
    border-bottom: 1px solid #f2f6fc;
  }
  .edu-label-inline{
    font-weight: bold;
    color:#606266;
    border-left: 4px solid #764ba2;
    padding-left: 10px;
  }
  .research-direction{
    margin-top: 30px;
  }
  :deep(.el-range-editor.el-input__inner) {
  width: 100%;
  }
  .work-edit-container{
   padding: 10px;
    background-color: #fff;
  }
  .text{
  margin-right: auto; 
  color: #909399;
  font-size: 14px;
  }
  .edit-bar{
  display: flex;
  justify-content: flex-end;
  align-items: center;
  padding: 10px 0;
  margin-bottom: 20px;
  border-bottom: 1px solid #f0f0f0;
  }
   .action-bar{
    display: flex;
  justify-content: flex-end;
  align-items: center;
  padding: 10px 0;
  margin-bottom: 20px;
  border-bottom: 1px solid #f0f0f0;

  }
  .tip{
    margin-right: auto; 
  color: #909399;
  font-size: 14px;
  }
  .work-item-card {
  border-left: 5px solid #667eea; 
}
.item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.item-title {
  display: flex;
  align-items: center;
  gap: 15px;
}
.item-title h4 {
  margin: 0;
  font-size: 16px;
}
.item-time {
  color: #909399;
  font-size: 13px;
}
.item-details p {
  margin: 10px 0 0 0;
  font-size: 14px;
  color: #606266;
}

  .resume-page {
  padding: 20px;
  height: calc(100vh - 100px);
}

.resume-container {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.resume-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 8px;
  padding: 30px;
  margin-bottom: 20px;
  color: white;
}

.header-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
}

.user-avatar {
  border: 3px solid rgba(255, 255, 255, 0.3);
}

.info-section {
  flex: 1;
  margin-left: 30px;
}

.user-name {
  font-size: 28px;
  font-weight: bold;
  margin-bottom: 5px;
}

.user-title {
  font-size: 18px;
  opacity: 0.9;
  margin-bottom: 15px;
}

.user-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 14px;
}

.action-section {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.resume-content {
  flex: 1;
  overflow: hidden;
}

.resume-tabs {
  height: 100%;
  display: flex;
  flex-direction: column;
}

:deep(.el-tabs__content) {
  flex: 1;
  overflow-y: auto;
}

.section-content {
  padding: 20px 0;
}

.education-item,
.work-item,
.project-item {
  margin-bottom: 25px;
  padding-bottom: 25px;
  border-bottom: 1px solid #ebeef5;
}

.item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.item-title {
  display: flex;
  align-items: center;
  gap: 10px;
}

.item-title h4 {
  margin: 0;
  font-size: 18px;
  color: #303133;
}

.item-time {
  color: #909399;
  font-size: 14px;
}

.item-details {
  color: #606266;
  line-height: 1.6;
}

.item-major,
.item-department,
.item-salary {
  margin-bottom: 8px;
}

.item-responsibility h5,
.item-achievements h5,
.item-description h5 {
  margin: 12px 0 8px;
  color: #303133;
}

.item-responsibility ul {
  margin: 8px 0;
  padding-left: 20px;
}

.tech-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin: 10px 0;
}

.skill-category {
  margin-bottom: 30px;
}

.skill-category h4 {
  margin-bottom: 15px;
  color: #303133;
  font-size: 18px;
  border-left: 4px solid #409eff;
  padding-left: 10px;
}

.skill-item,
.language-item {
  margin-bottom: 15px;
}

.skill-name,
.lang-name {
  margin-bottom: 5px;
  color: #606266;
}

.skill-progress {
  display: flex;
  align-items: center;
  gap: 10px;
}

.skill-progress :deep(.el-progress) {
  flex: 1;
}

.skill-level {
  width: 40px;
  text-align: right;
  color: #909399;
  font-size: 14px;
}

.lang-level {
  display: flex;
  align-items: center;
  gap: 10px;
}

.level-text {
  color: #909399;
  font-size: 14px;
}

.certificate-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.certificate-tag {
  margin: 2px;
}

.evaluation-content {
  padding: 20px;
  background-color: #f9f9f9;
  border-radius: 8px;
  line-height: 1.8;
  color: #606266;
}

.resume-footer {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
  text-align: center;
}

/* 打印样式 */
@media print {
  .action-section,
  .avatar-uploader,
  .resume-footer {
    display: none !important;
  }
  
  .resume-header {
    background: none !important;
    color: #000 !important;
  }
}
</style>