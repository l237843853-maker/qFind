<template>
  <el-page-header @back="goBack" content="新增职位申请" style="margin-bottom: 20px" />
  
  <el-card shadow="never">
    <el-form 
      :model="form" 
      :rules="rules" 
      ref="formRef" 
      label-width="100px" 
      style="max-width: 800px"
    >
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="职位名称" prop="title">
            <el-input v-model="form.title" placeholder="如：Java后端开发工程师" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="职位类别" prop="category">
            <el-select v-model="form.category" placeholder="请选择类别" style="width: 100%">
              <el-option label="后端开发" value="后端开发" />
              <el-option label="前端开发" value="前端开发" />
              <el-option label="移动开发" value="移动开发" />
              <el-option label="测试/运维" value="测试/运维" />
              <el-option label="产品/运营" value="产品/运营" />
              <el-option label="设计" value="设计" />
              <el-option label="其他" value="其他" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="公司名称" prop="company">
            <el-input v-model="form.company" placeholder="请输入公司全称" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="工作地点" prop="location">
            <el-input v-model="form.location" placeholder="如：上海·浦东新区" />
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="8">
          <el-form-item label="学历要求" prop="education">
            <el-select v-model="form.education" placeholder="请选择">
              <el-option label="不限" value="不限" />
              <el-option label="大专" value="大专" />
              <el-option label="本科" value="本科" />
              <el-option label="硕士" value="硕士" />
              <el-option label="博士" value="博士" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="工作经验" prop="experience">
            <el-select v-model="form.experience" placeholder="请选择">
              <el-option label="不限" value="不限" />
              <el-option label="应届生" value="应届生" />
              <el-option label="1-3年" value="1-3年" />
              <el-option label="3-5年" value="3-5年" />
              <el-option label="5-10年" value="5-10年" />
              <el-option label="10年以上" value="10年以上" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="招聘人数" prop="recruitNum">
            <el-input-number v-model="form.recruitNum" :min="1" :max="999" label="人" />
          </el-form-item>
        </el-col>
      </el-row>

      <el-form-item label="薪资范围" prop="salary">
        <el-input v-model="form.salary" placeholder="如：15k-25k 或 面议" style="width: 50%" />
      </el-form-item>

      <el-form-item label="职位描述" prop="description">
        <el-input 
          v-model="form.description" 
          type="textarea" 
          :rows="6" 
          placeholder="1. 岗位职责...&#10;2. 任职要求...&#10;3. 福利待遇..." 
        />
      </el-form-item>

      <el-form-item>
        <el-button type="primary" @click="submitForm" :loading="submitting">提交审核</el-button>
        <el-button @click="goBack">取消</el-button>
      </el-form-item>
    </el-form>
  </el-card>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const router = useRouter()
const formRef = ref()
const submitting = ref(false)

const form = reactive({
  title: '',
  salary: '',
  company: '',
  location: '',
  category: '',      
  education: '',     
  experience: '',    
  recruitNum: 1,     
  description: ''
})


const rules = {
  title: [{ required: true, message: '请输入职位名称', trigger: 'blur' }],
  company: [{ required: true, message: '请输入公司名称', trigger: 'blur' }],
  location: [{ required: true, message: '请输入工作地点', trigger: 'blur' }],
  salary: [{ required: true, message: '请输入薪资范围', trigger: 'blur' }],
  category: [{ required: true, message: '请选择职位类别', trigger: 'change' }],
  education: [{ required: true, message: '请选择学历要求', trigger: 'change' }],
  experience: [{ required: true, message: '请选择经验要求', trigger: 'change' }],
  description: [{ required: true, message: '请输入职位描述', trigger: 'blur' }]
}

const goBack = () => router.back()

const submitForm = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        // 调用后端接口
        const res = await request.post('/api/job/add', form)
        
        if (res.data.code === 200) {
          ElMessage.success('职位已提交，请等待管理员审核！')
          router.push('/home') 
        } else {
          ElMessage.error(res.data.msg || '提交失败')
        }
      } catch (error) {
        console.error(error)
        ElMessage.error('网络错误')
      } finally {
        submitting.value = false
      }
    }
  })
}
</script>