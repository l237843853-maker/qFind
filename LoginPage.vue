<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { User, Lock, Key} from '@element-plus/icons-vue' 
import { userLoginService, userRegisterService, getCaptchaService } from '@/api/user' 
import { useUserStore } from '@/utils/user'

const router = useRouter()
const userStore = useUserStore()
const captchaImg = ref('')
const isRegister = ref(false)
const loading = ref(false) 

const formModel = reactive({ username: '', password: '', repassword: '' })
const loginModel = reactive({ username: '', password: '', captcha: '', uuid: '' })
const registerFormRef = ref()
const loginFormRef = ref()

const loginRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  captcha: [{ required: true, message: '请输入验证码', trigger: 'blur' }]
}

const registerRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在6-20位之间', trigger: 'blur' }
  ],
  repassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== formModel.password) {
          callback(new Error('两次输入密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

// 验证码
const getCaptcha = async () => {
  const res = await getCaptchaService() 
  if (res.data.code === 200) {
    captchaImg.value = res.data.data.img
    loginModel.uuid = res.data.data.uuid
  }
}

// 处理注册 
const handleRegister = async () => {
  if (!registerFormRef.value) return
  await registerFormRef.value.validate()
  
  loading.value = true
  try {
    await userRegisterService({
      username: formModel.username,
      password: formModel.password
    })
    ElMessage.success('注册成功，请登录！')
    // 切换回登录页
    isRegister.value = false
    // 清空注册表单
    formModel.username = formModel.password = formModel.repassword = ''
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '注册失败')
  } finally {
    loading.value = false
  }
}

// 处理登录 
const handleLogin = async () => {
  if (!loginFormRef.value) return
  await loginFormRef.value.validate()
  
  loading.value = true
  try {
    const res = await userLoginService(loginModel)
    
    if (res.data && res.data.code === 200) {
      const { token, role, username, id } = res.data.data
      localStorage.setItem('token', token)
      localStorage.setItem('role', role)
      localStorage.setItem('userId', id)
      userStore.setUserInfo({ username, role })
      
      ElMessage.success({
        message: '欢迎回来，' + username,
        type: 'success',
      })
      router.push('/home')
    } else {
      ElMessage.error(res.data?.message || '登录失败')
      getCaptcha()
    }
  } catch (error) {
    ElMessage.error('登录失败：' + (error.message || '网络异常'))
    getCaptcha()
  } finally {
    loading.value = false
  }
}


const switchMode = (flag) => {
  isRegister.value = flag
  setTimeout(() => {
    if(flag) registerFormRef.value?.clearValidate()
    else loginFormRef.value?.clearValidate()
  }, 0)
}

onMounted(() => {
  getCaptcha();
  if (userStore.token) {
     router.push('/') 
  }
})
</script>

<template>
  <el-row class="login-page">
    <el-col :span="12" class="bg-col">
      <div class="background">
        <div class="glass-mask">
          <div class="welcome-text">
            <h2>Fast Find Job</h2>
            <p>连接人才与未来的桥梁</p>
          </div>
        </div>
      </div>
    </el-col>

    <el-col :span="12" class="form-col">
      <div class="logo-area">
         <span class="logo-text">快找 </span>
      </div>

      <div class="form-container">
        <transition name="fade-slide" mode="out-in">
          
          <el-form
            v-if="isRegister"
            ref="registerFormRef"
            :model="formModel"
            :rules="registerRules"
            size="large"
            autocomplete="off"
            class="auth-form"
            key="register"
          >
            <div class="form-header">
              <h3>创建账号</h3>
              <p>Join us today</p>
            </div>

            <el-form-item prop="username">
              <el-input v-model="formModel.username" :prefix-icon="User" placeholder="请输入用户名"></el-input>
            </el-form-item>
            <el-form-item prop="password">
              <el-input v-model="formModel.password" :prefix-icon="Lock" type="password" placeholder="请输入密码" show-password></el-input>
            </el-form-item>
            <el-form-item prop="repassword">
              <el-input v-model="formModel.repassword" :prefix-icon="Lock" type="password" placeholder="请再次输入密码" show-password></el-input>
            </el-form-item>
            
            <el-form-item>
              <el-button class="submit-btn" type="primary" auto-insert-space @click="handleRegister" :loading="loading" round>立即注册</el-button>
            </el-form-item>
            
            <el-form-item class="form-footer">
              <span class="text-gray">已有账号？</span>
              <el-link type="primary" :underline="false" @click="switchMode(false)">去登录</el-link>
            </el-form-item>
          </el-form>
          
          <el-form
            v-else
            ref="loginFormRef"
            :model="loginModel"
            :rules="loginRules"
            size="large"
            autocomplete="off"
            class="auth-form"
            key="login"
          >
            <div class="form-header">
              <h3>欢迎登录</h3>
              <p>Welcome back</p>
            </div>
            
            <el-form-item prop="username">
              <el-input v-model="loginModel.username" :prefix-icon="User" placeholder="请输入用户名"></el-input>
            </el-form-item>
            
            <el-form-item prop="password">
              <el-input v-model="loginModel.password" :prefix-icon="Lock" type="password" placeholder="请输入密码" show-password @keyup.enter="handleLogin"></el-input>
            </el-form-item>

            <el-form-item prop="captcha">
              <div class="captcha-row">
                <el-input 
                  v-model="loginModel.captcha" 
                  :prefix-icon="Key"
                  placeholder="验证码" 
                  @keyup.enter="handleLogin"
                />
                <div class="captcha-img-box" @click="getCaptcha" title="点击刷新">
                  <img v-if="captchaImg" :src="captchaImg" alt="验证码" />
                  <span v-else class="loading-text">加载中...</span>
                </div>
              </div>
            </el-form-item>
            
            <el-form-item class="form-options">
              <el-checkbox>记住我</el-checkbox>
              <el-link type="primary" :underline="false" class="forgot-pwd">忘记密码？</el-link>
            </el-form-item>
            
            <el-form-item>
              <el-button class="submit-btn" type="primary" auto-insert-space @click="handleLogin" :loading="loading" round>登 录</el-button>
            </el-form-item>
            
            <el-form-item class="form-footer">
              <span class="text-gray">还没有账号？</span>
              <el-link type="primary" :underline="false" @click="switchMode(true)">立即注册</el-link>
            </el-form-item>
          </el-form>

        </transition>
      </div>
    </el-col>
  </el-row>
</template>

<style lang="scss" scoped>
$primary-color: #409eff;
$gradient-start: #4facfe;
$gradient-end: #00f2fe;

.login-page {
  height: 100vh;
  background-color: #fff;
  overflow: hidden; // 防止滚动条
  
  /* 左侧背景样式 */
  .bg-col {
    height: 100%;
    
    .background {
      width: 100%;
      height: 100%;
      background: url('@/assets/bg.png') no-repeat center / cover; 
      position: relative;
      
    
      .glass-mask {
        position: absolute;
        top: 0;
        left: 0;
        width: 100%;
        height: 100%;
        background: rgba(0, 0, 0, 0.3); // 黑色半透明
        display: flex;
        align-items: center;
        justify-content: center;
        
        .welcome-text {
          text-align: center;
          color: #fff;
          
          h2 {
            font-size: 48px;
            font-weight: bold;
            letter-spacing: 4px;
            margin-bottom: 10px;
            text-shadow: 0 4px 10px rgba(0,0,0,0.3);
          }
          
          p {
            font-size: 18px;
            opacity: 0.9;
            letter-spacing: 2px;
          }
        }
      }
    }
  }

  .form-col {
    height: 100%;
    display: flex;
    flex-direction: column;
    position: relative;
    background: #ffffff;
    
    .logo-area {
      position: absolute;
      top: 30px;
      left: 40px;
      display: flex;
      align-items: center;
      gap: 10px;
      
      .logo-text {
        font-size: 24px;
        font-weight: bold;
        color: $primary-color;
        font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', '微软雅黑', Arial, sans-serif;
      }
      
      img {
        height: 40px;
      }
    }

    .form-container {
      flex: 1;
      display: flex;
      align-items: center;
      justify-content: center;
      padding: 0 20px;
      
      .auth-form {
        width: 100%;
        max-width: 420px; 
        padding: 40px;
        
      
        .form-header {
          margin-bottom: 40px;
          text-align: left;
          
          h3 {
            font-size: 32px;
            color: #333;
            margin: 0 0 10px 0;
            -webkit-text-fill-color: transparent;
          }
          
          p {
            color: #999;
            font-size: 14px;
            margin: 0;
          }
        }

        // 输入框样式增强
        :deep(.el-input__wrapper) {
          padding: 1px 15px;
          border-radius: 8px; // 更圆润的边框
          box-shadow: 0 0 0 1px #dcdfe6 inset;
          transition: all 0.3s;
          
          &:hover {
             box-shadow: 0 0 0 1px $primary-color inset;
          }
          
          &.is-focus {
             box-shadow: 0 0 0 1px $primary-color inset !important;
          }
        }

        // 验证码行样式
        .captcha-row {
          display: flex;
          gap: 12px;
          width: 100%;
          
          .captcha-img-box {
            width: 160px;
            height: 40px;
            border-radius: 8px;
            overflow: hidden;
            border: 1px solid #dcdfe6;
            cursor: pointer;
            display: flex;
            align-items: center;
            justify-content: center;
            background: #f5f7fa;
            transition: all 0.3s;
            
            &:hover {
              border-color: $primary-color;
              opacity: 0.9;
            }
            
            img {
              width: 100%;
              height: 100%;
              object-fit: cover;
            }
            
            .loading-text {
              font-size: 12px;
              color: #999;
            }
          }
        }

        // 选项行（记住我、忘记密码）
        .form-options {
          margin-bottom: 20px;
          :deep(.el-form-item__content) {
            justify-content: space-between;
          }
        }

        // 提交按钮样式
        .submit-btn {
          width: 100%;
          height: 48px;
          font-size: 16px;
          font-weight: bold;
          letter-spacing: 2px;
          border-radius: 24px; // 胶囊形状
          background: linear-gradient(90deg, $primary-color, #79bbff); // 渐变背景
          border: none;
          box-shadow: 0 4px 15px rgba(64, 158, 255, 0.3); // 投影
          transition: transform 0.2s;
          
          &:hover {
            transform: translateY(-2px); // 悬浮上移效果
            box-shadow: 0 6px 20px rgba(64, 158, 255, 0.4);
          }
          
          &:active {
            transform: translateY(0);
          }
        }

        // 底部链接区域
        .form-footer {
          margin-top: 10px;
          text-align: center;
          :deep(.el-form-item__content) {
            justify-content: center;
            gap: 5px;
          }
          .text-gray {
            color: #909399;
          }
        }
      }
    }
  }
}

/* 切换动画 - Vue Transition CSS */
.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: all 0.4s ease;
}

.fade-slide-enter-from {
  opacity: 0;
  transform: translateX(30px);
}

.fade-slide-leave-to {
  opacity: 0;
  transform: translateX(-30px);
}
</style>